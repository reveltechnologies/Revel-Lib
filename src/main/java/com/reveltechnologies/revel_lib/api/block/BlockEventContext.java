package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

public record BlockEventContext(
        WorldAccess world,
        ResourceId blockId,
        BlockPos pos,
        boolean isClientSide
) {
}
