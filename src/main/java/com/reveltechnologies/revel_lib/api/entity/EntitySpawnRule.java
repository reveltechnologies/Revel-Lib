package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.List;
import java.util.Objects;

public record EntitySpawnRule(
        EntityCategory category,
        int weight,
        int minGroupSize,
        int maxGroupSize,
        List<ResourceId> biomeTags
) {
    public EntitySpawnRule {
        Objects.requireNonNull(category, "category");
        if (weight < 1) {
            throw new IllegalArgumentException("weight must be >= 1");
        }
        if (minGroupSize < 1 || maxGroupSize < minGroupSize) {
            throw new IllegalArgumentException("Invalid group size range: [" + minGroupSize + ", " + maxGroupSize + "]");
        }
        biomeTags = biomeTags == null ? List.of() : List.copyOf(biomeTags);
    }
}
