package za.co.neroland.nerosecurity.neoforge;

import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
//? if >=1.20.3 {
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
//?}
//? if >=1.21.9 {
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
//?} else {
/*import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
*///?}

import za.co.neroland.nerolandcore.platform.NeoForgeEnergyLookup;

import za.co.neroland.nerosecurity.block.camera.CameraEnergyAccess;
import za.co.neroland.nerosecurity.block.chest.GatedChestAccess;
import za.co.neroland.nerosecurity.block.chest.SecureChestBlockEntity;
import za.co.neroland.nerosecurity.block.laser.LaserEnergyAccess;
import za.co.neroland.nerosecurity.energy.TurretEnergyAccess;
import za.co.neroland.nerosecurity.energy.DoorEnergyAccess;
import za.co.neroland.nerosecurity.energy.FieldEnergyAccess;
import za.co.neroland.nerosecurity.registry.CameraRegistrations;
import za.co.neroland.nerosecurity.registry.ChestRegistrations;
import za.co.neroland.nerosecurity.registry.DoorRegistrations;
import za.co.neroland.nerosecurity.registry.FieldRegistrations;
import za.co.neroland.nerosecurity.registry.LaserRegistrations;
import za.co.neroland.nerosecurity.registry.TurretRegistrations;

/**
 * NeoForge capability wiring: Core's shared energy capability on both doors (every part of a door, not
 * only the controller, resolves to the controller's side-gated buffer), on the laser grid node and on the
 * security camera and the force field emitter (every view insert-only), and the secure chest's gated item handler. The chest wrapper re-evaluates the automation gate on every single call, so a policy,
 * settings or lockdown change applies on the next transfer with no capability invalidation.
 */
public final class NeoForgeCapabilities {

    private NeoForgeCapabilities() {
    }

    //? if >=1.20.3 {
    /** Called once from the NeoForge entry point. */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(NeoForgeCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        // Doors: the controller block entities first, then every door block so the non-controller
        // parts (which carry no block entity) accept power too. Both resolve through DoorEnergyAccess.
        event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, DoorRegistrations.SECURITY_DOOR_ENTITY.get(),
                (be, side) -> DoorEnergyAccess.of(be, side));
        event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, DoorRegistrations.BLAST_DOOR_ENTITY.get(),
                (be, side) -> DoorEnergyAccess.of(be, side));
        event.registerBlock(NeoForgeEnergyLookup.ENERGY,
                (level, pos, state, be, side) -> DoorEnergyAccess.at(level, pos, side),
                DoorRegistrations.SECURITY_DOOR.get(), DoorRegistrations.BLAST_DOOR.get());

        // Laser grid node and security camera: insert-only views of their buffers, for every side.
        event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, LaserRegistrations.LASER_GRID_NODE_ENTITY.get(),
                (be, side) -> LaserEnergyAccess.of(be, side));
        event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, CameraRegistrations.SECURITY_CAMERA_ENTITY.get(),
                (be, side) -> CameraEnergyAccess.of(be, side));

        // Force field emitter: insert-only for every side, so no cable can drain the field down.
        event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, FieldRegistrations.EMITTER_BE.get(),
                (be, side) -> FieldEnergyAccess.of(be, side));

        // Turrets: insert-only power, and bolts in from any side, never out.
        event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, TurretRegistrations.TURRET_BE.get(),
                (be, side) -> TurretEnergyAccess.of(be, side));
        //? if >=1.21.9 {
        event.registerBlockEntity(Capabilities.Item.BLOCK, TurretRegistrations.TURRET_BE.get(),
                (be, side) -> new net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper(be,
                        side == null ? Direction.UP : side));
        //?} else {
        /*event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TurretRegistrations.TURRET_BE.get(),
                (be, side) -> new net.neoforged.neoforge.items.wrapper.SidedInvWrapper(be,
                        side == null ? Direction.UP : side));
        *///?}

        // Secure chest: always sided (an unsided query is treated as UP), always gated.
        //? if >=1.21.9 {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ChestRegistrations.SECURE_CHEST_BLOCK_ENTITY.get(),
                (be, side) -> new GatedChestItemHandler(be, side == null ? Direction.UP : side));
        //?} else {
        /*event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ChestRegistrations.SECURE_CHEST_BLOCK_ENTITY.get(),
                (be, side) -> new GatedChestItemHandler(be, side == null ? Direction.UP : side));
        *///?}
    }
    //?} else {
    /*// NeoForge 20.2: the Forge-style attach system (before the 20.3 capability rework). Doors answer on their
    // controller block entity only (block-only capabilities need 20.3); otherwise the same surface as above.
    public static void register(IEventBus modEventBus) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addGenericListener(
                net.minecraft.world.level.block.entity.BlockEntity.class, NeoForgeCapabilities::attach);
    }

    private static final net.minecraft.resources.Identifier ID =
            net.minecraft.resources.Identifier.fromNamespaceAndPath("nerosecurity", "caps");

    private static void attach(net.neoforged.neoforge.event.AttachCapabilitiesEvent<
            net.minecraft.world.level.block.entity.BlockEntity> event) {
        var be = event.getObject();
        var type = be.getType();
        java.util.function.Function<Direction, za.co.neroland.nerolandcore.energy.NeroEnergyStorage> energy = null;
        if (type == DoorRegistrations.SECURITY_DOOR_ENTITY.get() || type == DoorRegistrations.BLAST_DOOR_ENTITY.get()) {
            energy = side -> DoorEnergyAccess.of(cast(be), side);
        } else if (type == LaserRegistrations.LASER_GRID_NODE_ENTITY.get()) {
            energy = side -> LaserEnergyAccess.of(cast(be), side);
        } else if (type == CameraRegistrations.SECURITY_CAMERA_ENTITY.get()) {
            energy = side -> CameraEnergyAccess.of(cast(be), side);
        } else if (type == FieldRegistrations.EMITTER_BE.get()) {
            energy = side -> FieldEnergyAccess.of(cast(be), side);
        } else if (type == TurretRegistrations.TURRET_BE.get()) {
            energy = side -> TurretEnergyAccess.of(cast(be), side);
        }
        boolean chest = be instanceof SecureChestBlockEntity;
        if (energy == null && !chest) {
            return;
        }
        var energyView = energy;
        event.addCapability(ID, new net.neoforged.neoforge.common.capabilities.ICapabilityProvider() {
            @Override
            public <C> net.neoforged.neoforge.common.util.LazyOptional<C> getCapability(
                    net.neoforged.neoforge.common.capabilities.Capability<C> cap, @org.jetbrains.annotations.Nullable Direction side) {
                if (cap == NeoForgeEnergyLookup.ENERGY && energyView != null) {
                    var storage = energyView.apply(side);
                    return storage == null ? net.neoforged.neoforge.common.util.LazyOptional.empty()
                            : net.neoforged.neoforge.common.util.LazyOptional.of(() -> storage).cast();
                }
                if (cap == net.neoforged.neoforge.common.capabilities.Capabilities.ITEM_HANDLER && chest) {
                    return net.neoforged.neoforge.common.util.LazyOptional.<IItemHandler>of(() -> new GatedChestItemHandler(
                            (SecureChestBlockEntity) be, side == null ? Direction.UP : side)).cast();
                }
                if (cap == net.neoforged.neoforge.common.capabilities.Capabilities.ITEM_HANDLER
                        && be instanceof za.co.neroland.nerosecurity.block.turret.TurretBlockEntity turret) {
                    return net.neoforged.neoforge.common.util.LazyOptional.<IItemHandler>of(
                            () -> new net.neoforged.neoforge.items.wrapper.SidedInvWrapper(turret,
                                    side == null ? Direction.UP : side)).cast();
                }
                return net.neoforged.neoforge.common.util.LazyOptional.empty();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object be) {
        return (T) be;
    }
    *///?}

    //? if >=1.21.9 {
    /** The secure chest's item handler: the sided vanilla view, closed whenever automation is not allowed. */
    private static final class GatedChestItemHandler extends DelegatingResourceHandler<ItemResource> {

        private final SecureChestBlockEntity be;

        GatedChestItemHandler(SecureChestBlockEntity be, Direction side) {
            super(new WorldlyContainerWrapper(be, side));
            this.be = be;
        }

        private boolean open() {
            return GatedChestAccess.allows(this.be);
        }

        @Override
        public int size() {
            return open() ? super.size() : 0;
        }

        @Override
        public ItemResource getResource(int index) {
            return open() ? super.getResource(index) : ItemResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            return open() ? super.getAmountAsLong(index) : 0L;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return open() ? super.getCapacityAsLong(index, resource) : 0L;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return open() && super.isValid(index, resource);
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return open() ? super.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction) {
            return open() ? super.insert(resource, amount, transaction) : 0;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return open() ? super.extract(index, resource, amount, transaction) : 0;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction) {
            return open() ? super.extract(resource, amount, transaction) : 0;
        }
    }
    //?} else {
    /*// Before NeoForge 21.9 (Minecraft 1.21.9) items move through IItemHandler; same gate, same sided view.
    private static final class GatedChestItemHandler implements IItemHandler {

        private final SecureChestBlockEntity be;
        private final IItemHandler delegate;

        GatedChestItemHandler(SecureChestBlockEntity be, Direction side) {
            this.be = be;
            this.delegate = new SidedInvWrapper(be, side);
        }

        private boolean open() {
            return GatedChestAccess.allows(this.be);
        }

        @Override
        public int getSlots() {
            return open() ? this.delegate.getSlots() : 0;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return open() ? this.delegate.getStackInSlot(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return open() ? this.delegate.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return open() ? this.delegate.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return open() ? this.delegate.getSlotLimit(slot) : 0;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return open() && this.delegate.isItemValid(slot, stack);
        }
    }
    *///?}
}
