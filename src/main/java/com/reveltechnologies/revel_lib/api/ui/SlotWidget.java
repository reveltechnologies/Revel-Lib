package com.reveltechnologies.revel_lib.api.ui;

import java.util.Objects;

/**
 * Interactive item slot widget bound to a slot index on the block entity's {@code ItemInventory}.
 */
public record SlotWidget(
        String id,
        int slotIndex,
        int x,
        int y,
        boolean allowInsert,
        boolean allowExtract
) implements UiWidget {
    public SlotWidget {
        Objects.requireNonNull(id, "id");
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slotIndex must be >= 0");
        }
    }

    public static SlotWidget input(String id, int slotIndex, int x, int y) {
        return new SlotWidget(id, slotIndex, x, y, true, true);
    }

    public static SlotWidget output(String id, int slotIndex, int x, int y) {
        return new SlotWidget(id, slotIndex, x, y, false, true);
    }
}
