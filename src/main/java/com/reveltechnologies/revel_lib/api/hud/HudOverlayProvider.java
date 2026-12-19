package com.reveltechnologies.revel_lib.api.hud;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Optional;

/**
 * Evaluates whether a contextual HUD overlay and world wireframe highlight should be shown
 * while the player looks at a block with specific items held in either hand.
 */
@FunctionalInterface
public interface HudOverlayProvider {
    Optional<HudOverlaySpec> evaluate(
            WorldAccess world,
            BlockPos lookedPos,
            Direction lookedFace,
            ResourceId mainHandItem,
            ResourceId offHandItem
    );

    default Optional<HudOverlaySpec> evaluate(
            WorldAccess world,
            BlockPos lookedPos,
            Direction lookedFace,
            ItemStackData mainHand,
            ItemStackData offHand
    ) {
        return evaluate(
                world,
                lookedPos,
                lookedFace,
                mainHand != null ? mainHand.itemId() : ResourceId.minecraft("air"),
                offHand != null ? offHand.itemId() : ResourceId.minecraft("air")
        );
    }

    default Optional<HudOverlaySpec> evaluate(
            WorldAccess world,
            BlockPos lookedPos,
            Direction lookedFace,
            ItemStackData mainHand,
            ItemStackData offHand,
            ItemStackData headItem
    ) {
        return evaluate(world, lookedPos, lookedFace, mainHand, offHand);
    }
}
