package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

/**
 * Declares wearable equipment settings for an item (slot, translucent/emissive armor layer
 * texture, optional depleted texture when battery is empty, optional armor stats, optional
 * accessory slot name such as {@code "head"} for Curios/Trinkets integration, and optional
 * vertical-strip armor texture animation metadata).
 */
public record WearableSettings(
        EquipmentSlot slot,
        ResourceId armorLayerTexture,
        ResourceId depletedArmorLayerTexture,
        int defense,
        float toughness,
        boolean emissive,
        String accessorySlot,
        int animationFrames,
        int animationFrameTimeTicks
) {
    public WearableSettings(
            EquipmentSlot slot,
            ResourceId armorLayerTexture,
            ResourceId depletedArmorLayerTexture,
            int defense,
            float toughness,
            boolean emissive
    ) {
        this(slot, armorLayerTexture, depletedArmorLayerTexture, defense, toughness, emissive, null, 1, 4);
    }

    public WearableSettings(
            EquipmentSlot slot,
            ResourceId armorLayerTexture,
            ResourceId depletedArmorLayerTexture,
            int defense,
            float toughness,
            boolean emissive,
            String accessorySlot
    ) {
        this(slot, armorLayerTexture, depletedArmorLayerTexture, defense, toughness, emissive, accessorySlot, 1, 4);
    }

    public WearableSettings {
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(armorLayerTexture, "armorLayerTexture");
        if (defense < 0) {
            throw new IllegalArgumentException("defense must be >= 0");
        }
        if (toughness < 0f) {
            throw new IllegalArgumentException("toughness must be >= 0");
        }
        if (animationFrames < 1) {
            throw new IllegalArgumentException("animationFrames must be >= 1");
        }
        if (animationFrameTimeTicks < 1) {
            throw new IllegalArgumentException("animationFrameTimeTicks must be >= 1");
        }
    }

    public boolean isAnimated() {
        return animationFrames > 1;
    }

    public static Builder head(ResourceId armorLayerTexture) {
        return new Builder(EquipmentSlot.HEAD, armorLayerTexture);
    }

    public static Builder builder(EquipmentSlot slot, ResourceId armorLayerTexture) {
        return new Builder(slot, armorLayerTexture);
    }

    public static final class Builder {
        private final EquipmentSlot slot;
        private final ResourceId armorLayerTexture;
        private ResourceId depletedArmorLayerTexture;
        private int defense = 0;
        private float toughness = 0.0f;
        private boolean emissive = false;
        private String accessorySlot;
        private int animationFrames = 1;
        private int animationFrameTimeTicks = 4;

        public Builder(EquipmentSlot slot, ResourceId armorLayerTexture) {
            this.slot = Objects.requireNonNull(slot, "slot");
            this.armorLayerTexture = Objects.requireNonNull(armorLayerTexture, "armorLayerTexture");
        }

        public Builder depletedTexture(ResourceId depletedArmorLayerTexture) {
            this.depletedArmorLayerTexture = depletedArmorLayerTexture;
            return this;
        }

        public Builder defense(int defense) {
            this.defense = defense;
            return this;
        }

        public Builder toughness(float toughness) {
            this.toughness = toughness;
            return this;
        }

        public Builder emissive(boolean emissive) {
            this.emissive = emissive;
            return this;
        }

        public Builder accessorySlot(String accessorySlot) {
            this.accessorySlot = accessorySlot;
            return this;
        }

        public Builder animated(int frameCount, int frameTimeTicks) {
            this.animationFrames = frameCount;
            this.animationFrameTimeTicks = frameTimeTicks;
            return this;
        }

        public WearableSettings build() {
            return new WearableSettings(
                    slot,
                    armorLayerTexture,
                    depletedArmorLayerTexture,
                    defense,
                    toughness,
                    emissive,
                    accessorySlot,
                    animationFrames,
                    animationFrameTimeTicks
            );
        }
    }
}
