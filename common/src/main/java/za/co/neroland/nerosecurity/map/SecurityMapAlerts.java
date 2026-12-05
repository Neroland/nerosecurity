package za.co.neroland.nerosecurity.map;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.map.MapAlert;
import za.co.neroland.nerolandcore.map.MapAlerts;
import za.co.neroland.nerolandcore.map.MapLabel;
import za.co.neroland.nerosecurity.NeroSecurityCommon;
import za.co.neroland.nerosecurity.block.alarm.AlarmRules;
import za.co.neroland.nerosecurity.event.SecurityEventType;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.link.PushKind;

/**
 * Located alarm alerts for a map consumer (Core 1.27.0 {@link MapAlerts}).
 *
 * <p>Raised by the link module's event pipeline at exactly the moment, and for exactly the players, it raises its
 * stored Core alert {@code nerosecurity.<installation>.<kind>}: the installation's stored owners, its officers when
 * "notify officers" is on, never the player who caused the event, never anyone by proximity. Only two families are
 * located: the breaches an alarm reacts to ({@link AlarmRules#BREACHES}: laser tripped, motion, door, chest or device
 * forced, field overloaded) and a lockdown starting.
 *
 * <p>The alert sits on the installation's hub (the stored alert is about the installation, not a device), carries
 * the alert's severity and is labelled with the same fixed phrase the stored alert starts with. It names nobody: no
 * actor, no intruder position, no camera or audit data. It is cleared when the alarms are silenced (the in-game
 * button or the companion app's {@code silence_alarm}), and the lockdown alert when the lockdown ends (cleared,
 * auto-released or an operator unlock). A breach alert otherwise lives as long as an alarm stays lit (at least a
 * minute); a lockdown alert at most Core's longest time to live.
 *
 * <p>Nothing is stored or logged: Core hands the alert to its listeners and forgets it.
 */
public final class SecurityMapAlerts {

    /** The link module id the alerts carry. */
    public static final String MODULE_ID = NeroSecurityCommon.MOD_ID;
    /** Shortest time a breach alert is shown, in seconds. */
    public static final int MIN_BREACH_TTL_SECONDS = 60;
    /** How long a lockdown alert may be shown, in seconds: Core's longest. */
    public static final int LOCKDOWN_TTL_SECONDS = MapAlert.MAX_TTL;

    /** Where a raise or a clear goes; the live one is {@link #LIVE}, tests record. */
    public interface Sink {
        void raise(UUID player, MapAlert alert);

        void clear(UUID player, String moduleId, String id);
    }

    /** Core's {@link MapAlerts}. Failures are swallowed: a map is a nice-to-have, the alarm is not. */
    public static final Sink LIVE = new Sink() {
        @Override
        public void raise(UUID player, MapAlert alert) {
            try {
                MapAlerts.raise(player, alert);
            } catch (RuntimeException | LinkageError e) {
                NeroSecurityCommon.LOGGER.debug("[NeroSecurity] map alert skipped ({}).", e.getClass().getSimpleName());
            }
        }

        @Override
        public void clear(UUID player, String moduleId, String id) {
            try {
                MapAlerts.clear(player, moduleId, id);
            } catch (RuntimeException | LinkageError e) {
                NeroSecurityCommon.LOGGER.debug("[NeroSecurity] map alert clear skipped ({}).",
                        e.getClass().getSimpleName());
            }
        }
    };

    private static final Set<PushKind> BREACH_KINDS;

    static {
        EnumSet<PushKind> breaches = EnumSet.noneOf(PushKind.class);
        for (SecurityEventType type : AlarmRules.BREACHES) {
            PushKind.of(type).ifPresent(breaches::add);
        }
        BREACH_KINDS = java.util.Collections.unmodifiableSet(breaches);
    }

    private SecurityMapAlerts() {
    }

    /** The breach kinds that become located alerts (an alarm reacts to each). Pure. */
    public static Set<PushKind> breachKinds() {
        return BREACH_KINDS;
    }

    /** Whether a stored alert of {@code kind} is also raised as a located alert. Pure. */
    public static boolean located(@Nullable PushKind kind) {
        return kind != null && (BREACH_KINDS.contains(kind) || kind == PushKind.LOCKDOWN_ENTERED);
    }

    /**
     * The located kinds an event ends: a silence ends every breach alert, a lockdown ending (cleared,
     * auto-released, operator unlock) ends the lockdown alert; anything else ends nothing. Pure.
     */
    public static Set<PushKind> clearedBy(@Nullable SecurityEventType type) {
        if (type == null) {
            return Set.of();
        }
        return switch (type) {
            case ALARM_SILENCED -> BREACH_KINDS;
            case LOCKDOWN_EXITED, LOCKDOWN_AUTO_RELEASED, ADMIN_UNLOCK -> Set.of(PushKind.LOCKDOWN_ENTERED);
            default -> Set.of();
        };
    }

    /** {@code <installationId>/<kind>}: one alert per installation and kind, so a later raise replaces it. Pure. */
    public static String alertId(UUID installationId, PushKind kind) {
        return installationId + "/" + kind.jsonName();
    }

    /** A lockdown alert's time to live; a breach alert's is the alarm's lit time, at least a minute. Pure. */
    public static int ttlSeconds(PushKind kind, int alarmActiveTicks) {
        if (kind == PushKind.LOCKDOWN_ENTERED) {
            return LOCKDOWN_TTL_SECONDS;
        }
        int lit = (Math.max(0, alarmActiveTicks) + 19) / 20;
        return Math.min(MapAlert.MAX_TTL, Math.max(MIN_BREACH_TTL_SECONDS, lit));
    }

    /**
     * The located alert for {@code kind} at {@code installation}'s hub, or null when the kind is not located or the
     * installation has no hub. The label is the kind's fixed phrase (the stored alert's own sentence). Pure.
     */
    public static @Nullable MapAlert alert(Installation installation, PushKind kind, int ttlSeconds) {
        if (installation == null || !located(kind)) {
            return null;
        }
        DevicePos hub = installation.hubPos();
        if (hub == null) {
            return null;
        }
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, hub.dimension());
        return MapAlert.of(alertId(installation.id(), kind), MODULE_ID, kind.severity(), dimension, hub.pos(),
                ttlSeconds).withLabel(MapLabel.translatable(kind.phraseKey()));
    }
}
