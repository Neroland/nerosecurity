package za.co.neroland.nerosecurity.block.turret;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.registry.BlockCodecs;
import za.co.neroland.nerolandcore.repair.FieldRepairKitItem;

import za.co.neroland.nerosecurity.block.SecurityDevice;
import za.co.neroland.nerosecurity.item.LinkingToolItem;
import za.co.neroland.nerosecurity.menu.turret.TurretPayloadHandlers;
import za.co.neroland.nerosecurity.registry.TurretRegistrations;
import za.co.neroland.nerosecurity.turret.TurretKind;

/**
 * A turret: Bolt Turret, Arc Turret or Suppressor, by its {@link TurretKind}. It stands on any face of a block and its
 * head turns upright on the end of its base.
 *
 * <ul>
 *   <li>{@code FACING} (all six) points away from the face it was placed against.</li>
 *   <li>{@code ACTIVE} = on watch or shooting (linked, switched on, powered, loaded and in working order).</li>
 *   <li>Using it opens the settings ({@code CONFIGURE_DEVICE} at OFFICER); an unlinked turret has none and shoots at
 *       nothing.</li>
 *   <li>Anyone may break it (raidability). A breaker the installation would not let past publishes
 *       {@code DEVICE_FORCED}; any removal unlinks the turret and drops its bolts and modules.</li>
 * </ul>
 */
public class TurretBlock extends BaseEntityBlock implements SecurityDevice {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    /** The base (12 x 10 on the surface) and the head on it, by facing. */
    private static final Map<Direction, VoxelShape> SHAPES = shapes();

    private final TurretKind kind;

    public TurretBlock(TurretKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(ACTIVE, false));
    }

    // No @Override: codec() is abstract up to 26.2 and no longer declared on the supertype in 26.3.
    protected MapCodec<TurretBlock> codec() {
        return BlockCodecs.simple(properties -> new TurretBlock(kind, properties));
    }

    public TurretKind kind() {
        return kind;
    }

    private static Map<Direction, VoxelShape> shapes() {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.values()) {
            double[] low = {2.0D, 2.0D, 2.0D};
            double[] high = {14.0D, 14.0D, 14.0D};
            int axis = facing.getAxis().ordinal();
            if (facing.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                low[axis] = 0.0D;
                high[axis] = 15.0D;
            } else {
                low[axis] = 1.0D;
                high[axis] = 16.0D;
            }
            shapes.put(facing, Block.box(low[0], low[1], low[2], high[0], high[1], high[2]));
        }
        return shapes;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace()).setValue(ACTIVE, false);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Linking starts from the default settings, so nothing set under a previous link carries over. */
    @Override
    public void onLinked(ServerLevel level, BlockPos pos, UUID installationId) {
        if (level.getBlockEntity(pos) instanceof TurretBlockEntity turret) {
            turret.resetForLink();
        }
    }

    /** Unlinked: the turret has nobody to work for and stands down on its next tick. */
    @Override
    public void onUnlinked(ServerLevel level, BlockPos pos, UUID installationId) {
        if (level.getBlockEntity(pos) instanceof TurretBlockEntity turret) {
            turret.resetForLink();
        }
    }

    // --- block entity ---------------------------------------------------------------------------

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TurretBlockEntity(TurretRegistrations.TURRET_BE.get(), pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, TurretRegistrations.TURRET_BE.get(),
                (lvl, pos, st, be) -> AbstractMachineBlockEntity.tick(lvl, pos, st, be));
    }

    // --- using ----------------------------------------------------------------------------------

    /** The linking tool and the repair kit must reach their own use handlers; anything else opens the settings. */
    //? if >=1.21.2 {
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof LinkingToolItem || FieldRepairKitItem.isKit(stack)) {
            return InteractionResult.PASS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof LinkingToolItem || FieldRepairKitItem.isKit(stack)) {
            return net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
    *///?}

    //? if >=1.20.5 {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof LinkingToolItem
                || FieldRepairKitItem.isKit(player.getItemInHand(hand))) {
            return InteractionResult.PASS;
        }
    *///?}
        if (!(level instanceof ServerLevel) || !(player instanceof ServerPlayer serverPlayer)
                || !(level.getBlockEntity(pos) instanceof TurretBlockEntity turret)) {
            return InteractionResult.SUCCESS;
        }
        TurretPayloadHandlers.openSettings(serverPlayer, turret);
        return InteractionResult.SUCCESS;
    }

    /** A raider's projectile wears the turret down. */
    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        super.onProjectileHit(level, state, hit, projectile);
        if (level instanceof ServerLevel serverLevel
                && level.getBlockEntity(hit.getBlockPos()) instanceof TurretBlockEntity turret
                && turret.wear().projectile(serverLevel, hit.getBlockPos(), turret.installationNow(serverLevel), projectile)) {
            turret.setChanged();
        }
    }

    // --- breaking -------------------------------------------------------------------------------

    /** Never cancels: anyone may break a turret. Reports a forced break. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof TurretBlockEntity turret) {
            turret.onPlayerBreak(serverPlayer);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    //? if <1.21.5 {
    /*// Before 1.21.5 a block entity has no removal hook of its own: run its side effects (unlink, drops) here,
    // while it still exists, whenever the block itself is replaced.
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TurretBlockEntity be) {
            be.preRemoveSideEffects(pos, state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    *///?}
}
