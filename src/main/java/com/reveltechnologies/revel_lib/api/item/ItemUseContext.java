package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

public record ItemUseContext(
        ResourceId itemId,
        BlockPos clickedPos,
        Direction clickedFace,
        boolean isClientSide,
        boolean isSneaking,
        WorldAccess world,
        ItemStackData heldItem
) {
    public ItemUseContext {
        if (heldItem == null) {
            heldItem = ItemStackData.EMPTY;
        }
    }

    public ItemUseContext(
            ResourceId itemId,
            BlockPos clickedPos,
            Direction clickedFace,
            boolean isClientSide,
            boolean isSneaking
    ) {
        this(itemId, clickedPos, clickedFace, isClientSide, isSneaking, null, ItemStackData.EMPTY);
    }
}
