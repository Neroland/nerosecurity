package za.co.neroland.nerosecurity.energy;

import net.minecraft.core.Direction;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

import za.co.neroland.nerosecurity.block.turret.TurretBlockEntity;

/**
 * The single place each loader's energy capability asks for a turret's energy. Every query, sided or
 * not, gets an insert-only view ({@link InputOnlyEnergy#externalView}); the turret's side configuration is never
 * consulted, so nothing can drain or block the buffer through the capability (a raider cannot disarm a
 * turret with a cable).
 */
public final class TurretEnergyAccess {

    private TurretEnergyAccess() {
    }

    /** The external energy view of {@code turret}: insert-only for every side and for an unsided query. */
    public static @Nullable NeroEnergyStorage of(@Nullable TurretBlockEntity turret, @Nullable Direction side) {
        if (turret == null || turret.isRemoved()) {
            return null;
        }
        return InputOnlyEnergy.externalView(turret.getEnergy(), side);
    }
}
