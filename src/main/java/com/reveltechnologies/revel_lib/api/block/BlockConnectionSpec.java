package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;
import java.util.function.Predicate;

public final class BlockConnectionSpec {
    public enum Form {
        SURFACE_WIRE,
        PIPE_3D
    }

    private final Form form;
    private final double thicknessPixels;
    private final boolean climbBlocks;
    private final Predicate<ResourceId> neighborFilter;

    private BlockConnectionSpec(Builder builder) {
        this.form = builder.form;
        this.thicknessPixels = builder.thicknessPixels;
        this.climbBlocks = builder.climbBlocks;
        this.neighborFilter = builder.neighborFilter;
    }

    public static Builder builder(Form form) {
        return new Builder(form);
    }

    public Form form() {
        return form;
    }

    public double thicknessPixels() {
        return thicknessPixels;
    }

    public boolean climbBlocks() {
        return climbBlocks;
    }

    public Predicate<ResourceId> neighborFilter() {
        return neighborFilter;
    }

    public static final class Builder {
        private final Form form;
        private double thicknessPixels = 4.0;
        private boolean climbBlocks = true;
        private Predicate<ResourceId> neighborFilter = id -> false;

        public Builder(Form form) {
            this.form = Objects.requireNonNull(form, "form");
        }

        public Builder thicknessPixels(double pixels) {
            if (pixels <= 0 || pixels > 16) {
                throw new IllegalArgumentException("thicknessPixels must be in (0, 16]");
            }
            this.thicknessPixels = pixels;
            return this;
        }

        public Builder climbBlocks(boolean climbBlocks) {
            this.climbBlocks = climbBlocks;
            return this;
        }

        public Builder connectsTo(Predicate<ResourceId> neighborFilter) {
            this.neighborFilter = Objects.requireNonNull(neighborFilter, "neighborFilter");
            return this;
        }

        public BlockConnectionSpec build() {
            return new BlockConnectionSpec(this);
        }
    }
}
