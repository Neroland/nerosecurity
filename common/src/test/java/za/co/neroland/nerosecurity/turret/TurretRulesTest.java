package za.co.neroland.nerosecurity.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerosecurity.turret.TurretTargeting.Nature;

/** Who a turret shoots, what modules make of it, wear and repair, aiming, claimed ground and the scan budget. */
class TurretRulesTest {

    private static final String ZOMBIE = "minecraft:zombie";
    private static final String COW = "minecraft:cow";

    @Test
    void hostileMobsAreTargetsAndNobodyElseIs() {
        TurretSettings none = TurretSettings.DEFAULT;
        assertTrue(TurretTargeting.mayTargetMob(Nature.HOSTILE, false, ZOMBIE, none));
        assertFalse(TurretTargeting.mayTargetMob(Nature.PASSIVE, false, COW, none));
        assertFalse(TurretTargeting.mayTargetMob(Nature.PASSIVE, true, COW, none));
        assertFalse(TurretTargeting.mayTargetMob(Nature.NEUTRAL, false, "minecraft:enderman", none));
        assertTrue(TurretTargeting.mayTargetMob(Nature.NEUTRAL, true, "minecraft:enderman", none));
    }

    @Test
    void listsDecideButNeverReachSparedOrOwnedCreatures() {
        TurretSettings lists = TurretSettings.DEFAULT.withNever(ZOMBIE).withAlways(COW);
        assertFalse(TurretTargeting.mayTargetMob(Nature.HOSTILE, true, ZOMBIE, lists));
        assertTrue(TurretTargeting.mayTargetMob(Nature.PASSIVE, false, COW, lists));
        for (Nature safe : List.of(Nature.SPARED, Nature.OWNED)) {
            assertFalse(TurretTargeting.mayTargetMob(safe, true, COW, lists), safe + " wins over the always list");
        }
    }

    @Test
    void aTypeIsInOneListAndTheListsAreBounded() {
        TurretSettings s = TurretSettings.DEFAULT.withAlways(ZOMBIE).withNever(ZOMBIE);
        assertEquals(List.of(), s.always());
        assertEquals(List.of(ZOMBIE), s.never());
        assertEquals(TurretSettings.DEFAULT, s.without(ZOMBIE));
        TurretSettings many = new TurretSettings(true,
                IntStream.range(0, 40).mapToObj(i -> "test:mob_" + i).toList(), List.of("Not An Id", "noNamespace"));
        assertEquals(TurretSettings.MAX_TYPES, many.always().size());
        assertEquals(List.of(), many.never());
    }

    @Test
    void modulesAndServerSettingsScaleTheBaseFigures() {
        assertEquals(12.0D, TurretMath.range(TurretKind.BOLT, 0, 12, 24));
        assertEquals(18.0D, TurretMath.range(TurretKind.BOLT, 2, 12, 24));
        assertEquals(24.0D, TurretMath.range(TurretKind.BOLT, 9, 12, 24), "capped");
        assertEquals(6.0D, TurretMath.range(TurretKind.ARC, 0, 12, 24), "an arc reaches half as far");
        assertEquals(20, TurretMath.cooldown(TurretKind.BOLT, 0));
        assertEquals(10, TurretMath.cooldown(TurretKind.BOLT, 4));
        assertEquals(TurretMath.MIN_COOLDOWN_TICKS, TurretMath.cooldown(TurretKind.BOLT, 1000));
        assertEquals(TurretKind.ARC.energyPerShot(), TurretMath.energyPerShot(TurretKind.ARC, 0, 0));
        assertTrue(TurretMath.energyPerShot(TurretKind.ARC, 4, 0) < TurretMath.energyPerShot(TurretKind.ARC, 1, 0));
        assertTrue(TurretMath.energyPerShot(TurretKind.ARC, 0, 1) > TurretKind.ARC.energyPerShot());
        assertEquals(10.0F, TurretMath.damage(TurretKind.BOLT, 4, 1.0D));
        assertEquals(0.0F, TurretMath.damage(TurretKind.BOLT, 4, 0.0D));
        assertEquals(0.0F, TurretMath.damage(TurretKind.SUPPRESSOR, 4, 20.0D), "a suppressor never hurts");
        assertTrue(TurretMath.SUPPRESS_TICKS > TurretKind.SUPPRESSOR.cooldownTicks(), "a held target stays slowed");
    }

    @Test
    void theStateNamesTheFirstThingToFix() {
        assertEquals(TurretState.BROKEN, TurretState.of(false, true, false, false, true));
        assertEquals(TurretState.OFF, TurretState.of(false, false, false, false, true));
        assertEquals(TurretState.NO_POWER, TurretState.of(true, false, false, false, true));
        assertEquals(TurretState.NO_BOLTS, TurretState.of(true, false, true, false, true));
        assertEquals(TurretState.WATCHING, TurretState.of(true, false, true, true, false));
        assertEquals(TurretState.ENGAGING, TurretState.of(true, false, true, true, true));
        assertEquals(TurretState.OFF, TurretState.byIndex(99));
    }

    @Test
    void wearBreaksOnceAndTwoKitsMakeItWhole() {
        DeviceHealth health = new DeviceHealth(100);
        assertFalse(health.repair(), "nothing to repair");
        assertFalse(health.wear(99));
        assertEquals(1, health.percent());
        assertTrue(health.wear(5), "this hit broke it");
        assertTrue(health.broken());
        assertFalse(health.wear(5), "already broken");
        assertTrue(health.repair());
        assertEquals(50, health.value());
        assertTrue(health.repair());
        assertFalse(health.damaged());
        assertEquals(DeviceHealth.MELEE_WEAR * DeviceHealth.MAX_RAIDERS, DeviceHealth.meleeWear(500));
        health.set(-4);
        assertEquals(0, health.value());
    }

    @Test
    void aimingFollowsMinecraftAngles() {
        assertEquals(0.0F, TurretAim.yaw(0, 1), 1e-4F);
        assertEquals(-90.0F, TurretAim.yaw(1, 0), 1e-4F);
        assertEquals(-45.0F, TurretAim.pitch(0, 1, 1), 1e-4F);
        assertEquals(-TurretAim.MAX_PITCH, TurretAim.pitch(0, 100, 0.001), 1e-4F);
        assertEquals(20.0F, TurretAim.difference(350, 10), 1e-4F);
        assertEquals(362.0F, TurretAim.approach(350, 10, 12), 1e-4F);
    }

    @Test
    void theHeadTurnsAtItsRateAndSnapsWhenItWasNotSeen() {
        TurretHead head = new TurretHead();
        head.turnTo(90, 10, 100, true);
        assertEquals(90, head.yaw(), 1e-4F);
        head.turnTo(0, 10, 102, true);
        assertEquals(90 - 2 * TurretAim.TURN_RATE, head.yaw(), 1e-4F);
        head.turnTo(0, 10, 500, true);
        assertEquals(0, head.yaw(), 1e-4F);
    }

    @Test
    void claimCellsCoverTheLongestReachAndRoundTrip() {
        Set<Long> all = new HashSet<>();
        ClaimCells.around(-5, 1000, 32, all::add);
        assertTrue(all.size() <= ClaimCells.MAX_CELLS, all.size() + " cells");
        ClaimCells cells = new ClaimCells();
        cells.replace(all);
        assertTrue(cells.allows(-37, 1032));
        assertTrue(cells.allows(27, 968));
        assertFalse(cells.allows(60, 1000));
        long key = ClaimCells.key(-37, 1032);
        assertEquals(-37 >> 3, ClaimCells.cellX(key));
        assertEquals(1032 >> 3, ClaimCells.cellZ(key));
        ClaimCells copy = new ClaimCells();
        copy.load(cells.keys());
        assertEquals(cells.size(), copy.size());
    }

    @Test
    void theScanBudgetIsPerTick() {
        ScanBudget budget = new ScanBudget();
        assertTrue(budget.tryTake(5, 2));
        assertTrue(budget.tryTake(5, 2));
        assertFalse(budget.tryTake(5, 2));
        assertTrue(budget.tryTake(6, 2));
        budget.reset();
        assertTrue(budget.tryTake(6, 1));
    }
}
