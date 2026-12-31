# Changelog

All notable changes to **NeroSecurity** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed

- For contributors: `tools/launch.py`, which the Run, Debug and Server tasks use, also starts on Python 3.8.

## [0.19.0] - 2026-12-28

### Changed

- Block textures have new, slightly brighter shading. Every block keeps its own colours. The
  Security Monitor and Keycard Programmer screens, laser beams, force fields, the alarm's lit dome and light beam, and
  the small status lights on devices look the same as before.
- Requires Neroland Core 1.39.2.
- For contributors: block textures are finished by `tools/neroland_style.py` (`--check`), and
  `tools/gen_security_textures.py` writes them through it.
- For contributors: the Run, Debug and Server tasks in the workspace now build the Neroland mods they need before the game
  starts, through `tools/launch.py`, and the Fabric jars Gradle asks for whichever loader you start. They also cover
  Minecraft 26.4.1.

## [0.18.0] - 2026-12-27

### Added

- Three turrets that link to a Security Hub like any other device:
  - **Bolt Turret**: shoots one target at a time with Turret Bolts, which a hopper can feed in.
  - **Arc Turret**: short range and energy only; its arc hits up to four targets at once.
  - **Suppressor**: does no damage; slows up to three targets and outlines them through walls.
- Turrets shoot hostile mobs they can see. They never shoot pets, villagers, golems or livestock, nor the Nerans,
  companions and guards of the other Nero mods. On a turret's screen you can set each kind of creature nearby to always
  or never.
- Turrets take Range, Speed, Efficiency and Strength Modules, four in total.
- Raiders wear down turrets and force field emitters they stand next to or shoot at, and add load to force fields. A
  worn-out device stops working but keeps everything inside; a Field Repair Kit repairs it. Servers can switch this off
  with `raidersWearDevices`.
- Alarms can react to a turret that starts shooting (off by default) and to a device broken by raiders (on by default).
- The NeroLink app data has turret counts and states, and owners get a notification when raiders break a device.
- Server settings: `turretsEnabled`, `turretsTargetPlayers` (off by default; even when on, only intruders during a
  lockdown and only where PvP is on), `turretRange`, `turretMaxRange`, `maxTurretsPerInstallation`,
  `turretScansPerTick`, `turretDamageMultiplier` and `raidersWearDevices`.
- Turrets in `/nerosecurity gallery` and in the demo world exhibit.

### Changed

- A force field emitter's screen shows its condition.
- Requires Neroland Core 1.39.0.
- Builds against NeroEconomy 0.15.0, NeroFactions 0.15.0, NeroColonies 1.10.0 and Nerospace 2.24.0.
- Updated the Neroland build plugins to 0.6.3 and NeoForge to its latest build.

### Fixed

- Crash reports no longer blame NeroSecurity for a mixin of another mod that failed earlier in the same session.

## [0.17.0] - 2026-12-24

### Added

- A NeroSecurity exhibit in Neroland Core's demo world (Singleplayer, Nero Mods Demo) on Minecraft 26.3 and newer:
  a control desk, a guarded cell with laser beams and a camera, a Security Door and a Blast Door, a keycard desk and a
  force field vault. It belongs to nobody, and its log never names a visitor.

### Changed

- Requires Neroland Core 1.37.3.
- Builds against NeroEconomy 0.14.1, NeroColonies 1.7.1.
- Updated the Neroland build plugins to 0.6.1.
- Updated NeoForge, Forge and Fabric API to their latest builds.
- Crash reports name two tags differently (`mc_side` and `build`), because Sentry reserves the old names.
- Rewritten store page description: shorter, current, with a first-hour guide.

### Fixed

- The creative inventory no longer crashes when a Forge client joins a server without NeroSecurity.
- Keycard Programmers, Security Monitors, cameras, laser nodes, alarms and force field emitters no longer hide the faces
  of the blocks next to them, so the walls and floor around them no longer show through.
- Dissolving an installation deletes its whole log. Before, the last entry was written again afterwards and stayed until its retention ended.
- On Fabric, door power is registered once, which removes two start-up warnings.

## [0.16.0] - 2026-12-20

### Added

- Minecraft 26.4.1 on NeoForge, Fabric and Forge.

### Changed

- The Minecraft 26.4 builds now declare 26.4 only; 26.4.1 has its own builds.
- Requires Neroland Core 1.37.0.
- Updated NeoForge for 26.4 to 26.4.0.34-beta and Forge for 26.4 to 26.4-67.0.8.
- Updated the Neroland build plugins to 0.6.0.

## [0.15.4] - 2026-12-17

### Added

- Gallery images in `art/gallery/`, taken by the new `captureGallery` Gradle task (a Fabric 26.4 client game test that
  builds the gallery scene and saves 1920x1080 screenshots; see `art/gallery/README.md`).

### Changed

- Builds against Neroland Core 1.35.2, NeroEconomy 0.13.2, Nerospace 2.19.3, NeroFactions 0.12.3, NeroColonies 1.5.2. Neroland Core 1.35.2 or newer is now required.

## [0.15.3] - 2026-12-15

### Fixed

- Secure Chest: the faces of blocks next to a Secure Chest no longer disappear, so the ground and walls around it
  no longer show through. The chest now has its real, chest-sized outline and collision box (like a vanilla chest)
  instead of a full block.

## [0.15.2] - 2026-12-14

### Changed

- Build: Gradle 9.9.4 and the Neroland convention plugins 0.5.0 (Stonecutter 0.10.1, Fabric Loom 1.20.2,
  ForgeGradle 7.0.42).
- Dependencies: NeoForge 26.4.0.31-beta, Fabric API 0.155.5+26.1.2, Fabric API 0.161.2+26.2, Fabric API 0.169.4+26.3,
  Fabric API 0.169.4+26.4, Neroland Core 1.35.1, Sentry 8.68.0.
- CI: every GitHub Action now follows its latest major tag, so fixes and minor updates arrive without a change here.
- Tooling: markdownlint 0.42.2 for the local Gradle helper server.

## [0.15.1] - 2026-12-13

### Fixed

- NeoForge 26.4: on an older NeoForge beta the game crashed when a player left the server, because NeoForge changed
  the player events during the 26.4 betas. On a NeoForge beta line NeroSecurity now requires at least the beta it is
  built against, so the loader asks to update NeoForge instead of crashing.

### Changed

- Dependencies: NeoForge 26.4 updated to 26.4.0.25-beta, Forge 26.2 to 65.1.8, NeroColonies to 1.5.0 and Nerospace
  to 2.19.0.

## [0.15.0] - 2026-12-12

### Added

- Hovering an empty module slot shows which modules the device accepts: the security door (Hardness and Open-Speed
  Modules), the laser grid node and the security camera (Range Module), the force field emitter (Strength and Range
  Modules) and the keycard programmer's Module slot (Encryption Module), with a note that each slot holds one module.

### Changed

- Requires Neroland Core 1.35.0 (for the shared upgrade slot hints).
- Dependencies: NeoForge 26.4.0.24-beta, Forge 26.4-67.0.4; optional NeroEconomy 0.13.1, NeroColonies 1.4.0,
  NeroSpace 2.17.1.

## [0.14.0] - 2026-12-11

### Changed

- Range now comes from Neroland Core's shared **Range Module** (`nerolandcore:range_module`), the same module every
  Nero mod's machines take. Laser grid nodes, security cameras and force field emitters accept it (and anything a
  data pack adds to `neroland:upgrades/range`) with the same effect as before: +4 blocks per module, up to the
  server's cap. NeroSecurity no longer registers its own Range Module, recipe or texture.
- Range Modules from earlier versions turn into Core's when the world loads, in inventories and in the module slots
  of devices already placed, so fitted ranges stay as they were.
- The Encryption, Hardness, Open Speed and Strength Modules are unchanged.
- `/nerosecurity gallery` shows Core's Range Module on the item rack.
- Dependencies: Neroland Core 1.33.0 (required for the shared Range Module), NeoForge 26.4.0.16-beta, Forge
  26.4-67.0.2; optional NeroEconomy 0.12.1, NeroFactions 0.12.2, NeroColonies 1.3.4, NeroSpace 2.15.2.
- Build: the main development target is now Minecraft 26.4 (settings plugin 0.4.0); older lines are backports.

## [0.13.2] - 2026-12-10

### Fixed

- Minecraft 26.4: creating or loading a world no longer stops on "Preparing for world creation". Minecraft 26.4
  accepts only its own command argument types, and this mod's commands used Brigadier's text and number arguments,
  which crashed the command setup. They now use Neroland Core's `CommandArguments`, which picks the right type for
  each Minecraft version; the commands work as before.
  Tab completion goes through `CommandArguments.suggest` too, since 26.4 also rejects Brigadier's own suggestion
  providers.

### Changed

- Dependencies: Neroland Core 1.32.0, NeroEconomy 0.12.0, NeroFactions 0.12.0, NeroColonies 1.3.0, NeroSpace 2.14.0.
- Store page: the NeroLink app is out of beta, so the description now links to the app instead of the beta sign-up.

## [0.13.1] - 2026-12-10

### Fixed

- Crash reporting could crash the game: when another mod logged an error whose exception chain loops back on
  itself, the log listener followed the loop until the stack overflowed and the log call threw. It now walks each
  chain once, stops after 64 exceptions, and never lets its own failure reach the code that was logging.
- The check that skips other mods' mixin failures stops after 32 causes, so a looping cause chain cannot hang it.

### Changed

- Dependencies: Neroland Core 1.31.1.

## [0.13.0] - 2026-12-08

### Added

- Minecraft 26.4 on NeoForge, Fabric and Forge.
- The code is updated for the Minecraft 26.4 API (block sound sets, menu slot sections, the new screen, command permission and client registry calls).

### Changed

- Dependencies: Forge 26.4-67.0.0, NeoForge 26.4.0.4-beta, Fabric API 0.169.3+26.4, Neroland Core 1.31.0, Forge 26.2-65.1.7, Forge 26.3-66.1.11, JEI 29.54.0.123 (26.1.2), JEI 31.25.0.136
  (26.3), NeroColonies 1.2.0, NeroEconomy 0.11.0, Nerospace 2.13.0, the Neroland convention plugins 0.3.0.

## [0.12.0] - 2026-12-05

### Added

- **Located alarm alerts** (Neroland Core 1.27.0 map alerts): when a breach an alarm reacts to (laser grid tripped,
  motion detected, door or chest forced, device broken, force field overloaded) or a lockdown starting raises its
  stored Core alert, the same players (the installation's owners, and officers when "notify officers" is on; never
  the player who caused it) also get a located alert at the installation's hub for a map mod to pin. It carries the
  stored alert's severity and fixed phrase and nothing about who caused it or where. Silencing the alarms (in game
  or with the app's `silence_alarm`) clears the breach alerts; a lockdown ending (cleared, auto-released or an
  operator unlock) clears the lockdown alert. Otherwise a breach alert lasts as long as an alarm stays lit (at
  least a minute) and a lockdown alert at most ten minutes. Nothing is stored or logged (`map/SecurityMapAlerts`).
- **Installation cards** (Neroland Core 1.27.0 marker cards): each hub marker on the `installations` map layer
  points at the link module's `installations` section for that one installation, asked as the viewer, so a card
  shows exactly the app's row for them (full for owners and officers, the member row for members). No action is
  offered: every link action needs parameters a card cannot supply. Attached only while the link module is
  registered.
- The link section `installations` takes an optional `installation` parameter (an id the requester already
  receives there) and then answers with that one row, under the same visibility rule; an id the requester cannot
  see answers `unknown installation`, as `events` and `devices` do. Schema version unchanged.
- Create compatibility (data only): every NeroSecurity block is in Create's `create:non_movable` block tag
  (`data/create/tags/block/non_movable.json`), so a Create contraption cannot carry a hub, door, secure chest,
  sensor, alarm, monitor, programmer, emitter or field block away from the installation it is linked to by
  position. No dependency on Create; the tag is only read when Create is installed (Create for Minecraft 1.20.1 on
  Forge and Fabric, 1.21.1 on NeoForge). Wiki page `Create-Compatibility.md`.
- Wiki page `Maps.md`.

### Changed

- Dependencies: Neroland Core 1.27.0 (now the minimum); optional siblings NeroEconomy 0.10.0, NeroFactions 0.10.3,
  NeroColonies 1.0.0 and Nerospace 2.11.0; NeoForge, Forge 26.3 and Fabric API patch updates on their Minecraft
  lines.

## [0.11.0] - 2026-12-04

### Added

- **Residents pass** on the Security Door and the Blast Door: a door opens by itself for a living non-player entity
  whose type is in the new entity type tag `nerosecurity:door_residents` (shipped empty; NeroColonies adds its
  Nerans), when one stands within about a block and a half of it. It opens only on protected ground (a claim any
  mod reports to Neroland Core, a colony included), never in a lockdown and never without power where the door
  needs power; it stays open while a resident is in the doorway, then closes on the normal auto-close. Always on
  for an unlinked door; on a linked door a new **Residents pass** toggle in the door settings screen, off by default
  and reset when the door is linked. A resident's opening names nobody, like a redstone opening: nothing about the
  entity is stored, logged or published.
- The block tag `nerocolonies:neran_doors` lists both doors, so NeroColonies' Nerans plan their paths through them
  (inert without NeroColonies).
- The **Gatehouse** for NeroColonies now has one Security Door per level as its south entrance (both halves, on the
  same plot cell on every level, so an upgrade keeps it; billed once, on Gatehouse I), placed unlinked. Its
  residents pass lets the colony's Nerans through. `tools/gen_colony_blueprints.py` checks that every door has both
  halves and that each level has one door, in the south wall; `colony/ColonyBlueprintsTest` checks the same.

### Changed

- Linking a device with the Linking Tool, or placing a Security Hub, on protected ground (a claim any mod reports to
  Neroland Core, a colony included) now needs the claim to let you act there; otherwise it is refused with "This
  spot is claimed, and you may not build here." Nobody can link a device in someone else's claim to their own
  installation.

## [0.10.0] - 2026-12-04

### Added

- The **Gatehouse** for NeroColonies: three blueprint levels of a guard post with a gate passage through it
  (`data/nerosecurity/nerocolonies/blueprints/gatehouse_{1,2,3}.json`). Each level opens the colony's Guard trade
  and is a guard post the Guards patrol to. The only NeroSecurity block in it is the Security Monitor (one, two,
  then four), placed unlinked: it shows, records and publishes nothing until someone links it. No doors, cameras,
  laser grids, alarms, force fields, chests, programmers or hub: Nerans cannot open security doors, and an unowned
  camera or laser could be linked by any installation in range. Needs NeroColonies 1.0.0. Data only: no new block,
  item or recipe, no Java or manifest dependency on NeroColonies, and nothing stored. Generated by
  `tools/gen_colony_blueprints.py` (`--check` fails on drift); the display names are in `en_us`;
  `colony/ColonyBlueprintsTest` checks them; wiki page `Colony-Gatehouse.md`.

## [0.9.2] - 2026-12-03

### Changed

- Build: the Gradle scripts use neroland-gradle 0.2.0. Maven Central dependencies are fetched through Google's
  mirror first, so release builds stall less often when Maven Central is slow (`-Pneroland.centralMirror=false`
  turns the mirror off).
- Build: the shared plugins now know which JEI Fabric artifacts exist for each Minecraft line, so the
  `jei_fabric_<mc>=false` overrides in `gradle.properties` are gone.
- The GitHub wiki copy of each page now opens with a link to the same page on nerolandmc.net (wiki publish workflow only; the mod is unchanged).

## [0.9.1] - 2026-12-02

### Changed

- Build: the Gradle scripts now use the shared Neroland convention plugins (`za.co.neroland.*` from
  [neroland-gradle](https://github.com/Neroland/neroland-gradle)), so they hold only what NeroSecurity does
  differently.

### Fixed

- The 26.x jars now declare an upper Minecraft bound (for example `[26.3,26.4)` on NeoForge, `>=26.3 <26.4` on
  Fabric), so they no longer claim to load on newer Minecraft versions they were never built for.
- Forge: `mods.toml` now declares the minimum Forge build NeroSecurity was compiled against.
- Forge: the bundled Sentry is now the same version NeroSecurity compiles against (8.64.0, was 8.45.0).

## [0.9.0]

### Added

- Minecraft 1.21.3, 26.1 and 26.1.1 on Fabric, Forge and NeoForge.
- Minecraft 1.20.2 and 1.20.3 on NeoForge (20.2.93 and 20.3.8-beta).

## [0.8.2]

### Changed

- Build: every Gradle script is now Kotlin DSL (`settings.gradle.kts`, `stonecutter.gradle.kts` and each loader's `build.gradle.kts`). The conversion is one to one: the jars, their contents and the build tasks are unchanged. The inert root `build.gradle` is now an inert `build.gradle.kts`, kept so Dependabot still finds the Gradle project.

## [0.8.1]

- Fabric supports Minecraft 1.20 through 1.20.6. Forge supports 1.20 through 1.20.4 and 1.20.6. NeoForge supports 1.20.4 through 1.20.6, with the Forge jar for legacy NeoForge 1.20.1.
- Use the Neroland Core build for the same Minecraft version and loader. Minecraft 1.20.x builds require Core 1.23.0 or newer, and the NeoForge 1.20.5 build requires Core 1.24.0 or newer. Both require Core below 2.0.

## [0.8.0] - 2026-11-22

### Added

- NeroSecurity's data is part of Neroland Core's `/neroland data exportme`: the same document as `/nerosecurity privacy export` (installations you own, memberships, keycards bound to you, audit rows naming you, your opt-out), built in memory and never written to disk. Requires Neroland Core 1.20.1.
- Neroland Core's land-protection check: other Neroland mods now leave security hubs, linked devices and standing force-field blocks alone (radiation, explosions, automated breaking), and ask NeroSecurity's own access rules before a player acts on a linked device or hub.

### Fixed

- Error reporting no longer shares Sentry's global client with other mods. Every Neroland mod bundles the same Sentry library, so only the last mod to start kept reporting and its filter dropped everyone else's reports; NeroSecurity now reports through its own client. Nothing about what is sent changed.

## [0.7.2] - 2026-11-26

### Added

- A public, stable access API for other mods: `za.co.neroland.nerosecurity.api.SecurityAccess.mayOpen(player, level, pos)` answers whether a player may open a device, using the same rules as opening it by hand. It returns true when no installation covers the device.
- Two new player milestone gates. `nerosecurity:first_encrypted_keycard` opens when you write your first encrypted keycard. `nerosecurity:fortress` opens for an installation's owners when a hub has at least four security cameras, a force field emitter and a blast door linked. Like the other milestones, they are records only and never decide access.

## [0.7.1] - 2026-11-21

### Changed

- Hovering a gauge now shows what it is, how much, and the rate.

- Transitioning to stable versions: the alpha/beta label is dropped from the version number, so this release is **0.7.1** (previously 0.7.1-beta.1). Nothing else changes with the version label.

## [0.7.1-beta.1] - 2026-11-16

### Added

- Map layers through Neroland Core's map API: your installations' hubs, their linked devices and the footprint of each loaded force field, shown only to the installation's owners, officers and members. Shown by a map mod that reads Core's map registry; nothing changes without one.

### Dependencies

- Updated Neroland Core from 1.17.6 to 1.19.0 (1.19.0 adds the map API).

## [0.7.0-beta.1] - 2026-11-14

### Changed

- **Faction rules now need NeroFactions 0.7.0-beta.1 or newer.** The NeroFactions integration now reads
  memberships and tiers through NeroFactions' public API instead of its internals. Access decisions are
  unchanged: a faction member is granted by their tier, capped at the binding's maximum; an outsider
  (including negative standing), an unknown faction or an unrecognised tier grants nothing; and without
  NeroFactions installed the other access rules apply exactly as before.

### Dependencies

- Updated Neroland Core from 1.17.0 to 1.17.6.
- Updated NeroEconomy from 0.5.0-beta.1 to 0.5.1-beta.1.
- Updated NeroColonies from 0.6.1-beta.1 to 0.8.0-beta.1.
- Updated NeroFactions from 0.7.0-beta.1 to 0.7.0-beta.2.
- Updated Nerospace from 2.1.1-beta.1 to 2.2.0.
- Updated Fabric Loader from 0.19.5 to 0.20.1.
- Updated Fabric API (Minecraft 1.21.1) from 0.116.17+1.21.1 to 0.116.18+1.21.1.
- Updated Fabric API (Minecraft 26.3) from 0.162.0+26.3 to 0.166.2+26.3.
- Updated NeoForge (Minecraft 1.21.1) from 21.1.265 to 21.1.266.
- Updated NeoForge (Minecraft 26.1.2) from 26.1.2.116 to 26.1.2.126.
- Updated NeoForge (Minecraft 26.2) from 26.2.0.90 to 26.2.0.93.
- Updated NeoForge (Minecraft 26.3) from 26.3.0.76 to 26.3.0.103.
- Updated Forge (Minecraft 1.21.1) from 1.21.1-52.1.20 to 1.21.1-52.1.21.
- Updated Forge (Minecraft 1.21.11) from 1.21.11-61.2.4 to 1.21.11-61.2.5.
- Updated Forge (Minecraft 26.1.2) from 26.1.2-64.1.4 to 26.1.2-64.1.6.
- Updated Forge (Minecraft 26.2) from 26.2-65.1.4 to 26.2-65.1.6.
- Updated Forge (Minecraft 26.3) from 26.3-66.0.11 to 26.3-66.1.8.
- Updated JEI (Minecraft 26.1.2) from 29.47.0.109 to 29.53.0.115.
- Updated JEI (Minecraft 26.2) from 30.42.0.236 to 30.48.0.244.
- Updated JEI (Minecraft 26.3) from 31.12.0.65 to 31.17.0.113.
- Updated the EMI port for Minecraft 26.3 to build+62 on Fabric and NeoForge.
- Updated Open Parties and Claims (Minecraft 1.21.1) from 0.32.7 to 0.33.0.
- Updated Open Parties and Claims (Minecraft 1.21.8) from 0.32.7 to 0.33.0.
- Updated Open Parties and Claims (Minecraft 1.21.10) from 0.32.7 to 0.33.0.
- Updated Open Parties and Claims (Minecraft 1.21.11) from 0.32.7 to 0.33.0.
- Updated Open Parties and Claims (Minecraft 26.1.2) from 0.32.7 to 0.33.0.
- Updated Open Parties and Claims (Minecraft 26.2) from 0.32.7 to 0.33.0.
- Updated Open Parties and Claims (Minecraft 26.3) from 0.32.8 to 0.33.0.
- Updated Stonecutter from 0.9.8 to 0.10.
- Updated the Gradle distribution from 9.8.1 to 9.9.1.
- Updated the Sentry Java SDK from 8.60.0 to 8.64.0.

## [0.6.0-beta.1] - 2026-10-30

NeroSecurity now runs on Minecraft 1.21.x as well as 26.x. Requires Neroland Core 1.17.0.

### Added

- **Minecraft 1.21.x builds.** NeroSecurity now ships for Minecraft 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10
  and 1.21.11 on NeoForge, Forge and Fabric, next to the existing 26.1.2, 26.2 and 26.3 builds (27 jars in
  all). The 1.21.8 build also runs on 1.21.7, and the 1.21.10 build also runs on 1.21.9. The 1.21.x builds
  need Java 21.
- On 1.21.1 encoded keycards keep the plain card look (no coloured level band); the card data and access
  rules are the same as everywhere else.

### Changed

- Now requires Neroland Core 1.17.0 or later.
- Optional integrations now target NeroEconomy 0.5.0-beta.1, Nerospace 2.1.1-beta.1, NeroFactions 0.6.1-beta.1 and
  NeroColonies 0.6.1-beta.1 or later.
- **NeroSecurity now has its own creative tab.** Every NeroSecurity block and item moved out of Neroland
  Core's tab into a dedicated NeroSecurity tab, in the same order.

### Fixed

- Crafting recipes now unlock in the recipe book the first time a player picks up one of their ingredients (17 recipe-unlock advancements, generated by `tools/gen_recipe_unlocks.py`; run it again after adding a recipe, `--check` verifies).
- **Block and loot drops work as intended on Minecraft 26.3** (NeoForge, Fabric and Forge). Minecraft
  26.3 changed the loot-table file format and silently ignores the old one, so conditions and drop
  modifiers (explosion survival, door/slab block-state checks, drop counts, random chances) were skipped.
  The 26.3 builds now ship every loot table in the new format. 26.1.2 and 26.2 were not affected.
- The Security Hub and Keycard Programmer now need an iron pickaxe or better to drop, like every other
  security block.

## [0.5.0-beta.1] - 2026-10-17

The first build with gameplay. Requires Neroland Core 1.15.0. Scope cuts and known gaps are listed at the bottom.

### Added

- **Gallery command.** `/nerosecurity gallery` (operator, creative) builds a lit showcase of every block as a
  linked, powered installation named "Gallery", `gallery clear` takes it down cleanly, and the client-side
  `/nsecgallery capture` shoots a fixed screenshot list of it.
  An "Access denied" bay at the far end holds a second installation nobody is a member of, with a penned
  visitor mob tripping its beams and camera, so the refusal side (deny feedback, alarm, lamp, monitor, foreign
  keycards) is on show too; `gallery clear` dissolves every hub inside the footprint.
- **Hub break.** An operator may now break a Security Hub without sneaking (the override is the deliberate
  act); a stored owner still sneaks, and nobody else makes progress.
- **Access levels and resolution.** A fixed four-rung ladder, PUBLIC < MEMBER < OFFICER < OWNER, plus a
  server-operator ADMIN override that no in-game action can revoke. Every access decision goes through one
  server-side resolver: it asks every access source, any deny wins, and otherwise the highest grant applies.
  Nothing is cached on the client.
- **Installations.** The unit of administration: owners, members with levels, linked device positions,
  lockdown state and a per-installation secret (kept server-side, never sent to clients or logs).
- **Security Hub** block. Placing one creates an installation you own; it is the only place membership is
  edited. Only an owner (sneaking) or an operator can break it; breaking it dissolves the installation, and
  any other removal (explosion, commands) leaves the installation orphaned for an operator to clean up.
- **Linking Tool** item. Sneak-use on a hub to select it, then use it on a security device to link it.
  The hub itself is never a linkable device.
- **Keycards.** Every encoded card is signed with its installation's server-side secret, so a card cannot be
  edited to raise its level or moved to another installation; a card from a different installation is a
  dead card. Each installation keeps a ledger of the cards it issued: an owner can revoke one card or all of
  them (`/nerosecurity keycards <installation> list|revoke <serial>|revokeall`). Cards can be bound to the
  person who wrote them. A card only ever grants access — it never overrides a denial or an operator, and during a
  lockdown only an OWNER card still works. Cards open doors, chests, force fields and sensors but do not
  administer: the hub, linking, members, lockdown, the log, alarms, settings and card management need a stored
  member at the right level. No player id is stored on the card itself.
- **Keycard Programmer.** Writes, copies and wipes cards. You can only write cards below your own level
  (owners can write owner cards); cards above OFFICER must be encrypted by default
  (`keycardBasicMaxLevel`). Encrypted cards can only be copied by an owner at a programmer fitted with an
  Encryption Module, and their tooltip hides level and serial. Writing your first card records the
  *first keycard* milestone.
- **Security Door** (1×2) and **Blast Door** (2×2). Set the minimum level, keycard-only mode and redstone
  behaviour per door. Sealed during lockdown except to owners and operators. They use Neroland Core power
  when it is available, but by default they work without it (`doorsRequirePower=false`); when power is
  required, an unpowered door still opens for its owner. Hardness and Open Speed modules; blast resistance is
  capped (`doorMaxBlastResistance`). Doors stay breakable, and breaking one you could not open is logged as a
  forced entry.
- **Secure Chest.** Checks access when opened. Automation (hoppers, pipes) only reaches it when the
  installation allows it (`/nerosecurity automation <installation> off|member|officer`, owner only) and never
  during lockdown or in keycard-only mode. Opening and changing a chest is recorded without its contents;
  it has no comparator output so its fill level stays private. Contents always drop when broken.
- **Modules:** Encryption, Hardness, Open Speed, Range, Strength.
- **Boss-proof blocks.** The hub, field blocks and every device (doors, chest, programmer, monitor, laser node,
  camera, alarm, emitter) are in `minecraft:wither_immune` and `minecraft:dragon_immune`, so a wither or the
  dragon cannot delete them or orphan an installation; mining and overloading still work.
- **Force Field Emitter.** Projects a plane or box of field blocks that permitted players walk through and
  everyone else (and every mob, projectile or vehicle) bumps into. During a lockdown only owners pass. Power
  draw grows with area and strength; Strength and Range modules raise them up to `maxFieldStrength` and
  `fieldMaxRange`. Fields can be overloaded by sustained attacks or explosions (`forceFieldBreachable`, on by
  default) and come back after a cooldown, and the emitter itself can always be broken, so a field slows a raid
  down rather than making a base unraidable. Owners always pass their own fields, keycard-only included, and
  only an owner can switch a field to keycard-only. Lockdown raises a field to full strength without resetting its
  overload, breaking and re-placing an emitter does not skip its cooldown, and field blocks can only be removed
  by their owners (or once their emitter is gone). Fields replace grass and snow but not real blocks or water;
  if something blocks part of the shape, the installation logs that the field is obstructed. Fields only fill air (and replaceable plants or snow, which are not restored), are never placed where an entity is standing,
  and never project into land another player's claim protects; note that a closed box can still enclose someone
  who was already inside it. The field blocks are immune to withers and the dragon.
- **`raid-server` preset** (documented values for PvP servers; every other key keeps its default):

  | Key | Default | raid-server |
  |---|---|---|
  | `forceFieldBreachable` | true | true |
  | `maxFieldStrength` | 5 | 3 |
  | `maxFieldArea` | 400 | 256 |
  | `fieldLoadCapacityPerStrength` | 40 | 25 |
  | `fieldLoadDecayPerSecond` | 2.0 | 1.0 |
  | `fieldExplosionLoadPerRadius` | 10 | 15 |
  | `fieldMeleeLoad` | 1.0 | 1.5 |
  | `forceFieldOverloadSeconds` | 60 | 180 |
  | `fieldPowerPerBlockStrength` | 0.25 | 0.5 |
  | `fieldLockdownRaisesToMax` | true | true |
  | `doorMaxBlastResistance` | 3600 | 1200 |
- **Optional integrations** (each only when that mod is installed; NeroSecurity works fully without them):
  - **NeroFactions:** an owner can bind an installation to a faction they belong to; faction members then get
    access by tier (Member → MEMBER, Trusted / Inner Circle → OFFICER), capped by the binding's maximum (MEMBER
    unless the owner chooses OFFICER), never OWNER. Only a stored owner can bind or unbind — not a keycard.
  - **NeroColonies:** bind to a colony you belong to; colony members get access by role (capped, never OWNER).
  - **Nerospace:** bind to a station you own; the station's current owner gets OFFICER.
  - **Open Parties and Claims:** NeroSecurity never lets you do what a claim forbids — a claim can only deny.
  - Commands: `/nerosecurity bind <installation>` shows bindings; `bind faction|colony|station …` and
    `unbind …` are owner-only. A binding to a mod that is later removed stays inactive until you unbind it.
- **Laser Grid Node.** Place two nodes facing each other, both linked to the same installation; a
  non-permitted entity crossing the beam trips it. A node from another installation never extends your beam.
  Optional damage on trip (`laserTripDamage`, default 0) never hurts the installation's own owners or members
  (or their pets), even during a lockdown. Needs power; an unpowered pair goes dark.
- **Security Camera.** A powered presence sensor with a field of view and a slow pan. It never captures
  imagery: it only records that something it was not told to ignore came into view. Members are not logged
  unless the server owner turns on `privacyCameraLogsMembers`.
- **Alarm.** Reacts to the event types you choose with a redstone pulse, a sound, a light, and a chat line to
  online owners (and officers, if an owner turns it on with `/nerosecurity notify-officers <installation>
  on|off`). Alarm storms are coalesced into one message with a "+N more"
  count. Chat names the installation and what happened, never who. Officers can silence an alarm.
- **Alarm-triggered lockdown** (off by default; only an owner can enable it per alarm, and the server can
  disable it with `alarmLockdownEnabled`). It only fires on critical events, releases itself after 5 minutes
  unless an owner confirms it, and cannot fire again for 10 minutes. An owner is never locked out. Each alarm
  only reacts to the events it is subscribed to, and while its lockdown response is on only an owner can change
  its settings (officers can still silence it).
- **Security Monitor.** Shows linked cameras and laser grids with their status, and recent events as
  sentences ("Laser grid tripped — 3 minutes ago"). It never shows who caused an event.
- **Audit log.** Each installation keeps a capped log of security events: when, what kind, which device, and
  who (where the event has a player). Officers and owners can read it with `/nerosecurity log`; every read is
  itself logged.
- **Recording notice.** Armed cameras and laser grids show a lit lens, and you get a one-line message the first
  time each session you enter an area where an installation is recording. The area covers everything its
  sensors can reach, and if a sensor is about to log you before you have seen the notice, you get the notice
  first.
- **Lockdown.** OFFICER or above can enter lockdown at the hub or with `/nerosecurity lockdown`; only an
  owner or operator can clear it. During lockdown effective access drops to OWNER, and an owner can always
  reach their own hub.
- **Lockdown threshold channel.** Entering and leaving lockdown fires Neroland Core's threshold channel
  `nerosecurity:lockdown` so quest packs can react. The scope is an opaque random installation id, never a
  player, name or position. Residual risk: a listener learns that *some* base entered lockdown. Turn it off
  with `lockdownChannelEnabled=false`. This reverses 0.4.0's "no threshold channels" rule for lockdown only;
  no other security event is broadcast.
- **Commands.** `/nerosecurity installations` lists your own installations; `/nerosecurity lockdown
  <installation> on|off`; `/nerosecurity admin unlock|list|dissolve` for operators. Suggestions show short
  installation ids only, scoped to your own installations.
- **Config keys** (all server-authoritative): `lockdownEnabled`, `lockdownChannelEnabled`,
  `maxInstallationsPerPlayer`, `maxMembersPerInstallation`, `maxDeviceDistance`, `maxDevicesPerInstallation`.
- Own network channel `nerosecurity:main`, a menu-open guard, and early registration with Neroland Core's
  player-data erasure hook.
- Unit tests for the resolver, the installation store, erasure conformance, the event bus, the lockdown
  channel and the shipped quest/gate data (run in the NeoForge build).
- **NeroLink companion app module.** Installations, recent events, device status and the legacy summary are
  readable from the NeroLink companion app (your own installations only, no coordinates, no player ids);
  breaches and lockdown changes become grouped phone notifications and stored alerts whose text is only a
  fixed phrase and the installation name; owners can acknowledge alerts and silence alarms from the app, and
  remote lockdown is off unless the server enables it (`linkLockdownMode`). New `/nerosecurity alerts` and a
  counts-only login summary. Config: `linkModuleEnabled`, `pushNotificationsEnabled`, `pushCooldownSeconds`,
  `pushDeniedThreshold`, `pushDeniedWindowSeconds`, `linkLockdownMode`, `linkLockdownAllowOffline`,
  `linkActionAckEnabled`, `linkActionSilenceEnabled`, `loginAlertSummaryEnabled`. See PRIVACY.md.
- **Models and animation.** Every block has a multi-part model. Doors and blast doors slide open and clamp shut
  in lockdown; the secure chest lid opens; laser beams are drawn between paired nodes and flash when tripped;
  cameras pan and turn toward what they saw; alarms spin a beacon; force-field emitters spin their core faster
  as they draw more power; the hub and monitor screens animate. Turn the motion off with
  `renderAnimationsEnabled=false` (client setting): every device then draws as a still frame.
- **All block and item textures in this release are procedurally generated by `tools/gen_security_textures.py`;
  none are hand-painted. They are readable and consistent but not final art.** CI checks every texture (32 px
  wide, at least six colours, animated strips with their `.mcmeta`) and fails on any texture the generator does
  not own.
- **Screens.** New hub screen with an Overview tab (status, lockdown, members, devices, the last five events)
  and a Privacy tab (what the installation records, plus Export / Stop naming me / Erase my data). Keycard
  programmer, door, chest, sensor, alarm, monitor and force-field screens are rebuilt on one toolkit: every
  disabled control says why, lockdown and removals ask for confirmation, and the footer shows the server's
  answer ("Saved." or the reason it refused).
- **Deny feedback.** When a device refuses you, you hear a short buzz, the device flashes and the action bar
  says why. Only you get this feedback.
- **Sounds** use vanilla sound events; there are no custom sounds and no `sounds.json` in this release.
- Keycards show a coloured band for their level in the hotbar; encrypted cards show a purple band and no level.
- Renderers are culled by distance and view (never drawn off-screen). `/nsber` (client command) prints the
  renderer statistics used for the performance budget in `docs/BER-BUDGET.md`.

### Changed

- Crash reporting is now active in official builds (still opt-out with `telemetryEnabled=false`, which takes
  effect on restart). Reports now mask your OS account name and home folder, and are grouped by source.
- The optional NeroEconomy floor is now 0.4.0-beta.1 (the version NeroSecurity is compiled against); the
  runtime version probe is gone.
- Dependabot now targets `main`; the wiki sync refuses to publish pages that reference private planning
  material.

### Privacy

- **Retention defaults (server-authoritative):** audit entries are kept 7 days (`privacyAuditRetentionDays`),
  camera presence entries 60 minutes (`privacyCameraEventRetentionMinutes`), at most 500 entries per
  installation (`privacyAuditMaxEntriesPerInstallation`). Server owners can lengthen retention only up to a
  hard cap of 90 days (`privacyRetentionHardCapDays`). Old entries are purged at start-up, hourly and on read.
- An erasure request also removes the player from every audit entry.
- **Your privacy controls:** `/nerosecurity privacy optout|optin|status|export` and the hub's Privacy tab buttons now work: opting out records you as "anonymous" in every new log row from that moment on (the event itself still fires; rows from before you opted out keep your id until they expire or you ask for erasure, and a record of you reading a security log always names you), export writes a JSON copy of your NeroSecurity data, including the security alerts NeroSecurity raised for you, to `nerosecurity/exports/` in the world folder (one per minute, `privacyExportCooldownSeconds`; deleted after 7 days), and erasure now also clears your opt-out, export file and recording-notice memory and renames an orphaned installation to a neutral name.
- A tamed animal is judged by its owner's access but logged as nobody (its owner is never named for it). Server operators are never logged by sensors.
- Doors, chests, force fields, alarms, monitors and keycard checks now show the recording notice before they log a player who has not had it yet. Monitors, hubs, the app's event list and notifications no longer tell an opted-out player apart from any other player.
- Caught errors sent to error reporting carry the error's type only, never its message, and UUID-shaped text is masked in every report.
- Cameras only share a coarse look direction with nearby clients (rounded, at most every two seconds), and
  sensor settings are no longer sent to clients at all.

- NeroSecurity now stores player data: installation owners and members (as player UUIDs with levels),
  installation names, linked device positions and lockdown state. See PRIVACY.md. A Neroland Core erasure
  request removes a player's member rows; installations they solely own are handed to a tombstone owner and
  flagged orphaned so another player's base is not deleted.

### Known gaps in this build

- The renderer performance budget in `docs/BER-BUDGET.md` has not been measured on a live client yet.
- On Forge, door power can only be fed into the door's controller (bottom) block; NeoForge and Fabric
  accept power through any part. On Fabric, the Hardness module slows breaking but does not raise
  explosion resistance.
- Each installation can issue up to `keycardsPerInstallation` cards (default 512); when full, writing
  refuses until cards are revoked — nothing is silently un-revoked.
- During a lockdown everyone below OWNER counts as an intruder to sensors, so members can trip lasers and
  cameras while the base is locked down.
- FTB Chunks and Flan claims are not supported yet (no stable build for every Minecraft version this mod
  targets); only Open Parties and Claims is.
- The hub screen is for officers and owners; members get the deny message and use the
  `/nerosecurity privacy` commands instead of the Privacy tab.

### Not in this release

Custom sounds; hand-painted art; a read-only member view of the hub; camera imagery of any kind (cameras are
presence sensors only); a lockdown HUD overlay; resource-pack texture variants beyond the generator; nameable
device labels.

## [0.4.0-alpha.1] - 2026-10-11

Quest-pack data and milestone seams. Requires Neroland Core 1.15.0. Still no blocks, items or recipes.

### Added

- **NeroQuests quest pack**: chapter `nerosecurity:access_granted` "Access Granted", 5 player quests (Card
  Stock, First Keycard, Installation Online, Lockdown Drill, Head of Security) that appears in the quest book
  when NeroQuests is installed; inert otherwise, no dependency. The quests are data only today: they become
  completable once the keycard item, security hub and lockdown exist and the code records the milestones
  below. Until `nerosecurity:keycard` is registered NeroQuests drops *Card Stock* at load (its validator
  treats an unknown item from a loaded mod as a typo); the four gate and completion quests load and wait.
- **Milestone gates** (player scope, no `requires`, records only): `nerosecurity:first_keycard`,
  `nerosecurity:installation_online`, `nerosecurity:lockdown_drill`.
- `progression/SecurityMilestones`: one `record(...)` per gate for future security code to call, online or
  offline (Core 1.15.0's `ProgressionGates.open(server, uuid, gate)`). A milestone gate is never read for
  an access decision; access comes from keycards, owners, factions and claims only.

### Changed

- Neroland Core floor raised from 1.13.0 to 1.15.0 (offline-capable progression gates).
- No threshold channels, by design: a crossing about alarms, intrusions or lockdowns would announce that a
  base is under attack right now, so the security event bus stays internal. Quest rewards never change
  access state (no hook gates, no free access level, no door bypass).

## [0.3.0-alpha.1] - 2026-10-11

Optional NeroEconomy seams. No blocks, items or recipes yet.

### Added

- **NeroEconomy seam for paid security tiers** (NeroEconomy stays optional; NeroSecurity builds, loads and
  runs without it): `economy/SecurityEconomy.chargeTier` charges reason `security_tier` into NeroEconomy's
  Reserve and returns an outcome with a player-facing message.
- The rules every security feature keeps around economy blocks (owners always reach their own blocks,
  never break blocks, no economy inspection for access, a failed renewal only downgrades), documented in
  the README and the new wiki page *NeroEconomy integration*.

### Changed

- NeroEconomy is declared as an optional dependency on every loader (Fabric `suggests`, NeoForge
  `optional`, Forge `mandatory = false`, floor `0.3.0-beta.1`) and compiled `compileOnly`.
- Neroland Core (floor 1.13.0) is now a required dependency, and NeroSecurity ships anonymous, opt-out
  crash reporting (see PRIVACY.md).

## [0.2.0-alpha.1] - 2026-09-24

EMI compatibility. No gameplay, id, tag or config change.

### Added

- **EMI support.** NeroSecurity adds no recipes of its own, so nothing needed a plugin. The build now
  compiles against the community EMI Unofficial Port (Unstable), the only EMI build for Minecraft 26.x,
  and dev clients load it with `-PwithEmi` (default runs stay JEI-only). EMI stays optional.

## [0.1.0-alpha.1] - 2026-09-20

Minecraft **26.3** support. No gameplay, id, tag or config change.

### Added

- **Minecraft 26.3** as a new Stonecutter node on every loader — NeoForge `26.3.0.7-beta`,
  Forge `26.3-66.0.2` and Fabric (fabric-api `0.161.0+26.3`, NeoForm `26.3-1`) — built alongside
  26.1.2 and 26.2, so every release now ships **nine** loader × version jars.

### Changed

- VS Code run/debug configurations (`.vscode/launch.json`, `.vscode/tasks.json`) gain the three
  26.3 cells; the "Build all" task now builds all nine.
- CI (`multiloader.yml`, `publish.yml`) builds, attaches and publishes the 26.3 jars.
- JEI pins moved to the newest published builds on each Minecraft version: `29.40.0.101` (26.1.2), `30.35.0.223` (26.2) and `31.3.0.18` (26.3). Compile-time API only — JEI remains a soft dependency and the shipped jar gains no hard requirement.

### 26.3 port notes

- Build: the shared `common/` Java source is now preprocessed by Stonecutter for every non-active node (`stonecutterProcessCommon`), so common code can carry `//? if >=26.3 {` blocks, and `common/src/main/resources-<mc>` overlay folders are merged over the shared resources for matching nodes (`mergeCommonResources`). The active node still compiles the raw `common/` folder.
- Build plugins aligned with Neroland Core: ModDevGradle `2.0.147` (the older 2.0.141 cannot set up NeoForge 26.3), ForgeGradle `7.0.40`, Stonecutter `0.9.8`.

