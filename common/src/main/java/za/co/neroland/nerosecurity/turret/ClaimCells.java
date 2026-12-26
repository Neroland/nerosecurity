package za.co.neroland.nerosecurity.turret;

import java.util.HashSet;
import java.util.Set;
import java.util.function.LongConsumer;
import java.util.stream.LongStream;

/**
 * Where a turret may shoot over claimed ground: the 8 x 8 block cells around it in which the player who last linked or
 * configured it may act. Only cell keys are kept, never who that player was. Ground nobody claimed is always open;
 * claimed ground outside these cells stops a shot. Pure, plain-JVM tested.
 */
public final class ClaimCells {

    public static final int CELL_BITS = 3;
    /** Most cells kept: a square of 9 x 9 cells covers the longest range. */
    public static final int MAX_CELLS = 81;

    private final Set<Long> cells = new HashSet<>();

    public static long key(int blockX, int blockZ) {
        return ((long) (blockX >> CELL_BITS) << 32) | ((blockZ >> CELL_BITS) & 0xFFFFFFFFL);
    }

    public static int cellX(long key) {
        return (int) (key >> 32);
    }

    public static int cellZ(long key) {
        return (int) key;
    }

    /** Every cell a square of {@code range} blocks around the turret touches. */
    public static void around(int blockX, int blockZ, int range, LongConsumer out) {
        for (int x = (blockX - range) >> CELL_BITS; x <= (blockX + range) >> CELL_BITS; x++) {
            for (int z = (blockZ - range) >> CELL_BITS; z <= (blockZ + range) >> CELL_BITS; z++) {
                out.accept(key(x << CELL_BITS, z << CELL_BITS));
            }
        }
    }

    public boolean allows(int blockX, int blockZ) {
        return cells.contains(key(blockX, blockZ));
    }

    public void replace(Set<Long> allowed) {
        cells.clear();
        allowed.stream().limit(MAX_CELLS).forEach(cells::add);
    }

    public void clear() {
        cells.clear();
    }

    public int size() {
        return cells.size();
    }

    public LongStream keys() {
        return cells.stream().mapToLong(Long::longValue).sorted();
    }

    public void load(LongStream saved) {
        cells.clear();
        saved.limit(MAX_CELLS).forEach(cells::add);
    }
}
