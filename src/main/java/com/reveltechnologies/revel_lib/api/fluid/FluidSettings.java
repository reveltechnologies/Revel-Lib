package com.reveltechnologies.revel_lib.api.fluid;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public final class FluidSettings {
    private final ResourceId stillTexture;
    private final ResourceId flowingTexture;
    private final int tintColorRgb;
    private final int density;
    private final int viscosity;
    private final int temperatureKelvin;
    private final int lightLevel;
    private final int slopeFindDistance;
    private final int levelDecreasePerBlock;
    private final int tickRate;
    private final boolean gaseous;
    private final boolean registerBucket;
    private final boolean registerBlock;
    private final ResourceId creativeTab;

    private FluidSettings(Builder builder) {
        this.stillTexture = builder.stillTexture;
        this.flowingTexture = builder.flowingTexture;
        this.tintColorRgb = builder.tintColorRgb;
        this.density = builder.density;
        this.viscosity = builder.viscosity;
        this.temperatureKelvin = builder.temperatureKelvin;
        this.lightLevel = builder.lightLevel;
        this.slopeFindDistance = builder.slopeFindDistance;
        this.levelDecreasePerBlock = builder.levelDecreasePerBlock;
        this.tickRate = builder.tickRate;
        this.gaseous = builder.gaseous;
        this.registerBucket = builder.registerBucket;
        this.registerBlock = builder.registerBlock;
        this.creativeTab = builder.creativeTab;
    }

    public static Builder builder(ResourceId stillTexture, ResourceId flowingTexture) {
        return new Builder(stillTexture, flowingTexture);
    }

    public ResourceId stillTexture() {
        return stillTexture;
    }

    public ResourceId flowingTexture() {
        return flowingTexture;
    }

    public int tintColorRgb() {
        return tintColorRgb;
    }

    public int density() {
        return density;
    }

    public int viscosity() {
        return viscosity;
    }

    public int temperatureKelvin() {
        return temperatureKelvin;
    }

    public int lightLevel() {
        return lightLevel;
    }

    public int slopeFindDistance() {
        return slopeFindDistance;
    }

    public int levelDecreasePerBlock() {
        return levelDecreasePerBlock;
    }

    public int tickRate() {
        return tickRate;
    }

    public boolean gaseous() {
        return gaseous;
    }

    public boolean registerBucket() {
        return registerBucket;
    }

    public boolean registerBlock() {
        return registerBlock;
    }

    public ResourceId creativeTab() {
        return creativeTab;
    }

    public static final class Builder {
        private final ResourceId stillTexture;
        private final ResourceId flowingTexture;
        private int tintColorRgb = 0xFFFFFF;
        private int density = 1000;
        private int viscosity = 1000;
        private int temperatureKelvin = 300;
        private int lightLevel = 0;
        private int slopeFindDistance = 4;
        private int levelDecreasePerBlock = 1;
        private int tickRate = 5;
        private boolean gaseous = false;
        private boolean registerBucket = true;
        private boolean registerBlock = true;
        private ResourceId creativeTab;

        public Builder(ResourceId stillTexture, ResourceId flowingTexture) {
            this.stillTexture = Objects.requireNonNull(stillTexture, "stillTexture");
            this.flowingTexture = Objects.requireNonNull(flowingTexture, "flowingTexture");
        }

        public Builder tintColorRgb(int tintColorRgb) {
            this.tintColorRgb = tintColorRgb & 0xFFFFFF;
            return this;
        }

        public Builder density(int density) {
            this.density = density;
            return this;
        }

        public Builder viscosity(int viscosity) {
            this.viscosity = viscosity;
            return this;
        }

        public Builder temperatureKelvin(int temperatureKelvin) {
            this.temperatureKelvin = temperatureKelvin;
            return this;
        }

        public Builder lightLevel(int lightLevel) {
            if (lightLevel < 0 || lightLevel > 15) {
                throw new IllegalArgumentException("lightLevel must be in [0, 15]");
            }
            this.lightLevel = lightLevel;
            return this;
        }

        public Builder slopeFindDistance(int slopeFindDistance) {
            this.slopeFindDistance = slopeFindDistance;
            return this;
        }

        public Builder levelDecreasePerBlock(int levelDecreasePerBlock) {
            this.levelDecreasePerBlock = levelDecreasePerBlock;
            return this;
        }

        public Builder tickRate(int tickRate) {
            this.tickRate = tickRate;
            return this;
        }

        public Builder gaseous(boolean gaseous) {
            this.gaseous = gaseous;
            return this;
        }

        public Builder registerBucket(boolean registerBucket) {
            this.registerBucket = registerBucket;
            return this;
        }

        public Builder registerBlock(boolean registerBlock) {
            this.registerBlock = registerBlock;
            return this;
        }

        public Builder creativeTab(ResourceId creativeTab) {
            this.creativeTab = creativeTab;
            return this;
        }

        public FluidSettings build() {
            return new FluidSettings(this);
        }
    }
}
