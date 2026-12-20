package com.reveltechnologies.revel_lib.api.block;
@FunctionalInterface
public interface BlockTintProvider {
    int getTintRgb(BlockStateSnapshot state, int tintIndex);
}
