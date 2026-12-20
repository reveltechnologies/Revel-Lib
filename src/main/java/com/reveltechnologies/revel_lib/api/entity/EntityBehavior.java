package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.InteractionResult;
import com.reveltechnologies.revel_lib.api.ResourceId;

public interface EntityBehavior {
    EntityBehavior NONE = new EntityBehavior() {};

    default void onTick(EntityContext context) {
    }

    default InteractionResult onInteract(EntityContext context) {
        return InteractionResult.PASS;
    }

    default boolean onHurt(EntityContext context, ResourceId damageType, float amount) {
        return true;
    }

    default void onDeath(EntityContext context, ResourceId damageType) {
    }
}
