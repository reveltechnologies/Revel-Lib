package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.InteractionResult;
import com.reveltechnologies.revel_lib.api.entity.EntityContext;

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

    default void onReleaseUsing(ItemUseContext context, int remainingTicks) {
    }

    default void onInventoryTick(ItemTickContext context) {
    }

    default boolean onAttackEntity(ItemUseContext context, EntityContext target) {
        return false;
    }

    default boolean onMineBlock(ItemUseContext context, BlockPos minedPos) {
        return false;
    }

    default InteractionResult onInteractEntity(ItemUseContext context, EntityContext target) {
        return InteractionResult.PASS;
    }
}
