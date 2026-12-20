package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class EntitySpawnEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntitySnapshot entity;

    public EntitySpawnEvent(WorldAccess world, EntitySnapshot entity) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
    }

    public WorldAccess world() {
        return world;
    }

    public EntitySnapshot entity() {
        return entity;
    }
}
