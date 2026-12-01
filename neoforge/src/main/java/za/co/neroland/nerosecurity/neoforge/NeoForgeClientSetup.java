package za.co.neroland.nerosecurity.neoforge;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
//? if >=1.20.5 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?}
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
//? if >=1.20.4 {
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
//?}
import net.neoforged.neoforge.common.NeoForge;

import za.co.neroland.nerosecurity.client.BerCommand;
import za.co.neroland.nerosecurity.client.GalleryCaptureHarness;
import za.co.neroland.nerosecurity.client.feedback.ClientDeviceFeedback;
import za.co.neroland.nerosecurity.client.render.ClientBlockEntityRenderers;
import za.co.neroland.nerosecurity.client.render.DoorChestHubRenderers;
import za.co.neroland.nerosecurity.client.render.SensorFieldRenderers;
import za.co.neroland.nerosecurity.client.screen.KeycardProgrammerScreen;
import za.co.neroland.nerosecurity.client.screen.SecurityHubScreen;
import za.co.neroland.nerosecurity.client.screen.alarm.AlarmScreen;
import za.co.neroland.nerosecurity.client.screen.chest.SecureChestSettingsScreen;
import za.co.neroland.nerosecurity.client.screen.door.SecurityDoorScreen;
import za.co.neroland.nerosecurity.client.screen.field.FieldSettingsScreen;
import za.co.neroland.nerosecurity.client.screen.monitor.MonitorScreen;
import za.co.neroland.nerosecurity.client.screen.sensor.SensorSettingsScreen;
import za.co.neroland.nerosecurity.network.SecurityNetwork;
import za.co.neroland.nerosecurity.registry.AlarmRegistrations;
import za.co.neroland.nerosecurity.registry.ChestRegistrations;
import za.co.neroland.nerosecurity.registry.DoorRegistrations;
import za.co.neroland.nerosecurity.registry.FieldRegistrations;
import za.co.neroland.nerosecurity.registry.LaserRegistrations;
import za.co.neroland.nerosecurity.registry.MonitorRegistrations;
import za.co.neroland.nerosecurity.registry.NeroSecurityMenus;
import za.co.neroland.nerosecurity.registry.ProgrammerRegistrations;

/**
 * NeoForge client-only setup: the hub, keycard programmer, door, secure chest settings, sensor settings,
 * alarm, monitor and force field settings screens, and the disconnect cache clear. Loaded only on the
 * physical client (the entry point gates on {@code Dist.CLIENT}).
 */
public final class NeoForgeClientSetup {

    private NeoForgeClientSetup() {
    }

    public static void init(IEventBus modEventBus) {
        //? if >=1.20.4 {
        modEventBus.addListener(NeoForgeClientSetup::onRegisterScreens);
        //?} else {
        /*// NeoForge 20.2 / 20.3 have no RegisterMenuScreensEvent: screens go through vanilla MenuScreens in client setup.
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent setup) ->
                setup.enqueueWork(NeoForgeClientSetup::registerLegacyScreens));
        *///?}
        modEventBus.addListener(NeoForgeClientSetup::onRegisterRenderers);
        // Deny/accept sound and flash for the acting player (DeviceFeedback payload).
        ClientDeviceFeedback.init();
        // Client-only /nsber (BER budget readout).
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
                BerCommand.register(event.getDispatcher()));
        // Client-only /nsecgallery capture (the gallery screenshot harness) and the tick that drives it.
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
                GalleryCaptureHarness.registerClientCommands(event.getDispatcher()));
        //? if >=1.20.5 {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> GalleryCaptureHarness.tick());
        //?} else {
        /*NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TickEvent.ClientTickEvent event) -> {
            if (event.phase == net.neoforged.neoforge.event.TickEvent.Phase.END) {
                GalleryCaptureHarness.tick();
            }
        });
        *///?}
        // Drop the synced hub mirror on leaving a world/server. This is on the GAME bus.
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) ->
                SecurityNetwork.clearClientCaches());
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ClientBlockEntityRenderers.registerAll(new ClientBlockEntityRenderers.Sink() {
                    @Override
                    public <T extends BlockEntity, S extends BlockEntityRenderState> void register(
                            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                        event.registerBlockEntityRenderer(type, provider);
                    }
                },
                DoorChestHubRenderers::register,
                SensorFieldRenderers::register);
    }

    //? if >=1.20.4 {
    private static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
        event.register(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
        event.register(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
        event.register(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
        event.register(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
        event.register(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
        event.register(MonitorRegistrations.MENU.get(), MonitorScreen::new);
        event.register(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
    }
    //?} else {
    /*private static void registerLegacyScreens() {
        net.minecraft.client.gui.screens.MenuScreens.register(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(MonitorRegistrations.MENU.get(), MonitorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
    }
    *///?}
}
