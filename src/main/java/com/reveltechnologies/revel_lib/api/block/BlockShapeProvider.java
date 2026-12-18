package com.reveltechnologies.revel_lib.api.block;

@FunctionalInterface
public interface BlockShapeProvider {
    BlockShape getShape(BlockStateSnapshot state);
}
