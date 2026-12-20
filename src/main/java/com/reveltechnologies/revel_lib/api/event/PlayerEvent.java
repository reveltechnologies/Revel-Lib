package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.PlayerAccess;

import java.util.Objects;

public record PlayerEvent(PlayerAccess player, Type type) {
    public enum Type {
        JOIN,
        LEAVE,
        RESPAWN,
        CHANGED_DIMENSION,
        DEATH
    }

    public PlayerEvent {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(type, "type");
    }
}
