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
        boolean enabled,
        int colorRgb,
        String tooltip
) implements UiWidget {
    public ButtonWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(actionId, "actionId");
        tooltip = tooltip == null ? "" : tooltip;
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
    }

    public ButtonWidget(
            String id,
            int x,
            int y,
            int width,
            int height,
            String label,
            String actionId,
            boolean enabled,
            int colorRgb
    ) {
        this(id, x, y, width, height, label, actionId, enabled, colorRgb, "");
    }

    public ButtonWidget(
            String id,
            int x,
            int y,
            int width,
            int height,
            String label,
            String actionId,
            boolean enabled
    ) {
        this(id, x, y, width, height, label, actionId, enabled, -1, "");
    }

    public ButtonWidget withTooltip(String tooltip) {
        return new ButtonWidget(id, x, y, width, height, label, actionId, enabled, colorRgb, tooltip);
    }

    public ButtonWidget withEnabled(boolean enabled) {
        return new ButtonWidget(id, x, y, width, height, label, actionId, enabled, colorRgb, tooltip);
    }

    public static ButtonWidget of(String id, int x, int y, int width, int height, String label, String actionId) {
        return new ButtonWidget(id, x, y, width, height, label, actionId, true, -1, "");
    }

    public static ButtonWidget colored(
            String id,
            int x,
            int y,
            int width,
            int height,
            String label,
            String actionId,
            int colorRgb
    ) {
        return new ButtonWidget(id, x, y, width, height, label, actionId, true, colorRgb & 0xFFFFFF, "");
    }
}
