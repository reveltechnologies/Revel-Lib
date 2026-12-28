package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.inventory.ItemInventory;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.ui.SlotWidget;
import com.reveltechnologies.revel_lib.api.ui.UiWidget;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RevelContainerMenu extends AbstractContainerMenu {
    private final ResourceId screenId;
    private final BlockPos pos;
    private final Level level;
    private final ScreenHandler handler;
    private final ScreenSettings initialSettings;
    private final DataTag initialSyncData;
    private final int machineSlotCount;
    private int syncTickCounter;

    public RevelContainerMenu(int containerId, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, NeoForgeTypeConverters.fromResourceLocation(buf.readResourceLocation()), buf.readBlockPos());
    }

    public RevelContainerMenu(int containerId, Inventory playerInv, ResourceId screenId, BlockPos pos) {
        super(NeoForgeRegistryService.getRevelMenuType(), containerId);
        this.screenId = screenId;
        this.pos = pos;
        this.level = playerInv.player.level();
        this.handler = NeoForgeRegistryService.getScreenHandler(screenId);

        NeoForgeWorldAccess worldAccess = new NeoForgeWorldAccess(level);
        com.reveltechnologies.revel_lib.api.BlockPos apiPos = NeoForgeTypeConverters.fromBlockPos(pos);
        if (handler != null) {
            DataTag data = new DataTag();
            handler.writeSyncData(worldAccess, apiPos, data);
            this.initialSyncData = data;
            this.initialSettings = handler.buildScreen(worldAccess, apiPos, data);
        } else {
            this.initialSyncData = new DataTag();
            this.initialSettings = ScreenSettings.builder("screen.revel_lib.empty").build();
        }

        BlockEntity be = level.getBlockEntity(pos);
        ItemInventory apiInv = handler != null ? handler.getInventory(worldAccess, apiPos) : null;
        if (apiInv == null && be instanceof RevelBlockEntity rbe && rbe.getInstance() instanceof ItemInventory inv) {
            apiInv = inv;
        }
        Container container = apiInv != null
                ? new RevelInventoryContainer(apiInv, level, pos, be)
                : new SimpleContainer(0);

        int count = 0;
        for (UiWidget widget : initialSettings.widgets()) {
            if (widget instanceof SlotWidget sw) {
                if (apiInv == null || sw.slotIndex() < 0 || sw.slotIndex() >= apiInv.getSlotCount()) {
                    continue;
                }
                final ItemInventory invRef = apiInv;
                final SlotWidget swRef = sw;
                this.addSlot(new Slot(container, sw.slotIndex(), sw.x(), sw.y()) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        if (!swRef.allowInsert()) {
                            return false;
                        }
                        ResourceId itemId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ITEM.getKey(stack.getItem()));
                        return invRef.canInsert(swRef.slotIndex(), itemId);
                    }

                    @Override
                    public boolean mayPickup(Player player) {
                        return swRef.allowExtract();
                    }

                    @Override
                    public int getMaxStackSize() {
                        return invRef.getMaxStackSize(swRef.slotIndex());
                    }

                    @Override
                    public int getMaxStackSize(ItemStack stack) {
                        int invMax = invRef.getMaxStackSize(swRef.slotIndex());
                        return invMax > 64 ? invMax : super.getMaxStackSize(stack);
                    }
                });
                count++;
            }
        }
        this.machineSlotCount = count;

        if (initialSettings.showPlayerInventory()) {
            int customInvX = initialSyncData != null ? initialSyncData.getInt("revel_player_inv_x", -1) : -1;
            int invX = customInvX >= 0 ? customInvX : Math.max(8, (initialSettings.width() - 176) / 2 + 8);
            int invY = initialSettings.height() - 82;
            int hotbarY = initialSettings.height() - 24;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    this.addSlot(new Slot(playerInv, col + row * 9 + 9, invX + col * 18, invY + row * 18));
                }
            }
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col, invX + col * 18, hotbarY));
            }
        }
    }

    public ResourceId screenId() {
        return screenId;
    }

    public BlockPos pos() {
        return pos;
    }

    public Level level() {
        return level;
    }

    public ScreenHandler handler() {
        return handler;
    }

    public ScreenSettings settings() {
        return initialSettings;
    }

    public int machineSlotCount() {
        return machineSlotCount;
    }

    private boolean hasAnyInsertableMachineSlot(ItemStack stack) {
        for (int i = 0; i < machineSlotCount; i++) {
            if (this.slots.get(i).mayPlace(stack)) {
                return true;
            }
        }
        return false;
    }

    private boolean usesSingleItemTake() {
        return initialSyncData != null && initialSyncData.getBoolean("revel_single_item_take", false);
    }

    private boolean usesBulkSlotClicks() {
        return initialSyncData != null && initialSyncData.getBoolean("revel_bulk_slot_clicks", false);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < machineSlotCount) {
            Slot slot = this.slots.get(slotId);
            ItemStack carried = this.getCarried();
            ItemStack slotStack = slot.getItem();
            if (usesBulkSlotClicks() && clickType == ClickType.PICKUP) {
                if (!carried.isEmpty()) {
                    if (slot.mayPlace(carried) || hasAnyInsertableMachineSlot(carried)) {
                        this.moveItemStackTo(carried, 0, machineSlotCount, false);
                        if (carried.isEmpty()) {
                            this.setCarried(ItemStack.EMPTY);
                        }
                        slot.setChanged();
                        this.broadcastChanges();
                        return;
                    }
                } else if (!slotStack.isEmpty() && slot.mayPickup(player)) {
                    int toTake = (button == 1) ? 1 : Math.min(slotStack.getCount(), slotStack.getMaxStackSize());
                    ItemStack taken = slot.remove(toTake);
                    if (!taken.isEmpty()) {
                        this.setCarried(taken);
                        slot.onTake(player, taken);
                        slot.setChanged();
                        return;
                    }
                }
            }
            boolean singleItemTake = usesSingleItemTake();
            boolean isOversized = !slotStack.isEmpty() && slotStack.getCount() > slotStack.getMaxStackSize();
            if (!slotStack.isEmpty() && slot.mayPickup(player)) {
                if (clickType == ClickType.PICKUP) {
                    if (button == 0 && singleItemTake) {
                        if (carried.isEmpty()) {
                            ItemStack taken = slot.remove(1);
                            if (!taken.isEmpty()) {
                                this.setCarried(taken);
                                slot.onTake(player, taken);
                                slot.setChanged();
                                return;
                            }
                        } else if (ItemStack.isSameItemSameComponents(carried, slotStack)
                                && carried.getCount() < carried.getMaxStackSize()) {
                            ItemStack taken = slot.remove(1);
                            if (!taken.isEmpty()) {
                                carried.grow(taken.getCount());
                                slot.onTake(player, taken);
                                slot.setChanged();
                                return;
                            }
                        }
                    } else if (button == 1 && carried.isEmpty() && isOversized) {
                        int half = Math.max(1, slotStack.getMaxStackSize() / 2);
                        ItemStack taken = slot.remove(half);
                        if (!taken.isEmpty()) {
                            this.setCarried(taken);
                            slot.onTake(player, taken);
                            slot.setChanged();
                            return;
                        }
                    }
                } else if (clickType == ClickType.CLONE && (isOversized || singleItemTake)) {
                    int maxStd = slotStack.getMaxStackSize();
                    if (carried.isEmpty()) {
                        ItemStack taken = slot.remove(Math.min(maxStd, slotStack.getCount()));
                        if (!taken.isEmpty()) {
                            this.setCarried(taken);
                            slot.onTake(player, taken);
                            slot.setChanged();
                            return;
                        }
                    } else if (ItemStack.isSameItemSameComponents(carried, slotStack)
                            && carried.getCount() < maxStd) {
                        int space = maxStd - carried.getCount();
                        ItemStack taken = slot.remove(Math.min(space, slotStack.getCount()));
                        if (!taken.isEmpty()) {
                            carried.grow(taken.getCount());
                            slot.onTake(player, taken);
                            slot.setChanged();
                            return;
                        }
                    }
                } else if (clickType == ClickType.THROW && button == 1 && isOversized) {
                    ItemStack dropped = slot.remove(slotStack.getMaxStackSize());
                    if (!dropped.isEmpty()) {
                        slot.onTake(player, dropped);
                        player.drop(dropped, true);
                        slot.setChanged();
                        return;
                    }
                }
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    public void takeAllFromMachineSlot(Player player, int slotId) {
        if (slotId < 0 || slotId >= machineSlotCount || this.slots.size() <= machineSlotCount) {
            return;
        }
        int totalSlots = this.slots.size();
        ItemStack carried = this.getCarried();
        if (!carried.isEmpty()) {
            this.moveItemStackTo(carried, machineSlotCount, totalSlots, true);
            if (carried.isEmpty()) {
                this.setCarried(ItemStack.EMPTY);
            }
        }
        Slot slot = this.slots.get(slotId);
        for (int iter = 0; iter < 64 && slot.hasItem() && slot.mayPickup(player); iter++) {
            ItemStack stackInSlot = slot.getItem();
            int moveAmt = Math.min(stackInSlot.getMaxStackSize(), stackInSlot.getCount());
            ItemStack toMove = slot.remove(moveAmt);
            if (toMove.isEmpty()) {
                break;
            }
            int before = toMove.getCount();
            this.moveItemStackTo(toMove, machineSlotCount, totalSlots, true);
            if (!toMove.isEmpty()) {
                ItemStack cur = slot.getItem();
                if (cur.isEmpty()) {
                    slot.set(toMove);
                } else {
                    cur.grow(toMove.getCount());
                    slot.set(cur);
                }
                break;
            }
            if (before == toMove.getCount()) {
                break;
            }
        }
        slot.setChanged();
        this.broadcastChanges();
    }

    public void depositAllMatchingFromPlayer(Player player, int clickedSlotId) {
        if (machineSlotCount <= 0 || clickedSlotId < machineSlotCount || clickedSlotId >= this.slots.size()) {
            return;
        }
        ItemStack template = this.slots.get(clickedSlotId).getItem();
        if (template.isEmpty()) {
            template = this.getCarried();
        }
        if (template.isEmpty()) {
            return;
        }
        ItemStack matchRef = template.copy();
        for (int i = machineSlotCount; i < this.slots.size(); i++) {
            Slot s = this.slots.get(i);
            if (s.hasItem() && ItemStack.isSameItemSameComponents(matchRef, s.getItem())) {
                this.quickMoveStack(player, i);
            }
        }
        this.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();
            int totalSlots = this.slots.size();
            if (index < machineSlotCount) {
                if (stackInSlot.getCount() > stackInSlot.getMaxStackSize()) {
                    int moveAmt = stackInSlot.getMaxStackSize();
                    ItemStack toMove = slot.remove(moveAmt);
                    ItemStack movedCopy = toMove.copy();
                    if (totalSlots > machineSlotCount) {
                        this.moveItemStackTo(toMove, machineSlotCount, totalSlots, true);
                    }
                    if (!toMove.isEmpty()) {
                        ItemStack cur = slot.getItem();
                        if (cur.isEmpty()) {
                            slot.set(toMove);
                        } else {
                            cur.grow(toMove.getCount());
                            slot.set(cur);
                        }
                    }
                    return movedCopy.getCount() == toMove.getCount() ? ItemStack.EMPTY : movedCopy;
                }
                if (totalSlots > machineSlotCount && !this.moveItemStackTo(stackInSlot, machineSlotCount, totalSlots, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (machineSlotCount > 0) {
                if (!this.moveItemStackTo(stackInSlot, 0, machineSlotCount, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
            if (stackInSlot.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!level.isClientSide()) {
            syncTickCounter++;
            int interval = Math.max(1, initialSettings.syncIntervalTicks());
            if (syncTickCounter >= interval) {
                syncTickCounter = 0;
                BlockState state = level.getBlockState(pos);
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    private static final class RevelInventoryContainer implements Container {
        private final ItemInventory inv;
        private final Level level;
        private final BlockPos pos;
        private final BlockEntity be;
        private final ItemStack[] liveStacks;
        private final ItemStack[] syncedSnapshots;

        private RevelInventoryContainer(ItemInventory inv, Level level, BlockPos pos, BlockEntity be) {
            this.inv = inv;
            this.level = level;
            this.pos = pos;
            this.be = be;
            int size = Math.max(0, inv.getSlotCount());
            this.liveStacks = new ItemStack[size];
            this.syncedSnapshots = new ItemStack[size];
            for (int i = 0; i < size; i++) {
                this.liveStacks[i] = ItemStack.EMPTY;
                this.syncedSnapshots[i] = ItemStack.EMPTY;
            }
        }

        private boolean isDirty(int slot) {
            ItemStack live = liveStacks[slot];
            ItemStack snap = syncedSnapshots[slot];
            if (live.getCount() != snap.getCount()) {
                return true;
            }
            if (live.isEmpty() && snap.isEmpty()) {
                return false;
            }
            return !ItemStack.isSameItemSameComponents(live, snap);
        }

        private void refreshSlot(int slot) {
            ItemStack fresh = NeoForgeTypeConverters.toItemStack(inv.getStack(slot));
            liveStacks[slot] = fresh;
            syncedSnapshots[slot] = fresh.copy();
        }

        private void flushDirtySlots() {
            for (int i = 0; i < liveStacks.length; i++) {
                if (isDirty(i)) {
                    inv.setStack(i, NeoForgeTypeConverters.fromItemStack(liveStacks[i]));
                    refreshSlot(i);
                }
            }
        }

        @Override
        public int getContainerSize() {
            return liveStacks.length;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < liveStacks.length; i++) {
                if (!getItem(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            if (slot < 0 || slot >= liveStacks.length) {
                return ItemStack.EMPTY;
            }
            if (!isDirty(slot)) {
                refreshSlot(slot);
            }
            return liveStacks[slot];
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            if (slot < 0 || slot >= liveStacks.length || amount <= 0) {
                return ItemStack.EMPTY;
            }
            if (isDirty(slot)) {
                flushDirtySlots();
            } else {
                refreshSlot(slot);
            }
            ItemStack current = liveStacks[slot];
            if (current.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack split = current.split(amount);
            setItem(slot, current);
            return split;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            if (slot < 0 || slot >= liveStacks.length) {
                return ItemStack.EMPTY;
            }
            ItemStack current = getItem(slot).copy();
            inv.setStack(slot, ItemStackData.EMPTY);
            refreshSlot(slot);
            return current;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            if (slot < 0 || slot >= liveStacks.length) {
                return;
            }
            inv.setStack(slot, NeoForgeTypeConverters.fromItemStack(stack));
            refreshSlot(slot);
            setChanged();
        }

        @Override
        public void setChanged() {
            flushDirtySlots();
            if (be != null) {
                be.setChanged();
            }
            if (!level.isClientSide()) {
                BlockState state = level.getBlockState(pos);
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < inv.getSlotCount(); i++) {
                inv.setStack(i, ItemStackData.EMPTY);
            }
            setChanged();
        }
    }
}
