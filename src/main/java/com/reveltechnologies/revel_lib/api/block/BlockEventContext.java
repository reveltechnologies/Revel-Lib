package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;

public record BlockEventContext(
        ResourceId blockId,
        BlockPos pos,
        boolean isClientSide
) {
}
