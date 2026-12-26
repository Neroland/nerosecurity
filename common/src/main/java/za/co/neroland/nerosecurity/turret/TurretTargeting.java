package za.co.neroland.nerosecurity.turret;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.block.laser.LaserDamageRule;
import za.co.neroland.nerosecurity.installation.Installation;

/**
 * Who a turret may shoot at. Pure, plain-JVM tested; the block entity gathers the facts.
 *
 * <p>In order: a spared type (villagers, golems, Nerans, companions, livestock) and anything with an owner is never a
 * target, whatever the lists say. A player is a target only when the server allows it <b>and</b> its PvP setting is on
 * <b>and</b> the installation is in lockdown <b>and</b> that player has no access and holds no ownership or membership.
 * Then the turret's own lists decide: "never shoot" first, "always shoot" second. Without a list entry, hostile mobs
 * are targets, except the ones that leave people alone until provoked, which are targets only while they are angry.
 */
public final class TurretTargeting {

    /** What a mob is to a turret. Players go through {@link #mayTargetPlayer}. */
    public enum Nature {
        /** A type in {@code nerosecurity:turret_never}. */
        SPARED,
        /** Tamed, hired or otherwise owned. */
        OWNED,
        /** Hostile, or a raider. */
        HOSTILE,
        /** Hostile only when provoked ({@code nerosecurity:turret_neutral}). */
        NEUTRAL,
        /** Anything else. */
        PASSIVE
    }

    private TurretTargeting() {
    }

    /** Whether a mob of type {@code typeId} is a target. */
    public static boolean mayTargetMob(Nature nature, boolean angry, String typeId, TurretSettings settings) {
        if (nature == Nature.SPARED || nature == Nature.OWNED || settings.never().contains(typeId)) {
            return false;
        }
        if (settings.always().contains(typeId)) {
            return true;
        }
        return switch (nature) {
            case HOSTILE -> true;
            case NEUTRAL -> angry;
            default -> false;
        };
    }

    /**
     * Whether a player is a target.
     *
     * @param serverAllows {@code turretsTargetPlayers}
     * @param pvp          the server's PvP setting
     * @param hasAccess    whether the access resolver lets this player open a guest-level door here
     */
    public static boolean mayTargetPlayer(boolean serverAllows, boolean pvp, @Nullable Installation installation,
            boolean lockdown, boolean hasAccess, UUID player) {
        return serverAllows && pvp && lockdown && !hasAccess && installation != null && player != null
                && LaserDamageRule.mayHarm(installation, player);
    }
}
