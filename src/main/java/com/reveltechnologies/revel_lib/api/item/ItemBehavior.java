package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.InteractionResult;

public interface ItemBehavior {
    ItemBehavior NONE = new ItemBehavior() {};

    default InteractionResult onUse(ItemUseContext context) {
        return InteractionResult.PASS;
    }

    /**
     * Called when a player right-clicks a block while holding this item. Returning a consuming
     * result ({@link InteractionResult#SUCCESS} or {@link InteractionResult#CONSUME}) prevents
     * the target block's {@code onUse} handler and default screen from executing.
     */
    default InteractionResult onUseOnBlock(ItemUseContext context) {
        return InteractionResult.PASS;
    }

    default void onFinishUsing(ItemUseContext context) {
    }

    default void onInventoryTick(ItemTickContext context) {
    }
}
