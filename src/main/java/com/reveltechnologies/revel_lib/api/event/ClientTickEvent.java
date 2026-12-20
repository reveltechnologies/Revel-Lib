package com.reveltechnologies.revel_lib.api.event;

import java.util.Objects;

public record ClientTickEvent(Phase phase, long tickCount) {
    public enum Phase {
        START,
        END
    }

    public ClientTickEvent {
        Objects.requireNonNull(phase, "phase");
    }
}
