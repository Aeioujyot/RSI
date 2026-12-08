import signal
import sys
import threading
import time
import traceback

from camera import ChuteCamera
from classify import CloudClassifier, make_classifier
from config import RECYCLABLE, TRASH
from monitor import Monitor
from motor import HomeSensor, MotorController, find_home, home_tray
from presence import PresenceDetector
from screens import KioskDisplay
from service import shut_down_host
from storage import DatasetRecorder, EventLog, FeedbackLog, Totals

SPLASH = "SPLASH"
IDLE = "IDLE"
AGE = "AGE"
GUESS = "GUESS"
SCANNING = "SCANNING"
VERDICT = "VERDICT"
CHOOSE = "CHOOSE"
SORTING = "SORTING"
DWELL = "DWELL"
RETURNING = "RETURNING"
CONFIRM = "CONFIRM"
PIN = "PIN"
ADMIN = "ADMIN"
FAULT = "FAULT"

EXIT_CONFIRM = "Press quit again to confirm"
POWER_CONFIRM = "Press shut down again to confirm"


class KioskExit(Exception):
    pass


def pin_step(entry, pressed, expected):
    if pressed is None:
        return entry, False, False
    if pressed == "clr":
        return "", False, False
    if pressed == "ok":
        if entry == expected:
            return "", False, True
        return "", entry != "", False
    if not pressed.isdigit():
        return entry, False, False

    entry = entry + pressed
    if len(entry) < len(expected):
        return entry, False, False
    if entry == expected:
        return "", False, True
    return "", True, False


def opposite(direction):
    if direction == "right":
        return "left"
    return "right"


class Kiosk:
    def __init__(self, cfg, headless):
        self.cfg = cfg
        self.headless = headless
        self.quit = False

        self.motor = None
        self.cam = None
        self.log = None
        self.dataset = None
        self.monitor = None
        self.display = None

        self.state = SPLASH
        self.now = time.monotonic()
        self.entered = self.now
        self.elapsed = 0.0
        self.started = self.now

        self.frame = None
        self.empty_frame = None
        self.held_frame = None
        self.present = False
        self.settled = False
        self.diff = 0.0
        self.camera_errors = 0
        self.fault_detail = ""

        self.choice = ""
        self.label = ""
        self.conf = 0.0
        self.age_band = ""
        self.human_guess = ""
        self.answer = None
        self.scan_thread = None
        self.last_scan = 0.0

        self.session = 0
        self.returns = 0
        self.return_time = cfg.motor_direction_seconds

        self.corner_taps = 0
        self.corner_tap_at = 0.0
        self.corner_progress = 0.0
        self.pin_entry = ""
        self.pin_wrong = False
        self.admin_note = ""

        self.key = 255
        self.frames = 0
        self.same_frames = 0
        self.last_bytes = None
        self.last_publish = 0.0

    def setup(self):
        cfg = self.cfg
        self.motor = MotorController(cfg)
        self.display = KioskDisplay(cfg, self.headless)
        d = self.display
        d.show(d.splash("Starting the camera", 0.15))

        self.home = HomeSensor(cfg, getattr(self.motor, "handle", None), getattr(self.motor, "_lgpio", None))
        if self.home.available:
            result = find_home(self.home.at_home, self.motor.start_direction, self.motor.stop, cfg.home_timeout)
            if result == "timeout":
                print("[home] couldn't find level at startup, check the sensor", file=sys.stderr)

        self.cam = ChuteCamera(cfg)
        d.show(d.splash("Adjusting to the light", 0.55))

        self.log = EventLog(cfg.log_csv)
        self.dataset = DatasetRecorder(cfg)
        self.feedback = FeedbackLog(cfg)
        self.totals = Totals(cfg.totals_path)
        self.update_stats()
        self.cloud = make_classifier(cfg)
        if cfg.auto_sort and self.cloud.enabled:
            self.cloud.check()
        self.presence = PresenceDetector(cfg)

        self.buttons = d.build_buttons()
        self.admin_buttons = d.build_admin_buttons()
        self.exit_button = d.build_exit_button()
        self.power_button = d.build_power_button()
        self.keypad = d.build_keypad()
        self.scan_button = d.build_scan_button()
        self.thumbs = d.build_feedback_buttons()
        self.age_buttons = d.build_age_buttons()
        self.guess_buttons = d.build_guess_buttons()

        self.monitor = Monitor(cfg, self.monitor_state)
        self.monitor.start()

        self.started = time.monotonic()
        self.entered = self.started
        print("[main] running, hold the top left corner for the staff panel")
        if self.headless:
            print("[main] headless, so nobody can answer the prompts", file=sys.stderr)

    def monitor_state(self):
        up = int(time.monotonic() - self.started)
        return {
            "state": self.state,
            "session": self.session,
            "items": self.totals.items,
            "recycled": self.totals.recycled,
            "landfill": self.totals.items - self.totals.recycled,
            "dataset": self.dataset.count,
            "uptime": f"{up // 3600}h {up % 3600 // 60}m",
        }

    def update_stats(self):
        self.display.stats = {"items": self.totals.items, "recycled": self.totals.recycled}

    def go(self, state, when=None):
        self.state = state
        if when is None:
            when = self.now
        self.entered = when

    def category(self):
        if self.choice == "recycling":
            return RECYCLABLE
        return TRASH

    def direction(self):
        if self.choice == "recycling":
            return "right"
        return "left"

    def picture(self):
        if self.held_frame is not None:
            return self.held_frame
        return self.frame

    def run(self):
        while not self.quit:
            self.now = time.monotonic()
            self.elapsed = self.now - self.entered
            if not self.read_camera():
                continue
            self.check_frozen()
            self.check_corner()

            canvas = self.draw()

            if self.frame is not None and self.now - self.last_publish >= 1 / self.cfg.monitor_fps:
                self.monitor.publish_frame(self.frame)
                self.last_publish = self.now
            if self.corner_progress > 0.02:
                self.display.admin_hint(canvas, self.corner_progress)
            if self.cfg.hud:
                self.draw_hud(canvas)

            keep_going, self.key = self.display.show(canvas, self.state)
            if not keep_going:
                break
            self.handle_input()

            spare = self.cfg.frame_seconds - (time.monotonic() - self.now)
            if spare > 0:
                time.sleep(spare)

    def read_camera(self):
        self.frame = None
        self.present = False
        self.settled = False
        self.diff = 0.0
        if self.state == FAULT:
            return True
        try:
            self.frame = self.cam.capture_bgr()
            self.camera_errors = 0
        except Exception as e:
            self.camera_errors += 1
            if self.camera_errors >= 10:
                self.motor.stop()
                self.fault_detail = f"camera: {e}"
                print(f"[main] FAULT {self.fault_detail}", file=sys.stderr)
                self.go(FAULT)
            time.sleep(0.05)
            return False

        if self.state == IDLE or self.state == CHOOSE or self.state == CONFIRM:
            self.present, self.settled, self.diff = self.presence.update(self.frame)
            if self.now - self.last_scan < self.cfg.retrigger_cooldown:
                self.settled = False
        return True

    def check_frozen(self):
        self.frames += 1
        if self.frame is None:
            return
        data = self.frame.tobytes()
        if data == self.last_bytes:
            self.same_frames += 1
        else:
            self.same_frames = 0
        self.last_bytes = data
        if self.same_frames == 30:
            print("[cam] got the same frame 30 times, the camera is frozen", file=sys.stderr)

    def check_corner(self):
        self.corner_progress = 0.0
        if self.state != IDLE and self.state != CHOOSE:
            return
        open_panel = self.key == ord("s")

        touch = self.display.touch
        if touch is not None:
            size = int(min(self.display.w, self.display.h) * self.cfg.admin_corner_frac)

            tap = touch.peek_press()
            if tap is not None and tap[0] <= size and tap[1] <= size:
                touch.take_release()
                if self.now - self.corner_tap_at > 2:
                    self.corner_taps = 0
                self.corner_taps += 1
                self.corner_tap_at = self.now
                self.corner_progress = self.corner_taps / self.cfg.admin_corner_taps

            holding = touch.held()
            if holding is not None:
                spot, seconds = holding
                if spot[0] <= size and spot[1] <= size:
                    progress = seconds / self.cfg.admin_hold_seconds
                    if progress > self.corner_progress:
                        self.corner_progress = progress

            if self.corner_progress >= 1:
                open_panel = True

        if open_panel:
            if touch is not None:
                touch.clear()
            self.corner_taps = 0
            self.pin_entry = ""
            self.pin_wrong = False
            self.admin_note = ""
            self.release(self.keypad)
            self.go(PIN)
            self.elapsed = 0.0
            print("[main] staff code requested")

    def release(self, buttons):
        for b in buttons:
            b.held = False

    def draw(self):
        if self.state == SPLASH:
            return self.draw_splash()
        elif self.state == IDLE:
            return self.draw_idle()
        elif self.state == AGE:
            return self.draw_age()
        elif self.state == GUESS:
            return self.draw_guess()
        elif self.state == SCANNING:
            return self.draw_scanning()
        elif self.state == VERDICT:
            return self.draw_verdict()
        elif self.state == CHOOSE:
            return self.draw_choose()
        elif self.state == SORTING:
            return self.draw_sorting()
        elif self.state == DWELL:
            return self.draw_dwell()
        elif self.state == RETURNING:
            return self.draw_returning()
        elif self.state == CONFIRM:
            canvas = self.display.confirm(self.choice)
            if self.elapsed >= self.cfg.confirm_seconds:
                self.go(IDLE)
            return canvas
        elif self.state == PIN:
            self.display.update_pressed(self.keypad)
            left = self.cfg.pin_timeout - self.elapsed
            return self.display.pin_pad(self.keypad, self.pin_entry, left, self.pin_wrong)
        elif self.state == ADMIN:
            return self.draw_admin()
        return self.display.fault("Out of order", self.fault_detail)

    def draw_splash(self):
        progress = 0.6 + 0.4 * min(1.0, self.elapsed / 1.5)
        canvas = self.display.splash("Almost ready", progress)
        if self.elapsed >= self.cfg.splash_seconds:
            self.go(IDLE)
        return canvas

    def draw_idle(self):
        canvas = self.display.idle()
        if not self.present:
            self.empty_frame = self.frame

        start = self.cfg.auto_detect and self.settled
        if self.cfg.scan_button:
            self.display.paint_scan_button(canvas, self.scan_button)
            if self.display.poll_choice([self.scan_button], -1) == "scan":
                start = True
        if start:
            self.start_scan()
        return canvas

    def start_scan(self):
        try:
            self.held_frame = self.cam.capture_detail(self.cfg.detail_burst)
        except Exception:
            self.held_frame = self.frame.copy()
        if self.display.touch is not None:
            self.display.touch.clear()
        self.release(self.buttons)
        self.release(self.age_buttons)
        self.release(self.guess_buttons)
        self.age_band = ""
        self.human_guess = ""
        self.last_scan = self.now

        if not self.cfg.auto_sort or not self.cloud.enabled:
            print("[main] item in the chute, asking")
            self.go(CHOOSE)
            return

        print("[main] item in the chute, classifying")
        self.answer = None
        self.scan_thread = threading.Thread(target=self.ask_cloud, daemon=True)
        self.scan_thread.start()
        if self.cfg.ask_age:
            self.go(AGE)
        else:
            self.after_age()

    def ask_cloud(self):
        self.answer = self.cloud.classify(self.held_frame, background=self.empty_frame)

    def after_age(self):
        if self.cfg.ask_guess:
            self.go(GUESS)
        else:
            self.go(SCANNING)

    def draw_age(self):
        total = self.cfg.age_seconds
        self.display.update_pressed(self.age_buttons)
        canvas = self.display.prompt_screen("How old are you?", self.age_buttons,
                                            total - self.elapsed, total,
                                            "This is anonymous. Wait a few seconds to skip it.")
        if self.elapsed >= total:
            self.after_age()
        return canvas

    def draw_guess(self):
        total = self.cfg.guess_seconds
        self.display.update_pressed(self.guess_buttons)
        canvas = self.display.prompt_screen("Where do you think it goes?", self.guess_buttons,
                                            total - self.elapsed, total,
                                            "Take a guess before the machine answers.")
        if self.elapsed >= total:
            self.go(SCANNING)
        return canvas

    def draw_scanning(self):
        canvas = self.display.scanning(self.picture(), self.elapsed)
        if self.scan_thread.is_alive() or self.elapsed < self.cfg.scan_seconds:
            return canvas

        sure = False
        reason = self.cloud.last_error or "no answer"
        if self.answer is not None:
            stream, self.label, self.conf = self.answer
            reason = f"{self.label} at only {self.conf * 100:.0f}%"
            if self.conf >= CloudClassifier.bar_for(stream, self.cfg):
                sure = True
                self.choice = "landfill"
                if stream == RECYCLABLE:
                    self.choice = "recycling"
                print(f"[main] {self.label} {self.conf * 100:.0f}% -> {self.choice}")

        if not sure:
            print(f"[main] not sure ({reason})")
            if self.cfg.unsure_policy == "ask":
                self.go(CHOOSE)
                return canvas
            self.label = "unsure"
            self.conf = 0.0
            self.choice = "landfill"

        self.feedback.hold(self.held_frame, self.category(), self.label, self.conf,
                           self.age_band, self.human_guess)
        self.go(VERDICT)
        return canvas

    def draw_verdict(self):
        canvas = self.display.verdict(self.picture(), self.category(), self.label, self.conf)
        wait = self.cfg.verdict_seconds
        if self.feedback.enabled:
            wait = self.cfg.feedback_seconds
            self.display.update_pressed(self.thumbs)
            self.display.paint_feedback(canvas, self.thumbs, wait - self.elapsed, wait)
        if self.elapsed >= wait:
            self.start_sort(self.label, self.conf, "auto")
        return canvas

    def draw_choose(self):
        left = self.cfg.prompt_timeout - self.elapsed
        self.display.update_pressed(self.buttons)
        canvas = self.display.choose(self.picture(), self.buttons, left)
        if not self.present and self.elapsed > 1:
            print("[main] item was taken back out")
            self.presence.reset()
            self.go(IDLE)
        elif left <= 0:
            print("[main] nobody answered")
            self.presence.reset()
            self.go(IDLE)
        return canvas

    def start_sort(self, label, conf, how):
        self.motor.start_direction(self.direction())
        self.presence.reset()
        self.totals.record(self.category())
        self.update_stats()
        self.log.write(label, conf, self.category(), how, 0.0)
        self.dataset.save(self.held_frame, self.choice)
        self.session += 1
        self.go(SORTING, time.monotonic())
        print(f"[main] sorting to {self.choice}, {self.session} this session, {self.totals.items} total")

    def draw_sorting(self):
        run_time = self.cfg.motor_direction_seconds
        canvas = self.display.sorting(self.direction(), self.category(), self.elapsed / max(0.1, run_time))
        if self.elapsed >= run_time:
            self.motor.stop()
            self.go(DWELL)
        return canvas

    def draw_dwell(self):
        canvas = self.display.sorting(self.direction(), self.category(), 1.0)
        if self.elapsed < self.cfg.dwell_seconds:
            return canvas
        if not self.cfg.return_home:
            self.go(CONFIRM)
            return canvas

        back = opposite(self.direction())
        if self.home.available:
            result = home_tray(self.home.at_home, self.motor.start_direction, self.motor.stop, back,
                               self.cfg.home_timeout, settle=self.cfg.home_settle)
            if result == "timeout":
                print("[home] tray never got back to level, is it jammed?", file=sys.stderr)
            self.go(CONFIRM, time.monotonic())
            return canvas

        self.return_time = self.cfg.return_seconds
        if self.return_time == 0:
            self.return_time = self.cfg.motor_direction_seconds
        self.returns += 1
        if self.cfg.home_every > 0 and self.returns % self.cfg.home_every == 0:
            self.return_time += self.cfg.home_extra
        self.motor.start_direction(back)
        self.go(RETURNING, time.monotonic())
        return canvas

    def draw_returning(self):
        progress = self.elapsed / max(0.1, self.return_time)
        canvas = self.display.sorting(opposite(self.direction()), self.category(), progress)
        if self.elapsed >= self.return_time:
            self.motor.stop()
            self.go(CONFIRM)
        return canvas

    def draw_admin(self):
        d = self.display
        d.update_pressed(self.admin_buttons + [self.exit_button, self.power_button])
        canvas = d.admin(self.admin_buttons, d.stats, self.session, self.now - self.started,
                         self.admin_note, self.exit_button)
        d.paint_power_button(canvas, self.power_button)
        return canvas

    def draw_hud(self, canvas):
        camera = "live"
        if self.frame is None:
            camera = "no frame"
        elif self.same_frames >= 30:
            camera = "FROZEN"
        self.display.hud(canvas, {
            "frames": self.frames,
            "fps": self.frames / max(0.1, self.now - self.started),
            "camera": camera,
            "diff": self.diff,
            "threshold": self.presence.calibrated_threshold(),
            "state": self.state,
        })

    def handle_input(self):
        if self.state == AGE:
            picked = self.display.poll_choice(self.age_buttons, self.key)
            if picked:
                self.age_band = picked
                self.after_age()
        elif self.state == GUESS:
            picked = self.display.poll_choice(self.guess_buttons, self.key)
            if picked:
                self.human_guess = picked
                self.go(SCANNING)
        elif self.state == VERDICT:
            if self.feedback.enabled:
                picked = self.display.poll_choice(self.thumbs, self.key)
                if picked:
                    self.feedback.answer(picked == "yes")
                    self.entered = self.now - self.cfg.feedback_seconds
        elif self.state == CHOOSE:
            picked = self.display.poll_choice(self.buttons, self.key)
            if picked:
                self.choice = picked
                self.start_sort(picked, 1.0, "manual")
        elif self.state == PIN:
            self.handle_pin()
        elif self.state == ADMIN:
            self.handle_admin()

    def handle_pin(self):
        if self.now - self.entered >= self.cfg.pin_timeout:
            print("[main] staff code timed out")
            self.release(self.keypad)
            self.pin_entry = ""
            self.pin_wrong = False
            self.presence.reset()
            self.go(IDLE, time.monotonic())
            return

        pressed = None
        if ord("0") <= self.key <= ord("9"):
            pressed = chr(self.key)
        elif self.key == 8 or self.key == 127:
            pressed = "clr"
        elif self.key == 13 or self.key == 10:
            pressed = "ok"
        else:
            pressed = self.display.poll_choice(self.keypad, -1)

        self.pin_entry, wrong, opened = pin_step(self.pin_entry, pressed, self.cfg.staff_pin)
        if wrong:
            print("[main] wrong staff code")
            self.pin_wrong = True
            self.entered = time.monotonic()
        elif pressed is not None and pressed != "clr":
            self.pin_wrong = False
        if opened:
            print("[main] staff panel opened")
            self.release(self.keypad)
            self.admin_note = ""
            self.go(ADMIN, time.monotonic())

    def handle_admin(self):
        everything = self.admin_buttons + [self.exit_button, self.power_button]
        action = self.display.poll_choice(everything, self.key)

        if action == "test":
            self.admin_note = "Testing the motor"
            self.display.show(self.draw_admin())
            self.motor.run_for(self.cfg.motor_direction_seconds, "right")
            time.sleep(0.4)
            self.motor.run_for(self.cfg.motor_direction_seconds, "left")
            self.admin_note = "Motor test done"
        elif action == "clear":
            self.session = 0
            self.admin_note = "Session count reset"
        elif action == "close":
            self.admin_note = ""
            self.release(everything)
            self.presence.reset()
            self.go(IDLE, time.monotonic())
        elif action == "exit":
            if self.admin_note == EXIT_CONFIRM:
                raise KioskExit()
            self.admin_note = EXIT_CONFIRM
        elif action == "power":
            if self.admin_note == POWER_CONFIRM:
                shut_down_host()
                raise KioskExit()
            self.admin_note = POWER_CONFIRM

    def shutdown(self):
        if self.motor is not None:
            self.motor.stop()
            self.motor.close()
        for thing in [self.cam, self.log, self.dataset, self.monitor, self.display]:
            if thing is None:
                continue
            try:
                thing.close()
            except Exception as e:
                print(f"[main] problem while closing: {e}", file=sys.stderr)
        print("[main] stopped")


def mode_run(cfg, headless):
    kiosk = Kiosk(cfg, headless)

    def on_signal(number, frame):
        kiosk.quit = True

    signal.signal(signal.SIGINT, on_signal)
    signal.signal(signal.SIGTERM, on_signal)
    try:
        kiosk.setup()
        kiosk.run()
    finally:
        kiosk.shutdown()
    return 0


def mode_supervise(cfg, headless):
    crashes = 0
    while True:
        try:
            return mode_run(cfg, headless)
        except (KioskExit, KeyboardInterrupt):
            return 0
        except Exception:
            traceback.print_exc()
            crashes += 1
            wait = min(30, 2 * crashes)
            print(f"[main] crashed, restarting in {wait}s", file=sys.stderr)
            try:
                time.sleep(wait)
            except KeyboardInterrupt:
                return 0
