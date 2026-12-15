package za.co.neroland.nerosecurity.registry;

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

import za.co.neroland.nerosecurity.block.chest.SecureChestBlock;
import za.co.neroland.nerosecurity.block.chest.SecureChestBlockEntity;
import za.co.neroland.nerosecurity.block.chest.SecureChestItem;
import za.co.neroland.nerosecurity.menu.chest.ChestSettingsMenu;

/**
 * The secure chest's block, block entity type, block item and settings menu type, registered through
 * the existing NeroSecurity providers. The chest's item screen is the vanilla 3-row chest menu, so it
 * needs no menu type of its own.
 *
 * <p><b>Fabric 26.1.2:</b> the two-argument {@code BlockEntityType} constructor is widened by the
 * existing accesswidener entry, the same one the hub relies on.
 */
public final class ChestRegistrations {

    /** Raid-resistant but breakable by anyone with an iron pickaxe; pistons cannot move it. */
    public static final RegistryEntry<Block> SECURE_CHEST = NeroSecurityBlocks.BLOCKS.register("secure_chest",
            key -> new SecureChestBlock(BlockBehaviour.Properties.of()
                    .setId(key)
                    .mapColor(MapColor.METAL)
                    .strength(8.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    // Drawn by its renderer only: neighbouring faces must not be culled behind it.
                    .noOcclusion()
                    //? if >=26.3 {
                    .pushReaction(PushReaction.IMMOVEABLE)
                    //?} else {
                    /*.pushReaction(PushReaction.BLOCK)
                    *///?}
                    //? if >=26.4 {
                    .sound(BlockSoundSets.METAL)));
                    //?} else {
                    /*.sound(SoundType.METAL)));
                    *///?}

    public static final RegistryEntry<BlockEntityType<SecureChestBlockEntity>> SECURE_CHEST_BLOCK_ENTITY =
            NeroSecurityBlockEntities.BLOCK_ENTITIES.register("secure_chest",
                    key -> BlockEntityTypeCompat.create(SecureChestBlockEntity::new, SECURE_CHEST.get()));

    public static final RegistryEntry<BlockItem> SECURE_CHEST_ITEM = NeroSecurityItems.ITEMS.register("secure_chest",
            key -> new SecureChestItem(SECURE_CHEST.get(),
                    new Item.Properties().setId(key).useBlockDescriptionPrefix()));

    public static final RegistryEntry<MenuType<ChestSettingsMenu>> SECURE_CHEST_SETTINGS_MENU =
            NeroSecurityMenus.MENUS.register("secure_chest_settings",
                    key -> new MenuType<>(ChestSettingsMenu::new, FeatureFlags.VANILLA_SET));

    private ChestRegistrations() {
    }

    /** Classload-forcing no-op: registers the entries above with the providers. */
    public static void init() {
    }

    /** Adds the secure chest to the NeroSecurity creative tab. */
    public static void addToCreativeTab() {
        ModCreativeTab.add(SECURE_CHEST_ITEM::get);
    }
}
