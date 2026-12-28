package com.reveltechnologies.revel_lib.api.client;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;

import java.util.Optional;
import java.util.ServiceLoader;

public interface ClientService {
    ClientService INSTANCE = ServiceLoader.load(ClientService.class)
            .findFirst()
            .orElse(new ClientService() {});

    default boolean isKeyDown(ResourceId keyMappingId) {
        return false;
    }

    default boolean isScreenOpen() {
        return false;
    }

    default void displayOverlayMessage(String text) {
    }

    default Optional<PlayerAccess> localPlayer() {
        return Optional.empty();
    }

    default boolean isShiftDown() {
        return false;
    }

    default boolean isControlDown() {
        return false;
    }

    default boolean isAltDown() {
        return false;
    }

    default boolean isKeyCodeDown(int keyCode) {
        return false;
    }

    default boolean isMouseButtonDown(int button) {
        return false;
    }

    default void playLocalSound(ResourceId soundId, float volume, float pitch) {
    }

    default java.util.List<com.reveltechnologies.revel_lib.api.entity.EntityTypeSummary> listEntityTypes() {
        return java.util.List.of();
    }

    default boolean isEntityInTag(ResourceId entityType, ResourceId tagId) {
        return false;
    }

    default String translateKey(String key) {
        return key;
    }
}
