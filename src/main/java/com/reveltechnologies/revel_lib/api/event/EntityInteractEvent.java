package com.reveltechnologies.revel_lib.api.event;

import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

import java.util.Objects;
import java.util.function.Consumer;

public final class EntityInteractEvent extends CancellableEvent {
    private final WorldAccess world;
    private final PlayerAccess player;
    private final EntityAccess entity;
    private final ItemStackData heldItem;
    private final boolean mainHand;
    private final Consumer<ItemStackData> heldItemSetter;
    private EventResult result = EventResult.PASS;

    public EntityInteractEvent(
            WorldAccess world,
            PlayerAccess player,
            EntityAccess entity,
            ItemStackData heldItem,
            boolean mainHand,
            Consumer<ItemStackData> heldItemSetter
    ) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = Objects.requireNonNull(player, "player");
        this.entity = Objects.requireNonNull(entity, "entity");
        this.heldItem = heldItem == null ? ItemStackData.EMPTY : heldItem;
        this.mainHand = mainHand;
        this.heldItemSetter = heldItemSetter == null ? ignored -> {} : heldItemSetter;
    }

    public WorldAccess world() {
        return world;
    }

    public PlayerAccess player() {
        return player;
    }

    public EntityAccess entity() {
        return entity;
    }

    public ItemStackData heldItem() {
        return heldItem;
    }

    public boolean mainHand() {
        return mainHand;
    }

    public void setHeldItem(ItemStackData stack) {
        heldItemSetter.accept(stack == null ? ItemStackData.EMPTY : stack);
    }

    public EventResult result() {
        return result;
    }

    public void setResult(EventResult result) {
        this.result = Objects.requireNonNull(result, "result");
        if (result == EventResult.CANCEL || result == EventResult.ALLOW) {
            setCancelled(true);
        }
    }
}
