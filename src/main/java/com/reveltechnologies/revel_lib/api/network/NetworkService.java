package com.reveltechnologies.revel_lib.api.network;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;

import java.util.ServiceLoader;
import java.util.UUID;

public interface NetworkService {
    NetworkService INSTANCE = ServiceLoader.load(NetworkService.class)
            .findFirst()
            .orElse(new NetworkService() {});

    default void registerPacket(ResourceId packetId, PacketHandler handler) {
        throw new UnsupportedOperationException("registerPacket is not implemented by this platform adapter yet.");
    }

    default void sendToServer(ResourceId packetId, DataTag payload) {
        throw new UnsupportedOperationException("sendToServer is not implemented by this platform adapter yet.");
    }

    default void sendToTracking(BlockPos pos, ResourceId packetId, DataTag payload) {
        throw new UnsupportedOperationException("sendToTracking is not implemented by this platform adapter yet.");
    }

    default void sendToPlayer(UUID playerUuid, ResourceId packetId, DataTag payload) {
        throw new UnsupportedOperationException("sendToPlayer is not implemented by this platform adapter yet.");
    }

    default void sendToAllPlayers(ResourceId packetId, DataTag payload) {
        throw new UnsupportedOperationException("sendToAllPlayers is not implemented by this platform adapter yet.");
    }

    default void sendToDimension(ResourceId dimensionId, ResourceId packetId, DataTag payload) {
        throw new UnsupportedOperationException("sendToDimension is not implemented by this platform adapter yet.");
    }

    default void sendToNearby(ResourceId dimensionId, Vec3 center, double radius, ResourceId packetId, DataTag payload) {
        throw new UnsupportedOperationException("sendToNearby is not implemented by this platform adapter yet.");
    }
}
