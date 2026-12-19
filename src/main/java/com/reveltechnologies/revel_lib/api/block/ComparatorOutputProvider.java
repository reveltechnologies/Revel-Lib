package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

/**
 * Provides a dynamic redstone comparator analog output signal ({@code 0..15}) for a block.
 */
@FunctionalInterface
public interface ComparatorOutputProvider {
    int getSignal(WorldAccess world, BlockPos pos, BlockStateSnapshot state);
}
