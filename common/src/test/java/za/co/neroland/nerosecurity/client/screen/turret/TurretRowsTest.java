package za.co.neroland.nerosecurity.client.screen.turret;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerosecurity.client.screen.turret.TurretRules.Rule;
import za.co.neroland.nerosecurity.turret.TurretSettings;

/** The turret screen's target list. */
class TurretRowsTest {

    @Test
    void rulesComeFirstAndNoTypeIsListedTwice() {
        TurretSettings settings = TurretSettings.DEFAULT.withNever("minecraft:creeper").withAlways("minecraft:cow");
        assertEquals(List.of("minecraft:cow", "minecraft:creeper", "minecraft:zombie"),
                TurretRules.rows(settings, List.of("minecraft:zombie", "minecraft:creeper")));
    }

    @Test
    void clicksStepThroughTheThreeRules() {
        TurretSettings settings = TurretSettings.DEFAULT;
        for (Rule rule : List.of(Rule.ALWAYS, Rule.NEVER, Rule.DEFAULT)) {
            settings = TurretRules.next(settings, "minecraft:zombie");
            assertEquals(rule, TurretRules.of(settings, "minecraft:zombie"));
        }
        assertEquals(TurretSettings.DEFAULT, settings);
    }

    @Test
    void thereIsAlwaysAPage() {
        assertEquals(1, TurretRules.pages(0, 5));
        assertEquals(1, TurretRules.pages(5, 5));
        assertEquals(2, TurretRules.pages(6, 5));
    }
}
