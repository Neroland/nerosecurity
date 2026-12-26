# Turrets

Turrets shoot hostile mobs that come near your base. Link them to a Security Hub like any other device, give them power,
and they look after themselves.

![Three turrets and the wall they guard](https://raw.githubusercontent.com/Neroland/nerosecurity/main/art/gallery/nerosecurity_gallery_11_turrets.png)

## The three turrets

| | Bolt Turret | Arc Turret | Suppressor |
| --- | --- | --- | --- |
| Good at | One target at a time | Groups close together | Slowing a target and showing where it is |
| Damage a shot | 5 | 3 to each target | none |
| Targets a shot | 1 | up to 4 | up to 3 |
| Time between shots | 1 second | 1.25 seconds | 1.5 seconds |
| Range | 12 blocks | 6 blocks | 12 blocks |
| Energy a shot | 40 NE | 200 NE | 60 NE |
| Ammunition | 1 Turret Bolt | none | none |

A Suppressor's targets are slowed and outlined for three seconds, so you see them through walls.

```text
Bolt Turret     Arc Turret      Suppressor      Turret Bolt x4
I D I           C L C           A E A           F
R I R           C R C           I R I           N
S B S           S B S           S B S           N
```

`I` iron ingot, `D` dispenser, `R` redstone (a block of redstone in the Arc Turret), `S` smooth stone, `B` block of iron,
`C` copper ingot, `L` lightning rod, `A` amethyst shard, `E` ender pearl, `F` flint, `N` iron nugget.

## Setting one up

1. Place the turret on a floor, a wall or a ceiling. Its head turns to face what it is aiming at.
2. Link it to your hub with the Linking Tool. A turret without an installation does nothing. One installation can have 16
   turrets.
3. Connect power. Any energy source that works with Neroland Core's energy does; a turret holds 20,000 NE.
4. For a Bolt Turret, **use** it and put Turret Bolts in the slot, or let a hopper fill it.

The light on the head tells you how it is doing:

| Light | Meaning |
| --- | --- |
| Cyan | Watching |
| Red | Shooting |
| Blinking amber | No power, or out of bolts |
| Blinking red | Broken; repair it |
| Dark, head down | Switched off |

## What a turret shoots

A turret shoots only what it can **see**, within its range, in loaded chunks. By default that is every hostile mob.

- **Never:** pets and anything tamed, villagers, golems, livestock and other animals, and the Nerans, companions, guards
  and livestock of the other Nero mods.
- **Only when angry:** endermen and zombified piglins, which leave you alone until somebody provokes them.

**Use** the turret (OFFICER or higher) to change that. The list shows the kinds of creature near it right now. Click a row
to switch between **default**, **always** and **never**. Kinds that are never shot are not listed. A turret keeps up to 16
kinds in each list.

![A turret's screen with its target rules](https://raw.githubusercontent.com/Neroland/nerosecurity/main/art/gallery/nerosecurity_gallery_13_turret_screen.png)

![A Bolt Turret and an Arc Turret with three hostile mobs](https://raw.githubusercontent.com/Neroland/nerosecurity/main/art/gallery/nerosecurity_gallery_12_turrets_engaging.png)

Shots never break blocks. They pass through your own force fields, never through another player's claim. What a turret kills
drops its normal loot. Loot and experience that only a player's kill gives stays behind.

### Players

Turrets do not shoot players. A server can switch that on with `turretsTargetPlayers`. Even then a turret shoots a player
only when **all** of these are true:

- the installation is in [lockdown](Lockdown.md);
- the player has no access to it: never an owner, a member or anyone else it lets in outside a lockdown;
- PvP is on;
- the player is in survival or adventure mode.

## Modules

A turret has four module slots.

| Module | Effect of each one |
| --- | --- |
| Range Module (Neroland Core) | +3 blocks (half that on an Arc Turret), up to the server's limit of 24 |
| Speed Module (Neroland Core) | 25% more shots |
| Efficiency Module (Neroland Core) | 15% less energy a shot |
| Strength Module | 25% more damage and 20% more energy a shot; a Suppressor slows its targets more |

## Damage and repair

**Raiders** wear your defences down: pillagers and the rest of a raid, and the raiders of other Nero mods. A raider standing
next to a turret or a [Force Field Emitter](Force-Fields.md), or shooting at it, lowers its **condition**. Hitting a force
field adds to that field's load, just as a player's hits do.

At zero the device is **broken**. It stops working, but it stays where it is and keeps its bolts, modules and settings. Use
a **Field Repair Kit** (Neroland Core) on it: one kit restores half of its condition, so two make it whole.

A server can switch the wear off with `raidersWearDevices = false`.

## Alarms, the log and your phone

- An [alarm](Sensors-and-Alarms.md) reacts to **Device broken by raiders** from the start. Tick **Turret started shooting**
  to have it react to that as well.
- The log gets one "Turret started shooting" line when a turret opens fire, at most every 30 seconds. It never says what or
  whom it shot at.
- The [NeroLink app](Companion-App.md) shows each turret's state and notifies you when raiders break a device. A turret
  that is shooting does not buzz your phone.

## See also

- [Force Fields](Force-Fields.md)
- [Config](Config.md)
- [Home](Home.md)
