import csv
import json
import sys
import time
from datetime import datetime
from pathlib import Path

import cv2

from config import RECYCLABLE


class Totals:
    def __init__(self, path):
        self.path = Path(path)
        self.items = 0
        self.recycled = 0
        if not self.path.is_file():
            return
        try:
            with open(self.path) as f:
                data = json.load(f)
            self.items = int(data.get("items", 0))
            self.recycled = int(data.get("recycled", 0))
        except (OSError, ValueError, TypeError) as e:
            print(f"[stats] couldn't read {self.path} ({e}), starting at 0")

    def record(self, category):
        self.items += 1
        if category == RECYCLABLE:
            self.recycled += 1
        try:
            with open(self.path, "w") as f:
                json.dump({"items": self.items, "recycled": self.recycled}, f)
        except OSError as e:
            print(f"[stats] couldn't write {self.path}: {e}", file=sys.stderr)


class EventLog:
    HEADER = ["timestamp", "label", "confidence", "category", "runner_up", "runner_up_confidence"]

    def __init__(self, path):
        is_new = not Path(path).exists()
        self.file = open(path, "a", newline="")
        self.writer = csv.writer(self.file)
        if is_new:
            self.writer.writerow(self.HEADER)
            self.file.flush()

    def write(self, label, conf, category, runner_up, runner_up_conf):
        now = datetime.now().isoformat(timespec="seconds")
        self.writer.writerow([now, label, f"{conf:.4f}", category, runner_up, f"{runner_up_conf:.4f}"])
        self.file.flush()

    def close(self):
        self.file.close()


class FeedbackLog:
    HEADER = ["image", "age_band", "human_guess", "prediction", "correct",
              "agreed", "item", "confidence", "when"]

    def __init__(self, cfg):
        self.dir = Path(cfg.feedback_dir)
        self.csv_path = self.dir / "labels.csv"
        self.enabled = cfg.feedback_enabled
        self.rows = 0
        self.pending = None
        if not self.enabled:
            return
        try:
            (self.dir / "images").mkdir(parents=True, exist_ok=True)
            self.open_table()
        except OSError as e:
            print(f"[feedback] can't write to {self.dir}: {e}", file=sys.stderr)
            self.enabled = False

    def open_table(self):
        if self.csv_path.exists():
            with open(self.csv_path, newline="") as f:
                existing = list(csv.reader(f))
            if len(existing) == 0:
                return
            if existing[0] == self.HEADER:
                self.rows = len(existing) - 1
                return
            stamp = time.strftime("%Y%m%d-%H%M%S")
            old = self.dir / f"labels-before-{stamp}.csv"
            self.csv_path.rename(old)
            print(f"[feedback] columns changed, old table is now {old.name}", file=sys.stderr)

        with open(self.csv_path, "w", newline="") as f:
            csv.writer(f).writerow(self.HEADER)

    @staticmethod
    def same_words(guess):
        if guess == "recycling" or guess == "recycle":
            return "recycle"
        if guess == "landfill" or guess == "trash":
            return "trash"
        return ""

    def hold(self, bgr, stream, label, confidence, age_band="", human_guess=""):
        if not self.enabled or bgr is None:
            return
        name = time.strftime("%Y%m%d-%H%M%S") + f"-{self.rows + 1:05d}.jpg"
        try:
            cv2.imwrite(str(self.dir / "images" / name), bgr, [cv2.IMWRITE_JPEG_QUALITY, 92])
        except Exception as e:
            print(f"[feedback] couldn't save the picture: {e}", file=sys.stderr)
            return

        prediction = "trash"
        if stream == RECYCLABLE:
            prediction = "recycle"
        self.pending = {
            "image": "images/" + name,
            "age": age_band,
            "guess": self.same_words(human_guess),
            "prediction": prediction,
            "item": label,
            "confidence": confidence,
        }

    def answer(self, correct):
        if not self.enabled or self.pending is None:
            return False
        p = self.pending
        self.pending = None

        agreed = ""
        if p["guess"] != "":
            if p["guess"] == p["prediction"]:
                agreed = "yes"
            else:
                agreed = "no"
        correct_word = "yes" if correct else "no"
        when = time.strftime("%Y-%m-%d %H:%M:%S")
        row = [p["image"], p["age"], p["guess"], p["prediction"], correct_word,
               agreed, p["item"], f"{p['confidence']:.3f}", when]
        try:
            with open(self.csv_path, "a", newline="") as f:
                csv.writer(f).writerow(row)
        except OSError as e:
            print(f"[feedback] couldn't save the answer: {e}", file=sys.stderr)
            return False
        self.rows += 1
        print(f"[feedback] {p['prediction']} correct={correct_word} ({self.rows} total)")
        return True

    def discard(self):
        self.pending = None


class DatasetRecorder:
    def __init__(self, cfg):
        self.cfg = cfg
        self.root = Path(cfg.dataset_dir)
        self.enabled = cfg.save_dataset
        self.count = 0
        if not self.enabled:
            return
        try:
            (self.root / "recycling").mkdir(parents=True, exist_ok=True)
            (self.root / "landfill").mkdir(parents=True, exist_ok=True)
            index = self.root / "labels.csv"
            is_new = not index.exists()
            self.file = open(index, "a", newline="")
            self.writer = csv.writer(self.file)
            if is_new:
                self.writer.writerow(["timestamp", "label", "path"])
                self.file.flush()
            self.count = len(list(self.root.rglob("*.jpg")))
            print(f"[dataset] {self.count} images in {self.root}")
        except OSError as e:
            print(f"[dataset] can't write to {self.root}: {e}", file=sys.stderr)
            self.enabled = False

    def save(self, frame, label):
        if not self.enabled or frame is None:
            return
        now = datetime.now()
        name = now.strftime("%Y-%m-%dT%H-%M-%S") + f"_{self.count:06d}.jpg"
        try:
            cv2.imwrite(str(self.root / label / name), frame,
                        [cv2.IMWRITE_JPEG_QUALITY, self.cfg.dataset_quality])
            self.writer.writerow([now.isoformat(timespec="seconds"), label, label + "/" + name])
            self.file.flush()
            self.count += 1
            self.delete_old()
        except (OSError, ValueError) as e:
            print(f"[dataset] couldn't save image: {e}", file=sys.stderr)

    def delete_old(self):
        most = self.cfg.dataset_max_images
        if most <= 0:
            return
        images = list(self.root.rglob("*.jpg"))
        images.sort(key=lambda p: p.stat().st_mtime)
        while len(images) > most:
            oldest = images.pop(0)
            try:
                oldest.unlink()
            except OSError:
                pass

    def close(self):
        if self.enabled:
            self.file.close()
