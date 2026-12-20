package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record ToggleWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        String label,
        boolean checked,
        String actionId
) implements UiWidget {
    public ToggleWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(actionId, "actionId");
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("ToggleWidget size must be positive");
        }
    }

    public static ToggleWidget of(String id, int x, int y, int width, int height, String label, boolean checked, String actionId) {
        return new ToggleWidget(id, x, y, width, height, label, checked, actionId);
    }
}
