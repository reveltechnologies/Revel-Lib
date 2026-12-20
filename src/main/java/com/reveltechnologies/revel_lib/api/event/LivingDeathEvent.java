package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class LivingDeathEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntitySnapshot entity;
    private final ResourceId damageType;

    public LivingDeathEvent(WorldAccess world, EntitySnapshot entity, ResourceId damageType) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.damageType = Objects.requireNonNull(damageType, "damageType");
    }

    public WorldAccess world() {
        return world;
    }

    public EntitySnapshot entity() {
        return entity;
    }

    public ResourceId damageType() {
        return damageType;
    }
}
