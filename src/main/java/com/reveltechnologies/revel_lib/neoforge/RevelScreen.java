package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.ui.ButtonWidget;
import com.reveltechnologies.revel_lib.api.ui.ItemIconWidget;
import com.reveltechnologies.revel_lib.api.ui.LabelWidget;
import com.reveltechnologies.revel_lib.api.ui.PanelWidget;
import com.reveltechnologies.revel_lib.api.ui.ProgressBarWidget;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import com.reveltechnologies.revel_lib.api.ui.UiWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RevelScreen extends Screen {
    private final ScreenHandler handler;
    private final NeoForgeWorldAccess world;
    private final BlockPos pos;
    private ScreenSettings current;
    private int tickCounter;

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
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearWidgets();
        int left = (this.width - current.width()) / 2;
        int top = (this.height - current.height()) / 2;
        for (UiWidget widget : current.widgets()) {
            if (widget instanceof ButtonWidget bw) {
                Button btn = Button.builder(Component.literal(bw.label()), b -> {
                    handler.onButtonClick(world, pos, bw.actionId());
                    this.current = rebuildSettings();
                    rebuildButtons();
                }).bounds(left + bw.x(), top + bw.y(), bw.width(), bw.height()).build();
                btn.active = bw.enabled();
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
            rebuildButtons();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - current.width()) / 2;
        int top = (this.height - current.height()) / 2;

        if (current.backgroundTexture() != null) {
            graphics.blit(
                    NeoForgeTypeConverters.toResourceLocation(current.backgroundTexture()),
                    left, top, 0, 0, current.width(), current.height()
            );
        } else {
            graphics.fill(left, top, left + current.width(), top + current.height(), 0xFFC6C6C6);
            graphics.fill(left + 2, top + 2, left + current.width() - 2, top + current.height() - 2, 0xFF8B8B8B);
        }

        graphics.drawString(this.font, Component.translatable(current.titleKey()), left + 8, top + 6, 0x404040, false);

        String hoveredTooltip = null;
        for (UiWidget widget : current.widgets()) {
            int wx = left + widget.x();
            int wy = top + widget.y();
            if (widget instanceof PanelWidget pw) {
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
            } else if (widget instanceof LabelWidget lw) {
                int drawX = lw.centered() ? wx - this.font.width(lw.text()) / 2 : wx;
                graphics.drawString(this.font, lw.text(), drawX, wy, lw.colorRgb(), lw.shadow());
            } else if (widget instanceof ItemIconWidget iw) {
                Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(iw.itemId()));
                if (item != null) {
                    graphics.renderItem(new ItemStack(item), wx, wy);
                }
                if (iw.tooltip() != null && mouseX >= wx && mouseX <= wx + 16 && mouseY >= wy && mouseY <= wy + 16) {
                    hoveredTooltip = iw.tooltip();
                }
            }
        }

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
