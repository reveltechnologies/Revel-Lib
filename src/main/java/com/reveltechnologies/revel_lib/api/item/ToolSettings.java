package com.reveltechnologies.revel_lib.api.item;

import java.util.Objects;

public record ToolSettings(
        ToolType type,
        ToolTierSpec tier,
        float attackDamage,
        float attackSpeed
) {
    public ToolSettings {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(tier, "tier");
    }

    public static ToolSettings of(ToolType type, ToolTierSpec tier, float attackDamage, float attackSpeed) {
        return new ToolSettings(type, tier, attackDamage, attackSpeed);
    }
}
