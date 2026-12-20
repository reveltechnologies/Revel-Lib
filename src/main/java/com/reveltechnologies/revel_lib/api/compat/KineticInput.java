package com.reveltechnologies.revel_lib.api.compat;

import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
public interface KineticInput {
    ResourceId CAPABILITY_ID = ResourceId.of("revel_lib", "kinetic_input");
    float getStressImpact();
    float getInputRpm();
    void onKineticTick(float rpm, float availableStress);

    Direction getAxisDirection();

    default boolean isCogwheel() {
        return true;
    }

    default boolean isLargeCogwheel() {
        return false;
    }
}
