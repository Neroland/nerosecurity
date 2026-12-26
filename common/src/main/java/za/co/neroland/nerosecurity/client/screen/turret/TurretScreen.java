package za.co.neroland.nerosecurity.client.screen.turret;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.client.GaugeMath;
import za.co.neroland.nerosecurity.client.GaugeTooltips;
import za.co.neroland.nerosecurity.client.SecurityColours;
import za.co.neroland.nerosecurity.client.screen.SecurityScreen;
import za.co.neroland.nerosecurity.client.widget.Gauge;
import za.co.neroland.nerosecurity.client.widget.SectionBox;
import za.co.neroland.nerosecurity.client.widget.SecurityButton;
import za.co.neroland.nerosecurity.client.widget.StatusDot;
import za.co.neroland.nerosecurity.client.widget.Toggle;
import za.co.neroland.nerosecurity.client.widget.WidgetColours;
import za.co.neroland.nerosecurity.client.widget.WidgetText;
import za.co.neroland.nerosecurity.menu.turret.TurretMenu;
import za.co.neroland.nerosecurity.menu.turret.TurretPayloads.TurretConfigure;
import za.co.neroland.nerosecurity.menu.turret.TurretPayloads.TurretSnapshot;
import za.co.neroland.nerosecurity.turret.TurretSettings;

/**
 * The settings of a turret: on or off, power, condition, what it is doing, its modules and bolts, and a rule for each
 * kind of creature. A creature's button steps through "default", "always" and "never".
 */
public class TurretScreen extends SecurityScreen<TurretMenu> {

    /** Kept low enough for the inventory to stay on a 240 px high window (a large GUI scale). */
    public static final int W = 320;
    public static final int H = 144;

    private static final int TOGGLE_Y = 30;
    private static final int POWER_Y = 50;
    private static final int HEALTH_Y = 64;
    private static final int STATE_Y = 80;
    private static final int NUMBERS_Y = 96;
    private static final int LINE = 11;
    private static final int LABEL_W = 48;
    private static final int LEFT_W = 144;
    private static final int LIST_X = 164;
    private static final int TARGETS_Y = 31;
    private static final int ROWS_Y = 44;
    private static final int ROW_H = 16;
    private static final int ROWS = 5;
    private static final int CELL_W = W - 8 - LIST_X;
    private static final int PAGE_W = 14;
    private static final int BOX_X0 = 200;
    private static final int BOX_X1 = 284;
    private static final int UPGRADES_Y = 154;
    private static final int BOLTS_Y = 198;
    private static final int BOX_H = 32;

    private final GaugeMath.RateWindow energyWindow = new GaugeMath.RateWindow();
    private Toggle enabled;
    private final List<SecurityButton> rules = new ArrayList<>();
    private SecurityButton previous;
    private SecurityButton next;
    private int page;

    public TurretScreen(TurretMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, W, H, true, ClientTurretState::version);
        setTitleLine(title);
        setSubtitle(Component.translatable("turret.nerosecurity.subtitle"));
    }

    private static @Nullable TurretSnapshot snapshot() {
        return ClientTurretState.current();
    }

    @Override
    protected void initWidgets() {
        int x = left();
        int y = top();
        enabled = addRenderableWidget(new Toggle(x + PAD, y + TOGGLE_Y,
                Component.translatable("turret.nerosecurity.enabled"), this::setEnabled));
        rules.clear();
        for (int i = 0; i < ROWS; i++) {
            int cell = i;
            rules.add(addRenderableWidget(SecurityButton.of(x + LIST_X, y + ROWS_Y + i * ROW_H, CELL_W, ROW_H - 2, Component.empty(), button -> cycle(cell))));
        }
        previous = addRenderableWidget(SecurityButton.of(x + W - PAD - 2 * PAGE_W - 2, y + TARGETS_Y - 3, PAGE_W, 12,
                Component.literal("<"), button -> turnPage(-1)));
        next = addRenderableWidget(SecurityButton.of(x + W - PAD - PAGE_W, y + TARGETS_Y - 3, PAGE_W, 12,
                Component.literal(">"), button -> turnPage(1)));
    }

    private static List<String> types(@Nullable TurretSnapshot snap) {
        return snap == null ? List.of() : TurretRules.rows(snap.settings(), snap.nearby());
    }

    private void turnPage(int by) {
        page = Math.floorMod(page + by, TurretRules.pages(types(snapshot()).size(), rules.size()));
        refreshWidgets();
    }

    @Override
    protected void refreshWidgets() {
        TurretSnapshot snap = snapshot();
        List<String> types = types(snap);
        int pages = TurretRules.pages(types.size(), rules.size());
        page = Math.min(page, pages - 1);
        show(previous, pages > 1);
        show(next, pages > 1);
        for (int i = 0; i < rules.size(); i++) {
            SecurityButton button = rules.get(i);
            int at = page * rules.size() + i;
            show(button, at < types.size());
            if (at < types.size() && snap != null) {
                TurretRules.Rule rule = TurretRules.of(snap.settings(), types.get(at));
                button.setMessage(Component.translatable("turret.nerosecurity.rule", TurretRules.name(types.get(at)),
                        Component.translatable(rule.key())));
                button.setSelected(rule != TurretRules.Rule.DEFAULT);
            }
        }
        Component why = snap == null ? Component.translatable("ui.nerosecurity.waiting")
                : snap.serverEnabled() ? null : Component.translatable("turret.nerosecurity.server_disabled");
        enabled.setChecked(snap == null || snap.settings().enabled());
        if (why != null) {
            enabled.disable(why);
            rules.forEach(button -> button.disable(why));
        } else {
            enabled.enable();
            rules.forEach(SecurityButton::enable);
        }
    }

    private static void show(SecurityButton button, boolean visible) {
        //? if >=26.4 {
        button.setVisible(visible);
        //?} else {
        /*button.visible = visible;
        *///?}
    }

    @Override
    protected void onSnapshot(boolean answeredIntent) {
        TurretSnapshot snap = snapshot();
        if (snap != null) {
            feedbackFromSnapshot(snap.ok(), snap.message(), answeredIntent);
        }
    }

    /** The snapshot is display-only and is dropped as soon as the screen closes. */
    @Override
    public void removed() {
        ClientTurretState.clear();
        super.removed();
    }

    // --- intents (the server re-validates and re-resolves every one) ----------------------------

    private void setEnabled(boolean on) {
        TurretSnapshot snap = snapshot();
        if (snap != null) {
            sendIntent(new TurretConfigure(snap.pos(), snap.settings().withEnabled(on)));
        }
    }

    private void cycle(int cell) {
        TurretSnapshot snap = snapshot();
        List<String> types = types(snap);
        int at = page * rules.size() + cell;
        if (snap == null || at >= types.size()) {
            return;
        }
        TurretSettings wanted = TurretRules.next(snap.settings(), types.get(at));
        if (wanted.equals(snap.settings())) {
            feedbackDeny(Component.translatable("turret.nerosecurity.list_full", TurretSettings.MAX_TYPES));
            return;
        }
        sendIntent(new TurretConfigure(snap.pos(), wanted));
    }

    // --- drawing --------------------------------------------------------------------------------

    @Override
    protected void extractPanel(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        long energy = menu.energy();
        long capacity = menu.capacity();
        g.text(font, Component.translatable("field.nerosecurity.power"), x + PAD, y + POWER_Y, WidgetColours.TEXT, false);
        Gauge.draw(g, font, x + PAD + LABEL_W, y + POWER_Y, LEFT_W - LABEL_W, capacity <= 0 ? 0f : energy / (float) capacity,
                energy < menu.shotCost() ? SecurityColours.WARN : SecurityColours.INK_CYAN,
                Component.literal(String.format(Locale.ROOT, "%,d / %,d", energy, capacity)));
        int health = menu.healthPercent();
        g.text(font, Component.translatable("device.nerosecurity.condition"), x + PAD, y + HEALTH_Y, WidgetColours.TEXT,
                false);
        Gauge.draw(g, font, x + PAD + LABEL_W, y + HEALTH_Y, LEFT_W - LABEL_W, health / 100f,
                health <= 0 ? SecurityColours.LOCK : (health <= 40 ? SecurityColours.WARN : SecurityColours.FIELD),
                Component.literal(String.format(Locale.ROOT, "%d %%", health)));
        energyWindow.sample(GaugeTooltips.gameTick(), energy);
        if (hovering(x + PAD, y + POWER_Y - 1, LEFT_W, 10)) {
            List<Component> lines = new ArrayList<>();
            GaugeTooltips.energy(lines, energy, capacity, energyWindow.perTick(), -1L, null);
            lines.add(Component.translatable("turret.nerosecurity.shot_cost", menu.shotCost()));
            explainLines(g, x + PAD, y + POWER_Y - 1, LEFT_W, 10, lines);
        }
        if (health < 100) {
            explain(g, x + PAD, y + HEALTH_Y - 1, LEFT_W, 10, Component.translatable("device.nerosecurity.condition.hint"));
        }

        Component state = Component.translatable(menu.linked() ? menu.state().key() : "device.nerosecurity.unlinked");
        StatusDot.drawGlyph(g, x + PAD, y + STATE_Y + 1, TurretRules.status(menu.state()));
        WidgetText.drawFitted(g, font, state, x + PAD + StatusDot.SIZE + 4, y + STATE_Y, LEFT_W - StatusDot.SIZE - 4,
                WidgetColours.TEXT);
        String range = TurretRules.number(menu.range());
        Component reach = menu.damage() > 0.0F
                ? Component.translatable("turret.nerosecurity.numbers", range, TurretRules.number(menu.damage()))
                : Component.translatable("turret.nerosecurity.numbers.no_damage", range);
        WidgetText.drawFitted(g, font, reach, x + PAD, y + NUMBERS_Y, LEFT_W, WidgetColours.TEXT);
        WidgetText.drawFitted(g, font, Component.translatable("turret.nerosecurity.rate",
                TurretRules.number(menu.cooldown() / 20.0F)), x + PAD, y + NUMBERS_Y + LINE, LEFT_W, WidgetColours.TEXT);

        SectionBox.draw(g, font, x + BOX_X0, y + UPGRADES_Y, x + BOX_X1, y + UPGRADES_Y + BOX_H,
                Component.translatable("field.nerosecurity.section.upgrades"));
        if (menu.kind().usesBolts()) {
            SectionBox.draw(g, font, x + BOX_X0, y + BOLTS_Y, x + BOX_X1, y + BOLTS_Y + BOX_H,
                    Component.translatable("turret.nerosecurity.section.bolts"));
        }

        TurretSnapshot snap = snapshot();
        int headingW = CELL_W - 2 * PAGE_W - 8;
        Component heading = Component.translatable(snap != null && snap.targetsPlayers()
                ? "turret.nerosecurity.targets.players" : "turret.nerosecurity.targets");
        WidgetText.drawFitted(g, font, heading, x + LIST_X, y + TARGETS_Y, headingW, WidgetColours.TEXT);
        explain(g, x + LIST_X, y + TARGETS_Y, headingW, 9, Component.translatable("turret.nerosecurity.targets.hint"));
        if (snap != null && types(snap).isEmpty()) {
            WidgetText.drawWrapped(g, font, Component.translatable("turret.nerosecurity.targets.none"), x + LIST_X,
                    y + ROWS_Y + 2, CELL_W, 10, WidgetColours.TEXT);
        }
    }
}
