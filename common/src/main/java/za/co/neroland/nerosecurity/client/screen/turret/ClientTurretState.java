package za.co.neroland.nerosecurity.client.screen.turret;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.menu.turret.TurretPayloads.TurretSnapshot;

/**
 * The last turret snapshot the server sent, for the open turret settings screen to draw. Display only; nothing on
 * the client decides access from it. Cleared when the screen closes and when the client leaves a world or server.
 *
 * <p>Plain data with no client-only imports, so the payload declaration can reference it from common code. Written
 * and read on the client thread.
 */
public final class ClientTurretState {

    private static @Nullable TurretSnapshot current;
    private static long version;

    private ClientTurretState() {
    }

    public static void accept(TurretSnapshot snapshot) {
        current = snapshot;
        version++;
    }

    public static @Nullable TurretSnapshot current() {
        return current;
    }

    /** Increments on every snapshot, so the screen can tell a fresh answer arrived. */
    public static long version() {
        return version;
    }

    public static void clear() {
        current = null;
        version++;
    }
}
