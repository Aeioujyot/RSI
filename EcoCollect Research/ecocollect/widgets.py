import sys
import threading
import time

import cv2
import numpy as np
from PIL import Image, ImageDraw, ImageFont

import theme
from config import HERE

class Button:
    def __init__(self, key, label, sublabel, colour, x, y, w, h):
        self.key = key
        self.label = label
        self.sublabel = sublabel
        self.colour = colour
        self.rect = (x, y, w, h)
        self.pressed_at = 0.0
        self.held = False

    def contains(self, px, py):
        x, y, w, h = self.rect
        return x <= px <= x + w and y <= py <= y + h

    def flash(self):
        self.pressed_at = time.monotonic()

    @property
    def lit(self):
        return self.held or (time.monotonic() - self.pressed_at < 0.25)


class TouchInput:
    DEBOUNCE = 0.4
    HOLD_GAP = 0.45
    HOLD_PIXELS = 60
    _last_up = None
    _last_up_at = 0.0
    canvas_w = 0
    canvas_h = 0

    def __init__(self, window, canvas_w=0, canvas_h=0):
        self.window = window
        self.canvas_w = canvas_w
        self.canvas_h = canvas_h
        self._down = None
        self._down_at = 0.0
        self._last_up = None
        self._last_up_at = 0.0
        self._release = None
        self._last_activation = 0.0
        self._lock = threading.Lock()
        self.available = False
        try:
            cv2.setMouseCallback(window, self._on_mouse)
            self.available = True
        except cv2.error as e:
            print(f"[ui] no touch input ({e})", file=sys.stderr)

    def to_canvas(self, x, y):
        if self.canvas_w == 0 or self.canvas_h == 0:
            return x, y
        try:
            rect = cv2.getWindowImageRect(self.window)
        except Exception:
            return x, y
        win_w = rect[2]
        win_h = rect[3]
        if win_w <= 0 or win_h <= 0:
            return x, y
        if win_w == self.canvas_w and win_h == self.canvas_h:
            return x, y
        cx = round(x * self.canvas_w / win_w)
        cy = round(y * self.canvas_h / win_h)
        cx = min(max(cx, 0), self.canvas_w - 1)
        cy = min(max(cy, 0), self.canvas_h - 1)
        return cx, cy

    def _on_mouse(self, event, x, y, flags, param):
        x, y = self.to_canvas(x, y)
        now = time.monotonic()
        with self._lock:
            if event == cv2.EVENT_LBUTTONDOWN:
                same_press = False
                if self._last_up is not None and now - self._last_up_at <= self.HOLD_GAP:
                    dx = abs(x - self._last_up[0])
                    dy = abs(y - self._last_up[1])
                    same_press = dx <= self.HOLD_PIXELS and dy <= self.HOLD_PIXELS
                self._down = (x, y)
                if not same_press:
                    self._down_at = now
            elif event == cv2.EVENT_LBUTTONUP and self._down is not None:
                self._release = (self._down, (x, y))
                self._last_up = (x, y)
                self._last_up_at = now
                self._down = None

    def held(self):
        with self._lock:
            if self._down is None:
                return None
            return self._down, time.monotonic() - self._down_at

    def pressing(self):
        with self._lock:
            return self._down

    def peek_press(self):
        with self._lock:
            if self._release is None:
                return None
            return self._release[0]

    def take_release(self):
        now = time.monotonic()
        with self._lock:
            pair, self._release = self._release, None
            if pair is None:
                return None
            if now - self._last_activation < self.DEBOUNCE:
                return None
            self._last_activation = now
            return pair

    def clear(self):
        with self._lock:
            self._down = None
            self._release = None
            self._last_up = None
            self._last_up_at = 0.0


class Renderer:
    def __init__(self, width, height):
        self.w = width
        self.h = height
        self.fonts = {}

    def s(self, value):
        return max(1, int(round(value * self.h / 600)))

    def font(self, size, bold):
        key = (size, bold)
        if key not in self.fonts:
            name = "Barlow-Medium.ttf"
            if bold:
                name = "Barlow-Bold.ttf"
            self.fonts[key] = ImageFont.truetype(str(HERE / "fonts" / name), size)
        return self.fonts[key]

    def blank(self, colour):
        canvas = np.zeros((self.h, self.w, 3), dtype=np.uint8)
        canvas[:] = colour
        return canvas

    def width(self, msg, size, bold=True):
        return int(self.font(size, bold).getlength(msg))

    def text(self, canvas, msg, x, y, size, colour=theme.BLACK, bold=True, align="left"):
        font = self.font(size, bold)
        if align == "center":
            x -= self.width(msg, size, bold) // 2
        if align == "right":
            x -= self.width(msg, size, bold)

        left = max(0, x - 4)
        top = max(0, y)
        area = canvas[top:y + int(size * 1.4), left:x + self.width(msg, size, bold) + 4]
        if area.size == 0:
            return
        image = Image.fromarray(area[:, :, ::-1].copy())
        ImageDraw.Draw(image).text((x - left, y - top), msg, font=font, fill=colour[::-1])
        area[:] = np.array(image)[:, :, ::-1]

    def wrap(self, msg, size, width, bold=True):
        lines = []
        line = ""
        for word in msg.split():
            longer = (line + " " + word).strip()
            if line != "" and self.width(longer, size, bold) > width:
                lines.append(line)
                line = word
            else:
                line = longer
        lines.append(line)
        return lines

    def paragraph(self, canvas, msg, x, y, width, size, colour=theme.BLACK, bold=True, spacing=1.12):
        for line in self.wrap(msg, size, width, bold):
            self.text(canvas, line, x, y, size, colour, bold)
            y += int(size * spacing)
        return y

    def box(self, canvas, x, y, w, h, colour, radius=8):
        r = self.s(radius)
        cv2.rectangle(canvas, (x + r, y), (x + w - r, y + h), colour, -1)
        cv2.rectangle(canvas, (x, y + r), (x + w, y + h - r), colour, -1)
        for cx in (x + r, x + w - r):
            for cy in (y + r, y + h - r):
                cv2.circle(canvas, (cx, cy), r, colour, -1, cv2.LINE_AA)

    def fit(self, canvas, img, x, y, w, h):
        ih, iw = img.shape[:2]
        scale = min(w / iw, h / ih)
        nw = int(iw * scale)
        nh = int(ih * scale)
        x += (w - nw) // 2
        y += (h - nh) // 2
        canvas[y:y + nh, x:x + nw] = cv2.resize(img, (nw, nh), interpolation=cv2.INTER_AREA)
        return x, y, nw, nh
