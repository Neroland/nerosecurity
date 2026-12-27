package za.co.neroland.nerosecurity.menu.turret;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.upgrade.HintedSlot;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerosecurity.block.turret.TurretBlockEntity;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.menu.MenuAccessCheck;
import za.co.neroland.nerosecurity.menu.door.ModuleContainer;
import za.co.neroland.nerosecurity.registry.TurretRegistrations;
import za.co.neroland.nerosecurity.turret.TurretKind;
import za.co.neroland.nerosecurity.turret.TurretState;
import za.co.neroland.nerosecurity.upgrade.SecurityModule;
import za.co.neroland.nerosecurity.upgrade.SecurityModuleSlots;

/**
 * The settings menu all three turrets share: four module slots, the bolt slots (used by the Bolt Turret only) and live
 * numbers as data slots. Opened, and kept open, only for a player who may configure the turret.
 */
public class TurretMenu extends AbstractContainerMenu {

    public static final int MODULE_SLOTS = TurretBlockEntity.MODULE_SLOTS;
    public static final int BOLT_SLOTS = TurretBlockEntity.BOLT_SLOTS;
    private static final int DEVICE_SLOTS = MODULE_SLOTS + BOLT_SLOTS;
    /** Slot positions match the screen's UPGRADES and BOLTS boxes; both boxes sit beside the inventory, below the panel. */
    public static final int MODULE_X = 206;
    public static final int MODULE_Y = 162;
    public static final int BOLT_X = 206;
    public static final int BOLT_Y = 206;
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 158;

    private static final int DATA_ENERGY = 0;
    private static final int DATA_CAPACITY = 1;
    private static final int DATA_STATE = 2;
    private static final int DATA_HEALTH = 3;
    private static final int DATA_RANGE = 4;
    private static final int DATA_COOLDOWN = 5;
    private static final int DATA_DAMAGE = 6;
    private static final int DATA_SHOT_COST = 7;
    private static final int DATA_KIND = 8;
    private static final int DATA_LINKED = 9;
    private static final int DATA_COUNT = 10;

    private final @Nullable TurretBlockEntity turret;
    /** The player this menu belongs to; slot use is checked against them. */
    private final Player owner;
    private final @Nullable BlockPos pos;
    private final ContainerData data;
    /** Server side only: re-resolves {@code CONFIGURE_DEVICE} while the menu is open. */
    private final @Nullable MenuAccessCheck access;

    /** Client-side factory: the client learns everything from data and the snapshot. */
    public TurretMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null,
                new ModuleContainer(new SecurityModuleSlots(MODULE_SLOTS, EnumSet.of(SecurityModule.STRENGTH),
                        EnumSet.of(UpgradeType.RANGE, UpgradeType.SPEED, UpgradeType.EFFICIENCY), null)),
                new SimpleContainer(BOLT_SLOTS), new SimpleContainerData(DATA_COUNT));
    }

    /** Server-side: bound to {@code turret}. */
    public TurretMenu(int containerId, Inventory inventory, TurretBlockEntity turret) {
        this(containerId, inventory, turret, new ModuleContainer(turret.modules()), turret, serverData(turret));
    }

    private TurretMenu(int containerId, Inventory inventory, @Nullable TurretBlockEntity turret, Container modules,
            Container bolts, ContainerData data) {
        super(TurretRegistrations.TURRET_MENU.get(), containerId);
        this.owner = inventory.player;
        this.turret = turret;
        this.pos = turret == null ? null : turret.getBlockPos().immutable();
        this.data = data;
        this.access = turret == null ? null : new MenuAccessCheck(player -> mayConfigure(turret, player));
        for (int i = 0; i < MODULE_SLOTS; i++) {
            addSlot(new ModuleSlot(this, modules, i, MODULE_X + i * 18, MODULE_Y));
        }
        for (int i = 0; i < BOLT_SLOTS; i++) {
            addSlot(new BoltSlot(this, bolts, i, BOLT_X + i * 18, BOLT_Y));
        }
        addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
        addDataSlots(data);
    }

    private static @Nullable Installation linkedInstallation(TurretBlockEntity turret) {
        return turret.getLevel() instanceof ServerLevel level ? turret.installationNow(level) : null;
    }

    /** The rule the menu was opened with: linked, and {@code CONFIGURE_DEVICE} at OFFICER. */
    private static boolean mayConfigure(TurretBlockEntity turret, ServerPlayer player) {
        Installation installation = linkedInstallation(turret);
        if (installation == null || !(turret.getLevel() instanceof ServerLevel level)) {
            return false;
        }
        return TurretPayloadHandlers.resolveConfigure(player, installation, DevicePos.of(level, turret.getBlockPos()))
                .allowed();
    }

    boolean mayUse(Player player) {
        return access == null || access.allowedNow(player);
    }

    private static ContainerData serverData(TurretBlockEntity turret) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case DATA_ENERGY -> clamp(turret.energyAmount());
                    case DATA_CAPACITY -> clamp(turret.energyCapacity());
                    case DATA_STATE -> turret.turretState().ordinal();
                    case DATA_HEALTH -> turret.wear().health().percent();
                    case DATA_RANGE -> clamp(Math.round(turret.range() * 10.0D));
                    case DATA_COOLDOWN -> clamp(turret.cooldown());
                    case DATA_DAMAGE -> clamp(Math.round(turret.damage() * 10.0F));
                    case DATA_SHOT_COST -> clamp(turret.energyPerShot());
                    case DATA_KIND -> turret.kind().ordinal();
                    case DATA_LINKED -> linkedInstallation(turret) == null ? 0 : 1;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                // Server values are computed; nothing to store.
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };
    }

    /** Data slots travel as signed 16-bit values; every number here stays below that (capacity is 20,000). */
    private static int clamp(long value) {
        return (int) Math.max(0L, Math.min(Short.MAX_VALUE, value));
    }

    // --- reads (client screen) ------------------------------------------------------------------

    public long energy() {
        return data.get(DATA_ENERGY);
    }

    public long capacity() {
        return data.get(DATA_CAPACITY);
    }

    public TurretState state() {
        return TurretState.byIndex(data.get(DATA_STATE));
    }

    public int healthPercent() {
        return Math.max(0, Math.min(100, data.get(DATA_HEALTH)));
    }

    /** Range in blocks, to a tenth. */
    public float range() {
        return data.get(DATA_RANGE) / 10.0F;
    }

    public int cooldown() {
        return data.get(DATA_COOLDOWN);
    }

    public float damage() {
        return data.get(DATA_DAMAGE) / 10.0F;
    }

    public int shotCost() {
        return data.get(DATA_SHOT_COST);
    }

    public TurretKind kind() {
        return TurretKind.byIndex(data.get(DATA_KIND));
    }

    public boolean linked() {
        return data.get(DATA_LINKED) != 0;
    }

    /** The turret position this menu is bound to (server side; null on the client). */
    public @Nullable BlockPos pos() {
        return pos;
    }

    /** The bound turret (server side; null on the client). */
    public @Nullable TurretBlockEntity turret() {
        return turret;
    }

    // --- slots ----------------------------------------------------------------------------------

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < DEVICE_SLOTS) {
            if (!moveItemStackTo(stack, DEVICE_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveModule(stack)
                && !(kind().usesBolts() && moveItemStackTo(stack, MODULE_SLOTS, DEVICE_SLOTS, false))) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    private boolean moveModule(ItemStack stack) {
        for (int i = 0; i < MODULE_SLOTS; i++) {
            Slot target = this.slots.get(i);
            if (!target.hasItem() && target.mayPlace(stack)) {
                target.setByPlayer(stack.split(1));
                return true;
            }
        }
        return false;
    }

    /**
     * Valid while the turret still stands within eight blocks of the player, is still linked, and the player may still
     * configure it (re-resolved at most every {@link MenuAccessCheck#INTERVAL_TICKS}).
     */
    @Override
    public boolean stillValid(Player player) {
        if (turret == null) {
            return true; // client: the server decides
        }
        return turret.getLevel() != null && turret.getLevel().getBlockEntity(turret.getBlockPos()) == turret
                && turret.stillValid(player) && linkedInstallation(turret) != null
                && (access == null || access.allowed(player));
    }

    /** A slot of the turret: used only while the player may configure it. */
    private abstract static class TurretSlot extends Slot {

        protected final TurretMenu menu;

        TurretSlot(TurretMenu menu, Container container, int index, int x, int y) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
            this.menu = menu;
        }

        @Override
        public boolean mayPickup(Player player) {
            return menu.mayUse(player) && super.mayPickup(player);
        }
    }

    /** One module per slot. */
    private static final class ModuleSlot extends TurretSlot implements HintedSlot {

        ModuleSlot(TurretMenu menu, Container container, int index, int x, int y) {
            super(menu, container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return menu.mayUse(menu.owner) && this.container.canPlaceItem(getContainerSlot(), stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public List<Component> slotHint() {
            return this.container instanceof ModuleContainer modules ? modules.hint() : List.of();
        }
    }

    /** Takes Turret Bolts, and is there only on a turret that shoots them. */
    private static final class BoltSlot extends TurretSlot implements HintedSlot {

        BoltSlot(TurretMenu menu, Container container, int index, int x, int y) {
            super(menu, container, index, x, y);
        }

        @Override
        public boolean isActive() {
            return menu.kind().usesBolts();
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return isActive() && menu.mayUse(menu.owner) && stack.is(TurretRegistrations.TURRET_BOLT.get());
        }

        @Override
        public List<Component> slotHint() {
            return isActive() ? List.of(Component.translatable("turret.nerosecurity.bolt_slot")) : List.of();
        }
    }

    //? if <1.21.2 {
    /*// 1.21.1 has no AbstractContainerMenu.addStandardInventorySlots; same layout as the 1.21.2+ helper.
    private void addStandardInventorySlots(net.minecraft.world.Container container, int left, int top) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new net.minecraft.world.inventory.Slot(container, col + (row + 1) * 9, left + col * 18,
                        top + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new net.minecraft.world.inventory.Slot(container, col, left + col * 18, top + 58));
        }
    }
    *///?}
}
