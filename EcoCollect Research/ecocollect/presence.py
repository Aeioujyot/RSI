import cv2
import numpy as np


class PresenceDetector:
    PIXEL_DELTA = 18.0
    SENSITIVE_FLOOR = 6.0
    ANY_CHANGE_FLOOR = 3.0

    def __init__(self, cfg):
        self.cfg = cfg
        self.pixel_floor = self.PIXEL_DELTA
        if cfg.adaptive_pixel_cutoff:
            self.pixel_floor = self.SENSITIVE_FLOOR
        if cfg.trigger_on_any_change:
            self.pixel_floor = self.ANY_CHANGE_FLOOR
        self.reset()

    def reset(self):
        self.baseline = None
        self.frames = 0
        self.prev = None
        self.still = 0
        self.present_run = 0
        self._noise = None
        self.noise_samples = []

    def thumb(self, bgr):
        small = cv2.resize(bgr, (80, 60), interpolation=cv2.INTER_AREA)
        return cv2.cvtColor(small, cv2.COLOR_BGR2GRAY)

    def percent_changed(self, gray):
        a = gray.astype(np.float32)
        b = self.baseline.astype(np.float32)
        a = a - a.mean()
        b = b - b.mean()
        delta = np.abs(a - b)

        cutoff = float(np.median(delta)) * 5
        if cutoff > self.PIXEL_DELTA:
            cutoff = self.PIXEL_DELTA
        if cutoff < self.pixel_floor:
            cutoff = self.pixel_floor

        changed = np.count_nonzero(delta > cutoff)
        return 100.0 * changed / delta.size

    def calibrated_threshold(self):
        cfg = self.cfg
        if cfg.trigger_on_any_change:
            if self._noise is None:
                return cfg.any_change_floor
            return max(cfg.any_change_floor, self._noise * 1.5)

        if cfg.auto_presence and self._noise is not None:
            t = self._noise * cfg.auto_presence_margin
            t = max(t, cfg.auto_presence_floor)
            return min(t, cfg.presence_threshold)
        return cfg.presence_threshold

    def learn_noise(self, diff):
        self.noise_samples.append(diff)
        if len(self.noise_samples) < self.cfg.noise_frames:
            return
        ordered = sorted(self.noise_samples)
        self._noise = ordered[int(len(ordered) * 0.9)]
        print(f"[presence] noise {self._noise:.2f}%, threshold {self.calibrated_threshold():.2f}%")

    def update(self, bgr):
        cfg = self.cfg
        gray = self.thumb(bgr)

        if self.baseline is None:
            self.baseline = gray.astype(np.float32)
            self.frames = 1
            self.prev = gray
            return False, False, 0.0

        if self.frames < cfg.baseline_frames:
            self.baseline = 0.85 * self.baseline + 0.15 * gray
            self.frames += 1
            self.prev = gray
            return False, False, 0.0

        diff = self.percent_changed(gray)
        motion = float(np.mean(cv2.absdiff(gray, self.prev)))
        self.prev = gray

        if cfg.auto_presence and self._noise is None:
            self.learn_noise(diff)

        if diff < self.calibrated_threshold():
            self.present_run = 0
            self.still = 0
            rate = cfg.baseline_adapt_rate
            self.baseline = (1 - rate) * self.baseline + rate * gray
            return False, False, diff

        self.present_run += 1
        if self.present_run > cfg.stuck_frames:
            print("[presence] chute has been different for too long, relearning it")
            self.reset()
            return False, False, diff

        if motion < cfg.stability_mad_threshold:
            self.still += 1
        else:
            self.still = 0

        if cfg.trigger_on_any_change:
            return True, True, diff

        settled = False
        if self.present_run >= cfg.significant_hold_frames:
            if self.still >= cfg.require_stable_frames:
                settled = True
        return True, settled, diff
