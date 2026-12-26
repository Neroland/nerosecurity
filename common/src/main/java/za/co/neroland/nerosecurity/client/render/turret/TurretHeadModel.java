package za.co.neroland.nerosecurity.client.render.turret;

import java.util.List;

import za.co.neroland.nerosecurity.turret.TurretKind;

/**
 * The boxes of each turret's head, in pixels from the point it turns on, looking along +z.
 * Written by {@code tools/gen_turret_models.py}: edit the Python, never this file.
 */
final class TurretHeadModel {

    /** One box: its texture, corners, and whether it slides back with a shot. */
    record Part(String texture, float x0, float y0, float z0, float x1, float y1, float z1, boolean moves) {
    }

    private static final List<Part> BOLT = List.of(
            new Part("bolt_turret_body", -3.0F, -2.5F, -4.0F, 3.0F, 2.5F, 3.0F, false),
            new Part("bolt_turret_drum", -2.0F, 2.5F, -3.5F, 2.0F, 5.0F, 1.0F, false),
            new Part("bolt_turret_body", -4.5F, -3.5F, -1.5F, -3.0F, 1.5F, 1.5F, false),
            new Part("bolt_turret_body", 3.0F, -3.5F, -1.5F, 4.5F, 1.5F, 1.5F, false),
            new Part("bolt_turret_barrel", -2.25F, -1.0F, 3.0F, -0.5F, 0.75F, 8.0F, true),
            new Part("bolt_turret_barrel", 0.5F, -1.0F, 3.0F, 2.25F, 0.75F, 8.0F, true),
            new Part("bolt_turret_drum", -2.75F, -1.5F, 5.0F, 2.75F, 1.25F, 6.0F, true));
    private static final Part BOLT_LIGHT = new Part("security_led", -1.5F, 1.25F, 3.0F, 1.5F, 2.25F, 3.5F, false);

    private static final List<Part> ARC = List.of(
            new Part("arc_turret_body", -2.0F, -2.0F, -4.0F, 2.0F, 2.0F, 3.0F, false),
            new Part("arc_turret_coil", -3.5F, -3.5F, -3.0F, 3.5F, 3.5F, -2.0F, false),
            new Part("arc_turret_coil", -3.5F, -3.5F, -0.5F, 3.5F, 3.5F, 0.5F, false),
            new Part("arc_turret_coil", -3.0F, -3.0F, 2.0F, 3.0F, 3.0F, 3.0F, false),
            new Part("arc_turret_body", -3.0F, -0.5F, 3.0F, -2.0F, 0.5F, 6.5F, true),
            new Part("arc_turret_body", 2.0F, -0.5F, 3.0F, 3.0F, 0.5F, 6.5F, true),
            new Part("arc_turret_body", -0.5F, 2.0F, 3.0F, 0.5F, 3.0F, 6.5F, true),
            new Part("arc_turret_body", -0.5F, -3.0F, 3.0F, 0.5F, -2.0F, 6.5F, true));
    private static final Part ARC_LIGHT = new Part("security_led", -1.0F, -1.0F, 3.0F, 1.0F, 1.0F, 5.0F, false);

    private static final List<Part> SUPPRESSOR = List.of(
            new Part("suppressor_body", -2.5F, -2.5F, -4.0F, 2.5F, 2.5F, -0.5F, false),
            new Part("suppressor_dish", -5.0F, -4.0F, -0.5F, 5.0F, 4.0F, 0.5F, false),
            new Part("suppressor_body", -6.0F, -4.0F, 0.0F, -5.0F, 4.0F, 2.0F, false),
            new Part("suppressor_body", 5.0F, -4.0F, 0.0F, 6.0F, 4.0F, 2.0F, false),
            new Part("suppressor_body", -5.0F, 4.0F, 0.0F, 5.0F, 5.0F, 2.0F, false),
            new Part("suppressor_body", -5.0F, -5.0F, 0.0F, 5.0F, -4.0F, 2.0F, false),
            new Part("suppressor_body", -0.75F, -0.75F, 0.5F, 0.75F, 0.75F, 4.0F, true));
    private static final Part SUPPRESSOR_LIGHT = new Part("security_led", -1.25F, -1.25F, 4.0F, 1.25F, 1.25F, 5.0F, false);

    private TurretHeadModel() {
    }

    static List<Part> parts(TurretKind kind) {
        return switch (kind) {
            case BOLT -> BOLT;
            case ARC -> ARC;
            case SUPPRESSOR -> SUPPRESSOR;
        };
    }

    /** The box that glows in the colour of what the turret is doing. */
    static Part light(TurretKind kind) {
        return switch (kind) {
            case BOLT -> BOLT_LIGHT;
            case ARC -> ARC_LIGHT;
            case SUPPRESSOR -> SUPPRESSOR_LIGHT;
        };
    }
}
