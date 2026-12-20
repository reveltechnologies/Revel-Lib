package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

/**
 * Declarative underground ore worldgen specification synthesized by {@link AutoResourceGenerator}
 * into configured features, placed features, and Forge/NeoForge biome modifiers.
 */
public final class OreGenerationSpec {
    private final ResourceId id;
    private final ResourceId stoneOreBlock;
    private final ResourceId deepslateOreBlock;
    private final int veinSize;
    private final int veinsPerChunk;
    private final int minY;
    private final int maxY;
    private final boolean triangleDistribution;
    private final String biomeTag;

    private OreGenerationSpec(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "id");
        this.stoneOreBlock = Objects.requireNonNull(builder.stoneOreBlock, "stoneOreBlock");
        this.deepslateOreBlock = builder.deepslateOreBlock;
        if (builder.veinSize < 1) {
            throw new IllegalArgumentException("veinSize must be >= 1");
        }
        if (builder.veinsPerChunk < 1) {
            throw new IllegalArgumentException("veinsPerChunk must be >= 1");
        }
        if (builder.minY > builder.maxY) {
            throw new IllegalArgumentException("minY must be <= maxY");
        }
        this.veinSize = builder.veinSize;
        this.veinsPerChunk = builder.veinsPerChunk;
        this.minY = builder.minY;
        this.maxY = builder.maxY;
        this.triangleDistribution = builder.triangleDistribution;
        this.biomeTag = Objects.requireNonNull(builder.biomeTag, "biomeTag");
    }

    public static Builder builder(ResourceId id, ResourceId stoneOreBlock) {
        return new Builder(id, stoneOreBlock);
    }

    public ResourceId id() {
        return id;
    }

    public ResourceId stoneOreBlock() {
        return stoneOreBlock;
    }

    public ResourceId deepslateOreBlock() {
        return deepslateOreBlock;
    }

    public int veinSize() {
        return veinSize;
    }

    public int veinsPerChunk() {
        return veinsPerChunk;
    }

    public int minY() {
        return minY;
    }

    public int maxY() {
        return maxY;
    }

    public boolean triangleDistribution() {
        return triangleDistribution;
    }

    public String biomeTag() {
        return biomeTag;
    }

    public static final class Builder {
        private final ResourceId id;
        private final ResourceId stoneOreBlock;
        private ResourceId deepslateOreBlock;
        private int veinSize = 8;
        private int veinsPerChunk = 6;
        private int minY = -32;
        private int maxY = 48;
        private boolean triangleDistribution = true;
        private String biomeTag = "#minecraft:is_overworld";

        private Builder(ResourceId id, ResourceId stoneOreBlock) {
            this.id = Objects.requireNonNull(id, "id");
            this.stoneOreBlock = Objects.requireNonNull(stoneOreBlock, "stoneOreBlock");
        }

        public Builder deepslateOre(ResourceId deepslateOreBlock) {
            this.deepslateOreBlock = deepslateOreBlock;
            return this;
        }

        public Builder veinSize(int veinSize) {
            this.veinSize = veinSize;
            return this;
        }

        public Builder veinsPerChunk(int veinsPerChunk) {
            this.veinsPerChunk = veinsPerChunk;
            return this;
        }

        public Builder heightRange(int minY, int maxY) {
            this.minY = minY;
            this.maxY = maxY;
            return this;
        }

        public Builder triangleDistribution(boolean triangleDistribution) {
            this.triangleDistribution = triangleDistribution;
            return this;
        }

        public Builder biomeTag(String biomeTag) {
            this.biomeTag = Objects.requireNonNull(biomeTag, "biomeTag");
            return this;
        }

        public OreGenerationSpec build() {
            return new OreGenerationSpec(this);
        }
    }
}
