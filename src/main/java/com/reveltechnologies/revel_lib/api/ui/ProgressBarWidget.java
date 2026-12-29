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
        String tooltip,
        Style style
) implements UiWidget {
    public enum Style {
        DEFAULT,
        FLAT,
        FURNACE_ARROW,
        FURNACE_FLAME
    }

    public ProgressBarWidget {
        Objects.requireNonNull(id, "id");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        progress = Math.max(0f, Math.min(1f, progress));
        fillColorRgb = fillColorRgb & 0xFFFFFF;
        backgroundColorRgb = backgroundColorRgb & 0xFFFFFF;
        style = style != null ? style : Style.DEFAULT;
    }

    public ProgressBarWidget(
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
    ) {
        this(id, x, y, width, height, progress, fillColorRgb, backgroundColorRgb, vertical, tooltip, Style.DEFAULT);
    }

    public ProgressBarWidget withStyle(Style style) {
        return new ProgressBarWidget(id, x, y, width, height, progress, fillColorRgb, backgroundColorRgb, vertical, tooltip, style);
    }

    public static ProgressBarWidget verticalBar(String id, int x, int y, int width, int height, float ratio, int fillColorRgb, String tooltip) {
        return new ProgressBarWidget(id, x, y, width, height, ratio, fillColorRgb, 0x222222, true, tooltip, Style.DEFAULT);
    }

    public static ProgressBarWidget horizontalBar(String id, int x, int y, int width, int height, float ratio, int fillColorRgb, String tooltip) {
        return new ProgressBarWidget(id, x, y, width, height, ratio, fillColorRgb, 0x222222, false, tooltip, Style.DEFAULT);
    }
}
