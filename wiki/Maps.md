# Maps

NeroSecurity does not draw maps itself. It offers your installations to any map mod that reads Neroland Core's
map registry (Neroland Core 1.27.0 or later for the cards and alerts below), and that mod draws them. Without such
a mod nothing here appears and nothing changes.

## Layers

| Layer | Shows | Where by default |
| --- | --- | --- |
| Installations | Each hub, labelled with the installation's name | Minimap and world map |
| Installation devices | Every other linked device, named by its block | World map only |
| Force fields | The footprint of each field whose emitter is loaded, switched on and validly set | Minimap and world map |

You only see an installation you own or have a member row on (owner, officer or member), by the same rule the
companion app uses. Nobody else sees it, and nothing is shown because you happen to be near it.

## Installation cards

Click an installation's hub marker on the world map to open its card (when the map mod supports cards and the
server allows them). The card shows the same details the companion app shows you for that installation:

- an owner or officer sees its status, device counts, power, last event, unread alerts and lockdown state;
- a member sees its name, dimension, their role and whether it is locked down.

The card has no buttons. Silencing alarms, acknowledging alerts and remote lockdown each need a choice (how long,
which alert, on or off), so they stay in the app and in game. The card needs the server's NeroLink link module
switched on (`linkModuleEnabled`), not the NeroLink bridge mod itself.

## Located alerts

When an installation sends you a stored alert (see [NeroLink App and Notifications](Companion-App.md)) for a breach
an alarm reacts to, or for a lockdown starting, the map mod also pins a warning on your map at the installation's
hub:

| What happened | Pinned until |
| --- | --- |
| Laser grid tripped, motion detected, door or chest forced, device broken, force field overloaded | The alarms are silenced (in game or from the app), or as long as an alarm stays lit, at least a minute |
| Lockdown started | The lockdown ends (cleared, released by itself or unlocked by an operator), or ten minutes pass |

The warning goes to exactly the players the stored alert goes to: the installation's owners, its officers when
an owner turned on notify-officers, and never the player who caused it. It reads the same fixed phrase as the
stored alert ("Laser grid tripped", "Lockdown entered"). It never says who did it, and never shows where an
intruder or the tripped device is, any camera footage or anything from the audit log. Power warnings and other
alerts stay in the app only.

`pushNotificationsEnabled = false` turns these off together with notifications and stored alerts.

## Privacy

Nothing on a map is stored by NeroSecurity: markers, cards and located alerts are worked out when the map asks and
then forgotten. They carry installation ids and the positions of your own hub and devices, never a player's name,
id or position. See [Privacy](Privacy.md).

## See also

- [NeroLink App and Notifications](Companion-App.md)
- [Sensors and Alarms](Sensors-and-Alarms.md)
- [Lockdown](Lockdown.md)
- [Force Fields](Force-Fields.md)
- [Home](Home.md)
