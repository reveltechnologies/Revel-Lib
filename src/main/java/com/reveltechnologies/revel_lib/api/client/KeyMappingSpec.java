package com.reveltechnologies.revel_lib.api.client;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record KeyMappingSpec(
        ResourceId id,
        String translationKey,
        String categoryKey,
        int defaultKeyCode,
        Runnable onPress
) {
    public KeyMappingSpec {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(translationKey, "translationKey");
        Objects.requireNonNull(categoryKey, "categoryKey");
        onPress = onPress == null ? () -> {} : onPress;
    }

    public static KeyMappingSpec of(ResourceId id, String translationKey, String categoryKey, int defaultKeyCode, Runnable onPress) {
        return new KeyMappingSpec(id, translationKey, categoryKey, defaultKeyCode, onPress);
    }
}
