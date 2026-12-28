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
        String actionId,
        int precision,
        String unit,
        String tooltip,
        boolean visible
) implements UiWidget {
    public SliderWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(actionId, "actionId");
        unit = unit == null ? "" : unit;
        tooltip = tooltip == null ? "" : tooltip;
        precision = Math.max(0, Math.min(4, precision));
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("SliderWidget size must be positive");
        }
        if (min > max) {
            throw new IllegalArgumentException("min must be <= max");
        }
        value = Math.max(min, Math.min(max, value));
    }

    public SliderWidget(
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
    ) {
        this(id, x, y, width, height, label, min, max, value, actionId, 0, "", "", true);
    }

    public SliderWidget withPrecision(int precision) {
        return new SliderWidget(id, x, y, width, height, label, min, max, value, actionId, precision, unit, tooltip, visible);
    }

    public SliderWidget withUnit(String unit) {
        return new SliderWidget(id, x, y, width, height, label, min, max, value, actionId, precision, unit, tooltip, visible);
    }

    public SliderWidget withTooltip(String tooltip) {
        return new SliderWidget(id, x, y, width, height, label, min, max, value, actionId, precision, unit, tooltip, visible);
    }

    public SliderWidget withVisible(boolean visible) {
        return new SliderWidget(id, x, y, width, height, label, min, max, value, actionId, precision, unit, tooltip, visible);
    }

    public static SliderWidget of(String id, int x, int y, int width, int height, String label, double min, double max, double value, String actionId) {
        return new SliderWidget(id, x, y, width, height, label, min, max, value, actionId, 0, "", "", true);
    }
}
