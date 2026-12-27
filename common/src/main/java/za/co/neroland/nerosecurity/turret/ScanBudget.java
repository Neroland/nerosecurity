package za.co.neroland.nerosecurity.turret;

/**
 * How many turrets may look for targets in one server tick, across the whole server. A turret that is refused asks
 * again on the next tick, so none is starved: turrets that just scanned are not due again for a while.
 */
public final class ScanBudget {

    private static final ScanBudget SESSION = new ScanBudget();

    private long tick = Long.MIN_VALUE;
    private int used;

    public static ScanBudget session() {
        return SESSION;
    }

    /** Takes one scan out of this tick's budget; false when it is spent. */
    public boolean tryTake(long now, int perTick) {
        if (now != tick) {
            tick = now;
            used = 0;
        }
        if (used >= Math.max(1, perTick)) {
            return false;
        }
        used++;
        return true;
    }

    public void reset() {
        tick = Long.MIN_VALUE;
        used = 0;
    }
}
