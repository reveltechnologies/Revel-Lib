package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ExplosionDetonateEvent {
    private final WorldAccess world;
    private final Vec3 center;
    private final float radius;
    private final EntityAccess sourceEntity;
    private final List<EntityAccess> affectedEntities;

    public ExplosionDetonateEvent(
            WorldAccess world,
            Vec3 center,
            float radius,
            EntityAccess sourceEntity,
            List<EntityAccess> affectedEntities
    ) {
        this.world = Objects.requireNonNull(world, "world");
        this.center = Objects.requireNonNull(center, "center");
        this.radius = radius;
        this.sourceEntity = sourceEntity;
        this.affectedEntities = new ArrayList<>(Objects.requireNonNull(affectedEntities, "affectedEntities"));
    }

    public WorldAccess world() {
        return world;
    }

    public Vec3 center() {
        return center;
    }

    public float radius() {
        return radius;
    }

    public EntityAccess sourceEntity() {
        return sourceEntity;
    }

    public List<EntityAccess> affectedEntities() {
        return Collections.unmodifiableList(affectedEntities);
    }

    public boolean removeAffectedEntity(UUID entityUuid) {
        return affectedEntities.removeIf(entity -> entityUuid != null && entityUuid.equals(entity.uuid()));
    }

    public void clearAffectedEntities() {
        affectedEntities.clear();
    }
}
