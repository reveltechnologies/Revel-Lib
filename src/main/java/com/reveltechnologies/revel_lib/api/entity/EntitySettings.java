package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EntitySettings {
    private final EntityCategory category;
    private final float width;
    private final float height;
    private final boolean fireImmune;
    private final int trackingRange;
    private final EntityAttributes attributes;
    private final List<EntityGoalSpec> goals;
    private final EntitySpawnRule spawnRule;
    private final boolean registerSpawnEgg;
    private final int eggPrimaryColorRgb;
    private final int eggSecondaryColorRgb;
    private final ResourceId textureId;
    private final ResourceId modelId;
    private final EntityBehavior behavior;

    private EntitySettings(Builder builder) {
        this.category = builder.category;
        this.width = builder.width;
        this.height = builder.height;
        this.fireImmune = builder.fireImmune;
        this.trackingRange = builder.trackingRange;
        this.attributes = builder.attributes;
        this.goals = List.copyOf(builder.goals);
        this.spawnRule = builder.spawnRule;
        this.registerSpawnEgg = builder.registerSpawnEgg;
        this.eggPrimaryColorRgb = builder.eggPrimaryColorRgb;
        this.eggSecondaryColorRgb = builder.eggSecondaryColorRgb;
        this.textureId = builder.textureId;
        this.modelId = builder.modelId;
        this.behavior = builder.behavior;
    }

    public static Builder builder(EntityCategory category) {
        return new Builder(category);
    }

    public EntityCategory category() {
        return category;
    }

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public boolean fireImmune() {
        return fireImmune;
    }

    public int trackingRange() {
        return trackingRange;
    }

    public EntityAttributes attributes() {
        return attributes;
    }

    public List<EntityGoalSpec> goals() {
        return goals;
    }

    public EntitySpawnRule spawnRule() {
        return spawnRule;
    }

    public boolean registerSpawnEgg() {
        return registerSpawnEgg;
    }

    public int eggPrimaryColorRgb() {
        return eggPrimaryColorRgb;
    }

    public int eggSecondaryColorRgb() {
        return eggSecondaryColorRgb;
    }

    public ResourceId textureId() {
        return textureId;
    }

    public ResourceId modelId() {
        return modelId;
    }

    public EntityBehavior behavior() {
        return behavior;
    }

    public static final class Builder {
        private final EntityCategory category;
        private float width = 0.6f;
        private float height = 1.8f;
        private boolean fireImmune = false;
        private int trackingRange = 64;
        private EntityAttributes attributes = EntityAttributes.builder().build();
        private final List<EntityGoalSpec> goals = new ArrayList<>();
        private EntitySpawnRule spawnRule;
        private boolean registerSpawnEgg = false;
        private int eggPrimaryColorRgb = 0xFFFFFF;
        private int eggSecondaryColorRgb = 0x888888;
        private ResourceId textureId;
        private ResourceId modelId;
        private EntityBehavior behavior = EntityBehavior.NONE;

        public Builder(EntityCategory category) {
            this.category = Objects.requireNonNull(category, "category");
        }

        public Builder sized(float width, float height) {
            if (width <= 0.0f || height <= 0.0f) {
                throw new IllegalArgumentException("width and height must be > 0");
            }
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder fireImmune(boolean fireImmune) {
            this.fireImmune = fireImmune;
            return this;
        }

        public Builder trackingRange(int trackingRange) {
            if (trackingRange < 1) {
                throw new IllegalArgumentException("trackingRange must be >= 1");
            }
            this.trackingRange = trackingRange;
            return this;
        }

        public Builder attributes(EntityAttributes attributes) {
            this.attributes = Objects.requireNonNull(attributes, "attributes");
            return this;
        }

        public Builder addGoal(EntityGoalSpec goal) {
            this.goals.add(Objects.requireNonNull(goal, "goal"));
            return this;
        }

        public Builder spawnRule(EntitySpawnRule spawnRule) {
            this.spawnRule = spawnRule;
            return this;
        }

        public Builder spawnEgg(int primaryColorRgb, int secondaryColorRgb) {
            this.registerSpawnEgg = true;
            this.eggPrimaryColorRgb = primaryColorRgb & 0xFFFFFF;
            this.eggSecondaryColorRgb = secondaryColorRgb & 0xFFFFFF;
            return this;
        }

        public Builder texture(ResourceId textureId) {
            this.textureId = textureId;
            return this;
        }

        public Builder model(ResourceId modelId) {
            this.modelId = modelId;
            return this;
        }

        public Builder behavior(EntityBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior");
            return this;
        }

        public EntitySettings build() {
            return new EntitySettings(this);
        }
    }
}
