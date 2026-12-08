from pathlib import Path

import cv2

import drawings
import theme
from config import HERE


class AttractDeck:
    def __init__(self, display):
        self.d = display
        self.r = display.r
        self.cfg = display.cfg
        self.w = display.w
        self.h = display.h
        self.qr = self._load_qr()
        self.slides = [self.start, self.what_goes_where, self.count]
        if self.qr is not None:
            self.slides.append(self.ecoteen)

    def _load_qr(self):
        folder = Path(self.cfg.screens_dir)
        for path in [folder / "qr.png", folder / "qr.jpg", HERE / "ecoteen_qr.png"]:
            if path.is_file():
                img = cv2.imread(str(path))
                if img is not None:
                    return img
        return None

    def __len__(self):
        return len(self.slides)

    def render(self, index):
        return self.slides[index % len(self.slides)]()

    def start(self):
        r = self.r
        canvas = r.blank(theme.YELLOW)
        x = r.s(56)
        r.text(canvas, "Put one item", x, r.s(120), r.s(96))
        r.text(canvas, "in the tray", x, r.s(214), r.s(96))
        if self.cfg.auto_sort:
            msg = "It gets a photo taken, then the tray tips it into the right bin."
        else:
            msg = "Then tap which bin it goes in."
        r.paragraph(canvas, msg, x, r.s(352), int(self.w * 0.48), r.s(32), bold=False)
        r.text(canvas, self.cfg.brand, x, self.h - r.s(72), r.s(30))

        if self.cfg.scan_button:
            return canvas
        tray_x = int(self.w * 0.80)
        drawings.bottle(canvas, tray_x, r.s(292), r.s(330), theme.BLACK, theme.YELLOW)
        cv2.rectangle(canvas, (tray_x - r.s(140), r.s(474)), (tray_x + r.s(140), r.s(492)), theme.BLACK, -1)
        return canvas

    def what_goes_where(self):
        r = self.r
        half = self.w // 2
        canvas = r.blank(theme.RECYCLE)
        canvas[:, half:] = theme.LANDFILL
        self.bin_list(canvas, 0, "Recycling", theme.RECYCLE,
                      ["Bottles and cans", "Paper and cardboard", "Clean napkins", "Empty cups"],
                      [drawings.bottle, drawings.can, drawings.paper])
        self.bin_list(canvas, half, "Landfill", theme.LANDFILL,
                      ["Food", "Anything with food on it", "Plastic bags and wrappers", "Compostables"],
                      [drawings.apple, drawings.bag])
        return canvas

    def bin_list(self, canvas, left, name, background, things, pictures):
        r = self.r
        x = left + r.s(48)
        r.text(canvas, name, x, r.s(48), r.s(72), theme.WHITE)
        y = r.s(162)
        for thing in things:
            r.text(canvas, thing, x, y, r.s(33), theme.WHITE, bold=False)
            y += r.s(50)
        if self.cfg.scan_button:
            return
        px = x + r.s(44)
        for picture in pictures:
            picture(canvas, px, r.s(482), r.s(136), theme.WHITE, background)
            px += r.s(112)

    def count(self):
        r = self.r
        canvas = r.blank(theme.WHITE)
        items = self.d.stats["items"]
        recycled = self.d.stats["recycled"]
        x = r.s(56)
        if items == 0:
            r.text(canvas, "Nothing sorted yet", x, r.s(190), r.s(84))
            r.text(canvas, "You could be first.", x, r.s(300), r.s(40), bold=False)
            return canvas

        r.text(canvas, f"{items:,}", x, r.s(52), r.s(180))
        r.text(canvas, "things sorted by this machine", x, r.s(262), r.s(40), bold=False)

        width = self.w - 2 * x
        blue = int(width * recycled / items)
        top = r.s(368)
        bottom = r.s(438)
        if blue < width:
            cv2.rectangle(canvas, (x + blue, top), (x + width, bottom), theme.LANDFILL, -1)
        if blue > 0:
            cv2.rectangle(canvas, (x, top), (x + blue, bottom), theme.RECYCLE, -1)
        r.text(canvas, f"{recycled:,} recycled", x, r.s(454), r.s(36), theme.RECYCLE)
        r.text(canvas, f"{items - recycled:,} landfill", x + width, r.s(454), r.s(36), theme.LANDFILL,
               align="right")
        return canvas

    def ecoteen(self):
        r = self.r
        canvas = r.blank(theme.WHITE)
        size = r.s(440)
        r.fit(canvas, self.qr, r.s(48), (self.h - size) // 2, size, size)
        x = r.s(48) + size + r.s(48)
        width = self.w - x - r.s(30)
        y = r.paragraph(canvas, "Get the EcoTeen app", x, r.s(120), width, r.s(66), spacing=1.0)
        y = r.paragraph(canvas, "Track your carbon footprint. Free on the App Store.", x, y + r.s(24), width,
                        r.s(30), bold=False)
        r.text(canvas, "@ecoteenofficial", x, y + r.s(28), r.s(34))
        return canvas
