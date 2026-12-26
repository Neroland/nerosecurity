#!/usr/bin/env python3
"""Writes the turrets' models: blockstates, block models, item models and the Java table the renderer draws heads from.

The boxes below are the one source. A block model holds only the base (it does not move); the renderer draws the head;
the item model shows both. Standard library only.

  python tools/gen_turret_models.py           write everything
  python tools/gen_turret_models.py --check   exit 1 if a file is missing or differs
"""
import json
import os
import sys

ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "common", "src", "main")
ASSETS = os.path.join(ROOT, "resources", "assets", "nerosecurity")
JAVA = os.path.join(ROOT, "java", "za", "co", "neroland", "nerosecurity", "client", "render", "turret",
                    "TurretHeadModel.java")

# Base boxes, authored facing north: the mount is the south face (z 16), the head turns at z 6.
FOOT = ("foot", "base", (2, 2, 14), (14, 14, 16))
BASES = {
    "bolt_turret": [
        FOOT,
        ("column", "body", (5, 5, 11), (11, 11, 14)),
        ("ring", "ring", (4, 4, 10), (12, 12, 11)),
    ],
    "arc_turret": [
        FOOT,
        ("insulator_low", "coil", (4, 4, 13), (12, 12, 14)),
        ("core", "body", (6, 6, 11), (10, 10, 13)),
        ("insulator_high", "coil", (5, 5, 11.5), (11, 11, 12.5)),
        ("ring", "ring", (5, 5, 10), (11, 11, 11)),
    ],
    "suppressor": [
        FOOT,
        ("leg_a", "body", (3, 3, 11), (5, 5, 14)),
        ("leg_b", "body", (11, 3, 11), (13, 5, 14)),
        ("leg_c", "body", (3, 11, 11), (5, 13, 14)),
        ("leg_d", "body", (11, 11, 11), (13, 13, 14)),
        ("ring", "ring", (3, 3, 10), (13, 13, 11)),
        ("post", "body", (7, 7, 11), (9, 9, 14)),
    ],
}

# Head boxes in pixels from the pivot, looking along +z. "moves" = slides back with a shot.
HEADS = {
    "bolt_turret": [
        ("body", (-3, -2.5, -4), (3, 2.5, 3), False),
        ("drum", (-2, 2.5, -3.5), (2, 5, 1), False),
        ("body", (-4.5, -3.5, -1.5), (-3, 1.5, 1.5), False),
        ("body", (3, -3.5, -1.5), (4.5, 1.5, 1.5), False),
        ("barrel", (-2.25, -1, 3), (-0.5, 0.75, 8), True),
        ("barrel", (0.5, -1, 3), (2.25, 0.75, 8), True),
        ("drum", (-2.75, -1.5, 5), (2.75, 1.25, 6), True),
    ],
    "arc_turret": [
        ("body", (-2, -2, -4), (2, 2, 3), False),
        ("coil", (-3.5, -3.5, -3), (3.5, 3.5, -2), False),
        ("coil", (-3.5, -3.5, -0.5), (3.5, 3.5, 0.5), False),
        ("coil", (-3, -3, 2), (3, 3, 3), False),
        ("body", (-3, -0.5, 3), (-2, 0.5, 6.5), True),
        ("body", (2, -0.5, 3), (3, 0.5, 6.5), True),
        ("body", (-0.5, 2, 3), (0.5, 3, 6.5), True),
        ("body", (-0.5, -3, 3), (0.5, -2, 6.5), True),
    ],
    "suppressor": [
        ("body", (-2.5, -2.5, -4), (2.5, 2.5, -0.5), False),
        ("dish", (-5, -4, -0.5), (5, 4, 0.5), False),
        ("body", (-6, -4, 0), (-5, 4, 2), False),
        ("body", (5, -4, 0), (6, 4, 2), False),
        ("body", (-5, 4, 0), (5, 5, 2), False),
        ("body", (-5, -5, 0), (5, -4, 2), False),
        ("body", (-0.75, -0.75, 0.5), (0.75, 0.75, 4), True),
    ],
}

# The light on each head: a box that glows in the colour of what the turret is doing.
LIGHTS = {
    "bolt_turret": ((-1.5, 1.25, 3), (1.5, 2.25, 3.5)),
    "arc_turret": ((-1, -1, 3), (1, 1, 5)),
    "suppressor": ((-1.25, -1.25, 4), (1.25, 1.25, 5)),
}

TEXTURES = {
    "bolt_turret": {"body": "bolt_turret_body", "drum": "bolt_turret_drum", "barrel": "bolt_turret_barrel"},
    "arc_turret": {"body": "arc_turret_body", "coil": "arc_turret_coil"},
    "suppressor": {"body": "suppressor_body", "dish": "suppressor_dish"},
}

FACES = ("north", "south", "east", "west", "up", "down")
ROTATIONS = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}


def tidy(values):
    return [int(v) if float(v).is_integer() else v for v in values]


def element(name, texture, low, high, cull=None):
    faces = {face: {"texture": "#" + texture, "uv": [0, 0, 16, 16]} for face in FACES}
    if cull:
        faces[cull]["cullface"] = cull
    return {"name": name, "from": tidy(low), "to": tidy(high), "faces": faces}


def textures(kind, active):
    out = {"base": "nerosecurity:block/turret_base",
           "ring": "nerosecurity:block/turret_ring_active" if active else "nerosecurity:block/turret_ring"}
    out.update({key: "nerosecurity:block/" + name for key, name in TEXTURES[kind].items()})
    out["particle"] = "nerosecurity:block/turret_base"
    return out


def block_model(kind):
    return {"parent": "minecraft:block/block", "textures": textures(kind, False),
            "elements": [element(n, t, a, b, "south" if n == "foot" else None) for n, t, a, b in BASES[kind]]}


def item_model(kind):
    """The turret standing on a floor, its head looking north (the side a slot shows)."""
    elements = []
    for name, texture, a, b in BASES[kind]:
        elements.append(element(name, texture, (a[0], 16 - b[2], a[1]), (b[0], 16 - a[2], b[1])))
    heads = [(t, a, b) for t, a, b, _ in HEADS[kind]] + [("light",) + LIGHTS[kind]]
    for i, (texture, a, b) in enumerate(heads):
        elements.append(element("head_%d" % i, texture, (8 - b[0], 10 + a[1], 8 - b[2]), (8 - a[0], 10 + b[1], 8 - a[2])))
    names = textures(kind, True)
    names["light"] = "nerosecurity:block/turret_ring_active"
    return {"parent": "minecraft:block/block", "textures": names, "elements": elements,
            "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, -0.5, 0], "scale": [0.7, 0.7, 0.7]}}}


def blockstate(kind):
    variants = {}
    for active in ("false", "true"):
        for facing, turn in ROTATIONS.items():
            model = "nerosecurity:block/" + kind + ("_active" if active == "true" else "")
            variants["active=%s,facing=%s" % (active, facing)] = dict({"model": model}, **turn)
    return {"variants": variants}


def number(value):
    return ("%g" % value) + ("F" if "." in "%g" % value else ".0F")


def java():
    lines = ["package za.co.neroland.nerosecurity.client.render.turret;", "", "import java.util.List;", "",
             "import za.co.neroland.nerosecurity.turret.TurretKind;", "",
             "/**", " * The boxes of each turret's head, in pixels from the point it turns on, looking along +z.",
             " * Written by {@code tools/gen_turret_models.py}: edit the Python, never this file.", " */",
             "final class TurretHeadModel {", "",
             "    /** One box: its texture, corners, and whether it slides back with a shot. */",
             "    record Part(String texture, float x0, float y0, float z0, float x1, float y1, float z1, boolean moves) {",
             "    }", ""]
    for kind in HEADS:
        name = "BOLT" if kind == "bolt_turret" else "ARC" if kind == "arc_turret" else "SUPPRESSOR"
        lines.append("    private static final List<Part> %s = List.of(" % name)
        rows = []
        for texture, a, b, moves in HEADS[kind]:
            corners = ", ".join(number(v) for v in a + b)
            rows.append('            new Part("%s", %s, %s)' % (TEXTURES[kind][texture], corners, str(moves).lower()))
        lines.append(",\n".join(rows) + ");")
        a, b = LIGHTS[kind]
        lines.append('    private static final Part %s_LIGHT = new Part("security_led", %s, false);'
                     % (name, ", ".join(number(v) for v in a + b)))
        lines.append("")
    lines += ["    private TurretHeadModel() {", "    }", "", "    static List<Part> parts(TurretKind kind) {",
              "        return switch (kind) {", "            case BOLT -> BOLT;", "            case ARC -> ARC;",
              "            case SUPPRESSOR -> SUPPRESSOR;", "        };", "    }", "",
              "    /** The box that glows in the colour of what the turret is doing. */",
              "    static Part light(TurretKind kind) {",
              "        return switch (kind) {", "            case BOLT -> BOLT_LIGHT;", "            case ARC -> ARC_LIGHT;",
              "            case SUPPRESSOR -> SUPPRESSOR_LIGHT;", "        };", "    }", "}", ""]
    return "\n".join(lines)


def outputs():
    out = {JAVA: java()}
    for kind in BASES:
        out[os.path.join(ASSETS, "blockstates", kind + ".json")] = blockstate(kind)
        out[os.path.join(ASSETS, "models", "block", kind + ".json")] = block_model(kind)
        out[os.path.join(ASSETS, "models", "block", kind + "_active.json")] = {
            "parent": "nerosecurity:block/" + kind, "textures": {"ring": "nerosecurity:block/turret_ring_active"}}
        out[os.path.join(ASSETS, "models", "item", kind + ".json")] = item_model(kind)
    return {path: text if isinstance(text, str) else json.dumps(text, indent=2) + "\n" for path, text in out.items()}


def main(argv):
    stale = 0
    for path, text in outputs().items():
        if "--check" in argv:
            if not os.path.exists(path) or open(path, encoding="utf-8").read() != text:
                print("stale: " + os.path.relpath(path, ROOT))
                stale += 1
        else:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "w", encoding="utf-8", newline="\n") as f:
                f.write(text)
    print("%d files, %d stale" % (len(outputs()), stale))
    return 1 if stale else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
