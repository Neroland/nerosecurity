package za.co.neroland.nerosecurity.turret;

/** Where a turret's head points on one client, easing towards where it should. Drawing only, never saved. Pure. */
public final class TurretHead {

    private float yaw;
    private float pitch;
    private double at = Double.NaN;

    /** Turns towards the wanted angles by what the time since the last call allows; the first call snaps. */
    public void turnTo(float wantedYaw, float wantedPitch, double now, boolean animate) {
        double ticks = now - at;
        if (!animate || !(ticks >= 0.0D && ticks < 40.0D)) {
            yaw = wantedYaw;
            pitch = wantedPitch;
        } else {
            float step = (float) (ticks * TurretAim.TURN_RATE);
            yaw = TurretAim.approach(yaw, wantedYaw, step);
            pitch = TurretAim.approach(pitch, wantedPitch, step * 0.5F);
        }
        at = now;
    }

    public float yaw() {
        return yaw;
    }

    public float pitch() {
        return pitch;
    }
}
