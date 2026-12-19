package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.function.Consumer;

public record ItemUseContext(
        ResourceId itemId,
        BlockPos clickedPos,
        Direction clickedFace,
        boolean isClientSide,
        boolean isSneaking,
        WorldAccess world,
        ItemStackData heldItem,
        Consumer<ItemStackData> heldItemSetter
) {
    public ItemUseContext {
        if (heldItem == null) {
            heldItem = ItemStackData.EMPTY;
        }
        if (heldItemSetter == null) {
            heldItemSetter = ignored -> {};
        }
    }

    public ItemUseContext(
            ResourceId itemId,
            BlockPos clickedPos,
            Direction clickedFace,
            boolean isClientSide,
            boolean isSneaking
    ) {
        this(itemId, clickedPos, clickedFace, isClientSide, isSneaking, null, ItemStackData.EMPTY, ignored -> {});
    }

    public ItemUseContext(
            ResourceId itemId,
            BlockPos clickedPos,
            Direction clickedFace,
            boolean isClientSide,
            boolean isSneaking,
            WorldAccess world,
            ItemStackData heldItem
    ) {
        this(itemId, clickedPos, clickedFace, isClientSide, isSneaking, world, heldItem, ignored -> {});
    }

    public void setHeldItem(ItemStackData newStack) {
        heldItemSetter.accept(Objects.requireNonNullElse(newStack, ItemStackData.EMPTY));
    }
}
