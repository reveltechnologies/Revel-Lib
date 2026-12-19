package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.function.Consumer;

public record BlockUseContext(
        WorldAccess world,
        ResourceId blockId,
        BlockPos pos,
        Direction hitFace,
        boolean isClientSide,
        boolean isSneaking,
        ItemStackData heldItem,
        Consumer<ItemStackData> heldItemSetter
) {
    public BlockUseContext {
        if (heldItem == null) {
            heldItem = ItemStackData.EMPTY;
        }
        if (heldItemSetter == null) {
            heldItemSetter = ignored -> {};
        }
    }

    public BlockUseContext(
            WorldAccess world,
            ResourceId blockId,
            BlockPos pos,
            Direction hitFace,
            boolean isClientSide,
            boolean isSneaking
    ) {
        this(world, blockId, pos, hitFace, isClientSide, isSneaking, ItemStackData.EMPTY, ignored -> {});
    }

    public void setHeldItem(ItemStackData newStack) {
        heldItemSetter.accept(Objects.requireNonNullElse(newStack, ItemStackData.EMPTY));
    }
}
