package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class EntityTargetEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntityAccess entity;
    private final EntityAccess target;

    public EntityTargetEvent(WorldAccess world, EntityAccess entity, EntityAccess target) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.target = target;
    }

    public WorldAccess world() {
        return world;
    }

    public EntityAccess entity() {
        return entity;
    }

    public EntityAccess target() {
        return target;
    }
}
