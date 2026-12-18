package com.reveltechnologies.revel_lib.api.render;

public record PartTransform(
        double translateX,
        double translateY,
        double translateZ,
        double pivotX,
        double pivotY,
        double pivotZ,
        float rotXDegrees,
        float rotYDegrees,
        float rotZDegrees,
        float scaleX,
        float scaleY,
        float scaleZ
) {
    public static PartTransform identity() {
        return new PartTransform(0, 0, 0, 0.5, 0.5, 0.5, 0, 0, 0, 1, 1, 1);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private double translateX = 0;
        private double translateY = 0;
        private double translateZ = 0;
        private double pivotX = 0.5;
        private double pivotY = 0.5;
        private double pivotZ = 0.5;
        private float rotXDegrees = 0;
        private float rotYDegrees = 0;
        private float rotZDegrees = 0;
        private float scaleX = 1;
        private float scaleY = 1;
        private float scaleZ = 1;

        public Builder translate(double x, double y, double z) {
            this.translateX = x;
            this.translateY = y;
            this.translateZ = z;
            return this;
        }

        public Builder pivot(double x, double y, double z) {
            this.pivotX = x;
            this.pivotY = y;
            this.pivotZ = z;
            return this;
        }

        public Builder rotate(float xDegrees, float yDegrees, float zDegrees) {
            this.rotXDegrees = xDegrees;
            this.rotYDegrees = yDegrees;
            this.rotZDegrees = zDegrees;
            return this;
        }

        public Builder scale(float x, float y, float z) {
            this.scaleX = x;
            this.scaleY = y;
            this.scaleZ = z;
            return this;
        }

        public Builder scale(float uniform) {
            return scale(uniform, uniform, uniform);
        }

        public PartTransform build() {
            return new PartTransform(
                    translateX, translateY, translateZ,
                    pivotX, pivotY, pivotZ,
                    rotXDegrees, rotYDegrees, rotZDegrees,
                    scaleX, scaleY, scaleZ
            );
        }
    }
}
