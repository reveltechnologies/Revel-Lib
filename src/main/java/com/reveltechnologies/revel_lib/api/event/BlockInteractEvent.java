package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;

public final class BlockInteractEvent extends CancellableEvent {
    private final WorldAccess world;
    private final PlayerAccess player;
    private final BlockPos pos;
    private final Direction face;
    private final ResourceId blockId;
    private final ItemStackData heldItem;
    private final boolean mainHand;

    public BlockInteractEvent(
            WorldAccess world,
            PlayerAccess player,
            BlockPos pos,
            Direction face,
            ResourceId blockId,
            ItemStackData heldItem,
            boolean mainHand
    ) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = player;
        this.pos = Objects.requireNonNull(pos, "pos");
        this.face = face;
        this.blockId = Objects.requireNonNull(blockId, "blockId");
        this.heldItem = heldItem == null ? ItemStackData.EMPTY : heldItem;
        this.mainHand = mainHand;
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

    public Direction face() {
        return face;
    }

    public ResourceId blockId() {
        return blockId;
    }

    public ItemStackData heldItem() {
        return heldItem;
    }

    public boolean mainHand() {
        return mainHand;
    }
}
