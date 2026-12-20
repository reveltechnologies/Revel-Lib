package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class LivingDamageEvent extends CancellableEvent {
    private final WorldAccess world;
    private final EntitySnapshot entity;
    private final ResourceId damageType;
    private float amount;

    public LivingDamageEvent(WorldAccess world, EntitySnapshot entity, ResourceId damageType, float amount) {
        this.world = Objects.requireNonNull(world, "world");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.damageType = Objects.requireNonNull(damageType, "damageType");
        this.amount = Math.max(0.0f, amount);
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
}
