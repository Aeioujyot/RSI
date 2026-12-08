import cv2
import numpy as np


class Drawing:
    def __init__(self, canvas, cx, cy, size):
        self.canvas = canvas
        self.cx = cx
        self.cy = cy
        self.k = size / 100

    def point(self, x, y):
        return int(self.cx + x * self.k), int(self.cy + y * self.k)

    def shape(self, points, colour):
        pts = np.array([self.point(x, y) for x, y in points], dtype=np.int32)
        cv2.fillPoly(self.canvas, [pts], colour, cv2.LINE_AA)

    def oval(self, x, y, w, h, colour):
        axes = (int(w * self.k), int(h * self.k))
        cv2.ellipse(self.canvas, self.point(x, y), axes, 0, 0, 360, colour, -1, cv2.LINE_AA)

    def line(self, x1, y1, x2, y2, width, colour):
        thick = max(1, int(width * self.k))
        cv2.line(self.canvas, self.point(x1, y1), self.point(x2, y2), colour, thick, cv2.LINE_AA)


def bottle(canvas, cx, cy, size, colour, gap):
    d = Drawing(canvas, cx, cy, size)
    d.shape([(-8, -50), (8, -50), (8, -41), (-8, -41)], colour)
    d.shape([(-6, -38), (6, -38), (7, -29), (18, -14), (18, 46), (14, 50), (-14, 50), (-18, 46),
             (-18, -14), (-7, -29)], colour)
    d.shape([(-18, 0), (18, 0), (18, 4), (-18, 4)], gap)
    d.shape([(-18, 24), (18, 24), (18, 28), (-18, 28)], gap)


def can(canvas, cx, cy, size, colour, gap):
    d = Drawing(canvas, cx, cy, size)
    d.shape([(-17, -38), (17, -38), (23, -28), (23, 30), (17, 38), (-17, 38), (-23, 30), (-23, -28)], colour)
    d.shape([(-23, -27), (23, -27), (23, -24), (-23, -24)], gap)
    d.shape([(-23, 26), (23, 26), (23, 29), (-23, 29)], gap)


def paper(canvas, cx, cy, size, colour, gap):
    d = Drawing(canvas, cx, cy, size)
    d.shape([(-28, -38), (12, -38), (28, -22), (28, 38), (-28, 38)], colour)
    d.shape([(10, -38), (12, -38), (28, -22), (28, -20), (10, -20)], gap)
    for y in [-8, 6, 20]:
        d.line(-18, y, 18, y, 4, gap)


def apple(canvas, cx, cy, size, colour, gap):
    d = Drawing(canvas, cx, cy, size)
    d.line(0, -30, 6, -46, 5, colour)
    d.oval(-12, -24, 15, 11, colour)
    d.oval(12, -24, 15, 11, colour)
    d.oval(-12, 30, 15, 11, colour)
    d.oval(12, 30, 15, 11, colour)
    d.shape([(-22, -24), (22, -24), (10, -8), (8, 4), (11, 16), (22, 30), (-22, 30), (-11, 16), (-8, 4),
             (-10, -8)], colour)
    d.oval(0, 3, 2.5, 5, gap)


def bag(canvas, cx, cy, size, colour, gap):
    d = Drawing(canvas, cx, cy, size)
    edge = [(-30, -40), (-24, -34), (-18, -40), (-12, -34), (-6, -40), (0, -34), (6, -40), (12, -34),
            (18, -40), (24, -34), (30, -40)]
    flipped = [(x, -y) for x, y in reversed(edge)]
    d.shape(edge + [(26, 0)] + flipped + [(-26, 0)], colour)
    d.oval(0, 0, 15, 11, gap)


def arrow(canvas, cx, cy, size, direction, colour):
    d = Drawing(canvas, cx, cy, size)
    points = [(-50, -13), (8, -13), (8, -36), (50, 0), (8, 36), (8, 13), (-50, 13)]
    if direction == "left":
        points = [(-x, y) for x, y in points]
    d.shape(points, colour)
