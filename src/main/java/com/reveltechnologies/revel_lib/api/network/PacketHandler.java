package com.reveltechnologies.revel_lib.api.network;

import com.reveltechnologies.revel_lib.api.data.DataTag;

@FunctionalInterface
public interface PacketHandler {
    void handle(DataTag payload, boolean isClientSide);
}
