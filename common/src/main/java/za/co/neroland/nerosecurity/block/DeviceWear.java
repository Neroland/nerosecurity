package za.co.neroland.nerosecurity.block;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.repair.FieldRepairable;

import za.co.neroland.nerosecurity.config.NeroSecurityConfig;
import za.co.neroland.nerosecurity.event.SecurityEvent;
import za.co.neroland.nerosecurity.event.SecurityEventBus;
import za.co.neroland.nerosecurity.event.SecurityEventType;
import za.co.neroland.nerosecurity.installation.DevicePos;
import za.co.neroland.nerosecurity.installation.Installation;
import za.co.neroland.nerosecurity.registry.SecurityTags;
import za.co.neroland.nerosecurity.sensor.SensorPermission;
import za.co.neroland.nerosecurity.sound.SecuritySounds;
import za.co.neroland.nerosecurity.turret.DeviceHealth;

/**
 * Raiders wearing a device down, and its repair: shared by the turrets and the force field emitter. Once a second the
 * raiders next to the device cost it health, and so does every projectile of theirs that hits it. A device nobody
 * linked is not worn. At 0 it is broken: its owner stops it, nothing is lost, and a Field Repair Kit brings it back.
 * Events never name anyone.
 */
public final class DeviceWear {

    public static final int INTERVAL_TICKS = 20;
    /** How close to the block a raider wears it down, in blocks. */
    public static final double REACH = 1.5D;

    private static final String KEY_HEALTH = "Health";

    private final DeviceHealth health;

    public DeviceWear(int maxHealth) {
        this.health = new DeviceHealth(maxHealth);
    }

    public DeviceHealth health() {
        return health;
    }

    /** Whether the once-a-second pass of the device at {@code pos} falls on this tick (staggered by position). */
    public static boolean due(long now, BlockPos pos) {
        return Math.floorMod(now + pos.asLong(), (long) INTERVAL_TICKS) == 0L;
    }

    /** Raiders inside {@code box} that nobody owns; loaded entities only. */
    public static List<Entity> raiders(ServerLevel level, AABB box) {
        return level.getEntities((Entity) null, box, entity -> SecurityTags.is(entity, SecurityTags.RAIDERS)
                && SensorPermission.describe(entity).kind() != SensorPermission.Kind.IGNORED
                && SensorPermission.describe(entity).subject() == null);
    }

    /** Runs every tick; true when the health changed and must be saved. */
    public boolean tick(ServerLevel level, BlockPos pos, @Nullable Installation linked) {
        if (health.broken()) {
            if (Math.floorMod(level.getGameTime() + pos.asLong(), 10L) == 0L) {
                level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D, 2,
                        0.2D, 0.15D, 0.2D, 0.01D);
            }
            return false;
        }
        if (linked == null || !due(level.getGameTime(), pos) || !NeroSecurityConfig.isRaidersWearDevices()) {
            return false;
        }
        int near = raiders(level, new AABB(pos).inflate(REACH)).size();
        return near > 0 && take(level, pos, linked, DeviceHealth.meleeWear(near));
    }

    /** A projectile hit the device; true when it was a raider's and cost health. */
    public boolean projectile(ServerLevel level, BlockPos pos, @Nullable Installation linked, Projectile projectile) {
        Entity owner = projectile.getOwner();
        return linked != null && !health.broken() && NeroSecurityConfig.isRaidersWearDevices() && SecurityTags.is(owner, SecurityTags.RAIDERS)
                && take(level, pos, linked, DeviceHealth.PROJECTILE_WEAR);
    }

    private boolean take(ServerLevel level, BlockPos pos, Installation linked, int amount) {
        boolean broke = health.wear(amount);
        level.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 4, 0.35D,
                0.3D, 0.35D, 0.05D);
        if (broke) {
            SecuritySounds.DEVICE_WORN_OUT.play(level, pos);
            publish(SecurityEventType.DEVICE_WORN_OUT, level, pos, linked);
        }
        return true;
    }

    /** One Field Repair Kit. Core has already checked that the player may act here. */
    public FieldRepairable.Result repair(ServerLevel level, BlockPos pos, @Nullable Installation linked) {
        boolean wasBroken = health.broken();
        if (!health.repair()) {
            return FieldRepairable.Result.NOT_NEEDED;
        }
        if (wasBroken && linked != null) {
            publish(SecurityEventType.DEVICE_REPAIRED, level, pos, linked);
        }
        return FieldRepairable.Result.REPAIRED;
    }

    private static void publish(SecurityEventType type, ServerLevel level, BlockPos pos, Installation linked) {
        SecurityEventBus.publish(SecurityEvent.of(type, linked.id(), DevicePos.of(level, pos), null,
                System.currentTimeMillis()));
    }

    public void save(ValueOutput out) {
        if (health.damaged()) {
            out.putInt(KEY_HEALTH, health.value());
        }
    }

    public void load(ValueInput in) {
        health.set(in.getIntOr(KEY_HEALTH, health.max()));
    }
}
