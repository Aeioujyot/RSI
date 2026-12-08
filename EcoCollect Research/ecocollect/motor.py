import atexit
import glob
import re
import shutil
import subprocess
import sys
import threading
import time

TEST_PIN = 17


def pin_level(pin):
    try:
        out = subprocess.run(["pinctrl", "get", str(pin)], capture_output=True, text=True, timeout=2).stdout
    except Exception:
        return None
    m = re.search(r"\b(hi|lo)\b", out)
    if m:
        return m.group(1)
    return None


def chip_works(num):
    import lgpio

    try:
        h = lgpio.gpiochip_open(num)
    except Exception:
        return False
    try:
        lgpio.gpio_claim_output(h, TEST_PIN, 1)
    except Exception:
        lgpio.gpiochip_close(h)
        return False

    lgpio.gpio_write(h, TEST_PIN, 0)
    time.sleep(0.1)
    low = pin_level(TEST_PIN)
    lgpio.gpio_write(h, TEST_PIN, 1)
    time.sleep(0.1)
    high = pin_level(TEST_PIN)

    lgpio.gpio_free(h, TEST_PIN)
    lgpio.gpiochip_close(h)
    return low == "lo" and high == "hi"


def chip_label(num):
    import lgpio

    label = ""
    try:
        h = lgpio.gpiochip_open(num)
        try:
            label = str(lgpio.gpio_get_chip_info(h))
        finally:
            lgpio.gpiochip_close(h)
    except Exception:
        pass
    return label.lower()


def find_gpio_chip():
    chips = []
    for dev in sorted(glob.glob("/dev/gpiochip*")):
        num = dev.replace("/dev/gpiochip", "")
        if num.isdigit():
            chips.append(int(num))

    if len(chips) == 0:
        raise RuntimeError("no gpiochip found, is this a Pi?")

    if shutil.which("pinctrl"):
        for num in chips:
            if chip_works(num):
                print(f"[gpio] using gpiochip{num}")
                return num
        print("[gpio] none of the chips moved the test pin")
    else:
        print("[gpio] pinctrl isn't installed so I can't check which chip is right")

    for num in chips:
        label = chip_label(num)
        if "rp1" in label or "bcm2" in label:
            print(f"[gpio] going with gpiochip{num} because of its label, check with --test-motor")
            return num

    print(f"[gpio] guessing gpiochip{chips[0]}, check with --test-motor")
    return chips[0]


def home_tray(read_home, drive, halt, direction, timeout, poll=0.001, settle=0.0,
              clock=time.monotonic, rest=time.sleep):
    if read_home():
        return "already"

    result = "timeout"
    drive(direction)
    give_up = clock() + timeout
    try:
        while clock() < give_up:
            if read_home():
                result = "home"
                break
            rest(poll)
    finally:
        halt()

    if result == "home" and settle:
        rest(settle)
    return result


def find_home(read_home, drive, halt, timeout, **kwargs):
    if read_home():
        return "already"
    first_try = timeout / 4
    result = home_tray(read_home, drive, halt, "left", first_try, **kwargs)
    if result == "timeout":
        result = home_tray(read_home, drive, halt, "right", timeout - first_try, **kwargs)
    return result


class HomeSensor:
    def __init__(self, cfg, handle=None, lgpio_module=None):
        self.cfg = cfg
        self.pin = cfg.home_sensor_gpio
        self.handle = handle
        self.lgpio = lgpio_module
        self.available = False

        if self.pin <= 0 or handle is None or lgpio_module is None:
            return

        if cfg.home_active_low:
            pull = lgpio_module.SET_PULL_UP
        else:
            pull = lgpio_module.SET_PULL_DOWN
        try:
            lgpio_module.gpio_claim_input(handle, self.pin, pull)
            self.available = True
            print(f"[home] level sensor on GPIO{self.pin}")
        except Exception as e:
            print(f"[home] couldn't use GPIO{self.pin} ({e}), using timed returns", file=sys.stderr)

    def at_home(self):
        if not self.available:
            return False
        try:
            level = self.lgpio.gpio_read(self.handle, self.pin)
        except Exception:
            return False
        if self.cfg.home_active_low:
            return level == 0
        return level == 1


class MotorController:
    def __init__(self, cfg):
        import lgpio

        self._lgpio = lgpio
        self.cfg = cfg
        self.lock = threading.Lock()
        self.watchdog = None
        self.closed = False
        self.warned = False

        self.pin = cfg.motor_gpio
        self.pin2 = cfg.motor_in2_gpio
        self.ena = cfg.motor_ena_gpio
        self.pins = [self.pin]
        if self.pin2:
            self.pins.append(self.pin2)

        self.on_level = 1
        self.off_level = 0
        if cfg.motor_active_low:
            self.on_level = 0
            self.off_level = 1
        self.ena_on = 1
        if cfg.motor_ena_active_low:
            self.ena_on = 0

        if cfg.gpio_chip >= 0:
            self.chip = cfg.gpio_chip
        else:
            self.chip = find_gpio_chip()
        self.handle = lgpio.gpiochip_open(self.chip)

        if self.ena:
            lgpio.gpio_claim_output(self.handle, self.ena, self.ena_on)
            lgpio.gpio_write(self.handle, self.ena, self.ena_on)
        for p in self.pins:
            lgpio.gpio_claim_output(self.handle, p, self.off_level)
            self.write(p, self.off_level)

        print(f"[gpio] motor ready, pins {self.pins}, ENA {self.ena}")
        atexit.register(self.close)

    def write(self, pin, level):
        self._lgpio.gpio_write(self.handle, pin, level)

    def brake(self):
        for p in self.pins:
            self.write(p, self.off_level)

    def start_direction(self, direction):
        if direction != "left" and direction != "right":
            raise ValueError(f"bad direction {direction}")

        with self.lock:
            if self.closed:
                return
            self.brake()
            time.sleep(self.cfg.brake_settle_seconds)

            if not self.pin2:
                if direction == "left" and not self.warned:
                    self.warned = True
                    print("[gpio] IN2 isn't wired so it can only turn one way", file=sys.stderr)
                self.write(self.pin, self.on_level)
            elif direction == "right":
                self.write(self.pin2, self.off_level)
                self.write(self.pin, self.on_level)
            else:
                self.write(self.pin, self.off_level)
                self.write(self.pin2, self.on_level)
            print(f"[gpio] motor {direction}")

            self.watchdog = threading.Timer(self.cfg.motor_max_on_seconds, self.force_off)
            self.watchdog.daemon = True
            self.watchdog.start()

    def stop(self):
        with self.lock:
            if self.closed:
                return
            self.brake()
            if self.watchdog is not None:
                self.watchdog.cancel()
                self.watchdog = None

    def force_off(self):
        print("[gpio] motor was on too long, forcing it off", file=sys.stderr)
        with self.lock:
            if not self.closed:
                self.brake()

    def run_for(self, seconds, direction="right"):
        try:
            self.start_direction(direction)
            time.sleep(seconds)
        finally:
            self.stop()

    def close(self):
        if self.closed:
            return
        try:
            if self.watchdog is not None:
                self.watchdog.cancel()
            self.brake()
            if self.ena:
                self.write(self.ena, 1 - self.ena_on)
        except Exception as e:
            print(f"[gpio] error while stopping: {e}", file=sys.stderr)
        self.closed = True

        used = list(self.pins)
        if self.ena:
            used.append(self.ena)
        for p in used:
            try:
                self._lgpio.gpio_free(self.handle, p)
            except Exception:
                pass
        try:
            self._lgpio.gpiochip_close(self.handle)
        except Exception:
            pass
        print("[gpio] motor off")
