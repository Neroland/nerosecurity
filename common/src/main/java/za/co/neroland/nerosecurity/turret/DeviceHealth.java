package za.co.neroland.nerosecurity.turret;

/**
 * The health of a device raiders can wear down (turrets, force field emitters). A device at 0 is broken: it stops
 * working, keeps everything inside and stays in the world until someone repairs it. Pure, plain-JVM tested.
 */
public final class DeviceHealth {

    /** Health one raider next to the device takes off per second. */
    public static final int MELEE_WEAR = 2;
    /** Health one raider's projectile takes off. */
    public static final int PROJECTILE_WEAR = 6;
    /** Raiders counted at one device per second; a crowd does not break it in an instant. */
    public static final int MAX_RAIDERS = 5;
    /** Share of the full health one Field Repair Kit restores. */
    public static final double KIT_SHARE = 0.5D;

    private final int max;
    private int value;

    public DeviceHealth(int max) {
        this.max = Math.max(1, max);
        this.value = this.max;
    }

    public int max() {
        return max;
    }

    public int value() {
        return value;
    }

    public boolean broken() {
        return value <= 0;
    }

    public boolean damaged() {
        return value < max;
    }

    /** Restores a saved value, clamped. */
    public void set(int saved) {
        value = Math.max(0, Math.min(max, saved));
    }

    /** Takes {@code amount} off; true only when this hit broke the device. */
    public boolean wear(int amount) {
        if (amount <= 0 || value <= 0) {
            return false;
        }
        value = Math.max(0, value - amount);
        return value == 0;
    }

    /** One Field Repair Kit; false when there was nothing to repair. */
    public boolean repair() {
        if (!damaged()) {
            return false;
        }
        value = Math.min(max, value + Math.max(1, (int) Math.ceil(max * KIT_SHARE)));
        return true;
    }

    public static int meleeWear(int raiders) {
        return MELEE_WEAR * Math.max(0, Math.min(MAX_RAIDERS, raiders));
    }

    public int percent() {
        return value <= 0 ? 0 : Math.max(1, value * 100 / max);
    }
}
