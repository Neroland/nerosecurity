package za.co.neroland.nerosecurity.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.NeroSecurityCommon;

/** NeroSecurity's own tags that are not tied to one device family. */
public final class SecurityTags {

    /**
     * Entity types a security door lets through on its own (residents pass): never a player. Shipped empty; another
     * mod adds its residents (NeroColonies adds its Nerans). See {@code SecurityDoorBlockEntity}.
     */
    public static final TagKey<EntityType<?>> DOOR_RESIDENTS = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, "door_residents"));

    /**
     * The ecosystem's raiders (Neroland Core's {@code neroland:raiders}): they wear down turrets, field emitters and
     * fields, and every turret treats them as hostile.
     */
    public static final TagKey<EntityType<?>> RAIDERS = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath("neroland", "raiders"));

    /** Never a turret's target, whatever its lists say: villagers, golems, residents, companions, livestock. */
    public static final TagKey<EntityType<?>> TURRET_NEVER = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, "turret_never"));

    /** Hostile only when provoked: a turret's target only while angry (or on its "always shoot" list). */
    public static final TagKey<EntityType<?>> TURRET_NEUTRAL = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, "turret_neutral"));

    private SecurityTags() {
    }

    /** Whether {@code entity}'s type is in {@code tag}. */
    public static boolean is(@Nullable Entity entity, TagKey<EntityType<?>> tag) {
        return entity != null && BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType()).is(tag);
    }
}
