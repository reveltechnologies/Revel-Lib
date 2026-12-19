package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.InteractionResult;

public interface BlockBehavior {
    BlockBehavior NONE = new BlockBehavior() {};

    /**
     * Called when a player right-clicks this block. Returning a consuming result
     * ({@link InteractionResult#SUCCESS} or {@link InteractionResult#CONSUME}) cancels the
     * block's default screen opening ({@code BlockSettings.screenId()}) and further block use
     * handling.
     */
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

    default void onLightningStrike(BlockEventContext context) {
    }
}
