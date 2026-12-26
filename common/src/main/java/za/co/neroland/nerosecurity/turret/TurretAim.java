package za.co.neroland.nerosecurity.turret;

/** Head angles, in degrees. Yaw 0 looks south (+z) and grows clockwise like Minecraft's; pitch grows downwards. Pure. */
public final class TurretAim {

    /** Degrees a head turns per tick. */
    public static final float TURN_RATE = 12.0F;
    public static final float MAX_PITCH = 80.0F;

    private TurretAim() {
    }

    public static float yaw(double dx, double dz) {
        return dx == 0.0D && dz == 0.0D ? 0.0F : (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    public static float pitch(double dx, double dy, double dz) {
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        return Math.max(-MAX_PITCH, Math.min(MAX_PITCH, pitch));
    }

    /** The difference {@code to - from}, the short way round, in -180..180. */
    public static float difference(float from, float to) {
        float d = (to - from) % 360.0F;
        if (d > 180.0F) {
            d -= 360.0F;
        } else if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    /** One step from {@code from} towards {@code to}, at most {@code step} degrees, the short way round. */
    public static float approach(float from, float to, float step) {
        float d = difference(from, to);
        float limit = Math.max(0.0F, step);
        return Math.abs(d) <= limit ? from + d : from + Math.copySign(limit, d);
    }

    /** The slow sweep of a watching turret: 60 degrees either side of {@code rest} over eight seconds. */
    public static float sweep(float rest, double ticks) {
        return rest + (float) (60.0D * Math.sin(ticks * Math.PI * 2.0D / 160.0D));
    }
}
