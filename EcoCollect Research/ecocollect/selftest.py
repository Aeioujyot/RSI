import csv
import tempfile
import time
from pathlib import Path

import cv2
import numpy as np

import kiosk
from classify import CloudClassifier, VisionClassifier
from config import RECYCLABLE, TRASH, Config
from kiosk import pin_step
from motor import find_home, home_tray
from presence import PresenceDetector
from storage import DatasetRecorder, FeedbackLog, Totals

failed = []


def check(name, got, want):
    if got == want:
        print(f"  ok    {name}")
    else:
        print(f"  FAIL  {name}: got {got}, wanted {want}")
        failed.append(name)


def chute_picture(item=False, level=100):
    frame = np.full((480, 640, 3), level, dtype=np.uint8)
    if item:
        cv2.rectangle(frame, (240, 120), (400, 380), (215, 215, 215), -1)
    return frame


def test_presence():
    cfg = Config()
    det = PresenceDetector(cfg)
    for i in range(20):
        result = det.update(chute_picture())
    check("empty chute", result[:2], (False, False))

    for i in range(3):
        result = det.update(chute_picture(item=True))
    check("not settled right away", result[:2], (True, False))
    for i in range(10):
        result = det.update(chute_picture(item=True))
    check("settled after a bit", result[:2], (True, True))

    det.reset()
    for i in range(20):
        det.update(chute_picture())
    result = det.update(chute_picture(level=165))
    check("lights changing isn't an item", result[0], False)


def test_routing():
    recycle = ["plastic_bottle", "aluminium can", "pizza box", "paper plate", "napkin", "egg carton"]
    trash = ["greasy pizza box", "banana peel", "plastic bag", "styrofoam cup", "wet wipe", "chip bag"]
    for item in recycle:
        check(item, CloudClassifier.route(item), RECYCLABLE)
    for item in trash:
        check(item, CloudClassifier.route(item), TRASH)
    check("nonsense", CloudClassifier.route("qwertyuiop"), None)


def test_reply_parsing():
    def parse(text):
        return VisionClassifier.interpret({"content": [{"type": "text", "text": text}]})

    good = '{"item": "spoon", "bin": "recycling", "confidence": 0.9}'
    check("normal reply", parse(good), (RECYCLABLE, "spoon", 0.9))
    check("reply in a code block", parse("```json\n" + good + "\n```"), (RECYCLABLE, "spoon", 0.9))
    check("not json", parse("no idea"), None)
    check("made up bin", parse('{"item": "x", "bin": "compost"}'), None)


def test_pin():
    def enter(keys):
        entry = ""
        for k in keys:
            entry, wrong, opened = pin_step(entry, k, "2244")
            if opened:
                return "open"
            if wrong:
                return "wrong"
        return "waiting"

    check("right code", enter("2244"), "open")
    check("wrong code", enter("1234"), "wrong")
    check("half a code", enter("22"), "waiting")
    check("clear then right", enter(["9", "clr", "2", "2", "4", "4"]), "open")


class FakeTray:
    def __init__(self, angle, speed=60):
        self.angle = angle
        self.speed = speed
        self.time = 0
        self.moving = None

    def level(self):
        return abs(self.angle) <= 1.5

    def drive(self, direction):
        self.moving = direction

    def halt(self):
        self.moving = None

    def clock(self):
        return self.time

    def rest(self, seconds):
        self.time += seconds
        if self.moving == "left":
            self.angle += self.speed * seconds
        if self.moving == "right":
            self.angle -= self.speed * seconds


def test_homing():
    for angle in [-40, -5, 5, 40]:
        t = FakeTray(angle)
        result = find_home(t.level, t.drive, t.halt, 4, clock=t.clock, rest=t.rest)
        check(f"levels from {angle}", (result, t.level(), t.moving), ("home", True, None))
    t = FakeTray(-25, speed=0)
    result = home_tray(t.level, t.drive, t.halt, "left", 0.4, clock=t.clock, rest=t.rest)
    check("jammed tray gives up", (result, t.moving), ("timeout", None))


def test_storage(folder):
    path = folder / "totals.json"
    totals = Totals(path)
    totals.record(RECYCLABLE)
    totals.record(TRASH)
    again = Totals(path)
    check("totals are saved", (again.items, again.recycled), (2, 1))

    cfg = Config()
    cfg.dataset_dir = str(folder / "dataset")
    cfg.dataset_max_images = 5
    data = DatasetRecorder(cfg)
    for i in range(8):
        data.save(chute_picture(), "landfill")
    data.close()
    check("old images get deleted", len(list((folder / "dataset").rglob("*.jpg"))), 5)

    cfg.feedback_dir = str(folder / "feedback")
    fb = FeedbackLog(cfg)
    fb.hold(chute_picture(), RECYCLABLE, "can", 0.9, "u18", "landfill")
    fb.answer(True)
    with open(folder / "feedback" / "labels.csv", newline="") as f:
        row = list(csv.reader(f))[1]
    check("feedback row", row[1:7], ["u18", "trash", "recycle", "yes", "no", "can"])


class FakeCamera:
    def __init__(self):
        self.item = False

    def capture_bgr(self):
        return chute_picture(self.item)

    def capture_detail(self, burst):
        return self.capture_bgr()

    def close(self):
        pass


class FakeMotor:
    def __init__(self):
        self.moves = []

    def start_direction(self, direction):
        self.moves.append(direction)

    def stop(self):
        self.moves.append("stop")

    def close(self):
        pass


class FakeCloud:
    enabled = True
    last_error = ""

    def __init__(self, answer):
        self.answer = answer

    def check(self):
        return True

    def classify(self, bgr, background=None):
        return self.answer


def run_fake_kiosk(folder, answer, seconds=20):
    cfg = Config()
    cfg.log_csv = str(folder / "events.csv")
    cfg.totals_path = str(folder / "loop_totals.json")
    cfg.feedback_enabled = False
    cfg.save_dataset = False
    cfg.monitor = False
    cfg.retrigger_cooldown = 0
    for name in ["splash_seconds", "age_seconds", "guess_seconds", "scan_seconds", "verdict_seconds",
                 "dwell_seconds", "confirm_seconds"]:
        setattr(cfg, name, 0.05)

    cam = FakeCamera()
    motor = FakeMotor()
    real = (kiosk.ChuteCamera, kiosk.MotorController, kiosk.make_classifier)
    kiosk.ChuteCamera = lambda c: cam
    kiosk.MotorController = lambda c: motor
    kiosk.make_classifier = lambda c: FakeCloud(answer)
    try:
        k = kiosk.Kiosk(cfg, True)
        k.setup()
        show = k.display.show
        give_up = time.monotonic() + seconds

        def watch(canvas, state=None):
            if k.frames == 25:
                cam.item = True
            if state == kiosk.CONFIRM:
                cam.item = False
                k.quit = True
            if time.monotonic() > give_up:
                k.quit = True
            return show(canvas, state)

        k.display.show = watch
        k.run()
        k.shutdown()
    finally:
        kiosk.ChuteCamera, kiosk.MotorController, kiosk.make_classifier = real
    directions = []
    for m in motor.moves:
        if m != "stop":
            directions.append(m)
    return directions


def mode_self_test():
    test_presence()
    test_routing()
    test_reply_parsing()
    test_pin()
    test_homing()
    with tempfile.TemporaryDirectory() as tmp:
        folder = Path(tmp)
        test_storage(folder)
        check("bottle sorts right and comes back",
              run_fake_kiosk(folder, (RECYCLABLE, "bottle", 0.93)), ["right", "left"])
        check("food sorts left and comes back",
              run_fake_kiosk(folder, (TRASH, "banana", 0.93)), ["left", "right"])
        check("unsure recycling goes to landfill",
              run_fake_kiosk(folder, (RECYCLABLE, "blob", 0.5)), ["left", "right"])

    if len(failed) > 0:
        print(f"{len(failed)} failed")
        return 1
    print("everything passed")
    return 0
