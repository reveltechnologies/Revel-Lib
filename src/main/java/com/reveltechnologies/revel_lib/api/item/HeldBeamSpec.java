package com.reveltechnologies.revel_lib.api.item;

import java.util.Objects;

public record HeldBeamSpec(
        String activeDataKey,
        double maxDistance,
        int colorRgb,
        float thickness,
        float impactFlareSize,
        boolean stopAtEntities,
        boolean visibleToAllPlayers,
        String requiredPositiveResourceKey,
        ProjectionMode projectionMode
) {
    public enum ProjectionMode {
        NONE,
        OTHER_HAND_BLOCK
    }

    public HeldBeamSpec {
        Objects.requireNonNull(activeDataKey, "activeDataKey");
        Objects.requireNonNull(projectionMode, "projectionMode");
        if (activeDataKey.isBlank()) {
            throw new IllegalArgumentException("activeDataKey must not be blank");
        }
        if (maxDistance <= 0.0) {
            throw new IllegalArgumentException("maxDistance must be > 0");
        }
        if (thickness <= 0.0f) {
            throw new IllegalArgumentException("thickness must be > 0");
        }
        if (impactFlareSize < 0.0f) {
            throw new IllegalArgumentException("impactFlareSize must be >= 0");
        }
        colorRgb = colorRgb & 0xFFFFFF;
    }

    public static Builder builder(String activeDataKey) {
        return new Builder(activeDataKey);
    }

    public static final class Builder {
        private final String activeDataKey;
        private double maxDistance = 64.0;
        private int colorRgb = 0x38F2FF;
        private float thickness = 0.025f;
        private float impactFlareSize = 0.16f;
        private boolean stopAtEntities = true;
        private boolean visibleToAllPlayers = true;
        private String requiredPositiveResourceKey;
        private ProjectionMode projectionMode = ProjectionMode.NONE;

        public Builder(String activeDataKey) {
            this.activeDataKey = Objects.requireNonNull(activeDataKey, "activeDataKey");
        }

        public Builder maxDistance(double maxDistance) {
            this.maxDistance = maxDistance;
            return this;
        }

        public Builder colorRgb(int colorRgb) {
            this.colorRgb = colorRgb;
            return this;
        }

        public Builder thickness(float thickness) {
            this.thickness = thickness;
            return this;
        }

        public Builder impactFlareSize(float impactFlareSize) {
            this.impactFlareSize = impactFlareSize;
            return this;
        }

        public Builder stopAtEntities(boolean stopAtEntities) {
            this.stopAtEntities = stopAtEntities;
            return this;
        }

        public Builder visibleToAllPlayers(boolean visibleToAllPlayers) {
            this.visibleToAllPlayers = visibleToAllPlayers;
            return this;
        }

        public Builder requiredPositiveResourceKey(String requiredPositiveResourceKey) {
            this.requiredPositiveResourceKey = requiredPositiveResourceKey;
            return this;
        }

        public Builder projectionMode(ProjectionMode projectionMode) {
            this.projectionMode = Objects.requireNonNull(projectionMode, "projectionMode");
            return this;
        }

        public HeldBeamSpec build() {
            return new HeldBeamSpec(
                    activeDataKey,
                    maxDistance,
                    colorRgb,
                    thickness,
                    impactFlareSize,
                    stopAtEntities,
                    visibleToAllPlayers,
                    requiredPositiveResourceKey,
                    projectionMode
            );
        }
    }
}
