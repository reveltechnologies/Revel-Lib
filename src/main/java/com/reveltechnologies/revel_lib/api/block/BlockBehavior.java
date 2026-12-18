package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.InteractionResult;

/**
 * Optional lifecycle and interaction hooks for custom blocks.
 */
public interface BlockBehavior {
    BlockBehavior NONE = new BlockBehavior() {};

    default InteractionResult onUse(BlockUseContext context) {
        return InteractionResult.PASS;
    }

    default void onPlace(BlockEventContext context) {
    }

    default void onBreak(BlockEventContext context) {
    }

    default void onStepOn(BlockEventContext context) {
    }

    default void onRandomTick(BlockEventContext context) {
    }
}
