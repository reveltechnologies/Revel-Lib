package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Context passed to {@link ItemBehavior#onInventoryTick(ItemTickContext)} once per tick for
 * an item in a player's inventory.
 */
public record ItemTickContext(
        WorldAccess world,
        ItemStackData stack,
        Consumer<ItemStackData> stackSetter,
        boolean isClientSide,
        boolean isHeldInMainOrOffHand
) {
    public ItemTickContext {
        if (stack == null) {
            stack = ItemStackData.EMPTY;
        }
        if (stackSetter == null) {
            stackSetter = ignored -> {};
        }
    }

    public void setStack(ItemStackData newStack) {
        stackSetter.accept(Objects.requireNonNullElse(newStack, ItemStackData.EMPTY));
    }
}
