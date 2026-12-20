package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record DamageSpec(
        ResourceId damageType,
        float amount,
        Integer hurtTintRgb,
        boolean bypassArmor
) {
    public DamageSpec {
        Objects.requireNonNull(damageType, "damageType");
        if (amount < 0.0f) {
            throw new IllegalArgumentException("amount must be >= 0");
        }
        if (hurtTintRgb != null) {
            hurtTintRgb = hurtTintRgb & 0xFFFFFF;
        }
    }

    public static Builder builder(ResourceId damageType, float amount) {
        return new Builder(damageType, amount);
    }

    public static final class Builder {
        private final ResourceId damageType;
        private final float amount;
        private Integer hurtTintRgb;
        private boolean bypassArmor = false;

        public Builder(ResourceId damageType, float amount) {
            this.damageType = Objects.requireNonNull(damageType, "damageType");
            this.amount = amount;
        }

        public Builder hurtTintRgb(Integer hurtTintRgb) {
            this.hurtTintRgb = hurtTintRgb;
            return this;
        }

        public Builder bypassArmor(boolean bypassArmor) {
            this.bypassArmor = bypassArmor;
            return this;
        }

        public DamageSpec build() {
            return new DamageSpec(damageType, amount, hurtTintRgb, bypassArmor);
        }
    }
}
