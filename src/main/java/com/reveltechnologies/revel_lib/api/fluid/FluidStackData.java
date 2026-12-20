package com.reveltechnologies.revel_lib.api.fluid;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;

import java.util.Objects;

public record FluidStackData(ResourceId fluidId, int amountMb, DataTag data) {
    public static final FluidStackData EMPTY = new FluidStackData(ResourceId.minecraft("empty"), 0, new DataTag());

    public FluidStackData {
        Objects.requireNonNull(fluidId, "fluidId");
        if (amountMb < 0) {
            throw new IllegalArgumentException("amountMb must be >= 0");
        }
        data = data == null ? new DataTag() : data;
    }

    public static FluidStackData of(ResourceId fluidId, int amountMb) {
        return new FluidStackData(fluidId, amountMb, new DataTag());
    }

    public boolean isEmpty() {
        return amountMb <= 0 || fluidId.equals(ResourceId.minecraft("empty"));
    }

    public FluidStackData withAmount(int newAmountMb) {
        return newAmountMb <= 0 ? EMPTY : new FluidStackData(fluidId, newAmountMb, data.copy());
    }

    public FluidStackData withData(DataTag newData) {
        return new FluidStackData(fluidId, amountMb, newData);
    }
}
