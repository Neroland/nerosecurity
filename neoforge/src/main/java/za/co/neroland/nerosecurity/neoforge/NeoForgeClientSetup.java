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
//? if <26.4 {
/*import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?}
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
//? if >=1.20.4 <26.4 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}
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
import za.co.neroland.nerosecurity.client.screen.turret.TurretScreen;
import za.co.neroland.nerosecurity.client.screen.monitor.MonitorScreen;
import za.co.neroland.nerosecurity.client.screen.sensor.SensorSettingsScreen;
import za.co.neroland.nerosecurity.network.SecurityNetwork;
import za.co.neroland.nerosecurity.registry.AlarmRegistrations;
import za.co.neroland.nerosecurity.registry.ChestRegistrations;
import za.co.neroland.nerosecurity.registry.DoorRegistrations;
import za.co.neroland.nerosecurity.registry.FieldRegistrations;
import za.co.neroland.nerosecurity.registry.TurretRegistrations;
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
        //? if >=26.4 {
        // 26.4 keeps menu screens and block entity renderers in client registries, filled through RegisterEvent.
        modEventBus.addListener(NeoForgeClientSetup::onRegisterClient);
        //?} else if >=1.20.4 {
        /*modEventBus.addListener(NeoForgeClientSetup::onRegisterScreens);
        *///?} else {
        /*// NeoForge 20.2 / 20.3 have no RegisterMenuScreensEvent: screens go through vanilla MenuScreens in client setup.
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent setup) ->
                setup.enqueueWork(NeoForgeClientSetup::registerLegacyScreens));
        *///?}
        //? if <26.4 {
        /*modEventBus.addListener(NeoForgeClientSetup::onRegisterRenderers);
        *///?}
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

    //? if >=26.4 {
    private static void onRegisterClient(net.neoforged.neoforge.registries.RegisterEvent event) {
        event.register(net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN, helper -> {
            menuScreen(helper, NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
            menuScreen(helper, ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
            menuScreen(helper, DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
            menuScreen(helper, ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
            menuScreen(helper, LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
            menuScreen(helper, AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
            menuScreen(helper, MonitorRegistrations.MENU.get(), MonitorScreen::new);
            menuScreen(helper, FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
            menuScreen(helper, TurretRegistrations.TURRET_MENU.get(), TurretScreen::new);
        });
        event.register(net.minecraft.client.core.registries.ClientRegistries.BLOCK_ENTITY_RENDERER, helper ->
                ClientBlockEntityRenderers.registerAll(new ClientBlockEntityRenderers.Sink() {
                            @Override
                            public <T extends BlockEntity, S extends BlockEntityRenderState> void register(
                                    BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                                helper.register(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE
                                        .getKey(type), provider);
                            }
                        },
                        DoorChestHubRenderers::register,
                        SensorFieldRenderers::register));
    }

    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void menuScreen(net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper<
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<?, ?>> helper,
                    net.minecraft.world.inventory.MenuType<M> type,
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> constructor) {
        helper.register(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type), constructor);
    }
    //?} else {
    /*private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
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
    *///?}

    //? if >=1.20.4 <26.4 {
    /*private static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
        event.register(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
        event.register(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
        event.register(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
        event.register(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
        event.register(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
        event.register(MonitorRegistrations.MENU.get(), MonitorScreen::new);
        event.register(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
        event.register(TurretRegistrations.TURRET_MENU.get(), TurretScreen::new);
    }
    *///?} else if <1.20.4 {
    /*private static void registerLegacyScreens() {
        net.minecraft.client.gui.screens.MenuScreens.register(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(MonitorRegistrations.MENU.get(), MonitorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(TurretRegistrations.TURRET_MENU.get(), TurretScreen::new);
    }
    *///?}
}
