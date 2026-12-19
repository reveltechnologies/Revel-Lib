package com.reveltechnologies.revel_lib.api.render;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;

import java.util.Objects;

public record RenderCommand(
        ResourceId modelId,
        PartTransform transform,
        int tintRgb,
        boolean fullBright,
        Kind kind,
        float alpha,
        EquipmentSlot equipmentSlot
) {
    public enum Kind {
        BLOCK_MODEL,
        ITEM,
        ARMOR_PIECE
    }

    public RenderCommand {
        Objects.requireNonNull(modelId, "modelId");
        Objects.requireNonNull(transform, "transform");
        tintRgb = tintRgb & 0xFFFFFF;
        if (kind == null) {
            kind = Kind.BLOCK_MODEL;
        }
        alpha = Math.max(0.0f, Math.min(1.0f, alpha));
    }

    public RenderCommand(ResourceId modelId, PartTransform transform, int tintRgb, boolean fullBright) {
        this(modelId, transform, tintRgb, fullBright, Kind.BLOCK_MODEL, 1.0f, null);
    }

    public RenderCommand(ResourceId modelId, PartTransform transform, int tintRgb, boolean fullBright, Kind kind) {
        this(modelId, transform, tintRgb, fullBright, kind, 1.0f, null);
    }

    public static RenderCommand model(ResourceId modelId, PartTransform transform) {
        return new RenderCommand(modelId, transform, 0xFFFFFF, false, Kind.BLOCK_MODEL, 1.0f, null);
    }

    public static RenderCommand glowingModel(ResourceId modelId, PartTransform transform, int tintRgb) {
        return new RenderCommand(modelId, transform, tintRgb, true, Kind.BLOCK_MODEL, 1.0f, null);
    }

    public static RenderCommand translucentGlowingModel(
            ResourceId modelId,
            PartTransform transform,
            int tintRgb,
            float alpha
    ) {
        return new RenderCommand(modelId, transform, tintRgb, true, Kind.BLOCK_MODEL, alpha, null);
    }

    public static RenderCommand item(ResourceId itemId, PartTransform transform) {
        return new RenderCommand(itemId, transform, 0xFFFFFF, false, Kind.ITEM, 1.0f, null);
    }

    public static RenderCommand armorPiece(ResourceId armorItemId, EquipmentSlot slot, PartTransform transform) {
        return new RenderCommand(
                armorItemId,
                transform,
                0xFFFFFF,
                false,
                Kind.ARMOR_PIECE,
                1.0f,
                Objects.requireNonNull(slot, "slot")
        );
    }
}
