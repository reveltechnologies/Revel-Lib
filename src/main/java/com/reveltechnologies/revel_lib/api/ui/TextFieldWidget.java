package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

public record TextFieldWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        String value,
        String placeholder,
        int maxLength,
        String actionId
) implements UiWidget {
    public TextFieldWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(actionId, "actionId");
        value = value == null ? "" : value;
        placeholder = placeholder == null ? "" : placeholder;
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("TextFieldWidget size must be positive");
        }
        if (maxLength < 1) {
            throw new IllegalArgumentException("maxLength must be >= 1");
        }
    }

    public static TextFieldWidget of(String id, int x, int y, int width, int height, String value, String actionId) {
        return new TextFieldWidget(id, x, y, width, height, value, "", 64, actionId);
    }
}
