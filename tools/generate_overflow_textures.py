"""Generates the extra HUD textures used for Overflowing Bars style stacking.

Outputs into src/main/resources/assets/loz_hearts/textures/screens/:
  overlay/<name>.png         every partial heart/armor icon with its dark "empty" fill made transparent,
                             so it can be drawn on top of a full icon from the layer below
  overflow*.png              orange quarter hearts (Overflowing Bars' overflow heart colours)
  hardcoreoverflow*.png      same for hardcore hearts
  armor_overflow_*.png       cyan quarter armor (Overflowing Bars' overflow armor colours)
  armor_empty.png            an unfilled armor point (Overflowing Bars with skip_empty_armor_points = false)
  (hardcore)overflow<colour>*.png, armor_overflow_<colour>_*.png   per-layer colours for layers past the second
  overlay/shard*.png         Aether Life Shard frames, drawn over any heart (one set per heart status, like Aether)
  shield*.png / hardcoreshield*.png   blue quarter hearts for Legendary Survival Overhaul shield health
  brokenheart.png / brokenhalfheart.png   cracked containers for Legendary Survival Overhaul broken hearts
  virulent*.png / hardcorevirulent*.png   The Undergarden virulence hearts
  overheated*.png / hardcoreoverheated*.png   Tough As Nails overheated (hyperthermia) hearts
  overlay/(hardcore)csfrozen*.png, overlay/csfrozencontainer*.png   Cold Sweat frozen health: ice over filled hearts
                             and over empty containers in the frozen range
  ethereal*.png, etherealemptyheart.png   Eidolon ethereal hearts and their containers
  overlay/chilled*.png       Eidolon Chilled frost, drawn over filled hearts
  fat<type>fullheart.png, overlay/fat<type>*.png, fat<type>emptyheart.png   Overeating Plus fat armor, drawn over
                             the hearts; one set per heart type (normal, hardcore, poisoned, withered, malice, frozen,
                             virulent and their hardcore forms)
Overflow partials are written straight into overlay/ since they are only ever drawn layered.

Requires Pillow. Run from the repo root: python tools/generate_overflow_textures.py
"""
import os
from PIL import Image

SCREENS = os.path.join("src", "main", "resources", "assets", "loz_hearts", "textures", "screens")
OVERLAY = os.path.join(SCREENS, "overlay")

# Dark fill used for the unfilled part of partial icons.
EMPTY_FILL = {(35, 35, 35, 255), (36, 36, 36, 255), (61, 61, 61, 255)}

# Zelda heart colours -> Overflowing Bars orange heart colours
HEART_TO_ORANGE = {
    (255, 19, 19, 255): (233, 128, 28, 255),
    (187, 19, 19, 255): (159, 88, 19, 255),
    (255, 200, 200, 255): (255, 225, 184, 255),
    (96, 7, 7, 255): (88, 48, 11, 255),
}
# Layer colours past Overflowing Bars' own (layer 2 is its orange / cyan); the bar cycles through these in order.
# The order here is the order in FourWayHealthBarOverlay.
LAYER_HEART_COLOURS = {
    "yellow": (240, 200, 30),
    "lime": (100, 210, 40),
    "teal": (30, 190, 165),
    "blue": (60, 115, 245),
    "purple": (155, 70, 225),
    "pink": (245, 85, 170),
}
LAYER_ARMOR_COLOURS = {
    "gold": (225, 180, 50),
    "lime": (100, 210, 40),
    "purple": (155, 70, 225),
    "red": (220, 55, 55),
}
# Zelda armor colours -> Overflowing Bars cyan armor colours
ARMOR_TO_CYAN = {
    (184, 185, 196, 255): (74, 237, 217, 255),
    (105, 106, 112, 255): (26, 170, 167, 255),
    (230, 231, 242, 255): (243, 244, 254, 255),
}

# Aether Life Shard frame colours per heart status (main, highlight, shadow), taken from Aether's shard sprites.
# The frame is our own shape: the ring of pixels just inside the Zelda heart outline.
SHARD_PALETTES = {
    "shard": ((184, 185, 196, 255), (230, 231, 242, 255), (105, 106, 112, 255)),
    "shardpoisoned": ((148, 120, 24, 255), (139, 135, 18, 255), (104, 83, 8, 255)),
    "shardwithered": ((91, 74, 74, 255), (57, 28, 28, 255), (42, 14, 14, 255)),
    "shardfrozen": ((76, 186, 216, 255), (168, 247, 255, 255), (73, 116, 127, 255)),
}
# Zelda absorption colours -> blue (Legendary Survival Overhaul shield hearts)
ABSORPTION_TO_SHIELD = {
    (212, 175, 55, 255): (110, 170, 235, 255),
    (212, 162, 0, 255): (60, 110, 190, 255),
    (212, 192, 126, 255): (200, 225, 255, 255),
    (190, 174, 119, 255): (150, 185, 225, 255),
    (199, 183, 128, 255): (170, 200, 235, 255),
    (208, 191, 137, 255): (185, 210, 240, 255),
}
# Zelda heart colours -> The Undergarden's virulence purple
HEART_TO_VIRULENT = {
    (255, 19, 19, 255): (151, 23, 147, 255),
    (187, 19, 19, 255): (114, 31, 116, 255),
    (255, 200, 200, 255): (205, 120, 200, 255),
    (96, 7, 7, 255): (68, 20, 78, 255),
}
# Zelda heart colours -> Overeating Plus fat armor orange-gold
HEART_TO_FAT = {
    (255, 19, 19, 255): (255, 163, 11, 255),
    (187, 19, 19, 255): (255, 104, 0, 255),
    (255, 200, 200, 255): (255, 230, 120, 255),
    (96, 7, 7, 255): (190, 70, 0, 255),
}
# Zelda heart colours -> Eidolon ethereal lavender
HEART_TO_ETHEREAL = {
    (255, 19, 19, 255): (166, 146, 214, 255),
    (187, 19, 19, 255): (146, 97, 184, 255),
    (255, 200, 200, 255): (187, 200, 240, 255),
    (96, 7, 7, 255): (110, 70, 150, 255),
}
FAT_EMPTY_FILL = (92, 46, 12, 255)
# Tough As Nails overheated hearts: a fire gradient from dark orange at the top to yellow at the bottom, in TAN's colours.
OVERHEATED_ROWS = ((2, (203, 81, 18, 255)), (4, (234, 140, 21, 255)), (5, (255, 170, 63, 255)), (8, (244, 217, 25, 255)))
OVERHEATED_HIGHLIGHT = (255, 250, 217, 255)
# Cold Sweat frozen health, in Cold Sweat's ice colours (hearts_frozen.png)
HEART_TO_ICE = {
    (255, 19, 19, 255): (124, 181, 214, 255),
    (187, 19, 19, 255): (86, 138, 183, 255),
    (255, 200, 200, 255): (255, 255, 255, 255),
    (96, 7, 7, 255): (33, 62, 107, 255),
}
ICE_SHEEN = (186, 225, 239, 255)
ICE_CONTAINER = (33, 62, 107, 255)
ICE_CONTAINER_SHADE = (51, 104, 160, 255)
OVERHEATED_HARDCORE_MARK = (96, 43, 31, 255)
# Every heart type the health bar can draw, by texture name prefix. Fat armor gets a variant of each.
FAT_HEART_TYPES = ("", "hardcore", "poisoned", "hardcorepoison", "withered", "hardcorewithered", "malice", "hardcoremalice",
                   "frozen", "hardcorefrozen", "virulent", "hardcorevirulent", "overheated", "hardcoreoverheated")
# How much of a fat variant is fat orange; the rest is the heart it covers.
FAT_WEIGHT = 0.6
ETHEREAL_EMPTY_FILL = (52, 30, 48, 255)
# Eidolon Chilled frost (main, highlight, shadow, cap): a ring inside the outline plus a frosted top.
CHILLED_PALETTE = ((128, 184, 207, 255), (235, 255, 254, 255), (97, 141, 194, 255), (174, 219, 230, 255))
BROKEN_FILL = (128, 40, 40, 255)
BROKEN_SHADE = (88, 26, 26, 255)
# Jagged crack down the middle of the heart, drawn in outline black.
BROKEN_CRACK = {(4, 1), (4, 2), (3, 3), (4, 4), (5, 5), (4, 6), (4, 7)}

PARTIAL_HEARTS = ("threequarterheart", "halfheart", "quarterheart")
PARTIAL_ARMOR = ("armor_three_quarter", "armor_half", "armor_quarter")


def load(name):
    return Image.open(os.path.join(SCREENS, name + ".png")).convert("RGBA")


def transform(image, palette=None, clear_empty=False):
    out = image.copy()
    pixels = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = pixels[x, y]
            if clear_empty and p in EMPTY_FILL:
                pixels[x, y] = (0, 0, 0, 0)
            elif palette and p in palette:
                pixels[x, y] = palette[p]
    return out


def save(image, *path):
    full = os.path.join(SCREENS, *path) + ".png"
    os.makedirs(os.path.dirname(full), exist_ok=True)
    image.save(full)


def broken_heart(half):
    out = load("emptyheart")
    pixels = out.load()
    for y in range(out.height):
        for x in range(out.width):
            if pixels[x, y] not in EMPTY_FILL:
                continue
            if (x, y) in BROKEN_CRACK:
                pixels[x, y] = (0, 0, 0, 255)
            elif half and x >= 4:
                pixels[x, y] = (0, 0, 0, 0)
            else:
                pixels[x, y] = BROKEN_SHADE if y >= 5 or x == 1 else BROKEN_FILL
    return out


def shard_frame(partial, palette):
    """Ring of pixels inside the outline, limited to the filled part of the given heart icon."""
    main, highlight, shadow = palette
    heart = load(partial)
    src = heart.load()
    out = Image.new("RGBA", heart.size, (0, 0, 0, 0))
    pixels = out.load()
    for y in range(heart.height):
        for x in range(heart.width):
            p = src[x, y]
            if p[3] == 0 or p == (0, 0, 0, 255) or p in EMPTY_FILL:
                continue
            neighbours = [src[nx, ny] for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))
                          if 0 <= nx < heart.width and 0 <= ny < heart.height]
            if any(n == (0, 0, 0, 255) for n in neighbours):
                pixels[x, y] = highlight if y <= 2 and x <= 3 else shadow if y >= 5 else main
    return out


def frost_frame(partial):
    """The shard ring plus the top rows of the filled part, like frost settling on the heart."""
    main, highlight, shadow, cap = CHILLED_PALETTE
    out = shard_frame(partial, (main, highlight, shadow))
    src = load(partial).load()
    pixels = out.load()
    for y in range(3):
        for x in range(out.width):
            p = src[x, y]
            if pixels[x, y][3] == 0 and p[3] != 0 and p != (0, 0, 0, 255) and p not in EMPTY_FILL:
                pixels[x, y] = cap
    return out


def blend(a, b, weight):
    """weight of a, the rest b; opaque result."""
    return tuple(round(a[i] * weight + b[i] * (1 - weight)) for i in range(3)) + (255,)


def main_colour(name):
    """Most common colour inside the outline."""
    counts = {}
    for p in load(name).get_flattened_data():
        if p[3] != 0 and p != (0, 0, 0, 255) and p not in EMPTY_FILL:
            counts[p] = counts.get(p, 0) + 1
    return max(counts, key=counts.get)


def fat_variant(source, clear_empty=False):
    """The given heart blended pixel by pixel with the plain fat heart. Outline and transparency stay as they are, the
    dark empty fill of partials is cleared (they are overlays), so status and hardcore patterns show through the fat."""
    fat = transform(load("fullheart"), HEART_TO_FAT).load()
    out = load(source)
    pixels = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = pixels[x, y]
            if p[3] == 0 or p == (0, 0, 0, 255):
                continue
            if p in EMPTY_FILL:
                if clear_empty:
                    pixels[x, y] = (0, 0, 0, 0)
                continue
            f = fat[x, y]
            if f[3] != 0 and f != (0, 0, 0, 255):
                pixels[x, y] = blend(f, p, FAT_WEIGHT)
    return out


def heart_palette(main):
    """Zelda heart colours -> a heart in the given main colour (shade, highlight and hardcore dark derived from it)."""
    return {
        (255, 19, 19, 255): tuple(main) + (255,),
        (187, 19, 19, 255): scale(main, 0.68),
        (255, 200, 200, 255): lighten(main, 0.7),
        (96, 7, 7, 255): scale(main, 0.38),
    }


def armor_palette(main):
    """Zelda armor colours -> armor in the given main colour."""
    return {
        (184, 185, 196, 255): tuple(main) + (255,),
        (105, 106, 112, 255): scale(main, 0.6),
        (230, 231, 242, 255): lighten(main, 0.75),
    }


def scale(colour, factor):
    return tuple(min(255, round(c * factor)) for c in colour[:3]) + (255,)


def lighten(colour, factor):
    return tuple(round(c + (255 - c) * factor) for c in colour[:3]) + (255,)


def empty_armor():
    """Armor outline with the dark fill of an unfilled armor point, for Overflowing Bars' skip_empty_armor_points = false."""
    out = load("armor_full")
    pixels = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = pixels[x, y]
            if p[3] != 0 and p != (0, 0, 0, 255):
                pixels[x, y] = (61, 61, 61, 255)
    return out


def empty_container(fill):
    out = load("emptyheart")
    pixels = out.load()
    for y in range(out.height):
        for x in range(out.width):
            if pixels[x, y] in EMPTY_FILL:
                pixels[x, y] = fill
    return out


def overheated(source):
    """Zelda heart -> Tough As Nails style overheated heart; outline, empty fill and transparency stay."""
    out = load(source)
    pixels = out.load()
    for y in range(out.height):
        row_colour = next(colour for last_row, colour in OVERHEATED_ROWS if y <= last_row)
        for x in range(out.width):
            p = pixels[x, y]
            if p == (255, 19, 19, 255) or p == (187, 19, 19, 255):
                pixels[x, y] = row_colour
            elif p == (255, 200, 200, 255):
                pixels[x, y] = OVERHEATED_HIGHLIGHT
            elif p == (96, 7, 7, 255):
                pixels[x, y] = OVERHEATED_HARDCORE_MARK
    return out


def ice(source, container=False):
    """Ice over the filled part of a Zelda heart icon: Cold Sweat's ice colours (or its dark ice for empty containers),
    a sheen across the top left, and nothing else, so it can be drawn over any heart."""
    heart = load(source)
    src = heart.load()
    out = Image.new("RGBA", heart.size, (0, 0, 0, 0))
    pixels = out.load()
    for y in range(heart.height):
        for x in range(heart.width):
            p = src[x, y]
            if p[3] == 0 or p == (0, 0, 0, 255) or p in EMPTY_FILL:
                continue
            if container:
                pixels[x, y] = ICE_CONTAINER_SHADE if p == (187, 19, 19, 255) else ICE_CONTAINER
            elif p == (255, 19, 19, 255) and x + y <= 5:
                pixels[x, y] = ICE_SHEEN
            else:
                pixels[x, y] = HEART_TO_ICE.get(p, ICE_SHEEN)
    return out


def recolor_set(palette, sources, out_prefix):
    """sources maps the output suffix (fullheart, halfheart, ...) to a source texture name."""
    for suffix, source in sources.items():
        save(transform(load(source), palette), out_prefix + suffix)


def main():
    heart_parts = ("fullheart",) + PARTIAL_HEARTS
    for prefix in ("", "hardcore"):
        recolor_set(ABSORPTION_TO_SHIELD, {part: prefix + "absorption" + part for part in heart_parts}, prefix + "shield")
    for name, palette in SHARD_PALETTES.items():
        for part in heart_parts:
            save(shard_frame(part, palette), "overlay", name + part)
    save(broken_heart(False), "brokenheart")
    save(broken_heart(True), "brokenhalfheart")

    # The Undergarden virulence: full recoloured sets (their partials get overlays below like any other heart).
    for prefix in ("", "hardcore"):
        recolor_set(HEART_TO_VIRULENT, {part: prefix + part for part in heart_parts}, prefix + "virulent")
    # Tough As Nails overheated hearts (their partials get overlays below like any other heart).
    for prefix in ("", "hardcore"):
        for part in heart_parts:
            save(overheated(prefix + part), prefix + "overheated" + part)
    # Cold Sweat frozen health: ice cut to every quarter shape, for filled hearts (normal and hardcore) and containers.
    for part in heart_parts:
        save(ice(part), "overlay", "csfrozen" + part)
        save(ice("hardcore" + part), "overlay", "hardcorecsfrozen" + part)
        save(ice(part, container=True), "overlay", "csfrozencontainer" + part)
    # Eidolon ethereal hearts, drawn over their own empty containers; Chilled frost overlays.
    recolor_set(HEART_TO_ETHEREAL, {part: part for part in heart_parts}, "ethereal")
    save(empty_container(ETHEREAL_EMPTY_FILL), "etherealemptyheart")
    for part in heart_parts:
        save(frost_frame(part), "overlay", "chilled" + part)
    # Overeating fat armor sits on top of the health hearts, so its partials only exist as overlays. One set per heart
    # type, so fat over poisoned / withered / frozen / hardcore / virulent hearts takes on their look.
    for prefix in FAT_HEART_TYPES:
        if prefix == "":
            save(transform(load("fullheart"), HEART_TO_FAT), "fatfullheart")
            for partial in PARTIAL_HEARTS:
                save(transform(load(partial), HEART_TO_FAT, clear_empty=True), "overlay", "fat" + partial)
            save(empty_container(FAT_EMPTY_FILL), "fatemptyheart")
            continue

        save(fat_variant(prefix + "fullheart"), "fat" + prefix + "fullheart")
        for partial in PARTIAL_HEARTS:
            save(fat_variant(prefix + partial, clear_empty=True), "overlay", "fat" + prefix + partial)
        tint = tuple(round(c * 0.45) for c in main_colour(prefix + "fullheart")[:3]) + (255,)
        save(empty_container(blend(FAT_EMPTY_FILL, tint, FAT_WEIGHT)), "fat" + prefix + "emptyheart")

    # Overflowing Bars colours. The partials exist both standalone (with the dark empty part, for Overflowing Bars'
    # colorize_first_row / inverse_coloring on a single row) and as overlays (for a top layer over a full one).
    for prefix, out_prefix in (("", "overflow"), ("hardcore", "hardcoreoverflow")):
        save(transform(load(prefix + "fullheart"), HEART_TO_ORANGE), out_prefix + "fullheart")
        for partial in PARTIAL_HEARTS:
            save(transform(load(prefix + partial), HEART_TO_ORANGE), out_prefix + partial)

    save(transform(load("armor_full"), ARMOR_TO_CYAN), "armor_overflow_full")
    for partial in PARTIAL_ARMOR:
        save(transform(load(partial), ARMOR_TO_CYAN), partial.replace("armor_", "armor_overflow_"))
        save(transform(load(partial), ARMOR_TO_CYAN, clear_empty=True), "overlay", partial.replace("armor_", "armor_overflow_"))
    save(empty_armor(), "armor_empty")

    # Per-layer colours for layers past the second (Overflowing Bars itself only has the orange / cyan above).
    for name, main in LAYER_HEART_COLOURS.items():
        for prefix in ("", "hardcore"):
            palette = heart_palette(main)
            save(transform(load(prefix + "fullheart"), palette), prefix + "overflow" + name + "fullheart")
            for partial in PARTIAL_HEARTS:
                save(transform(load(prefix + partial), palette), prefix + "overflow" + name + partial)
    for name, main in LAYER_ARMOR_COLOURS.items():
        palette = armor_palette(main)
        save(transform(load("armor_full"), palette), "armor_overflow_" + name + "_full")
        for partial in PARTIAL_ARMOR:
            out = partial.replace("armor_", "armor_overflow_" + name + "_")
            save(transform(load(partial), palette), out)
            save(transform(load(partial), palette, clear_empty=True), "overlay", out)

    for file in sorted(os.listdir(SCREENS)):
        name, ext = os.path.splitext(file)
        if ext == ".png" and name.endswith(PARTIAL_HEARTS + PARTIAL_ARMOR) and not name.startswith("broken"):
            save(transform(load(name), clear_empty=True), "overlay", name)


if __name__ == "__main__":
    main()
