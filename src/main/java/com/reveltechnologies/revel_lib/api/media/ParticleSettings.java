package com.reveltechnologies.revel_lib.api.media;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Configuration for registering a custom particle type and its visual/physics behavior.
 */
public final class ParticleSettings {
    private final boolean overrideLimiter;
    private final List<ResourceId> textures;
    private final int lifetimeTicks;
    private final float gravity;
    private final float size;
    private final float alpha;
    private final float friction;
    private final boolean hasPhysics;
    private final int tintRgb;

    private ParticleSettings(Builder builder) {
        this.overrideLimiter = builder.overrideLimiter;
        this.textures = List.copyOf(builder.textures);
        this.lifetimeTicks = builder.lifetimeTicks;
        this.gravity = builder.gravity;
        this.size = builder.size;
        this.alpha = builder.alpha;
        this.friction = builder.friction;
        this.hasPhysics = builder.hasPhysics;
        this.tintRgb = builder.tintRgb;
    }

    public static ParticleSettings defaults() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean overrideLimiter() {
        return overrideLimiter;
    }

    public List<ResourceId> textures() {
        return textures;
    }

    public int lifetimeTicks() {
        return lifetimeTicks;
    }

    public float gravity() {
        return gravity;
    }

    public float size() {
        return size;
    }

    public float alpha() {
        return alpha;
    }

    public float friction() {
        return friction;
    }

    public boolean hasPhysics() {
        return hasPhysics;
    }

    /**
     * RGB color multiplier (default {@code 0xFFFFFF} for no tint).
     */
    public int tintRgb() {
        return tintRgb;
    }

    public static final class Builder {
        private boolean overrideLimiter = false;
        private final List<ResourceId> textures = new ArrayList<>();
        private int lifetimeTicks = 20;
        private float gravity = 0.0f;
        private float size = 0.1f;
        private float alpha = 1.0f;
        private float friction = 0.98f;
        private boolean hasPhysics = true;
        private int tintRgb = 0xFFFFFF;

        public Builder overrideLimiter(boolean overrideLimiter) {
            this.overrideLimiter = overrideLimiter;
            return this;
        }

        public Builder addTexture(ResourceId texture) {
            this.textures.add(Objects.requireNonNull(texture, "texture"));
            return this;
        }

        public Builder textures(List<ResourceId> textures) {
            this.textures.clear();
            if (textures != null) {
                textures.forEach(this::addTexture);
            }
            return this;
        }

        public Builder lifetimeTicks(int lifetimeTicks) {
            if (lifetimeTicks <= 0) {
                throw new IllegalArgumentException("lifetimeTicks must be > 0");
            }
            this.lifetimeTicks = lifetimeTicks;
            return this;
        }

        public Builder gravity(float gravity) {
            this.gravity = gravity;
            return this;
        }

        public Builder size(float size) {
            if (size <= 0f) {
                throw new IllegalArgumentException("size must be > 0");
            }
            this.size = size;
            return this;
        }

        public Builder alpha(float alpha) {
            this.alpha = Math.max(0f, Math.min(1f, alpha));
            return this;
        }

        public Builder friction(float friction) {
            this.friction = friction;
            return this;
        }

        public Builder hasPhysics(boolean hasPhysics) {
            this.hasPhysics = hasPhysics;
            return this;
        }

        public Builder tintRgb(int rgb) {
            this.tintRgb = rgb & 0xFFFFFF;
            return this;
        }

        public ParticleSettings build() {
            return new ParticleSettings(this);
        }
    }
}
