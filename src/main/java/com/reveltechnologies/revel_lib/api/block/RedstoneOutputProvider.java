package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;
@FunctionalInterface
public interface RedstoneOutputProvider {
    int getRedstoneSignal(WorldAccess world, BlockPos pos, BlockStateSnapshot state, Direction side);
}
