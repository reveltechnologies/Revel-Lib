package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;

public record ItemUseContext(
        ResourceId itemId,
        BlockPos clickedPos,
        Direction clickedFace,
        boolean isClientSide,
        boolean isSneaking
) {
}
