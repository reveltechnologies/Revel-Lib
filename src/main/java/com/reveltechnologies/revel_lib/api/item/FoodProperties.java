package com.reveltechnologies.revel_lib.api.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Food properties for edible items.
 */
public final class FoodProperties {
    private final int nutrition;
    private final float saturationModifier;
    private final boolean alwaysEdible;
    private final boolean fastFood;
    private final boolean meat;
    private final List<StatusEffectSpec> effects;

    private FoodProperties(Builder builder) {
        this.nutrition = builder.nutrition;
        this.saturationModifier = builder.saturationModifier;
        this.alwaysEdible = builder.alwaysEdible;
        this.fastFood = builder.fastFood;
        this.meat = builder.meat;
        this.effects = List.copyOf(builder.effects);
    }

    public static Builder builder() {
        return new Builder();
    }

    public int nutrition() {
        return nutrition;
    }

    public float saturationModifier() {
        return saturationModifier;
    }

    public boolean alwaysEdible() {
        return alwaysEdible;
    }

    public boolean fastFood() {
        return fastFood;
    }

    public boolean meat() {
        return meat;
    }

    public List<StatusEffectSpec> effects() {
        return effects;
    }

    public static final class Builder {
        private int nutrition;
        private float saturationModifier;
        private boolean alwaysEdible;
        private boolean fastFood;
        private boolean meat;
        private final List<StatusEffectSpec> effects = new ArrayList<>();

        public Builder nutrition(int nutrition) {
            if (nutrition < 0) {
                throw new IllegalArgumentException("nutrition must be >= 0");
            }
            this.nutrition = nutrition;
            return this;
        }

        public Builder saturationModifier(float saturationModifier) {
            this.saturationModifier = saturationModifier;
            return this;
        }

        public Builder alwaysEdible(boolean alwaysEdible) {
            this.alwaysEdible = alwaysEdible;
            return this;
        }

        public Builder alwaysEdible() {
            return alwaysEdible(true);
        }

        public Builder fastFood(boolean fastFood) {
            this.fastFood = fastFood;
            return this;
        }

        public Builder fastFood() {
            return fastFood(true);
        }

        public Builder meat(boolean meat) {
            this.meat = meat;
            return this;
        }

        public Builder meat() {
            return meat(true);
        }

        public Builder addEffect(StatusEffectSpec effect) {
            this.effects.add(Objects.requireNonNull(effect, "effect"));
            return this;
        }

        public FoodProperties build() {
            return new FoodProperties(this);
        }
    }
}
