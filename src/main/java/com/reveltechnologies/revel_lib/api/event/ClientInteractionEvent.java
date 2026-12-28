package com.reveltechnologies.revel_lib.api.event;

import java.util.Objects;

public final class ClientInteractionEvent extends CancellableEvent {
    public enum Action {
        ATTACK,
        USE,
        PICK_ITEM
    }

    private final Action action;

    public ClientInteractionEvent(Action action) {
        this.action = Objects.requireNonNull(action, "action");
    }

    public Action action() {
        return action;
    }
}
