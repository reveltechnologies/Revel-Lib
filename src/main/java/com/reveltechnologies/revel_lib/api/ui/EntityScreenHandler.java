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
}
