package com.reveltechnologies.revel_lib.api.event;

import java.util.Objects;

public record ServerLifecycleEvent(Phase phase) {
    public enum Phase {
        STARTING,
        STARTED,
        STOPPING,
        STOPPED
    }

    public ServerLifecycleEvent {
        Objects.requireNonNull(phase, "phase");
    }
}
