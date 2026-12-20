package com.reveltechnologies.revel_lib.api.compat;

import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
public interface KineticOutput {
    ResourceId CAPABILITY_ID = ResourceId.of("revel_lib", "kinetic_output");

    float getGeneratedRpm();

    float getStressCapacity();

    Direction getAxisDirection();

    default boolean isCogwheel() {
        return true;
    }

    default boolean isLargeCogwheel() {
        return false;
    }
}
