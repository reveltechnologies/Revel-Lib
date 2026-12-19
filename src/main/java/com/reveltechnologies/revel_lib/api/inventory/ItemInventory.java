package com.reveltechnologies.revel_lib.api.inventory;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;

/**
 * Sided item inventory capability for machines, containers, and screens.
 */
public interface ItemInventory {
    ResourceId CAPABILITY_ID = ResourceId.of("revel_lib", "item_inventory");

    int getSlotCount();

    ItemStackData getStack(int slot);

    void setStack(int slot, ItemStackData stack);

    default int getMaxStackSize(int slot) {
        return 64;
    }

    default boolean canInsert(int slot, ResourceId itemId) {
        return true;
    }

    default boolean canExtract(int slot) {
        return true;
    }
}
