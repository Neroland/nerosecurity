package za.co.neroland.nerosecurity.upgrade;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import za.co.neroland.nerolandcore.upgrade.UpgradeModules;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

/**
 * A small bank of module slots a NeroSecurity device embeds, shaped like Neroland Core's upgrade
 * container (same slot list, change callback and per-slot save keys) but counting
 * {@link SecurityModule}s and accepting only the types the host lists. A host may also accept Neroland
 * Core's shared modules by {@link UpgradeType} (read through {@link UpgradeModules#typeOf}), such as Core's
 * Range Module on laser nodes, cameras and force field emitters.
 *
 * <p>Counts include stack sizes, so two hardness modules in one slot count as two.
 */
public final class SecurityModuleSlots {

    public static final String KEY_PREFIX = "Module";

    private final NonNullList<ItemStack> items;
    private final EnumSet<SecurityModule> accepted;
    private final EnumSet<UpgradeType> acceptedCore;
    private final Runnable onChange;

    public SecurityModuleSlots(int slots, Set<SecurityModule> accepted, Runnable onChange) {
        this(slots, accepted, Set.of(), onChange);
    }

    /**
     * @param accepted     NeroSecurity's own module types these slots take
     * @param acceptedCore Neroland Core's shared module types these slots take
     */
    public SecurityModuleSlots(int slots, Set<SecurityModule> accepted, Set<UpgradeType> acceptedCore,
            Runnable onChange) {
        this.items = NonNullList.withSize(Math.max(0, slots), ItemStack.EMPTY);
        this.accepted = accepted == null || accepted.isEmpty()
                ? EnumSet.noneOf(SecurityModule.class) : EnumSet.copyOf(accepted);
        this.acceptedCore = acceptedCore == null || acceptedCore.isEmpty()
                ? EnumSet.noneOf(UpgradeType.class) : EnumSet.copyOf(acceptedCore);
        this.onChange = onChange == null ? () -> { } : onChange;
    }

    public NonNullList<ItemStack> items() {
        return items;
    }

    public int slots() {
        return items.size();
    }

    public ItemStack getStack(int index) {
        return items.get(index);
    }

    public void setStack(int index, ItemStack stack) {
        items.set(index, stack == null ? ItemStack.EMPTY : stack);
        onChange.run();
    }

    /** Whether {@code stack} is a module of a type these slots take (NeroSecurity's own or Core's shared). */
    public boolean isAccepted(ItemStack stack) {
        SecurityModule type = SecurityModule.of(stack);
        if (type != null) {
            return accepted.contains(type);
        }
        if (acceptedCore.isEmpty() || stack == null || stack.isEmpty()) {
            return false;
        }
        UpgradeType core = UpgradeModules.typeOf(stack);
        return core != null && acceptedCore.contains(core);
    }

    public Set<SecurityModule> accepted() {
        return EnumSet.copyOf(accepted);
    }

    /** The Neroland Core module types these slots take. */
    public Set<UpgradeType> acceptedCore() {
        return EnumSet.copyOf(acceptedCore);
    }

    /**
     * Total Neroland Core modules of {@code type} across all slots (stack sizes counted). Unaccepted types count
     * 0, and so does a NeroSecurity module even if a data pack tags it as a Core type.
     */
    public int count(UpgradeType type) {
        if (!acceptedCore.contains(type)) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty() && SecurityModule.of(stack) == null && UpgradeModules.typeOf(stack) == type) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /** Total modules of {@code type} across all slots (stack sizes counted). Unaccepted types count 0. */
    public int count(SecurityModule type) {
        if (!accepted.contains(type)) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : items) {
            if (SecurityModule.of(stack) == type) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /** Whether at least one module of {@code type} is fitted. */
    public boolean has(SecurityModule type) {
        return count(type) > 0;
    }

    // --- persistence (host calls these from saveAdditional / loadAdditional) ----------------------

    public void save(ValueOutput output) {
        for (int i = 0; i < items.size(); i++) {
            //? if >=1.20.5 {
            output.store(KEY_PREFIX + i, ItemStack.OPTIONAL_CODEC, items.get(i));
            //?} else {
            /*if (!items.get(i).isEmpty()) {
                output.store(KEY_PREFIX + i, ItemStack.CODEC, items.get(i));
            }
            *///?}
        }
    }

    public void load(ValueInput input) {
        for (int i = 0; i < items.size(); i++) {
            //? if >=1.20.5 {
            items.set(i, input.read(KEY_PREFIX + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
            //?} else {
            /*items.set(i, input.read(KEY_PREFIX + i, ItemStack.CODEC).orElse(ItemStack.EMPTY));
            *///?}
        }
    }
}
