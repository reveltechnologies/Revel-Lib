package com.reveltechnologies.revel_lib.api.media;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record BeamEffectSpec(
        Style style,
        int colorRgb,
        float width,
        int durationTicks,
        float amplitude,
        ResourceId trailParticle
) {
    public enum Style {
        STRAIGHT,
        JAGGED,
        WAVE,
        HELIX,
        PARTICLES
    }

    public BeamEffectSpec {
        Objects.requireNonNull(style, "style");
        if (width <= 0.0f) {
            throw new IllegalArgumentException("width must be > 0");
        }
        if (durationTicks < 1) {
            throw new IllegalArgumentException("durationTicks must be >= 1");
        }
        if (amplitude < 0.0f) {
            throw new IllegalArgumentException("amplitude must be >= 0");
        }
        colorRgb = colorRgb & 0xFFFFFF;
    }

    public static Builder builder(Style style) {
        return new Builder(style);
    }

    public static final class Builder {
        private final Style style;
        private int colorRgb = 0xFFFFFF;
        private float width = 0.04f;
        private int durationTicks = 6;
        private float amplitude = 0.0f;
        private ResourceId trailParticle;

        public Builder(Style style) {
            this.style = Objects.requireNonNull(style, "style");
        }

        public Builder colorRgb(int colorRgb) {
            this.colorRgb = colorRgb;
            return this;
        }

        public Builder width(float width) {
            this.width = width;
            return this;
        }

        public Builder durationTicks(int durationTicks) {
            this.durationTicks = durationTicks;
            return this;
        }

        public Builder amplitude(float amplitude) {
            this.amplitude = amplitude;
            return this;
        }

        public Builder trailParticle(ResourceId trailParticle) {
            this.trailParticle = trailParticle;
            return this;
        }

        public BeamEffectSpec build() {
            return new BeamEffectSpec(style, colorRgb, width, durationTicks, amplitude, trailParticle);
        }
    }
}
