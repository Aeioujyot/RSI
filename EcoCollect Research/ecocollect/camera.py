import json
import os
import sys
import time
from pathlib import Path

import cv2

from config import SETTINGS_DIR

NO_CAMERA = """no camera found
  try: rpicam-hello --list-cameras
  if that's empty too, /boot/firmware/config.txt needs
      camera_auto_detect=0
      dtoverlay=imx519,cam0   (or cam1)
  then reboot and reseat the ribbon cable"""


def sharpness(bgr):
    gray = cv2.cvtColor(bgr, cv2.COLOR_BGR2GRAY)
    return float(cv2.Laplacian(gray, cv2.CV_64F).var())


def middle(bgr):
    h, w = bgr.shape[:2]
    return bgr[h // 4:3 * h // 4, w // 4:3 * w // 4]


def to_cm(dioptres):
    if dioptres <= 0.05:
        return "inf"
    return f"{100 / dioptres:.0f}cm"


def build_af_tuning(quiet=False):
    def fail(msg):
        if not quiet:
            print(f"[fix] {msg}")
        return None

    folder = Path("/usr/share/libcamera/ipa/rpi/pisp")
    if not folder.is_dir():
        folder = Path("/usr/share/libcamera/ipa/rpi/vc4")
    if not folder.is_dir():
        return fail("can't find the libcamera tuning folder")

    try:
        with open(folder / "imx519.json") as f:
            tuning = json.load(f)
        with open(folder / "imx708.json") as f:
            donor = json.load(f)
    except (OSError, ValueError) as e:
        return fail(f"couldn't read the tuning files: {e}")

    if not isinstance(tuning.get("algorithms"), list):
        return fail("imx519.json doesn't look right, not touching it")
    for block in tuning["algorithms"]:
        if "rpi.af" in block:
            return fail("imx519.json already has autofocus in it")

    af = None
    for block in donor.get("algorithms", []):
        if "rpi.af" in block and af is None:
            af = block
    if af is None:
        return fail("imx708.json has no autofocus block to copy")

    tuning["algorithms"].append(af)
    out = Path.home() / "imx519_af.json"
    try:
        with open(out, "w") as f:
            json.dump(tuning, f, indent=2)
    except OSError as e:
        return fail(f"couldn't write {out}: {e}")
    if not quiet:
        print(f"[fix] wrote {out}")
    return out


class ChuteCamera:
    TUNING_FILES = [
        Path.home() / "imx519_af.json",
        Path("/usr/share/libcamera/ipa/rpi/pisp/imx519_af.json"),
    ]
    FOCUS_FILE = SETTINGS_DIR / "focus.json"

    @classmethod
    def saved_focus(cls):
        try:
            data = json.loads(cls.FOCUS_FILE.read_text())
            value = float(data["lens_position"])
        except Exception:
            return None
        if value <= 0:
            return None
        return value

    @classmethod
    def save_focus(cls, dioptres, score=0.0):
        data = {
            "lens_position": round(float(dioptres), 3),
            "sharpness": round(float(score), 1),
            "measured": time.strftime("%Y-%m-%d %H:%M:%S"),
        }
        try:
            cls.FOCUS_FILE.parent.mkdir(parents=True, exist_ok=True)
            cls.FOCUS_FILE.write_text(json.dumps(data, indent=2))
            print(f"[focus] saved {dioptres:.2f} to {cls.FOCUS_FILE}")
        except OSError as e:
            print(f"[focus] couldn't save: {e}", file=sys.stderr)

    def __init__(self, cfg):
        self.cfg = cfg
        self.load_tuning()

        from libcamera import controls
        from picamera2 import Picamera2

        self.controls = controls
        if len(Picamera2.global_camera_info()) == 0:
            raise RuntimeError(NO_CAMERA)
        self.picam2 = Picamera2()
        self.configure()
        self.picam2.start()
        time.sleep(0.5)

        self.full_crop = self.picam2.camera_properties.get("ScalerCropMaximum")
        self.set_zoom(cfg.zoom)

        focus = cfg.lens_position
        saved = self.saved_focus()
        if saved is not None and not cfg.lens_position_explicit:
            focus = saved
        self.set_focus(focus)
        if cfg.lock_exposure:
            self.lock_exposure()

    def load_tuning(self):
        if "LIBCAMERA_RPI_TUNING_FILE" in os.environ:
            return
        chosen = None
        for path in self.TUNING_FILES:
            if chosen is None and path.is_file():
                chosen = path
        if chosen is None:
            chosen = build_af_tuning()
        if chosen is None:
            print("[cam] no autofocus tuning file, the lens won't move", file=sys.stderr)
            return
        os.environ["LIBCAMERA_RPI_TUNING_FILE"] = str(chosen)

    def configure(self):
        cfg = self.cfg
        small = {"size": (cfg.frame_width, cfg.frame_height), "format": "RGB888"}
        big = {"size": (cfg.detail_width, cfg.detail_height), "format": "RGB888"}
        options = {"main": big, "lores": small, "buffer_count": cfg.buffer_count}
        try:
            options["raw"] = {"size": self.picam2.sensor_resolution}
        except Exception:
            pass

        self.two_streams = True
        try:
            self.picam2.configure(self.picam2.create_video_configuration(**options))
        except Exception as e:
            print(f"[cam] couldn't get two streams ({e}), using the small one", file=sys.stderr)
            self.two_streams = False
            del options["lores"]
            options["main"] = small
            self.picam2.configure(self.picam2.create_video_configuration(**options))

    def settled_lens(self, target, tries=12):
        got = None
        for i in range(tries):
            got = self.picam2.capture_metadata().get("LensPosition")
            if got is None:
                return None
            if abs(got - target) <= 0.15:
                break
        return float(got)

    def move_lens(self, dioptres):
        self.picam2.set_controls({
            "AfMode": self.controls.AfModeEnum.Manual,
            "LensPosition": float(dioptres),
        })
        return self.settled_lens(dioptres)

    def set_focus(self, dioptres):
        got = self.move_lens(dioptres)
        if got is None:
            print("[cam] lens isn't responding, run --fix-autofocus", file=sys.stderr)
        elif abs(got - dioptres) > 0.5:
            print(f"[cam] asked the lens for {dioptres:.2f} but it went to {got:.2f}, "
                  "run --focus-check", file=sys.stderr)
        else:
            print(f"[cam] focus {got:.2f} ({to_cm(got)})")

    def set_zoom(self, zoom):
        if not self.full_crop:
            return
        if zoom < 1:
            zoom = 1.0
        x, y, w, h = self.full_crop
        new_w = int(w / zoom)
        new_h = int(h / zoom)
        x += (w - new_w) // 2
        y += (h - new_h) // 2
        try:
            self.picam2.set_controls({"ScalerCrop": (x, y, new_w, new_h)})
        except Exception as e:
            print(f"[cam] couldn't set zoom: {e}", file=sys.stderr)

    def lock_exposure(self):
        self.picam2.set_controls({"AeEnable": True, "AwbEnable": True})
        time.sleep(self.cfg.ae_warmup_s)
        data = self.picam2.capture_metadata()
        exposure = int(data.get("ExposureTime", 8000))
        gain = float(data.get("AnalogueGain", 1.0))
        red, blue = data.get("ColourGains", (1.8, 1.8))
        self.picam2.set_controls({
            "AeEnable": False,
            "AwbEnable": False,
            "ExposureTime": exposure,
            "AnalogueGain": gain,
            "ColourGains": (float(red), float(blue)),
        })
        time.sleep(0.3)
        print(f"[cam] exposure locked at {exposure}us, gain {gain:.2f}")

    def capture_bgr(self):
        if self.two_streams:
            return self.picam2.capture_array("lores")
        return self.picam2.capture_array("main")

    def capture_detail(self, burst=1):
        if not self.two_streams:
            return self.capture_bgr()
        best = self.picam2.capture_array("main")
        if burst <= 1:
            return best
        best_score = sharpness(best)
        for i in range(burst - 1):
            frame = self.picam2.capture_array("main")
            score = sharpness(frame)
            if score > best_score:
                best = frame
                best_score = score
        return best

    def focus_sweep(self, low=0.0, high=15.0, step=0.5):
        results = []
        positions = set()
        pos = low
        while pos <= high:
            got = self.move_lens(pos)
            if got is not None:
                positions.add(round(got, 2))
            self.capture_bgr()
            score = sharpness(middle(self.capture_bgr()))
            results.append((score, pos))
            print(f"[focus] {pos:5.2f}  {to_cm(pos):>6}  {score:9.1f}")
            pos += step

        best_score, best_pos = max(results)
        worst_score = min(results)[0]
        print(f"[focus] best is {best_pos:.2f} ({to_cm(best_pos)}), sharpness {best_score:.1f}")
        if len(positions) <= 1:
            print("[focus] the lens never moved so I'm not saving that, run --focus-check")
            return best_pos
        if best_score - worst_score < best_score * 0.25:
            print("[focus] it barely changed, so focus probably isn't the problem. try --snapshot")
        if best_score < 60:
            print("[focus] still blurry at its best. too close, too dark, or nothing to focus on")
        self.save_focus(best_pos, best_score)
        self.set_focus(best_pos)
        return best_pos

    def close(self):
        try:
            self.picam2.stop()
            self.picam2.close()
        except Exception:
            pass
