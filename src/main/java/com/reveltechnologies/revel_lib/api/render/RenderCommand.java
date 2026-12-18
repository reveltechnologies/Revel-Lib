package com.reveltechnologies.revel_lib.api.render;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record RenderCommand(
        ResourceId modelId,
        PartTransform transform,
        int tintRgb,
        boolean fullBright
) {
    public RenderCommand {
        Objects.requireNonNull(modelId, "modelId");
        Objects.requireNonNull(transform, "transform");
        tintRgb = tintRgb & 0xFFFFFF;
    }

    public static RenderCommand model(ResourceId modelId, PartTransform transform) {
        return new RenderCommand(modelId, transform, 0xFFFFFF, false);
    }

    public static RenderCommand glowingModel(ResourceId modelId, PartTransform transform, int tintRgb) {
        return new RenderCommand(modelId, transform, tintRgb, true);
    }
}
