package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.entity.MountControlProfile;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public record MountModeChangeEvent(
        WorldAccess world,
        PlayerAccess rider,
        EntityAccess vehicle,
        MountControlProfile.MountMode previousMode,
        MountControlProfile.MountMode newMode
) {
    public MountModeChangeEvent {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(rider, "rider");
        Objects.requireNonNull(vehicle, "vehicle");
        Objects.requireNonNull(previousMode, "previousMode");
        Objects.requireNonNull(newMode, "newMode");
    }
}
