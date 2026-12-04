#!/usr/bin/env python3
"""Generate NeroSecurity's colony building for NeroColonies: the Gatehouse (a mod building).

Run from the repository root:

    python3 tools/gen_colony_blueprints.py           # write the JSON, then check it
    python3 tools/gen_colony_blueprints.py --check   # check the shipped JSON only (fails on drift)

NeroColonies (1.0.0+) builds blueprints another mod ships under ``data/<modid>/nerocolonies/blueprints/``.
NeroSecurity ships one chain there, the Gatehouse, levels I to III. It is data only: NeroSecurity never depends on
NeroColonies, and nothing here gates a NeroSecurity block, recipe or item.

What it is: a guard post with a gate passage straight through it, south to north, and a crenellated roof. It
opens the colony's Guard trade (``nerocolonies:guard``) and is a ``guard_post`` the Guards patrol to. The passage's
south end, the entrance, is one Security Door (both halves, the same plot cell on every level, so an upgrade never
replaces it). A door placed by a colony builder is unlinked: anyone may open it by hand, and its residents pass lets
the entity types in ``nerosecurity:door_residents`` (NeroColonies adds its Nerans) through while it stands on
protected ground such as a colony claim. Beside the passage stand Security Monitors: one at level I, two at level
II, four at level III. A monitor placed by a colony builder is unlinked, and an unlinked monitor does nothing but
say so: it shows nothing, records nothing and publishes nothing. Its owner can link either to their own installation
with the Linking Tool like any other device.

Never placed, because an unowned one is unsafe or cannot work in a colony: blast doors, cameras and laser grid nodes
(any installation in range could link them and watch or hurt the colony), alarms, force-field emitters, secure
chests, keycard programmers and the Security Hub (which makes an installation for whoever places it).

The rules checked (``check``): the mod-building purity rule NeroColonies applies (only ``nerosecurity:``,
``nerolandcore:`` and ``nerocolonies:`` blocks plus air, only those namespaces as materials, at least one
material, never ``"stage": "founding"``, ``upgrade_to`` only inside ``nerosecurity``); every NeroSecurity block a
registered block with an item and a Security Monitor or Security Door; every door controller (``part=lower``) with
its upper half above it, in the same state, and the other way round; one door per level, in the south wall;
NeroColonies' default size limits; a full floor; a south entrance and a way through to the north side, through the
door; a walkable way to every monitor; block light of at least 1 on every roofed cell a mob could stand on
(reachable or not); no floating block; upgrades never shrink; the monitors of a level and the door standing on the
same plot cell, in the same state, in every higher level (an upgrade never replaces a block entity); more monitors
per level; the door billed once (on its controller half); a bill that rises per level; the Guard trade and the
guard_post role on every level; stage settled or growing; display names in ``en_us``. ``--check`` also fails on drift.

Coordinates: x runs west -> east, z runs north -> south, y up. The FRONT is the +Z (south) side, where the
entrance is. Layer 0 is the floor. The plot of a chain is its top level's footprint; a lower level stands
centred on X and flush with the plot's south edge, as NeroColonies places an upgrade. Standard library only.
"""
import json
import math
import os
import sys
from collections import deque

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "common", "src", "main", "resources")
DATA = os.path.join(RES, "data", "nerosecurity", "nerocolonies")
OUT_DIR = os.path.join(DATA, "blueprints")
LANG = os.path.join(RES, "assets", "nerosecurity", "lang", "en_us.json")
BLOCKSTATES = os.path.join(RES, "assets", "nerosecurity", "blockstates")
ITEMS = os.path.join(RES, "assets", "nerosecurity", "items")

OWN = "nerosecurity"
AIR = "minecraft:air"
MAX_W, MAX_H = 32, 40          # NeroColonies' default maxBlueprintFootprint / maxBlueprintHeight
CLEAR_UP_TO = 3                # unset cells up to this layer are air (clears the level below on upgrade)
LEVELS = (1, 2, 3)
GUARD = "nerocolonies:guard"
GUARD_POST = "guard_post"


def ns(s):
    return "nerosecurity:" + s


def core(s):
    return "nerolandcore:" + s


def rng(a, b):
    return range(min(a, b), max(a, b) + 1)


def block_id(state):
    return state.split("[")[0]


# --------------------------------------------------------------------------- blocks

# Building blocks: plain full cubes with no block entity, nothing that moves, spreads or ticks.
FLOOR = core("starsteel_block")
WALL = core("nero_alloy_block")
TRIM = core("starsteel_block")
WINDOW = core("plasma_glass_block")     # a steady block light of 4
ROOF = core("nero_alloy_block")
MERLON = core("starsteel_block")        # the battlements on the roof edge
LIGHT = core("void_crystal_block")      # a steady block light of 6

# The fitting: NeroSecurity's Security Monitor, facing into the gate passage's south end.
MONITOR = ns("security_monitor[facing=south,lockdown=false]")

# The entrance: NeroSecurity's Security Door, facing south (out of the building), shut. Both halves are placed; the
# lower half is the controller and holds the block entity.
DOOR = ns("security_door")
DOOR_LOWER = ns("security_door[animating=false,facing=south,open=false,part=lower,sealed=false]")
DOOR_UPPER = ns("security_door[animating=false,facing=south,open=false,part=upper,sealed=false]")
DOORS = {DOOR}

# Safe to place unowned: an unlinked monitor shows nothing, records nothing and publishes nothing; it needs no
# power and holds no items. An unlinked door is public (anyone opens it by hand), publishes nothing, and lets
# residents through on protected ground. Every other NeroSecurity block is left out (see the module docstring).
MONITORS = {ns("security_monitor")}
SAFE_FITTINGS = MONITORS | DOORS
FIXTURES = SAFE_FITTINGS       # priced one for one, never move between levels, and reachable on foot

# --------------------------------------------------------------------------- the chain

H = 6                          # floor, three layers of room, roof, battlements
PLOT = (13, 11)
# Each level's footprint in plot cells: (x0, z0, x1, z1). Centred on X, flush with the south edge (z = 10).
FOOTPRINTS = {1: (2, 4, 10, 10), 2: (1, 2, 11, 10), 3: (0, 0, 12, 10)}
GATE = (5, 7)                  # plot x range of the gate passage, through the south and the north wall
DOOR_X = 6                     # plot x of the Security Door in the south wall (the rest of the south gate is wall)
ROW = 5                        # plot z of the monitor row, just inside level I's north wall

# (level first placed, plot x, layer, plot z, state). The monitors flank the passage, never in it.
FITTINGS = [
    (1, 4, 1, ROW, MONITOR),
    (2, 8, 1, ROW, MONITOR),
    (3, 3, 1, ROW, MONITOR), (3, 9, 1, ROW, MONITOR),
]

NAMES = {1: "Gatehouse I", 2: "Gatehouse II", 3: "Gatehouse III"}
STAGE = {1: "settled", 2: "growing", 3: "growing"}
MAX_PER_COLONY = 2


def bid_of(level):
    return "gatehouse_%d" % level


class B:
    """A voxel grid of a fixed footprint. Unset cells at or below CLEAR_UP_TO are air, above are holes."""

    def __init__(self, w, d):
        self.w = w
        self.d = d
        self.c = {}

    def inside(self, x, z):
        return 0 <= x < self.w and 0 <= z < self.d

    def set(self, x, y, z, s):
        if not self.inside(x, z) or y < 0 or y >= H:
            raise SystemExit("cell (%d,%d,%d) outside %dx%dx%d" % (x, y, z, self.w, H, self.d))
        self.c[(x, y, z)] = s

    def get(self, x, y, z):
        return self.c.get((x, y, z))

    def fill(self, x0, y0, z0, x1, y1, z1, s):
        for x in rng(x0, x1):
            for y in rng(y0, y1):
                for z in rng(z0, z1):
                    self.set(x, y, z, s)


def y_window(x, z, w, d):
    """A window every other side-wall cell, never beside a corner, never in the gate walls (north and south)."""
    if z in (0, d - 1):
        return False
    return 2 <= z <= d - 3 and z % 2 == 0


def gatehouse(level):
    """One level of the Gatehouse, in its own coordinates."""
    x0, z0, x1, z1 = FOOTPRINTS[level]
    w, d = x1 - x0 + 1, z1 - z0 + 1
    b = B(w, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, FLOOR)
    b.fill(0, 1, 0, w - 1, 3, d - 1, AIR)
    for x in range(w):
        for z in range(d):
            edge = x in (0, w - 1) or z in (0, d - 1)
            if edge:
                corner = x in (0, w - 1) and z in (0, d - 1)
                for y in (1, 2, 3):
                    b.set(x, y, z, TRIM if corner else WALL)
                if not corner and y_window(x, z, w, d):
                    b.set(x, 2, z, WINDOW)
                b.set(x, 4, z, TRIM)
                # Battlements: a merlon on every other edge cell, always on the corners.
                b.set(x, 5, z, MERLON if corner or (x + z) % 2 == 0 else AIR)
            else:
                b.set(x, 4, z, ROOF)
                # Air above the roof, so an upgrade clears the battlements of the smaller level below.
                b.set(x, 5, z, AIR)
    # The gate passage, two high, through the south wall and the north wall. Its south end is the Security Door.
    for px in rng(*GATE):
        for y in (1, 2):
            b.set(px - x0, y, d - 1, AIR if px == DOOR_X else WALL)
            b.set(px - x0, y, 0, AIR)
    b.set(DOOR_X - x0, 1, d - 1, DOOR_LOWER)
    b.set(DOOR_X - x0, 2, d - 1, DOOR_UPPER)
    for tier, px, y, pz, state in FITTINGS:
        if tier <= level:
            if not (x0 < px < x1 and z0 < pz < z1):
                raise SystemExit("level %d: fitting %s at plot %d,%d is not inside the room" % (level, state, px, pz))
            if GATE[0] <= px <= GATE[1]:
                raise SystemExit("level %d: fitting %s at plot %d stands in the gate passage" % (level, state, px))
            b.set(px - x0, y, pz - z0, state)
    return b


# --------------------------------------------------------------------------- materials

def billed(state):
    """Whether a cell is billed: a door's upper half comes with its controller (one door item places both)."""
    return not (block_id(state) in DOORS and "part=upper" in state)


def materials_for(states, lower_states):
    """The bill. Monitors and the door are priced for what this level adds over the level below, one for one: the
    standing ones are kept, never re-laid. The door is billed once, on its controller half. Lights and glass one
    for one; bulk building blocks at 45 % (rounded up), as NeroColonies prices its own. Largest first."""
    counts = {}
    for s in states:
        bid = block_id(s)
        if bid != AIR and billed(s):
            counts[bid] = counts.get(bid, 0) + 1
    before = {}
    for s in lower_states:
        bid = block_id(s)
        if bid in FIXTURES and billed(s):
            before[bid] = before.get(bid, 0) + 1
    out = []
    for bid, n in counts.items():
        if bid in FIXTURES:
            cnt = n - before.get(bid, 0)
        elif bid in (LIGHT, WINDOW):
            cnt = n
        else:
            cnt = max(1, int(math.ceil(n * 0.45)))
        if cnt > 0:
            out.append((bid, cnt))
    out.sort(key=lambda t: (-t[1], t[0]))
    return [{"item": bid, "count": cnt} for (bid, cnt) in out]


# --------------------------------------------------------------------------- emit

POOL = "#ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789$%&+=-~<>/|!?:;@,'`()[]{}"


def cells(b):
    grid = dict(b.c)
    for x in range(b.w):
        for z in range(b.d):
            for y in range(1, CLEAR_UP_TO + 1):
                grid.setdefault((x, y, z), AIR)
    return grid


def to_doc(level, b, lower_states):
    W, D = b.w, b.d
    grid = cells(b)
    states = sorted(set(grid.values()), key=lambda s: (s != AIR, s))
    palette = {}
    pool = [ch for ch in POOL if ch != "."]
    for s in states:
        palette[s] = "_" if s == AIR else pool.pop(0)
    layers = []
    for y in range(H):
        rows = []
        for z in range(D):
            rows.append("".join(palette[grid[(x, y, z)]] if (x, y, z) in grid else "." for x in range(W)))
        layers.append(rows)
    doc = {"name": "blueprint.nerosecurity.%s" % bid_of(level), "category": "defence", "stage": STAGE[level],
           "priority": 50 + level, "max": MAX_PER_COLONY, "level": level}
    if level < 3:
        doc["upgrade_to"] = "nerosecurity:%s" % bid_of(level + 1)
    doc["unlocks"] = [GUARD]
    doc["roles"] = [GUARD_POST]
    doc["capacity"] = {"housing": 0, "storage": 0, "jobs": 0}
    doc["palette"] = {ch: s for s, ch in sorted(palette.items(), key=lambda kv: kv[1])}
    doc["layers"] = layers
    doc["materials"] = materials_for(grid.values(), lower_states)
    doc["rotate"] = True
    return doc


def dumps(doc):
    lines = ["{"]
    keys = list(doc.keys())
    for i, k in enumerate(keys):
        v = doc[k]
        comma = "," if i < len(keys) - 1 else ""
        if k == "palette":
            lines.append('  "palette": {')
            items = list(v.items())
            for j, (ch, s) in enumerate(items):
                lines.append("    %s: %s%s" % (json.dumps(ch), json.dumps(s), "," if j < len(items) - 1 else ""))
            lines.append("  }" + comma)
        elif k == "layers":
            lines.append('  "layers": [')
            for j, layer in enumerate(v):
                lines.append("    [")
                for r, row in enumerate(layer):
                    lines.append("      %s%s" % (json.dumps(row), "," if r < len(layer) - 1 else ""))
                lines.append("    ]" + ("," if j < len(v) - 1 else ""))
            lines.append("  ]" + comma)
        elif k == "materials":
            lines.append('  %s: [' % json.dumps(k))
            for j, m in enumerate(v):
                lines.append("    %s%s" % (json.dumps(m), "," if j < len(v) - 1 else ""))
            lines.append("  ]" + comma)
        else:
            lines.append("  %s: %s%s" % (json.dumps(k), json.dumps(v), comma))
    lines.append("}")
    return "\n".join(lines) + "\n"


# --------------------------------------------------------------------------- checks

ALLOWED_NS = (OWN, "nerolandcore", "nerocolonies")
MOD_AIR = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air"}
CORE_BLOCKS = {"nero_alloy_block", "starsteel_block", "plasma_glass_block", "void_crystal_block"}
LIGHTS = {core("void_crystal_block"): 6, core("plasma_glass_block"): 4}
STAGES = ("settled", "growing")


def grid_of(doc):
    pal = doc["palette"]
    g = {}
    for y, layer in enumerate(doc["layers"]):
        for z, row in enumerate(layer):
            for x, ch in enumerate(row):
                if ch in pal:
                    g[(x, y, z)] = pal[ch]
    return g


def dims(doc):
    L = doc["layers"]
    return len(L[0][0]), len(L[0]), len(L)


def passable(s):
    return s is None or block_id(s) in MOD_AIR


def walk_passable(s):
    """A walker's view: air, or a Security Door (its residents pass opens it for a Neran)."""
    return passable(s) or block_id(s) in DOORS


def stand_fn(g, W, D, through_doors=False):
    clear = walk_passable if through_doors else passable

    def stand(x, y, z):
        if not (0 <= x < W and 0 <= z < D) or y < 1:
            return False
        if not clear(g.get((x, y, z))) or not clear(g.get((x, y + 1, z))):
            return False
        below = g.get((x, y - 1, z))
        return below is not None and block_id(below) not in MOD_AIR
    return stand


def walk(doc):
    """Cells a walker reaches from the south edge: standing cells with ground below and two clear cells, stepping
    up or down one block. A Security Door counts as open (residents pass)."""
    g = grid_of(doc)
    W, D, Hh = dims(doc)
    stand = stand_fn(g, W, D, through_doors=True)
    seen = set()
    q = deque()
    for x in range(W):
        if stand(x, 1, D - 1):
            seen.add((x, 1, D - 1))
            q.append((x, 1, D - 1))
    while q:
        x, y, z = q.popleft()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1):
                n = (x + dx, y + dy, z + dz)
                if n in seen:
                    continue
                if dy == 1 and not walk_passable(g.get((x, y + 2, z))):
                    continue
                if stand(*n):
                    seen.add(n)
                    q.append(n)
    return seen, g


def light_at(lights, x, y, z):
    """Block light at a cell: the brightest light less its Manhattan distance (occlusion ignored; the room is
    open)."""
    best = 0
    for (lx, ly, lz), lv in lights:
        best = max(best, lv - abs(lx - x) - abs(ly - y) - abs(lz - z))
    return best


def dark_cells(doc, g):
    """Every roofed cell a mob could stand on, reachable or not, whose feet get no block light (hostile mobs
    spawn only at block light 0)."""
    W, D, Hh = dims(doc)
    stand = stand_fn(g, W, D)
    lights = [(p, LIGHTS[block_id(s)]) for p, s in g.items() if block_id(s) in LIGHTS]
    out = []
    for x in range(W):
        for z in range(D):
            for y in range(1, Hh - 1):
                if not stand(x, y, z):
                    continue
                roofed = any(g.get((x, yy, z)) is not None and block_id(g[(x, yy, z)]) not in MOD_AIR
                             for yy in range(y + 2, Hh))
                if roofed and light_at(lights, x, y, z) < 1:
                    out.append((x, y, z))
    return out


def light_up(level, b, lower_states):
    """Sets lights into the floor until no roofed standing cell is dark, each time under the open cell nearest the
    darkest one (never in the gate passage, never under a fitting)."""
    for _ in range(200):
        doc = to_doc(level, b, lower_states)
        g = grid_of(doc)
        dark = dark_cells(doc, g)
        if not dark:
            return doc
        lights = [(p, LIGHTS[block_id(s)]) for p, s in g.items() if block_id(s) in LIGHTS]
        x, y, z = min(dark, key=lambda c: (light_at(lights, *c), c))
        spots = [(abs(fx - x) + abs(fz - z), fx, fz) for fx in range(1, b.w - 1) for fz in range(1, b.d - 1)
                 if b.get(fx, 1, fz) == AIR and b.get(fx, 0, fz) == FLOOR]
        if not spots:
            break
        _, fx, fz = min(spots)
        b.set(fx, 0, fz, LIGHT)
    raise SystemExit("%s: could not light every roofed cell" % bid_of(level))


def check(bid, doc, lang, all_docs):
    problems = []
    pal = doc["palette"]
    W, D, Hh = dims(doc)
    if doc.get("stage") not in STAGES:
        problems.append("stage %r (settled or growing; never founding)" % doc.get("stage"))
    if not doc.get("materials"):
        problems.append("no materials")
    if doc.get("unlocks") != [GUARD]:
        problems.append("unlocks %r, not the Guard trade" % doc.get("unlocks"))
    if doc.get("roles") != [GUARD_POST]:
        problems.append("roles %r, not %s" % (doc.get("roles"), GUARD_POST))
    if W > MAX_W or D > MAX_W or Hh > MAX_H:
        problems.append("size %dx%dx%d over %dx%dx%d" % (W, D, Hh, MAX_W, MAX_W, MAX_H))
    for k, s in pal.items():
        if len(k) != 1:
            problems.append("palette key %r" % k)
        b = block_id(s)
        if b in MOD_AIR:
            continue
        nsp, name = b.split(":", 1)
        if nsp not in ALLOWED_NS:
            problems.append("impure block %s" % b)
        elif nsp == OWN and not (os.path.exists(os.path.join(BLOCKSTATES, name + ".json"))
                                 and os.path.exists(os.path.join(ITEMS, name + ".json"))):
            problems.append("unknown NeroSecurity block or block without an item: %s" % b)
        elif nsp == OWN and b not in SAFE_FITTINGS:
            problems.append("NeroSecurity block %s is not safe to place unowned" % b)
        elif nsp == "nerolandcore" and name not in CORE_BLOCKS:
            problems.append("unchecked Neroland Core block %s" % b)
        elif nsp == "nerocolonies":
            problems.append("unexpected NeroColonies block %s" % b)
    for m in doc.get("materials", []):
        if m["item"].split(":", 1)[0] not in ALLOWED_NS:
            problems.append("impure material %s" % m["item"])
        if m.get("count", 0) <= 0:
            problems.append("material %s with no count" % m["item"])
    up = doc.get("upgrade_to")
    if up:
        if not up.startswith(OWN + ":"):
            problems.append("upgrade_to %s leaves the namespace" % up)
        target = all_docs.get(up.split(":", 1)[1])
        if target is None:
            problems.append("upgrade_to %s missing" % up)
        else:
            tw, td, _ = dims(target)
            if tw < W or td < D:
                problems.append("upgrade_to %s shrinks" % up)
    g = grid_of(doc)
    for x in range(W):
        for z in range(D):
            s = g.get((x, 0, z))
            if s is None or block_id(s) in MOD_AIR:
                problems.append("floor hole at %d,%d" % (x, z))
    for (x, y, z), s in g.items():
        if y == 0 or block_id(s) in MOD_AIR:
            continue
        if not any((g.get(p) is not None and block_id(g[p]) not in MOD_AIR) for p in (
                (x + a, y + b2, z + c2) for a in (-1, 0, 1) for b2 in (-1, 0, 1) for c2 in (-1, 0, 1)
                if (a, b2, c2) != (0, 0, 0))):
            problems.append("%s at %d,%d,%d floats" % (block_id(s), x, y, z))
    if not any(block_id(s) in LIGHTS for s in pal.values()):
        problems.append("no light")
    dark = dark_cells(doc, g)
    if dark:
        problems.append("%d roofed standing cells at block light 0, e.g. %d,%d,%d" % ((len(dark),) + dark[0]))
    seen, g = walk(doc)
    if not seen:
        problems.append("no south (+Z) entrance")
    if not any(z == 0 for (_, _, z) in seen):
        problems.append("no way through the gate to the north (-Z) side")
    problems.extend(door_problems(g, D))
    for (x, y, z), s in g.items():
        if block_id(s) not in FIXTURES:
            continue
        near = any((x + dx, y + dy, z + dz) in seen for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))
                   for dy in (-1, 0, 1))
        if not near:
            problems.append("%s at %d,%d,%d cannot be reached on foot" % (block_id(s), x, y, z))
    if doc["name"] not in lang:
        problems.append("display name %s missing from en_us" % doc["name"])
    return problems


def door_problems(g, D):
    """Every door controller (part=lower) has its upper half right above it in the same state, every upper half its
    controller right below it, and the level has exactly one door, in the south wall (the entrance)."""
    problems = []
    controllers = []
    for (x, y, z), s in sorted(g.items()):
        if block_id(s) not in DOORS:
            continue
        if "part=lower" in s:
            controllers.append((x, y, z))
            partner = g.get((x, y + 1, z))
            if partner != s.replace("part=lower", "part=upper"):
                problems.append("door controller at %d,%d,%d has no upper half above it (found %s)"
                                % (x, y, z, partner))
        elif "part=upper" in s:
            partner = g.get((x, y - 1, z))
            if partner != s.replace("part=upper", "part=lower"):
                problems.append("door upper half at %d,%d,%d has no controller below it (found %s)"
                                % (x, y, z, partner))
        else:
            problems.append("door at %d,%d,%d names no part" % (x, y, z))
    if len(controllers) != 1:
        problems.append("%d doors, not one" % len(controllers))
    elif controllers[0][2] != D - 1 or controllers[0][1] != 1:
        problems.append("the door at %d,%d,%d is not the south entrance" % controllers[0])
    return problems


def fitted_cells(doc, plot_w, plot_d):
    """Every fitted cell as (state, plot x, y, plot z): the level centred on X, flush with the south edge."""
    W, D, _ = dims(doc)
    x0, z0 = (plot_w - W) // 2, plot_d - D
    return {(s, x + x0, y, z + z0) for (x, y, z), s in grid_of(doc).items() if block_id(s) in FIXTURES}


def count(doc, blocks):
    return sum(1 for s in grid_of(doc).values() if block_id(s) in blocks)


def check_chain(docs):
    """A lower level's monitors and door stand, in the same state, in every higher level; each level adds monitors;
    the bill rises."""
    problems = []
    top = docs[bid_of(3)]
    pw, pd, _ = dims(top)
    if (pw, pd) != PLOT:
        problems.append("the plot is %dx%d, not %dx%d" % (pw, pd, PLOT[0], PLOT[1]))
    for lower in LEVELS:
        for upper in LEVELS:
            if upper <= lower:
                continue
            a = fitted_cells(docs[bid_of(lower)], pw, pd)
            b = fitted_cells(docs[bid_of(upper)], pw, pd)
            if not a <= b:
                problems.append("%s: fittings move in %s: %s" % (bid_of(lower), bid_of(upper), sorted(a - b)))
    for level in LEVELS[1:]:
        doc, below = docs[bid_of(level)], docs[bid_of(level - 1)]
        if count(doc, MONITORS) <= count(below, MONITORS):
            problems.append("%s: no more monitors than the level below" % bid_of(level))
        if sum(m["count"] for m in doc["materials"]) <= sum(m["count"] for m in below["materials"]):
            problems.append("%s: the bill does not rise" % bid_of(level))
    return problems


def load_lang():
    with open(LANG, encoding="utf-8") as f:
        return json.load(f)


def summary(docs):
    print("%-12s %-8s %-8s %-7s %5s %s" % ("id", "category", "stage", "WxDxH", "bill", "fittings"))
    for bid in sorted(docs):
        d = docs[bid]
        W, D, Hh = dims(d)
        print("%-12s %-8s %-8s %-7s %5d %d security monitors, %d security door" % (
            bid, d["category"], d["stage"], "%dx%dx%d" % (W, D, Hh), sum(x["count"] for x in d["materials"]),
            count(d, MONITORS), count(d, DOORS) // 2))


def build():
    docs = {}
    lower_states = []
    for level in LEVELS:
        doc = light_up(level, gatehouse(level), lower_states)
        docs[bid_of(level)] = doc
        lower_states = list(grid_of(doc).values())
    return docs


def main(argv):
    check_only = "--check" in argv
    docs = build()
    texts = {os.path.join(OUT_DIR, bid + ".json"): dumps(doc) for bid, doc in docs.items()}
    drift = 0
    if check_only:
        for path, text in sorted(texts.items()):
            if not os.path.exists(path) or open(path, encoding="utf-8").read() != text:
                print("DRIFT %s" % os.path.relpath(path, ROOT))
                drift += 1
        if os.path.isdir(OUT_DIR):
            for f in sorted(os.listdir(OUT_DIR)):
                if f.endswith(".json") and os.path.join(OUT_DIR, f) not in texts:
                    print("DRIFT %s (no longer generated)" % os.path.relpath(os.path.join(OUT_DIR, f), ROOT))
                    drift += 1
    else:
        os.makedirs(OUT_DIR, exist_ok=True)
        for f in os.listdir(OUT_DIR):
            if f.endswith(".json") and os.path.join(OUT_DIR, f) not in texts:
                os.remove(os.path.join(OUT_DIR, f))
        for path, text in texts.items():
            with open(path, "w", encoding="utf-8", newline="\n") as f:
                f.write(text)
        print("wrote %d blueprints" % len(docs))
    for path in texts:
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                json.load(f)
    lang = load_lang()
    names = {"blueprint.nerosecurity.%s" % bid_of(level): NAMES[level] for level in LEVELS}
    missing = 0
    for k, v in sorted(names.items()):
        if lang.get(k) != v:
            print("LANG en_us needs %s: %s" % (json.dumps(k), json.dumps(v)))
            missing += 1
    summary(docs)
    failed = drift + missing
    for bid in sorted(docs):
        for p in check(bid, docs[bid], lang, docs):
            print("ERROR %s: %s" % (bid, p))
            failed += 1
    for p in check_chain(docs):
        print("ERROR %s" % p)
        failed += 1
    print("%d blueprints, %d problems" % (len(docs), failed))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
