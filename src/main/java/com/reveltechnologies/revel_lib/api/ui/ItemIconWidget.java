package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record ItemIconWidget(
        String id,
        int x,
        int y,
        ResourceId itemId,
        String tooltip
) implements UiWidget {
    public ItemIconWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(itemId, "itemId");
    }
}
