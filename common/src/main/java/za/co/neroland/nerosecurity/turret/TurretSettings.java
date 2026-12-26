package za.co.neroland.nerosecurity.turret;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

/**
 * A turret's own settings: switched on, and the two lists of entity type ids ("always shoot" and "never shoot"). Ids
 * only, never a player. A type is in at most one list; the "never" list wins. Immutable and bounded.
 */
public record TurretSettings(boolean enabled, List<String> always, List<String> never) {

    /** Most types in each list. */
    public static final int MAX_TYPES = 16;
    public static final int MAX_ID_CHARS = 128;

    public static final TurretSettings DEFAULT = new TurretSettings(true, List.of(), List.of());

    private static final String KEY_ENABLED = "Enabled";
    private static final String KEY_ALWAYS = "Always";
    private static final String KEY_NEVER = "Never";

    public TurretSettings {
        never = clean(never, List.of());
        always = clean(always, never);
    }

    private static List<String> clean(@Nullable Collection<String> ids, List<String> taken) {
        List<String> kept = new ArrayList<>();
        if (ids != null) {
            for (String id : ids) {
                if (kept.size() < MAX_TYPES && valid(id) && !kept.contains(id) && !taken.contains(id)) {
                    kept.add(id);
                }
            }
        }
        return List.copyOf(kept);
    }

    /** Whether {@code id} has the shape of a full entity type id ({@code namespace:path}). */
    public static boolean valid(@Nullable String id) {
        return id != null && id.length() <= MAX_ID_CHARS && id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }

    public TurretSettings withEnabled(boolean on) {
        return new TurretSettings(on, always, never);
    }

    /** Moves {@code id} to the "always shoot" list. */
    public TurretSettings withAlways(String id) {
        return new TurretSettings(enabled, plus(always, id), minus(never, id));
    }

    /** Moves {@code id} to the "never shoot" list. */
    public TurretSettings withNever(String id) {
        return new TurretSettings(enabled, minus(always, id), plus(never, id));
    }

    public TurretSettings without(String id) {
        return new TurretSettings(enabled, minus(always, id), minus(never, id));
    }

    private static List<String> plus(List<String> list, String id) {
        List<String> next = new ArrayList<>(list);
        next.add(id);
        return next;
    }

    private static List<String> minus(List<String> list, String id) {
        List<String> next = new ArrayList<>(list);
        next.remove(id);
        return next;
    }

    // --- persistence and wire ---------------------------------------------------------------------

    public void save(ValueOutput out) {
        out.putBoolean(KEY_ENABLED, enabled);
        out.putString(KEY_ALWAYS, String.join(" ", always));
        out.putString(KEY_NEVER, String.join(" ", never));
    }

    public static TurretSettings load(ValueInput in) {
        return new TurretSettings(in.getBooleanOr(KEY_ENABLED, true), split(in.getStringOr(KEY_ALWAYS, "")),
                split(in.getStringOr(KEY_NEVER, "")));
    }

    private static List<String> split(String joined) {
        return List.of(joined.split(" "));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(enabled);
        writeList(buf, always);
        writeList(buf, never);
    }

    public static TurretSettings read(FriendlyByteBuf buf) {
        return new TurretSettings(buf.readBoolean(), readList(buf), readList(buf));
    }

    private static void writeList(FriendlyByteBuf buf, List<String> ids) {
        buf.writeVarInt(ids.size());
        ids.forEach(id -> buf.writeUtf(id, MAX_ID_CHARS));
    }

    private static List<String> readList(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        if (size < 0 || size > MAX_TYPES) {
            throw new IllegalArgumentException("turret list too long");
        }
        List<String> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ids.add(buf.readUtf(MAX_ID_CHARS));
        }
        return ids;
    }
}
