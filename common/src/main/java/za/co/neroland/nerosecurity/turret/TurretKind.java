package za.co.neroland.nerosecurity.turret;

/**
 * The three turrets and their base figures (before modules and server settings). Pure.
 *
 * <ul>
 *   <li>{@link #BOLT}: one target, needs Turret Bolts.</li>
 *   <li>{@link #ARC}: energy only, half the range, hits several targets close to the turret at once.</li>
 *   <li>{@link #SUPPRESSOR}: energy only, no damage; slows its targets and makes them glow.</li>
 * </ul>
 */
public enum TurretKind {

    BOLT("bolt_turret", 5.0F, 20, 40, 1, 1, 100, 1.0F, true),
    ARC("arc_turret", 3.0F, 25, 200, 2, 4, 80, 0.5F, false),
    SUPPRESSOR("suppressor", 0.0F, 30, 60, 1, 3, 80, 1.0F, false);

    private final String path;
    private final float damage;
    private final int cooldownTicks;
    private final int energyPerShot;
    private final int standbyPerTick;
    private final int maxTargets;
    private final int maxHealth;
    private final float rangeFactor;
    private final boolean usesBolts;

    TurretKind(String path, float damage, int cooldownTicks, int energyPerShot, int standbyPerTick, int maxTargets,
            int maxHealth, float rangeFactor, boolean usesBolts) {
        this.path = path;
        this.damage = damage;
        this.cooldownTicks = cooldownTicks;
        this.energyPerShot = energyPerShot;
        this.standbyPerTick = standbyPerTick;
        this.maxTargets = maxTargets;
        this.maxHealth = maxHealth;
        this.rangeFactor = rangeFactor;
        this.usesBolts = usesBolts;
    }

    /** The registry path of the block and its item. */
    public String path() {
        return path;
    }

    public float damage() {
        return damage;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    public int energyPerShot() {
        return energyPerShot;
    }

    public int standbyPerTick() {
        return standbyPerTick;
    }

    public int maxTargets() {
        return maxTargets;
    }

    public int maxHealth() {
        return maxHealth;
    }

    public float rangeFactor() {
        return rangeFactor;
    }

    public boolean usesBolts() {
        return usesBolts;
    }

    public static TurretKind byIndex(int index) {
        TurretKind[] values = values();
        return values[Math.floorMod(index, values.length)];
    }
}
