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
        String actionId,
        String tooltip,
        boolean enabled
) implements UiWidget {
    public ToggleWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(actionId, "actionId");
        tooltip = tooltip == null ? "" : tooltip;
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("ToggleWidget size must be positive");
        }
    }

    public ToggleWidget(
            String id,
            int x,
            int y,
            int width,
            int height,
            String label,
            boolean checked,
            String actionId
    ) {
        this(id, x, y, width, height, label, checked, actionId, "", true);
    }

    public ToggleWidget withTooltip(String tooltip) {
        return new ToggleWidget(id, x, y, width, height, label, checked, actionId, tooltip, enabled);
    }

    public ToggleWidget withEnabled(boolean enabled) {
        return new ToggleWidget(id, x, y, width, height, label, checked, actionId, tooltip, enabled);
    }

    public static ToggleWidget of(String id, int x, int y, int width, int height, String label, boolean checked, String actionId) {
        return new ToggleWidget(id, x, y, width, height, label, checked, actionId, "", true);
    }
}
