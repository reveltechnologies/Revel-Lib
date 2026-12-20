package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;
@FunctionalInterface
public interface ComparatorOutputProvider {
    int getSignal(WorldAccess world, BlockPos pos, BlockStateSnapshot state);
}
