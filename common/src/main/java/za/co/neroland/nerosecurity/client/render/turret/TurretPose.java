package za.co.neroland.nerosecurity.client.render.turret;

import za.co.neroland.nerosecurity.client.SecurityColours;
import za.co.neroland.nerosecurity.turret.TurretKind;
import za.co.neroland.nerosecurity.turret.TurretState;

/** How a turret's head stands and glows in each state, and how long its shot shows. Pure. */
final class TurretPose {

    /** The nose of a turret without power, and of one out of order. */
    static final float OFF_PITCH = 22.0F;
    static final float BROKEN_PITCH = 42.0F;
    private static final float RECOIL_PIXELS = 1.75F;
    private static final float RECOIL_TICKS = 6.0F;

    private TurretPose() {
    }

    /** The pitch of a head that follows nobody. */
    static float restPitch(TurretState state) {
        return switch (state) {
            case BROKEN -> BROKEN_PITCH;
            case OFF, NO_POWER -> OFF_PITCH;
            case NO_BOLTS, WATCHING, ENGAGING -> 0.0F;
        };
    }

    static boolean sweeps(TurretState state) {
        return state == TurretState.WATCHING || state == TurretState.ENGAGING;
    }

    static int colour(TurretState state) {
        return switch (state) {
            case OFF -> SecurityColours.OFF;
            case BROKEN -> SecurityColours.LOCK;
            case NO_POWER, NO_BOLTS -> SecurityColours.WARN;
            case WATCHING -> SecurityColours.INK_CYAN;
            case ENGAGING -> SecurityColours.REC;
        };
    }

    /** Warnings blink; with animations off they stay lit. */
    static boolean lit(TurretState state, boolean blinkOn, boolean animate) {
        return switch (state) {
            case OFF -> false;
            case BROKEN, NO_POWER, NO_BOLTS -> !animate || blinkOn;
            case WATCHING, ENGAGING -> true;
        };
    }

    static float recoil(float ticksSinceShot) {
        return ticksSinceShot < 0.0F || ticksSinceShot >= RECOIL_TICKS ? 0.0F
                : RECOIL_PIXELS * (1.0F - ticksSinceShot / RECOIL_TICKS);
    }

    /** How long a shot shows, in ticks: a bolt's streak is short, an arc crackles, a pulse fades. */
    static float shotTicks(TurretKind kind) {
        return switch (kind) {
            case BOLT -> 3.0F;
            case ARC -> 7.0F;
            case SUPPRESSOR -> 10.0F;
        };
    }

    static float shot(TurretKind kind, float ticksSinceShot) {
        float all = shotTicks(kind);
        return ticksSinceShot < 0.0F || ticksSinceShot >= all ? 0.0F : 1.0F - ticksSinceShot / all;
    }

    /** A repeatable number in -1..1 for the kinks of an arc. */
    static float jitter(int seed, int index) {
        int h = seed * 0x9E3779B1 + index * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0xC2B2AE3D;
        h ^= h >>> 13;
        return (h & 0xFFFF) / 32767.5F - 1.0F;
    }
}
