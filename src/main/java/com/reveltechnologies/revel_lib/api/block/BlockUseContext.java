package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;

/**
 * Loader-agnostic context passed when a player interacts with (right-clicks) a block.
 */
public record BlockUseContext(
        ResourceId blockId,
        BlockPos pos,
        Direction hitFace,
        boolean isClientSide,
        boolean isSneaking
) {
}
