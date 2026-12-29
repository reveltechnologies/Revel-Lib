package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.inventory.ItemInventory;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;

public interface EntityScreenHandler {
    ScreenSettings buildScreen(PlayerAccess player, EntityAccess entity, DataTag syncData);

    default void writeSyncData(PlayerAccess player, EntityAccess entity, DataTag out) {
    }

    default void onButtonClick(PlayerAccess player, EntityAccess entity, String actionId) {
    }

    default void onTextChanged(PlayerAccess player, EntityAccess entity, String actionId, String text) {
    }

    default void onToggleChanged(PlayerAccess player, EntityAccess entity, String actionId, boolean checked) {
    }

    default void onSliderChanged(PlayerAccess player, EntityAccess entity, String actionId, double value) {
    }

    default void onMouseScroll(PlayerAccess player, EntityAccess entity, double scrollDelta) {
    }

    default ItemInventory getInventory(PlayerAccess player, EntityAccess entity) {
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
