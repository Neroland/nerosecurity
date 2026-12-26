package za.co.neroland.nerosecurity.client.render.turret;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerosecurity.block.turret.TurretBlockEntity;
import za.co.neroland.nerosecurity.client.BerStats;
import za.co.neroland.nerosecurity.client.SecurityColours;
import za.co.neroland.nerosecurity.client.SecurityGeometry;
import za.co.neroland.nerosecurity.client.anim.Blink;
import za.co.neroland.nerosecurity.client.anim.ClientAnim;
import za.co.neroland.nerosecurity.client.render.turret.TurretHeadModel.Part;
import za.co.neroland.nerosecurity.turret.TurretAim;
import za.co.neroland.nerosecurity.turret.TurretKind;
import za.co.neroland.nerosecurity.turret.TurretState;

/**
 * A turret's head, its light and its last shot. The head turns towards the synced target, sweeps while it has none and
 * hangs when the turret is off or out of order. The base is the block model.
 *
 * <p>Extract reads the turret's synced fields and looks up one entity by its synced id (the one the head follows).
 *
 * <p>Culling: the block plus one block all round (a shot adds the way to what it hit), view distance
 * {@value #VIEW_DISTANCE}. No off-screen rendering.
 */
public class TurretRenderer implements BlockEntityRenderer<TurretBlockEntity, TurretRenderState> {

    public static final int VIEW_DISTANCE = 64;
    private static final int ARC_KINKS = 6;
    private static final Identifier WHITE_TEX = SecurityGeometry.blockTexture("security_led");
    /** Corner order of a box's faces; a corner is {@code x * 4 + y * 2 + z}. */
    private static final int[][] FACES = {
        {2, 3, 7, 6}, {0, 4, 5, 1}, {6, 4, 0, 2}, {3, 1, 5, 7}, {2, 0, 1, 3}, {7, 5, 4, 6},
    };

    @Override
    public TurretRenderState createRenderState() {
        return new TurretRenderState();
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    /** NeoForge frustum hook (IBlockEntityRendererExtension); inert on Fabric/Forge, so no {@code @Override}. */
    public AABB getRenderBoundingBox(TurretBlockEntity be) {
        AABB box = new AABB(be.getBlockPos()).inflate(1.0D);
        if (be.getLevel() != null && since(be, be.getLevel().getGameTime(), 0.0F) >= 0.0F) {
            for (Vec3 point : be.lastShotPoints()) {
                box = box.minmax(new AABB(point, point));
            }
        }
        return box;
    }

    @Override
    public boolean shouldRender(TurretBlockEntity be, Vec3 cameraPos) {
        if (new AABB(be.getBlockPos()).inflate(getViewDistance()).contains(cameraPos)) {
            return true;
        }
        BerStats.culled();
        return false;
    }

    /** Ticks since the last shot while it still shows; negative once it is over. */
    private static float since(TurretBlockEntity be, long now, float partialTick) {
        long at = be.lastShotAt();
        if (at == Long.MIN_VALUE || now < at || now - at > 20L) {
            return -1.0F;
        }
        return now - at + partialTick;
    }

    @Override
    public void extractRenderState(TurretBlockEntity be, TurretRenderState s, float partialTick, Vec3 cameraPos,
            ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, s, partialTick, cameraPos, breakProgress);
        s.valid = be.getLevel() != null;
        if (!s.valid) {
            BerStats.culled();
            return;
        }
        long now = be.getLevel().getGameTime();
        BerStats.frame(now, partialTick);
        long t0 = BerStats.start();
        boolean animate = ClientAnim.animationsEnabled();
        TurretState state = be.turretState();
        BlockPos pos = be.getBlockPos();
        Vec3 pivot = be.pivot();
        s.kind = be.kind();
        s.pivotX = (float) (pivot.x - pos.getX());
        s.pivotY = (float) (pivot.y - pos.getY());
        s.pivotZ = (float) (pivot.z - pos.getZ());

        float rest = be.facing().getAxis().isHorizontal() ? be.facing().toYRot() : 0.0F;
        float yaw = rest;
        float pitch = TurretPose.restPitch(state);
        Entity target = state == TurretState.ENGAGING ? be.renderTarget() : null;
        if (target != null) {
            Vec3 way = target.getPosition(partialTick).add(0.0D, target.getBbHeight() * 0.6D, 0.0D).subtract(pivot);
            yaw = TurretAim.yaw(way.x, way.z);
            pitch = TurretAim.pitch(way.x, way.y, way.z);
        } else if (animate && TurretPose.sweeps(state)) {
            yaw = TurretAim.sweep(rest, now % 160L + partialTick + Math.floorMod(pos.asLong(), 160L));
        }
        be.head().turnTo(yaw, pitch, now + (double) partialTick, animate);
        s.yaw = be.head().yaw();
        s.pitch = be.head().pitch();
        s.light = TurretPose.colour(state);
        s.lit = TurretPose.lit(state, Blink.warning(now), animate);

        float since = since(be, now, partialTick);
        s.recoil = animate ? TurretPose.recoil(since) : 0.0F;
        s.shot = TurretPose.shot(s.kind, since);
        s.shotPoints = List.of();
        if (s.shot > 0.0F) {
            s.shotSeed = (int) (animate ? now / 2L : be.lastShotAt()) + pos.hashCode();
            List<float[]> points = new ArrayList<>(be.lastShotPoints().size());
            for (Vec3 point : be.lastShotPoints()) {
                points.add(new float[] {(float) (point.x - pos.getX()), (float) (point.y - pos.getY()),
                    (float) (point.z - pos.getZ())});
            }
            s.shotPoints = points;
        }
        BerStats.stop(t0);
    }

    @Override
    public void submit(TurretRenderState s, PoseStack poseStack, SubmitNodeCollector collector,
            CameraRenderState cameraState) {
        if (!s.valid) {
            return;
        }
        long t0 = BerStats.start();
        BerStats.submitted();
        // The pipeline may draw after the state is reused, so everything the draw needs is copied first.
        final Head head = new Head(s.pivotX, s.pivotY, s.pivotZ, s.yaw, s.pitch, s.recoil);
        final int light = s.lightCoords;
        List<Part> parts = TurretHeadModel.parts(s.kind);
        int vertices = parts.size() * SecurityGeometry.BOX_VERTICES;
        for (Part part : parts) {
            collector.order(1).submitCustomGeometry(poseStack,
                    SecurityGeometry.cutout(SecurityGeometry.blockTexture(part.texture())),
                    (pose, c) -> box(c, pose, head, part, 0xFFFFFFFF, light));
        }
        final Part lamp = TurretHeadModel.light(s.kind);
        final int colour = SecurityColours.argb(s.lit ? s.light : SecurityColours.OFF, 255);
        final int lampLight = s.lit ? SecurityColours.FULL_BRIGHT : light;
        final TurretKind kind = s.kind;
        final float shot = s.shot;
        final int seed = s.shotSeed;
        final List<float[]> points = s.shotPoints;
        collector.order(1).submitCustomGeometry(poseStack, SecurityGeometry.emissive(WHITE_TEX), (pose, c) -> {
            box(c, pose, head, lamp, colour, lampLight);
            float[] muzzle = head.place(0.0F, 0.0F, lamp.z1());
            for (int i = 0; i < points.size(); i++) {
                shot(c, pose, kind, muzzle, points.get(i), shot, seed + 31 * i);
            }
        });
        vertices += SecurityGeometry.BOX_VERTICES + points.size() * 2 * SecurityGeometry.FACE_VERTICES
                * (kind == TurretKind.ARC ? ARC_KINKS : kind == TurretKind.SUPPRESSOR ? 2 : 1);
        BerStats.vertices(vertices);
        BerStats.stop(t0);
    }

    /** Where the head stands, copied out of the render state. */
    private record Head(float x, float y, float z, float yaw, float pitch, float recoil) {

        /** A head pixel to block units: tilted, turned, then moved onto the pivot. */
        float[] place(float px, float py, float pz) {
            float[] r = SecurityGeometry.rotate(px, py, pz, pitch, -yaw, 0.0F);
            return new float[] {x + r[0] * SecurityGeometry.PX, y + r[1] * SecurityGeometry.PX,
                z + r[2] * SecurityGeometry.PX};
        }
    }

    private static void box(VertexConsumer c, PoseStack.Pose pose, Head head, Part part, int argb, int light) {
        float back = part.moves() ? head.recoil() : 0.0F;
        float[][] corners = new float[8][];
        for (int i = 0; i < 8; i++) {
            corners[i] = head.place((i & 4) == 0 ? part.x0() : part.x1(),
                    (i & 2) == 0 ? part.y0() : part.y1(),
                    ((i & 1) == 0 ? part.z0() : part.z1()) - back);
        }
        for (int[] f : FACES) {
            float[] a = corners[f[0]];
            float[] b = corners[f[1]];
            float[] d = corners[f[2]];
            float[] e = corners[f[3]];
            SecurityGeometry.quad(c, pose, a[0], a[1], a[2], b[0], b[1], b[2], d[0], d[1], d[2], e[0], e[1], e[2],
                    0.0F, 0.0F, 1.0F, 1.0F, argb, light);
        }
    }

    private static void shot(VertexConsumer c, PoseStack.Pose pose, TurretKind kind, float[] from, float[] to,
            float strength, int seed) {
        int bright = SecurityColours.FULL_BRIGHT;
        switch (kind) {
            case BOLT -> {
                // A short streak running the way of the bolt.
                float front = Math.min(1.0F, 1.3F - strength);
                float back = Math.max(0.0F, front - 0.35F);
                line(c, pose, mix(from, to, back), mix(from, to, front), 0.035F,
                        SecurityColours.argb(SecurityColours.HAZ_Y, 0.9F), bright);
            }
            case ARC -> {
                float[] last = from;
                for (int i = 1; i <= ARC_KINKS; i++) {
                    float[] next = mix(from, to, i / (float) ARC_KINKS);
                    if (i < ARC_KINKS) {
                        for (int axis = 0; axis < 3; axis++) {
                            next[axis] += 0.22F * TurretPose.jitter(seed, i * 3 + axis);
                        }
                    }
                    line(c, pose, last, next, 0.03F, SecurityColours.argb(SecurityColours.INK_CYAN, 0.35F + 0.65F * strength),
                            bright);
                    last = next;
                }
            }
            case SUPPRESSOR -> {
                line(c, pose, from, to, 0.05F, SecurityColours.argb(SecurityColours.ENC, 0.7F * strength), bright);
                line(c, pose, from, to, 0.06F + 0.12F * (1.0F - strength),
                        SecurityColours.argb(SecurityColours.ENC, 0.25F * strength), bright);
            }
        }
    }

    private static void line(VertexConsumer c, PoseStack.Pose pose, float[] a, float[] b, float half, int argb, int light) {
        SecurityGeometry.quadBetween(c, pose, a[0], a[1], a[2], b[0], b[1], b[2], half, 0.4F, 0.2F, argb, light);
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }
}
