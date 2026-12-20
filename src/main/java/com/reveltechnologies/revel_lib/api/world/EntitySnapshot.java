package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;

import java.util.Objects;

/**
 * Lightweight snapshot of a living entity returned by {@link WorldAccess#findLivingEntities}.
 */
public record EntitySnapshot(
        int entityId,
        ResourceId entityType,
        Vec3 position,
        Vec3 boundingCenter,
        boolean isPlayer
) {
    public EntitySnapshot {
        Objects.requireNonNull(entityType, "entityType");
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(boundingCenter, "boundingCenter");
    }
}
