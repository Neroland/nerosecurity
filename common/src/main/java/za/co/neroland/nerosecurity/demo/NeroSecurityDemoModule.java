package za.co.neroland.nerosecurity.demo;

//? if >=26.3 {
import java.util.List;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import za.co.neroland.nerolandcore.demo.DemoBuildContext;
import za.co.neroland.nerolandcore.demo.DemoFootprint;
import za.co.neroland.nerolandcore.demo.DemoModule;
import za.co.neroland.nerolandcore.demo.DemoRegistry;

import za.co.neroland.nerosecurity.NeroSecurityCommon;
import za.co.neroland.nerosecurity.access.AccessLevel;
import za.co.neroland.nerosecurity.command.ExhibitBuilder;
import za.co.neroland.nerosecurity.field.FieldShape;
import za.co.neroland.nerosecurity.registry.NeroSecurityItems;
import za.co.neroland.nerosecurity.turret.TurretKind;

// NeroSecurity's exhibit in a Neroland Core Nero Mods Demo world: six stops on one installation, facing the path
// through the middle of the plot. North: the control desk, a guarded cell and the turrets. South: the doors, the keycards and a
// force field vault. The installation belongs to nobody and its log never names a visitor (see ExhibitBuilder).
public final class NeroSecurityDemoModule implements DemoModule {

    private static final DemoFootprint FOOTPRINT = DemoFootprint.of(31, 25);

    private static final String INSTALLATION_NAME = "Demo exhibit";

    public static void register() {
        try {
            DemoRegistry.register(new NeroSecurityDemoModule());
        } catch (RuntimeException | LinkageError e) {
            NeroSecurityCommon.LOGGER.warn("[NeroSecurity] demo module not registered: {}",
                    e.getClass().getSimpleName());
        }
    }

    @Override
    public String modId() {
        return NeroSecurityCommon.MOD_ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("demo.nerosecurity.name");
    }

    @Override
    public Identifier icon() {
        return Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, "textures/item/encryption_module.png");
    }

    @Override
    public DemoFootprint footprint() {
        return FOOTPRINT;
    }

    @Override
    public List<Component> guide() {
        return List.of(Component.translatable("demo.nerosecurity.guide.1"),
                Component.translatable("demo.nerosecurity.guide.2"),
                Component.translatable("demo.nerosecurity.guide.3"));
    }

    @Override
    public void build(DemoBuildContext ctx) {
        desk(ctx);
        ExhibitBuilder exhibit = ExhibitBuilder.start(ctx.level(), ctx.at(6, 2, 6), Direction.SOUTH, INSTALLATION_NAME);
        if (exhibit == null) {
            NeroSecurityCommon.LOGGER.warn("[NeroSecurity] demo exhibit skipped: its hub position is taken");
            return;
        }
        exhibit.monitor(ctx.at(8, 2, 6), Direction.SOUTH);
        cell(ctx, exhibit);
        doors(ctx, exhibit);
        keycards(ctx, exhibit);
        vault(ctx, exhibit);
        turrets(ctx, exhibit);
    }

    // North west: the hub and the monitor side by side on a desk.
    private static void desk(DemoBuildContext ctx) {
        fill(ctx, 3, 0, 5, 11, 0, 9, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, 3, 1, 5, 11, 4, 5, Blocks.SMOOTH_QUARTZ);
        fill(ctx, 5, 1, 6, 9, 1, 6, Blocks.POLISHED_BLACKSTONE);
        sign(ctx, "desk", 7, 6, 6);
    }

    // North east: a villager behind a force field and three laser beams, watched by a camera in the roof. The walls are
    // two blocks thick, so the batteries behind the devices stay hidden.
    private static void cell(DemoBuildContext ctx, ExhibitBuilder exhibit) {
        fill(ctx, 16, 0, 2, 24, 0, 10, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, 16, 1, 2, 24, 7, 9, Blocks.SMOOTH_QUARTZ);
        fill(ctx, 18, 1, 4, 22, 5, 9, Blocks.AIR);
        ctx.set(ctx.at(18, 6, 5), Blocks.SEA_LANTERN.defaultBlockState());
        ctx.set(ctx.at(22, 6, 5), Blocks.SEA_LANTERN.defaultBlockState());
        exhibit.field(ctx.at(20, 3, 4), Direction.SOUTH, FieldShape.PLANE, 5, 5);
        for (int y = 1; y <= 3; y++) {
            exhibit.beam(ctx.at(18, y, 8), Direction.EAST, 4);
        }
        exhibit.camera(ctx.at(20, 5, 6), Direction.DOWN);
        exhibit.villager(ctx.at(20, 1, 6));
        sign(ctx, "cell", 20, 9, 9);
    }

    // South west: both doors in one free-standing wall, with open floor on either side.
    private static void doors(DemoBuildContext ctx, ExhibitBuilder exhibit) {
        fill(ctx, 2, 0, 15, 10, 0, 21, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, 2, 1, 18, 10, 4, 18, Blocks.SMOOTH_QUARTZ);
        exhibit.door(ctx.at(4, 1, 18), Direction.NORTH, false);
        exhibit.door(ctx.at(8, 1, 18), Direction.NORTH, true);
        sign(ctx, "doors", 6, 6, 18);
    }

    // South middle: a programmer, a chest of blank cards and four finished cards on the wall.
    private static void keycards(DemoBuildContext ctx, ExhibitBuilder exhibit) {
        fill(ctx, 12, 0, 15, 20, 0, 18, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, 12, 1, 18, 20, 4, 18, Blocks.SMOOTH_QUARTZ);
        exhibit.programmer(ctx.at(13, 1, 17), Direction.NORTH);
        exhibit.chest(ctx.at(19, 1, 17), Direction.NORTH, List.of(
                new ItemStack(NeroSecurityItems.KEYCARD.get(), 16),
                exhibit.card(AccessLevel.MEMBER, false),
                exhibit.card(AccessLevel.OFFICER, false)));
        exhibit.frame(ctx.at(14, 2, 17), Direction.NORTH, new ItemStack(NeroSecurityItems.KEYCARD.get()));
        exhibit.frame(ctx.at(15, 2, 17), Direction.NORTH, exhibit.card(AccessLevel.MEMBER, false));
        exhibit.frame(ctx.at(17, 2, 17), Direction.NORTH, exhibit.card(AccessLevel.OFFICER, false));
        exhibit.frame(ctx.at(18, 2, 17), Direction.NORTH, exhibit.card(AccessLevel.OWNER, true));
        sign(ctx, "keycards", 16, 6, 18);
    }

    // South east: a closed force field box around a block of diamond. The diamond hangs free, so the box is whole.
    private static void vault(DemoBuildContext ctx, ExhibitBuilder exhibit) {
        fill(ctx, 22, 0, 15, 28, 0, 23, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, 24, 1, 21, 26, 4, 23, Blocks.SMOOTH_QUARTZ);
        ctx.set(ctx.at(25, 3, 18), Blocks.DIAMOND_BLOCK.defaultBlockState());
        exhibit.field(ctx.at(25, 3, 21), Direction.NORTH, FieldShape.BOX, 3, 5);
        // In front of the box: a sign's hidden stand inside it would leave a hole in the field.
        sign(ctx, "vault", 25, 7, 15);
    }

    // East: the three turrets in a row in front of a low wall, looking south.
    private static void turrets(DemoBuildContext ctx, ExhibitBuilder exhibit) {
        fill(ctx, 26, 0, 3, 30, 0, 12, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, 26, 1, 3, 30, 3, 3, Blocks.SMOOTH_QUARTZ);
        for (TurretKind kind : TurretKind.values()) {
            exhibit.turret(ctx.at(26 + 2 * kind.ordinal(), 1, 5), kind);
        }
        sign(ctx, "turrets", 28, 5, 4);
    }

    private static void fill(DemoBuildContext ctx, int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    ctx.set(ctx.at(x, y, z), block.defaultBlockState());
                }
            }
        }
    }

    private static void sign(DemoBuildContext ctx, String stop, int x, int y, int z) {
        ctx.guide(ctx.at(x, y, z), List.of(Component.translatable("demo.nerosecurity." + stop + ".title"),
                Component.translatable("demo.nerosecurity." + stop + ".try")));
    }
}
//?}
