package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.Optional;

public final class EntitySpawnEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntitySnapshot entity;
    private final EntityAccess entityAccess;
    private final boolean loadedFromSave;

    public EntitySpawnEvent(WorldAccess world, EntitySnapshot entity) {
        this(world, entity, null, false);
    }

    public EntitySpawnEvent(WorldAccess world, EntitySnapshot entity, EntityAccess entityAccess, boolean loadedFromSave) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.entityAccess = entityAccess;
        this.loadedFromSave = loadedFromSave;
    }

    public WorldAccess world() {
        return world;
    }

    public EntitySnapshot entity() {
        return entity;
    }

    public Optional<EntityAccess> entityAccess() {
        return Optional.ofNullable(entityAccess);
    }

    public boolean loadedFromSave() {
        return loadedFromSave;
    }
}
