package com.reveltechnologies.revel_lib.api.block;

/**
 * Provides an RGB tint color ({@code 0xRRGGBB}) for a given block state and model {@code tintindex}.
 */
@FunctionalInterface
public interface BlockTintProvider {
    int getTintRgb(BlockStateSnapshot state, int tintIndex);
}
