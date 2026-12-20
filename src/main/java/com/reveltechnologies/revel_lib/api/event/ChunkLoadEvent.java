package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public record ChunkLoadEvent(WorldAccess world, int chunkX, int chunkZ, boolean loaded) {
    public ChunkLoadEvent {
        Objects.requireNonNull(world, "world");
    }
}
