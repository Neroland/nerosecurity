# NeroSecurity

**Lock the doors, string up the lasers and let the alarm tell you who should not be there.**

![Red laser beams guarding a corridor](https://raw.githubusercontent.com/Neroland/nerosecurity/main/art/gallery/nerosecurity_gallery_04_laser_grid.png)

NeroSecurity is a Minecraft base security mod for anyone who has ever opened a chest and thought "that was full yesterday". Place one Security Hub, link your doors, chests and sensors to it, and decide who gets in. It feels like running your own secret base, and it gives honest raiders something fun to beat.

## Why you'll want it

- 🚨 **Catch intruders in the act.** Cross a laser without permission and the alarm sounds, the light spins and a message reaches you. You can wire it to redstone too.
- 🛡️ **Walk through walls. Only yours.** Force fields let your friends stroll through and stop everyone else, along with mobs and arrows.
- 🎯 **Turrets that know who to shoot.** Bolts for one target, electric arcs for a crowd, or a Suppressor that slows them all. They leave pets, villagers and your cows alone.
- 💳 **Hand out keycards.** Write a card for a visitor, choose what it opens, and cancel it when they leave.
- 🔒 **One big red button.** Start a lockdown and doors seal, chests close and only owners get through.
- 🚪 **Doors that know you.** Sleek security doors and heavy blast doors open for the right people and flash red at the wrong ones.
- 📦 **Chests with manners.** Secure Chests check who is asking, and hoppers only get in if you allow it.
- ⚔️ **Still fair to raid.** Devices can be broken and force fields overload under attack. You are never locked out of your own base.

![A guarded bay with a force field, an alarm and a red access denied stripe](https://raw.githubusercontent.com/Neroland/nerosecurity/main/art/gallery/nerosecurity_gallery_06_access_denied_bay.png)

## Your first hour

1. Craft a **Security Hub** from iron, an observer and a block of redstone. Place it and your base has a security system.
2. Make a **Linking Tool** from redstone, iron and a stick. Sneak and use it on the hub.
3. Craft a **Security Door** from an iron door, iron and redstone. Place it, then use the Linking Tool on it.
4. Open the hub, press **Add** and let a friend in while they are online. Everyone else now needs to knock.
5. Add an **Alarm** made from iron, redstone and a note block. It works without power and reacts when a door is refused or forced.

## Even better together

All of these are optional.

- **[NeroTech](https://www.curseforge.com/minecraft/mc-mods/nerotech)**: make the power that lasers, cameras, turrets and force fields run on.
- **[NeroFactions](https://www.curseforge.com/minecraft/mc-mods/nerofactions)**: give your faction members access based on their standing.
- **[NeroColonies](https://www.curseforge.com/minecraft/mc-mods/nerocolonies)**: give colony allies access, and let colonies build a guarded Gatehouse.
- **[Nerospace](https://www.curseforge.com/minecraft/mc-mods/nerospace)**: tie a base to a space station you own.
- **[NeroMaps](https://www.curseforge.com/minecraft/mc-mods/neromaps)**: see your bases and get a warning pin when one is under attack.

## Good to know

- **Minecraft 1.20 to 26.4.1** on NeoForge (1.20.2 and later), Forge (every version except 1.20.5) and Fabric.
- **Requires [Neroland Core](https://www.curseforge.com/minecraft/mc-mods/neroland-core)**, plus Fabric API on Fabric.
- **Power:** doors, chests and alarms work without it by default. Lasers, cameras, force fields and turrets need energy from another mod.
- **Cameras are motion sensors.** They notice someone and raise the alert. They do not show or record pictures.
- **Servers:** Open Parties and Claims is respected, and nearly every limit can be changed in the config.
- **See everything:** operators in creative can run `/nerosecurity gallery`.
- **Modpacks:** allowed and encouraged, no need to ask. Use the official files and credit *NeroSecurity by Neroland* with links to this page and the [GitHub repository](https://github.com/Neroland/nerosecurity). Full terms: [LICENSE](https://github.com/Neroland/nerosecurity/blob/main/LICENSE).

## Links

- 🌐 [NeroSecurity on the Neroland website](https://nerolandmc.net/mods/nerosecurity/)
- 📖 [Wiki](https://github.com/Neroland/nerosecurity/wiki)
- 💬 [Discord](https://discord.gg/ArPXvYUzJG)
- 🐞 [Issues](https://github.com/Neroland/nerosecurity/issues)
- 🗒️ [Changelog](https://github.com/Neroland/nerosecurity/blob/main/CHANGELOG.md)
- 📱 [NeroLink app](https://nerolandmc.net/nerolink/): see your bases and alerts, silence an alarm and choose to get security notifications on your phone.

## Privacy

Crash reports are on by default and contain the error, recent mod activity, version numbers and your list of other mods, sent to Sentry in the EU. They never contain your name, IP address, player ID or world data. To turn them off, set `telemetryEnabled=false` in `config/nerosecurity.properties`. Your server keeps your player ID for bases you own or belong to, and a short log of who did what at which device, for 7 days by default. It never records chat, chest contents or where players walk. Use `/nerosecurity privacy optout` to stay unnamed, `/nerosecurity privacy export` for a copy or `/neroland data eraseme` to be removed. Full details: [PRIVACY.md](https://github.com/Neroland/nerosecurity/blob/main/PRIVACY.md).

---

*Created by Neroland. The project logo was made with the help of AI image tools; in-game art is generated by the project's own tooling and refined by hand.*
