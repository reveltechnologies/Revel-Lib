package com.reveltechnologies.revel_lib.api.entity;

import java.util.Objects;

public record MountControlProfile(
        boolean enabled,
        MountMode activeMode,
        boolean allowModeSwitch,
        boolean allowFlying,
        boolean allowSwimming,
        double groundSpeedMultiplier,
        double flySpeedMultiplier,
        double swimSpeedMultiplier,
        float jumpStrength,
        boolean negateFallDamageWhenMounted,
        int passengerSeatLimit,
        double flyAscentSpeed,
        double flyDescentSpeed,
        float stepHeight,
        int doubleTapWindowMs
) {
    public enum MountMode {
        WALK,
        FLIGHT,
        SWIM
    }

    public static final MountControlProfile DISABLED = builder().enabled(false).build();

    public MountControlProfile {
        activeMode = Objects.requireNonNullElse(activeMode, MountMode.WALK);
        groundSpeedMultiplier = Math.max(0.05, groundSpeedMultiplier);
        flySpeedMultiplier = Math.max(0.05, flySpeedMultiplier);
        swimSpeedMultiplier = Math.max(0.05, swimSpeedMultiplier);
        jumpStrength = Math.max(0.0f, jumpStrength);
        passengerSeatLimit = Math.max(1, passengerSeatLimit);
        flyAscentSpeed = Math.max(0.05, flyAscentSpeed);
        flyDescentSpeed = Math.max(0.05, flyDescentSpeed);
        doubleTapWindowMs = Math.max(50, doubleTapWindowMs);
    }

    public MountControlProfile(
            boolean enabled,
            MountMode activeMode,
            boolean allowModeSwitch,
            boolean allowFlying,
            boolean allowSwimming,
            double groundSpeedMultiplier,
            double flySpeedMultiplier,
            double swimSpeedMultiplier,
            float jumpStrength,
            boolean negateFallDamageWhenMounted,
            int passengerSeatLimit,
            double flyAscentSpeed,
            double flyDescentSpeed
    ) {
        this(enabled, activeMode, allowModeSwitch, allowFlying, allowSwimming,
                groundSpeedMultiplier, flySpeedMultiplier, swimSpeedMultiplier,
                jumpStrength, negateFallDamageWhenMounted, passengerSeatLimit,
                flyAscentSpeed, flyDescentSpeed, 1.0f, 320);
    }

    public MountControlProfile(
            boolean enabled,
            MountMode activeMode,
            boolean allowModeSwitch,
            boolean allowFlying,
            boolean allowSwimming,
            double groundSpeedMultiplier,
            double flySpeedMultiplier,
            double swimSpeedMultiplier,
            float jumpStrength,
            boolean negateFallDamageWhenMounted,
            int passengerSeatLimit
    ) {
        this(enabled, activeMode, allowModeSwitch, allowFlying, allowSwimming,
                groundSpeedMultiplier, flySpeedMultiplier, swimSpeedMultiplier,
                jumpStrength, negateFallDamageWhenMounted, passengerSeatLimit, 0.35, 0.35, 1.0f, 320);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean enabled = true;
        private MountMode activeMode = MountMode.WALK;
        private boolean allowModeSwitch = false;
        private boolean allowFlying = false;
        private boolean allowSwimming = true;
        private double groundSpeedMultiplier = 1.0;
        private double flySpeedMultiplier = 1.0;
        private double swimSpeedMultiplier = 1.0;
        private float jumpStrength = 0.7f;
        private boolean negateFallDamageWhenMounted = true;
        private int passengerSeatLimit = 1;
        private double flyAscentSpeed = 0.35;
        private double flyDescentSpeed = 0.35;
        private float stepHeight = 1.0f;
        private int doubleTapWindowMs = 320;

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder activeMode(MountMode activeMode) {
            this.activeMode = activeMode;
            return this;
        }

        public Builder allowModeSwitch(boolean allowModeSwitch) {
            this.allowModeSwitch = allowModeSwitch;
            return this;
        }

        public Builder allowFlying(boolean allowFlying) {
            this.allowFlying = allowFlying;
            return this;
        }

        public Builder allowSwimming(boolean allowSwimming) {
            this.allowSwimming = allowSwimming;
            return this;
        }

        public Builder speedMultipliers(double ground, double fly, double swim) {
            this.groundSpeedMultiplier = ground;
            this.flySpeedMultiplier = fly;
            this.swimSpeedMultiplier = swim;
            return this;
        }

        public Builder jumpStrength(float jumpStrength) {
            this.jumpStrength = jumpStrength;
            return this;
        }

        public Builder negateFallDamageWhenMounted(boolean negateFallDamageWhenMounted) {
            this.negateFallDamageWhenMounted = negateFallDamageWhenMounted;
            return this;
        }

        public Builder passengerSeatLimit(int passengerSeatLimit) {
            this.passengerSeatLimit = passengerSeatLimit;
            return this;
        }

        public Builder flyVerticalSpeeds(double ascentSpeed, double descentSpeed) {
            this.flyAscentSpeed = ascentSpeed;
            this.flyDescentSpeed = descentSpeed;
            return this;
        }

        /**
         * Custom step height while mounted. Pass {@code <= 0} to leave vanilla step height untouched.
         */
        public Builder stepHeight(float stepHeight) {
            this.stepHeight = stepHeight;
            return this;
        }

        public Builder doubleTapWindowMs(int doubleTapWindowMs) {
            this.doubleTapWindowMs = doubleTapWindowMs;
            return this;
        }

        public MountControlProfile build() {
            return new MountControlProfile(
                    enabled,
                    activeMode,
                    allowModeSwitch,
                    allowFlying,
                    allowSwimming,
                    groundSpeedMultiplier,
                    flySpeedMultiplier,
                    swimSpeedMultiplier,
                    jumpStrength,
                    negateFallDamageWhenMounted,
                    passengerSeatLimit,
                    flyAscentSpeed,
                    flyDescentSpeed,
                    stepHeight,
                    doubleTapWindowMs
            );
        }
    }
}
