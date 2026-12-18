package com.reveltechnologies.revel_lib.api.block;

/**
 * Client-side render layer for blocks (controls transparency and alpha clipping).
 */
public enum BlockRenderLayer {
    SOLID,
    CUTOUT,
    CUTOUT_MIPPED,
    TRANSLUCENT
}
