package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record SlotWidget(
        String id,
        int slotIndex,
        int x,
        int y,
        boolean allowInsert,
        boolean allowExtract,
        ResourceId emptySprite,
        boolean active
) implements UiWidget {
    public SlotWidget {
        Objects.requireNonNull(id, "id");
        if (slotIndex < 0) {
            throw new IllegalArgumentException("slotIndex must be >= 0");
        }
    }

    public SlotWidget(
            String id,
            int slotIndex,
            int x,
            int y,
            boolean allowInsert,
            boolean allowExtract
    ) {
        this(id, slotIndex, x, y, allowInsert, allowExtract, null, true);
    }

    public SlotWidget withEmptySprite(ResourceId emptySprite) {
        return new SlotWidget(id, slotIndex, x, y, allowInsert, allowExtract, emptySprite, active);
    }

    public SlotWidget withActive(boolean active) {
        return new SlotWidget(id, slotIndex, x, y, allowInsert, allowExtract, emptySprite, active);
    }

    public static SlotWidget input(String id, int slotIndex, int x, int y) {
        return new SlotWidget(id, slotIndex, x, y, true, true, null, true);
    }

    public static SlotWidget output(String id, int slotIndex, int x, int y) {
        return new SlotWidget(id, slotIndex, x, y, false, true, null, true);
    }
}
