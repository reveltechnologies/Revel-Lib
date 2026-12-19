package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record ItemIconWidget(
        String id,
        int x,
        int y,
        ResourceId itemId,
        String tooltip,
        float scale
) implements UiWidget {
    public ItemIconWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(itemId, "itemId");
        if (scale <= 0.0f) {
            throw new IllegalArgumentException("scale must be > 0");
        }
    }

    public ItemIconWidget(String id, int x, int y, ResourceId itemId, String tooltip) {
        this(id, x, y, itemId, tooltip, 1.0f);
    }

    public static ItemIconWidget scaled(String id, int x, int y, ResourceId itemId, float scale, String tooltip) {
        return new ItemIconWidget(id, x, y, itemId, tooltip, scale);
    }
}
