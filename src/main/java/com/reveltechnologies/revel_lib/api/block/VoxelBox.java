package com.reveltechnologies.revel_lib.api.block;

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
