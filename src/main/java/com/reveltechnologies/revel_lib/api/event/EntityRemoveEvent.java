package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public record EntityRemoveEvent(
        WorldAccess world,
        EntityAccess entity,
        Reason reason
) {
    public enum Reason {
        KILLED,
        DISCARDED,
        UNLOADED_TO_CHUNK,
        UNLOADED_WITH_PLAYER,
        CHANGED_DIMENSION,
        OTHER
    }

    public EntityRemoveEvent {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(entity, "entity");
        reason = Objects.requireNonNullElse(reason, Reason.OTHER);
    }

    public boolean shouldDestroy() {
        return reason == Reason.KILLED || reason == Reason.DISCARDED;
    }
}
