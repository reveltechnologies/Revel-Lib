package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;

/**
 * Loader-agnostic context passed for block world events (place, break, step, random tick).
 */
public record BlockEventContext(
        ResourceId blockId,
        BlockPos pos,
        boolean isClientSide
) {
}
