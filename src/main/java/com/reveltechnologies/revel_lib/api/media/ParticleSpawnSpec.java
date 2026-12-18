package com.reveltechnologies.revel_lib.api.media;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

/**
 * Describes a particle effect spawned by a block (e.g. ambient display ticks) or an item (e.g. on use/swing).
 */
public record ParticleSpawnSpec(
        ResourceId particleId,
        float chance,
        int count,
        double offsetX,
        double offsetY,
        double offsetZ,
        double velocityX,
        double velocityY,
        double velocityZ
) {
    public ParticleSpawnSpec {
        Objects.requireNonNull(particleId, "particleId");
        if (chance < 0f || chance > 1f) {
            throw new IllegalArgumentException("chance must be in [0, 1]");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("count must be > 0");
        }
    }

    public static ParticleSpawnSpec of(ResourceId particleId) {
        return new ParticleSpawnSpec(particleId, 1.0f, 1, 0.5, 0.5, 0.5, 0.0, 0.0, 0.0);
    }

    public static ParticleSpawnSpec ambient(ResourceId particleId, float chance, double offsetX, double offsetY, double offsetZ) {
        return new ParticleSpawnSpec(particleId, chance, 1, offsetX, offsetY, offsetZ, 0.0, 0.02, 0.0);
    }

    public static Builder builder(ResourceId particleId) {
        return new Builder(particleId);
    }

    public static final class Builder {
        private final ResourceId particleId;
        private float chance = 1.0f;
        private int count = 1;
        private double offsetX = 0.5;
        private double offsetY = 0.5;
        private double offsetZ = 0.5;
        private double velocityX = 0.0;
        private double velocityY = 0.0;
        private double velocityZ = 0.0;

        public Builder(ResourceId particleId) {
            this.particleId = Objects.requireNonNull(particleId, "particleId");
        }

        public Builder chance(float chance) {
            this.chance = chance;
            return this;
        }

        public Builder count(int count) {
            this.count = count;
            return this;
        }

        public Builder offset(double x, double y, double z) {
            this.offsetX = x;
            this.offsetY = y;
            this.offsetZ = z;
            return this;
        }

        public Builder velocity(double vx, double vy, double vz) {
            this.velocityX = vx;
            this.velocityY = vy;
            this.velocityZ = vz;
            return this;
        }

        public ParticleSpawnSpec build() {
            return new ParticleSpawnSpec(particleId, chance, count, offsetX, offsetY, offsetZ, velocityX, velocityY, velocityZ);
        }
    }
}
