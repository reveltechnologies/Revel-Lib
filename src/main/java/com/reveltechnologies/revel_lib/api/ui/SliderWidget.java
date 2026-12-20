package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record SliderWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        String label,
        double min,
        double max,
        double value,
        String actionId
) implements UiWidget {
    public SliderWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(actionId, "actionId");
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("SliderWidget size must be positive");
        }
        if (min > max) {
            throw new IllegalArgumentException("min must be <= max");
        }
        value = Math.max(min, Math.min(max, value));
    }

    public static SliderWidget of(String id, int x, int y, int width, int height, String label, double min, double max, double value, String actionId) {
        return new SliderWidget(id, x, y, width, height, label, min, max, value, actionId);
    }
}
