package za.co.neroland.nerosecurity.menu.turret;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.NeroSecurityCommon;
import za.co.neroland.nerosecurity.access.AccessAction;
import za.co.neroland.nerosecurity.access.AccessDecision;
import za.co.neroland.nerosecurity.access.AccessLevel;
import za.co.neroland.nerosecurity.access.AccessResolver;
import za.co.neroland.nerosecurity.block.SecurityDevice;
import za.co.neroland.nerosecurity.block.turret.TurretBlockEntity;
import za.co.neroland.nerosecurity.config.NeroSecurityConfig;
import za.co.neroland.nerosecurity.event.SecurityEvent;
import za.co.neroland.nerosecurity.event.SecurityEventBus;
import za.co.neroland.nerosecurity.event.SecurityEventType;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.menu.MenuOpener;
import za.co.neroland.nerosecurity.menu.turret.TurretPayloads.TurretConfigure;
import za.co.neroland.nerosecurity.menu.turret.TurretPayloads.TurretSnapshot;
import za.co.neroland.nerosecurity.platform.Services;
import za.co.neroland.nerosecurity.platform.VersionCompat;
import za.co.neroland.nerosecurity.registry.SecurityTags;
import za.co.neroland.nerosecurity.telemetry.NeroSecurityTelemetry;

/** Server side of the turret screen: every open and every change is resolved again for the sender. */
public final class TurretPayloadHandlers {

    private TurretPayloadHandlers() {
    }

    /** A player used a turret (server thread): refuse an unlinked one, resolve, send the snapshot, open the menu. */
    public static void openSettings(ServerPlayer player, TurretBlockEntity turret) {
        if (!(turret.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Installation installation = turret.installationNow(level);
        if (installation == null) {
            VersionCompat.overlay(player, Component.translatable("device.nerosecurity.unlinked"));
            return;
        }
        AccessDecision decision = resolveConfigure(player, installation, turret.devicePos(level));
        if (!decision.allowed()) {
            VersionCompat.overlay(player, decision.message());
            SecurityDevice.denyFeedback(player, turret.getBlockPos());
            return;
        }
        turret.adoptGround(player, level);
        sendSnapshot(player, level, turret, true, null);
        MenuOpener.open(player, turret);
    }

    /** The settings decision ({@code CONFIGURE_DEVICE} at OFFICER); re-run for every change and by the open menu. */
    public static AccessDecision resolveConfigure(ServerPlayer player, @Nullable Installation installation, DevicePos at) {
        AccessLevel required = installation == null ? AccessLevel.PUBLIC : AccessLevel.OFFICER;
        return AccessResolver.DEFAULT.resolve(player, installation, AccessAction.CONFIGURE_DEVICE, required, at, null);
    }

    private static void sendSnapshot(ServerPlayer player, ServerLevel level, TurretBlockEntity turret, boolean ok,
            @Nullable Component message) {
        Services.NETWORK.sendToPlayer(player, new TurretSnapshot(turret.getBlockPos(), turret.settings(),
                nearby(level, turret), NeroSecurityConfig.isTurretsEnabled(), NeroSecurityConfig.isTurretsTargetPlayers(),
                ok, message));
    }

    /** The kinds of creature around the turret that a rule can matter for, in alphabetical order. */
    private static List<String> nearby(ServerLevel level, TurretBlockEntity turret) {
        return level.getEntitiesOfClass(Mob.class, new AABB(turret.getBlockPos()).inflate(turret.range()),
                mob -> !SecurityTags.is(mob, SecurityTags.TURRET_NEVER)).stream()
                .map(TurretBlockEntity::typeId).distinct().sorted().limit(TurretPayloads.MAX_NEARBY).toList();
    }

    public static void handleConfigure(TurretConfigure payload, ServerPlayer player) {
        runSafely(player, "turret_configure", () -> {
            TurretBlockEntity turret = bound(player, payload.pos());
            if (turret == null || !(turret.getLevel() instanceof ServerLevel level)) {
                return;
            }
            Installation installation = turret.installationNow(level);
            if (installation == null) {
                player.closeContainer();
                player.sendSystemMessage(Component.translatable("device.nerosecurity.unlinked"));
                return;
            }
            DevicePos at = turret.devicePos(level);
            AccessDecision decision = resolveConfigure(player, installation, at);
            if (!decision.allowed()) {
                player.closeContainer();
                player.sendSystemMessage(decision.message());
                SecurityDevice.denyFeedback(player, turret.getBlockPos());
                return;
            }
            if (payload.settings().equals(turret.settings())) {
                sendSnapshot(player, level, turret, true, null);
                return;
            }
            turret.setSettings(payload.settings());
            SecurityEventBus.publish(SecurityEvent.of(SecurityEventType.DEVICE_CONFIGURED, installation.id(), at,
                    player.getUUID(), System.currentTimeMillis()));
            sendSnapshot(player, level, turret, true, Component.translatable("turret.nerosecurity.configured"));
        });
    }

    /** The turret the sender's open menu is bound to, if it is at {@code claimed}; null for a stale or forged payload. */
    private static @Nullable TurretBlockEntity bound(ServerPlayer player, @Nullable BlockPos claimed) {
        if (!(player.containerMenu instanceof TurretMenu menu) || claimed == null || !claimed.equals(menu.pos())
                || !menu.stillValid(player) || menu.turret() == null || menu.turret().getLevel() != player.level()) {
            NeroSecurityCommon.LOGGER.debug("[NeroSecurity] stale turret payload dropped");
            return null;
        }
        return menu.turret();
    }

    /**
     * Runs a handler body; an unexpected failure fails closed. Logged and reported by payload type and exception class
     * only (never a name, UUID or position); the screen is closed and the sender told.
     */
    private static void runSafely(ServerPlayer player, String payloadType, Runnable body) {
        try {
            body.run();
        } catch (RuntimeException | LinkageError e) {
            NeroSecurityCommon.LOGGER.warn("[NeroSecurity] turret payload {} failed ({}); nothing was changed after the failure.",
                    payloadType, e.getClass().getName());
            NeroSecurityTelemetry.captureHandledException(e, "turret_payload", payloadType);
            try {
                player.closeContainer();
                player.sendSystemMessage(Component.translatable("hub.nerosecurity.failed"));
            } catch (RuntimeException | LinkageError ignored) {
                // The player simply does not get the notice.
            }
        }
    }
}
