package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.Optional;

public final class LivingDeathEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntitySnapshot entity;
    private final ResourceId damageType;
    private final EntityAccess entityAccess;
    private final EntityAccess killerAccess;
    private final String deathMessage;

    public LivingDeathEvent(WorldAccess world, EntitySnapshot entity, ResourceId damageType) {
        this(world, entity, damageType, null, null, null);
    }

    public LivingDeathEvent(
            WorldAccess world,
            EntitySnapshot entity,
            ResourceId damageType,
            EntityAccess entityAccess,
            EntityAccess killerAccess,
            String deathMessage
    ) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.damageType = Objects.requireNonNull(damageType, "damageType");
        this.entityAccess = entityAccess;
        this.killerAccess = killerAccess;
        this.deathMessage = deathMessage;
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

    public Optional<EntityAccess> entityAccess() {
        return Optional.ofNullable(entityAccess);
    }

    public Optional<EntityAccess> killerAccess() {
        return Optional.ofNullable(killerAccess);
    }

    public Optional<String> deathMessage() {
        return Optional.ofNullable(deathMessage);
    }
}
