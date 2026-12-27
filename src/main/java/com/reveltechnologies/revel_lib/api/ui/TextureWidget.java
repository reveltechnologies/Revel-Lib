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
        int textureHeight,
        int tintRgb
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
        tintRgb = tintRgb < 0 ? 0xFFFFFF : (tintRgb & 0xFFFFFF);
    }

    public TextureWidget(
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
    ) {
        this(id, x, y, width, height, texture, u, v, textureWidth, textureHeight, 0xFFFFFF);
    }

    public TextureWidget withTint(int tintRgb) {
        return new TextureWidget(id, x, y, width, height, texture, u, v, textureWidth, textureHeight, tintRgb & 0xFFFFFF);
    }

    public static TextureWidget of(String id, int x, int y, int width, int height, ResourceId texture, int u, int v) {
        return new TextureWidget(id, x, y, width, height, texture, u, v, 256, 256, 0xFFFFFF);
    }
}
