package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

/**
 * Status effect applied by a consumable item (e.g. food).
 */
public record StatusEffectSpec(
        ResourceId effectId,
        int durationTicks,
        int amplifier,
        float probability,
        boolean showParticles,
        boolean showIcon
) {
    public StatusEffectSpec {
        Objects.requireNonNull(effectId, "effectId");
        if (durationTicks <= 0) {
            throw new IllegalArgumentException("durationTicks must be > 0");
        }
        if (amplifier < 0) {
            throw new IllegalArgumentException("amplifier must be >= 0");
        }
        if (probability < 0f || probability > 1f) {
            throw new IllegalArgumentException("probability must be in [0, 1]");
        }
    }

    public static StatusEffectSpec of(ResourceId effectId, int durationTicks, int amplifier) {
        return new StatusEffectSpec(effectId, durationTicks, amplifier, 1.0f, true, true);
    }

    public static StatusEffectSpec of(ResourceId effectId, int durationTicks, int amplifier, float probability) {
        return new StatusEffectSpec(effectId, durationTicks, amplifier, probability, true, true);
    }
}
