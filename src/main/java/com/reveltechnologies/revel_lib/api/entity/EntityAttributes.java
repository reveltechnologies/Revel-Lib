package com.reveltechnologies.revel_lib.api.entity;

public record EntityAttributes(
        double maxHealth,
        double movementSpeed,
        double attackDamage,
        double armor,
        double followRange,
        double knockbackResistance
) {
    public EntityAttributes {
        if (maxHealth <= 0.0) {
            throw new IllegalArgumentException("maxHealth must be > 0");
        }
        if (movementSpeed < 0.0) {
            throw new IllegalArgumentException("movementSpeed must be >= 0");
        }
        if (attackDamage < 0.0) {
            throw new IllegalArgumentException("attackDamage must be >= 0");
        }
        if (armor < 0.0) {
            throw new IllegalArgumentException("armor must be >= 0");
        }
        if (followRange < 0.0) {
            throw new IllegalArgumentException("followRange must be >= 0");
        }
        if (knockbackResistance < 0.0 || knockbackResistance > 1.0) {
            throw new IllegalArgumentException("knockbackResistance must be in [0, 1]");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private double maxHealth = 20.0;
        private double movementSpeed = 0.25;
        private double attackDamage = 2.0;
        private double armor = 0.0;
        private double followRange = 16.0;
        private double knockbackResistance = 0.0;

        public Builder maxHealth(double maxHealth) {
            this.maxHealth = maxHealth;
            return this;
        }

        public Builder movementSpeed(double movementSpeed) {
            this.movementSpeed = movementSpeed;
            return this;
        }

        public Builder attackDamage(double attackDamage) {
            this.attackDamage = attackDamage;
            return this;
        }

        public Builder armor(double armor) {
            this.armor = armor;
            return this;
        }

        public Builder followRange(double followRange) {
            this.followRange = followRange;
            return this;
        }

        public Builder knockbackResistance(double knockbackResistance) {
            this.knockbackResistance = knockbackResistance;
            return this;
        }

        public EntityAttributes build() {
            return new EntityAttributes(maxHealth, movementSpeed, attackDamage, armor, followRange, knockbackResistance);
        }
    }
}
