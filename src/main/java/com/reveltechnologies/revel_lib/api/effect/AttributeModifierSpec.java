package com.reveltechnologies.revel_lib.api.effect;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record AttributeModifierSpec(
        ResourceId attributeId,
        ResourceId modifierId,
        double amount,
        Operation operation
) {
    public enum Operation {
        ADD_VALUE,
        ADD_MULTIPLIED_BASE,
        ADD_MULTIPLIED_TOTAL
    }

    public AttributeModifierSpec {
        Objects.requireNonNull(attributeId, "attributeId");
        Objects.requireNonNull(modifierId, "modifierId");
        Objects.requireNonNull(operation, "operation");
    }
}
