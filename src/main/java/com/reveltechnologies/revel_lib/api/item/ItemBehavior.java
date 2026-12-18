package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.InteractionResult;

/**
 * Optional interaction and usage hooks for custom items.
 */
public interface ItemBehavior {
    ItemBehavior NONE = new ItemBehavior() {};

    default InteractionResult onUse(ItemUseContext context) {
        return InteractionResult.PASS;
    }

    default InteractionResult onUseOnBlock(ItemUseContext context) {
        return InteractionResult.PASS;
    }

    default void onFinishUsing(ItemUseContext context) {
    }
}
