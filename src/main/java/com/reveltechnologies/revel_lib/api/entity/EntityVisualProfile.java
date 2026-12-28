package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.ResourceId;

public record EntityVisualProfile(
        boolean active,
        boolean hideBossBar,
        boolean forceSittingPose,
        boolean renderAccessoryBand,
        ResourceId bandTexture,
        int bandColorRgb,
        boolean hasGlint,
        boolean renderBadge,
        int badgeColorRgb,
        float bandSizeMultiplier,
        float bandYOffset,
        float bandZOffset,
        float bandPitchDeg,
        float bandYawDeg,
        float bandRollDeg,
        ResourceId eyeOverlayTexture,
        float modelYOffset
) {
    public static final EntityVisualProfile NONE = builder().active(false).build();

    public EntityVisualProfile {
        bandColorRgb = bandColorRgb & 0xFFFFFF;
        badgeColorRgb = badgeColorRgb & 0xFFFFFF;
        bandSizeMultiplier = Math.max(0.1f, bandSizeMultiplier);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean active = true;
        private boolean hideBossBar = false;
        private boolean forceSittingPose = false;
        private boolean renderAccessoryBand = false;
        private ResourceId bandTexture;
        private int bandColorRgb = 0xFFFFFF;
        private boolean hasGlint = false;
        private boolean renderBadge = false;
        private int badgeColorRgb = 0xFFD700;
        private float bandSizeMultiplier = 1.0f;
        private float bandYOffset = 0.0f;
        private float bandZOffset = 0.0f;
        private float bandPitchDeg = 0.0f;
        private float bandYawDeg = 0.0f;
        private float bandRollDeg = 0.0f;
        private ResourceId eyeOverlayTexture;
        private float modelYOffset = 0.0f;

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public Builder hideBossBar(boolean hideBossBar) {
            this.hideBossBar = hideBossBar;
            return this;
        }

        public Builder forceSittingPose(boolean forceSittingPose) {
            this.forceSittingPose = forceSittingPose;
            return this;
        }

        public Builder renderAccessoryBand(boolean renderAccessoryBand) {
            this.renderAccessoryBand = renderAccessoryBand;
            return this;
        }

        public Builder bandTexture(ResourceId bandTexture) {
            this.bandTexture = bandTexture;
            return this;
        }

        public Builder bandColorRgb(int bandColorRgb) {
            this.bandColorRgb = bandColorRgb;
            return this;
        }

        public Builder hasGlint(boolean hasGlint) {
            this.hasGlint = hasGlint;
            return this;
        }

        public Builder renderBadge(boolean renderBadge, int badgeColorRgb) {
            this.renderBadge = renderBadge;
            this.badgeColorRgb = badgeColorRgb;
            return this;
        }

        public Builder bandTransform(float sizeMultiplier, float yOffset, float zOffset, float pitchDeg, float yawDeg, float rollDeg) {
            this.bandSizeMultiplier = sizeMultiplier;
            this.bandYOffset = yOffset;
            this.bandZOffset = zOffset;
            this.bandPitchDeg = pitchDeg;
            this.bandYawDeg = yawDeg;
            this.bandRollDeg = rollDeg;
            return this;
        }

        public Builder eyeOverlayTexture(ResourceId eyeOverlayTexture) {
            this.eyeOverlayTexture = eyeOverlayTexture;
            return this;
        }

        public Builder modelYOffset(float modelYOffset) {
            this.modelYOffset = modelYOffset;
            return this;
        }

        public EntityVisualProfile build() {
            return new EntityVisualProfile(
                    active,
                    hideBossBar,
                    forceSittingPose,
                    renderAccessoryBand,
                    bandTexture,
                    bandColorRgb,
                    hasGlint,
                    renderBadge,
                    badgeColorRgb,
                    bandSizeMultiplier,
                    bandYOffset,
                    bandZOffset,
                    bandPitchDeg,
                    bandYawDeg,
                    bandRollDeg,
                    eyeOverlayTexture,
                    modelYOffset
            );
        }
    }
}
