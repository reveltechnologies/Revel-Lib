package com.reveltechnologies.revel_lib.api.effect;

import com.reveltechnologies.revel_lib.api.entity.EntityContext;

public interface StatusEffectBehavior {
    StatusEffectBehavior NONE = new StatusEffectBehavior() {};

    default boolean shouldApplyTick(int durationTicks, int amplifier) {
        return false;
    }

    default void applyEffectTick(EntityContext context, int amplifier) {
    }
}
