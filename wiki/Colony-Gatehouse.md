# Colony Gatehouse

Since 0.10.0 NeroSecurity ships a building for NeroColonies: the **Gatehouse**, a guard post with a gate passage
through it that a colony can build in three levels. It gives the colony's Guards a post to work from and to
patrol to.

The Gatehouse is **data only**. It adds no new block, item or recipe to NeroSecurity, and NeroSecurity does not
depend on NeroColonies: without NeroColonies 1.0.0 or newer the files are simply never read.

## The building

| Level | Size (W x D x H) | Stage | Security Monitors inside |
| --- | --- | --- | --- |
| Gatehouse I | 9 x 7 x 6 | Settled | 1 |
| Gatehouse II | 11 x 9 x 6 | Growing | 2 |
| Gatehouse III | 13 x 11 x 6 | Growing | 4 |

It is a Neroland Core building (Nero Alloy walls, Starsteel trim, floor and battlements, Plasma Glass windows,
Void Crystal floor lights) with a three-wide gate passage running straight through it from the south side to the
north side, and Security Monitors standing either side of the passage. Each level is an upgrade of the one
before: the monitors already standing stay where they are, and the colony only adds what is new.

The colony builds it like any other mod building: it starts only when the whole bill is in colony storage, and
the bill is Neroland Core blocks plus the Security Monitors that level adds. A colony may have two Gatehouses.

## What it does for the colony

- Every level opens places in the colony's **Guard** trade, the same as NeroColonies' own Watch Post. How many
  places a building opens, and the most Guards a colony may have, are set by NeroColonies' Guard trade, not by
  the Gatehouse's level.
- It is a **guard post**: Guards on patrol walk between the colony's guard posts, the Gatehouse included.

Guards fight exactly as NeroColonies says they do. The Gatehouse changes nothing about who they fight.

## The monitors

The Security Monitors are the ordinary NeroSecurity block. A colony builder places them **unlinked**, and an
unlinked monitor does nothing but say so when used: it shows nothing, records nothing, needs no power and
publishes no event. It never looks at the colony's people.

A monitor becomes useful when someone links it to an installation with the
[Linking Tool](Getting-Started.md), like any monitor they placed themselves. After that it shows that
installation's cameras, laser grids and recent events to whoever the installation allows (see
[Sensors and Alarms](Sensors-and-Alarms.md)). A colony owner who also runs a NeroSecurity installation can bind it
to the colony (see [Access Levels](Access-Levels.md)) so the colony's Allies and Chiefs may read it.

Linking follows NeroSecurity's usual rules: any owner or officer of an installation whose hub is within
`maxDeviceDistance` of the monitor may link an unlinked device. If someone else links a Gatehouse monitor, the
colony can break it (anyone may break a device) and the colony's own repairs lay a new, unlinked one from
storage.

## What is not in it, and why

The Gatehouse has no security doors, cameras, laser grids, alarms, force fields, secure chests, keycard
programmers or Security Hub:

- **Doors.** Nerans open wooden doors only. A closed security or blast door would shut them out of their own
  building, so the gate is an open passage.
- **Cameras and laser grids.** An unlinked one is dark, but anyone with a hub in range could link it and watch or
  hurt the colony. A colony building should never hand that to a stranger.
- **Alarms, force fields, chests, programmers and the hub.** Each of these needs an owner or an installation to
  mean anything, and a colony builder is neither.

You can still add any of them yourself: they work in a colony exactly as anywhere else.

## Privacy

The Gatehouse stores nothing, and an unlinked monitor writes nothing to any audit log. Once you link a monitor,
it follows NeroSecurity's usual rules. See [Privacy](Privacy.md).

## For pack makers

The blueprints are under `data/nerosecurity/nerocolonies/blueprints/gatehouse_{1,2,3}.json`. A data pack can
replace them; NeroColonies checks them when it loads them and drops a file that breaks its rules, with the reason
in its log.
