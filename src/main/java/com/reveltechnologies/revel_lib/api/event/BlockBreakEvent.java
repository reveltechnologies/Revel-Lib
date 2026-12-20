package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class BlockBreakEvent extends CancellableEvent {
    private final WorldAccess world;
    private final PlayerAccess player;
    private final BlockPos pos;
    private final ResourceId blockId;
    private int experienceToDrop;

    public BlockBreakEvent(WorldAccess world, PlayerAccess player, BlockPos pos, ResourceId blockId, int experienceToDrop) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = player;
        this.pos = Objects.requireNonNull(pos, "pos");
        this.blockId = Objects.requireNonNull(blockId, "blockId");
        this.experienceToDrop = Math.max(0, experienceToDrop);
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

    public ResourceId blockId() {
        return blockId;
    }

    public int experienceToDrop() {
        return experienceToDrop;
    }

    public void setExperienceToDrop(int experienceToDrop) {
        this.experienceToDrop = Math.max(0, experienceToDrop);
    }
}
