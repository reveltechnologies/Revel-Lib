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
}
