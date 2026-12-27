package za.co.neroland.nerosecurity.turret;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/** The shipped entity tags: another mod's creature is always an optional entry, or the whole tag fails without it. */
class TurretTagsTest {

    private static Set<String> ids(String tag) throws IOException {
        Set<String> ids = new HashSet<>();
        try (InputStream in = open(tag)) {
            assertTrue(in != null, tag);
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            assertFalse(root.get("replace").getAsBoolean(), tag);
            for (JsonElement entry : root.getAsJsonArray("values")) {
                boolean optional = entry.isJsonObject() && !entry.getAsJsonObject().get("required").getAsBoolean();
                String id = entry.isJsonObject() ? entry.getAsJsonObject().get("id").getAsString() : entry.getAsString();
                assertTrue(optional || id.startsWith("minecraft:"), id + " must be optional");
                assertTrue(ids.add(id), id + " is listed twice");
            }
        }
        return ids;
    }

    /** The folder is {@code entity_types} below Minecraft 1.21; the build renames it. */
    private static InputStream open(String tag) {
        InputStream in = TurretTagsTest.class.getResourceAsStream("/data/nerosecurity/tags/entity_type/" + tag + ".json");
        return in != null ? in
                : TurretTagsTest.class.getResourceAsStream("/data/nerosecurity/tags/entity_types/" + tag + ".json");
    }

    @Test
    void peopleAndLivestockAreSpared() throws IOException {
        assertTrue(ids("turret_never").containsAll(Set.of("minecraft:villager", "minecraft:iron_golem", "minecraft:cow",
                "minecraft:wolf", "nerocolonies:colonist")));
    }

    @Test
    void noCreatureIsBothSparedAndNeutral() throws IOException {
        Set<String> both = ids("turret_never");
        both.retainAll(ids("turret_neutral"));
        assertTrue(both.isEmpty(), both.toString());
    }
}
