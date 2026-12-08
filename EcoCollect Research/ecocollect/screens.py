import time
from pathlib import Path

import cv2

import drawings
import theme
from config import RECYCLABLE, TRASH
from slides import AttractDeck
from widgets import Button, Renderer, TouchInput


class KioskDisplay:
    AGE_BANDS = [
        ("u18", "Under\n18"),
        ("18_28", "18-28"),
        ("29_42", "29-42"),
        ("43_59", "43-59"),
        ("60p", "60+"),
    ]
    FEEDBACK_NOTICE = ("By responding, you agree to allow this image and feedback to be anonymized "
                       "and used for model training and research.")

    def __init__(self, cfg, headless=False):
        self.cfg = cfg
        self.headless = headless
        self.w, self.h = cfg.display_width, cfg.display_height
        self.r = Renderer(self.w, self.h)
        self.window = "EcoCollect"
        self.stats = {"items": 0, "recycled": 0}

        self.idle_images = self._load_idle_images()
        self.deck = AttractDeck(self)
        self._idle_index = 0
        self._idle_switched = time.monotonic()
        self._idle_from = None
        self._idle_from_at = 0.0

        self._last_state = None
        self._last_canvas = None
        self._transition_from = None
        self._transition_start = 0.0

        if not headless:
            cv2.namedWindow(self.window, cv2.WINDOW_NORMAL)
            if cfg.windowed:
                cv2.resizeWindow(self.window, self.w, self.h)
            else:
                cv2.setWindowProperty(self.window, cv2.WND_PROP_FULLSCREEN, cv2.WINDOW_FULLSCREEN)
            self.touch = TouchInput(self.window, self.w, self.h)
        else:
            self.touch = None

    def colour_for(self, category):
        if category == RECYCLABLE:
            return theme.RECYCLE
        return theme.LANDFILL

    def bin_name(self, category):
        if category == RECYCLABLE:
            return "Recycling"
        return "Landfill"

    def _load_idle_images(self):
        images = []
        folder = Path(self.cfg.screens_dir)
        if not folder.is_dir():
            return images
        for path in sorted(folder.iterdir()):
            if path.suffix.lower() not in [".jpg", ".jpeg", ".png", ".bmp"]:
                continue
            if path.name.lower().startswith("qr"):
                continue
            img = cv2.imread(str(path))
            if img is None:
                print(f"[ui] couldn't read {path}")
                continue
            canvas = self.r.blank(theme.BLACK)
            self.r.fit(canvas, img, 0, 0, self.w, self.h)
            images.append(canvas)
        if len(images) > 0:
            print(f"[ui] using {len(images)} slides from {folder}")
        return images

    def _slide(self, index):
        if self.idle_images:
            return self.idle_images[index].copy()
        return self.deck.render(index)

    def idle(self):
        source = self.idle_images if self.idle_images else self.deck
        now = time.monotonic()
        current = self._slide(self._idle_index)

        if now - self._idle_switched >= self.cfg.idle_seconds:
            self._idle_from = current
            self._idle_from_at = now
            self._idle_index = (self._idle_index + 1) % len(source)
            self._idle_switched = now
            current = self._slide(self._idle_index)

        if self._idle_from is not None:
            t = (now - self._idle_from_at) / self.cfg.transition_seconds
            if t < 1.0:
                alpha = t * t * (3 - 2 * t)
                return cv2.addWeighted(self._idle_from, 1 - alpha, current, alpha, 0)
            self._idle_from = None
        return current

    def draw_button(self, canvas, b, size, sub_size=0, pictures=()):
        r = self.r
        x, y, w, h = b.rect
        fill = b.colour
        ink = theme.WHITE
        if fill == theme.LIGHT or fill == theme.WHITE:
            ink = theme.BLACK
        if b.lit:
            fill = theme.YELLOW
            ink = theme.BLACK
        r.box(canvas, x, y, w, h, fill)

        lines = b.label.split("\n")
        line_h = int(r.s(size) * 1.1)
        total = line_h * len(lines)
        if sub_size > 0:
            total += r.s(10) + int(r.s(sub_size) * 1.3)
        if len(pictures) > 0:
            total += r.s(150)
        top = y + (h - total) // 2
        px = x + w // 2 - r.s(50) * (len(pictures) - 1)
        for picture in pictures:
            picture(canvas, px, top + r.s(62), r.s(130), ink, fill)
            px += r.s(100)
        if len(pictures) > 0:
            top += r.s(150)
        for line in lines:
            r.text(canvas, line, x + w // 2, top, r.s(size), ink, align="center")
            top += line_h
        if sub_size > 0:
            top += r.s(10)
            r.text(canvas, b.sublabel, x + w // 2, top, r.s(sub_size), ink, bold=False, align="center")

    def draw_timer(self, canvas, fraction, colour):
        fraction = min(max(fraction, 0.0), 1.0)
        end = int(self.w * fraction)
        if end > 0:
            canvas[self.h - self.r.s(10):, :end] = colour

    def draw_bin_buttons(self, canvas, buttons):
        self.draw_button(canvas, buttons[0], 60, 26, [drawings.bottle, drawings.can, drawings.paper])
        self.draw_button(canvas, buttons[1], 60, 26, [drawings.apple, drawings.bag])

    def splash(self, message, progress=0.0):
        r = self.r
        canvas = r.blank(theme.YELLOW)
        r.text(canvas, self.cfg.brand, r.s(56), r.s(196), r.s(110))
        r.text(canvas, message, r.s(56), r.s(330), r.s(34), bold=False)
        self.draw_timer(canvas, progress, theme.BLACK)
        return canvas

    def fault(self, headline, detail):
        r = self.r
        canvas = r.blank(theme.YELLOW)
        r.text(canvas, headline, r.s(56), r.s(150), r.s(110))
        r.paragraph(canvas, "Please use the bins next to the machine.", r.s(56), r.s(290),
                    self.w - r.s(112), r.s(40), bold=False)
        r.text(canvas, detail[:80], r.s(56), self.h - r.s(60), r.s(20), bold=False)
        return canvas

    def prompt_screen(self, question, buttons, remaining, total, note=""):
        r = self.r
        canvas = r.blank(theme.WHITE)
        r.text(canvas, question, r.s(48), r.s(44), r.s(64))
        r.text(canvas, note, r.s(48), r.s(126), r.s(28), theme.GREY, bold=False)
        if buttons[0].sublabel != "":
            self.draw_bin_buttons(canvas, buttons)
        else:
            for b in buttons:
                self.draw_button(canvas, b, 46)
        self.draw_timer(canvas, remaining / max(total, 0.01), theme.GREY)
        return canvas

    def build_age_buttons(self):
        r = self.r
        margin = r.s(48)
        gap = r.s(14)
        w = (self.w - 2 * margin - 4 * gap) // 5
        out = []
        x = margin
        for key, label in self.AGE_BANDS:
            out.append(Button(key, label, "", theme.LIGHT, x, r.s(220), w, r.s(230)))
            x += w + gap
        return out

    def two_bins(self, left_note, right_note):
        r = self.r
        margin = r.s(48)
        gap = r.s(16)
        w = (self.w - 2 * margin - gap) // 2
        top = r.s(196)
        h = r.s(340)
        return [
            Button("recycling", "Recycling", left_note, theme.RECYCLE, margin, top, w, h),
            Button("landfill", "Landfill", right_note, theme.LANDFILL, margin + w + gap, top, w, h),
        ]

    def build_guess_buttons(self):
        return self.two_bins("I think it can be recycled", "I think it's trash")

    def build_buttons(self):
        return self.two_bins("bottles, cans, clean paper", "food, wrappers, messy stuff")

    def choose(self, frame, buttons, seconds_left):
        r = self.r
        canvas = r.blank(theme.WHITE)
        r.fit(canvas, frame, r.s(48), r.s(30), r.s(184), r.s(138))
        r.text(canvas, "Where does this go?", r.s(260), r.s(34), r.s(64))
        r.text(canvas, "Not sure? Pick landfill.", r.s(260), r.s(116), r.s(28), theme.GREY, bold=False)
        self.draw_bin_buttons(canvas, buttons)
        self.draw_timer(canvas, seconds_left / max(1.0, self.cfg.prompt_timeout), theme.GREY)
        return canvas

    def scanning(self, frame, elapsed):
        r = self.r
        canvas = r.blank(theme.WHITE)
        half = self.w // 2
        canvas[:, :half] = theme.BLACK
        r.fit(canvas, frame, 0, 0, half, self.h)
        x = half + r.s(44)
        r.paragraph(canvas, "Figuring out what this is", x, r.s(170), self.w - x - r.s(30), r.s(66),
                    spacing=1.05)
        for i in range(int(elapsed * 2) % 4):
            cv2.circle(canvas, (x + r.s(10) + i * r.s(34), r.s(430)), r.s(9), theme.BLACK, -1, cv2.LINE_AA)
        return canvas

    def verdict(self, frame, stream, label, confidence):
        r = self.r
        canvas = r.blank(self.colour_for(stream))
        photo_w = int(self.w * 0.42)
        canvas[:, :photo_w] = theme.BLACK
        r.fit(canvas, frame, 0, 0, photo_w, self.h)

        x = photo_w + r.s(40)
        width = self.w - x - r.s(30)
        r.text(canvas, self.bin_name(stream), x, r.s(36), r.s(92), theme.WHITE)
        if label == "unsure":
            lines = ["Couldn't tell what this is,", "so it goes in landfill."]
        else:
            name = label.replace("_", " ")
            name = name[:1].upper() + name[1:]
            lines = r.wrap(name, r.s(34), width, bold=False)[:2]
            lines.append(f"{confidence * 100:.0f}% sure")
        y = r.s(152)
        for line in lines:
            r.text(canvas, line, x, y, r.s(34), theme.WHITE, bold=False)
            y += r.s(42)
        return canvas

    def build_feedback_buttons(self):
        r = self.r
        x = int(self.w * 0.42) + r.s(40)
        gap = r.s(14)
        w = (self.w - x - r.s(40) - gap) // 2
        return [
            Button("yes", "Yes", "", theme.WHITE, x, r.s(364), w, r.s(100)),
            Button("no", "No", "", theme.WHITE, x + w + gap, r.s(364), w, r.s(100)),
        ]

    def paint_feedback(self, canvas, buttons, remaining, total):
        r = self.r
        x = buttons[0].rect[0]
        r.text(canvas, "Did it get this right?", x, r.s(306), r.s(36), theme.WHITE)
        for b in buttons:
            self.draw_button(canvas, b, 46)
        r.paragraph(canvas, self.FEEDBACK_NOTICE, x, r.s(480), self.w - x - r.s(36), r.s(19), theme.WHITE,
                    bold=False, spacing=1.2)
        self.draw_timer(canvas, remaining / total, theme.WHITE)

    def sorting(self, direction, category, frac):
        r = self.r
        canvas = r.blank(self.colour_for(category))
        slide = int(min(frac, 1.0) * r.s(60)) - r.s(30)
        if direction == "left":
            slide = -slide
        drawings.arrow(canvas, self.w // 2 + slide, r.s(220), r.s(300), direction, theme.WHITE)
        r.text(canvas, self.bin_name(category), self.w // 2, r.s(390), r.s(110), theme.WHITE, align="center")
        return canvas

    def confirm(self, choice):
        r = self.r
        category = TRASH
        if choice == "recycling":
            category = RECYCLABLE
        canvas = r.blank(self.colour_for(category))
        r.text(canvas, "Thanks!", r.s(56), r.s(140), r.s(150), theme.WHITE)
        r.text(canvas, f"That went in {choice}.", r.s(56), r.s(330), r.s(44), theme.WHITE, bold=False)
        return canvas

    def build_scan_button(self):
        r = self.r
        w = r.s(330)
        return Button("scan", "Scan my item", "", theme.BLACK, self.w - w - r.s(48), r.s(502), w, r.s(80))

    def paint_scan_button(self, canvas, button):
        x, y, w, h = button.rect
        edge = self.r.s(8)
        self.r.box(canvas, x - edge, y - edge, w + 2 * edge, h + 2 * edge, theme.WHITE, 12)
        self.draw_button(canvas, button, 40)

    def build_keypad(self):
        r = self.r
        gap = r.s(12)
        key_w = r.s(140)
        key_h = r.s(112)
        left = self.w - r.s(48) - 3 * key_w - 2 * gap
        top = r.s(58)
        out = []
        for i, label in enumerate(["1", "2", "3", "4", "5", "6", "7", "8", "9", "Clear", "0", "OK"]):
            key = label.lower()
            if label == "Clear":
                key = "clr"
            x = left + (i % 3) * (key_w + gap)
            y = top + (i // 3) * (key_h + gap)
            out.append(Button(key, label, "", theme.LIGHT, x, y, key_w, key_h))
        return out

    def pin_pad(self, buttons, entered, seconds_left, wrong=False):
        r = self.r
        canvas = r.blank(theme.WHITE)
        title = "Staff code"
        if wrong:
            title = "Wrong code"
        r.text(canvas, title, r.s(48), r.s(140), r.s(64))
        for i in range(len(self.cfg.staff_pin)):
            spot = (r.s(66) + i * r.s(52), r.s(270))
            cv2.circle(canvas, spot, r.s(15), theme.BLACK, r.s(3), cv2.LINE_AA)
            if i < len(entered):
                cv2.circle(canvas, spot, r.s(15), theme.BLACK, -1, cv2.LINE_AA)
        for b in buttons:
            self.draw_button(canvas, b, 40)
        self.draw_timer(canvas, seconds_left / self.cfg.pin_timeout, theme.GREY)
        return canvas

    def build_admin_buttons(self):
        r = self.r
        margin = r.s(48)
        gap = r.s(14)
        w = (self.w - 2 * margin - 2 * gap) // 3
        top = r.s(330)
        h = r.s(110)
        return [
            Button("test", "Test motor", "", theme.LIGHT, margin, top, w, h),
            Button("clear", "Reset session", "", theme.LIGHT, margin + w + gap, top, w, h),
            Button("close", "Close", "", theme.BLACK, margin + 2 * (w + gap), top, w, h),
        ]

    def build_exit_button(self):
        r = self.r
        w = (self.w - 2 * r.s(48) - r.s(14)) // 2
        return Button("exit", "Quit the program", "", theme.LIGHT, r.s(48), r.s(456), w, r.s(90))

    def build_power_button(self):
        r = self.r
        w = (self.w - 2 * r.s(48) - r.s(14)) // 2
        return Button("power", "Shut down the Pi", "", theme.LIGHT, r.s(48) + w + r.s(14), r.s(456), w, r.s(90))

    def paint_power_button(self, canvas, button):
        self.draw_button(canvas, button, 32)

    def admin(self, buttons, stats, session, uptime, note="", exit_button=None):
        r = self.r
        canvas = r.blank(theme.WHITE)
        r.text(canvas, "Staff", r.s(48), r.s(28), r.s(54))

        items = stats["items"]
        recycled = stats["recycled"]
        hours = int(uptime // 3600)
        minutes = int(uptime % 3600 // 60)
        middle = self.w // 2 + r.s(7)
        self.stat(canvas, "Sorted", f"{items:,}", r.s(48), r.s(112))
        self.stat(canvas, "Recycled", f"{recycled:,}", r.s(48), r.s(154))
        self.stat(canvas, "Landfill", f"{items - recycled:,}", r.s(48), r.s(196))
        self.stat(canvas, "This session", f"{session:,}", middle, r.s(112))
        self.stat(canvas, "Running for", f"{hours}h {minutes}m", middle, r.s(154))
        self.stat(canvas, "Item threshold", f"{self.cfg.presence_threshold:.1f}%", middle, r.s(196))

        if note:
            r.text(canvas, note, r.s(48), r.s(270), r.s(30))
        for b in buttons:
            self.draw_button(canvas, b, 36)
        if exit_button is not None:
            self.draw_button(canvas, exit_button, 32)
        return canvas

    def stat(self, canvas, name, value, x, y):
        r = self.r
        r.text(canvas, name, x, y, r.s(30), theme.GREY, bold=False)
        r.text(canvas, value, x + r.s(220), y, r.s(30))

    def admin_hint(self, canvas, progress):
        size = int(self.r.s(90) * min(progress, 1.0))
        cv2.rectangle(canvas, (0, 0), (size, self.r.s(10)), theme.BLACK, -1)

    def hud(self, canvas, info):
        r = self.r
        lines = [
            f"frames {info['frames']}, {info['fps']:.1f} fps",
            f"camera {info['camera']}",
            f"change {info['diff']:.2f}% of {info['threshold']:.2f}%",
            f"state {info['state']}",
        ]
        x = self.w - r.s(290)
        canvas[:r.s(116), x:] = theme.BLACK
        y = r.s(8)
        for line in lines:
            r.text(canvas, line, x + r.s(12), y, r.s(20), theme.WHITE, bold=False)
            y += r.s(25)

    def show(self, canvas, state=None):
        if self.headless:
            return True, -1

        if state is not None:
            if state != self._last_state:
                self._transition_from = self._last_canvas if self._last_canvas is not None else canvas
                self._transition_start = time.monotonic()
                self._last_state = state
            if self._transition_from is not None:
                t = (time.monotonic() - self._transition_start) / self.cfg.transition_seconds
                if t < 1.0:
                    alpha = t * t * (3 - 2 * t)
                    canvas = cv2.addWeighted(self._transition_from, 1 - alpha, canvas, alpha, 0)
                else:
                    self._transition_from = None
            self._last_canvas = canvas.copy()

        cv2.imshow(self.window, canvas)
        key = cv2.waitKey(1) & 0xFF
        if key in (ord("q"), 27) and not self.cfg.kiosk:
            return False, key
        return True, key

    def update_pressed(self, buttons):
        point = self.touch.pressing() if self.touch else None
        for b in buttons:
            b.held = bool(point and b.contains(*point))

    def poll_choice(self, buttons, key):
        if key == ord("r"):
            buttons[0].flash()
            return buttons[0].key
        if key == ord("t"):
            buttons[1].flash()
            return buttons[1].key
        if self.touch is None:
            return None
        gesture = self.touch.take_release()
        if gesture is None:
            return None
        press, release = gesture
        for b in buttons:
            if b.contains(*press) and b.contains(*release):
                b.flash()
                return b.key
        return None

    def close(self):
        if not self.headless:
            cv2.destroyAllWindows()
