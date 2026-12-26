package za.co.neroland.nerosecurity.registry;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
//? if >=26.4 {
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import za.co.neroland.nerolandcore.registry.BlockEntityTypeCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerosecurity.NeroSecurityCommon;
import za.co.neroland.nerosecurity.block.turret.TurretBlock;
import za.co.neroland.nerosecurity.block.turret.TurretBlockEntity;
import za.co.neroland.nerosecurity.block.turret.TurretItem;
import za.co.neroland.nerosecurity.menu.turret.TurretMenu;
import za.co.neroland.nerosecurity.turret.TurretKind;

/** The three turrets, the Bolt Turret's bolts, and the block entity type and menu all three use. */
public final class TurretRegistrations {

    private static final Map<TurretKind, RegistryEntry<Block>> BLOCKS = new EnumMap<>(TurretKind.class);
    private static final Map<TurretKind, RegistryEntry<BlockItem>> ITEMS = new EnumMap<>(TurretKind.class);

    static {
        for (TurretKind kind : TurretKind.values()) {
            RegistryEntry<Block> block = NeroSecurityBlocks.BLOCKS.register(kind.path(),
                    key -> new TurretBlock(kind, properties(key)));
            BLOCKS.put(kind, block);
            ITEMS.put(kind, NeroSecurityItems.ITEMS.register(kind.path(), key -> new TurretItem(kind, block.get(),
                    new Item.Properties().setId(key).useBlockDescriptionPrefix())));
        }
    }

    /** The Bolt Turret's ammunition. */
    public static final RegistryEntry<Item> TURRET_BOLT = NeroSecurityItems.ITEMS.register("turret_bolt",
            key -> new Item(new Item.Properties().setId(key)));

    public static final RegistryEntry<BlockEntityType<TurretBlockEntity>> TURRET_BE =
            NeroSecurityBlockEntities.BLOCK_ENTITIES.register("turret",
                    key -> BlockEntityTypeCompat.create((pos, state) -> new TurretBlockEntity(
                            TurretRegistrations.TURRET_BE.get(), pos, state),
                            BLOCKS.values().stream().map(RegistryEntry::get).toArray(Block[]::new)));

    public static final RegistryEntry<MenuType<TurretMenu>> TURRET_MENU = NeroSecurityMenus.MENUS.register("turret",
            key -> new MenuType<>(TurretMenu::new, FeatureFlags.VANILLA_SET));

    private TurretRegistrations() {
    }

    public static Block block(TurretKind kind) {
        return BLOCKS.get(kind).get();
    }

    public static BlockItem item(TurretKind kind) {
        return ITEMS.get(kind).get();
    }

    /** The turret's registry id, as the installation's device list stores it. */
    public static Identifier id(TurretKind kind) {
        return Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, kind.path());
    }

    /** Whether {@code deviceId} (an installation's device entry) is a turret. */
    public static boolean isTurret(Identifier deviceId) {
        for (TurretKind kind : TurretKind.values()) {
            if (id(kind).equals(deviceId)) {
                return true;
            }
        }
        return false;
    }

    /** Metal device: iron-tier pickaxe for drops, pistons refused (26.3 renamed BLOCK to IMMOVEABLE). */
    private static BlockBehaviour.Properties properties(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
                .setId(key)
                .mapColor(MapColor.METAL)
                .strength(5.0F, 600.0F)
                // The model does not fill the block: the faces next to it must still be drawn.
                .noOcclusion()
                .requiresCorrectToolForDrops()
                //? if >=26.3 {
                .pushReaction(PushReaction.IMMOVEABLE)
                //?} else {
                /*.pushReaction(PushReaction.BLOCK)
                *///?}
                //? if >=26.4 {
                .sound(BlockSoundSets.METAL);
                //?} else {
                /*.sound(SoundType.METAL);
                *///?}
    }

    /** Classload-forcing no-op; call after the base registry classes have initialised. */
    public static void init() {
    }

    /** Adds the turrets and their bolts to the NeroSecurity creative tab. */
    public static void addToCreativeTab() {
        for (TurretKind kind : TurretKind.values()) {
            ModCreativeTab.add(ITEMS.get(kind)::get);
        }
        ModCreativeTab.add(TURRET_BOLT::get);
    }
}
