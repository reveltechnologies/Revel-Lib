package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.InteractionResult;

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

    default void onInventoryTick(ItemTickContext context) {
    }
}
