package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.effect.AttributeModifierSpec;

import java.util.Objects;

public record ItemAttributeModifier(EquipmentSlot slot, AttributeModifierSpec modifier) {
    public ItemAttributeModifier {
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(modifier, "modifier");
    }
}
