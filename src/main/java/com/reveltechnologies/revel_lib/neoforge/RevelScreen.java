package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.blaze3d.systems.RenderSystem;
import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.ui.ButtonWidget;
import com.reveltechnologies.revel_lib.api.ui.FluidTankWidget;
import com.reveltechnologies.revel_lib.api.ui.ItemIconWidget;
import com.reveltechnologies.revel_lib.api.ui.LabelWidget;
import com.reveltechnologies.revel_lib.api.ui.PanelWidget;
import com.reveltechnologies.revel_lib.api.ui.ProgressBarWidget;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.ui.SliderWidget;
import com.reveltechnologies.revel_lib.api.ui.SlotWidget;
import com.reveltechnologies.revel_lib.api.ui.TextFieldWidget;
import com.reveltechnologies.revel_lib.api.ui.TextureWidget;
import com.reveltechnologies.revel_lib.api.ui.ToggleWidget;
import com.reveltechnologies.revel_lib.api.ui.UiWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public class RevelScreen extends Screen {
    private final ScreenHandler handler;
    private final NeoForgeWorldAccess world;
    private final BlockPos pos;
    private ScreenSettings current;
    private int tickCounter;
    private String hoveredTooltip;
    private final Map<String, String> textCache = new HashMap<>();

    public RevelScreen(ScreenHandler handler, Level level, net.minecraft.core.BlockPos mcPos) {
        super(Component.empty());
        this.handler = handler;
        this.world = new NeoForgeWorldAccess(level);
        this.pos = NeoForgeTypeConverters.fromBlockPos(mcPos);
        this.current = rebuildSettings();
    }

    private ScreenSettings rebuildSettings() {
        DataTag data = new DataTag();
        handler.writeSyncData(world, pos, data);
        return handler.buildScreen(world, pos, data);
    }

    @Override
    protected void init() {
        super.init();
        rebuildInteractiveWidgets();
    }

    private void rebuildInteractiveWidgets() {
        this.clearWidgets();
        int left = (this.width - current.width()) / 2;
        int top = (this.height - current.height()) / 2;
        for (UiWidget widget : current.widgets()) {
            if (widget instanceof ButtonWidget bw) {
                Button btn = Button.builder(Component.literal(bw.label()), b -> {
                    handler.onButtonClick(world, pos, bw.actionId());
                    this.current = rebuildSettings();
                    rebuildInteractiveWidgets();
                }).bounds(left + bw.x(), top + bw.y(), bw.width(), bw.height()).build();
                btn.active = bw.enabled();
                this.addRenderableWidget(btn);
            } else if (widget instanceof ToggleWidget tw) {
                String label = tw.label() + ": " + (tw.checked() ? "ON" : "OFF");
                Button btn = Button.builder(Component.literal(label), b -> {
                    handler.onToggleChanged(world, pos, tw.actionId(), !tw.checked());
                    this.current = rebuildSettings();
                    rebuildInteractiveWidgets();
                }).bounds(left + tw.x(), top + tw.y(), tw.width(), tw.height()).build();
                this.addRenderableWidget(btn);
            } else if (widget instanceof TextFieldWidget tf) {
                EditBox box = new EditBox(this.font, left + tf.x(), top + tf.y(), tf.width(), tf.height(), Component.literal(tf.placeholder()));
                box.setMaxLength(tf.maxLength());
                box.setValue(textCache.getOrDefault(tf.id(), tf.value()));
                box.setResponder(val -> {
                    textCache.put(tf.id(), val);
                    handler.onTextChanged(world, pos, tf.actionId(), val);
                });
                this.addRenderableWidget(box);
            } else if (widget instanceof SliderWidget sw) {
                Button btn = Button.builder(Component.literal(sw.label()), b -> {
                    double next = sw.value() + (sw.max() - sw.min()) * 0.1;
                    if (next > sw.max()) {
                        next = sw.min();
                    }
                    handler.onSliderChanged(world, pos, sw.actionId(), next);
                    this.current = rebuildSettings();
                    rebuildInteractiveWidgets();
                }).bounds(left + sw.x(), top + sw.y(), sw.width(), sw.height()).build();
                this.addRenderableWidget(btn);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        tickCounter++;
        if (tickCounter >= current.syncIntervalTicks()) {
            tickCounter = 0;
            this.current = rebuildSettings();
            if (this.getFocused() == null || !(this.getFocused() instanceof EditBox)) {
                rebuildInteractiveWidgets();
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - current.width()) / 2;
        int top = (this.height - current.height()) / 2;

        boolean customBg = false;
        for (UiWidget widget : current.widgets()) {
            if (widget instanceof TextureWidget tw && tw.id().startsWith("bg")) {
                customBg = true;
                break;
            }
        }

        if (current.backgroundTexture() != null) {
            graphics.blit(
                    NeoForgeTypeConverters.toResourceLocation(current.backgroundTexture()),
                    left, top, 0, 0, current.width(), current.height()
            );
        } else if (!customBg) {
            graphics.fill(left, top, left + current.width(), top + current.height(), 0xFFC6C6C6);
            graphics.fill(left + 2, top + 2, left + current.width() - 2, top + current.height() - 2, 0xFF8B8B8B);
        }

        if (current.titleKey() != null && !current.titleKey().isEmpty()) {
            graphics.drawString(this.font, Component.translatable(current.titleKey()), left + 8, top + 6, 0x404040, false);
        }

        hoveredTooltip = null;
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
                graphics.fill(wx, wy, wx + pw.width(), wy + pw.height(), 0xFF000000 | pw.borderColorRgb());
                graphics.fill(wx + 1, wy + 1, wx + pw.width() - 1, wy + pw.height() - 1, 0xFF000000 | pw.backgroundColorRgb());
            } else if (widget instanceof ProgressBarWidget pb) {
                graphics.fill(wx, wy, wx + pb.width(), wy + pb.height(), 0xFF000000 | pb.backgroundColorRgb());
                if (pb.vertical()) {
                    int fillH = Math.round(pb.height() * pb.progress());
                    graphics.fill(wx, wy + pb.height() - fillH, wx + pb.width(), wy + pb.height(), 0xFF000000 | pb.fillColorRgb());
                } else {
                    int fillW = Math.round(pb.width() * pb.progress());
                    graphics.fill(wx, wy, wx + fillW, wy + pb.height(), 0xFF000000 | pb.fillColorRgb());
                }
                if (pb.tooltip() != null && mouseX >= wx && mouseX <= wx + pb.width() && mouseY >= wy && mouseY <= wy + pb.height()) {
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
            } else if (widget instanceof SlotWidget) {
                graphics.fill(wx - 1, wy - 1, wx + 17, wy + 17, 0xFF373737);
                graphics.fill(wx, wy, wx + 16, wy + 16, 0xFF8B8B8B);
            } else if (widget instanceof LabelWidget lw) {
                if (lw.text().startsWith("key:")) {
                    Component comp = Component.translatable(lw.text().substring(4));
                    int drawX = lw.centered() ? wx - this.font.width(comp) / 2 : wx;
                    graphics.drawString(this.font, comp, drawX, wy, lw.colorRgb(), lw.shadow());
                } else {
                    int drawX = lw.centered() ? wx - this.font.width(lw.text()) / 2 : wx;
                    graphics.drawString(this.font, lw.text(), drawX, wy, lw.colorRgb(), lw.shadow());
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
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        if (hoveredTooltip != null) {
            graphics.renderTooltip(this.font, Component.literal(hoveredTooltip), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
