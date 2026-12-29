package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.ui.ButtonWidget;
import com.reveltechnologies.revel_lib.api.ui.EntityRenderWidget;
import com.reveltechnologies.revel_lib.api.ui.EntityScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.FluidTankWidget;
import com.reveltechnologies.revel_lib.api.ui.ItemIconWidget;
import com.reveltechnologies.revel_lib.api.ui.LabelWidget;
import com.reveltechnologies.revel_lib.api.ui.PanelWidget;
import com.reveltechnologies.revel_lib.api.ui.ProgressBarWidget;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.ui.SliderWidget;
import com.reveltechnologies.revel_lib.api.ui.SlotWidget;
import com.reveltechnologies.revel_lib.api.ui.TabButtonWidget;
import com.reveltechnologies.revel_lib.api.ui.TextFieldWidget;
import com.reveltechnologies.revel_lib.api.ui.TextureWidget;
import com.reveltechnologies.revel_lib.api.ui.ToggleWidget;
import com.reveltechnologies.revel_lib.api.ui.UiWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.neoforge.mixin.RevelSlotAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

public class RevelContainerScreen extends AbstractContainerScreen<RevelContainerMenu> {
    private static final ResourceLocation VANILLA_CONTAINER_TEX =
            ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final ResourceLocation VANILLA_FURNACE_TEX =
            ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final ResourceLocation BURN_PROGRESS_SPRITE =
            ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");
    private static final ResourceLocation LIT_PROGRESS_SPRITE =
            ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");
    private final ScreenHandler handler;
    private final EntityScreenHandler entityHandler;
    private final NeoForgeWorldAccess world;
    private final BlockPos apiPos;
    private ScreenSettings current;
    private int tickCounter;
    private String hoveredTooltip;
    private List<Component> hoveredTooltipLines;
    private int animatedSlotIndex = -1;
    private long slotAnimStartMs = 0L;
    private boolean draggingScrollbar = false;
    private boolean draggingSlider = false;
    private int lastShiftDragSlot = -1;
    private long lastShiftClickMs = 0L;
    private int lastShiftClickSlot = -1;
    private DataTag lastSyncData = new DataTag();
    private EditBox primarySearchBox;
    private String lastRecipeViewerText = null;
    private boolean suppressSearchSync = false;
    private final Map<String, String> textCache = new HashMap<>();
    private final Map<Integer, Integer> clientGroupedCounts = new HashMap<>();

    public RevelContainerScreen(RevelContainerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.handler = menu.handler();
        this.entityHandler = menu.entityHandler();
        this.world = new NeoForgeWorldAccess(menu.level());
        this.apiPos = NeoForgeTypeConverters.fromBlockPos(menu.pos());
        this.lastSyncData = menu.latestSyncData() != null ? menu.latestSyncData().copy() : new DataTag();
        this.current = rebuildSettings();
        this.imageWidth = current.width();
        this.imageHeight = current.height();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        int customInvX = lastSyncData != null ? lastSyncData.getInt("revel_player_inv_x", -1) : -1;
        int customInvY = lastSyncData != null ? lastSyncData.getInt("revel_player_inv_y", -1) : -1;
        int customInvLabelY = lastSyncData != null ? lastSyncData.getInt("revel_inv_label_y", -1) : -1;
        this.inventoryLabelX = customInvX >= 0 ? customInvX : Math.max(8, (this.imageWidth - 176) / 2 + 8);
        this.inventoryLabelY = customInvLabelY >= 0 ? customInvLabelY : (customInvY >= 0 ? customInvY - 11 : this.imageHeight - 94);
    }

    public static void onSyncPacketReceived(int containerId, DataTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof RevelContainerScreen rcs && rcs.menu.containerId == containerId && data != null) {
            rcs.menu.applySyncedData(data);
            DataTag merged = rcs.menu.latestSyncData() != null ? rcs.menu.latestSyncData().copy() : data.copy();
            rcs.lastSyncData = merged;
            int customInvX = merged.getInt("revel_player_inv_x", -1);
            int customInvY = merged.getInt("revel_player_inv_y", -1);
            int customInvLabelY = merged.getInt("revel_inv_label_y", -1);
            if (customInvX >= 0) {
                rcs.inventoryLabelX = customInvX;
            }
            if (customInvLabelY >= 0) {
                rcs.inventoryLabelY = customInvLabelY;
            } else if (customInvY >= 0) {
                rcs.inventoryLabelY = customInvY - 11;
            }
            rcs.current = rcs.menu.rebuildSettingsFor(merged);
            rcs.updateClientGrouping();
            if (!rcs.draggingSlider && !(rcs.getFocused() instanceof EditBox)) {
                rcs.rebuildInteractiveWidgets();
            }
        }
    }

    private boolean hasCustomBackground() {
        for (UiWidget widget : current.widgets()) {
            if (widget instanceof TextureWidget tw && tw.id().startsWith("bg")) {
                return true;
            }
            if (widget instanceof PanelWidget pw && "bg".equals(pw.id())) {
                return true;
            }
        }
        return false;
    }

    private static void draw3DSlot(GuiGraphics graphics, int x, int y, boolean darkMode) {
        if (darkMode) {
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF333333);
            graphics.fill(x, y, x + 16, y + 16, 0xFF181818);
            graphics.fill(x - 1, y - 1, x + 16, y, 0xFF000000);
            graphics.fill(x - 1, y - 1, x, y + 16, 0xFF000000);
            graphics.fill(x + 16, y, x + 17, y + 17, 0xFF555555);
            graphics.fill(x, y + 16, x + 17, y + 17, 0xFF555555);
        } else {
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
            graphics.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
            graphics.fill(x - 1, y - 1, x + 16, y, 0xFF373737);
            graphics.fill(x - 1, y - 1, x, y + 16, 0xFF373737);
            graphics.fill(x + 16, y, x + 17, y + 17, 0xFFFFFFFF);
            graphics.fill(x, y + 16, x + 17, y + 17, 0xFFFFFFFF);
        }
    }

    private ScreenSettings rebuildSettings() {
        if (menu.isEntityScreen() && entityHandler != null && menu.targetEntity() != null) {
            Minecraft mc = Minecraft.getInstance();
            DataTag data = lastSyncData != null ? lastSyncData.copy() : new DataTag();
            if (mc.player != null && data.isEmpty()) {
                entityHandler.writeSyncData(new NeoForgePlayerAccess(mc.player), new NeoForgeEntityAccess(menu.targetEntity()), data);
                this.lastSyncData = data;
            }
            return menu.rebuildSettingsFor(this.lastSyncData);
        }
        if (handler == null) {
            return menu.settings();
        }
        DataTag data = lastSyncData != null ? lastSyncData.copy() : new DataTag();
        handler.writeSyncData(world, apiPos, data);
        this.lastSyncData = data;
        return handler.buildScreen(world, apiPos, data);
    }

    private int recipeViewerSyncMode() {
        if (lastSyncData == null) {
            return -1;
        }
        return lastSyncData.getInt("revel_recipe_viewer_sync", lastSyncData.getInt("jeiSync", -1));
    }

    private void sendAction(String type, String actionId, String textValue, boolean boolValue, double doubleValue) {
        DataTag tag = new DataTag();
        tag.putString("screenId", menu.screenId().toString());
        tag.putString("dimension", menu.level().dimension().location().toString());
        tag.putInt("x", apiPos.x());
        tag.putInt("y", apiPos.y());
        tag.putInt("z", apiPos.z());
        if (menu.isEntityScreen()) {
            tag.putInt("entityId", menu.entityId());
        }
        tag.putString("type", type);
        tag.putString("actionId", actionId);
        if (textValue != null) {
            tag.putString("text", textValue);
        }
        tag.putBoolean("bool", boolValue);
        tag.putDouble("double", doubleValue);
        if (this.minecraft != null && this.minecraft.player != null) {
            tag.putUuid("playerUuid", this.minecraft.player.getUUID());
        }
        NetworkService.INSTANCE.sendToServer(NeoForgeNetworkService.SCREEN_ACTION_PACKET, tag);
    }

    private static Component resolveTextComponent(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        return raw.startsWith("key:") ? Component.translatable(raw.substring(4)) : Component.literal(raw);
    }

    @Override
    protected void init() {
        super.init();
        int bottomReserve = lastSyncData != null ? lastSyncData.getInt("revel_bottom_margin", -1) : -1;
        if (bottomReserve < 0 && RecipeViewerCompat.isRecipeViewerLoaded()) {
            bottomReserve = 24;
        }
        if (bottomReserve > 0 && this.topPos + this.imageHeight > this.height - bottomReserve) {
            this.topPos = Math.max(1, this.height - bottomReserve - this.imageHeight);
        }
        rebuildInteractiveWidgets();
        int mode = recipeViewerSyncMode();
        if ((mode == 0 || mode == 1) && primarySearchBox != null) {
            String rv = RecipeViewerCompat.getSearchText();
            if (rv != null) {
                lastRecipeViewerText = rv;
                if (!rv.isEmpty() && !rv.equals(primarySearchBox.getValue())) {
                    suppressSearchSync = true;
                    primarySearchBox.setValue(rv);
                    suppressSearchSync = false;
                }
            }
        }
    }

    private void rebuildInteractiveWidgets() {
        this.clearWidgets();
        primarySearchBox = null;
        for (UiWidget widget : current.widgets()) {
            if (widget instanceof TabButtonWidget tabW) {
                int tx = this.leftPos + tabW.x();
                int ty = this.topPos + tabW.y();
                AbstractWidget tabBtn = new AbstractWidget(tx, ty, tabW.width(), tabW.height(), resolveTextComponent(tabW.tooltip())) {
                    @Override
                    protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
                        ResourceLocation sprite = NeoForgeTypeConverters.toResourceLocation(
                                tabW.selected() ? tabW.selectedSprite() : tabW.normalSprite());
                        g.blitSprite(sprite, getX(), getY(), getWidth(), getHeight());
                        Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(tabW.iconItemId()));
                        if (item != null) {
                            int iconX = getX() + (tabW.selected() ? 9 : 8);
                            int iconY = getY() + Math.max(0, (getHeight() - 16) / 2);
                            g.renderItem(new ItemStack(item), iconX, iconY);
                        }
                    }

                    @Override
                    public void onClick(double mx, double my) {
                        playDownSound(Minecraft.getInstance().getSoundManager());
                        if (menu.isEntityScreen() && entityHandler != null && menu.targetEntity() != null && Minecraft.getInstance().player != null) {
                            entityHandler.onButtonClick(new NeoForgePlayerAccess(Minecraft.getInstance().player), new NeoForgeEntityAccess(menu.targetEntity()), tabW.actionId());
                        } else if (handler != null) {
                            handler.onButtonClick(world, apiPos, tabW.actionId());
                        }
                        sendAction("button", tabW.actionId(), null, false, 0.0);
                    }

                    @Override
                    protected void updateWidgetNarration(NarrationElementOutput output) {
                    }
                };
                if (!tabW.tooltip().isEmpty()) {
                    tabBtn.setTooltip(Tooltip.create(resolveTextComponent(tabW.tooltip())));
                }
                this.addRenderableWidget(tabBtn);
            } else if (widget instanceof ButtonWidget bw) {
                Button.OnPress onPress = b -> {
                    if (menu.isEntityScreen() && entityHandler != null && menu.targetEntity() != null && Minecraft.getInstance().player != null) {
                        entityHandler.onButtonClick(new NeoForgePlayerAccess(Minecraft.getInstance().player), new NeoForgeEntityAccess(menu.targetEntity()), bw.actionId());
                    } else if (handler != null) {
                        handler.onButtonClick(world, apiPos, bw.actionId());
                    }
                    sendAction("button", bw.actionId(), null, false, 0.0);
                    this.current = rebuildSettings();
                    rebuildInteractiveWidgets();
                };
                Button btn;
                if (bw.label().isEmpty()) {
                    btn = new Button(this.leftPos + bw.x(), this.topPos + bw.y(), bw.width(), bw.height(), Component.empty(), onPress, java.util.function.Supplier::get) {
                        @Override
                        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
                            if (this.isHovered()) {
                                g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x33FFFFFF);
                            }
                        }
                    };
                } else {
                    btn = Button.builder(resolveTextComponent(bw.label()), onPress)
                            .bounds(this.leftPos + bw.x(), this.topPos + bw.y(), bw.width(), bw.height()).build();
                }
                btn.active = bw.enabled();
                this.addRenderableWidget(btn);
            } else if (widget instanceof ToggleWidget tw) {
                Component base = resolveTextComponent(tw.label());
                Component labelComp = base.copy().append(": " + (tw.checked() ? "ON" : "OFF"));
                Button btn = Button.builder(labelComp, b -> {
                    boolean next = !tw.checked();
                    if (menu.isEntityScreen() && entityHandler != null && menu.targetEntity() != null && Minecraft.getInstance().player != null) {
                        entityHandler.onToggleChanged(new NeoForgePlayerAccess(Minecraft.getInstance().player), new NeoForgeEntityAccess(menu.targetEntity()), tw.actionId(), next);
                    } else if (handler != null) {
                        handler.onToggleChanged(world, apiPos, tw.actionId(), next);
                    }
                    sendAction("toggle", tw.actionId(), null, next, 0.0);
                    this.current = rebuildSettings();
                    rebuildInteractiveWidgets();
                }).bounds(this.leftPos + tw.x(), this.topPos + tw.y(), tw.width(), tw.height()).build();
                btn.active = tw.enabled();
                if (!tw.tooltip().isEmpty()) {
                    btn.setTooltip(Tooltip.create(resolveTextComponent(tw.tooltip())));
                }
                this.addRenderableWidget(btn);
            } else if (widget instanceof TextFieldWidget tf) {
                EditBox box = new EditBox(this.font, this.leftPos + tf.x(), this.topPos + tf.y(), tf.width(), tf.height(), Component.literal(tf.placeholder()));
                box.setMaxLength(tf.maxLength());
                if (hasCustomBackground() && tf.height() <= 12) {
                    box.setBordered(false);
                    box.setTextColor(0xFFFFFF);
                }
                box.setValue(textCache.getOrDefault(tf.id(), tf.value()));
                box.setResponder(val -> {
                    textCache.put(tf.id(), val);
                    if (menu.isEntityScreen() && entityHandler != null && menu.targetEntity() != null && Minecraft.getInstance().player != null) {
                        entityHandler.onTextChanged(new NeoForgePlayerAccess(Minecraft.getInstance().player), new NeoForgeEntityAccess(menu.targetEntity()), tf.actionId(), val);
                    } else if (handler != null) {
                        handler.onTextChanged(world, apiPos, tf.actionId(), val);
                    }
                    sendAction("text", tf.actionId(), val, false, 0.0);
                    if (!suppressSearchSync) {
                        int mode = recipeViewerSyncMode();
                        if (mode == 0 || mode == 2) {
                            RecipeViewerCompat.setSearchText(val);
                            lastRecipeViewerText = val;
                        }
                    }
                });
                if (primarySearchBox == null) {
                    primarySearchBox = box;
                }
                this.addRenderableWidget(box);
            } else if (widget instanceof SliderWidget sw) {
                if (!sw.visible()) {
                    continue;
                }
                double span = Math.max(1e-6, sw.max() - sw.min());
                double ratio = Mth.clamp((sw.value() - sw.min()) / span, 0.0, 1.0);
                AbstractSliderButton slider = new AbstractSliderButton(
                        this.leftPos + sw.x(), this.topPos + sw.y(), sw.width(), sw.height(), Component.empty(), ratio
                ) {
                    private double lastApplied = Double.NaN;

                    {
                        updateMessage();
                    }

                    private double steppedValue() {
                        double raw = sw.min() + this.value * span;
                        if (sw.precision() == 0) {
                            return Math.round(raw);
                        }
                        double pow = Math.pow(10.0, sw.precision());
                        return Math.round(raw * pow) / pow;
                    }

                    @Override
                    protected void updateMessage() {
                        double val = steppedValue();
                        String formatted = sw.precision() == 0
                                ? String.valueOf(Math.round(val))
                                : String.format(Locale.ROOT, "%." + sw.precision() + "f", val);
                        String suffix = sw.unit().isEmpty() ? "" : " " + sw.unit();
                        setMessage(resolveTextComponent(sw.label()).copy().append(": " + formatted + suffix));
                    }

                    @Override
                    public void onClick(double mx, double my) {
                        draggingSlider = true;
                        super.onClick(mx, my);
                    }

                    @Override
                    public void onRelease(double mx, double my) {
                        draggingSlider = false;
                        super.onRelease(mx, my);
                    }

                    @Override
                    protected void applyValue() {
                        double next = steppedValue();
                        if (Double.isNaN(lastApplied) || Math.abs(next - lastApplied) > 1e-6) {
                            lastApplied = next;
                            if (menu.isEntityScreen() && entityHandler != null && menu.targetEntity() != null && Minecraft.getInstance().player != null) {
                                entityHandler.onSliderChanged(new NeoForgePlayerAccess(Minecraft.getInstance().player), new NeoForgeEntityAccess(menu.targetEntity()), sw.actionId(), next);
                            } else if (handler != null) {
                                handler.onSliderChanged(world, apiPos, sw.actionId(), next);
                            }
                            sendAction("slider", sw.actionId(), null, false, next);
                        }
                    }
                };
                if (!sw.tooltip().isEmpty()) {
                    slider.setTooltip(Tooltip.create(resolveTextComponent(sw.tooltip())));
                }
                this.addRenderableWidget(slider);
            }
        }
    }

    private void updateClientGrouping() {
        clientGroupedCounts.clear();
        List<RevelContainerMenu.RevelMenuSlot> machineSlots = menu.machineSlots();
        boolean group = lastSyncData != null && lastSyncData.getBoolean("revel_client_group_stacks", false);
        if (!group) {
            for (RevelContainerMenu.RevelMenuSlot slot : machineSlots) {
                SlotWidget sw = slot.widget();
                RevelSlotAccessor acc = (RevelSlotAccessor) (Object) slot;
                acc.revel$setX(sw.x());
                acc.revel$setY(sw.y());
                slot.setActive(sw.active());
            }
            return;
        }
        List<int[]> baseCoords = new ArrayList<>();
        for (RevelContainerMenu.RevelMenuSlot slot : machineSlots) {
            SlotWidget sw = slot.widget();
            if (sw.active()) {
                baseCoords.add(new int[]{sw.x(), sw.y()});
            }
        }
        List<RevelContainerMenu.RevelMenuSlot> visibleSlots = new ArrayList<>();
        List<RevelContainerMenu.RevelMenuSlot> emptySlots = new ArrayList<>();
        for (RevelContainerMenu.RevelMenuSlot slot : machineSlots) {
            if (!slot.widget().active()) {
                slot.setActive(false);
                continue;
            }
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) {
                emptySlots.add(slot);
                continue;
            }
            // Never group unstackable items (tools, armor, enchanted books, etc.)
            if (stack.getMaxStackSize() <= 1) {
                visibleSlots.add(slot);
                continue;
            }
            RevelContainerMenu.RevelMenuSlot existing = null;
            for (RevelContainerMenu.RevelMenuSlot candidate : visibleSlots) {
                ItemStack candStack = candidate.getItem();
                if (!candStack.isEmpty() && candStack.getMaxStackSize() > 1
                        && ItemStack.isSameItemSameComponents(candStack, stack)) {
                    existing = candidate;
                    break;
                }
            }
            if (existing != null) {
                clientGroupedCounts.merge(existing.index, stack.getCount(), Integer::sum);
                slot.setActive(false);
            } else {
                clientGroupedCounts.put(slot.index, stack.getCount());
                visibleSlots.add(slot);
            }
        }
        visibleSlots.addAll(emptySlots);
        int coordCount = baseCoords.size();
        for (int i = 0; i < visibleSlots.size(); i++) {
            RevelContainerMenu.RevelMenuSlot slot = visibleSlots.get(i);
            if (i < coordCount) {
                int[] coord = baseCoords.get(i);
                RevelSlotAccessor acc = (RevelSlotAccessor) (Object) slot;
                acc.revel$setX(coord[0]);
                acc.revel$setY(coord[1]);
                slot.setActive(true);
            } else {
                slot.setActive(false);
            }
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateClientGrouping();
        int mode = recipeViewerSyncMode();
        if ((mode == 0 || mode == 1) && primarySearchBox != null && !primarySearchBox.isFocused()) {
            String rv = RecipeViewerCompat.getSearchText();
            if (rv != null && !rv.equals(lastRecipeViewerText)) {
                lastRecipeViewerText = rv;
                if (!rv.equals(primarySearchBox.getValue())) {
                    suppressSearchSync = true;
                    primarySearchBox.setValue(rv);
                    suppressSearchSync = false;
                }
            }
        }
        tickCounter++;
        if (tickCounter >= Math.max(1, current.syncIntervalTicks())) {
            tickCounter = 0;
            if (!menu.isEntityScreen()) {
                this.current = rebuildSettings();
                if (!draggingSlider && !(this.getFocused() instanceof EditBox)) {
                    rebuildInteractiveWidgets();
                }
            }
        }
    }

    private static void drawSlotFrame(GuiGraphics graphics, int x, int y) {
        graphics.blit(VANILLA_CONTAINER_TEX, x - 1, y - 1, 7, 17, 18, 18);
    }

    private static void drawVanillaPanel(GuiGraphics graphics, int left, int top, int width, int height) {
        int c = 7;
        int innerW = Math.max(0, width - c * 2);
        int innerH = Math.max(0, height - c * 2);
        // Interior fill
        graphics.fill(left + c, top + c, left + width - c, top + height - c, 0xFFC6C6C6);
        // Corners (7x7) from vanilla generic_54.png (176x222 active area)
        graphics.blit(VANILLA_CONTAINER_TEX, left, top, 0, 0, c, c);
        graphics.blit(VANILLA_CONTAINER_TEX, left + width - c, top, 169, 0, c, c);
        graphics.blit(VANILLA_CONTAINER_TEX, left, top + height - c, 0, 215, c, c);
        graphics.blit(VANILLA_CONTAINER_TEX, left + width - c, top + height - c, 169, 215, c, c);
        // Stretched edges
        if (innerW > 0) {
            graphics.blit(VANILLA_CONTAINER_TEX, left + c, top, innerW, c, c, 0, 162, c, 256, 256);
            graphics.blit(VANILLA_CONTAINER_TEX, left + c, top + height - c, innerW, c, c, 215, 162, c, 256, 256);
        }
        if (innerH > 0) {
            graphics.blit(VANILLA_CONTAINER_TEX, left, top + c, c, innerH, 0, c, c, 208, 256, 256);
            graphics.blit(VANILLA_CONTAINER_TEX, left + width - c, top + c, c, innerH, 169, c, c, 208, 256, 256);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;

        boolean customBg = hasCustomBackground();
        if (current.backgroundTexture() != null) {
            graphics.blit(
                    NeoForgeTypeConverters.toResourceLocation(current.backgroundTexture()),
                    left, top, 0, 0, this.imageWidth, this.imageHeight
            );
        } else if (!customBg) {
            drawVanillaPanel(graphics, left, top, this.imageWidth, this.imageHeight);
        }

        boolean hidePlayerInv = lastSyncData != null && lastSyncData.getBoolean("revel_hide_player_inv", false);
        if (current.showPlayerInventory() && !customBg && current.backgroundTexture() == null && !hidePlayerInv) {
            if (this.imageWidth == 176 && current.backgroundTexture() == null) {
                graphics.blit(VANILLA_CONTAINER_TEX, left, top + this.imageHeight - 96, 0, 126, 176, 96);
            } else {
                int invX = Math.max(8, (this.imageWidth - 176) / 2 + 8);
                int invY = this.imageHeight - 82;
                int hotbarY = this.imageHeight - 24;
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 9; col++) {
                        drawSlotFrame(graphics, left + invX + col * 18, top + invY + row * 18);
                    }
                }
                for (int col = 0; col < 9; col++) {
                    drawSlotFrame(graphics, left + invX + col * 18, top + hotbarY);
                }
            }
        }

        hoveredTooltip = null;
        String slotStyle = lastSyncData != null ? lastSyncData.getString("revel_slot_style", "") : "";
        boolean has3DSlots = "light_3d".equals(slotStyle) || "dark_3d".equals(slotStyle);
        boolean dark3DSlots = "dark_3d".equals(slotStyle);
        boolean panelBezel = lastSyncData != null && lastSyncData.getBoolean("revel_panel_bezel", false);
        boolean flatProgress = lastSyncData != null && lastSyncData.getBoolean("revel_flat_progress_bar", false);
        for (UiWidget widget : current.widgets()) {
            int wx = left + widget.x();
            int wy = top + widget.y();
            if (widget instanceof TextureWidget tw) {
                boolean tinted = (tw.tintRgb() & 0xFFFFFF) != 0xFFFFFF;
                if (tinted) {
                    float r = ((tw.tintRgb() >> 16) & 0xFF) / 255.0f;
                    float g = ((tw.tintRgb() >> 8) & 0xFF) / 255.0f;
                    float b = (tw.tintRgb() & 0xFF) / 255.0f;
                    RenderSystem.setShaderColor(r, g, b, 1.0f);
                }
                graphics.blit(
                        NeoForgeTypeConverters.toResourceLocation(tw.texture()),
                        wx, wy, tw.u(), tw.v(), tw.width(), tw.height(),
                        tw.textureWidth(), tw.textureHeight()
                );
                if (tinted) {
                    RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                }
            } else if (widget instanceof PanelWidget pw) {
                if ("bg".equals(pw.id()) && panelBezel) {
                    graphics.fill(wx, wy, wx + pw.width(), wy + pw.height(), 0xFF000000 | pw.backgroundColorRgb());
                    // Crisp 2px vanilla bezel highlights & shadows
                    graphics.fill(wx, wy, wx + pw.width(), wy + 1, 0xFFFFFFFF);
                    graphics.fill(wx, wy, wx + 1, wy + pw.height(), 0xFFFFFFFF);
                    graphics.fill(wx + 1, wy + 1, wx + pw.width() - 1, wy + 2, 0xFFFFFFFF);
                    graphics.fill(wx + 1, wy + 1, wx + 2, wy + pw.height() - 1, 0xFFFFFFFF);
                    graphics.fill(wx, wy + pw.height() - 1, wx + pw.width(), wy + pw.height(), 0xFF000000);
                    graphics.fill(wx + pw.width() - 1, wy, wx + pw.width(), wy + pw.height(), 0xFF000000);
                    graphics.fill(wx + 1, wy + pw.height() - 2, wx + pw.width() - 1, wy + pw.height() - 1, 0xFF555555);
                    graphics.fill(wx + pw.width() - 2, wy + 1, wx + pw.width() - 1, wy + pw.height() - 1, 0xFF555555);
                } else {
                    graphics.fill(wx, wy, wx + pw.width(), wy + pw.height(), 0xFF000000 | pw.borderColorRgb());
                    graphics.fill(wx + 1, wy + 1, wx + pw.width() - 1, wy + pw.height() - 1, 0xFF000000 | pw.backgroundColorRgb());
                }
            } else if (widget instanceof ProgressBarWidget pb) {
                if ("cook_bar".equals(pb.id()) || (!pb.vertical() && pb.width() == 24 && pb.height() == 17)) {
                    graphics.blit(VANILLA_FURNACE_TEX, wx, wy, 79, 34, 24, 17);
                    int fillW = Math.round(24 * Math.max(0.0f, Math.min(1.0f, pb.progress())));
                    if (fillW > 0) {
                        graphics.blitSprite(BURN_PROGRESS_SPRITE, 24, 16, 0, 0, wx, wy, fillW, 16);
                    }
                } else if ("burn_bar".equals(pb.id()) || (pb.width() == 14 && pb.height() == 14)) {
                    graphics.blit(VANILLA_FURNACE_TEX, wx, wy, 56, 36, 14, 14);
                    int fillH = Math.round(14 * Math.max(0.0f, Math.min(1.0f, pb.progress())));
                    if (fillH > 0) {
                        graphics.blitSprite(LIT_PROGRESS_SPRITE, 14, 14, 0, 14 - fillH, wx, wy + 14 - fillH, 14, fillH);
                    }
                } else if (flatProgress) {
                    int bgRgb = lastSyncData.getInt("revel_progress_bg_rgb", 0x8B8B8B);
                    int borderRgb = lastSyncData.getInt("revel_progress_border_rgb", 0x333333);
                    graphics.fill(wx, wy, wx + pb.width(), wy + pb.height(), 0xFF000000 | bgRgb);
                    graphics.renderOutline(wx, wy, pb.width(), pb.height(), 0xFF000000 | borderRgb);
                    float ratio = Math.max(0.0f, Math.min(1.0f, pb.progress()));
                    if (pb.vertical()) {
                        int fillH = Math.min(pb.height() - 2, (int) (ratio * (pb.height() - 2)));
                        if (fillH > 0) {
                            graphics.fill(wx + 1, wy + pb.height() - 1 - fillH, wx + pb.width() - 1, wy + pb.height() - 1, 0xFF000000 | pb.fillColorRgb());
                        }
                    } else {
                        int fillW = Math.min(pb.width() - 2, (int) (ratio * (pb.width() - 2)));
                        if (fillW > 0) {
                            graphics.fill(wx + 1, wy + 1, wx + 1 + fillW, wy + pb.height() - 1, 0xFF000000 | pb.fillColorRgb());
                        }
                    }
                } else {
                    graphics.fill(wx - 1, wy - 1, wx + pb.width() + 1, wy + pb.height() + 1, 0xFF373737);
                    graphics.fill(wx, wy, wx + pb.width() + 1, wy + pb.height() + 1, 0xFFFFFFFF);
                    graphics.fill(wx, wy, wx + pb.width(), wy + pb.height(), 0xFF555555);
                    float ratio = Math.max(0.0f, Math.min(1.0f, pb.progress()));
                    if (pb.vertical()) {
                        int fillH = Math.round(pb.height() * ratio);
                        graphics.fill(wx, wy + pb.height() - fillH, wx + pb.width(), wy + pb.height(), 0xFF000000 | pb.fillColorRgb());
                    } else {
                        int fillW = Math.round(pb.width() * ratio);
                        graphics.fill(wx, wy, wx + fillW, wy + pb.height(), 0xFF000000 | pb.fillColorRgb());
                    }
                }
                if (pb.tooltip() != null && !pb.tooltip().isEmpty() && mouseX >= wx && mouseX < wx + pb.width() && mouseY >= wy && mouseY < wy + pb.height()) {
                    hoveredTooltip = pb.tooltip();
                }
            } else if (widget instanceof FluidTankWidget fw) {
                graphics.fill(wx, wy, wx + fw.width(), wy + fw.height(), 0xFF333333);
                graphics.fill(wx + 1, wy + 1, wx + fw.width() - 1, wy + fw.height() - 1, 0xFF181818);
                int innerH = Math.max(0, fw.height() - 2);
                int fillH = Math.round(innerH * fw.fillRatio());
                if (fillH > 0) {
                    graphics.fill(wx + 1, wy + 1 + (innerH - fillH), wx + fw.width() - 1, wy + fw.height() - 1, 0xFF000000 | fw.tintColorRgb());
                }
                if (mouseX >= wx && mouseX <= wx + fw.width() && mouseY >= wy && mouseY <= wy + fw.height()) {
                    hoveredTooltip = fw.amountMb() + " / " + fw.capacityMb() + " mB";
                }
            } else if (widget instanceof SlotWidget sw) {
                if (!sw.active()) {
                    continue;
                }
                boolean customSlotTextures = lastSyncData != null && lastSyncData.getBoolean("revel_custom_slot_textures", false);
                if (has3DSlots) {
                    draw3DSlot(graphics, wx, wy, dark3DSlots);
                } else if (!customSlotTextures) {
                    if (!customBg && !sw.allowInsert() && sw.allowExtract()) {
                        graphics.blit(VANILLA_FURNACE_TEX, wx - 5, wy - 5, 111, 30, 26, 26);
                    } else {
                        drawSlotFrame(graphics, wx, wy);
                    }
                }
            } else if (widget instanceof EntityRenderWidget ew) {
                LivingEntity target = findClientLivingEntity(ew.entityUuid());
                if (target != null) {
                    int scale = ew.scale() > 0
                            ? ew.scale()
                            : Mth.clamp(Math.round(26.0f / Math.max(0.6f, Math.max(target.getBbWidth(), target.getBbHeight()))), 14, 36);
                    float lookX = ew.followMouse() ? (float) mouseX : (wx + ew.width() * 0.5f);
                    float lookY = ew.followMouse() ? (float) mouseY : (wy + ew.height() * 0.5f);
                    graphics.enableScissor(wx, wy, wx + ew.width(), wy + ew.height());
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                            graphics, wx, wy, wx + ew.width(), wy + ew.height(),
                            scale, ew.yOffset(), lookX, lookY, target
                    );
                    graphics.disableScissor();
                }
            } else if (widget instanceof LabelWidget lw) {
                String raw = lw.text();
                float labelScale = 1.0f;
                int maxWidth = -1;
                while (true) {
                    if (raw.startsWith("scale:")) {
                        int next = raw.indexOf(':', 6);
                        if (next > 6) {
                            try {
                                labelScale = Float.parseFloat(raw.substring(6, next));
                            } catch (NumberFormatException ignored) {
                            }
                            raw = raw.substring(next + 1);
                            continue;
                        }
                    } else if (raw.startsWith("maxw:")) {
                        int next = raw.indexOf(':', 5);
                        if (next > 5) {
                            try {
                                maxWidth = Integer.parseInt(raw.substring(5, next));
                            } catch (NumberFormatException ignored) {
                            }
                            raw = raw.substring(next + 1);
                            continue;
                        }
                    }
                    break;
                }
                Component comp = raw.startsWith("key:") ? Component.translatable(raw.substring(4)) : Component.literal(raw);
                if (maxWidth > 0 && this.font.width(comp) > maxWidth) {
                    String truncated = this.font.plainSubstrByWidth(comp.getString(), Math.max(8, maxWidth - 7));
                    comp = Component.literal(truncated + "...");
                }
                if (Math.abs(labelScale - 1.0f) > 0.01f) {
                    graphics.pose().pushPose();
                    graphics.pose().translate(wx, wy, 0.0f);
                    graphics.pose().scale(labelScale, labelScale, 1.0f);
                    int drawX = lw.centered() ? -this.font.width(comp) / 2 : 0;
                    graphics.drawString(this.font, comp, drawX, 0, lw.colorRgb(), lw.shadow());
                    graphics.pose().popPose();
                } else {
                    int drawX = lw.centered() ? wx - this.font.width(comp) / 2 : wx;
                    graphics.drawString(this.font, comp, drawX, wy, lw.colorRgb(), lw.shadow());
                }
            } else if (widget instanceof ItemIconWidget iw) {
                Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(iw.itemId()));
                if (item != null) {
                    float scale = iw.scale();
                    if (Math.abs(scale - 1.0f) > 0.01f) {
                        graphics.pose().pushPose();
                        graphics.pose().translate(wx, wy, 0);
                        graphics.pose().scale(scale, scale, 1.0f);
                        graphics.renderItem(new ItemStack(item), 0, 0);
                        graphics.pose().popPose();
                    } else {
                        graphics.renderItem(new ItemStack(item), wx, wy);
                    }
                }
                int boxSize = Math.max(16, Math.round(16 * iw.scale()));
                if (iw.tooltip() != null && mouseX >= wx && mouseX <= wx + boxSize && mouseY >= wy && mouseY <= wy + boxSize) {
                    hoveredTooltip = iw.tooltip();
                }
            }
        }

        if (current.showPlayerInventory() && has3DSlots) {
            int customInvX = lastSyncData.getInt("revel_player_inv_x", -1);
            int customInvY = lastSyncData.getInt("revel_player_inv_y", -1);
            int customHotbarY = lastSyncData.getInt("revel_hotbar_y", -1);
            int invX = customInvX >= 0 ? customInvX : Math.max(8, (this.imageWidth - 176) / 2 + 8);
            int invY = customInvY >= 0 ? customInvY : this.imageHeight - 82;
            int hotbarY = customHotbarY >= 0 ? customHotbarY : this.imageHeight - 24;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 9; col++) {
                    draw3DSlot(graphics, left + invX + col * 18, top + invY + row * 18, dark3DSlots);
                }
            }
            for (int col = 0; col < 9; col++) {
                draw3DSlot(graphics, left + invX + col * 18, top + hotbarY, dark3DSlots);
            }
        }
    }

    private LivingEntity findClientLivingEntity(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        if (menu.targetEntity() instanceof LivingEntity le && uuid.equals(le.getUUID())) {
            return le;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof LivingEntity le && uuid.equals(le.getUUID())) {
                    return le;
                }
            }
        }
        return null;
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        boolean hasTitle = current.titleKey() != null && !current.titleKey().isEmpty();
        boolean hidePlayerInv = lastSyncData != null && lastSyncData.getBoolean("revel_hide_player_inv", false);
        int invLabelColor = lastSyncData != null ? lastSyncData.getInt("revel_inv_label_color", 0x404040) : 0x404040;
        if (current.showPlayerInventory() && !hidePlayerInv) {
            if (hasTitle) {
                Component titleComp = Component.translatable(current.titleKey());
                int titleX = (this.imageWidth - this.font.width(titleComp)) / 2;
                graphics.drawString(this.font, titleComp, titleX, this.titleLabelY, 0x404040, false);
            }
            graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, invLabelColor, false);
        } else if (hasTitle) {
            Component titleComp = Component.translatable(current.titleKey());
            graphics.drawString(this.font, titleComp, this.titleLabelX, this.titleLabelY, 0x404040, false);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.setFocused(null);
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (this.getFocused() instanceof EditBox box) {
            if (box.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean hasScrollbar() {
        if (lastSyncData == null) {
            return false;
        }
        return lastSyncData.getInt("revel_scrollbar_w", 0) > 0
                && lastSyncData.getInt("revel_scrollbar_h", 0) > 0;
    }

    private boolean isOverScrollbar(double mouseX, double mouseY) {
        int sbX = lastSyncData.getInt("revel_scrollbar_x", 0);
        int sbY = lastSyncData.getInt("revel_scrollbar_y", 0);
        int sbW = lastSyncData.getInt("revel_scrollbar_w", 0);
        int sbH = lastSyncData.getInt("revel_scrollbar_h", 0);
        if (sbW <= 0 || sbH <= 0) {
            return false;
        }
        return mouseX >= this.leftPos + sbX
                && mouseX <= this.leftPos + sbX + sbW
                && mouseY >= this.topPos + sbY
                && mouseY <= this.topPos + sbY + sbH;
    }

    private void updateScrollbarFromMouse(double mouseY) {
        int sbY = lastSyncData.getInt("revel_scrollbar_y", 0);
        int sbH = Math.max(1, lastSyncData.getInt("revel_scrollbar_h", 1));
        String action = lastSyncData.getString("revel_scrollbar_action", "scrollbar");
        double ratio = Math.max(0.0, Math.min(1.0, (mouseY - (this.topPos + sbY)) / (double) sbH));
        if (handler != null) {
            handler.onSliderChanged(world, apiPos, action, ratio);
        }
        sendAction("slider", action, null, false, ratio);
        this.current = rebuildSettings();
    }

    private Slot findSlotAt(double mouseX, double mouseY) {
        for (Slot slot : this.menu.slots) {
            if (this.isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
                return slot;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        lastShiftDragSlot = -1;
        if (button == 1 && primarySearchBox != null) {
            boolean insideSearch = mouseX >= primarySearchBox.getX()
                    && mouseX < primarySearchBox.getX() + primarySearchBox.getWidth()
                    && mouseY >= primarySearchBox.getY()
                    && mouseY < primarySearchBox.getY() + primarySearchBox.getHeight();
            if (insideSearch) {
                primarySearchBox.setValue("");
                primarySearchBox.setFocused(true);
                this.setFocused(primarySearchBox);
                return true;
            }
        }
        if (this.getFocused() instanceof EditBox box) {
            boolean insideBox = mouseX >= box.getX()
                    && mouseX < box.getX() + box.getWidth()
                    && mouseY >= box.getY()
                    && mouseY < box.getY() + box.getHeight();
            if (!insideBox) {
                box.setFocused(false);
                this.setFocused(null);
            }
        }
        if (button == 0 && hasScrollbar() && isOverScrollbar(mouseX, mouseY)) {
            draggingScrollbar = true;
            updateScrollbarFromMouse(mouseY);
            return true;
        }
        if (button == 0 && hasShiftDown()) {
            Slot s = findSlotAt(mouseX, mouseY);
            if (s != null) {
                long now = Util.getMillis();
                if (s.index == lastShiftClickSlot && (now - lastShiftClickMs) <= 300L) {
                    lastShiftClickSlot = -1;
                    lastShiftClickMs = 0L;
                    if (s.index < menu.machineSlotCount()) {
                        animatedSlotIndex = s.index;
                        slotAnimStartMs = now;
                        if (this.minecraft != null && this.minecraft.player != null) {
                            menu.takeAllFromMachineSlot(this.minecraft.player, s.index);
                        }
                        sendAction("take_all", String.valueOf(s.index), null, false, 0.0);
                        return true;
                    } else {
                        if (this.minecraft != null && this.minecraft.player != null) {
                            menu.depositAllMatchingFromPlayer(this.minecraft.player, s.index);
                        }
                        sendAction("deposit_all", String.valueOf(s.index), null, false, 0.0);
                        return true;
                    }
                }
                lastShiftClickSlot = s.index;
                lastShiftClickMs = now;
                lastShiftDragSlot = s.index;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScrollbar && button == 0) {
            updateScrollbarFromMouse(mouseY);
            return true;
        }
        if (button == 0 && hasShiftDown()) {
            Slot hovered = findSlotAt(mouseX, mouseY);
            if (hovered != null && hovered.index != lastShiftDragSlot && hovered.hasItem()) {
                lastShiftDragSlot = hovered.index;
                if (hovered.index < menu.machineSlotCount()) {
                    animatedSlotIndex = hovered.index;
                    slotAnimStartMs = Util.getMillis();
                    if (this.minecraft != null && this.minecraft.player != null) {
                        menu.quickMoveStack(this.minecraft.player, hovered.index);
                    }
                    sendAction("quick_take", String.valueOf(hovered.index), null, false, 0.0);
                    return true;
                }
                this.slotClicked(hovered, hovered.index, 0, ClickType.QUICK_MOVE);
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;
        lastShiftDragSlot = -1;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (handler != null && scrollY != 0.0) {
            handler.onMouseScroll(world, apiPos, scrollY);
            sendAction("scroll", "scroll", null, false, scrollY);
            this.current = rebuildSettings();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private boolean usesSlotBounce() {
        return lastSyncData != null && lastSyncData.getBoolean("revel_slot_bounce", false);
    }

    private String countFontTexture() {
        return lastSyncData != null ? lastSyncData.getString("revel_count_font_texture", "") : "";
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        if (usesSlotBounce() && slot != null && slot.index < menu.machineSlotCount()) {
            animatedSlotIndex = slot.index;
            slotAnimStartMs = Util.getMillis();
        }
        super.slotClicked(slot, slotId, mouseButton, type);
    }

    @Override
    protected void renderSlot(GuiGraphics graphics, Slot slot) {
        if (slot.isActive() && !slot.hasItem() && slot instanceof RevelContainerMenu.RevelMenuSlot rms && rms.emptySprite() != null) {
            ResourceId sp = rms.emptySprite();
            if (sp.path().startsWith("item/")) {
                var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(NeoForgeTypeConverters.toResourceLocation(sp));
                graphics.blit(slot.x, slot.y, 0, 16, 16, sprite);
            } else if ("minecraft".equals(sp.namespace()) && "container/slot/saddle".equals(sp.path())) {
                graphics.blitSprite(ResourceLocation.withDefaultNamespace("container/horse/saddle_slot"), slot.x - 1, slot.y - 1, 18, 18);
            } else if ("minecraft".equals(sp.namespace()) && "container/slot/horse_armor".equals(sp.path())) {
                graphics.blitSprite(ResourceLocation.withDefaultNamespace("container/horse/armor_slot"), slot.x - 1, slot.y - 1, 18, 18);
            } else {
                graphics.blitSprite(NeoForgeTypeConverters.toResourceLocation(sp), slot.x, slot.y, 16, 16);
            }
        }
        if (slot.index < menu.machineSlotCount() && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            int displayCount = clientGroupedCounts.getOrDefault(slot.index, stack.getCount());
            boolean hasGroupedOverride = displayCount > stack.getCount();
            boolean bounce = usesSlotBounce();
            String fontTex = countFontTexture();
            boolean hasBitmapFont = !fontTex.isEmpty();
            boolean compactCounts = lastSyncData != null && lastSyncData.getBoolean("revel_compact_slot_counts", false);
            boolean isOversized = displayCount > 64;
            if (!bounce && !hasBitmapFont && !compactCounts && !isOversized && !hasGroupedOverride) {
                super.renderSlot(graphics, slot);
                return;
            }
            float scale = 1.0f;
            if (bounce && slot.index == animatedSlotIndex) {
                long elapsed = Util.getMillis() - slotAnimStartMs;
                if (elapsed < 180L) {
                    float t = elapsed / 180.0f;
                    if (t < 0.45f) {
                        scale = 1.0f + 0.24f * (t / 0.45f);
                    } else if (t < 0.80f) {
                        scale = 1.24f - 0.34f * ((t - 0.45f) / 0.35f);
                    } else {
                        scale = 0.90f + 0.10f * ((t - 0.80f) / 0.20f);
                    }
                } else {
                    animatedSlotIndex = -1;
                }
            }
            graphics.pose().pushPose();
            if (Math.abs(scale - 1.0f) > 0.005f) {
                graphics.pose().translate(slot.x + 8.0f, slot.y + 8.0f, 0.0f);
                graphics.pose().scale(scale, scale, 1.0f);
                graphics.pose().translate(-8.0f, -8.0f, 0.0f);
                graphics.renderItem(stack, 0, 0);
            } else {
                graphics.renderItem(stack, slot.x, slot.y);
            }
            graphics.pose().popPose();
            if (hasBitmapFont) {
                graphics.renderItemDecorations(this.font, stack.copyWithCount(1), slot.x, slot.y, "");
                if (displayCount > 1) {
                    drawBitmapItemCount(graphics, fontTex, formatCompactCount(displayCount), slot.x, slot.y);
                }
            } else if (compactCounts) {
                if (displayCount > 1) {
                    String countText = formatCompactCountLower(displayCount);
                    int visibleChars = countText.replace(".", "").length();
                    float textScale = visibleChars >= 4 ? 0.65f : 0.8f;
                    graphics.pose().pushPose();
                    graphics.pose().translate(0.0f, 0.0f, 200.0f);
                    graphics.pose().scale(textScale, textScale, 1.0f);
                    float tx = (slot.x + 16) / textScale - this.font.width(countText);
                    float ty = (slot.y + 16) / textScale - 8;
                    graphics.drawString(this.font, countText, (int) tx, (int) ty, 0xFFFFFF, true);
                    graphics.pose().popPose();
                }
                graphics.renderItemDecorations(this.font, stack.copyWithCount(1), slot.x, slot.y, "");
            } else if (isOversized || hasGroupedOverride) {
                graphics.renderItemDecorations(this.font, stack.copyWithCount(1), slot.x, slot.y, formatCompactCount(displayCount));
            } else {
                graphics.renderItemDecorations(this.font, stack, slot.x, slot.y);
            }
        } else {
            super.renderSlot(graphics, slot);
        }
    }

    private static String formatCompactCountLower(int count) {
        if (count >= 1_000_000) {
            double v = count / 1_000_000.0;
            if (count >= 10_000_000) return String.format("%.0fM", v);
            return v % 1 == 0 ? String.format("%.0fM", v) : String.format("%.1fM", v);
        }
        if (count >= 1_000) {
            double v = count / 1_000.0;
            if (count >= 10_000) return String.format("%.0fk", v);
            return v % 1 == 0 ? String.format("%.0fk", v) : String.format("%.1fk", v);
        }
        return String.valueOf(count);
    }

    private static String formatCompactCount(int count) {
        if (count >= 1_000_000) {
            double v = count / 1_000_000.0;
            return v >= 10.0 || v == Math.floor(v) ? String.format("%.0fM", v) : String.format("%.1fM", v);
        }
        if (count >= 1_000) {
            double v = count / 1_000.0;
            return v >= 10.0 || v == Math.floor(v) ? String.format("%.0fK", v) : String.format("%.1fK", v);
        }
        return String.valueOf(count);
    }

    private int bitmapGlyphU(char ch) {
        if (ch >= '0' && ch <= '9') {
            int baseU = lastSyncData.getInt("revel_count_font_u", 48);
            int step = lastSyncData.getInt("revel_count_font_step", 6);
            return baseU + (ch - '0') * step;
        }
        return switch (ch) {
            case '.' -> lastSyncData.getInt("revel_count_font_dot_u", -1);
            case 'K' -> lastSyncData.getInt("revel_count_font_k_u", -1);
            case 'M' -> lastSyncData.getInt("revel_count_font_m_u", -1);
            case 'B' -> lastSyncData.getInt("revel_count_font_b_u", -1);
            default -> -1;
        };
    }

    private static int bitmapGlyphWidth(char ch) {
        return switch (ch) {
            case '.' -> 3;
            case 'M' -> 7;
            default -> 5;
        };
    }

    private void drawBitmapItemCount(GuiGraphics graphics, String textureStr, String text, int slotX, int slotY) {
        ResourceLocation tex = ResourceLocation.tryParse(textureStr);
        if (tex == null) {
            return;
        }
        int v = lastSyncData.getInt("revel_count_font_v", 177);
        int h = lastSyncData.getInt("revel_count_font_h", 7);
        int texW = lastSyncData.getInt("revel_count_font_tex_w", 256);
        int texH = lastSyncData.getInt("revel_count_font_tex_h", 256);
        int totalWidth = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (bitmapGlyphU(ch) < 0) continue;
            totalWidth += (i == 0 ? bitmapGlyphWidth(ch) : bitmapGlyphWidth(ch) - 1);
        }
        int drawX = slotX + 17 - totalWidth;
        int drawY = slotY + 10;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, 200.0f);
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int u = bitmapGlyphU(ch);
            if (u < 0) continue;
            int w = bitmapGlyphWidth(ch);
            graphics.blit(tex, drawX, drawY, u, v, w, h, texW, texH);
            drawX += w - 1;
        }
        graphics.pose().popPose();
    }

    private static List<Component> parseFormattedTooltip(String rawTooltip) {
        String[] rawLines = rawTooltip.split("\\n", -1);
        List<Component> lines = new ArrayList<>(rawLines.length);
        for (int i = 0; i < rawLines.length; i++) {
            String raw = rawLines[i];
            if (raw.isEmpty()) {
                lines.add(Component.empty());
                continue;
            }
            ChatFormatting color = (i == 0) ? ChatFormatting.WHITE : ChatFormatting.GRAY;
            Integer hexColor = null;
            boolean underline = false;
            while (true) {
                if (raw.startsWith("white:")) {
                    color = ChatFormatting.WHITE;
                    raw = raw.substring(6);
                } else if (raw.startsWith("gray:")) {
                    color = ChatFormatting.GRAY;
                    raw = raw.substring(5);
                } else if (raw.startsWith("dark_gray:")) {
                    color = ChatFormatting.DARK_GRAY;
                    raw = raw.substring(10);
                } else if (raw.startsWith("red:")) {
                    color = ChatFormatting.RED;
                    raw = raw.substring(4);
                } else if (raw.startsWith("gold:")) {
                    color = ChatFormatting.GOLD;
                    raw = raw.substring(5);
                } else if (raw.startsWith("green:")) {
                    color = ChatFormatting.GREEN;
                    raw = raw.substring(6);
                } else if (raw.startsWith("underline:")) {
                    underline = true;
                    raw = raw.substring(10);
                } else if (raw.length() >= 8 && raw.charAt(0) == '#' && raw.charAt(7) == ':') {
                    try {
                        hexColor = Integer.parseInt(raw.substring(1, 7), 16);
                    } catch (NumberFormatException ignored) {
                    }
                    raw = raw.substring(8);
                } else {
                    break;
                }
            }
            boolean isKey = raw.startsWith("key:");
            Component comp = isKey ? Component.translatable(raw.substring(4)) : Component.literal(raw);
            net.minecraft.network.chat.MutableComponent styled = comp.copy();
            if (hexColor != null) {
                final int rgb = hexColor;
                styled = styled.withStyle(s -> s.withColor(rgb));
            } else {
                styled = styled.withStyle(color);
            }
            if (underline) {
                styled = styled.withStyle(ChatFormatting.UNDERLINE);
            }
            lines.add(styled);
        }
        return lines;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateClientGrouping();
        hoveredTooltipLines = null;
        super.render(graphics, mouseX, mouseY, partialTick);

        if (this.hoveredSlot == null) {
            for (UiWidget widget : current.widgets()) {
                if (widget instanceof ButtonWidget bw && !bw.tooltip().isEmpty()) {
                    int wx = this.leftPos + bw.x();
                    int wy = this.topPos + bw.y();
                    if (mouseX >= wx && mouseX < wx + bw.width() && mouseY >= wy && mouseY < wy + bw.height()) {
                        hoveredTooltipLines = parseFormattedTooltip(bw.tooltip());
                        break;
                    }
                }
            }
        }

        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot == null) {
            if (hoveredTooltipLines != null && !hoveredTooltipLines.isEmpty()) {
                graphics.renderTooltip(this.font, hoveredTooltipLines, Optional.empty(), mouseX, mouseY);
            } else if (hoveredTooltip != null) {
                graphics.renderTooltip(this.font, parseFormattedTooltip(hoveredTooltip), Optional.empty(), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
