package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public record WorldTickEvent(WorldAccess world, Phase phase) {
    public enum Phase {
        START,
        END
    }

    public WorldTickEvent {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(phase, "phase");
    }
}
