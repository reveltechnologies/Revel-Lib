package com.reveltechnologies.revel_lib.api.fluid;

import com.reveltechnologies.revel_lib.api.ResourceId;

public interface FluidStorage {
    ResourceId CAPABILITY_ID = ResourceId.of("revel_lib", "fluid_storage");

    FluidStackData getFluid();

    int getCapacityMb();

    int fill(FluidStackData resource, boolean simulate);

    FluidStackData drain(int maxDrainMb, boolean simulate);

    default boolean canFill() {
        return true;
    }

    default boolean canDrain() {
        return true;
    }

    default float getFillRatio() {
        int cap = getCapacityMb();
        return cap <= 0 ? 0.0f : Math.max(0.0f, Math.min(1.0f, (float) getFluid().amountMb() / (float) cap));
    }
}
