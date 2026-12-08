WHITE = (255, 255, 255)
BLACK = (28, 28, 28)
GREY = (105, 105, 105)
LIGHT = (232, 232, 232)
YELLOW = (40, 200, 255)
LANDFILL = (78, 74, 70)
RECYCLE = (168, 92, 20)

THEMES = {
    "blue": (168, 92, 20),
    "green": (64, 118, 22),
}


def apply_theme(name):
    global RECYCLE
    RECYCLE = THEMES[name]
