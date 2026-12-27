package za.co.neroland.nerosecurity.client.render.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerosecurity.turret.TurretKind;
import za.co.neroland.nerosecurity.turret.TurretState;

/** How a turret's head stands and how long its shot shows. */
class TurretPoseTest {

    @Test
    void aTurretThatCannotShootHangsItsHead() {
        assertTrue(TurretPose.restPitch(TurretState.BROKEN) > TurretPose.restPitch(TurretState.OFF));
        assertEquals(0.0F, TurretPose.restPitch(TurretState.WATCHING));
        for (TurretState state : TurretState.values()) {
            assertEquals(state.armed(), TurretPose.sweeps(state), state.name());
        }
    }

    @Test
    void warningsBlinkAndStayLitWithoutAnimations() {
        assertFalse(TurretPose.lit(TurretState.NO_BOLTS, false, true));
        assertTrue(TurretPose.lit(TurretState.NO_BOLTS, false, false));
        assertTrue(TurretPose.lit(TurretState.WATCHING, false, true));
        assertFalse(TurretPose.lit(TurretState.OFF, true, true));
    }

    @Test
    void shotsFadeAndAreOver() {
        for (TurretKind kind : TurretKind.values()) {
            assertEquals(1.0F, TurretPose.shot(kind, 0));
            assertEquals(0.0F, TurretPose.shot(kind, TurretPose.shotTicks(kind)));
            assertEquals(0.0F, TurretPose.shot(kind, -1));
        }
        assertEquals(0.0F, TurretPose.recoil(100));
        for (int i = 0; i < 50; i++) {
            float kink = TurretPose.jitter(7, i);
            assertTrue(kink >= -1.0F && kink <= 1.0F);
            assertEquals(kink, TurretPose.jitter(7, i));
        }
    }
}
