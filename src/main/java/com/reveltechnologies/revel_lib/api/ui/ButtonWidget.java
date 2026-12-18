package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record ButtonWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        String label,
        String actionId,
        boolean enabled
) implements UiWidget {
    public ButtonWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(actionId, "actionId");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
    }

    public static ButtonWidget of(String id, int x, int y, int width, int height, String label, String actionId) {
        return new ButtonWidget(id, x, y, width, height, label, actionId, true);
    }
}
