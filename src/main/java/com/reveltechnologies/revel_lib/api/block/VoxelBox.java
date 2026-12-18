package com.reveltechnologies.revel_lib.api.block;

/**
 * Axis-aligned bounding box in block-local normalized coordinates (typically 0.0 to 1.0,
 * though values outside [0, 1] are allowed for fences, walls, etc.).
 */
public record VoxelBox(
        double minX, double minY, double minZ,
        double maxX, double maxY, double maxZ
) {
    public VoxelBox {
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            throw new IllegalArgumentException(
                    "Invalid VoxelBox: min must be <= max, got ("
                            + minX + "," + minY + "," + minZ + ") -> ("
                            + maxX + "," + maxY + "," + maxZ + ")"
            );
        }
    }

    /**
     * Creates a box using Minecraft's 0..16 pixel coordinates (identical to {@code Block.box}).
     */
    public static VoxelBox pixels(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ
    ) {
        return new VoxelBox(
                minX / 16.0, minY / 16.0, minZ / 16.0,
                maxX / 16.0, maxY / 16.0, maxZ / 16.0
        );
    }

    public static VoxelBox fullCube() {
        return new VoxelBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}
