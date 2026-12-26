package za.co.neroland.nerosecurity.turret;

/** What a turret is doing, worst reason first. Synced by ordinal: append only. */
public enum TurretState {
    /** Not linked, switched off, or turrets are off on this server. */
    OFF,
    /** Worn out by raiders: does nothing until it is repaired. */
    BROKEN,
    NO_POWER,
    NO_BOLTS,
    WATCHING,
    ENGAGING;

    /** The state from the facts, in the order a player should fix them. */
    public static TurretState of(boolean running, boolean broken, boolean powered, boolean loaded, boolean hasTarget) {
        if (broken) {
            return BROKEN;
        }
        if (!running) {
            return OFF;
        }
        if (!powered) {
            return NO_POWER;
        }
        if (!loaded) {
            return NO_BOLTS;
        }
        return hasTarget ? ENGAGING : WATCHING;
    }

    /** Whether the turret can shoot. */
    public boolean armed() {
        return this == WATCHING || this == ENGAGING;
    }

    public static TurretState byIndex(int index) {
        TurretState[] values = values();
        return index < 0 || index >= values.length ? OFF : values[index];
    }

    public String key() {
        return "turret.nerosecurity.state." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
