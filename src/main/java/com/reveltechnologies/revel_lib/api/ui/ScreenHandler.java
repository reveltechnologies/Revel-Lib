package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.inventory.ItemInventory;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

public interface ScreenHandler {
    ScreenSettings buildScreen(WorldAccess world, BlockPos pos, DataTag syncData);

    default void writeSyncData(WorldAccess world, BlockPos pos, DataTag out) {
    }

    default void onButtonClick(WorldAccess world, BlockPos pos, String actionId) {
    }

    default void onTextChanged(WorldAccess world, BlockPos pos, String actionId, String value) {
    }

    default void onToggleChanged(WorldAccess world, BlockPos pos, String actionId, boolean checked) {
    }

    default void onSliderChanged(WorldAccess world, BlockPos pos, String actionId, double value) {
    }

    default void onMouseScroll(WorldAccess world, BlockPos pos, double deltaY) {
    }

    default ItemInventory getInventory(WorldAccess world, BlockPos pos) {
        return null;
    }

    /**
     * Optional hook allowing a mod to fully customize container slot click handling.
     * Return {@code true} if handled; return {@code false} (default) to use standard
     * vanilla Minecraft container behavior.
     */
    default boolean onSlotClick(SlotClickContext ctx) {
        return false;
    }
}
