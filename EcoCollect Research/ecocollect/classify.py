import base64
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

import cv2
import numpy as np

from config import HERE, RECYCLABLE, SETTINGS_DIR, TRASH

SORTING_PROMPT = (HERE / "prompt.txt").read_text()

DIRTY = [
    "greasy", "food-covered", "food covered", "food-soiled", "food soiled", "half-eaten",
    "half eaten", "uneaten", "contaminated", "dirty", "soiled", "leftover", "full of", "with food",
]

PLASTIC_FILM = [
    "plastic bag", "shopping bag", "grocery bag", "bin bag", "bin liner", "cling film",
    "plastic film", "plastic wrap", "shrink wrap", "bubble wrap", "ziploc", "zip lock",
    "sandwich bag",
]

CONTAINERS = [
    "pizza box", "food tray", "lunch tray", "food container", "food box", "coffee cup",
    "paper cup", "paper plate", "paper bowl", "paper tray", "drink carton", "juice box",
    "milk carton", "food wrapper paper", "cereal box", "cracker box", "biscuit box",
    "cookie box", "pasta box", "egg carton", "shoe box",
]

LANDFILL_WORDS = [
    "wet wipe", "baby wipe", "rotten", "rotting", "mouldy", "moldy", "spoiled", "spoilt",
    "decayed", "decomposed", "half eaten", "half-eaten", "partially eaten", "nibbled",
    "egg shell", "fruit peel", "potato", "lettuce", "tomato", "onion", "salad", "rice", "pasta",
    "noodle", "yoghurt", "yogurt", "cheese", "butter", "soup", "sauce", "gravy", "cake",
    "cookie", "biscuit", "burrito", "taco", "pizza slice", "crust", "milk", "trash", "garbage",
    "waste", "food", "organic", "compost", "biological", "styrofoam", "foam", "polystyrene",
    "wrapper", "chip", "candy", "straw", "utensil", "cutlery", "diaper", "battery", "shoe",
    "clothes", "textile", "landfill", "non-recycl", "contaminated", "dirty", "peel", "banana",
    "apple", "core", "fruit", "vegetable", "sandwich", "pizza", "bread", "meat", "bone",
    "eggshell", "coffee ground", "teabag", "tea bag", "leftover", "scrap", "biodegrad",
    "plant-based", "plant based", "bagasse", "pla ", "rubbish", "refuse", "litter", "misc",
    "unrecycl", "cigarette", "cigar", "butt", "vape", "lighter", "gum",
]

RECYCLING_WORDS = [
    "tissue", "napkin", "paper towel", "kitchen roll", "kitchen towel", "toilet paper",
    "toilet roll", "kleenex", "facial tissue", "receipt", "sticky note", "post-it", "wax paper",
    "waxed paper", "parchment paper", "baking paper", "wrapping paper", "envelope", "notebook",
    "sheet of paper", "plastic", "bottle", "pet", "hdpe", "can", "aluminum", "aluminium",
    "metal", "tin", "glass", "paper", "cardboard", "carton", "newspaper", "magazine", "recycl",
]


def has_any(text, words):
    for w in words:
        if w in text:
            return True
    return False


def first_line(path):
    try:
        lines = Path(path).expanduser().read_text().strip().splitlines()
    except OSError:
        return ""
    if len(lines) == 0:
        return ""
    return lines[0].strip()


def top_prediction(payload):
    preds = payload.get("predictions") or []
    pairs = []
    if isinstance(preds, dict):
        for name in preds:
            pairs.append((name, float(preds[name].get("confidence", 0))))
    else:
        for p in preds:
            pairs.append((str(p.get("class", "")), float(p.get("confidence", 0))))

    best_name = ""
    best_conf = 0.0
    for name, conf in pairs:
        if conf > best_conf:
            best_name = name
            best_conf = conf
    return best_name, best_conf


class Classifier:
    tag = "cloud"

    def __init__(self, cfg):
        self.cfg = cfg
        self.api_key = self.find_key()
        self.enabled = self.api_key != ""
        self.last_error = ""
        self.calls = 0
        self.failures = 0

    def crop_to_subject(self, bgr, background):
        if background is None or not self.cfg.crop_to_item:
            return bgr
        if background.shape != bgr.shape:
            return bgr

        a = cv2.cvtColor(bgr, cv2.COLOR_BGR2GRAY).astype(np.float32)
        b = cv2.cvtColor(background, cv2.COLOR_BGR2GRAY).astype(np.float32)
        diff = np.abs((a - a.mean()) - (b - b.mean()))
        cutoff = max(8.0, float(np.median(diff)) * 4)

        mask = (diff > cutoff).astype(np.uint8) * 255
        mask = cv2.morphologyEx(mask, cv2.MORPH_OPEN, np.ones((5, 5), np.uint8))
        mask = cv2.dilate(mask, np.ones((9, 9), np.uint8), iterations=2)
        contours, _ = cv2.findContours(mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)

        biggest = None
        biggest_area = 0
        for c in contours:
            area = cv2.contourArea(c)
            if area > biggest_area:
                biggest = c
                biggest_area = area
        h, w = bgr.shape[:2]
        if biggest is None or biggest_area < w * h * 0.002:
            return bgr

        x, y, cw, ch = cv2.boundingRect(biggest)
        px = int(cw * self.cfg.crop_padding)
        py = int(ch * self.cfg.crop_padding)
        left = max(0, x - px)
        top = max(0, y - py)
        right = min(w, x + cw + px)
        bottom = min(h, y + ch + py)
        if right - left < 32 or bottom - top < 32:
            return bgr
        return bgr[top:bottom, left:right]

    def _downscale(self, bgr, longest_edge=640):
        h, w = bgr.shape[:2]
        if max(h, w) <= longest_edge:
            return bgr
        scale = longest_edge / max(h, w)
        return cv2.resize(bgr, (int(w * scale), int(h * scale)), interpolation=cv2.INTER_AREA)

    def to_base64(self, bgr, size, quality):
        small = self._downscale(bgr, size)
        ok, buf = cv2.imencode(".jpg", small, [cv2.IMWRITE_JPEG_QUALITY, quality])
        if not ok:
            raise RuntimeError("jpeg encode failed")
        return base64.b64encode(buf.tobytes())

    def classify(self, bgr, probe=False, background=None):
        if not self.enabled:
            return None
        try:
            if not probe:
                bgr = self.crop_to_subject(bgr, background)
            answer = self.ask(bgr, probe)
        except Exception as e:
            self.last_error = str(e)
            if isinstance(e, urllib.error.HTTPError):
                self.last_error = f"HTTP {e.code}"
            if not probe:
                self.failures += 1
            return None
        if not probe:
            self.calls += 1
        self.last_error = ""
        return answer

    def check(self):
        if not self.enabled:
            return False
        blank = np.full((64, 64, 3), 200, dtype=np.uint8)
        self.classify(blank, probe=True)
        if self.last_error != "":
            print(f"[{self.tag}] startup check failed: {self.last_error}", file=sys.stderr)
            if "404" in self.last_error:
                print("that model id doesn't exist, try --probe-model", file=sys.stderr)
            return False
        print(f"[{self.tag}] connected")
        return True


class CloudClassifier(Classifier):
    ENDPOINTS = ["https://serverless.roboflow.com", "https://detect.roboflow.com"]
    MODEL_FILE = SETTINGS_DIR / "model.txt"

    def __init__(self, cfg):
        super().__init__(cfg)
        self.model_id = cfg.roboflow_model
        self.endpoint = ""
        self.fallbacks = []
        for m in cfg.roboflow_fallbacks.split(","):
            if m.strip() != "":
                self.fallbacks.append(m.strip())
        if not self.enabled:
            print("[cloud] no key, set ROBOFLOW_API_KEY or make "
                  f"{SETTINGS_DIR}/roboflow.key", file=sys.stderr)

    def find_key(self):
        key = os.environ.get("ROBOFLOW_API_KEY", "").strip()
        if key == "" and self.cfg.roboflow_key_file:
            key = first_line(self.cfg.roboflow_key_file)
        if key == "":
            key = first_line(SETTINGS_DIR / "roboflow.key")
        return key

    @classmethod
    def saved_model(cls):
        return first_line(cls.MODEL_FILE)

    @classmethod
    def save_model(cls, model_id):
        try:
            cls.MODEL_FILE.parent.mkdir(parents=True, exist_ok=True)
            cls.MODEL_FILE.write_text(model_id.strip() + "\n")
        except OSError as e:
            print(f"[cloud] couldn't save the model id: {e}", file=sys.stderr)

    @staticmethod
    def bar_for(stream, cfg):
        if stream == RECYCLABLE:
            return max(cfg.cloud_min_confidence, cfg.recycle_min_confidence)
        return cfg.cloud_min_confidence

    @staticmethod
    def route(label):
        label = label.lower().replace("_", " ")
        if has_any(label, DIRTY):
            return TRASH
        if has_any(label, PLASTIC_FILM):
            return TRASH
        if has_any(label, CONTAINERS):
            return RECYCLABLE
        if has_any(label, LANDFILL_WORDS):
            return TRASH
        if has_any(label, RECYCLING_WORDS):
            return RECYCLABLE
        return None

    def ask(self, bgr, probe):
        body = self.to_base64(bgr, 640, 80)
        payload = self._post(body)
        if probe or len(self.fallbacks) == 0:
            return self._interpret(payload)

        name, conf = top_prediction(payload)
        if not self.cfg.ensemble and conf > 0:
            return self._interpret(payload)

        other = self._try_fallbacks(body, stop_early=not self.cfg.ensemble)
        if other is not None:
            other_name, other_conf = top_prediction(other)
            mine = self.route(name)
            theirs = self.route(other_name)
            if self.cfg.require_agreement and mine and theirs and mine != theirs:
                print(f"[cloud] models disagree, {name} vs {other_name}")
                return None
            if other_conf > conf:
                payload = other
        return self._interpret(payload)

    def _try_fallbacks(self, body, stop_early=True):
        main_model = self.model_id
        best = None
        best_conf = 0.0
        for m in self.fallbacks:
            if m == main_model:
                continue
            self.model_id = m
            try:
                payload = self._post(body)
            except Exception:
                continue
            finally:
                self.model_id = main_model
            if stop_early and payload.get("predictions"):
                return payload
            conf = top_prediction(payload)[1]
            if conf > best_conf:
                best = payload
                best_conf = conf
        return best

    def _post(self, body):
        if self.endpoint != "":
            urls = [self.endpoint]
        else:
            urls = self.ENDPOINTS

        error = None
        for base in urls:
            url = base + "/" + self.model_id
            url += "?api_key=" + urllib.parse.quote(self.api_key)
            url += "&confidence=" + str(int(self.cfg.cloud_server_floor * 100))
            req = urllib.request.Request(
                url, data=body, headers={"Content-Type": "application/x-www-form-urlencoded"})
            try:
                with urllib.request.urlopen(req, timeout=self.cfg.cloud_timeout) as resp:
                    data = json.loads(resp.read().decode())
                self.endpoint = base
                return data
            except urllib.error.HTTPError as e:
                if e.code != 404:
                    raise
                self.endpoint = ""
                error = e
        raise error

    def _interpret(self, payload):
        name, conf = top_prediction(payload)
        if name == "" and payload.get("top"):
            name = str(payload["top"])
            conf = float(payload.get("confidence", 0))
        if name == "":
            return None
        stream = self.route(name)
        if stream is None:
            print(f"[cloud] don't know where '{name}' goes", file=sys.stderr)
            return None
        return stream, name, conf

    def raw_predictions(self, bgr):
        return self._post(self.to_base64(bgr, 640, 80))


class VisionClassifier(Classifier):
    tag = "vision"
    ENDPOINT = "https://api.anthropic.com/v1/messages"
    MODELS = {
        "haiku": "claude-haiku-4-5-20251001",
        "sonnet": "claude-sonnet-4-6",
    }

    def __init__(self, cfg):
        super().__init__(cfg)
        if not self.enabled:
            print("[vision] no key, set ANTHROPIC_API_KEY or make "
                  f"{SETTINGS_DIR}/anthropic.key", file=sys.stderr)

    def find_key(self):
        key = os.environ.get("ANTHROPIC_API_KEY", "").strip()
        if key == "":
            key = first_line(SETTINGS_DIR / "anthropic.key")
        return key

    def model_id(self):
        name = self.cfg.vision_model
        if name in self.MODELS:
            return self.MODELS[name]
        return name

    def ask(self, bgr, probe):
        picture = self.to_base64(bgr, self.cfg.vision_image_px, 82).decode()
        image = {
            "type": "image",
            "source": {"type": "base64", "media_type": "image/jpeg", "data": picture},
        }
        question = {"type": "text", "text": SORTING_PROMPT}
        payload = {
            "model": self.model_id(),
            "max_tokens": 200,
            "messages": [{"role": "user", "content": [image, question]}],
        }
        headers = {
            "content-type": "application/json",
            "x-api-key": self.api_key,
            "anthropic-version": "2023-06-01",
        }
        req = urllib.request.Request(self.ENDPOINT, data=json.dumps(payload).encode(), headers=headers)
        with urllib.request.urlopen(req, timeout=self.cfg.cloud_timeout) as resp:
            body = json.loads(resp.read().decode())
        return self.interpret(body)

    @staticmethod
    def interpret(body):
        text = ""
        for block in body.get("content", []):
            if block.get("type") == "text":
                text += block.get("text", "")

        start = text.find("{")
        end = text.rfind("}")
        if start == -1 or end < start:
            return None
        try:
            data = json.loads(text[start:end + 1])
        except json.JSONDecodeError:
            return None

        where = str(data.get("bin", "")).strip().lower()
        if where == "recycling":
            stream = RECYCLABLE
        elif where == "landfill":
            stream = TRASH
        else:
            return None

        item = str(data.get("item", "")).strip()
        if item == "":
            item = "item"
        try:
            conf = float(data.get("confidence", 0))
        except (TypeError, ValueError):
            conf = 0.0
        if conf < 0:
            conf = 0.0
        if conf > 1:
            conf = 1.0
        return stream, item, conf

    def raw_predictions(self, bgr):
        answer = self.classify(bgr)
        if answer is None:
            return {"predictions": []}
        return {"predictions": [{"class": answer[1], "confidence": answer[2]}]}


def make_classifier(cfg):
    if cfg.backend == "vision":
        return VisionClassifier(cfg)
    return CloudClassifier(cfg)
