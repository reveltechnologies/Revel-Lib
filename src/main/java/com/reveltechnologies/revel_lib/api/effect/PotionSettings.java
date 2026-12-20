package com.reveltechnologies.revel_lib.api.effect;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;

import java.util.List;
import java.util.Objects;

public record PotionSettings(
        List<StatusEffectSpec> effects,
        ResourceId basePotion,
        ResourceId brewingIngredient
) {
    public PotionSettings {
        effects = effects == null ? List.of() : List.copyOf(effects);
    }

    public static PotionSettings of(List<StatusEffectSpec> effects) {
        return new PotionSettings(Objects.requireNonNull(effects, "effects"), null, null);
    }

    public static PotionSettings brewable(
            List<StatusEffectSpec> effects,
            ResourceId basePotion,
            ResourceId brewingIngredient
    ) {
        return new PotionSettings(
                Objects.requireNonNull(effects, "effects"),
                Objects.requireNonNull(basePotion, "basePotion"),
                Objects.requireNonNull(brewingIngredient, "brewingIngredient")
        );
    }
}
