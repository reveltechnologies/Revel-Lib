package com.reveltechnologies.revel_lib.api.compat;

import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;

/**
 * Optional rotational/kinetic output capability for soft compatibility with mods like Create
 * (exposing RPM, Stress Unit capacity, rotation axis, and cogwheel flags without a hard dependency).
 */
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
