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

    /**
     * Typed, vanilla-by-default screen layout and interaction options.
     */
    default ScreenOptions getScreenOptions(PlayerAccess player, EntityAccess entity, DataTag syncData) {
        return ScreenOptions.vanillaDefaults();
    }

    default void onOpen(PlayerAccess player, EntityAccess entity) {
    }

    default void onClose(PlayerAccess player, EntityAccess entity) {
    }

    /**
     * Whether the player is allowed to keep this entity screen open. Defaults to
     * {@code entity.isAlive()} and distance {@code <= 10.0} blocks.
     */
    default boolean canInteract(PlayerAccess player, EntityAccess entity) {
        if (player == null || entity == null || !entity.isAlive()) {
            return false;
        }
        double dx = player.position().x() - entity.position().x();
        double dy = player.position().y() - entity.position().y();
        double dz = player.position().z() - entity.position().z();
        return (dx * dx + dy * dy + dz * dz) <= 100.0;
    }
}
