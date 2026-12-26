package za.co.neroland.nerosecurity.block.turret;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerosecurity.turret.TurretKind;

/** A turret in the hand: two lines saying what it does and what it needs. */
public class TurretItem extends BlockItem {

    private final TurretKind kind;

    public TurretItem(TurretKind kind, Block block, Properties properties) {
        super(block, properties);
        this.kind = kind;
    }

    //? if >=1.21.5 {
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
    //?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<Component> lines,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        Consumer<Component> tooltip = lines::add;
    *///?}
        tooltip.accept(Component.translatable("block.nerosecurity." + kind.path() + ".tooltip").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("turret.nerosecurity.tooltip").withStyle(ChatFormatting.DARK_GRAY));
    }
}
