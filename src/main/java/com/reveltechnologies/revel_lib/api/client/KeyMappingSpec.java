package com.reveltechnologies.revel_lib.api.client;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record KeyMappingSpec(
        ResourceId id,
        String translationKey,
        String categoryKey,
        int defaultKeyCode,
        Runnable onPress,
        boolean isMouse
) {
    public KeyMappingSpec {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(translationKey, "translationKey");
        Objects.requireNonNull(categoryKey, "categoryKey");
        onPress = onPress == null ? () -> {} : onPress;
    }

    public KeyMappingSpec(
            ResourceId id,
            String translationKey,
            String categoryKey,
            int defaultKeyCode,
            Runnable onPress
    ) {
        this(id, translationKey, categoryKey, defaultKeyCode, onPress, false);
    }

    public static KeyMappingSpec of(ResourceId id, String translationKey, String categoryKey, int defaultKeyCode, Runnable onPress) {
        return new KeyMappingSpec(id, translationKey, categoryKey, defaultKeyCode, onPress, false);
    }

    public static KeyMappingSpec mouse(ResourceId id, String translationKey, String categoryKey, int defaultMouseButton, Runnable onPress) {
        return new KeyMappingSpec(id, translationKey, categoryKey, defaultMouseButton, onPress, true);
    }
}
