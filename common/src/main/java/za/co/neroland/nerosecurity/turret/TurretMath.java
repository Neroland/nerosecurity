package za.co.neroland.nerosecurity.turret;

/** What modules and server settings make of a turret's base figures. Pure, plain-JVM tested. */
public final class TurretMath {

    /** Blocks one Core Range Module adds (before the kind's range factor). */
    public static final int RANGE_PER_MODULE = 3;
    /** No turret fires faster than this. */
    public static final int MIN_COOLDOWN_TICKS = 5;
    /** Ticks a suppressor's slowness and glow last; longer than its cooldown, so a held target stays slowed. */
    public static final int SUPPRESS_TICKS = 60;

    private TurretMath() {
    }

    /** Reach in blocks: {@code (base + 3 x range modules)}, capped by {@code max}, times the kind's factor; at least 2. */
    public static double range(TurretKind kind, int rangeModules, int base, int max) {
        int reach = Math.min(Math.max(base, max), base + RANGE_PER_MODULE * Math.max(0, rangeModules));
        return Math.max(2.0D, reach * (double) kind.rangeFactor());
    }

    /** Ticks between shots: a Speed Module makes the turret a quarter faster, never below {@value #MIN_COOLDOWN_TICKS}. */
    public static int cooldown(TurretKind kind, int speedModules) {
        return Math.max(MIN_COOLDOWN_TICKS, Math.round(kind.cooldownTicks() / (1.0F + 0.25F * Math.max(0, speedModules))));
    }

    /** Energy for one shot: an Efficiency Module saves 15% (at most 60%), a Strength Module costs 20% more. */
    public static int energyPerShot(TurretKind kind, int efficiencyModules, int strengthModules) {
        double saved = Math.min(0.60D, 0.15D * Math.max(0, efficiencyModules));
        double extra = 1.0D + 0.20D * Math.max(0, strengthModules);
        return Math.max(1, (int) Math.round(kind.energyPerShot() * extra * (1.0D - saved)));
    }

    /** Damage of one hit: a Strength Module adds a quarter; {@code multiplier} is the server setting. */
    public static float damage(TurretKind kind, int strengthModules, double multiplier) {
        double scaled = kind.damage() * (1.0D + 0.25D * Math.max(0, strengthModules)) * Math.max(0.0D, multiplier);
        return Double.isFinite(scaled) ? (float) scaled : 0.0F;
    }

    /** Slowness level (0-based amplifier) of a suppressor: Slowness II, one more for every two Strength Modules. */
    public static int slowAmplifier(int strengthModules) {
        return Math.min(4, 1 + Math.max(0, strengthModules) / 2);
    }
}
