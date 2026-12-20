package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

/**
 * Provides directional redstone signal output (0..15) emitted by a block on a given side.
 */
@FunctionalInterface
public interface RedstoneOutputProvider {
    int getRedstoneSignal(WorldAccess world, BlockPos pos, BlockStateSnapshot state, Direction side);
}
