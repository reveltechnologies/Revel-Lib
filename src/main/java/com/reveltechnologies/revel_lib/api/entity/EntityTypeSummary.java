package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record EntityTypeSummary(
        ResourceId id,
        String translationKey,
        ResourceId spawnEggItem,
        double defaultMaxHealth,
        boolean hostile,
        boolean flyingCapable,
        boolean aquaticCapable,
        boolean summonable
) {
    public EntityTypeSummary {
        Objects.requireNonNull(id, "id");
        translationKey = translationKey == null ? "" : translationKey;
    }
}
