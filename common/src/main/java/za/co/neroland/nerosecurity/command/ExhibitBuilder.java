package za.co.neroland.nerosecurity.command;

//? if >=26.3 {
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.access.AccessLevel;
import za.co.neroland.nerosecurity.block.DeviceAccessSettings;
import za.co.neroland.nerosecurity.block.KeycardProgrammerBlock;
import za.co.neroland.nerosecurity.block.SecurityDevice;
import za.co.neroland.nerosecurity.block.SecurityHubBlock;
import za.co.neroland.nerosecurity.block.chest.SecureChestBlock;
import za.co.neroland.nerosecurity.block.chest.SecureChestBlockEntity;
import za.co.neroland.nerosecurity.block.door.RedstoneMode;
import za.co.neroland.nerosecurity.block.door.SecurityDoorBlockEntity;
import za.co.neroland.nerosecurity.block.entity.KeycardProgrammerBlockEntity;
import za.co.neroland.nerosecurity.block.entity.SecurityHubBlockEntity;
import za.co.neroland.nerosecurity.block.monitor.SecurityMonitorBlock;
import za.co.neroland.nerosecurity.field.FieldSettings;
import za.co.neroland.nerosecurity.field.FieldShape;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.installation.InstallationService;
import za.co.neroland.nerosecurity.installation.KeycardSigner;
import za.co.neroland.nerosecurity.installation.SecurityInstallations;
import za.co.neroland.nerosecurity.keycard.KeycardData;
import za.co.neroland.nerosecurity.keycard.KeycardPayload;
import za.co.neroland.nerosecurity.notice.InstallationAreas;
import za.co.neroland.nerosecurity.registry.ChestRegistrations;
import za.co.neroland.nerosecurity.registry.MonitorRegistrations;
import za.co.neroland.nerosecurity.registry.NeroSecurityBlocks;
import za.co.neroland.nerosecurity.registry.NeroSecurityDataComponents;
import za.co.neroland.nerosecurity.registry.NeroSecurityItems;
import za.co.neroland.nerosecurity.registry.ProgrammerRegistrations;
import za.co.neroland.nerosecurity.sensor.SensorEntityMode;
import za.co.neroland.nerosecurity.sensor.SensorSettings;
import za.co.neroland.nerosecurity.turret.TurretKind;

// Places working devices for the demo world, on one installation that belongs to nobody: the tombstone owner, no
// members, no bound cards, and the exhibit mark that keeps every actor out of its audit log. Devices are placed with
// the gallery's own helpers and linked through the store, so nothing here needs or records a player. Every device a
// visitor walks past or through is set to PUBLIC.
public final class ExhibitBuilder {

    private static final DeviceAccessSettings PUBLIC = new DeviceAccessSettings(AccessLevel.PUBLIC, false);

    // Sees every living thing and refuses no player, so only the villager in the cell is ever detected.
    private static final SensorSettings WATCHES_CREATURES =
            new SensorSettings(AccessLevel.PUBLIC, SensorEntityMode.ALL_LIVING, 60);

    private final ServerLevel level;
    private final SecurityInstallations store;
    private final UUID installationId;
    private final Consumer<BlockPos> linker = this::link;

    private ExhibitBuilder(ServerLevel level, SecurityInstallations store, UUID installationId) {
        this.level = level;
        this.store = store;
        this.installationId = installationId;
    }

    // Places the Security Hub and its installation. Null when the position already belongs to an installation.
    public static @Nullable ExhibitBuilder start(ServerLevel level, BlockPos hubPos, Direction facing, String name) {
        level.setBlockAndUpdate(hubPos, NeroSecurityBlocks.SECURITY_HUB.get().defaultBlockState()
                .setValue(SecurityHubBlock.FACING, facing));
        SecurityInstallations store = SecurityInstallations.get(level.getServer());
        Installation installation = store.create(Installation.TOMBSTONE_OWNER, name, DevicePos.of(level, hubPos),
                System.currentTimeMillis(), Integer.MAX_VALUE).installation();
        if (installation == null || !(level.getBlockEntity(hubPos) instanceof SecurityHubBlockEntity hub)) {
            return null;
        }
        store.markExhibit(installation.id());
        InstallationAreas.invalidate(installation.id());
        hub.bind(installation.id());
        hub.refreshVisual(level);
        return new ExhibitBuilder(level, store, installation.id());
    }

    public void monitor(BlockPos pos, Direction facing) {
        level.setBlockAndUpdate(pos, MonitorRegistrations.BLOCK.get().defaultBlockState()
                .setValue(SecurityMonitorBlock.FACING, facing));
        link(pos);
    }

    // A programmer with an Encryption Module in it, so encrypted cards can be written.
    public void programmer(BlockPos pos, Direction facing) {
        level.setBlockAndUpdate(pos, ProgrammerRegistrations.BLOCK.get().defaultBlockState()
                .setValue(KeycardProgrammerBlock.FACING, facing));
        link(pos);
        if (level.getBlockEntity(pos) instanceof KeycardProgrammerBlockEntity programmer) {
            programmer.container().setItem(KeycardProgrammerBlockEntity.SLOT_MODULE,
                    new ItemStack(NeroSecurityItems.ENCRYPTION_MODULE.get()));
        }
    }

    public void chest(BlockPos pos, Direction facing, List<ItemStack> contents) {
        level.setBlockAndUpdate(pos, ChestRegistrations.SECURE_CHEST.get().defaultBlockState()
                .setValue(SecureChestBlock.FACING, facing));
        link(pos);
        if (level.getBlockEntity(pos) instanceof SecureChestBlockEntity chest) {
            chest.applySettings(PUBLIC);
            for (int slot = 0; slot < contents.size(); slot++) {
                chest.setItem(slot, contents.get(slot));
            }
        }
    }

    // A 1x2 Security Door, or a 2x2 Blast Door whose controller is the bottom-left part seen from the front. Both open
    // for everyone, so nobody is ever shut in.
    public void door(BlockPos controller, Direction facing, boolean blast) {
        if (blast) {
            GalleryCommands.placeBlastDoor(level, controller, facing);
        } else {
            GalleryCommands.placeSecurityDoor(level, controller, facing);
        }
        GalleryCommands.powerBelow(level, controller);
        link(controller);
        GalleryCommands.chargeMachine(level, controller);
        if (level.getBlockEntity(controller) instanceof SecurityDoorBlockEntity door) {
            door.applySettings(PUBLIC, RedstoneMode.IGNORE);
        }
    }

    // Two facing nodes, `span` blocks apart along `facing`, each with its endless battery behind it.
    public void beam(BlockPos node, Direction facing, int span) {
        GalleryCommands.placeLaserNode(level, linker, node, facing, WATCHES_CREATURES);
        GalleryCommands.placeLaserNode(level, linker, node.relative(facing, span), facing.getOpposite(),
                WATCHES_CREATURES);
    }

    public void camera(BlockPos pos, Direction facing) {
        GalleryCommands.placeCamera(level, linker, pos, facing, WATCHES_CREATURES, pos, null);
    }

    // A force field that lets every player through and stops everything else.
    public void field(BlockPos pos, Direction facing, FieldShape shape, int offset, int size) {
        GalleryCommands.placeEmitter(level, linker, pos, facing, new FieldSettings(shape, offset, size, size,
                shape == FieldShape.BOX ? size : 1, PUBLIC, true), pos, null);
    }

    // A charged turret with its battery under it. Turrets shoot hostile mobs only; never a visitor or the villager.
    public void turret(BlockPos pos, TurretKind kind) {
        GalleryCommands.placeTurret(level, linker, pos, kind);
    }

    // The unnamed villager the beams and the camera watch.
    public void villager(BlockPos pos) {
        level.addFreshEntity(GalleryCommands.standingVillager(level, pos));
    }

    // A card signed by this installation and bound to nobody.
    public ItemStack card(AccessLevel cardLevel, boolean encrypted) {
        ItemStack card = new ItemStack(NeroSecurityItems.KEYCARD.get());
        Installation installation = store.byId(installationId).orElse(null);
        if (installation == null) {
            return card;
        }
        long now = System.currentTimeMillis();
        SecurityInstallations.IssueResult issue =
                store.issueCard(installationId, cardLevel, encrypted, null, now, Integer.MAX_VALUE);
        if (issue.status() == SecurityInstallations.IssueStatus.OK) {
            KeycardPayload payload = new KeycardPayload(installationId, cardLevel, issue.serial(), encrypted, false, now);
            NeroSecurityDataComponents.setKeycard(card,
                    KeycardData.of(payload, KeycardSigner.sign(installation, payload), installation.name()));
        }
        return card;
    }

    public void frame(BlockPos pos, Direction facing, ItemStack stack) {
        GlowItemFrame frame = new GlowItemFrame(level, pos, facing);
        frame.setItem(stack, false);
        level.addFreshEntity(frame);
    }

    // What InstallationService.linkDevice does once its checks have passed, without a player or a link event.
    private void link(BlockPos pos) {
        Block block = level.getBlockState(pos).getBlock();
        DevicePos device = InstallationService.devicePosOf(level, pos);
        store.link(installationId, device, BuiltInRegistries.BLOCK.getKey(block), Integer.MAX_VALUE);
        InstallationAreas.invalidate(installationId);
        if (block instanceof SecurityDevice securityDevice) {
            securityDevice.onLinked(level, device.pos(), installationId);
        }
    }
}
//?}
