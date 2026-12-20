package com.reveltechnologies.revel_lib.api.effect;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class StatusEffectSettings {
    private final EffectCategory category;
    private final int colorRgb;
    private final boolean instant;
    private final ResourceId iconTexture;
    private final List<AttributeModifierSpec> attributeModifiers;
    private final StatusEffectBehavior behavior;

    private StatusEffectSettings(Builder builder) {
        this.category = builder.category;
        this.colorRgb = builder.colorRgb;
        this.instant = builder.instant;
        this.iconTexture = builder.iconTexture;
        this.attributeModifiers = List.copyOf(builder.attributeModifiers);
        this.behavior = builder.behavior;
    }

    public static Builder builder(EffectCategory category, int colorRgb) {
        return new Builder(category, colorRgb);
    }

    public EffectCategory category() {
        return category;
    }

    public int colorRgb() {
        return colorRgb;
    }

    public boolean instant() {
        return instant;
    }

    public ResourceId iconTexture() {
        return iconTexture;
    }

    public List<AttributeModifierSpec> attributeModifiers() {
        return attributeModifiers;
    }

    public StatusEffectBehavior behavior() {
        return behavior;
    }

    public static final class Builder {
        private final EffectCategory category;
        private final int colorRgb;
        private boolean instant = false;
        private ResourceId iconTexture;
        private final List<AttributeModifierSpec> attributeModifiers = new ArrayList<>();
        private StatusEffectBehavior behavior = StatusEffectBehavior.NONE;

        public Builder(EffectCategory category, int colorRgb) {
            this.category = Objects.requireNonNull(category, "category");
            this.colorRgb = colorRgb & 0xFFFFFF;
        }

        public Builder instant(boolean instant) {
            this.instant = instant;
            return this;
        }

        public Builder iconTexture(ResourceId iconTexture) {
            this.iconTexture = iconTexture;
            return this;
        }

        public Builder addAttributeModifier(AttributeModifierSpec modifier) {
            this.attributeModifiers.add(Objects.requireNonNull(modifier, "modifier"));
            return this;
        }

        public Builder behavior(StatusEffectBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior");
            return this;
        }

        public StatusEffectSettings build() {
            return new StatusEffectSettings(this);
        }
    }
}
