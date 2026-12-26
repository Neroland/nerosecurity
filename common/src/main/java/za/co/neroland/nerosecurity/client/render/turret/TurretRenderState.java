package za.co.neroland.nerosecurity.client.render.turret;

import java.util.List;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

import za.co.neroland.nerosecurity.turret.TurretKind;

/** What {@link TurretRenderer} draws this frame. */
public class TurretRenderState extends BlockEntityRenderState {

    public boolean valid;
    public TurretKind kind = TurretKind.BOLT;
    /** The point the head turns on, in block units from the block's corner. */
    public float pivotX;
    public float pivotY;
    public float pivotZ;
    public float yaw;
    public float pitch;
    /** How far the barrels sit back after a shot, in pixels. */
    public float recoil;
    /** Colour of the head's light, {@code 0xRRGGBB}. */
    public int light;
    public boolean lit;
    /** How strongly the last shot shows, 0 (over) to 1. */
    public float shot;
    /** Changes the shape of an arc while it shows. */
    public int shotSeed;
    /** Where the last shot went, in block units from the block's corner. */
    public List<float[]> shotPoints = List.of();
}
