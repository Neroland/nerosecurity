package za.co.neroland.nerosecurity.forge;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
//? if >=1.21.6 {
import net.minecraftforge.eventbus.api.bus.BusGroup;
//?} else {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
*///?}
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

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
 * Forge client-only setup: the hub, keycard programmer, door, secure chest settings, sensor settings,
 * alarm, monitor and force field settings screens, and the disconnect cache clear. Loaded only on the
 * physical client (the entry point gates on {@code Dist.CLIENT}).
 */
public final class ForgeClientSetup {

    private ForgeClientSetup() {
    }

    //? if >=1.21.6 {
    public static void init(BusGroup modBusGroup) {
        FMLClientSetupEvent.getBus(modBusGroup).addListener(event -> event.enqueueWork(() -> {
            //? if >=26.4 {
            screen(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
            screen(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
            screen(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
            screen(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
            screen(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
            screen(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
            screen(MonitorRegistrations.MENU.get(), MonitorScreen::new);
            screen(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
            screen(TurretRegistrations.TURRET_MENU.get(), TurretScreen::new);
            registerRenderers();
            //?} else {
            /*MenuScreens.register(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
            MenuScreens.register(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
            MenuScreens.register(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
            MenuScreens.register(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
            MenuScreens.register(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
            MenuScreens.register(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
            MenuScreens.register(MonitorRegistrations.MENU.get(), MonitorScreen::new);
            MenuScreens.register(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
            MenuScreens.register(TurretRegistrations.TURRET_MENU.get(), TurretScreen::new);
            *///?}
        }));
        listenRenderers(modBusGroup);
        // Deny/accept sound and flash for the acting player (DeviceFeedback payload).
        ClientDeviceFeedback.init();
        // Client-only /nsber (BER budget readout).
        RegisterClientCommandsEvent.BUS.addListener(event ->
                BerCommand.register(event.getDispatcher()));
        // Client-only /nsecgallery capture (the gallery screenshot harness) and the tick that drives it.
        RegisterClientCommandsEvent.BUS.addListener(event ->
                GalleryCaptureHarness.registerClientCommands(event.getDispatcher()));
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> {
            GalleryCaptureHarness.tick();
        });
        // Forge 26.x has no global event bus; each event class owns a static BUS. A statement-bodied
        // lambda keeps the Consumer/Predicate overloads unambiguous.
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> {
            SecurityNetwork.clearClientCaches();
        });
    }
    //?} else {
    /*// Forge before 1.21.6 (EventBus 6): a mod event bus plus the one global game bus, typed listeners.
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            MenuScreens.register(NeroSecurityMenus.SECURITY_HUB.get(), SecurityHubScreen::new);
            MenuScreens.register(ProgrammerRegistrations.MENU.get(), KeycardProgrammerScreen::new);
            MenuScreens.register(DoorRegistrations.SECURITY_DOOR_MENU.get(), SecurityDoorScreen::new);
            MenuScreens.register(ChestRegistrations.SECURE_CHEST_SETTINGS_MENU.get(), SecureChestSettingsScreen::new);
            MenuScreens.register(LaserRegistrations.SENSOR_MENU.get(), SensorSettingsScreen::new);
            MenuScreens.register(AlarmRegistrations.ALARM_MENU.get(), AlarmScreen::new);
            MenuScreens.register(MonitorRegistrations.MENU.get(), MonitorScreen::new);
            MenuScreens.register(FieldRegistrations.FIELD_MENU.get(), FieldSettingsScreen::new);
            MenuScreens.register(TurretRegistrations.TURRET_MENU.get(), TurretScreen::new);
        }));
        modEventBus.addListener(ForgeClientSetup::onRegisterRenderers);
        // Deny/accept sound and flash for the acting player (DeviceFeedback payload).
        ClientDeviceFeedback.init();
        // Client-only /nsber (BER budget readout) and the /nsecgallery capture harness.
        MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
                BerCommand.register(event.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
                GalleryCaptureHarness.registerClientCommands(event.getDispatcher()));
        registerClientTick();
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) ->
                SecurityNetwork.clearClientCaches());
    }
    *///?}

    //? if >=26.4 {
    // Forge 26.4 has no renderer event: block entity renderers are registered in client setup.
    private static void listenRenderers(BusGroup modBusGroup) {
    }
    //?} else if >=1.21.9 {
    /*private static void listenRenderers(BusGroup modBusGroup) {
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(ForgeClientSetup::onRegisterRenderers);
    }
    *///?} else if >=1.21.6 {
    /*// Forge 1.21.6 - 1.21.8: mod-bus events are reached through the mod's bus group.
    private static void listenRenderers(BusGroup modBusGroup) {
        EntityRenderersEvent.RegisterRenderers.getBus(modBusGroup).addListener(ForgeClientSetup::onRegisterRenderers);
    }
    *///?}

    //? if >=26.4 {
    private static void registerRenderers() {
        ClientBlockEntityRenderers.registerAll(new ClientBlockEntityRenderers.Sink() {
                    @Override
                    public <T extends BlockEntity, S extends BlockEntityRenderState> void register(
                            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                        registerClient(net.minecraft.client.core.registries.BuiltInClientRegistries
                                .BLOCK_ENTITY_RENDERER,
                                net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
                                provider);
                    }
                },
                DoorChestHubRenderers::register,
                SensorFieldRenderers::register);
    }

    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void screen(net.minecraft.world.inventory.MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> ctor) {
        registerClient(net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN,
                net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type), ctor);
    }

    // 26.4 keeps screens/renderers in client registries. Forge 26.4 freezes them before mods load and fires no
    // register event for them, so each registry is opened just long enough to add this mod's entries.
    @SuppressWarnings("unchecked")
    private static <T> void registerClient(net.minecraft.core.Registry<T> registry,
            net.minecraft.resources.Identifier id, T value) {
        net.minecraft.core.MappedRegistry<T> mapped = (net.minecraft.core.MappedRegistry<T>) registry;
        synchronized (mapped) {
            mapped.unfreeze();
            try {
                net.minecraft.core.Registry.register(mapped, id, value);
            } finally {
                mapped.freeze();
            }
        }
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

    //? if <1.21.6 {
    /*private static void registerClientTick() {
        //? if >=1.20.6 {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post event) -> GalleryCaptureHarness.tick());
        //?} else {
        /^MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                GalleryCaptureHarness.tick();
            }
        });
        ^///?}
    }
    *///?}
}
