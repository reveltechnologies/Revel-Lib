package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record ProgressBarWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        float progress,
        int fillColorRgb,
        int backgroundColorRgb,
        boolean vertical,
        String tooltip
) implements UiWidget {
    public ProgressBarWidget {
        Objects.requireNonNull(id, "id");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        progress = Math.max(0f, Math.min(1f, progress));
        fillColorRgb = fillColorRgb & 0xFFFFFF;
        backgroundColorRgb = backgroundColorRgb & 0xFFFFFF;
    }

    public static ProgressBarWidget verticalBar(String id, int x, int y, int width, int height, float ratio, int fillColorRgb, String tooltip) {
        return new ProgressBarWidget(id, x, y, width, height, ratio, fillColorRgb, 0x222222, true, tooltip);
    }

    public static ProgressBarWidget horizontalBar(String id, int x, int y, int width, int height, float ratio, int fillColorRgb, String tooltip) {
        return new ProgressBarWidget(id, x, y, width, height, ratio, fillColorRgb, 0x222222, false, tooltip);
    }
}
