package com.reveltechnologies.revel_lib.api.render;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record RenderCommand(
        ResourceId modelId,
        PartTransform transform,
        int tintRgb,
        boolean fullBright,
        Kind kind
) {
    public enum Kind {
        BLOCK_MODEL,
        ITEM
    }

    public RenderCommand {
        Objects.requireNonNull(modelId, "modelId");
        Objects.requireNonNull(transform, "transform");
        tintRgb = tintRgb & 0xFFFFFF;
        if (kind == null) {
            kind = Kind.BLOCK_MODEL;
        }
    }

    public RenderCommand(ResourceId modelId, PartTransform transform, int tintRgb, boolean fullBright) {
        this(modelId, transform, tintRgb, fullBright, Kind.BLOCK_MODEL);
    }

    public static RenderCommand model(ResourceId modelId, PartTransform transform) {
        return new RenderCommand(modelId, transform, 0xFFFFFF, false, Kind.BLOCK_MODEL);
    }

    public static RenderCommand glowingModel(ResourceId modelId, PartTransform transform, int tintRgb) {
        return new RenderCommand(modelId, transform, tintRgb, true, Kind.BLOCK_MODEL);
    }

    public static RenderCommand item(ResourceId itemId, PartTransform transform) {
        return new RenderCommand(itemId, transform, 0xFFFFFF, false, Kind.ITEM);
    }
}
