package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.Optional;

public final class LivingDamageEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntitySnapshot entity;
    private final ResourceId damageType;
    private float amount;
    private final EntityAccess entityAccess;
    private final EntityAccess attackerAccess;
    private final EntityAccess directAttackerAccess;

    public LivingDamageEvent(WorldAccess world, EntitySnapshot entity, ResourceId damageType, float amount) {
        this(world, entity, damageType, amount, null, null, null);
    }

    public LivingDamageEvent(
            WorldAccess world,
            EntitySnapshot entity,
            ResourceId damageType,
            float amount,
            EntityAccess entityAccess,
            EntityAccess attackerAccess,
            EntityAccess directAttackerAccess
    ) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.damageType = Objects.requireNonNull(damageType, "damageType");
        this.amount = Math.max(0.0f, amount);
        this.entityAccess = entityAccess;
        this.attackerAccess = attackerAccess;
        this.directAttackerAccess = directAttackerAccess;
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

    public float amount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = Math.max(0.0f, amount);
    }

    public Optional<EntityAccess> entityAccess() {
        return Optional.ofNullable(entityAccess);
    }

    public Optional<EntityAccess> attackerAccess() {
        return Optional.ofNullable(attackerAccess);
    }

    public Optional<EntityAccess> directAttackerAccess() {
        return Optional.ofNullable(directAttackerAccess);
    }
}
