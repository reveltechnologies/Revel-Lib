package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class BlockPlaceEvent extends CancellableEvent {
    private final WorldAccess world;
    private final PlayerAccess player;
    private final BlockPos pos;
    private final ResourceId placedBlockId;
    private final ResourceId replacedBlockId;

    public BlockPlaceEvent(
            WorldAccess world,
            PlayerAccess player,
            BlockPos pos,
            ResourceId placedBlockId,
            ResourceId replacedBlockId
    ) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = player;
        this.pos = Objects.requireNonNull(pos, "pos");
        this.placedBlockId = Objects.requireNonNull(placedBlockId, "placedBlockId");
        this.replacedBlockId = replacedBlockId == null ? ResourceId.minecraft("air") : replacedBlockId;
    }

    public WorldAccess world() {
        return world;
    }

    public PlayerAccess player() {
        return player;
    }

    public BlockPos pos() {
        return pos;
    }

    public ResourceId placedBlockId() {
        return placedBlockId;
    }

    public ResourceId replacedBlockId() {
        return replacedBlockId;
    }
}
