package za.co.neroland.nerosecurity.block.turret;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.LongStream;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceKey;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.machine.AbstractMachineBlockEntity;
import za.co.neroland.nerolandcore.repair.FieldRepairable;
import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerosecurity.access.AccessAction;
import za.co.neroland.nerosecurity.access.AccessDecision;
import za.co.neroland.nerosecurity.access.AccessLevel;
import za.co.neroland.nerosecurity.access.AccessQuery;
import za.co.neroland.nerosecurity.access.AccessResolver;
import za.co.neroland.nerosecurity.block.DeviceWear;
import za.co.neroland.nerosecurity.config.NeroSecurityConfig;
import za.co.neroland.nerosecurity.energy.InputOnlyEnergy;
import za.co.neroland.nerosecurity.event.SecurityEvent;
import za.co.neroland.nerosecurity.event.SecurityEventBus;
import za.co.neroland.nerosecurity.event.SecurityEventType;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.installation.InstallationService;
import za.co.neroland.nerosecurity.installation.SecurityInstallations;
import za.co.neroland.nerosecurity.menu.turret.TurretMenu;
import za.co.neroland.nerosecurity.notice.RecordingNotice;
import za.co.neroland.nerosecurity.platform.VersionCompat;
import za.co.neroland.nerosecurity.registry.NeroSecurityDamageTypes;
import za.co.neroland.nerosecurity.registry.SecurityTags;
import za.co.neroland.nerosecurity.registry.TurretRegistrations;
import za.co.neroland.nerosecurity.sensor.SensorPermission;
import za.co.neroland.nerosecurity.sound.SecuritySounds;
import za.co.neroland.nerosecurity.turret.ClaimCells;
import za.co.neroland.nerosecurity.turret.ScanBudget;
import za.co.neroland.nerosecurity.turret.TurretHead;
import za.co.neroland.nerosecurity.turret.TurretKind;
import za.co.neroland.nerosecurity.turret.TurretMath;
import za.co.neroland.nerosecurity.turret.TurretSettings;
import za.co.neroland.nerosecurity.turret.TurretState;
import za.co.neroland.nerosecurity.turret.TurretTargeting;
import za.co.neroland.nerosecurity.upgrade.SecurityModule;
import za.co.neroland.nerosecurity.upgrade.SecurityModuleSlots;

/**
 * One block entity for all three turrets; the {@link TurretKind} comes from the block. It looks for targets every
 * {@value #SCAN_TICKS} ticks within a server-wide budget ({@link ScanBudget}), shoots only what it can see in loaded
 * chunks, and never breaks a block or shoots through another player's claim. Whom it may shoot is
 * {@link TurretTargeting}. A kill stores nothing: the target is a runtime entity id, kept in memory and sent to nearby
 * clients so the head can follow it.
 *
 * <p>The container is the bolt slots only: hoppers and pipes may put Turret Bolts in and take nothing out.
 */
public class TurretBlockEntity extends AbstractMachineBlockEntity
        implements WorldlyContainer, FieldRepairable, MenuProvider {

    public static final int BOLT_SLOTS = 2;
    public static final int MODULE_SLOTS = 4;
    public static final int ENERGY_CAPACITY = 20_000;
    public static final int MAX_TRANSFER = 1000;
    /** Ticks between two searches of one turret. */
    public static final int SCAN_TICKS = 10;
    /** Quiet ticks before a turret that opens fire again publishes another {@code TURRET_ENGAGED}. */
    public static final int ENGAGED_EVENT_COOLDOWN_TICKS = 20 * 30;
    private static final int[] NO_SLOTS = {};
    private static final int[] ALL_BOLT_SLOTS = {0, 1};
    private static final int[] NO_IDS = {};

    private static final String KEY_SETTINGS = "Settings";
    private static final String KEY_MODULES = "Modules";
    private static final String KEY_BOLTS = "Bolts";
    private static final String KEY_CELLS = "Cells";
    private static final String KEY_STATE = "TurretState";
    private static final String KEY_TARGET = "Target";
    private static final String KEY_SHOTS = "Shots";
    private static final String KEY_HIT = "Hit";

    private TurretSettings settings = TurretSettings.DEFAULT;
    private final SecurityModuleSlots modules = new SecurityModuleSlots(MODULE_SLOTS,
            EnumSet.of(SecurityModule.STRENGTH),
            EnumSet.of(UpgradeType.RANGE, UpgradeType.SPEED, UpgradeType.EFFICIENCY), this::setChanged);
    private final NonNullList<ItemStack> bolts = NonNullList.withSize(BOLT_SLOTS, ItemStack.EMPTY);
    private final DeviceWear wear;
    private final ClaimCells cells = new ClaimCells();

    // transient (server)
    private TurretState turretState = TurretState.OFF;
    private int targetId = -1;
    private boolean scanDue = true;
    private long nextShotAt;
    private long lastEngagedAt = Long.MIN_VALUE;
    private boolean powered;
    private boolean powerLostReported;
    private boolean brokenByPlayer;
    private boolean syncRequested = true;
    // shots: a counter and the runtime ids it hit, so clients can draw them
    private int shots;
    private int[] hit = NO_IDS;
    // transient (client)
    private int seenShots = -1;
    private long shotAt = Long.MIN_VALUE;
    private List<Vec3> shotPoints = List.of();
    private final TurretHead head = new TurretHead();

    public TurretBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ENERGY_CAPACITY, MAX_TRANSFER, 0, stack -> null);
        this.wear = new DeviceWear(kindOf(state).maxHealth());
        installSideConfig(InputOnlyEnergy.sideConfig());
    }

    private static TurretKind kindOf(BlockState state) {
        return state.getBlock() instanceof TurretBlock block ? block.kind() : TurretKind.BOLT;
    }

    /** Always null: a security device's energy faces are fixed, so Core's configurator finds nothing to edit. */
    @Override
    public @Nullable SideConfigComponent sideConfig() {
        return null;
    }

    // --- reads -----------------------------------------------------------------------------------

    public TurretKind kind() {
        return kindOf(getBlockState());
    }

    public TurretSettings settings() {
        return settings;
    }

    public SecurityModuleSlots modules() {
        return modules;
    }

    public DeviceWear wear() {
        return wear;
    }

    /** What the turret is doing (server truth; the synced copy on the client). */
    public TurretState turretState() {
        return turretState;
    }

    public long energyAmount() {
        return energy.getAmount();
    }

    public long energyCapacity() {
        return energy.getCapacity();
    }

    public double range() {
        return TurretMath.range(kind(), modules.count(UpgradeType.RANGE), NeroSecurityConfig.turretRange(),
                NeroSecurityConfig.turretMaxRange());
    }

    public int cooldown() {
        return TurretMath.cooldown(kind(), modules.count(UpgradeType.SPEED));
    }

    public int energyPerShot() {
        return TurretMath.energyPerShot(kind(), modules.count(UpgradeType.EFFICIENCY),
                modules.count(SecurityModule.STRENGTH));
    }

    public float damage() {
        return TurretMath.damage(kind(), modules.count(SecurityModule.STRENGTH),
                NeroSecurityConfig.turretDamageMultiplier());
    }

    public int boltCount() {
        return bolts.stream().mapToInt(ItemStack::getCount).sum();
    }

    public Direction facing() {
        BlockState state = getBlockState();
        return state.hasProperty(TurretBlock.FACING) ? state.getValue(TurretBlock.FACING) : Direction.UP;
    }

    /** Where the head turns, in world space: a little way out from the surface the turret stands on. */
    public Vec3 pivot() {
        Direction facing = facing();
        double out = 2.0D / 16.0D;
        return new Vec3(worldPosition.getX() + 0.5D + facing.getStepX() * out,
                worldPosition.getY() + 0.5D + facing.getStepY() * out,
                worldPosition.getZ() + 0.5D + facing.getStepZ() * out);
    }

    public DevicePos devicePos(ServerLevel level) {
        return DevicePos.of(level, worldPosition);
    }

    public @Nullable Installation installationNow(ServerLevel level) {
        return SecurityInstallations.get(level.getServer()).atDevice(devicePos(level)).orElse(null);
    }

    // client: what the renderer draws

    /** The entity the head follows, or null. */
    public @Nullable Entity renderTarget() {
        return level == null || targetId < 0 ? null : level.getEntity(targetId);
    }

    /** Where the head points on this client. */
    public TurretHead head() {
        return head;
    }

    /** Game time of the last shot seen by this client, or {@link Long#MIN_VALUE}. */
    public long lastShotAt() {
        return shotAt;
    }

    /** Where the last shot went, in world space. */
    public List<Vec3> lastShotPoints() {
        return shotPoints;
    }

    // --- writes ----------------------------------------------------------------------------------

    /** Stores settings already authorised by the payload handler. */
    public void setSettings(TurretSettings wanted) {
        this.settings = wanted == null ? TurretSettings.DEFAULT : wanted;
        dropTarget();
        setChanged();
    }

    /** Linking starts from the defaults, so nothing from a previous link carries over. */
    public void resetForLink() {
        cells.clear();
        setSettings(TurretSettings.DEFAULT);
    }

    /**
     * Remembers over which claimed ground this turret may shoot: where {@code player}, who has just linked or opened it
     * with permission, may act. Only the ground is kept, never the player.
     */
    public void adoptGround(ServerPlayer player, ServerLevel level) {
        int reach = (int) Math.ceil(kind().rangeFactor() * NeroSecurityConfig.turretMaxRange());
        cells.replace(TurretSight.cellsFor(player, level, worldPosition, reach));
        setChanged();
    }

    private void dropTarget() {
        targetId = -1;
        scanDue = true;
        syncRequested = true;
    }

    // --- ticking ---------------------------------------------------------------------------------

    @Override
    protected void serverTick(Level level, BlockPos pos, BlockState state) {
        if (this.sideConfig != null && InputOnlyEnergy.enforceInputOnly(this.sideConfig.config())) {
            setChanged();
        }
        if (!(level instanceof ServerLevel serverLevel) || !(state.getBlock() instanceof TurretBlock)) {
            return;
        }
        long now = level.getGameTime();
        Installation linked = installationNow(serverLevel);
        if (wear.tick(serverLevel, pos, linked)) {
            setChanged();
        }
        boolean running = linked != null && settings.enabled() && NeroSecurityConfig.isTurretsEnabled();
        TurretKind kind = kind();
        int shotCost = energyPerShot();
        if (running && !wear.health().broken()) {
            powered = energy.getAmount() >= shotCost + kind.standbyPerTick();
            if (energy.getAmount() > 0) {
                energy.consume((int) Math.min(kind.standbyPerTick(), energy.getAmount()));
            }
        } else {
            powered = false;
        }
        reportPower(serverLevel, linked, running && !wear.health().broken());
        boolean loaded = !kind.usesBolts() || boltCount() > 0;
        if (running && powered && loaded && !wear.health().broken()) {
            work(serverLevel, linked, now, shotCost);
        } else if (targetId >= 0) {
            dropTarget();
        }
        TurretState next = TurretState.of(running, wear.health().broken(), powered, loaded, targetId >= 0);
        if (next != turretState) {
            turretState = next;
            syncRequested = true;
        }
        if (state.getValue(TurretBlock.ACTIVE) != next.armed()) {
            level.setBlock(pos, state.setValue(TurretBlock.ACTIVE, next.armed()), Block.UPDATE_CLIENTS);
        }
        if (syncRequested) {
            syncRequested = false;
            BlockState current = getBlockState();
            level.sendBlockUpdated(pos, current, current, Block.UPDATE_CLIENTS);
        }
    }

    /** {@code POWER_LOST} once when a running turret runs dry, and again only after it had power. */
    private void reportPower(ServerLevel level, @Nullable Installation linked, boolean running) {
        if (powered) {
            powerLostReported = false;
        } else if (running && linked != null && !powerLostReported && turretState.armed()) {
            powerLostReported = true;
            publish(SecurityEventType.POWER_LOST, linked, level, null);
        }
    }

    private void work(ServerLevel level, Installation linked, long now, int shotCost) {
        double range = range();
        LivingEntity target = targetId >= 0 && level.getEntity(targetId) instanceof LivingEntity living ? living : null;
        if (target != null && !(inRange(target, range) && mayTarget(level, linked, target))) {
            target = null;
        }
        if (target == null && targetId >= 0) {
            dropTarget();
        }
        if (Math.floorMod(now + worldPosition.asLong(), (long) SCAN_TICKS) == 0L) {
            scanDue = true;
        }
        boolean shoot = now >= nextShotAt;
        // With a target, a search is needed only to shoot; without one, on the turret's own beat.
        if (!(target != null ? shoot : scanDue)
                || !ScanBudget.session().tryTake(now, NeroSecurityConfig.turretScansPerTick())) {
            return;
        }
        scanDue = false;
        List<LivingEntity> found = search(level, linked, range, kind().maxTargets(), target);
        LivingEntity first = found.isEmpty() ? null : found.get(0);
        int firstId = first == null ? -1 : first.getId();
        if (firstId != targetId) {
            boolean fresh = targetId < 0;
            targetId = firstId;
            syncRequested = true;
            if (first != null && fresh) {
                // The head needs a moment to come round before the first shot.
                nextShotAt = Math.max(nextShotAt, now + 5);
                engaged(level, linked, now);
                return;
            }
        }
        if (first != null && shoot) {
            fire(level, found, shotCost);
            nextShotAt = now + cooldown();
            lastEngagedAt = now;
        }
    }

    /** Announces a fight after a quiet spell: the sound, and the event an alarm can listen to. Never names a target. */
    private void engaged(ServerLevel level, Installation linked, long now) {
        if (lastEngagedAt != Long.MIN_VALUE && now >= lastEngagedAt && now - lastEngagedAt < ENGAGED_EVENT_COOLDOWN_TICKS) {
            return;
        }
        lastEngagedAt = now;
        SecuritySounds.TURRET_ALERT.play(level, worldPosition);
        publish(SecurityEventType.TURRET_ENGAGED, linked, level, null);
    }

    private boolean inRange(Entity entity, double range) {
        return aimPoint(entity).distanceToSqr(pivot()) <= range * range;
    }

    /** The middle of the target's body. */
    public static Vec3 aimPoint(Entity entity) {
        return entity.getBoundingBox().getCenter();
    }

    /** Up to {@code most} targets in sight, nearest first, with {@code current} in front while it is still in sight. */
    private List<LivingEntity> search(ServerLevel level, Installation linked, double range, int most,
            @Nullable LivingEntity current) {
        Vec3 pivot = pivot();
        List<LivingEntity> near = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class,
                new AABB(worldPosition).inflate(range), entity -> inRange(entity, range)));
        near.sort(Comparator.comparingDouble(entity -> entity == current ? -1.0D : aimPoint(entity).distanceToSqr(pivot)));
        List<LivingEntity> found = new ArrayList<>(most);
        for (LivingEntity entity : near) {
            if (found.size() >= most) {
                break;
            }
            if (mayTarget(level, linked, entity)
                    && TurretSight.clear(level, pivot, aimPoint(entity), entity, linked, cells)) {
                found.add(entity);
            }
        }
        return found;
    }

    /** Whether {@code entity} is a target at all ({@link TurretTargeting}); sight and range are asked apart. */
    public boolean mayTarget(ServerLevel level, Installation linked, LivingEntity entity) {
        if (entity.isInvulnerable() || entity.isRemoved()) {
            return false;
        }
        SensorPermission.Sensed sensed = SensorPermission.describe(entity);
        if (sensed.kind() == SensorPermission.Kind.IGNORED) {
            return false;
        }
        if (entity instanceof Player player) {
            if (!NeroSecurityConfig.isTurretsTargetPlayers() || player.isCreative()) {
                return false;
            }
            UUID id = player.getUUID();
            boolean lockdown = NeroSecurityConfig.isLockdownEnabled() && linked.lockdown().active();
            return TurretTargeting.mayTargetPlayer(true, VersionCompat.pvpAllowed(level), linked, lockdown,
                    hasAccess(level, linked, id), id);
        }
        TurretTargeting.Nature nature;
        if (SecurityTags.is(entity, SecurityTags.TURRET_NEVER)) {
            nature = TurretTargeting.Nature.SPARED;
        } else if (sensed.kind() == SensorPermission.Kind.OWNED) {
            nature = TurretTargeting.Nature.OWNED;
        } else if (SecurityTags.is(entity, SecurityTags.TURRET_NEUTRAL)) {
            nature = TurretTargeting.Nature.NEUTRAL;
        } else if (entity instanceof Enemy || SecurityTags.is(entity, SecurityTags.RAIDERS)) {
            nature = TurretTargeting.Nature.HOSTILE;
        } else {
            nature = TurretTargeting.Nature.PASSIVE;
        }
        boolean angry = entity instanceof Mob mob && (mob.isAggressive() || mob.getTarget() != null);
        return TurretTargeting.mayTargetMob(nature, angry, typeId(entity), settings);
    }

    private boolean hasAccess(ServerLevel level, Installation linked, UUID player) {
        AccessDecision decision = AccessResolver.OUTSIDE_LOCKDOWN.resolve(new AccessQuery(level.getServer(), player,
                linked, AccessAction.OPEN, devicePos(level)), AccessLevel.MEMBER);
        return decision.allowed();
    }

    public static String typeId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    private void fire(ServerLevel level, List<LivingEntity> targets, int shotCost) {
        TurretKind kind = kind();
        energy.consume(shotCost);
        if (kind.usesBolts()) {
            takeBolt();
        }
        for (LivingEntity target : targets) {
            switch (kind) {
                case BOLT -> hurt(level, target, NeroSecurityDamageTypes.TURRET_BOLT);
                case ARC -> hurt(level, target, NeroSecurityDamageTypes.TURRET_ARC);
                case SUPPRESSOR -> suppress(target);
            }
            lure(target);
        }
        (switch (kind) {
            case BOLT -> SecuritySounds.TURRET_BOLT;
            case ARC -> SecuritySounds.TURRET_ARC;
            case SUPPRESSOR -> SecuritySounds.TURRET_SUPPRESS;
        }).play(level, worldPosition);
        shots++;
        hit = targets.stream().mapToInt(Entity::getId).toArray();
        syncRequested = true;
        setChanged();
    }

    private void hurt(ServerLevel level, LivingEntity target, ResourceKey<DamageType> type) {
        float amount = damage();
        if (amount <= 0.0F) {
            return;
        }
        Vec3 from = pivot();
        level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).get(type)
                //? if >=1.21.2 {
                .ifPresent(holder -> target.hurtServer(level, new DamageSource(holder, from), amount));
                //?} else {
                /*.ifPresent(holder -> target.hurt(new DamageSource(holder, from), amount));
                *///?}
    }

    private void suppress(LivingEntity target) {
        int amplifier = TurretMath.slowAmplifier(modules.count(SecurityModule.STRENGTH));
        //? if >=1.21.5 {
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, TurretMath.SUPPRESS_TICKS, amplifier, false, true));
        //?} else {
        /*target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TurretMath.SUPPRESS_TICKS, amplifier, false,
                true));
        *///?}
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, TurretMath.SUPPRESS_TICKS, 0, false, false));
    }

    /** A raider with nobody to fight walks to the turret that shot it, where it wears the turret down. */
    private void lure(LivingEntity target) {
        if (target instanceof Mob mob && mob.isAlive() && mob.getTarget() == null
                && SecurityTags.is(mob, SecurityTags.RAIDERS) && NeroSecurityConfig.isRaidersWearDevices()) {
            mob.getNavigation().moveTo(worldPosition.getX() + 0.5D, worldPosition.getY(), worldPosition.getZ() + 0.5D, 1.0D);
        }
    }

    private void takeBolt() {
        for (int slot = 0; slot < BOLT_SLOTS; slot++) {
            if (!bolts.get(slot).isEmpty()) {
                bolts.get(slot).shrink(1);
                if (bolts.get(slot).isEmpty()) {
                    bolts.set(slot, ItemStack.EMPTY);
                }
                return;
            }
        }
    }

    private void publish(SecurityEventType type, Installation linked, ServerLevel level, @Nullable UUID actor) {
        RecordingNotice.noticeBeforeLogging(level.getServer(), actor, linked);
        SecurityEventBus.publish(SecurityEvent.of(type, linked.id(), devicePos(level), actor, System.currentTimeMillis()));
    }

    @Override
    public Result fieldRepair(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        Result result = wear.repair(level, pos, installationNow(level));
        if (result == Result.REPAIRED) {
            syncRequested = true;
            setChanged();
        }
        return result;
    }

    // --- bolts -----------------------------------------------------------------------------------

    @Override
    public int getContainerSize() {
        return BOLT_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        return bolts.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < BOLT_SLOTS ? bolts.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack taken = ContainerHelper.removeItem(bolts, slot, amount);
        if (!taken.isEmpty()) {
            setChanged();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(bolts, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < BOLT_SLOTS) {
            bolts.set(slot, stack);
            setChanged();
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return kind().usesBolts() && stack.is(TurretRegistrations.TURRET_BOLT.get());
    }

    @Override
    public boolean stillValid(Player player) {
        return !isRemoved() && player.distanceToSqr(Vec3.atCenterOf(worldPosition)) <= 64.0D;
    }

    @Override
    public void clearContent() {
        bolts.clear();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return kind().usesBolts() ? ALL_BOLT_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    /** Nobody drains a turret with a hopper. */
    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    // --- breaking --------------------------------------------------------------------------------

    /** Anyone may break a turret; a breaker the installation would not let in publishes {@code DEVICE_FORCED}. */
    public void onPlayerBreak(ServerPlayer player) {
        brokenByPlayer = true;
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Installation linked = installationNow(serverLevel);
        if (linked == null) {
            return;
        }
        AccessDecision decision = AccessResolver.DEFAULT.resolve(new AccessQuery(serverLevel.getServer(), player.getUUID(),
                linked, AccessAction.OPEN, devicePos(serverLevel)), AccessLevel.MEMBER);
        if (!decision.allowed()) {
            publish(SecurityEventType.DEVICE_FORCED, linked, serverLevel, player.getUUID());
        }
    }

    //? if >=1.21.5 {
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
    //?} else {
    /*// Before 1.21.5 there is no block-entity removal hook; the block's onRemove calls this instead.
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    *///?}
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        Containers.dropContents(serverLevel, pos, modules.items());
        Containers.dropContents(serverLevel, pos, bolts);
        bolts.clear();
        DevicePos at = DevicePos.of(serverLevel, pos);
        Installation linked = SecurityInstallations.get(serverLevel.getServer()).atDevice(at).orElse(null);
        if (linked == null) {
            return;
        }
        if (!brokenByPlayer) {
            publish(SecurityEventType.DEVICE_FORCED, linked, serverLevel, null);
        }
        InstallationService.unlinkByLoss(serverLevel.getServer(), linked, at);
    }

    // --- persistence -----------------------------------------------------------------------------

    //? if >=1.21.6 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    //?} else {
    /*@Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
    *///?}
        settings.save(output.child(KEY_SETTINGS));
        modules.save(output.child(KEY_MODULES));
        wear.save(output);
        ValueOutput stored = output.child(KEY_BOLTS);
        for (int slot = 0; slot < BOLT_SLOTS; slot++) {
            if (!bolts.get(slot).isEmpty()) {
                stored.putInt("Slot" + slot, bolts.get(slot).getCount());
            }
        }
        output.store(KEY_CELLS, Codec.LONG_STREAM, cells.keys());
    }

    //? if >=1.21.6 {
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
    //?} else {
    /*@Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
    *///?}
        if (this.sideConfig != null) {
            InputOnlyEnergy.enforceInputOnly(this.sideConfig.config());
        }
        this.settings = TurretSettings.load(input.childOrEmpty(KEY_SETTINGS));
        modules.load(input.childOrEmpty(KEY_MODULES));
        wear.load(input);
        ValueInput stored = input.childOrEmpty(KEY_BOLTS);
        for (int slot = 0; slot < BOLT_SLOTS; slot++) {
            int count = Math.max(0, Math.min(64, stored.getIntOr("Slot" + slot, 0)));
            bolts.set(slot, count == 0 ? ItemStack.EMPTY : new ItemStack(TurretRegistrations.TURRET_BOLT.get(), count));
        }
        cells.load(input.read(KEY_CELLS, Codec.LONG_STREAM).orElseGet(LongStream::empty));
        // Update-tag keys: on the client only, never written to the save.
        this.turretState = TurretState.byIndex(input.getIntOr(KEY_STATE, TurretState.OFF.ordinal()));
        this.targetId = input.getIntOr(KEY_TARGET, -1);
        noteShot(input.getIntOr(KEY_SHOTS, 0), split(input.getStringOr(KEY_HIT, "")));
        this.syncRequested = true;
    }

    /** Client: a new shot number means a shot to draw, at the places its targets stand now. */
    private void noteShot(int number, int[] ids) {
        if (level == null || !level.isClientSide()) {
            seenShots = level == null ? number : -1;
            return;
        }
        if (seenShots >= 0 && number != seenShots) {
            List<Vec3> points = new ArrayList<>(ids.length);
            for (int id : ids) {
                Entity entity = level.getEntity(id);
                if (entity != null) {
                    points.add(aimPoint(entity));
                }
            }
            shotPoints = List.copyOf(points);
            shotAt = level.getGameTime();
        }
        seenShots = number;
    }

    private static int[] split(String joined) {
        return joined.isEmpty() ? NO_IDS : Arrays.stream(joined.split(",")).mapToInt(Integer::parseInt).toArray();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Only what the renderer draws: the state, the entity the head follows and the last shot. */
    @Override
    //? if >=26.4 {
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
    //?} else {
    /*public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    *///?}
        CompoundTag tag = new CompoundTag();
        tag.putInt(KEY_STATE, turretState.ordinal());
        tag.putInt(KEY_TARGET, targetId);
        tag.putInt(KEY_SHOTS, shots);
        tag.putString(KEY_HIT, String.join(",", Arrays.stream(hit).mapToObj(Integer::toString).toList()));
        return tag;
    }

    // --- menu ------------------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new TurretMenu(containerId, inventory, this);
    }
}
