package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.MiningTier;

import java.util.Objects;

public record ToolTierSpec(
        MiningTier miningTier,
        int uses,
        float speed,
        float attackDamageBonus,
        int enchantmentValue,
        ResourceId repairIngredientItem,
        ResourceId repairIngredientTag
) {
    public ToolTierSpec {
        Objects.requireNonNull(miningTier, "miningTier");
        if (uses < 1) {
            throw new IllegalArgumentException("uses must be >= 1");
        }
        if (speed <= 0.0f) {
            throw new IllegalArgumentException("speed must be > 0");
        }
        if (enchantmentValue < 0) {
            throw new IllegalArgumentException("enchantmentValue must be >= 0");
        }
    }

    public static ToolTierSpec of(
            MiningTier miningTier,
            int uses,
            float speed,
            float attackDamageBonus,
            int enchantmentValue,
            ResourceId repairIngredientItem
    ) {
        return new ToolTierSpec(miningTier, uses, speed, attackDamageBonus, enchantmentValue, repairIngredientItem, null);
    }

    public static ToolTierSpec withTagRepair(
            MiningTier miningTier,
            int uses,
            float speed,
            float attackDamageBonus,
            int enchantmentValue,
            ResourceId repairIngredientTag
    ) {
        return new ToolTierSpec(miningTier, uses, speed, attackDamageBonus, enchantmentValue, null, repairIngredientTag);
    }
}
