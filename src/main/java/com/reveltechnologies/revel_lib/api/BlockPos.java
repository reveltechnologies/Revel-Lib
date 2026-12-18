package com.reveltechnologies.revel_lib.api;

/**
 * Immutable 3D integer block position.
 */
public record BlockPos(int x, int y, int z) {
    public BlockPos offset(int dx, int dy, int dz) {
        return new BlockPos(x + dx, y + dy, z + dz);
    }

    public BlockPos relative(Direction direction) {
        return offset(direction.stepX(), direction.stepY(), direction.stepZ());
    }

    public BlockPos relative(Direction direction, int distance) {
        return offset(direction.stepX() * distance, direction.stepY() * distance, direction.stepZ() * distance);
    }
}
