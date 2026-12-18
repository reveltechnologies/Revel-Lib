package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;

/**
 * Loader-agnostic context passed when an item is used in air or against a block.
 */
public record ItemUseContext(
        ResourceId itemId,
        BlockPos clickedPos,
        Direction clickedFace,
        boolean isClientSide,
        boolean isSneaking
) {
}
