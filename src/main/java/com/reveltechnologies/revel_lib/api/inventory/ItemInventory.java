package com.reveltechnologies.revel_lib.api.inventory;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;

import java.util.Objects;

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

    /**
     * Optional hook for virtual, paginated, or aggregated inventories to insert directly
     * into backing storage rather than slot-by-slot. Returns {@code null} to fall back
     * to standard slot insertion, or the uninserted remainder ({@link ItemStackData#EMPTY}
     * if fully inserted).
     */
    default ItemStackData insertDirect(ItemStackData stack, boolean simulate) {
        return null;
    }

    /**
     * Returns whether this inventory already contains a stack matching the given item id and data.
     */
    default boolean containsMatching(ItemStackData stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        int slots = getSlotCount();
        for (int i = 0; i < slots; i++) {
            ItemStackData existing = getStack(i);
            if (existing != null && !existing.isEmpty()
                    && existing.itemId().equals(stack.itemId())
                    && Objects.equals(existing.data(), stack.data())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Optional escape hatch returning the platform-native inventory handler
     * (e.g. NeoForge {@code IItemHandler}) so containers can operate directly on
     * native {@code ItemStack} instances with zero conversion or data loss.
     */
    default Object getNativeInventory() {
        return null;
    }

    /**
     * Maps a visible container slot index to the backing slot index inside
     * {@link #getNativeInventory()}. Defaults to identity mapping.
     */
    default int mapToNativeSlot(int slot) {
        return slot;
    }
}
