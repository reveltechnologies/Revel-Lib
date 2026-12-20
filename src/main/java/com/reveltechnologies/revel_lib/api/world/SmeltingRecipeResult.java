package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;
public record SmeltingRecipeResult(
        ResourceId outputItemId,
        int outputCount,
        int cookingTimeTicks,
        float experience
) {
    public SmeltingRecipeResult {
        Objects.requireNonNull(outputItemId, "outputItemId");
        if (outputCount <= 0) {
            throw new IllegalArgumentException("outputCount must be > 0");
        }
        if (cookingTimeTicks <= 0) {
            throw new IllegalArgumentException("cookingTimeTicks must be > 0");
        }
    }
}
