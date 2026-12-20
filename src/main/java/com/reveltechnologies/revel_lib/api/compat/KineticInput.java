package com.reveltechnologies.revel_lib.api.compat;

import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;

/**
 * Optional rotational/kinetic input capability for soft compatibility with mods like Create
 * (receiving RPM and available Stress Units without a hard dependency).
 */
public interface KineticInput {
    ResourceId CAPABILITY_ID = ResourceId.of("revel_lib", "kinetic_input");

    /**
     * Stress impact per RPM consumed by this block (in SU/RPM).
     */
    float getStressImpact();

    /**
     * Current received rotational speed in RPM (signed for rotation direction).
     */
    float getInputRpm();

    /**
     * Called each tick by a platform or kinetic compatibility layer to supply incoming RPM and
     * available Stress Units.
     */
    void onKineticTick(float rpm, float availableStress);

    Direction getAxisDirection();

    default boolean isCogwheel() {
        return true;
    }

    default boolean isLargeCogwheel() {
        return false;
    }
}
