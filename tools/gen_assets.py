"""
Generates Food Overload's placeholder art and data files.

Run from the mod folder:  python tools/gen_assets.py
Needs Pillow (pip install Pillow). Re-running overwrites everything it writes, so hand-made textures should be
listed in KEEP to protect them.

Textures are simple vanilla-style pixel art drawn from code: replace any PNG with real art and add its path to KEEP.
"""
import json
import os
import random
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
RES = os.path.join(ROOT, "common", "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "foodoverload")
DATA = os.path.join(RES, "data", "foodoverload")
MODID = "foodoverload"

# Paths (relative to RES) of textures drawn by hand that must not be overwritten.
KEEP = set()

# name, regrows, biomes, produce colour (base, light, dark), english name
CROPS = [
    ("tomato", True, ["plains", "sunflower_plains"], ((206, 38, 30), (240, 92, 70), (140, 20, 18)), "Tomato"),
    ("lettuce", False, ["meadow", "plains", "cherry_grove"], ((110, 190, 60), (160, 220, 100), (60, 130, 35)), "Lettuce"),
    ("onion", False, ["forest", "birch_forest", "flower_forest"], ((196, 140, 80), (226, 184, 120), (140, 90, 50)), "Onion"),
    ("garlic", False, ["dark_forest", "old_growth_birch_forest", "forest"], ((236, 230, 214), (255, 252, 242), (180, 168, 150)), "Garlic"),
    ("cabbage", False, ["taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga"], ((140, 200, 90), (190, 232, 140), (80, 140, 60)), "Cabbage"),
    ("bell_pepper", True, ["savanna", "savanna_plateau"], ((60, 160, 40), (110, 205, 80), (30, 100, 25)), "Bell Pepper"),
    ("chili_pepper", True, ["savanna", "windswept_savanna", "sparse_jungle"], ((210, 30, 20), (245, 90, 60), (130, 15, 10)), "Chili Pepper"),
    ("peppercorn", True, ["jungle", "bamboo_jungle", "sparse_jungle"], ((60, 50, 44), (110, 96, 84), (30, 24, 20)), "Peppercorns"),
    ("strawberry", True, ["flower_forest", "meadow", "cherry_grove"], ((220, 40, 60), (250, 110, 120), (150, 20, 35)), "Strawberry"),
    ("rice", False, ["swamp", "mangrove_swamp", "river"], ((236, 228, 196), (255, 250, 230), (190, 176, 130)), "Rice"),
]
FOOD_VEG = {"tomato", "lettuce", "onion", "garlic", "cabbage", "bell_pepper", "chili_pepper"}

LEAF = (70, 140, 40)
LEAF_L = (110, 180, 60)
LEAF_D = (40, 95, 25)
STEM = (90, 120, 40)

TRANSPARENT = (0, 0, 0, 0)


# ---------------------------------------------------------------- helpers

def path(*parts):
    p = os.path.join(*parts)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def write_json(p, obj):
    with open(path(p), "w", newline="\n") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def save_png(img, rel):
    full = os.path.join(ASSETS, "textures", rel + ".png")
    if os.path.relpath(full, RES).replace("\\", "/") in KEEP:
        return
    img.save(path(full))


def new(w=16, h=16):
    return Image.new("RGBA", (w, h), TRANSPARENT)


def px(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), c if len(c) == 4 else c + (255,))


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(img, x, y, c)


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3])


def blob(img, cx, cy, rx, ry, base, light, dark, outline=True):
    """Shaded ellipse with a highlight top-left and a dark outline, like vanilla fruit."""
    for y in range(img.height):
        for x in range(img.width):
            d = ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2
            if d <= 1.0:
                col = base
                if (x - cx) + (y - cy) < -rx * 0.6:
                    col = light
                elif (x - cx) + (y - cy) > rx * 0.7:
                    col = dark
                px(img, x, y, col)
    if outline:
        edge(img, shade(dark, 0.7))


def edge(img, c):
    """Darken every opaque pixel that touches transparency."""
    src = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if src.getpixel((x, y))[3] == 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if not (0 <= nx < img.width and 0 <= ny < img.height) or src.getpixel((nx, ny))[3] == 0:
                    px(img, x, y, c)
                    break


def noise_fill(img, x0, y0, x1, y1, c, amount=0.06, seed=1):
    rnd = random.Random(seed)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(img, x, y, shade(c, 1 + rnd.uniform(-amount, amount)))


# ---------------------------------------------------------------- produce items

def leaf_top(img, cx, top, n=3):
    for i in range(n):
        px(img, cx - 1 + i, top, LEAF)
    px(img, cx, top - 1, STEM)


def draw_produce(name, colors):
    base, light, dark = colors
    img = new()
    if name in ("tomato",):
        blob(img, 8, 9, 6, 5.5, base, light, dark)
        rect(img, 6, 3, 10, 3, LEAF); px(img, 8, 2, STEM); px(img, 5, 4, LEAF); px(img, 11, 4, LEAF)
    elif name == "strawberry":
        for y in range(4, 15):
            w = max(0, int((15 - y) * 0.55))
            for x in range(8 - w, 8 + w + 1):
                px(img, x, y, base if (x + y) % 5 else (250, 230, 120))
        for x in range(4, 13):
            px(img, x, 4, LEAF)
        px(img, 8, 3, STEM); px(img, 6, 5, LEAF_D); px(img, 10, 5, LEAF_D)
        edge(img, shade(dark, 0.8))
    elif name == "onion":
        blob(img, 8, 10, 5.5, 5, base, light, dark)
        rect(img, 7, 2, 9, 5, (120, 160, 70)); px(img, 8, 1, (150, 190, 90))
        for y in range(7, 14):
            px(img, 8, y, light)
    elif name == "garlic":
        blob(img, 8, 10, 5.5, 4.5, base, light, dark)
        rect(img, 7, 3, 9, 6, base); px(img, 8, 2, dark)
        for y in range(8, 14):
            px(img, 6, y, dark); px(img, 10, y, dark)
    elif name == "cabbage":
        blob(img, 8, 9, 6.5, 6, base, light, dark)
        for (x, y) in ((5, 7), (6, 8), (7, 9), (10, 6), (10, 7), (9, 8), (6, 12), (11, 11)):
            px(img, x, y, dark)
    elif name == "lettuce":
        blob(img, 8, 9, 7, 5.5, base, light, dark)
        for x in range(2, 15, 2):
            px(img, x, 4 + (x % 3), light)
        for (x, y) in ((8, 6), (8, 7), (8, 8), (8, 9), (6, 10), (10, 10)):
            px(img, x, y, (220, 240, 180))
    elif name == "bell_pepper":
        blob(img, 8, 10, 5.5, 5.5, base, light, dark)
        px(img, 8, 4, STEM); px(img, 8, 3, STEM); px(img, 9, 2, STEM)
        for y in range(7, 15):
            px(img, 8, y, dark)
    elif name == "chili_pepper":
        pts = [(4, 4), (5, 5), (6, 6), (7, 7), (8, 8), (9, 9), (10, 10), (11, 11), (12, 12), (13, 13)]
        for i, (x, y) in enumerate(pts):
            w = 2 if i < 6 else 1
            for d in range(-w, w + 1):
                px(img, x + d, y - d if False else y, base)
                px(img, x, y + d, base)
            px(img, x - 1, y, light)
        px(img, 3, 3, STEM); px(img, 2, 2, STEM); px(img, 3, 2, LEAF)
        edge(img, shade(dark, 0.8))
    elif name == "peppercorn":
        rnd = random.Random(7)
        for (x, y) in ((5, 6), (9, 5), (7, 9), (11, 9), (5, 11), (9, 12), (12, 13), (4, 14)):
            rect(img, x, y, x + 1, y + 1, base)
            px(img, x, y, light)
            px(img, x + 1, y + 1, dark)
    elif name == "rice":
        for y in range(3, 15):
            px(img, 8 - (y % 2), y, (150, 130, 60))
        rnd = random.Random(3)
        for y in range(3, 12):
            for side in (-1, 1):
                x = 8 + side * (2 + (y % 3) // 2)
                px(img, x, y, base); px(img, x, y + 1, light if side < 0 else dark)
        edge(img, (120, 100, 50))
    return img


# ---------------------------------------------------------------- crop stages

def draw_crop_stage(name, stage, colors):
    base, light, dark = colors
    img = new()
    heights = [4, 7, 10, 13][stage]
    stalks = [3, 6, 10, 13]
    rnd = random.Random(hash(name) % 1000 + stage)
    for sx in stalks:
        h = heights - rnd.randint(0, 2)
        for y in range(16 - h, 16):
            px(img, sx, y, LEAF if y % 3 else LEAF_D)
        # leaves
        for y in range(16 - h + 1, 16, 3):
            px(img, sx - 1, y, LEAF_L)
            px(img, sx + 1, y + 1, LEAF)
    if stage == 3:
        if name in ("lettuce", "cabbage"):
            blob(img, 8, 11, 6, 4.5, base, light, dark, outline=False)
        elif name in ("onion", "garlic"):
            for sx in (4, 11):
                rect(img, sx - 1, 13, sx + 1, 15, base)
                px(img, sx, 12, light)
        elif name == "rice":
            for sx in stalks:
                for y in range(3, 8):
                    px(img, sx + (1 if y % 2 else -1), y, base)
        else:
            for (x, y) in ((3, 6), (10, 5), (6, 10), (13, 9), (8, 3)):
                size = 1 if name in ("peppercorn",) else 2
                rect(img, x, y, x + size - 1, y + size - 1 if name != "chili_pepper" else y + 2, base)
                px(img, x, y, light)
    elif stage == 2 and name not in ("lettuce", "cabbage", "onion", "garlic", "rice"):
        for (x, y) in ((4, 8), (11, 7)):
            px(img, x, y, (220, 220, 200))
    return img


# ---------------------------------------------------------------- prepared food

BOWL = (130, 85, 45)
BOWL_L = (165, 115, 65)
BOWL_D = (85, 55, 30)


def draw_bowl(contents, garnish=None, seed=1):
    img = new()
    # contents
    rnd = random.Random(seed)
    for x in range(3, 13):
        for y in range(6, 9):
            px(img, x, y, shade(contents, 1 + rnd.uniform(-0.08, 0.08)))
    for x in range(2, 14):
        px(img, x, 8, shade(contents, 0.85))
    if garnish:
        for (x, y) in ((5, 6), (9, 7), (11, 6), (7, 7)):
            px(img, x, y, garnish)
    # bowl
    for y in range(9, 14):
        inset = (y - 9) // 2 + (1 if y == 13 else 0)
        for x in range(2 + inset, 14 - inset):
            px(img, x, y, BOWL_L if x < 6 else BOWL if x < 11 else BOWL_D)
    edge(img, (60, 38, 20))
    return img


def draw_bottle(liquid, liquid_light):
    img = new()
    glass = (200, 225, 235, 140)
    rect(img, 6, 1, 9, 2, (150, 110, 70))  # cork
    rect(img, 6, 3, 9, 5, glass)
    for y in range(6, 15):
        w = 4 if y > 7 else 3
        for x in range(8 - w, 8 + w):
            px(img, x, y, liquid if y > 7 else glass)
    for y in range(8, 14):
        px(img, 5, y, liquid_light)
    rect(img, 6, 9, 6, 11, (255, 255, 255, 200))
    edge(img, (60, 70, 80))
    return img


def draw_meal(name):
    img = new()
    if name == "bacon" or name == "cooked_bacon":
        meat = (230, 120, 120) if name == "bacon" else (150, 70, 40)
        fat = (250, 225, 215) if name == "bacon" else (210, 160, 110)
        for x in range(2, 14):
            wave = (x // 3) % 2
            for y in range(5 + wave, 11 + wave):
                px(img, x, y, fat if y in (7 + wave, 9 + wave) else meat)
        edge(img, shade(meat, 0.6))
    elif name == "potato_slices" or name == "fries":
        if name == "fries":
            for i, x in enumerate(range(4, 12, 2)):
                rect(img, x, 2 + i % 2, x, 9, (240, 200, 80))
                px(img, x, 2 + i % 2, (255, 230, 140))
            rect(img, 3, 8, 12, 14, (200, 30, 30))
            rect(img, 4, 9, 11, 9, (240, 70, 60))
            edge(img, (110, 20, 20))
        else:
            for (cx, cy) in ((5, 6), (10, 7), (7, 11)):
                blob(img, cx, cy, 3, 2.5, (235, 215, 150), (250, 240, 190), (200, 170, 100), outline=False)
            edge(img, (150, 120, 60))
    elif name == "fried_egg":
        blob(img, 8, 9, 6.5, 5, (250, 250, 245), (255, 255, 255), (220, 220, 210))
        blob_img = new()
        blob(blob_img, 8, 8, 2.5, 2.5, (250, 190, 30), (255, 220, 90), (220, 150, 10), outline=False)
        img.alpha_composite(blob_img)
    elif name == "omelette":
        for y in range(6, 13):
            for x in range(2, 14):
                if (x - 8) ** 2 / 36 + (y - 9) ** 2 / 12 <= 1 and y >= 6 + abs(x - 8) // 3:
                    px(img, x, y, (245, 210, 80) if y > 8 else (255, 230, 120))
        for (x, y) in ((6, 9), (9, 10), (11, 9)):
            px(img, x, y, (80, 150, 50))
        edge(img, (180, 140, 30))
    elif name == "pepper_steak":
        blob(img, 8, 9, 6.5, 4.5, (120, 60, 35), (160, 90, 55), (80, 40, 20))
        for (x, y) in ((5, 8), (8, 7), (10, 10), (6, 11)):
            px(img, x, y, (70, 170, 50))
        for (x, y) in ((7, 10), (11, 8), (4, 9)):
            px(img, x, y, (30, 25, 20))
    elif name == "blt":
        layers = [(220, 175, 110), (110, 190, 60), (210, 40, 30), (150, 70, 40), (220, 175, 110)]
        y = 4
        for i, c in enumerate(layers):
            th = 2 if i in (0, 4) else 1
            for yy in range(y, y + th + (1 if i in (0, 4) else 0)):
                rect(img, 2, yy, 13, yy, c)
            y += th + (1 if i in (0, 4) else 0)
        rect(img, 3, 4, 12, 4, (240, 205, 140))
        edge(img, (120, 80, 40))
    return img


# ---------------------------------------------------------------- tools and blocks

def draw_knife():
    img = new()
    for i in range(8):
        x, y = 4 + i, 11 - i
        px(img, x + 1, y, (225, 228, 235))
        px(img, x + 1, y + 1, (175, 180, 190))
        px(img, x + 2, y + 1, (130, 135, 145))
    for i in range(4):
        px(img, 1 + i, 15 - i, (110, 70, 35))
        px(img, 2 + i, 15 - i, (80, 50, 25))
    px(img, 5, 11, (60, 60, 60))
    edge(img, (50, 50, 55))
    return img


PLANK = (162, 130, 78)


def planks(seed=1, base=PLANK):
    img = new()
    noise_fill(img, 0, 0, 15, 15, base, 0.05, seed)
    for y in (3, 7, 11, 15):
        rect(img, 0, y, 15, y, shade(base, 0.7))
    for (x, y) in ((5, 0), (12, 4), (2, 8), (9, 12)):
        rect(img, x, y, x, y + 2, shade(base, 0.75))
    return img


def cabinet_front():
    img = planks(2, (150, 108, 62))
    rect(img, 0, 0, 15, 0, (95, 66, 38)); rect(img, 0, 15, 15, 15, (95, 66, 38))
    for x0 in (1, 8):
        rect(img, x0, 2, x0 + 6, 13, (170, 126, 74))
        rect(img, x0, 2, x0 + 6, 2, (195, 150, 95)); rect(img, x0, 2, x0, 13, (195, 150, 95))
        rect(img, x0, 13, x0 + 6, 13, (110, 78, 44)); rect(img, x0 + 6, 2, x0 + 6, 13, (110, 78, 44))
    rect(img, 6, 6, 6, 8, (60, 60, 64)); rect(img, 9, 6, 9, 8, (60, 60, 64))
    return img


def counter_top():
    img = new()
    noise_fill(img, 0, 0, 15, 15, (200, 196, 188), 0.05, 5)
    for (x, y) in ((3, 4), (10, 2), (7, 9), (13, 12), (2, 13)):
        px(img, x, y, (160, 156, 150))
    rect(img, 0, 0, 15, 0, (170, 166, 160)); rect(img, 0, 15, 15, 15, (170, 166, 160))
    return img


def metal(base, seed):
    img = new()
    noise_fill(img, 0, 0, 15, 15, base, 0.03, seed)
    rect(img, 0, 0, 15, 0, shade(base, 1.08)); rect(img, 0, 0, 0, 15, shade(base, 1.05))
    rect(img, 0, 15, 15, 15, shade(base, 0.8)); rect(img, 15, 0, 15, 15, shade(base, 0.85))
    return img


def fridge_front():
    img = metal((232, 236, 238), 11)
    rect(img, 1, 5, 14, 5, (170, 176, 180))
    rect(img, 12, 1, 12, 3, (130, 136, 140)); rect(img, 12, 7, 12, 13, (130, 136, 140))
    rect(img, 13, 7, 13, 13, (200, 206, 210))
    return img


def stove_front(lit):
    img = metal((70, 72, 76), 21)
    rect(img, 1, 1, 14, 2, (50, 52, 56))
    for x in (3, 6, 9, 12):
        px(img, x, 1, (180, 180, 185))
    rect(img, 2, 4, 13, 13, (35, 35, 38))
    rect(img, 3, 5, 12, 12, (255, 140, 40) if lit else (25, 25, 28))
    if lit:
        for (x, y) in ((4, 11), (6, 10), (8, 11), (10, 10), (11, 12), (5, 12), (9, 12)):
            px(img, x, y, (255, 220, 120))
        rect(img, 3, 5, 12, 6, (200, 90, 30))
    rect(img, 4, 3, 11, 3, (150, 150, 155))
    return img


def stove_top():
    img = metal((50, 52, 56), 31)
    for (cx, cy) in ((4, 4), (11, 4), (4, 11), (11, 11)):
        for y in range(16):
            for x in range(16):
                d = (x + 0.5 - cx - 0.5) ** 2 + (y + 0.5 - cy - 0.5) ** 2
                if 4 <= d <= 9:
                    px(img, x, y, (25, 25, 28))
                elif d < 2:
                    px(img, x, y, (90, 90, 95))
    return img


def pot_tex(inside=False):
    img = metal((150, 154, 160), 41 if not inside else 42)
    if inside:
        noise_fill(img, 0, 0, 15, 15, (70, 72, 76), 0.05, 43)
        rect(img, 0, 0, 15, 0, (170, 174, 180)); rect(img, 0, 15, 15, 15, (170, 174, 180))
        rect(img, 0, 0, 0, 15, (170, 174, 180)); rect(img, 15, 0, 15, 15, (170, 174, 180))
    else:
        rect(img, 0, 0, 15, 1, (190, 194, 200))
    return img


def board_tex():
    img = new()
    noise_fill(img, 0, 0, 15, 15, (196, 160, 104), 0.04, 51)
    for y in (4, 9, 13):
        for x in range(16):
            if (x + y) % 7:
                px(img, x, y, (176, 140, 88))
    return img


# ---------------------------------------------------------------- GUI

GUI_BG = (198, 198, 198)


def gui_panel(img, w, h):
    rect(img, 0, 0, w - 1, h - 1, GUI_BG)
    # Rounded outline and bevel in the vanilla container style.
    black = (0, 0, 0)
    rect(img, 2, 0, w - 4, 0, black); rect(img, 2, h - 1, w - 3, h - 1, black)
    rect(img, 0, 2, 0, h - 4, black); rect(img, w - 1, 3, w - 1, h - 3, black)
    px(img, 1, 1, black); px(img, w - 3, 1, black); px(img, w - 2, 2, black)
    px(img, 1, h - 3, black); px(img, 2, h - 2, black); px(img, w - 2, h - 2, black)
    rect(img, 2, 1, w - 4, 2, (255, 255, 255)); rect(img, 1, 2, 2, h - 4, (255, 255, 255)); px(img, 3, 3, (255, 255, 255))
    rect(img, 3, h - 3, w - 3, h - 2, (85, 85, 85)); rect(img, w - 3, 3, w - 2, h - 3, (85, 85, 85)); px(img, w - 4, h - 4, (85, 85, 85))
    for (x, y) in ((0, 0), (1, 0), (0, 1), (w - 1, 0), (w - 2, 0), (w - 1, 1), (w - 1, 2), (0, h - 1), (1, h - 1), (0, h - 2), (w - 1, h - 1)):
        px(img, x, y, TRANSPARENT)


def slot(img, x, y, size=18):
    rect(img, x, y, x + size - 1, y + size - 1, (139, 139, 139))
    rect(img, x, y, x + size - 2, y, (55, 55, 55)); rect(img, x, y, x, y + size - 2, (55, 55, 55))
    rect(img, x + 1, y + size - 1, x + size - 1, y + size - 1, (255, 255, 255))
    rect(img, x + size - 1, y + 1, x + size - 1, y + size - 1, (255, 255, 255))


def inset(img, x0, y0, x1, y1):
    rect(img, x0, y0, x1, y1, (139, 139, 139))
    rect(img, x0, y0, x1, y0, (55, 55, 55)); rect(img, x0, y0, x0, y1, (55, 55, 55))
    rect(img, x0, y1, x1, y1, (255, 255, 255)); rect(img, x1, y0, x1, y1, (255, 255, 255))


def outline_arrow(img, x, y):
    grey = (139, 139, 139)
    for i in range(16):
        rect(img, x + i, y + 6, x + i, y + 9, grey)
    for i in range(8):
        rect(img, x + 15 + i, y + i, x + 15 + i, y + 15 - i, grey)


def outline_flame(img, x, y):
    grey = (139, 139, 139)
    shape = ["....##........", "...###....#...", "...####..##...", "..#####.###...", "..##########..",
             ".###########..", ".############.", ".############.", "##############", "##############",
             "##############", ".############.", "..##########..", "....######...."]
    for j, row in enumerate(shape):
        for i, ch in enumerate(row):
            if ch == "#":
                px(img, x + i, y + j, grey)


def stove_gui():
    img = Image.new("RGBA", (256, 256), TRANSPARENT)
    gui_panel(img, 176, 166)
    # fuel slot + flame
    slot(img, 16, 52)
    outline_flame(img, 18, 36)
    # recipe grid area (4 x 3 cells of 16 x 18)
    inset(img, 39, 14, 39 + 65, 14 + 55)
    # arrow and outputs
    outline_arrow(img, 122, 34)
    for i in range(3):
        slot(img, 150, 16 + i * 18)
    # player inventory
    for row in range(3):
        for col in range(9):
            slot(img, 7 + col * 18, 83 + row * 18)
    for col in range(9):
        slot(img, 7 + col * 18, 141)
    return img


def icon():
    img = Image.new("RGBA", (128, 128), TRANSPARENT)
    small = draw_produce("tomato", CROPS[0][3])
    img.alpha_composite(small.resize((128, 128), Image.NEAREST))
    return img


# ---------------------------------------------------------------- data

def loot_self(block):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"{MODID}:{block}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"{MODID}:blocks/{block}"}


def loot_crop(name):
    block = f"{MODID}:{name}_crop"
    item = f"{MODID}:{name}"
    return {"type": "minecraft:block", "modifier": {"type": "minecraft:explosion_decay"}, "pools": [
        {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item}]},
        {"rolls": 1, "condition": {"type": "minecraft:match_block", "blocks": block, "state": {"age": "7"}},
         "entries": [{"type": "minecraft:item", "name": item, "modifier": {
             "type": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:binomial_with_bonus_count",
             "parameters": {"extra": 2, "probability": 0.5714286}}}]}],
        "random_sequence": f"{MODID}:blocks/{name}_crop"}


def shaped(pattern, key, result, count=1):
    r = {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key, "result": {"id": result}}
    if count > 1:
        r["result"]["count"] = count
    return r


def shapeless(ingredients, result, count=1):
    r = {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients, "result": {"id": result}}
    if count > 1:
        r["result"]["count"] = count
    return r


def cooking(kind, ingredient, result, time, xp):
    return {"type": f"minecraft:{kind}", "category": "food", "cookingtime": time, "experience": xp, "ingredient": ingredient,
            "result": {"id": result}}


def main():
    # ---------------- textures
    for name, regrows, biomes, colors, _ in CROPS:
        save_png(draw_produce(name, colors), f"item/{name}")
        for stage in range(4):
            save_png(draw_crop_stage(name, stage, colors), f"block/{name}_stage{stage}")
    save_png(draw_bottle((245, 245, 240), (255, 255, 255)), "item/milk_bottle")
    save_png(draw_bottle((110, 60, 30), (150, 90, 50)), "item/hot_chocolate")
    save_png(draw_bottle((190, 20, 45), (230, 70, 90)), "item/strawberry_jam")
    save_png(draw_bowl((200, 50, 30), (240, 240, 230), 1), "item/tomato_soup")
    save_png(draw_bowl((150, 50, 25), (230, 60, 30), 2), "item/chili")
    save_png(draw_bowl((245, 245, 235), None, 3), "item/cooked_rice")
    save_png(draw_bowl((170, 110, 60), (230, 130, 40), 4), "item/vegetable_stew")
    save_png(draw_bowl((110, 190, 60), (210, 40, 30), 5), "item/salad")
    for meal in ("bacon", "cooked_bacon", "potato_slices", "fries", "fried_egg", "omelette", "pepper_steak", "blt"):
        save_png(draw_meal(meal), f"item/{meal}")
    save_png(draw_knife(), "item/knife")
    save_png(cabinet_front(), "block/cabinet_front")
    save_png(planks(3, (150, 108, 62)), "block/cabinet_side")
    save_png(counter_top(), "block/cabinet_top")
    save_png(fridge_front(), "block/fridge_front")
    save_png(metal((220, 224, 226), 12), "block/fridge_side")
    save_png(metal((210, 214, 216), 13), "block/fridge_top")
    save_png(stove_front(False), "block/stove_front")
    save_png(stove_front(True), "block/stove_front_on")
    save_png(metal((70, 72, 76), 22), "block/stove_side")
    save_png(stove_top(), "block/stove_top")
    save_png(pot_tex(False), "block/pot_side")
    save_png(pot_tex(True), "block/pot_inside")
    save_png(board_tex(), "block/cutting_board")
    save_png(stove_gui(), "gui/container/stove")
    icon_path = os.path.join(RES, f"{MODID}.png")
    if f"{MODID}.png" not in KEEP:
        icon().save(icon_path)

    # ---------------- models and blockstates
    def model(rel, obj):
        write_json(os.path.join(ASSETS, "models", rel + ".json"), obj)

    def blockstate(name, obj):
        write_json(os.path.join(ASSETS, "blockstates", name + ".json"), obj)

    def item_def(name, model_ref):
        write_json(os.path.join(ASSETS, "items", name + ".json"), {"model": {"type": "minecraft:model", "model": model_ref}})

    def generated(name):
        model(f"item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{name}"}})
        item_def(name, f"{MODID}:item/{name}")

    stage_of_age = [0, 0, 1, 1, 2, 2, 2, 3]
    for name, *_ in CROPS:
        for stage in range(4):
            model(f"block/{name}_stage{stage}", {"parent": "minecraft:block/crop", "textures": {"crop": f"{MODID}:block/{name}_stage{stage}"}})
        blockstate(f"{name}_crop", {"variants": {f"age={age}": {"model": f"{MODID}:block/{name}_stage{stage_of_age[age]}"} for age in range(8)}})
        generated(name)

    for item in ("milk_bottle", "hot_chocolate", "strawberry_jam", "tomato_soup", "chili", "cooked_rice", "vegetable_stew", "salad",
                 "bacon", "cooked_bacon", "potato_slices", "fries", "fried_egg", "omelette", "pepper_steak", "blt"):
        generated(item)
    model("item/knife", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MODID}:item/knife"}})
    item_def("knife", f"{MODID}:item/knife")

    rot = {"north": 0, "east": 90, "south": 180, "west": 270}

    def facing_states(name, extra=None):
        variants = {}
        for facing, y in rot.items():
            if extra:
                for key, model_ref in extra.items():
                    v = {"model": model_ref}
                    if y:
                        v["y"] = y
                    variants[f"facing={facing},{key}"] = v
            else:
                v = {"model": f"{MODID}:block/{name}"}
                if y:
                    v["y"] = y
                variants[f"facing={facing}"] = v
        blockstate(name, {"variants": variants})

    for name in ("cabinet", "fridge"):
        model(f"block/{name}", {"parent": "minecraft:block/orientable", "textures": {
            "front": f"{MODID}:block/{name}_front", "side": f"{MODID}:block/{name}_side", "top": f"{MODID}:block/{name}_top"}})
        facing_states(name, {"open=false": f"{MODID}:block/{name}", "open=true": f"{MODID}:block/{name}"})
        item_def(name, f"{MODID}:block/{name}")
    model("block/stove", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/stove_front", "side": f"{MODID}:block/stove_side", "top": f"{MODID}:block/stove_top"}})
    model("block/stove_on", {"parent": "minecraft:block/orientable", "textures": {
        "front": f"{MODID}:block/stove_front_on", "side": f"{MODID}:block/stove_side", "top": f"{MODID}:block/stove_top"}})
    facing_states("stove", {"lit=false": f"{MODID}:block/stove", "lit=true": f"{MODID}:block/stove_on"})
    item_def("stove", f"{MODID}:block/stove")

    side = f"{MODID}:block/pot_side"
    inside = f"{MODID}:block/pot_inside"

    def faces(tex_side, tex_top, tex_bottom=None, top_cull=False):
        f = {d: {"texture": "#side"} for d in ("north", "south", "east", "west")}
        f["up"] = {"texture": "#top"}
        f["down"] = {"texture": "#side", "cullface": "down"}
        return f

    model("block/pot", {"parent": "minecraft:block/block", "textures": {"particle": side, "side": side, "top": inside}, "elements": [
        {"from": [3, 0, 3], "to": [13, 8, 13], "faces": faces(side, inside)},
        {"from": [1, 5, 7], "to": [3, 7, 9], "faces": {d: {"texture": "#side"} for d in ("north", "south", "east", "west", "up", "down")}},
        {"from": [13, 5, 7], "to": [15, 7, 9], "faces": {d: {"texture": "#side"} for d in ("north", "south", "east", "west", "up", "down")}},
    ]})
    model("block/pan", {"parent": "minecraft:block/block", "textures": {"particle": side, "side": side, "top": inside}, "elements": [
        {"from": [2, 0, 2], "to": [14, 3, 14], "faces": faces(side, inside)},
        {"from": [7, 2, 14], "to": [9, 3, 16], "faces": {d: {"texture": "#side"} for d in ("north", "south", "east", "west", "up", "down")}},
    ]})
    board = f"{MODID}:block/cutting_board"
    model("block/cutting_board", {"parent": "minecraft:block/block", "textures": {"particle": board, "side": board, "top": board}, "elements": [
        {"from": [1, 0, 2], "to": [15, 1, 14], "faces": {
            "north": {"texture": "#side", "uv": [1, 0, 15, 1]}, "south": {"texture": "#side", "uv": [1, 0, 15, 1]},
            "east": {"texture": "#side", "uv": [2, 0, 14, 1]}, "west": {"texture": "#side", "uv": [2, 0, 14, 1]},
            "up": {"texture": "#top", "uv": [1, 2, 15, 14]}, "down": {"texture": "#top", "uv": [1, 2, 15, 14], "cullface": "down"}}},
    ]})
    for name in ("pot", "pan", "cutting_board"):
        facing_states(name)
        item_def(name, f"{MODID}:block/{name}")

    # ---------------- lang
    lang = {
        "itemGroup.foodoverload": "Food Overload",
        "block.foodoverload.cabinet": "Cabinet",
        "block.foodoverload.fridge": "Fridge",
        "block.foodoverload.stove": "Stove",
        "block.foodoverload.pot": "Pot",
        "block.foodoverload.pan": "Pan",
        "block.foodoverload.cutting_board": "Cutting Board",
        "item.foodoverload.knife": "Knife",
        "item.foodoverload.milk_bottle": "Bottle of Milk",
        "item.foodoverload.bacon": "Raw Bacon",
        "item.foodoverload.cooked_bacon": "Cooked Bacon",
        "item.foodoverload.potato_slices": "Potato Slices",
        "item.foodoverload.fried_egg": "Fried Egg",
        "item.foodoverload.omelette": "Omelette",
        "item.foodoverload.fries": "Fries",
        "item.foodoverload.pepper_steak": "Pepper Steak",
        "item.foodoverload.tomato_soup": "Tomato Soup",
        "item.foodoverload.chili": "Chili",
        "item.foodoverload.cooked_rice": "Bowl of Rice",
        "item.foodoverload.vegetable_stew": "Vegetable Stew",
        "item.foodoverload.salad": "Salad",
        "item.foodoverload.blt": "BLT Sandwich",
        "item.foodoverload.hot_chocolate": "Hot Chocolate",
        "item.foodoverload.strawberry_jam": "Strawberry Jam",
        "container.foodoverload.stove": "Stove",
        "container.foodoverload.stove.no_cookware": "No pot or pan",
        "container.foodoverload.stove.cookware": "Cooked in: %s",
        "container.foodoverload.stove.needs_cookware": "Put a %s on the stove",
        "container.foodoverload.stove.missing": "Missing ingredients in the fridge or cabinets",
        "container.foodoverload.stove.hint": "Click: cook 1 · Shift-click: cook 8 · Right-click: stop",
    }
    for name, regrows, biomes, colors, english in CROPS:
        lang[f"item.foodoverload.{name}"] = english
        lang[f"block.foodoverload.{name}_crop"] = english.removesuffix("s") + " Plant"
    write_json(os.path.join(ASSETS, "lang", "en_us.json"), lang)

    # ---------------- loot tables
    for block in ("cabinet", "fridge", "stove", "pot", "pan", "cutting_board"):
        write_json(os.path.join(DATA, "loot_table", "blocks", block + ".json"), loot_self(block))
    for name, *_ in CROPS:
        write_json(os.path.join(DATA, "loot_table", "blocks", f"{name}_crop.json"), loot_crop(name))

    # ---------------- tags
    def tag(ns, kind, name, values):
        write_json(os.path.join(RES, "data", ns, "tags", kind, name + ".json"), {"replace": False, "values": values})

    m = lambda n: f"{MODID}:{n}"
    crop_blocks = [m(f"{c[0]}_crop") for c in CROPS]
    produce = [m(c[0]) for c in CROPS]
    tag("minecraft", "block", "mineable/axe", [m("cabinet"), m("cutting_board")])
    tag("minecraft", "block", "mineable/pickaxe", [m("fridge"), m("stove"), m("pot"), m("pan")])
    tag("minecraft", "block", "crops", crop_blocks)
    tag("minecraft", "block", "maintains_farmland", crop_blocks)
    tag("minecraft", "block", "bee_growables", crop_blocks)
    tag(MODID, "block", "kitchen", [m("cabinet"), m("fridge"), m("stove"), m("cutting_board")])
    tag(MODID, "block", "kitchen_storage", [m("cabinet"), m("fridge"), "minecraft:barrel"])
    tag("minecraft", "item", "villager_plantable_seeds", produce)
    for name, *_ in CROPS:
        tag("c", "item", f"crops/{name}", [m(name)])
    tag("c", "item", "crops", [f"#c:crops/{c[0]}" for c in CROPS])
    tag("c", "item", "crops/carrot", ["minecraft:carrot"])
    tag("c", "item", "crops/potato", ["minecraft:potato"])
    tag("c", "item", "foods/vegetable", [m(n) for n in FOOD_VEG])
    tag("c", "item", "foods/berry", [m("strawberry")])
    tag("c", "item", "foods/fruit", [m("strawberry")])
    tag("c", "item", "foods/raw_meat", [m("bacon")])
    tag("c", "item", "foods/cooked_meat", [m("cooked_bacon")])
    tag("c", "item", "foods/soup", [m("tomato_soup"), m("chili"), m("vegetable_stew")])
    tag("c", "item", "foods", [m(n) for n in ("fried_egg", "omelette", "fries", "pepper_steak", "cooked_rice", "salad", "blt", "potato_slices")]
        + ["#c:foods/vegetable", "#c:foods/berry", "#c:foods/raw_meat", "#c:foods/cooked_meat", "#c:foods/soup"])
    tag("c", "item", "drinks/milk", [m("milk_bottle")])
    tag("c", "item", "drinks", [m("milk_bottle"), m("hot_chocolate")])
    tag("c", "item", "eggs", ["minecraft:egg"])
    tag("c", "item", "tools/knife", [m("knife")])
    tag("c", "item", "tools", ["#c:tools/knife"])
    for name, regrows, biomes, *_ in CROPS:
        tag(MODID, "worldgen/biome", f"has_wild_{name}", [f"minecraft:{b}" for b in biomes])

    # ---------------- worldgen
    for name, *_ in CROPS:
        write_json(os.path.join(DATA, "worldgen", "feature", f"wild_{name}.json"),
                   {"type": "minecraft:simple_block", "to_place": {"id": m(f"{name}_crop"), "properties": {"age": "7", "wild": "true"}}})
        write_json(os.path.join(DATA, "worldgen", "placed_feature", f"wild_{name}.json"), {
            "feature": m(f"wild_{name}"),
            "placement": [
                {"type": "minecraft:rarity_filter", "chance": 24},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
                {"type": "minecraft:biome"},
                {"type": "minecraft:count", "count": 24},
                {"type": "minecraft:offset",
                 "x": {"type": "minecraft:trapezoid", "max": 4, "min": -4, "plateau": 0},
                 "y": {"type": "minecraft:trapezoid", "max": 2, "min": -2, "plateau": 0},
                 "z": {"type": "minecraft:trapezoid", "max": 4, "min": -4, "plateau": 0}},
                {"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [
                    {"type": "minecraft:matching_block_tag", "tag": "minecraft:air"},
                    {"type": "minecraft:matching_block_tag", "tag": "minecraft:substrate_overworld", "offset": [0, -1, 0]}]}},
            ]})
        write_json(os.path.join(DATA, "neoforge", "biome_modifier", f"wild_{name}.json"), {
            "type": "neoforge:add_features", "biomes": f"#{MODID}:has_wild_{name}", "features": m(f"wild_{name}"),
            "step": "vegetal_decoration"})

    # ---------------- recipes
    def recipe(name, obj):
        write_json(os.path.join(DATA, "recipe", name + ".json"), obj)

    recipe("knife", shaped([" I", "S "], {"I": "minecraft:iron_ingot", "S": "minecraft:stick"}, m("knife")))
    recipe("cutting_board", shaped(["WW"], {"W": "#minecraft:wooden_slabs"}, m("cutting_board")))
    recipe("cabinet", shaped(["SSS", "P P", "PPP"], {"S": "#minecraft:wooden_slabs", "P": "#minecraft:planks"}, m("cabinet")))
    recipe("fridge", shaped(["III", "ISI", "III"], {"I": "minecraft:iron_ingot", "S": "minecraft:snow_block"}, m("fridge")))
    recipe("stove", shaped(["III", "IFI", "SSS"], {"I": "minecraft:iron_ingot", "F": "minecraft:furnace", "S": "minecraft:smooth_stone"}, m("stove")))
    recipe("pot", shaped(["I I", "III"], {"I": "minecraft:iron_ingot"}, m("pot")))
    recipe("pan", shaped(["IIS"], {"I": "minecraft:iron_ingot", "S": "minecraft:stick"}, m("pan")))
    recipe("milk_bottle_from_bucket", shapeless(["minecraft:milk_bucket", "minecraft:glass_bottle", "minecraft:glass_bottle", "minecraft:glass_bottle"],
                                                m("milk_bottle"), 3))
    recipe("salad", shapeless(["#c:crops/lettuce", "#c:crops/tomato", "minecraft:bowl"], m("salad")))
    recipe("blt", shapeless(["minecraft:bread", m("cooked_bacon"), "#c:crops/lettuce", "#c:crops/tomato"], m("blt")))
    for kind, time, suffix in (("smelting", 200, ""), ("smoking", 100, "_from_smoking"), ("campfire_cooking", 600, "_from_campfire_cooking")):
        recipe("cooked_bacon" + suffix, cooking(kind, m("bacon"), m("cooked_bacon"), time, 0.35))

    print("Generated assets and data under", RES)


if __name__ == "__main__":
    main()
