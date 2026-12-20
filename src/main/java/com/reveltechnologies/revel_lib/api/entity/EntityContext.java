package com.reveltechnologies.revel_lib.api.entity;

import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public record EntityContext(
        int entityId,
        WorldAccess world,
        Vec3 position,
        DataTag data,
        PlayerAccess player
) {
    public EntityContext {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(position, "position");
        data = data == null ? new DataTag() : data;
    }
}
