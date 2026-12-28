package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.InteractionResult;
import com.reveltechnologies.revel_lib.api.ResourceId;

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

    default void onWorldEvent(ResourceId eventId, BlockEventContext context) {
    }

    default void onNeighborChanged(BlockEventContext context) {
    }

    default void onEntityInside(BlockEventContext context) {
    }

    default void onExploded(BlockEventContext context) {
    }

    default void onProjectileHit(BlockEventContext context) {
    }

    default void onAttack(BlockEventContext context) {
    }
}
