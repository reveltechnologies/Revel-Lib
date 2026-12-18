package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

public record BlockUseContext(
        WorldAccess world,
        ResourceId blockId,
        BlockPos pos,
        Direction hitFace,
        boolean isClientSide,
        boolean isSneaking
) {
}
