package za.co.neroland.nerosecurity.colony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Gatehouse NeroSecurity ships for NeroColonies under {@code data/nerosecurity/nerocolonies/blueprints/}: three
 * levels of a guard post with a gate passage through it. It is data only (NeroSecurity never depends on
 * NeroColonies), so this test checks the contract NeroColonies applies when it loads it: only {@code nerosecurity:},
 * {@code nerolandcore:} and {@code nerocolonies:} blocks (or air), only those namespaces as materials, at least one
 * material, never a Starter Works, {@code upgrade_to} only inside {@code nerosecurity}; plus what the generator
 * promises: the Guard trade and the {@code guard_post} role on every level, the Security Monitor and the Security
 * Door as the only NeroSecurity blocks (an unlinked monitor shows and records nothing; an unlinked door is public and
 * lets residents through on protected ground; blast doors, cameras, lasers, alarms, fields, chests, programmers and
 * the hub are never placed by a colony builder), one door per level as the south entrance with both halves and billed
 * once, more monitors per level, and a lower level's monitors and door on the same plot cells in the levels above. {@code tools/gen_colony_blueprints.py --check} is the fuller
 * structural check.
 */
class ColonyBlueprintsTest {

    private static final Set<String> ALLOWED = Set.of("nerosecurity", "nerolandcore", "nerocolonies");
    private static final Set<String> AIR = Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air");
    private static final List<String> LEVELS = List.of("gatehouse_1", "gatehouse_2", "gatehouse_3");
    private static final String MONITOR = "nerosecurity:security_monitor";
    private static final String DOOR = "nerosecurity:security_door";
    private static final Set<String> FITTINGS = Set.of(MONITOR, DOOR);
    /** Monitors per level (counted from the shipped files). */
    private static final int[] COUNTS = {1, 2, 4};

    private static Path resources() {
        Path dir = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        for (Path p = dir; p != null; p = p.getParent()) {
            Path candidate = p.resolve("common/src/main/resources");
            if (Files.isDirectory(candidate.resolve("data/nerosecurity"))) {
                return candidate;
            }
        }
        throw new IllegalStateException("resources not found above " + dir);
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Map<String, JsonObject> blueprints() throws IOException {
        Path folder = resources().resolve("data/nerosecurity/nerocolonies/blueprints");
        Map<String, JsonObject> out = new TreeMap<>();
        List<Path> files;
        try (Stream<Path> list = Files.list(folder)) {
            files = new ArrayList<>(list.filter(p -> p.toString().endsWith(".json")).toList());
        }
        for (Path file : files) {
            String name = file.getFileName().toString();
            out.put(name.substring(0, name.length() - 5), read(file));
        }
        return out;
    }

    private static String blockId(String state) {
        int bracket = state.indexOf('[');
        String id = (bracket < 0 ? state : state.substring(0, bracket)).trim();
        return id.contains(":") ? id : "minecraft:" + id;
    }

    private static String namespace(String id) {
        return id.substring(0, id.indexOf(':'));
    }

    private static int width(JsonObject blueprint) {
        return blueprint.getAsJsonArray("layers").get(0).getAsJsonArray().get(0).getAsString().length();
    }

    private static int depth(JsonObject blueprint) {
        return blueprint.getAsJsonArray("layers").get(0).getAsJsonArray().size();
    }

    /** Every placed cell as "x,y,z" to its full state. */
    private static Map<String, String> grid(JsonObject blueprint) {
        JsonObject palette = blueprint.getAsJsonObject("palette");
        JsonArray layers = blueprint.getAsJsonArray("layers");
        Map<String, String> out = new HashMap<>();
        for (int y = 0; y < layers.size(); y++) {
            JsonArray rows = layers.get(y).getAsJsonArray();
            for (int z = 0; z < rows.size(); z++) {
                String row = rows.get(z).getAsString();
                for (int x = 0; x < row.length(); x++) {
                    String key = String.valueOf(row.charAt(x));
                    if (palette.has(key)) {
                        out.put(x + "," + y + "," + z, palette.get(key).getAsString());
                    }
                }
            }
        }
        return out;
    }

    /** Every fitted cell as "state@x,y,z" in plot cells: centred on X, flush with the plot's south edge. */
    private static Set<String> fittedCells(JsonObject blueprint, int plotWidth, int plotDepth) {
        int x0 = (plotWidth - width(blueprint)) / 2;
        int z0 = plotDepth - depth(blueprint);
        Set<String> out = new HashSet<>();
        for (Map.Entry<String, String> cell : grid(blueprint).entrySet()) {
            if (FITTINGS.contains(blockId(cell.getValue()))) {
                String[] c = cell.getKey().split(",");
                out.add(cell.getValue() + "@" + (Integer.parseInt(c[0]) + x0) + "," + c[1] + ","
                        + (Integer.parseInt(c[2]) + z0));
            }
        }
        return out;
    }

    private static int count(JsonObject blueprint, Set<String> blocks) {
        int n = 0;
        for (String state : grid(blueprint).values()) {
            if (blocks.contains(blockId(state))) {
                n++;
            }
        }
        return n;
    }

    @Test
    @DisplayName("three Gatehouse levels, each keeping NeroColonies' mod-building rules and opening the Guard trade")
    void pure() throws IOException {
        Map<String, JsonObject> all = blueprints();
        assertEquals(new TreeSet<>(LEVELS), all.keySet());
        for (Map.Entry<String, JsonObject> entry : all.entrySet()) {
            String id = entry.getKey();
            JsonObject json = entry.getValue();
            String stage = json.get("stage").getAsString();
            assertTrue("settled".equals(stage) || "growing".equals(stage), id + " stage " + stage);
            assertEquals("defence", json.get("category").getAsString(), id + " category");
            JsonArray unlocks = json.getAsJsonArray("unlocks");
            assertEquals(1, unlocks.size(), id + " unlocks");
            assertEquals("nerocolonies:guard", unlocks.get(0).getAsString(), id + " unlocks");
            JsonArray roles = json.getAsJsonArray("roles");
            assertEquals(1, roles.size(), id + " roles");
            assertEquals("guard_post", roles.get(0).getAsString(), id + " roles");
            for (Map.Entry<String, JsonElement> palette : json.getAsJsonObject("palette").entrySet()) {
                assertEquals(1, palette.getKey().length(), id + " palette key " + palette.getKey());
                String block = blockId(palette.getValue().getAsString());
                assertTrue(AIR.contains(block) || ALLOWED.contains(namespace(block)), id + " places " + block);
                if ("nerosecurity".equals(namespace(block))) {
                    assertTrue(FITTINGS.contains(block), id + " places " + block
                            + ": only the Security Monitor and the Security Door are safe for a colony builder"
                            + " to place unowned");
                }
            }
            JsonArray materials = json.getAsJsonArray("materials");
            assertTrue(materials != null && materials.size() > 0, id + " lists no materials");
            for (JsonElement material : materials) {
                JsonObject m = material.getAsJsonObject();
                assertTrue(m.has("item") && !m.has("tag"), id + " material " + m);
                assertTrue(ALLOWED.contains(namespace(m.get("item").getAsString())), id + " material " + m);
                assertTrue(m.get("count").getAsInt() > 0, id + " material " + m);
            }
            int level = LEVELS.indexOf(id) + 1;
            assertEquals(level, json.get("level").getAsInt(), id + " level");
            if (level < LEVELS.size()) {
                assertEquals("nerosecurity:" + LEVELS.get(level), json.get("upgrade_to").getAsString(), id);
            } else {
                assertFalse(json.has("upgrade_to"), id + " is the top level");
            }
        }
        Path data = resources().resolve("data/nerosecurity/nerocolonies");
        for (String folder : List.of("tending", "crops", "export_sales", "wonders")) {
            assertFalse(Files.exists(data.resolve(folder)), "the Gatehouse ships no " + folder + " file");
        }
    }

    @Test
    @DisplayName("every level has a full floor, fits NeroColonies' default limits, never shrinks and has a name")
    void shapeAndNames() throws IOException {
        JsonObject lang = read(resources().resolve("assets/nerosecurity/lang/en_us.json"));
        Map<String, JsonObject> all = blueprints();
        int width = 0;
        int depth = 0;
        int bill = 0;
        for (String id : LEVELS) {
            JsonObject json = all.get(id);
            assertNotNull(json, id);
            String name = json.get("name").getAsString();
            assertEquals("blueprint.nerosecurity." + id, name);
            assertTrue(lang.has(name), "en_us has no " + name);
            JsonObject palette = json.getAsJsonObject("palette");
            JsonArray layers = json.getAsJsonArray("layers");
            assertTrue(layers.size() <= 40, id + " is " + layers.size() + " high");
            JsonArray floor = layers.get(0).getAsJsonArray();
            assertTrue(floor.size() <= 32, id + " is " + floor.size() + " deep");
            for (JsonElement row : floor) {
                String cells = row.getAsString();
                assertTrue(cells.length() <= 32, id + " is " + cells.length() + " wide");
                for (char c : cells.toCharArray()) {
                    String key = String.valueOf(c);
                    assertTrue(palette.has(key) && !AIR.contains(blockId(palette.get(key).getAsString())),
                            id + " has a hole in its floor");
                }
            }
            assertTrue(width(json) >= width && depth(json) >= depth, id + " shrinks");
            width = width(json);
            depth = depth(json);
            int total = 0;
            for (JsonElement material : json.getAsJsonArray("materials")) {
                total += material.getAsJsonObject().get("count").getAsInt();
            }
            assertTrue(total > bill, id + "'s bill does not rise");
            bill = total;
        }
    }

    @Test
    @DisplayName("each level adds monitors and keeps the monitors and the door below in place")
    void fittingsGrowAndStay() throws IOException {
        Map<String, JsonObject> all = blueprints();
        JsonObject top = all.get(LEVELS.get(LEVELS.size() - 1));
        int plotWidth = width(top);
        int plotDepth = depth(top);
        for (int i = 0; i < LEVELS.size(); i++) {
            JsonObject level = all.get(LEVELS.get(i));
            String id = LEVELS.get(i);
            assertEquals(COUNTS[i], count(level, Set.of(MONITOR)), id + " monitors");
            for (int j = i + 1; j < LEVELS.size(); j++) {
                Set<String> lower = fittedCells(level, plotWidth, plotDepth);
                Set<String> upper = fittedCells(all.get(LEVELS.get(j)), plotWidth, plotDepth);
                assertTrue(upper.containsAll(lower), id + "'s fittings move in " + LEVELS.get(j));
            }
        }
    }

    private static int billed(JsonObject blueprint, String item) {
        int n = 0;
        for (JsonElement material : blueprint.getAsJsonArray("materials")) {
            JsonObject m = material.getAsJsonObject();
            if (item.equals(m.get("item").getAsString())) {
                n += m.get("count").getAsInt();
            }
        }
        return n;
    }

    @Test
    @DisplayName("one Security Door per level, the south entrance, both halves placed, billed once")
    void doorIsTheEntrance() throws IOException {
        Map<String, JsonObject> all = blueprints();
        for (int i = 0; i < LEVELS.size(); i++) {
            String id = LEVELS.get(i);
            JsonObject json = all.get(id);
            Map<String, String> cells = grid(json);
            List<String> controllers = new ArrayList<>();
            for (Map.Entry<String, String> cell : cells.entrySet()) {
                String state = cell.getValue();
                if (!DOOR.equals(blockId(state))) {
                    continue;
                }
                String[] c = cell.getKey().split(",");
                int x = Integer.parseInt(c[0]);
                int y = Integer.parseInt(c[1]);
                int z = Integer.parseInt(c[2]);
                if (state.contains("part=lower")) {
                    controllers.add(cell.getKey());
                    assertEquals(state.replace("part=lower", "part=upper"), cells.get(x + "," + (y + 1) + "," + z),
                            id + ": the door controller at " + cell.getKey() + " has no upper half above it");
                } else {
                    assertTrue(state.contains("part=upper"), id + ": a door names no part: " + state);
                    assertEquals(state.replace("part=upper", "part=lower"), cells.get(x + "," + (y - 1) + "," + z),
                            id + ": the door upper half at " + cell.getKey() + " has no controller below it");
                }
                assertTrue(state.contains("open=false"), id + ": the door is placed shut");
            }
            assertEquals(1, controllers.size(), id + " doors");
            String[] at = controllers.get(0).split(",");
            assertEquals(1, Integer.parseInt(at[1]), id + ": the door stands on the floor");
            assertEquals(depth(json) - 1, Integer.parseInt(at[2]), id + ": the door is in the south wall");
            assertEquals(i == 0 ? 1 : 0, billed(json, DOOR), id + ": the door is billed once, on level I");
        }
    }
}
