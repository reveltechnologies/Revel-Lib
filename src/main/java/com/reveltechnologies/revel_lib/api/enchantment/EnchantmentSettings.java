package com.reveltechnologies.revel_lib.api.enchantment;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;

import java.util.List;
import java.util.Objects;

public final class EnchantmentSettings {
    private final EnchantmentTarget target;
    private final List<EquipmentSlot> slots;
    private final int maxLevel;
    private final int weight;
    private final int anvilCost;
    private final int minCostBase;
    private final int minCostPerLevel;
    private final int maxCostBase;
    private final int maxCostPerLevel;
    private final boolean treasureOnly;
    private final boolean curse;
    private final boolean tradeable;
    private final boolean discoverable;
    private final ResourceId supportedItemTag;
    private final EnchantmentBehavior behavior;

    private EnchantmentSettings(Builder builder) {
        this.target = builder.target;
        this.slots = List.copyOf(builder.slots);
        this.maxLevel = builder.maxLevel;
        this.weight = builder.weight;
        this.anvilCost = builder.anvilCost;
        this.minCostBase = builder.minCostBase;
        this.minCostPerLevel = builder.minCostPerLevel;
        this.maxCostBase = builder.maxCostBase;
        this.maxCostPerLevel = builder.maxCostPerLevel;
        this.treasureOnly = builder.treasureOnly;
        this.curse = builder.curse;
        this.tradeable = builder.tradeable;
        this.discoverable = builder.discoverable;
        this.supportedItemTag = builder.supportedItemTag;
        this.behavior = builder.behavior;
    }

    public static Builder builder(EnchantmentTarget target) {
        return new Builder(target);
    }

    public EnchantmentTarget target() {
        return target;
    }

    public List<EquipmentSlot> slots() {
        return slots;
    }

    public int maxLevel() {
        return maxLevel;
    }

    public int weight() {
        return weight;
    }

    public int anvilCost() {
        return anvilCost;
    }

    public int minCostBase() {
        return minCostBase;
    }

    public int minCostPerLevel() {
        return minCostPerLevel;
    }

    public int maxCostBase() {
        return maxCostBase;
    }

    public int maxCostPerLevel() {
        return maxCostPerLevel;
    }

    public boolean treasureOnly() {
        return treasureOnly;
    }

    public boolean curse() {
        return curse;
    }

    public boolean tradeable() {
        return tradeable;
    }

    public boolean discoverable() {
        return discoverable;
    }

    public ResourceId supportedItemTag() {
        return supportedItemTag;
    }

    public EnchantmentBehavior behavior() {
        return behavior;
    }

    public static final class Builder {
        private final EnchantmentTarget target;
        private List<EquipmentSlot> slots = List.of(EquipmentSlot.MAINHAND);
        private int maxLevel = 1;
        private int weight = 5;
        private int anvilCost = 2;
        private int minCostBase = 1;
        private int minCostPerLevel = 10;
        private int maxCostBase = 51;
        private int maxCostPerLevel = 10;
        private boolean treasureOnly = false;
        private boolean curse = false;
        private boolean tradeable = true;
        private boolean discoverable = true;
        private ResourceId supportedItemTag;
        private EnchantmentBehavior behavior = EnchantmentBehavior.NONE;

        public Builder(EnchantmentTarget target) {
            this.target = Objects.requireNonNull(target, "target");
        }

        public Builder slots(EquipmentSlot... slots) {
            this.slots = List.of(Objects.requireNonNull(slots, "slots"));
            return this;
        }

        public Builder maxLevel(int maxLevel) {
            if (maxLevel < 1) {
                throw new IllegalArgumentException("maxLevel must be >= 1");
            }
            this.maxLevel = maxLevel;
            return this;
        }

        public Builder weight(int weight) {
            if (weight < 1) {
                throw new IllegalArgumentException("weight must be >= 1");
            }
            this.weight = weight;
            return this;
        }

        public Builder anvilCost(int anvilCost) {
            if (anvilCost < 0) {
                throw new IllegalArgumentException("anvilCost must be >= 0");
            }
            this.anvilCost = anvilCost;
            return this;
        }

        public Builder minCost(int base, int perLevel) {
            this.minCostBase = base;
            this.minCostPerLevel = perLevel;
            return this;
        }

        public Builder maxCost(int base, int perLevel) {
            this.maxCostBase = base;
            this.maxCostPerLevel = perLevel;
            return this;
        }

        public Builder treasureOnly(boolean treasureOnly) {
            this.treasureOnly = treasureOnly;
            return this;
        }

        public Builder curse(boolean curse) {
            this.curse = curse;
            return this;
        }

        public Builder tradeable(boolean tradeable) {
            this.tradeable = tradeable;
            return this;
        }

        public Builder discoverable(boolean discoverable) {
            this.discoverable = discoverable;
            return this;
        }

        public Builder supportedItemTag(ResourceId supportedItemTag) {
            this.supportedItemTag = supportedItemTag;
            return this;
        }

        public Builder behavior(EnchantmentBehavior behavior) {
            this.behavior = Objects.requireNonNull(behavior, "behavior");
            return this;
        }

        public EnchantmentSettings build() {
            return new EnchantmentSettings(this);
        }
    }
}
