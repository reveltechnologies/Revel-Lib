package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.inventory.ItemInventory;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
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

    /**
     * Typed, vanilla-by-default screen layout and interaction options.
     * Override to configure optional UI behaviors without undocumented keys.
     */
    default ScreenOptions getScreenOptions(WorldAccess world, BlockPos pos, DataTag syncData) {
        return ScreenOptions.vanillaDefaults();
    }

    default void onOpen(PlayerAccess player, WorldAccess world, BlockPos pos) {
    }

    default void onClose(PlayerAccess player, WorldAccess world, BlockPos pos) {
    }

    /**
     * Whether the player is allowed to keep this screen open. Defaults to standard
     * vanilla distance check ({@code <= 8.0} blocks from block center).
     */
    default boolean canInteract(PlayerAccess player, WorldAccess world, BlockPos pos) {
        if (player == null || pos == null) {
            return false;
        }
        double dx = player.position().x() - (pos.x() + 0.5);
        double dy = player.position().y() - (pos.y() + 0.5);
        double dz = player.position().z() - (pos.z() + 0.5);
        return (dx * dx + dy * dy + dz * dz) <= 64.0;
    }
}
