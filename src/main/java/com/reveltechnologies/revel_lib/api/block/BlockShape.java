package com.reveltechnologies.revel_lib.api.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Composite hitbox shape made of zero or more {@link VoxelBox} cuboids.
 */
public final class BlockShape {
    private static final BlockShape EMPTY = new BlockShape(List.of());
    private static final BlockShape FULL_CUBE = new BlockShape(List.of(VoxelBox.fullCube()));
    private static final BlockShape SLAB_BOTTOM = box(0, 0, 0, 16, 8, 16);
    private static final BlockShape SLAB_TOP = box(0, 8, 0, 16, 16, 16);

    private final List<VoxelBox> boxes;

    private BlockShape(List<VoxelBox> boxes) {
        this.boxes = List.copyOf(boxes);
    }

    public static BlockShape empty() {
        return EMPTY;
    }

    public static BlockShape fullCube() {
        return FULL_CUBE;
    }

    public static BlockShape slabBottom() {
        return SLAB_BOTTOM;
    }

    public static BlockShape slabTop() {
        return SLAB_TOP;
    }

    /**
     * Creates a single-box shape using Minecraft's 0..16 pixel coordinates.
     */
    public static BlockShape box(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ
    ) {
        return new BlockShape(List.of(VoxelBox.pixels(minX, minY, minZ, maxX, maxY, maxZ)));
    }

    /**
     * Creates a shape from one or more {@link VoxelBox} instances.
     */
    public static BlockShape of(VoxelBox... boxes) {
        Objects.requireNonNull(boxes, "boxes");
        return new BlockShape(List.of(boxes));
    }

    public static BlockShape of(List<VoxelBox> boxes) {
        Objects.requireNonNull(boxes, "boxes");
        return new BlockShape(boxes);
    }

    /**
     * Combines multiple shapes into a single union shape.
     */
    public static BlockShape union(BlockShape... shapes) {
        Objects.requireNonNull(shapes, "shapes");
        List<VoxelBox> combined = new ArrayList<>();
        for (BlockShape shape : shapes) {
            if (shape != null) {
                combined.addAll(shape.boxes);
            }
        }
        return new BlockShape(combined);
    }

    public BlockShape and(VoxelBox box) {
        Objects.requireNonNull(box, "box");
        List<VoxelBox> combined = new ArrayList<>(this.boxes.size() + 1);
        combined.addAll(this.boxes);
        combined.add(box);
        return new BlockShape(combined);
    }

    public BlockShape andBox(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ
    ) {
        return and(VoxelBox.pixels(minX, minY, minZ, maxX, maxY, maxZ));
    }

    public List<VoxelBox> boxes() {
        return boxes;
    }

    public boolean isEmpty() {
        return boxes.isEmpty();
    }

    public boolean isFullCube() {
        return boxes.size() == 1 && boxes.get(0).equals(VoxelBox.fullCube());
    }
}
