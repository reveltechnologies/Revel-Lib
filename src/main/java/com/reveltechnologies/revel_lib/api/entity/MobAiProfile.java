package com.reveltechnologies.revel_lib.api.entity;

import java.util.Objects;

public record MobAiProfile(
        boolean active,
        boolean sitting,
        MovementMode movementMode,
        CombatStance combatStance,
        double followStartDistance,
        double followStopDistance,
        double teleportStartDistance,
        double teleportMinDistance,
        double teleportMaxDistance,
        double speedModifier,
        double anchorX,
        double anchorY,
        double anchorZ,
        double anchorRadius,
        boolean allowTeleport,
        boolean lowerToGroundWhenSitting,
        double flySpeedMultiplier,
        double swimSpeedMultiplier,
        double meleeAttackDamageFallback,
        int meleeCooldownTicks,
        boolean allowWaterTeleport,
        boolean allowAirTeleport,
        boolean preferRangedAttack,
        boolean defendAllies,
        boolean retaliateWhenHurt
) {
    public enum MovementMode {
        STILL,
        FOLLOW,
        WANDER,
        ANCHOR
    }

    public enum CombatStance {
        PASSIVE,
        DEFENSIVE,
        ASSIST,
        AGGRESSIVE
    }

    public static final MobAiProfile INACTIVE = builder().active(false).build();

    public MobAiProfile {
        movementMode = Objects.requireNonNullElse(movementMode, MovementMode.FOLLOW);
        combatStance = Objects.requireNonNullElse(combatStance, CombatStance.DEFENSIVE);
        followStartDistance = Math.max(0.5, followStartDistance);
        followStopDistance = Math.max(0.5, Math.min(followStartDistance, followStopDistance));
        teleportStartDistance = Math.max(2.0, teleportStartDistance);
        teleportMinDistance = Math.max(1.0, teleportMinDistance);
        teleportMaxDistance = Math.max(teleportMinDistance, teleportMaxDistance);
        speedModifier = Math.max(0.1, speedModifier);
        anchorRadius = Math.max(1.0, anchorRadius);
        flySpeedMultiplier = Math.max(0.1, flySpeedMultiplier);
        swimSpeedMultiplier = Math.max(0.1, swimSpeedMultiplier);
        meleeAttackDamageFallback = Math.max(0.0, meleeAttackDamageFallback);
        meleeCooldownTicks = Math.max(1, meleeCooldownTicks);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean active = true;
        private boolean sitting = false;
        private MovementMode movementMode = MovementMode.FOLLOW;
        private CombatStance combatStance = CombatStance.DEFENSIVE;
        private double followStartDistance = 10.0;
        private double followStopDistance = 3.0;
        private double teleportStartDistance = 14.0;
        private double teleportMinDistance = 2.0;
        private double teleportMaxDistance = 6.0;
        private double speedModifier = 1.0;
        private double anchorX = 0.0;
        private double anchorY = 0.0;
        private double anchorZ = 0.0;
        private double anchorRadius = 16.0;
        private boolean allowTeleport = true;
        private boolean lowerToGroundWhenSitting = true;
        private double flySpeedMultiplier = 1.0;
        private double swimSpeedMultiplier = 1.0;
        private double meleeAttackDamageFallback = 4.0;
        private int meleeCooldownTicks = 20;
        private boolean allowWaterTeleport = false;
        private boolean allowAirTeleport = true;
        private boolean preferRangedAttack = true;
        private boolean defendAllies = true;
        private boolean retaliateWhenHurt = true;

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public Builder sitting(boolean sitting) {
            this.sitting = sitting;
            return this;
        }

        public Builder movementMode(MovementMode movementMode) {
            this.movementMode = movementMode;
            return this;
        }

        public Builder combatStance(CombatStance combatStance) {
            this.combatStance = combatStance;
            return this;
        }

        public Builder followDistances(double startDistance, double stopDistance) {
            this.followStartDistance = startDistance;
            this.followStopDistance = stopDistance;
            return this;
        }

        public Builder teleportDistances(double startDistance, double minDistance, double maxDistance) {
            this.teleportStartDistance = startDistance;
            this.teleportMinDistance = minDistance;
            this.teleportMaxDistance = maxDistance;
            return this;
        }

        public Builder speedModifier(double speedModifier) {
            this.speedModifier = speedModifier;
            return this;
        }

        public Builder anchor(double x, double y, double z, double radius) {
            this.anchorX = x;
            this.anchorY = y;
            this.anchorZ = z;
            this.anchorRadius = radius;
            return this;
        }

        public Builder allowTeleport(boolean allowTeleport) {
            this.allowTeleport = allowTeleport;
            return this;
        }

        public Builder lowerToGroundWhenSitting(boolean lowerToGroundWhenSitting) {
            this.lowerToGroundWhenSitting = lowerToGroundWhenSitting;
            return this;
        }

        public Builder flySpeedMultiplier(double flySpeedMultiplier) {
            this.flySpeedMultiplier = flySpeedMultiplier;
            return this;
        }

        public Builder swimSpeedMultiplier(double swimSpeedMultiplier) {
            this.swimSpeedMultiplier = swimSpeedMultiplier;
            return this;
        }

        public Builder meleeAttack(double fallbackDamage, int cooldownTicks) {
            this.meleeAttackDamageFallback = fallbackDamage;
            this.meleeCooldownTicks = cooldownTicks;
            return this;
        }

        public Builder teleportEnvironments(boolean allowWaterTeleport, boolean allowAirTeleport) {
            this.allowWaterTeleport = allowWaterTeleport;
            this.allowAirTeleport = allowAirTeleport;
            return this;
        }

        public Builder preferRangedAttack(boolean preferRangedAttack) {
            this.preferRangedAttack = preferRangedAttack;
            return this;
        }

        public Builder defendAllies(boolean defendAllies) {
            this.defendAllies = defendAllies;
            return this;
        }

        public Builder retaliateWhenHurt(boolean retaliateWhenHurt) {
            this.retaliateWhenHurt = retaliateWhenHurt;
            return this;
        }

        public MobAiProfile build() {
            return new MobAiProfile(
                    active,
                    sitting,
                    movementMode,
                    combatStance,
                    followStartDistance,
                    followStopDistance,
                    teleportStartDistance,
                    teleportMinDistance,
                    teleportMaxDistance,
                    speedModifier,
                    anchorX,
                    anchorY,
                    anchorZ,
                    anchorRadius,
                    allowTeleport,
                    lowerToGroundWhenSitting,
                    flySpeedMultiplier,
                    swimSpeedMultiplier,
                    meleeAttackDamageFallback,
                    meleeCooldownTicks,
                    allowWaterTeleport,
                    allowAirTeleport,
                    preferRangedAttack,
                    defendAllies,
                    retaliateWhenHurt
            );
        }
    }
}
