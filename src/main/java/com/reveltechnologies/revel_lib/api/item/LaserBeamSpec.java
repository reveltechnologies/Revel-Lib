package com.reveltechnologies.revel_lib.api.item;

import java.util.Objects;

/**
 * Declares a continuous fullbright raycast laser beam rendered from a held item's tip when its
 * active flag in {@link ItemStackData#data()} is {@code true}.
 *
 * <p>Platform adapters should perform a continuous client-side raycast from the holder's eye
 * position along their look vector up to {@code maxDistance}, stop at the first solid block or
 * entity (when {@code stopAtEntities} is true), render the unlit glowing beam line and impact
 * flare billboard, sync the active state so all nearby players see the beam, and hide the beam
 * immediately when the player switches away, drops, or stows the item.</p>
 *
 * <p>When {@code projectOtherHandBlock} is {@code true} and the holder's other hand contains a
 * block item, platform adapters should render a translucent glowing holographic ghost preview of
 * that block at the looked location for all nearby players in multiplayer without modifying,
 * deleting, or replacing any real block even when overlapping/colliding with existing blocks or
 * panes.</p>
 */
public record LaserBeamSpec(
        String activeDataKey,
        double maxDistance,
        int colorRgb,
        float beamThickness,
        float flareSize,
        boolean stopAtEntities,
        boolean visibleToAllPlayers,
        boolean requirePositiveEnergy,
        boolean projectOtherHandBlock
) {
    public LaserBeamSpec(
            String activeDataKey,
            double maxDistance,
            int colorRgb,
            float beamThickness,
            float flareSize,
            boolean stopAtEntities,
            boolean visibleToAllPlayers,
            boolean requirePositiveEnergy
    ) {
        this(activeDataKey, maxDistance, colorRgb, beamThickness, flareSize,
                stopAtEntities, visibleToAllPlayers, requirePositiveEnergy, false);
    }
    public LaserBeamSpec {
        Objects.requireNonNull(activeDataKey, "activeDataKey");
        if (activeDataKey.isBlank()) {
            throw new IllegalArgumentException("activeDataKey must not be blank");
        }
        if (maxDistance <= 0.0) {
            throw new IllegalArgumentException("maxDistance must be > 0");
        }
        if (beamThickness <= 0.0f) {
            throw new IllegalArgumentException("beamThickness must be > 0");
        }
        if (flareSize < 0.0f) {
            throw new IllegalArgumentException("flareSize must be >= 0");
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
        private float beamThickness = 0.025f;
        private float flareSize = 0.16f;
        private boolean stopAtEntities = true;
        private boolean visibleToAllPlayers = true;
        private boolean requirePositiveEnergy = true;
        private boolean projectOtherHandBlock = false;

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

        public Builder beamThickness(float beamThickness) {
            this.beamThickness = beamThickness;
            return this;
        }

        public Builder flareSize(float flareSize) {
            this.flareSize = flareSize;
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

        public Builder requirePositiveEnergy(boolean requirePositiveEnergy) {
            this.requirePositiveEnergy = requirePositiveEnergy;
            return this;
        }

        public Builder projectOtherHandBlock(boolean projectOtherHandBlock) {
            this.projectOtherHandBlock = projectOtherHandBlock;
            return this;
        }

        public LaserBeamSpec build() {
            return new LaserBeamSpec(
                    activeDataKey,
                    maxDistance,
                    colorRgb,
                    beamThickness,
                    flareSize,
                    stopAtEntities,
                    visibleToAllPlayers,
                    requirePositiveEnergy,
                    projectOtherHandBlock
            );
        }
    }
}
