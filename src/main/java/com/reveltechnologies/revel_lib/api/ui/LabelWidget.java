package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record LabelWidget(
        String id,
        int x,
        int y,
        String text,
        int colorRgb,
        boolean centered,
        boolean shadow
) implements UiWidget {
    public LabelWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(text, "text");
        colorRgb = colorRgb & 0xFFFFFF;
    }

    public static LabelWidget of(String id, int x, int y, String text) {
        return new LabelWidget(id, x, y, text, 0x404040, false, false);
    }

    public static LabelWidget colored(String id, int x, int y, String text, int colorRgb) {
        return new LabelWidget(id, x, y, text, colorRgb, false, true);
    }
}
