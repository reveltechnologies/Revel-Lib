package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record PanelWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        int backgroundColorRgb,
        int borderColorRgb
) implements UiWidget {
    public PanelWidget {
        Objects.requireNonNull(id, "id");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        backgroundColorRgb = backgroundColorRgb & 0xFFFFFF;
        borderColorRgb = borderColorRgb & 0xFFFFFF;
    }
}
