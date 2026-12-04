# Colony Gatehouse

Since 0.10.0 NeroSecurity ships a building for NeroColonies: the **Gatehouse**, a guard post with a gate passage
through it that a colony can build in three levels. It gives the colony's Guards a post to work from and to
patrol to.

The Gatehouse is **data only**. It adds no new block, item or recipe to NeroSecurity, and NeroSecurity does not
depend on NeroColonies: without NeroColonies 1.0.0 or newer the files are simply never read.

## The building

| Level | Size (W x D x H) | Stage | Security Doors | Security Monitors inside |
| --- | --- | --- | --- | --- |
| Gatehouse I | 9 x 7 x 6 | Settled | 1 | 1 |
| Gatehouse II | 11 x 9 x 6 | Growing | 1 | 2 |
| Gatehouse III | 13 x 11 x 6 | Growing | 1 | 4 |

It is a Neroland Core building (Nero Alloy walls, Starsteel trim, floor and battlements, Plasma Glass windows,
Void Crystal floor lights) with a gate passage running straight through it from the south side to the north side.
The entrance on the south side is a **Security Door**; the north end is a three-wide opening. Security Monitors
stand either side of the passage. Each level is an upgrade of the one before: the door and the monitors already
standing stay where they are, and the colony only adds what is new.

The colony builds it like any other mod building: it starts only when the whole bill is in colony storage, and
the bill is Neroland Core blocks plus the Security Door (on Gatehouse I only) and the Security Monitors that level
adds. A colony may have two Gatehouses.

## What it does for the colony

- Every level opens places in the colony's **Guard** trade, the same as NeroColonies' own Watch Post. How many
  places a building opens, and the most Guards a colony may have, are set by NeroColonies' Guard trade, not by
  the Gatehouse's level.
- It is a **guard post**: Guards on patrol walk between the colony's guard posts, the Gatehouse included.

Guards fight exactly as NeroColonies says they do. The Gatehouse changes nothing about who they fight.

## The door

The entrance is the ordinary NeroSecurity [Security Door](Doors-and-Chests.md), placed **unlinked**. An unlinked
door is public: anyone may open and close it by hand, and it publishes no event. Its **residents pass** lets the
colony's Nerans through on their own: when a Neran walks up to it inside the colony's claim, the door opens, stays
open while a Neran is in the doorway, then closes again. It never opens on its own for a player, and never in a
lockdown (see [Doors and Chests](Doors-and-Chests.md#residents-pass)).

If the colony owner links the door to their own installation, it becomes a normal locked door: residents pass is
then off until someone who may configure the door turns it on in the door's settings screen. Like any device in a
claim, only a player the claim allows may link it.

## The monitors

The Security Monitors are the ordinary NeroSecurity block. A colony builder places them **unlinked**, and an
unlinked monitor does nothing but say so when used: it shows nothing, records nothing, needs no power and
publishes no event. It never looks at the colony's people.

A monitor becomes useful when someone links it to an installation with the
[Linking Tool](Getting-Started.md), like any monitor they placed themselves. After that it shows that
installation's cameras, laser grids and recent events to whoever the installation allows (see
[Sensors and Alarms](Sensors-and-Alarms.md)). A colony owner who also runs a NeroSecurity installation can bind it
to the colony (see [Access Levels](Access-Levels.md)) so the colony's Allies and Chiefs may read it.

Linking follows NeroSecurity's usual rules: an owner or officer of an installation whose hub is within
`maxDeviceDistance` of the device may link an unlinked device, and on claimed ground (a colony's claim included)
only if the claim lets them act there. If a device was linked before the claim covered it, the colony can break it
(anyone may break a device) and the colony's own repairs lay a new, unlinked one from storage.

## What is not in it, and why

The Gatehouse has no blast doors, cameras, laser grids, alarms, force fields, secure chests, keycard
programmers or Security Hub:

- **Blast doors.** The entrance already has its Security Door (since 0.11.0); a heavier door is the owner's
  choice to place.
- **Cameras and laser grids.** An unlinked one is dark, but anyone with a hub in range could link it and watch or
  hurt the colony. A colony building should never hand that to a stranger.
- **Alarms, force fields, chests, programmers and the hub.** Each of these needs an owner or an installation to
  mean anything, and a colony builder is neither.

You can still add any of them yourself: they work in a colony exactly as anywhere else.

## Privacy

The Gatehouse stores nothing, and an unlinked monitor or door writes nothing to any audit log. A door opened by a
resident records nothing about who or what opened it. Once you link a device, it follows NeroSecurity's usual
rules. See [Privacy](Privacy.md).

## For pack makers

The blueprints are under `data/nerosecurity/nerocolonies/blueprints/gatehouse_{1,2,3}.json`. A data pack can
replace them; NeroColonies checks them when it loads them and drops a file that breaks its rules, with the reason
in its log.
