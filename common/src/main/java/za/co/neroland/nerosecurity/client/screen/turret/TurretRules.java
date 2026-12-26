package za.co.neroland.nerosecurity.client.screen.turret;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import za.co.neroland.nerosecurity.client.widget.Status;
import za.co.neroland.nerosecurity.turret.TurretSettings;
import za.co.neroland.nerosecurity.turret.TurretState;

/** The turret screen's target list: which rows it shows, what each says, and what a click asks for. */
public final class TurretRules {

    /** A creature type's rule, in the order a click steps through. */
    public enum Rule {
        DEFAULT, ALWAYS, NEVER;

        public String key() {
            return "turret.nerosecurity.rule." + name().toLowerCase(Locale.ROOT);
        }
    }

    private TurretRules() {
    }

    /** Types with a rule first, then the rest of what is near. */
    public static List<String> rows(TurretSettings settings, List<String> nearby) {
        Set<String> rows = new LinkedHashSet<>(settings.always());
        rows.addAll(settings.never());
        rows.addAll(nearby);
        return new ArrayList<>(rows);
    }

    public static Rule of(TurretSettings settings, String type) {
        return settings.always().contains(type) ? Rule.ALWAYS
                : settings.never().contains(type) ? Rule.NEVER : Rule.DEFAULT;
    }

    /** The settings after one click on {@code type}; unchanged when the list it should join is full. */
    public static TurretSettings next(TurretSettings settings, String type) {
        return switch (of(settings, type)) {
            case DEFAULT -> settings.withAlways(type);
            case ALWAYS -> settings.withNever(type);
            case NEVER -> settings.without(type);
        };
    }

    public static int pages(int rows, int perPage) {
        return Math.max(1, (rows + perPage - 1) / perPage);
    }

    public static Status status(TurretState state) {
        return switch (state) {
            case OFF -> Status.OFF;
            case BROKEN -> Status.BAD;
            case NO_POWER, NO_BOLTS -> Status.WARN;
            case WATCHING, ENGAGING -> Status.OK;
        };
    }

    /** The creature's own name, or its id when this client does not know it. */
    public static Component name(String type) {
        Identifier id = Identifier.tryParse(type);
        return id == null ? Component.literal(type)
                : BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(EntityType::getDescription)
                        .orElseGet(() -> Component.literal(type));
    }

    /** A number without a needless decimal: "15", "4.5". */
    static String number(float value) {
        int tenths = Math.round(value * 10.0F);
        return tenths % 10 == 0 ? Integer.toString(tenths / 10) : String.format(Locale.ROOT, "%.1f", tenths / 10.0F);
    }
}
