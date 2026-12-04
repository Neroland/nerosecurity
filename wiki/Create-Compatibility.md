# Create Compatibility

Since 0.11.0, NeroSecurity ships optional data for [Create](https://github.com/Creators-of-Create/Create): a block tag
that tells Create's contraptions (mechanical pistons, bearings, gantries, rope pulleys, carts and the like) which
NeroSecurity blocks they must leave where they are.

It is **data only**. NeroSecurity has no dependency on Create, adds no block, item or recipe for it, and changes
nothing when Create is not installed: the tag lives in Create's own namespace and is only read by Create.

## Which Create versions

Create ships for Minecraft 1.20.1 (Forge, and Create Fabric) and Minecraft 1.21.1 (NeoForge). The tag is in every
NeroSecurity build, so it takes effect wherever Create itself is installed; on every other Minecraft line it is simply
unused.

## Blocks a contraption will not move

A contraption lifts a block out of the world and puts it back somewhere else with a copy of its saved data. Every
NeroSecurity device is linked into its installation by its position: the installation keeps a position-to-device
index, a force field block remembers the emitter that projected it, and a laser node pairs with its partner by
position. A moved copy would keep its saved settings but no longer match the installation, so it could act unlinked,
leave a stale entry behind, or let someone carry a door, chest or field out of the access rules that guard it. These
blocks are in `create:non_movable`, so Create will not move them:

| Block | Why it stays put |
| --- | --- |
| Security Hub | The installation is anchored at its position; moving it would orphan every linked device. |
| Security Door, Blast Door | Linked to the installation by position; moving one would bypass the door's access rules. |
| Secure Chest | Linked by position; moving it would carry its contents out of the installation's access check. |
| Security Camera, Laser Grid Node, Alarm, Security Monitor | Linked devices found by position; lasers also pair with a partner node by position. |
| Force Field Emitter | Linked by position, and it tracks the field blocks it projected by position. |
| Force Field | Remembers its emitter's position; a moved field block would be an orphan wall. |
| Keycard Programmer | Finds its installation by its own position on every use; moved, it would sign cards for the wrong place or none. |

That is every NeroSecurity block; keycards and upgrades are items and are not affected.

## Moving one anyway

Break the block and place it again where you want it, the same as without Create. A broken device leaves its
installation as usual; link the new one again with a Linking Tool set to that hub.

## For pack makers

The tag file is `data/create/tags/block/non_movable.json` with `"replace": false`, so a data pack can add to it.
Removing a NeroSecurity block from it is not supported: the reasons above still apply.
