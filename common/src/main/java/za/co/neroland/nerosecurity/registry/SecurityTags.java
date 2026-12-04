package za.co.neroland.nerosecurity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import za.co.neroland.nerosecurity.NeroSecurityCommon;

/** NeroSecurity's own tags that are not tied to one device family. */
public final class SecurityTags {

    /**
     * Entity types a security door lets through on its own (residents pass): never a player. Shipped empty; another
     * mod adds its residents (NeroColonies adds its Nerans). See {@code SecurityDoorBlockEntity}.
     */
    public static final TagKey<EntityType<?>> DOOR_RESIDENTS = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, "door_residents"));

    private SecurityTags() {
    }
}
