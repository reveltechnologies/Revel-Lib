package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;

import java.util.Objects;

public record RayHitResult(
        boolean hit,
        BlockPos blockPos,
        ResourceId blockId,
        Direction hitFace,
        Vec3 hitLocation,
        double distance
) {
    public RayHitResult {
        Objects.requireNonNull(hitLocation, "hitLocation");
    }

    public static RayHitResult miss(Vec3 endLocation, double distance) {
        return new RayHitResult(false, null, null, null, endLocation, distance);
    }

    public static RayHitResult hit(BlockPos blockPos, ResourceId blockId, Direction hitFace, Vec3 hitLocation, double distance) {
        return new RayHitResult(true, blockPos, blockId, hitFace, hitLocation, distance);
    }
}
