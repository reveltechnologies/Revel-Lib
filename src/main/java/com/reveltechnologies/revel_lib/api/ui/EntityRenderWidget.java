package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;
import java.util.UUID;

public record EntityRenderWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        UUID entityUuid,
        int scale,
        float yOffset,
        boolean followMouse
) implements UiWidget {
    public EntityRenderWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(entityUuid, "entityUuid");
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("EntityRenderWidget size must be positive");
        }
    }

    public static EntityRenderWidget of(String id, int x, int y, int width, int height, UUID entityUuid) {
        return new EntityRenderWidget(id, x, y, width, height, entityUuid, 0, 0.0f, true);
    }

    public static EntityRenderWidget scaled(String id, int x, int y, int width, int height, UUID entityUuid, int scale, float yOffset) {
        return new EntityRenderWidget(id, x, y, width, height, entityUuid, scale, yOffset, true);
    }
}
