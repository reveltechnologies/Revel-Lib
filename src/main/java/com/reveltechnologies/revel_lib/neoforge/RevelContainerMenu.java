package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.inventory.ItemInventory;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.ui.EntityScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenOptions;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.ui.SlotClickContext;
import com.reveltechnologies.revel_lib.api.ui.SlotClickType;
import com.reveltechnologies.revel_lib.api.ui.SlotWidget;
import com.reveltechnologies.revel_lib.api.ui.UiWidget;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RevelContainerMenu extends AbstractContainerMenu {
    private final ResourceId screenId;
    private final BlockPos pos;
    private final boolean entityScreen;
    private final int entityId;
    private final Entity targetEntity;
    private final Level level;
    private final Player viewerPlayer;
    private final ScreenHandler handler;
    private final EntityScreenHandler entityHandler;
    private final ScreenSettings initialSettings;
    private final ItemInventory apiInv;
    private final RevelInventoryContainer revelContainer;
    private DataTag latestSyncData;
    private DataTag lastSentSyncData;
    private final int machineSlotCount;
    private final List<RevelMenuSlot> machineSlots = new ArrayList<>();
    private final List<PlayerControlledSlot> playerSlots = new ArrayList<>();
    private boolean playerInvActive = true;
    private int syncTickCounter;
    private ItemStack lastQuickMovedStack = ItemStack.EMPTY;

    public RevelContainerMenu(int containerId, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, buf.readBoolean(),
                NeoForgeTypeConverters.fromResourceLocation(buf.readResourceLocation()),
                buf);
    }

    private RevelContainerMenu(int containerId, Inventory playerInv, boolean isEntity, ResourceId screenId, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, isEntity, screenId,
                isEntity ? BlockPos.ZERO : buf.readBlockPos(),
                isEntity ? buf.readInt() : -1,
                NeoForgeTypeConverters.fromCompoundTag(buf.readNbt()));
    }

    public RevelContainerMenu(int containerId, Inventory playerInv, ResourceId screenId, BlockPos pos) {
        this(containerId, playerInv, false, screenId, pos, -1, new DataTag());
    }

    public RevelContainerMenu(int containerId, Inventory playerInv, ResourceId screenId, int entityId) {
        this(containerId, playerInv, true, screenId, BlockPos.ZERO, entityId, new DataTag());
    }

    private RevelContainerMenu(
            int containerId,
            Inventory playerInv,
            boolean isEntity,
            ResourceId screenId,
            BlockPos pos,
            int entityId,
            DataTag clientInitialTag
    ) {
        super(NeoForgeRegistryService.getRevelMenuType(), containerId);
        this.screenId = screenId;
        this.entityScreen = isEntity;
        this.pos = pos;
        this.entityId = entityId;
        this.level = playerInv.player.level();
        this.viewerPlayer = playerInv.player;
        this.targetEntity = isEntity ? level.getEntity(entityId) : null;
        this.handler = isEntity ? null : NeoForgeRegistryService.getScreenHandler(screenId);
        this.entityHandler = isEntity ? NeoForgeRegistryService.getEntityScreenHandler(screenId) : null;

        NeoForgeWorldAccess worldAccess = new NeoForgeWorldAccess(level);
        com.reveltechnologies.revel_lib.api.BlockPos apiPos = NeoForgeTypeConverters.fromBlockPos(pos);
        DataTag data = clientInitialTag != null ? clientInitialTag.copy() : new DataTag();
        if (isEntity && entityHandler != null && targetEntity != null) {
            NeoForgePlayerAccess pAccess = new NeoForgePlayerAccess(viewerPlayer);
            NeoForgeEntityAccess eAccess = new NeoForgeEntityAccess(targetEntity);
            if (!level.isClientSide() || data.isEmpty()) {
                data = new DataTag();
                entityHandler.writeSyncData(pAccess, eAccess, data);
            }
            ScreenOptions opts = entityHandler.getScreenOptions(pAccess, eAccess, data);
            if (opts != null) {
                opts.applyTo(data);
            }
            this.latestSyncData = data;
            this.lastSentSyncData = data.copy();
            this.initialSettings = entityHandler.buildScreen(pAccess, eAccess, data);
            if (!level.isClientSide()) {
                entityHandler.onOpen(pAccess, eAccess);
            }
        } else if (!isEntity && handler != null) {
            if (!level.isClientSide() || data.isEmpty()) {
                data = new DataTag();
                handler.writeSyncData(worldAccess, apiPos, data);
            } else {
                // Merge client-only visual/layout keys on top of the server's authoritative state
                handler.writeSyncData(worldAccess, apiPos, data);
            }
            ScreenOptions opts = handler.getScreenOptions(worldAccess, apiPos, data);
            if (opts != null) {
                opts.applyTo(data);
            }
            this.latestSyncData = data;
            this.lastSentSyncData = data.copy();
            this.initialSettings = handler.buildScreen(worldAccess, apiPos, data);
            if (!level.isClientSide()) {
                handler.onOpen(new NeoForgePlayerAccess(viewerPlayer), worldAccess, apiPos);
            }
        } else {
            this.latestSyncData = data;
            this.lastSentSyncData = data.copy();
            this.initialSettings = ScreenSettings.builder("").build();
        }

        BlockEntity be = isEntity ? null : level.getBlockEntity(pos);
        ItemInventory apiInv = null;
        if (isEntity && entityHandler != null && targetEntity != null) {
            apiInv = entityHandler.getInventory(new NeoForgePlayerAccess(viewerPlayer), new NeoForgeEntityAccess(targetEntity));
        } else if (!isEntity && handler != null) {
            apiInv = handler.getInventory(worldAccess, apiPos);
        }
        if (apiInv == null && be instanceof RevelBlockEntity rbe && rbe.getInstance() instanceof ItemInventory inv) {
            apiInv = inv;
        }
        this.apiInv = apiInv;
        if (apiInv != null) {
            this.revelContainer = new RevelInventoryContainer(apiInv, level, pos, be, this);
            if (!level.isClientSide() && this.revelContainer.usesNativeSummary()) {
                this.revelContainer.refreshAllSlots();
                this.latestSyncData.putString("revel_summary_counts", this.revelContainer.encodeSummaryCounts());
                this.lastSentSyncData = this.latestSyncData.copy();
            }
        } else {
            this.revelContainer = null;
        }
        Container container = this.revelContainer != null
                ? this.revelContainer
                : new SimpleContainer(0);

        int count = 0;
        for (UiWidget widget : initialSettings.widgets()) {
            if (widget instanceof SlotWidget sw) {
                if (apiInv == null || sw.slotIndex() < 0 || sw.slotIndex() >= apiInv.getSlotCount()) {
                    continue;
                }
                RevelMenuSlot slot = new RevelMenuSlot(container, apiInv, sw);
                this.addSlot(slot);
                this.machineSlots.add(slot);
                count++;
            }
        }
        this.machineSlotCount = count;

        if (initialSettings.showPlayerInventory()) {
            int customInvX = latestSyncData != null ? latestSyncData.getInt("revel_player_inv_x", -1) : -1;
            int customInvY = latestSyncData != null ? latestSyncData.getInt("revel_player_inv_y", -1) : -1;
            int customHotbarY = latestSyncData != null ? latestSyncData.getInt("revel_hotbar_y", -1) : -1;
            this.playerInvActive = latestSyncData == null || !latestSyncData.getBoolean("revel_hide_player_inv", false);
            int invX = customInvX >= 0 ? customInvX : Math.max(8, (initialSettings.width() - 176) / 2 + 8);
            int invY = customInvY >= 0 ? customInvY : initialSettings.height() - 82;
            int hotbarY = customHotbarY >= 0 ? customHotbarY : initialSettings.height() - 24;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    PlayerControlledSlot s = new PlayerControlledSlot(playerInv, col + row * 9 + 9, invX + col * 18, invY + row * 18);
                    this.addSlot(s);
                    this.playerSlots.add(s);
                }
            }
            for (int col = 0; col < 9; col++) {
                PlayerControlledSlot s = new PlayerControlledSlot(playerInv, col, invX + col * 18, hotbarY);
                this.addSlot(s);
                this.playerSlots.add(s);
            }
        }
    }

    public boolean isEntityScreen() {
        return entityScreen;
    }

    public int entityId() {
        return entityId;
    }

    public Entity targetEntity() {
        return targetEntity;
    }

    public EntityScreenHandler entityHandler() {
        return entityHandler;
    }

    public DataTag latestSyncData() {
        return latestSyncData;
    }

    public void applySyncedData(DataTag data) {
        if (data == null) {
            return;
        }
        DataTag merged = data.copy();
        if (level.isClientSide() && !entityScreen && handler != null) {
            NeoForgeWorldAccess worldAccess = new NeoForgeWorldAccess(level);
            com.reveltechnologies.revel_lib.api.BlockPos apiPos = NeoForgeTypeConverters.fromBlockPos(pos);
            handler.writeSyncData(worldAccess, apiPos, merged);
            ScreenOptions opts = handler.getScreenOptions(worldAccess, apiPos, merged);
            if (opts != null) {
                opts.applyTo(merged);
            }
        }
        this.latestSyncData = merged;
        ScreenSettings rebuilt = rebuildSettingsFor(merged);
        this.playerInvActive = !merged.getBoolean("revel_hide_player_inv", false);
        Map<String, SlotWidget> byId = new LinkedHashMap<>();
        for (UiWidget w : rebuilt.widgets()) {
            if (w instanceof SlotWidget sw) {
                byId.put(sw.id(), sw);
            }
        }
        for (RevelMenuSlot slot : machineSlots) {
            SlotWidget updated = byId.get(slot.widget().id());
            if (updated != null) {
                slot.updateWidget(updated);
            } else {
                slot.setActive(false);
            }
        }
    }

    public ScreenSettings rebuildSettingsFor(DataTag syncData) {
        if (entityScreen && entityHandler != null && targetEntity != null) {
            return entityHandler.buildScreen(new NeoForgePlayerAccess(viewerPlayer), new NeoForgeEntityAccess(targetEntity), syncData);
        }
        if (!entityScreen && handler != null) {
            return handler.buildScreen(new NeoForgeWorldAccess(level), NeoForgeTypeConverters.fromBlockPos(pos), syncData);
        }
        return initialSettings;
    }

    public void syncNow() {
        if (level.isClientSide() || !(viewerPlayer instanceof ServerPlayer sp)) {
            return;
        }
        DataTag next = new DataTag();
        if (entityScreen && entityHandler != null && targetEntity != null) {
            NeoForgePlayerAccess pAccess = new NeoForgePlayerAccess(sp);
            NeoForgeEntityAccess eAccess = new NeoForgeEntityAccess(targetEntity);
            entityHandler.writeSyncData(pAccess, eAccess, next);
            ScreenOptions opts = entityHandler.getScreenOptions(pAccess, eAccess, next);
            if (opts != null) {
                opts.applyTo(next);
            }
        } else if (!entityScreen && handler != null) {
            NeoForgeWorldAccess worldAccess = new NeoForgeWorldAccess(level);
            com.reveltechnologies.revel_lib.api.BlockPos apiPos = NeoForgeTypeConverters.fromBlockPos(pos);
            handler.writeSyncData(worldAccess, apiPos, next);
            ScreenOptions opts = handler.getScreenOptions(worldAccess, apiPos, next);
            if (opts != null) {
                opts.applyTo(next);
            }
        } else {
            return;
        }
        applySyncedData(next);
        if (this.revelContainer != null && this.revelContainer.usesNativeSummary()) {
            this.revelContainer.refreshAllSlots();
            next.putString("revel_summary_counts", this.revelContainer.encodeSummaryCounts());
        }
        this.lastSentSyncData = next.copy();
        DataTag pkt = new DataTag();
        pkt.putInt("containerId", this.containerId);
        pkt.putTag("syncData", next);
        PacketDistributor.sendToPlayer(sp, new NeoForgeNetworkService.RevelPayload(NeoForgeNetworkService.SCREEN_SYNC_PACKET, pkt));
    }

    public final class RevelMenuSlot extends Slot {
        private final ItemInventory invRef;
        private SlotWidget widget;
        private boolean slotActive;

        RevelMenuSlot(Container container, ItemInventory invRef, SlotWidget widget) {
            super(container, widget.slotIndex(), widget.x(), widget.y());
            this.invRef = invRef;
            this.widget = widget;
            this.slotActive = widget.active();
        }

        public SlotWidget widget() {
            return widget;
        }

        public ResourceId emptySprite() {
            return widget.emptySprite();
        }

        void updateWidget(SlotWidget updated) {
            this.widget = updated;
            this.slotActive = updated.active();
        }

        void setActive(boolean active) {
            this.slotActive = active;
        }

        @Override
        public boolean isActive() {
            return slotActive;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (!slotActive || !widget.allowInsert()) {
                return false;
            }
            if (!level.isClientSide() && invRef.getNativeInventory() instanceof IItemHandler nativeHandler) {
                if (usesDirectDeposit()) {
                    return ItemHandlerHelper.insertItemStacked(nativeHandler, stack.copyWithCount(1), true).isEmpty();
                }
                int realSlot = invRef.mapToNativeSlot(widget.slotIndex());
                return realSlot >= 0 && realSlot < nativeHandler.getSlots() && nativeHandler.isItemValid(realSlot, stack);
            }
            ResourceId itemId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ITEM.getKey(stack.getItem()));
            return invRef.canInsert(widget.slotIndex(), itemId);
        }

        @Override
        public boolean mayPickup(Player player) {
            return slotActive && widget.allowExtract();
        }

        @Override
        public int getMaxStackSize() {
            return invRef.getMaxStackSize(widget.slotIndex());
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            int invMax = invRef.getMaxStackSize(widget.slotIndex());
            return invMax > 64 ? invMax : super.getMaxStackSize(stack);
        }
    }

    private final class PlayerControlledSlot extends Slot {
        PlayerControlledSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean isActive() {
            return playerInvActive;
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

    public List<RevelMenuSlot> machineSlots() {
        return machineSlots;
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
        return latestSyncData != null && latestSyncData.getBoolean("revel_single_item_take", false);
    }

    private boolean usesBulkSlotClicks() {
        return latestSyncData != null && latestSyncData.getBoolean("revel_bulk_slot_clicks", false);
    }

    private boolean usesDirectDeposit() {
        return apiInv != null && latestSyncData != null && latestSyncData.getBoolean("revel_direct_deposit", false);
    }

    private boolean usesSingleStackQuickMove() {
        return (revelContainer != null && revelContainer.usesNativeSummary())
                || (latestSyncData != null && latestSyncData.getBoolean("revel_single_stack_quick_move", false));
    }

    private static SlotClickType toApiClickType(ClickType type) {
        return switch (type) {
            case PICKUP -> SlotClickType.PICKUP;
            case QUICK_MOVE -> SlotClickType.QUICK_MOVE;
            case SWAP -> SlotClickType.SWAP;
            case CLONE -> SlotClickType.CLONE;
            case THROW -> SlotClickType.THROW;
            case QUICK_CRAFT -> SlotClickType.QUICK_CRAFT;
            case PICKUP_ALL -> SlotClickType.PICKUP_ALL;
        };
    }

    private final class NeoForgeSlotClickContext implements SlotClickContext {
        private final Player mcPlayer;
        private final int slotIndex;
        private final int button;
        private final SlotClickType clickType;
        private final Slot slot;

        private NeoForgeSlotClickContext(Player mcPlayer, int slotIndex, int button, SlotClickType clickType) {
            this.mcPlayer = mcPlayer;
            this.slotIndex = slotIndex;
            this.button = button;
            this.clickType = clickType;
            this.slot = (slotIndex >= 0 && slotIndex < slots.size()) ? slots.get(slotIndex) : null;
        }

        private void afterMutation() {
            if (revelContainer != null) {
                revelContainer.refreshAllSlots();
            }
            if (slot != null) {
                slot.setChanged();
            }
            broadcastChanges();
            syncNow();
        }

        @Override
        public WorldAccess world() {
            return new NeoForgeWorldAccess(level);
        }

        @Override
        public com.reveltechnologies.revel_lib.api.BlockPos pos() {
            return NeoForgeTypeConverters.fromBlockPos(pos);
        }

        @Override
        public PlayerAccess player() {
            return new NeoForgePlayerAccess(mcPlayer);
        }

        @Override
        public int slotIndex() {
            return slotIndex;
        }

        @Override
        public boolean isMachineSlot() {
            return slotIndex >= 0 && slotIndex < machineSlotCount;
        }

        @Override
        public int button() {
            return button;
        }

        @Override
        public SlotClickType clickType() {
            return clickType;
        }

        @Override
        public boolean hasSlotItem() {
            return slot != null && !slot.getItem().isEmpty();
        }

        @Override
        public int slotCount() {
            return slot != null ? slot.getItem().getCount() : 0;
        }

        @Override
        public int slotMaxStackSize() {
            if (slot == null) {
                return 64;
            }
            ItemStack s = slot.getItem();
            return s.isEmpty() ? 64 : s.getMaxStackSize();
        }

        @Override
        public boolean hasCursorItem() {
            return !getCarried().isEmpty();
        }

        @Override
        public int cursorCount() {
            return getCarried().getCount();
        }

        @Override
        public boolean cursorMatchesSlot() {
            if (slot == null) {
                return false;
            }
            ItemStack carried = getCarried();
            ItemStack s = slot.getItem();
            return !carried.isEmpty() && !s.isEmpty() && ItemStack.isSameItemSameComponents(carried, s);
        }

        @Override
        public boolean takeToCursor(int maxAmount) {
            if (level.isClientSide() || maxAmount <= 0 || slot == null || !isMachineSlot()) {
                return false;
            }
            ItemStack slotStack = slot.getItem();
            if (slotStack.isEmpty() || !slot.mayPickup(mcPlayer)) {
                return false;
            }
            int maxStd = Math.max(1, slotStack.getMaxStackSize());
            ItemStack carried = getCarried();
            if (carried.isEmpty()) {
                int take = Math.min(Math.min(maxAmount, maxStd), slotStack.getCount());
                ItemStack taken = slot.remove(take);
                if (taken.isEmpty()) {
                    return false;
                }
                setCarried(taken);
                slot.onTake(mcPlayer, taken);
                afterMutation();
                return true;
            }
            if (ItemStack.isSameItemSameComponents(carried, slotStack) && carried.getCount() < maxStd) {
                int space = maxStd - carried.getCount();
                int take = Math.min(Math.min(maxAmount, space), slotStack.getCount());
                ItemStack taken = slot.remove(take);
                if (taken.isEmpty()) {
                    return false;
                }
                carried.grow(taken.getCount());
                slot.onTake(mcPlayer, taken);
                afterMutation();
                return true;
            }
            return false;
        }

        @Override
        public boolean moveSlotToPlayer(int maxAmount) {
            if (level.isClientSide() || maxAmount <= 0 || slot == null || !isMachineSlot() || slots.size() <= machineSlotCount) {
                return false;
            }
            ItemStack slotStack = slot.getItem();
            if (slotStack.isEmpty() || !slot.mayPickup(mcPlayer)) {
                return false;
            }
            int moveAmt = Math.min(Math.min(maxAmount, slotStack.getMaxStackSize()), slotStack.getCount());
            ItemStack toMove = slotStack.copyWithCount(moveAmt);
            moveItemStackTo(toMove, machineSlotCount, slots.size(), true);
            int actuallyMoved = moveAmt - toMove.getCount();
            if (actuallyMoved <= 0) {
                return false;
            }
            ItemStack removed = slot.remove(actuallyMoved);
            slot.onTake(mcPlayer, removed);
            afterMutation();
            return true;
        }

        @Override
        public boolean depositCursor(int maxAmount) {
            if (level.isClientSide() || maxAmount <= 0 || apiInv == null) {
                return false;
            }
            ItemStack carried = getCarried();
            if (carried.isEmpty()) {
                return false;
            }
            int toDeposit = Math.min(maxAmount, carried.getCount());
            ItemStack chunk = carried.copyWithCount(toDeposit);
            if (apiInv.getNativeInventory() instanceof IItemHandler nativeHandler) {
                ItemStack rem = ItemHandlerHelper.insertItemStacked(nativeHandler, chunk, false);
                int inserted = toDeposit - rem.getCount();
                if (inserted <= 0) {
                    return false;
                }
                carried.shrink(inserted);
                if (carried.isEmpty()) {
                    setCarried(ItemStack.EMPTY);
                }
                afterMutation();
                return true;
            }
            ItemStackData remData = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(chunk, level.registryAccess()), false);
            if (remData != null) {
                ItemStack rem = NeoForgeTypeConverters.toItemStack(remData, level.registryAccess());
                int inserted = toDeposit - rem.getCount();
                if (inserted <= 0) {
                    return false;
                }
                carried.shrink(inserted);
                if (carried.isEmpty()) {
                    setCarried(ItemStack.EMPTY);
                }
                afterMutation();
                return true;
            }
            if (!moveItemStackTo(chunk, 0, machineSlotCount, false)) {
                return false;
            }
            int inserted = toDeposit - chunk.getCount();
            if (inserted <= 0) {
                return false;
            }
            carried.shrink(inserted);
            if (carried.isEmpty()) {
                setCarried(ItemStack.EMPTY);
            }
            afterMutation();
            return true;
        }

        @Override
        public boolean depositPlayerSlot() {
            if (level.isClientSide() || slot == null || isMachineSlot() || apiInv == null || machineSlotCount <= 0) {
                return false;
            }
            ItemStack stackInSlot = slot.getItem();
            if (stackInSlot.isEmpty()) {
                return false;
            }
            lastQuickMovedStack = stackInSlot.copy();
            if (apiInv.getNativeInventory() instanceof IItemHandler nativeHandler) {
                ItemStack rem = ItemHandlerHelper.insertItemStacked(nativeHandler, stackInSlot.copy(), false);
                if (rem.getCount() == stackInSlot.getCount()) {
                    return false;
                }
                slot.setByPlayer(rem);
                afterMutation();
                return true;
            }
            ItemStackData remData = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(stackInSlot, level.registryAccess()), false);
            if (remData != null) {
                ItemStack rem = NeoForgeTypeConverters.toItemStack(remData, level.registryAccess());
                if (rem.getCount() == stackInSlot.getCount()) {
                    return false;
                }
                slot.setByPlayer(rem);
                afterMutation();
                return true;
            }
            if (!moveItemStackTo(stackInSlot, 0, machineSlotCount, false)) {
                return false;
            }
            if (stackInSlot.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            afterMutation();
            return true;
        }

        @Override
        public boolean dropFromSlot(int maxAmount) {
            if (level.isClientSide() || maxAmount <= 0 || slot == null || !isMachineSlot()) {
                return false;
            }
            ItemStack slotStack = slot.getItem();
            if (slotStack.isEmpty() || !slot.mayPickup(mcPlayer)) {
                return false;
            }
            int take = Math.min(Math.min(maxAmount, slotStack.getMaxStackSize()), slotStack.getCount());
            ItemStack dropped = slot.remove(take);
            if (dropped.isEmpty()) {
                return false;
            }
            slot.onTake(mcPlayer, dropped);
            mcPlayer.drop(dropped, true);
            afterMutation();
            return true;
        }

        @Override
        public boolean swapWithHotbar(int hotbarSlot) {
            if (level.isClientSide() || slot == null || !isMachineSlot() || apiInv == null) {
                return false;
            }
            int invSlot = (hotbarSlot == 40) ? Inventory.SLOT_OFFHAND : ((hotbarSlot >= 0 && hotbarSlot < 9) ? hotbarSlot : -1);
            if (invSlot < 0) {
                return false;
            }
            ItemStack swapStack = mcPlayer.getInventory().getItem(invSlot);
            if (swapStack.isEmpty()) {
                ItemStack slotStack = slot.getItem();
                if (!slotStack.isEmpty() && slot.mayPickup(mcPlayer)) {
                    int take = Math.min(slotStack.getMaxStackSize(), slotStack.getCount());
                    ItemStack taken = slot.remove(take);
                    if (!taken.isEmpty()) {
                        mcPlayer.getInventory().setItem(invSlot, taken);
                        slot.onTake(mcPlayer, taken);
                        afterMutation();
                        return true;
                    }
                }
                return false;
            }
            if (apiInv.getNativeInventory() instanceof IItemHandler nativeHandler) {
                ItemStack rem = ItemHandlerHelper.insertItemStacked(nativeHandler, swapStack.copy(), false);
                if (rem.getCount() != swapStack.getCount()) {
                    mcPlayer.getInventory().setItem(invSlot, rem);
                    afterMutation();
                    return true;
                }
                return false;
            }
            ItemStackData remData = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(swapStack, level.registryAccess()), false);
            if (remData != null) {
                ItemStack rem = NeoForgeTypeConverters.toItemStack(remData, level.registryAccess());
                if (rem.getCount() != swapStack.getCount()) {
                    mcPlayer.getInventory().setItem(invSlot, rem);
                    afterMutation();
                    return true;
                }
            }
            return false;
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if ((slotId == -1 || (slotId >= 0 && slotId < this.slots.size())) && (handler != null || entityHandler != null)) {
            SlotClickContext ctx = new NeoForgeSlotClickContext(player, slotId, button, toApiClickType(clickType));
            boolean handled = entityScreen
                    ? (entityHandler != null && entityHandler.onSlotClick(ctx))
                    : (handler != null && handler.onSlotClick(ctx));
            if (handled) {
                return;
            }
        }
        if (slotId >= 0 && slotId < machineSlotCount) {
            Slot slot = this.slots.get(slotId);
            ItemStack carried = this.getCarried();
            ItemStack slotStack = slot.getItem();
            boolean isOversized = !slotStack.isEmpty() && slotStack.getCount() > slotStack.getMaxStackSize();
            if (clickType == ClickType.QUICK_CRAFT && usesDirectDeposit()) {
                return;
            }
            if (clickType == ClickType.SWAP && (usesDirectDeposit() || isOversized)) {
                if (level.isClientSide()) {
                    return;
                }
                int invSlot = (button == 40) ? Inventory.SLOT_OFFHAND : ((button >= 0 && button < 9) ? button : -1);
                if (invSlot < 0) {
                    return;
                }
                ItemStack swapStack = player.getInventory().getItem(invSlot);
                if (swapStack.isEmpty()) {
                    if (!slotStack.isEmpty() && slot.mayPickup(player)) {
                        int take = Math.min(slotStack.getMaxStackSize(), slotStack.getCount());
                        ItemStack taken = slot.remove(take);
                        if (!taken.isEmpty()) {
                            player.getInventory().setItem(invSlot, taken);
                            slot.onTake(player, taken);
                            slot.setChanged();
                            this.broadcastChanges();
                            this.syncNow();
                        }
                    }
                } else if (usesDirectDeposit()) {
                    if (apiInv.getNativeInventory() instanceof IItemHandler nativeHandler) {
                        ItemStack remMc = ItemHandlerHelper.insertItemStacked(nativeHandler, swapStack.copy(), false);
                        player.getInventory().setItem(invSlot, remMc);
                        if (revelContainer != null) {
                            revelContainer.refreshAllSlots();
                        }
                        slot.setChanged();
                        this.broadcastChanges();
                        this.syncNow();
                    } else {
                        ItemStackData rem = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(swapStack, level.registryAccess()), false);
                        if (rem != null) {
                            player.getInventory().setItem(invSlot, NeoForgeTypeConverters.toItemStack(rem, level.registryAccess()));
                            if (revelContainer != null) {
                                revelContainer.refreshAllSlots();
                            }
                            slot.setChanged();
                            this.broadcastChanges();
                            this.syncNow();
                        }
                    }
                }
                return;
            }
            if (!carried.isEmpty() && usesDirectDeposit() && clickType == ClickType.PICKUP && (button == 0 || button == 1)) {
                if (level.isClientSide()) {
                    return;
                }
                if (apiInv.getNativeInventory() instanceof IItemHandler nativeHandler) {
                    if (button == 0) {
                        ItemStack remMc = ItemHandlerHelper.insertItemStacked(nativeHandler, carried.copy(), false);
                        this.setCarried(remMc);
                    } else {
                        ItemStack remMc = ItemHandlerHelper.insertItemStacked(nativeHandler, carried.copyWithCount(1), false);
                        if (remMc.isEmpty()) {
                            carried.shrink(1);
                            if (carried.isEmpty()) {
                                this.setCarried(ItemStack.EMPTY);
                            }
                        }
                    }
                    if (revelContainer != null) {
                        revelContainer.refreshAllSlots();
                    }
                    slot.setChanged();
                    this.broadcastChanges();
                    this.syncNow();
                    return;
                }
                if (button == 0) {
                    ItemStackData rem = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(carried, level.registryAccess()), false);
                    if (rem != null) {
                        this.setCarried(NeoForgeTypeConverters.toItemStack(rem, level.registryAccess()));
                        if (revelContainer != null) {
                            revelContainer.refreshAllSlots();
                        }
                        slot.setChanged();
                        this.broadcastChanges();
                        this.syncNow();
                        return;
                    }
                } else {
                    ItemStack one = carried.copyWithCount(1);
                    ItemStackData rem = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(one, level.registryAccess()), false);
                    if (rem != null) {
                        if (rem.isEmpty()) {
                            carried.shrink(1);
                            if (carried.isEmpty()) {
                                this.setCarried(ItemStack.EMPTY);
                            }
                        }
                        if (revelContainer != null) {
                            revelContainer.refreshAllSlots();
                        }
                        slot.setChanged();
                        this.broadcastChanges();
                        this.syncNow();
                        return;
                    }
                }
            }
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
                        if (revelContainer != null) {
                            revelContainer.refreshAllSlots();
                        }
                        slot.setChanged();
                        this.broadcastChanges();
                        this.syncNow();
                        return;
                    }
                }
            }
            boolean singleItemTake = usesSingleItemTake();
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
        if (level.isClientSide() || slotId < 0 || slotId >= machineSlotCount || this.slots.size() <= machineSlotCount) {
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
        if (revelContainer != null && revelContainer.usesNativeSummary()) {
            revelContainer.refreshAllSlots();
            IItemHandler h = revelContainer.nativeHandler();
            ItemStack sample = revelContainer.summarySampleAt(slotId);
            if (h != null && !sample.isEmpty() && slot.mayPickup(player)) {
                int maxStd = Math.max(1, sample.getMaxStackSize());
                for (int iter = 0; iter < 64; iter++) {
                    ItemStack sim = extractMatchingFromHandler(h, sample, maxStd, true);
                    if (sim.isEmpty()) {
                        break;
                    }
                    ItemStack toMove = sim.copy();
                    this.moveItemStackTo(toMove, machineSlotCount, totalSlots, true);
                    int actuallyMoved = sim.getCount() - toMove.getCount();
                    if (actuallyMoved <= 0) {
                        break;
                    }
                    ItemStack removed = extractMatchingFromHandler(h, sample, actuallyMoved, false);
                    slot.onTake(player, removed);
                }
                revelContainer.refreshAllSlots();
                slot.setChanged();
                this.broadcastChanges();
                this.syncNow();
                return;
            }
        }
        for (int iter = 0; iter < 64 && slot.hasItem() && slot.mayPickup(player); iter++) {
            ItemStack stackInSlot = slot.getItem();
            int moveAmt = Math.min(stackInSlot.getMaxStackSize(), stackInSlot.getCount());
            ItemStack toMove = stackInSlot.copyWithCount(moveAmt);
            this.moveItemStackTo(toMove, machineSlotCount, totalSlots, true);
            int actuallyMoved = moveAmt - toMove.getCount();
            if (actuallyMoved <= 0) {
                break;
            }
            ItemStack removed = slot.remove(actuallyMoved);
            slot.onTake(player, removed);
        }
        slot.setChanged();
        this.broadcastChanges();
        this.syncNow();
    }

    public void depositAllMatchingFromPlayer(Player player, int clickedSlotId) {
        if (level.isClientSide() || machineSlotCount <= 0 || clickedSlotId < machineSlotCount || clickedSlotId >= this.slots.size()) {
            return;
        }
        ItemStack template = this.slots.get(clickedSlotId).getItem();
        if (template.isEmpty()) {
            template = this.getCarried();
        }
        if (template.isEmpty()) {
            template = this.lastQuickMovedStack;
        }
        if (template.isEmpty()) {
            return;
        }
        ItemStack matchRef = template.copy();
        for (int i = machineSlotCount; i < this.slots.size(); i++) {
            Slot s = this.slots.get(i);
            if (s.hasItem() && ItemStack.isSameItemSameComponents(matchRef, s.getItem())) {
                this.clicked(i, 0, ClickType.QUICK_MOVE, player);
            }
        }
        this.broadcastChanges();
        this.syncNow();
    }

    public void depositMatchingFromPlayer(Player player) {
        if (level.isClientSide() || apiInv == null || machineSlotCount <= 0 || this.slots.size() <= machineSlotCount) {
            return;
        }
        int mainEnd = Math.min(machineSlotCount + 27, this.slots.size());
        boolean changed = false;
        IItemHandler nativeHandler = (apiInv.getNativeInventory() instanceof IItemHandler h) ? h : null;
        for (int i = machineSlotCount; i < mainEnd; i++) {
            Slot s = this.slots.get(i);
            if (!s.hasItem()) {
                continue;
            }
            ItemStack current = s.getItem();
            if (nativeHandler != null) {
                boolean matched = false;
                for (int ns = 0; ns < nativeHandler.getSlots(); ns++) {
                    ItemStack existing = nativeHandler.getStackInSlot(ns);
                    if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, current)) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    continue;
                }
                ItemStack remMc = ItemHandlerHelper.insertItemStacked(nativeHandler, current.copy(), false);
                if (remMc.getCount() != current.getCount()) {
                    s.setByPlayer(remMc);
                    changed = true;
                }
                continue;
            }
            ItemStackData data = NeoForgeTypeConverters.fromItemStack(current, level.registryAccess());
            if (!apiInv.containsMatching(data)) {
                continue;
            }
            ItemStackData rem = apiInv.insertDirect(data, false);
            if (rem != null) {
                ItemStack remMc = NeoForgeTypeConverters.toItemStack(rem, level.registryAccess());
                if (remMc.getCount() != current.getCount()) {
                    s.setByPlayer(remMc);
                    changed = true;
                }
            } else {
                int before = current.getCount();
                this.moveItemStackTo(current, 0, machineSlotCount, false);
                if (current.getCount() != before) {
                    s.setByPlayer(current.isEmpty() ? ItemStack.EMPTY : current);
                    changed = true;
                }
            }
        }
        if (changed) {
            if (revelContainer != null) {
                revelContainer.refreshAllSlots();
            }
            this.broadcastChanges();
            this.syncNow();
        }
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
                if (!slot.mayPickup(player)) {
                    return ItemStack.EMPTY;
                }
                int moveAmt = Math.min(stackInSlot.getMaxStackSize(), stackInSlot.getCount());
                ItemStack toMove = stackInSlot.copyWithCount(moveAmt);
                if (totalSlots > machineSlotCount) {
                    this.moveItemStackTo(toMove, machineSlotCount, totalSlots, true);
                }
                int actuallyMoved = moveAmt - toMove.getCount();
                if (actuallyMoved <= 0) {
                    return ItemStack.EMPTY;
                }
                ItemStack removed = slot.remove(actuallyMoved);
                slot.onTake(player, removed);
                slot.setChanged();
                if (usesSingleStackQuickMove()) {
                    if (!level.isClientSide()) {
                        this.broadcastChanges();
                        this.syncNow();
                    }
                    return ItemStack.EMPTY;
                }
                return removed;
            } else if (machineSlotCount > 0) {
                lastQuickMovedStack = result.copy();
                if (usesDirectDeposit()) {
                    if (level.isClientSide()) {
                        return ItemStack.EMPTY;
                    }
                    if (apiInv.getNativeInventory() instanceof IItemHandler nativeHandler) {
                        ItemStack remMc = ItemHandlerHelper.insertItemStacked(nativeHandler, stackInSlot.copy(), false);
                        if (remMc.getCount() == stackInSlot.getCount()) {
                            return ItemStack.EMPTY;
                        }
                        slot.setByPlayer(remMc);
                        if (revelContainer != null) {
                            revelContainer.refreshAllSlots();
                        }
                        this.broadcastChanges();
                        this.syncNow();
                        return result;
                    }
                    ItemStackData rem = apiInv.insertDirect(NeoForgeTypeConverters.fromItemStack(stackInSlot, level.registryAccess()), false);
                    if (rem != null) {
                        ItemStack remMc = NeoForgeTypeConverters.toItemStack(rem, level.registryAccess());
                        if (remMc.getCount() == stackInSlot.getCount()) {
                            return ItemStack.EMPTY;
                        }
                        slot.setByPlayer(remMc);
                        if (revelContainer != null) {
                            revelContainer.refreshAllSlots();
                        }
                        this.broadcastChanges();
                        this.syncNow();
                        return result;
                    }
                }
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
                if (entityScreen) {
                    syncNow();
                } else {
                    BlockState state = level.getBlockState(pos);
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                    syncNow();
                }
            }
        }
    }

    @Override
    public void removed(Player player) {
        if (!level.isClientSide()) {
            NeoForgePlayerAccess pAccess = new NeoForgePlayerAccess(player);
            if (entityScreen && entityHandler != null && targetEntity != null) {
                entityHandler.onClose(pAccess, new NeoForgeEntityAccess(targetEntity));
            } else if (!entityScreen && handler != null) {
                handler.onClose(pAccess, new NeoForgeWorldAccess(level), NeoForgeTypeConverters.fromBlockPos(pos));
            }
        }
        super.removed(player);
    }

    @Override
    public boolean stillValid(Player player) {
        NeoForgePlayerAccess pAccess = new NeoForgePlayerAccess(player);
        if (entityScreen) {
            if (entityHandler != null) {
                return entityHandler.canInteract(pAccess, targetEntity != null ? new NeoForgeEntityAccess(targetEntity) : null);
            }
            return targetEntity != null && targetEntity.isAlive() && player.distanceToSqr(targetEntity) <= 100.0;
        }
        if (handler != null) {
            return handler.canInteract(pAccess, new NeoForgeWorldAccess(level), NeoForgeTypeConverters.fromBlockPos(pos));
        }
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    private static final int SUMMARY_CAP = 1_000_000_000;

    private static final class NativeSummaryEntry {
        final ItemStack sample;
        int totalCount;

        NativeSummaryEntry(ItemStack sample, int totalCount) {
            this.sample = sample;
            this.totalCount = totalCount;
        }
    }

    /**
     * Exact equivalent of Create's {@code InventorySummary.add(ItemStack, int)}:
     * buckets by {@link Item} and merges strictly via {@link ItemStack#isSameItemSameComponents}.
     */
    private static List<NativeSummaryEntry> buildNativeSummary(
            IItemHandler handler,
            String search,
            String order,
            List<ItemStack> stableOrder
    ) {
        Map<Item, List<NativeSummaryEntry>> byItem = new LinkedHashMap<>();
        int slots = handler.getSlots();
        for (int i = 0; i < slots; i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            int addAmt = stack.getCount();
            List<NativeSummaryEntry> bucket = byItem.computeIfAbsent(stack.getItem(), k -> new ArrayList<>());
            boolean merged = false;
            for (NativeSummaryEntry entry : bucket) {
                if (ItemStack.isSameItemSameComponents(entry.sample, stack)) {
                    if (entry.totalCount < SUMMARY_CAP) {
                        entry.totalCount = (int) Math.min((long) SUMMARY_CAP, (long) entry.totalCount + addAmt);
                    }
                    merged = true;
                    break;
                }
            }
            if (!merged) {
                bucket.add(new NativeSummaryEntry(stack.copyWithCount(1), addAmt));
            }
        }

        List<NativeSummaryEntry> all = new ArrayList<>();
        for (List<NativeSummaryEntry> bucket : byItem.values()) {
            all.addAll(bucket);
        }

        String filter = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        Comparator<NativeSummaryEntry> cmp = switch (order == null ? "count" : order.toLowerCase(Locale.ROOT)) {
            case "alphabetic", "name" -> Comparator
                    .comparing((NativeSummaryEntry e) -> e.sample.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Comparator.comparingInt((NativeSummaryEntry e) -> e.totalCount).reversed());
            case "mod_id" -> Comparator
                    .comparing((NativeSummaryEntry e) -> BuiltInRegistries.ITEM.getKey(e.sample.getItem()).getNamespace(), String.CASE_INSENSITIVE_ORDER)
                    .thenComparing((NativeSummaryEntry e) -> e.sample.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);
            default -> Comparator
                    .comparingInt((NativeSummaryEntry e) -> e.totalCount).reversed()
                    .thenComparing((NativeSummaryEntry e) -> e.sample.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);
        };

        if (!filter.isEmpty()) {
            List<NativeSummaryEntry> filtered = new ArrayList<>();
            for (NativeSummaryEntry entry : all) {
                if (matchesNativeSearch(entry.sample, filter)) {
                    filtered.add(entry);
                }
            }
            filtered.sort(cmp);
            return filtered;
        }

        if (stableOrder.isEmpty()) {
            all.sort(cmp);
            for (NativeSummaryEntry entry : all) {
                stableOrder.add(entry.sample.copy());
            }
            return all;
        }

        List<NativeSummaryEntry> ordered = new ArrayList<>(all.size());
        for (ItemStack key : stableOrder) {
            for (int i = 0; i < all.size(); i++) {
                NativeSummaryEntry candidate = all.get(i);
                if (ItemStack.isSameItemSameComponents(key, candidate.sample)) {
                    ordered.add(candidate);
                    all.remove(i);
                    break;
                }
            }
        }
        for (NativeSummaryEntry newlyAdded : all) {
            stableOrder.add(newlyAdded.sample.copy());
            ordered.add(newlyAdded);
        }
        return ordered;
    }

    private static boolean matchesNativeSearch(ItemStack sample, String filter) {
        String name = sample.getHoverName().getString().toLowerCase(Locale.ROOT);
        if (name.contains(filter)) {
            return true;
        }
        var key = BuiltInRegistries.ITEM.getKey(sample.getItem());
        if (key.getPath().toLowerCase(Locale.ROOT).contains(filter)
                || key.getNamespace().toLowerCase(Locale.ROOT).contains(filter)) {
            return true;
        }
        if (!sample.getComponentsPatch().isEmpty()) {
            String comps = sample.getComponentsPatch().toString().toLowerCase(Locale.ROOT);
            return comps.contains(filter) || comps.contains(filter.replace(' ', '_'));
        }
        return false;
    }

    private static ItemStack extractMatchingFromHandler(IItemHandler handler, ItemStack template, int maxAmount, boolean simulate) {
        if (maxAmount <= 0 || template.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack accumulated = ItemStack.EMPTY;
        int remaining = maxAmount;
        int slots = handler.getSlots();
        for (int i = 0; i < slots && remaining > 0; i++) {
            ItemStack inSlot = handler.getStackInSlot(i);
            if (inSlot.isEmpty() || !ItemStack.isSameItemSameComponents(inSlot, template)) {
                continue;
            }
            int take = Math.min(remaining, inSlot.getCount());
            ItemStack extracted = handler.extractItem(i, take, simulate);
            if (extracted.isEmpty()) {
                continue;
            }
            if (accumulated.isEmpty()) {
                accumulated = extracted.copy();
            } else {
                accumulated.grow(extracted.getCount());
            }
            remaining -= extracted.getCount();
        }
        return accumulated;
    }

    private static final class RevelInventoryContainer implements Container {
        private final ItemInventory inv;
        private final Level level;
        private final BlockPos pos;
        private final BlockEntity be;
        private final RevelContainerMenu menu;
        private final ItemStack[] liveStacks;
        private final ItemStack[] syncedSnapshots;
        private final int[] groupedCounts;
        private final ItemStack[] summarySamples;
        private final List<ItemStack> stableSummaryOrder = new ArrayList<>();

        private RevelInventoryContainer(ItemInventory inv, Level level, BlockPos pos, BlockEntity be, RevelContainerMenu menu) {
            this.inv = inv;
            this.level = level;
            this.pos = pos;
            this.be = be;
            this.menu = menu;
            int size = Math.max(0, inv.getSlotCount());
            this.liveStacks = new ItemStack[size];
            this.syncedSnapshots = new ItemStack[size];
            this.groupedCounts = new int[size];
            this.summarySamples = new ItemStack[size];
            for (int i = 0; i < size; i++) {
                this.liveStacks[i] = ItemStack.EMPTY;
                this.syncedSnapshots[i] = ItemStack.EMPTY;
                this.summarySamples[i] = ItemStack.EMPTY;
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

        private IItemHandler nativeHandler() {
            if (!level.isClientSide() && inv.getNativeInventory() instanceof IItemHandler h) {
                return h;
            }
            return null;
        }

        private boolean usesNativeSummary() {
            return nativeHandler() != null
                    && menu.latestSyncData != null
                    && menu.latestSyncData.getBoolean("revel_native_summary_group", false);
        }

        private ItemStack summarySampleAt(int slot) {
            return (slot >= 0 && slot < summarySamples.length) ? summarySamples[slot] : ItemStack.EMPTY;
        }

        private String encodeSummaryCounts() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < groupedCounts.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(groupedCounts[i]);
            }
            return sb.toString();
        }

        private void refreshSummarySlice(IItemHandler h) {
            DataTag sync = menu.latestSyncData;
            int scrollRow = sync != null ? Math.max(0, sync.getInt("scrollRow", 0)) : 0;
            int cols = sync != null ? Math.max(1, sync.getInt("revel_summary_columns", 9)) : 9;
            String search = sync != null ? sync.getString("search", "") : "";
            String order = sync != null ? sync.getString("revel_summary_order", "count") : "count";
            List<NativeSummaryEntry> entries = buildNativeSummary(h, search, order, stableSummaryOrder);
            int offset = scrollRow * cols;
            for (int i = 0; i < liveStacks.length; i++) {
                int idx = offset + i;
                if (idx >= 0 && idx < entries.size()) {
                    NativeSummaryEntry entry = entries.get(idx);
                    int displayCount = Math.min(Math.max(1, entry.sample.getMaxStackSize()), entry.totalCount);
                    ItemStack fresh = entry.sample.copyWithCount(displayCount);
                    liveStacks[i] = fresh;
                    syncedSnapshots[i] = fresh.copy();
                    summarySamples[i] = entry.sample.copy();
                    groupedCounts[i] = entry.totalCount;
                } else {
                    liveStacks[i] = ItemStack.EMPTY;
                    syncedSnapshots[i] = ItemStack.EMPTY;
                    summarySamples[i] = ItemStack.EMPTY;
                    groupedCounts[i] = 0;
                }
            }
        }

        private void refreshSlot(int slot) {
            if (level.isClientSide()) {
                return;
            }
            IItemHandler h = nativeHandler();
            if (h != null && usesNativeSummary()) {
                refreshSummarySlice(h);
                return;
            }
            groupedCounts[slot] = 0;
            summarySamples[slot] = ItemStack.EMPTY;
            ItemStack fresh;
            if (h != null) {
                int realSlot = inv.mapToNativeSlot(slot);
                fresh = (realSlot >= 0 && realSlot < h.getSlots()) ? h.getStackInSlot(realSlot).copy() : ItemStack.EMPTY;
            } else {
                fresh = NeoForgeTypeConverters.toItemStack(inv.getStack(slot), level.registryAccess());
            }
            liveStacks[slot] = fresh;
            syncedSnapshots[slot] = fresh.copy();
        }

        private void refreshAllSlots() {
            if (level.isClientSide()) {
                return;
            }
            IItemHandler h = nativeHandler();
            if (h != null && usesNativeSummary()) {
                refreshSummarySlice(h);
                return;
            }
            for (int i = 0; i < liveStacks.length; i++) {
                refreshSlot(i);
            }
        }

        private void applyToNativeSlot(IItemHandler h, int realSlot, ItemStack stack) {
            if (realSlot < 0 || realSlot >= h.getSlots()) {
                return;
            }
            ItemStack cur = h.getStackInSlot(realSlot);
            if (stack.isEmpty()) {
                if (!cur.isEmpty()) {
                    h.extractItem(realSlot, cur.getCount(), false);
                }
            } else if (!cur.isEmpty() && ItemStack.isSameItemSameComponents(cur, stack)) {
                if (stack.getCount() < cur.getCount()) {
                    h.extractItem(realSlot, cur.getCount() - stack.getCount(), false);
                } else if (stack.getCount() > cur.getCount()) {
                    h.insertItem(realSlot, stack.copyWithCount(stack.getCount() - cur.getCount()), false);
                }
            } else {
                if (!cur.isEmpty()) {
                    h.extractItem(realSlot, cur.getCount(), false);
                }
                h.insertItem(realSlot, stack.copy(), false);
            }
        }

        private void applyToSummarySlot(IItemHandler h, int slot, ItemStack newStack) {
            ItemStack sample = summarySamples[slot];
            ItemStack prevDisplay = syncedSnapshots[slot];
            if (sample.isEmpty()) {
                if (!newStack.isEmpty()) {
                    ItemHandlerHelper.insertItemStacked(h, newStack.copy(), false);
                }
                return;
            }
            if (newStack.isEmpty()) {
                extractMatchingFromHandler(h, sample, prevDisplay.getCount(), false);
            } else if (ItemStack.isSameItemSameComponents(sample, newStack)) {
                int delta = newStack.getCount() - prevDisplay.getCount();
                if (delta < 0) {
                    extractMatchingFromHandler(h, sample, -delta, false);
                } else if (delta > 0) {
                    ItemHandlerHelper.insertItemStacked(h, newStack.copyWithCount(delta), false);
                }
            } else {
                ItemHandlerHelper.insertItemStacked(h, newStack.copy(), false);
            }
        }

        private void flushDirtySlots() {
            if (level.isClientSide()) {
                return;
            }
            IItemHandler h = nativeHandler();
            boolean summary = h != null && usesNativeSummary();
            for (int i = 0; i < liveStacks.length; i++) {
                if (isDirty(i)) {
                    if (summary) {
                        applyToSummarySlot(h, i, liveStacks[i]);
                        refreshSummarySlice(h);
                    } else if (h != null) {
                        applyToNativeSlot(h, inv.mapToNativeSlot(i), liveStacks[i]);
                        refreshSlot(i);
                    } else {
                        inv.setStack(i, NeoForgeTypeConverters.fromItemStack(liveStacks[i], level.registryAccess()));
                        refreshSlot(i);
                    }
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
            if (level.isClientSide()) {
                return liveStacks[slot];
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
            if (level.isClientSide()) {
                ItemStack current = liveStacks[slot];
                if (current.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                ItemStack split = current.split(amount);
                if (current.isEmpty()) {
                    liveStacks[slot] = ItemStack.EMPTY;
                }
                syncedSnapshots[slot] = liveStacks[slot].copy();
                return split;
            }
            IItemHandler h = nativeHandler();
            if (h != null && usesNativeSummary()) {
                if (isDirty(slot)) {
                    flushDirtySlots();
                } else {
                    refreshSummarySlice(h);
                }
                ItemStack sample = summarySamples[slot];
                ItemStack extracted = extractMatchingFromHandler(h, sample, amount, false);
                refreshSummarySlice(h);
                setChanged();
                return extracted;
            }
            if (h != null) {
                if (isDirty(slot)) {
                    flushDirtySlots();
                }
                int realSlot = inv.mapToNativeSlot(slot);
                ItemStack extracted = (realSlot >= 0 && realSlot < h.getSlots())
                        ? h.extractItem(realSlot, amount, false)
                        : ItemStack.EMPTY;
                refreshSlot(slot);
                setChanged();
                return extracted;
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
            if (level.isClientSide()) {
                ItemStack current = liveStacks[slot];
                liveStacks[slot] = ItemStack.EMPTY;
                syncedSnapshots[slot] = ItemStack.EMPTY;
                return current;
            }
            IItemHandler h = nativeHandler();
            if (h != null && usesNativeSummary()) {
                ItemStack sample = summarySamples[slot];
                int take = syncedSnapshots[slot].getCount();
                ItemStack extracted = extractMatchingFromHandler(h, sample, take, false);
                refreshSummarySlice(h);
                return extracted;
            }
            if (h != null) {
                int realSlot = inv.mapToNativeSlot(slot);
                if (realSlot < 0 || realSlot >= h.getSlots()) {
                    return ItemStack.EMPTY;
                }
                ItemStack cur = h.getStackInSlot(realSlot);
                ItemStack extracted = cur.isEmpty() ? ItemStack.EMPTY : h.extractItem(realSlot, cur.getCount(), false);
                refreshSlot(slot);
                return extracted;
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
            if (level.isClientSide()) {
                liveStacks[slot] = stack;
                syncedSnapshots[slot] = stack.copy();
                return;
            }
            IItemHandler h = nativeHandler();
            if (h != null && usesNativeSummary()) {
                applyToSummarySlot(h, slot, stack);
                refreshSummarySlice(h);
                setChanged();
                return;
            }
            if (h != null) {
                applyToNativeSlot(h, inv.mapToNativeSlot(slot), stack);
            } else {
                inv.setStack(slot, NeoForgeTypeConverters.fromItemStack(stack, level.registryAccess()));
            }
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
            if (level.isClientSide()) {
                for (int i = 0; i < liveStacks.length; i++) {
                    liveStacks[i] = ItemStack.EMPTY;
                    syncedSnapshots[i] = ItemStack.EMPTY;
                }
                return;
            }
            for (int i = 0; i < inv.getSlotCount(); i++) {
                inv.setStack(i, ItemStackData.EMPTY);
            }
            setChanged();
        }
    }
}
