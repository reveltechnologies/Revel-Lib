package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class EntityMountEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntityAccess mountingEntity;
    private final EntityAccess vehicle;
    private final boolean mounting;

    public EntityMountEvent(WorldAccess world, EntityAccess mountingEntity, EntityAccess vehicle, boolean mounting) {
        this.world = Objects.requireNonNull(world, "world");
        this.mountingEntity = Objects.requireNonNull(mountingEntity, "mountingEntity");
        this.vehicle = Objects.requireNonNull(vehicle, "vehicle");
        this.mounting = mounting;
    }

    public WorldAccess world() {
        return world;
    }

    public EntityAccess mountingEntity() {
        return mountingEntity;
    }

    public EntityAccess vehicle() {
        return vehicle;
    }

    public boolean isMounting() {
        return mounting;
    }

    public boolean isDismounting() {
        return !mounting;
    }
}
