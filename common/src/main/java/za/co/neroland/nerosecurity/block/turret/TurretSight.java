package za.co.neroland.nerosecurity.block.turret;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

import za.co.neroland.nerosecurity.block.field.FieldProjector;
import za.co.neroland.nerosecurity.block.field.ForceFieldEmitterBlockEntity;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.turret.ClaimCells;

/**
 * Whether a turret's shot reaches a point: loaded chunks only, nothing solid in the way (the installation's own force
 * fields let it out), and never through ground claimed against the player who set the turret up. Loads no chunk.
 */
public final class TurretSight {

    /** The shot starts this far from the head's pivot, outside the turret's own block. */
    private static final double MUZZLE = 0.95D;
    /** Blocks between two claim samples along a shot. */
    private static final double CLAIM_STEP = 2.0D;
    /** Own field blocks a shot may cross. */
    private static final int MAX_FIELDS = 4;

    private TurretSight() {
    }

    /** Whether a shot from {@code pivot} reaches {@code target}, a point on {@code entity}. */
    public static boolean clear(ServerLevel level, Vec3 pivot, Vec3 target, Entity entity, @Nullable Installation own,
            ClaimCells cells) {
        Vec3 way = target.subtract(pivot);
        double length = way.length();
        if (length < 1.0E-3D) {
            return true;
        }
        Vec3 step = way.scale(1.0D / length);
        for (double at = 0.0D; ; at += CLAIM_STEP) {
            BlockPos pos = BlockPos.containing(pivot.add(step.scale(Math.min(at, length))));
            if (!level.isLoaded(pos) || (!cells.allows(pos.getX(), pos.getZ()) && ClaimChecks.isProtected(level, pos))) {
                return false;
            }
            if (at >= length) {
                break;
            }
        }
        if (length <= MUZZLE) {
            return true;
        }
        Vec3 from = pivot.add(step.scale(MUZZLE));
        for (int i = 0; i <= MAX_FIELDS; i++) {
            BlockHitResult hit = level.clip(new ClipContext(from, target, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, entity));
            if (hit.getType() == HitResult.Type.MISS) {
                return true;
            }
            if (!ownField(level, hit.getBlockPos(), own)) {
                return false;
            }
            Vec3 beyond = hit.getLocation().add(step.scale(1.01D));
            if (beyond.subtract(pivot).dot(step) >= length) {
                return true;
            }
            from = beyond;
        }
        return false;
    }

    private static boolean ownField(ServerLevel level, BlockPos pos, @Nullable Installation own) {
        if (own == null) {
            return false;
        }
        ForceFieldEmitterBlockEntity emitter = FieldProjector.emitterFor(level, pos);
        Installation theirs = emitter == null ? null : emitter.installationNow(level);
        return theirs != null && theirs.id().equals(own.id());
    }

    /**
     * The cells around {@code turret} in which {@code player} may act: open ground, or claimed ground they are allowed
     * on, at the cell's corners and middle. Cells in unloaded chunks are left out.
     */
    public static Set<Long> cellsFor(ServerPlayer player, ServerLevel level, BlockPos turret, int range) {
        Set<Long> allowed = new HashSet<>();
        int size = 1 << ClaimCells.CELL_BITS;
        ClaimCells.around(turret.getX(), turret.getZ(), range, key -> {
            int x = ClaimCells.cellX(key) << ClaimCells.CELL_BITS;
            int z = ClaimCells.cellZ(key) << ClaimCells.CELL_BITS;
            if (mayAct(player, level, x, turret.getY(), z) && mayAct(player, level, x + size - 1, turret.getY(), z)
                    && mayAct(player, level, x, turret.getY(), z + size - 1)
                    && mayAct(player, level, x + size - 1, turret.getY(), z + size - 1)
                    && mayAct(player, level, x + size / 2, turret.getY(), z + size / 2)) {
                allowed.add(key);
            }
        });
        return allowed;
    }

    private static boolean mayAct(ServerPlayer player, ServerLevel level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return level.isLoaded(pos) && (!ClaimChecks.isProtected(level, pos) || ClaimChecks.mayInteract(player, level, pos));
    }
}
