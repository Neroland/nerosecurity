package za.co.neroland.nerosecurity.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerosecurity.NeroSecurityCommon;

/**
 * NeroSecurity's own creative tab, registered cross-loader through Neroland Core's
 * {@link RegistrationProvider} over the vanilla {@code CREATIVE_MODE_TAB} registry. Every Nero mod owns
 * its tab; nothing is added to Core's "Neroland" tab, which lists Core's own items only.
 *
 * <p>Each registration class contributes through {@link #add(Supplier)} from its
 * {@code addToCreativeTab()} during common init; suppliers resolve lazily when the tab is built.
 */
public final class ModCreativeTab {

    public static final RegistrationProvider<CreativeModeTab> TABS =
            RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, NeroSecurityCommon.MOD_ID);

    /** Item suppliers in display order, drained into the tab when it is built. */
    private static final List<Supplier<? extends ItemLike>> CONTENTS = new ArrayList<>();

    // NOTE: vanilla CreativeModeTab.builder takes (Row, column); the no-arg overload and
    // withTabsBefore/After are NeoForge-only extensions, so they are avoided here (common = raw vanilla).
    public static final RegistryEntry<CreativeModeTab> NEROSECURITY = TABS.register("nerosecurity",
            key -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.nerosecurity"))
                    .icon(() -> {
                        ItemLike icon = resolve(NeroSecurityItems.SECURITY_HUB::get);
                        return icon != null ? new ItemStack(icon) : ItemStack.EMPTY;
                    })
                    .displayItems((params, output) -> CONTENTS.forEach(s -> {
                        ItemLike item = resolve(s);
                        if (item != null) {
                            output.accept(item);
                        }
                    }))
                    .build());

    private ModCreativeTab() {
    }

    /** Logs the "unbound entry skipped" warning once per session, not once per item. */
    private static final AtomicBoolean UNBOUND_LOGGED = new AtomicBoolean();

    /**
     * Resolves a tab entry, or returns {@code null} when its registry object is not bound. On Forge a client that
     * joins a server without NeroSecurity has every NeroSecurity id removed by registry sync, so
     * {@code RegistryObject.get()} throws when the tab is built. Skip the entry instead of crashing the creative
     * inventory.
     */
    private static @Nullable ItemLike resolve(Supplier<? extends ItemLike> supplier) {
        try {
            return supplier.get();
        } catch (RuntimeException e) {
            if (UNBOUND_LOGGED.compareAndSet(false, true)) {
                NeroSecurityCommon.LOGGER.warn("[NeroSecurity] Skipping creative-tab entries that are not registered in"
                        + " this session (is the server running without NeroSecurity?)");
            }
            return null;
        }
    }

    /** Append an item to the NeroSecurity tab. Call during common init, before tabs are built. */
    public static void add(Supplier<? extends ItemLike> item) {
        CONTENTS.add(item);
    }

    /** Force class-load so the static tab registration runs. Call after every {@code addToCreativeTab()}. */
    public static void init() {
    }
}
