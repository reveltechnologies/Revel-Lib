package com.reveltechnologies.revel_lib.api.event;

import java.util.Objects;

public record ServerTickEvent(Phase phase, long tickCount) {
    public enum Phase {
        START,
        END
    }

    public ServerTickEvent {
        Objects.requireNonNull(phase, "phase");
    }
}
