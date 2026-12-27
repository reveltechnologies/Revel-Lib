package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record TextureWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        ResourceId texture,
        int u,
        int v,
        int textureWidth,
        int textureHeight
) implements UiWidget {
    public TextureWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(texture, "texture");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        if (textureWidth <= 0 || textureHeight <= 0) {
            throw new IllegalArgumentException("textureWidth and textureHeight must be > 0");
        }
    }

    public static TextureWidget of(String id, int x, int y, int width, int height, ResourceId texture, int u, int v) {
        return new TextureWidget(id, x, y, width, height, texture, u, v, 256, 256);
    }
}
