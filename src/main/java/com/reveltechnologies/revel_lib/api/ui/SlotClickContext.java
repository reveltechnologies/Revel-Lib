package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

/**
 * Context and lossless native inventory actions passed to
 * {@link ScreenHandler#onSlotClick(SlotClickContext)} and
 * {@link EntityScreenHandler#onSlotClick(SlotClickContext)}.
 *
 * <p>Return {@code true} from {@code onSlotClick} to indicate the mod handled the click,
 * or {@code false} (the default) to fall back to standard vanilla container behavior.</p>
 */
public interface SlotClickContext {
    WorldAccess world();

    BlockPos pos();

    PlayerAccess player();

    int slotIndex();

    boolean isMachineSlot();

    int button();

    SlotClickType clickType();

    boolean hasSlotItem();

    int slotCount();

    int slotMaxStackSize();

    boolean hasCursorItem();

    int cursorCount();

    boolean cursorMatchesSlot();

    boolean takeToCursor(int maxAmount);

    boolean moveSlotToPlayer(int maxAmount);

    boolean depositCursor(int maxAmount);

    boolean depositPlayerSlot();

    boolean dropFromSlot(int maxAmount);

    boolean swapWithHotbar(int hotbarSlot);
}
