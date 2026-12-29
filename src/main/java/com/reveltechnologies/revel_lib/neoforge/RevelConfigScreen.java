package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.config.ConfigSide;
import com.reveltechnologies.revel_lib.api.config.ConfigSpec;
import com.reveltechnologies.revel_lib.api.config.ConfigValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Native Minecraft config screen automatically registered in NeoForge's Mods menu
 * for every mod that registers a Revel Lib {@link ConfigSpec}.
 * Categorizes options by {@link ConfigSide} (Client / Common / Server), scrolls cleanly
 * inside a clipped viewport, and prevents Server configs from being opened on the main
 * menu or in multiplayer.
 */
public class RevelConfigScreen extends Screen {
    private record RowLabel(String text, int x, int baseY, int maxWidth, Tooltip tooltip) {}

    private final Screen parent;
    private final String modId;
    private final String displayName;
    private final ConfigSide selectedSide;
    private final String selectedSection;
    private final List<ConfigSpec> visibleSpecs = new ArrayList<>();
    private final List<ConfigSpec.Entry> activeEntries = new ArrayList<>();
    private final Map<ConfigSpec.Entry, EditBox> textInputs = new LinkedHashMap<>();

    private final List<AbstractWidget> scrollWidgets = new ArrayList<>();
    private final List<Integer> scrollBaseYs = new ArrayList<>();
    private final List<RowLabel> rowLabels = new ArrayList<>();
    private final List<AbstractWidget> footerWidgets = new ArrayList<>();

    private int listTop = 36;
    private int listBottom = 180;
    private int contentHeight = 0;
    private int scrollbarX = 0;
    private double scrollOffset = 0.0;
    private boolean draggingScrollbar = false;
    private double dragStartMouseY = 0.0;
    private double dragStartScroll = 0.0;

    public RevelConfigScreen(Screen parent, String modId, String displayName) {
        this(parent, modId, displayName, null, null);
    }

    public RevelConfigScreen(Screen parent, String modId, String displayName, ConfigSide selectedSide) {
        this(parent, modId, displayName, selectedSide, null);
    }

    public RevelConfigScreen(Screen parent, String modId, String displayName, ConfigSide selectedSide, String selectedSection) {
        super(Component.literal(buildTitle(displayName, selectedSide, selectedSection)));
        this.parent = parent;
        this.modId = modId;
        this.displayName = displayName;
        this.selectedSide = selectedSide;
        this.selectedSection = selectedSection;
    }

    private static String buildTitle(String displayName, ConfigSide selectedSide, String selectedSection) {
        if (selectedSide == null) {
            return displayName + " Config";
        }
        if (selectedSection != null && !selectedSection.isEmpty()) {
            return displayName + " - " + prettyLabel(selectedSection);
        }
        return displayName + " - " + sideLabel(selectedSide) + " Config";
    }

    private static String sideLabel(ConfigSide side) {
        return switch (side) {
            case CLIENT -> "Client";
            case COMMON -> "Common";
            case SERVER -> "Server";
        };
    }

    private Set<ConfigSide> getRegisteredSides() {
        Set<ConfigSide> sides = EnumSet.noneOf(ConfigSide.class);
        for (ConfigSpec spec : NeoForgeConfigService.getSpecs(modId)) {
            sides.add(spec.side());
        }
        return sides;
    }

    private boolean isInWorld() {
        return this.minecraft != null && this.minecraft.level != null;
    }

    private boolean isSingleplayerWorld() {
        return isInWorld() && this.minecraft.hasSingleplayerServer();
    }

    private boolean canEditSide(ConfigSide side) {
        return switch (side) {
            case CLIENT -> true;
            case COMMON -> !isInWorld() || isSingleplayerWorld();
            case SERVER -> isSingleplayerWorld();
        };
    }

    private String disabledReason(ConfigSide side) {
        return switch (side) {
            case CLIENT -> null;
            case COMMON -> (isInWorld() && !isSingleplayerWorld())
                    ? "Common config cannot be edited on a multiplayer server."
                    : null;
            case SERVER -> {
                if (!isInWorld()) {
                    yield "Server config can only be edited while in a singleplayer world.";
                }
                if (!isSingleplayerWorld()) {
                    yield "Server config cannot be edited on a multiplayer server.";
                }
                yield null;
            }
        };
    }

    private int viewportHeight() {
        return Math.max(0, this.listBottom - this.listTop);
    }

    private int maxScroll() {
        return Math.max(0, this.contentHeight - viewportHeight());
    }

    private void clampScroll() {
        this.scrollOffset = Math.max(0.0, Math.min(this.scrollOffset, maxScroll()));
    }

    private void syncScrollWidgetPositions() {
        int offset = (int) Math.round(this.scrollOffset);
        for (int i = 0; i < this.scrollWidgets.size(); i++) {
            this.scrollWidgets.get(i).setY(this.scrollBaseYs.get(i) - offset);
        }
    }

    private void addScrollWidget(AbstractWidget widget, int baseY) {
        this.addWidget(widget);
        this.scrollWidgets.add(widget);
        this.scrollBaseYs.add(baseY);
    }

    private void addFooterWidget(AbstractWidget widget) {
        this.addRenderableWidget(widget);
        this.footerWidgets.add(widget);
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();
        this.visibleSpecs.clear();
        this.textInputs.clear();
        this.scrollWidgets.clear();
        this.scrollBaseYs.clear();
        this.rowLabels.clear();
        this.footerWidgets.clear();
        this.draggingScrollbar = false;

        int centerX = this.width / 2;
        int footerY = this.height - 28;
        this.listTop = 36;
        this.listBottom = Math.max(this.listTop + 20, footerY - 8);
        this.contentHeight = 0;

        // If no side is selected yet, show category picker (unless only one editable side exists)
        if (this.selectedSide == null) {
            Set<ConfigSide> sides = getRegisteredSides();
            if (sides.size() == 1) {
                ConfigSide onlySide = sides.iterator().next();
                if (canEditSide(onlySide)) {
                    initSideEditor(onlySide, centerX, footerY);
                    return;
                }
            }
            int y = this.height / 2 - (sides.size() * 26) / 2;
            for (ConfigSide side : List.of(ConfigSide.CLIENT, ConfigSide.COMMON, ConfigSide.SERVER)) {
                if (!sides.contains(side)) {
                    continue;
                }
                boolean allowed = canEditSide(side);
                String reason = disabledReason(side);
                Button btn = Button.builder(
                        Component.literal(sideLabel(side) + " Config"),
                        b -> {
                            if (this.minecraft != null) {
                                this.minecraft.setScreen(new RevelConfigScreen(this, modId, displayName, side));
                            }
                        }
                ).bounds(centerX - 100, y, 200, 20).build();
                btn.active = allowed;
                if (reason != null) {
                    btn.setTooltip(Tooltip.create(Component.literal(reason)));
                }
                this.addFooterWidget(btn);
                y += 26;
            }
            this.addFooterWidget(Button.builder(Component.literal("Done"), btn -> this.onClose())
                    .bounds(centerX - 100, footerY, 200, 20).build());
            return;
        }

        // Guard against editing a restricted side if somehow opened directly
        if (!canEditSide(this.selectedSide)) {
            this.addFooterWidget(Button.builder(Component.literal("Back"), btn -> this.onClose())
                    .bounds(centerX - 100, footerY, 200, 20).build());
            return;
        }

        initSideEditor(this.selectedSide, centerX, footerY);
    }

    private void initSideEditor(ConfigSide side, int centerX, int footerY) {
        this.activeEntries.clear();
        for (ConfigSpec spec : NeoForgeConfigService.getSpecs(modId)) {
            if (spec.side() == side) {
                this.visibleSpecs.add(spec);
            }
        }

        List<ConfigSpec.Entry> allEntries = new ArrayList<>();
        List<String> sectionOrder = new ArrayList<>();
        boolean hasTopLevel = false;
        boolean hasSectioned = false;
        for (ConfigSpec spec : visibleSpecs) {
            for (ConfigSpec.Entry entry : spec.entries()) {
                allEntries.add(entry);
                String path = entry.value().path();
                int dot = path.indexOf('.');
                if (dot > 0) {
                    hasSectioned = true;
                    String section = path.substring(0, dot);
                    if (!sectionOrder.contains(section)) {
                        sectionOrder.add(section);
                    }
                } else {
                    hasTopLevel = true;
                }
            }
        }

        boolean showSectionButtons = this.selectedSection == null
                && ((hasTopLevel && hasSectioned) || sectionOrder.size() >= 2);

        int rowWidth = Math.min(280, Math.max(200, this.width - 48));
        int rowLeft = centerX - rowWidth / 2;
        this.scrollbarX = centerX + rowWidth / 2 + 6;
        int y = this.listTop + 4;

        for (ConfigSpec.Entry entry : allEntries) {
            ConfigValue<?> val = entry.value();
            String path = val.path();
            int dot = path.indexOf('.');
            if (this.selectedSection != null) {
                if (!path.startsWith(this.selectedSection + ".")) {
                    continue;
                }
            } else if (showSectionButtons && dot > 0) {
                continue;
            }
            this.activeEntries.add(entry);

            if (!isConditionMet(val.comment(), allEntries)) {
                continue;
            }

            Object current = val.get();
            String label = null;
            for (ConfigSpec spec : visibleSpecs) {
                String custom = spec.entryLabel(path);
                if (custom != null && !custom.isBlank()) {
                    label = custom;
                    break;
                }
            }
            if (label == null) {
                label = prettyLabel(path);
            }
            String cleanedComment = stripConditionPrefix(val.comment());
            Tooltip tooltip = (cleanedComment != null && !cleanedComment.isBlank())
                    ? Tooltip.create(Component.literal(cleanedComment))
                    : null;

            if (current instanceof Boolean b) {
                Button btn = Button.builder(
                        Component.literal(label + ": " + (b ? "ON" : "OFF")),
                        button -> {
                            @SuppressWarnings("unchecked")
                            ConfigValue<Boolean> boolVal = (ConfigValue<Boolean>) val;
                            boolVal.set(!boolVal.get());
                            applyTextInputsAndSave();
                            this.init(this.minecraft, this.width, this.height);
                        }
                ).bounds(rowLeft, y, rowWidth, 20).build();
                if (tooltip != null) {
                    btn.setTooltip(tooltip);
                }
                this.addScrollWidget(btn, y);
            } else if (current instanceof Enum<?> enumVal) {
                Button btn = Button.builder(
                        Component.literal(label + ": " + prettyEnum(enumVal.name())),
                        button -> {
                            Enum<?> next = nextEnum(val.get());
                            setEnumValue(val, next);
                            applyTextInputsAndSave();
                            this.init(this.minecraft, this.width, this.height);
                        }
                ).bounds(rowLeft, y, rowWidth, 20).build();
                if (tooltip != null) {
                    btn.setTooltip(tooltip);
                }
                this.addScrollWidget(btn, y);
            } else {
                int boxWidth = Math.min(100, rowWidth / 3);
                int boxX = rowLeft + rowWidth - boxWidth;
                EditBox box = new EditBox(this.font, boxX, y, boxWidth, 20, Component.literal(label));
                box.setMaxLength(512);
                if (current instanceof List<?> list) {
                    List<String> parts = new ArrayList<>();
                    for (Object item : list) {
                        parts.add(String.valueOf(item));
                    }
                    box.setValue(String.join(", ", parts));
                } else {
                    box.setValue(String.valueOf(current));
                }
                if (tooltip != null) {
                    box.setTooltip(tooltip);
                }
                this.addScrollWidget(box, y);
                this.rowLabels.add(new RowLabel(label, rowLeft, y, rowWidth - boxWidth - 8, tooltip));
                textInputs.put(entry, box);
            }
            y += 24;
        }

        if (showSectionButtons) {
            for (String section : sectionOrder) {
                String sectionDisplay = null;
                String sectionComment = null;
                for (ConfigSpec spec : visibleSpecs) {
                    if (sectionDisplay == null) {
                        String customLabel = spec.sectionLabel(section);
                        if (customLabel != null && !customLabel.isBlank()) {
                            sectionDisplay = customLabel;
                        }
                    }
                    if (sectionComment == null) {
                        String customComment = spec.sectionComment(section);
                        if (customComment != null && !customComment.isBlank()) {
                            sectionComment = customComment;
                        }
                    }
                }
                if (sectionDisplay == null) {
                    sectionDisplay = prettyLabel(section);
                }
                Button btn = Button.builder(
                        Component.literal(sectionDisplay + "..."),
                        b -> {
                            applyTextInputsAndSave();
                            if (this.minecraft != null) {
                                this.minecraft.setScreen(new RevelConfigScreen(this, modId, displayName, side, section));
                            }
                        }
                ).bounds(rowLeft, y, rowWidth, 20).build();
                if (sectionComment != null) {
                    btn.setTooltip(Tooltip.create(Component.literal(sectionComment)));
                }
                this.addScrollWidget(btn, y);
                y += 24;
            }
        }

        this.contentHeight = Math.max(0, y - this.listTop);
        clampScroll();
        syncScrollWidgetPositions();

        this.addFooterWidget(Button.builder(Component.literal("Reset Defaults"), btn -> {
            List<ConfigSpec.Entry> toReset = this.selectedSection != null ? this.activeEntries : allEntries;
            for (ConfigSpec.Entry entry : toReset) {
                entry.value().reset();
            }
            for (ConfigSpec spec : visibleSpecs) {
                NeoForgeConfigService.save(modId, spec);
            }
            this.init(this.minecraft, this.width, this.height);
        }).bounds(centerX - 104, footerY, 100, 20).build());

        this.addFooterWidget(Button.builder(Component.literal("Done"), btn -> {
            applyTextInputsAndSave();
            this.onClose();
        }).bounds(centerX + 4, footerY, 100, 20).build());
    }

    private static boolean isConditionMet(String comment, List<ConfigSpec.Entry> allEntries) {
        if (comment == null || !comment.startsWith("[when:")) {
            return true;
        }
        int end = comment.indexOf(']');
        if (end < 0) {
            return true;
        }
        String expr = comment.substring(6, end).trim();
        int eq = expr.indexOf('=');
        if (eq <= 0 || eq >= expr.length() - 1) {
            return true;
        }
        String targetKey = expr.substring(0, eq).trim();
        String expectedVal = expr.substring(eq + 1).trim();
        for (ConfigSpec.Entry candidate : allEntries) {
            String p = candidate.value().path();
            String last = p.contains(".") ? p.substring(p.lastIndexOf('.') + 1) : p;
            if (p.equals(targetKey) || last.equals(targetKey)) {
                Object val = candidate.value().get();
                String actual = (val instanceof Enum<?> e) ? e.name() : String.valueOf(val);
                return actual.equalsIgnoreCase(expectedVal);
            }
        }
        return true;
    }

    private static String stripConditionPrefix(String comment) {
        if (comment == null || !comment.startsWith("[when:")) {
            return comment;
        }
        int end = comment.indexOf(']');
        if (end < 0) {
            return comment;
        }
        return comment.substring(end + 1).trim();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void applyTextInputsAndSave() {
        for (Map.Entry<ConfigSpec.Entry, EditBox> mapEntry : textInputs.entrySet()) {
            ConfigSpec.Entry entry = mapEntry.getKey();
            ConfigValue value = entry.value();
            String raw = mapEntry.getValue().getValue();
            Object def = value.defaultValue();
            try {
                if (def instanceof Integer) {
                    int parsed = Integer.parseInt(raw.trim());
                    if (entry.range() != null) {
                        parsed = Math.max(((Number) entry.range().min()).intValue(),
                                Math.min(((Number) entry.range().max()).intValue(), parsed));
                    }
                    value.set(parsed);
                } else if (def instanceof Long) {
                    long parsed = Long.parseLong(raw.trim());
                    if (entry.range() != null) {
                        parsed = Math.max(((Number) entry.range().min()).longValue(),
                                Math.min(((Number) entry.range().max()).longValue(), parsed));
                    }
                    value.set(parsed);
                } else if (def instanceof Double) {
                    double parsed = Double.parseDouble(raw.trim());
                    if (entry.range() != null) {
                        parsed = Math.max(((Number) entry.range().min()).doubleValue(),
                                Math.min(((Number) entry.range().max()).doubleValue(), parsed));
                    }
                    value.set(parsed);
                } else if (def instanceof List<?>) {
                    List<String> parsed = new ArrayList<>();
                    if (!raw.isBlank()) {
                        for (String part : raw.split(",")) {
                            String trimmed = part.trim();
                            if (!trimmed.isEmpty()) {
                                parsed.add(trimmed);
                            }
                        }
                    }
                    value.set(parsed);
                } else if (def instanceof String) {
                    value.set(raw);
                }
            } catch (Exception ignored) {
            }
        }
        for (ConfigSpec spec : visibleSpecs) {
            NeoForgeConfigService.save(modId, spec);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setEnumValue(ConfigValue value, Enum<?> next) {
        value.set(next);
    }

    private static Enum<?> nextEnum(Object current) {
        Enum<?> cur = (Enum<?>) current;
        Enum<?>[] constants = cur.getDeclaringClass().getEnumConstants();
        return constants[(cur.ordinal() + 1) % constants.length];
    }

    private static String prettyLabel(String path) {
        String key = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (i == 0) {
                sb.append(Character.toUpperCase(c));
            } else if (c == '_') {
                sb.append(' ');
            } else if (Character.isUpperCase(c) && Character.isLowerCase(key.charAt(i - 1))) {
                sb.append(' ').append(c);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String prettyEnum(String name) {
        String[] parts = name.toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    private int thumbHeight() {
        int trackH = Math.max(1, viewportHeight() - 4);
        if (this.contentHeight <= 0) return trackH;
        return Math.max(20, Math.min(trackH, (int) Math.round((double) trackH * viewportHeight() / this.contentHeight)));
    }

    private int thumbY() {
        int trackTop = this.listTop + 2;
        int trackH = Math.max(1, viewportHeight() - 4);
        int th = thumbHeight();
        int maxS = maxScroll();
        if (maxS <= 0 || trackH <= th) return trackTop;
        return trackTop + (int) Math.round((this.scrollOffset / maxS) * (trackH - th));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!this.scrollWidgets.isEmpty() && maxScroll() > 0) {
            this.scrollOffset -= scrollY * 18.0;
            clampScroll();
            syncScrollWidgetPositions();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.scrollWidgets.isEmpty() && button == 0) {
            if (maxScroll() > 0 && mouseX >= this.scrollbarX && mouseX <= this.scrollbarX + 6
                    && mouseY >= this.listTop && mouseY < this.listBottom) {
                int trackTop = this.listTop + 2;
                int trackH = Math.max(1, viewportHeight() - 4);
                int th = thumbHeight();
                int ty = thumbY();
                if (mouseY < ty || mouseY > ty + th) {
                    int maxTrack = Math.max(1, trackH - th);
                    double ratio = Math.max(0.0, Math.min(1.0, (mouseY - trackTop - th / 2.0) / maxTrack));
                    this.scrollOffset = ratio * maxScroll();
                    clampScroll();
                    syncScrollWidgetPositions();
                }
                this.draggingScrollbar = true;
                this.dragStartMouseY = mouseY;
                this.dragStartScroll = this.scrollOffset;
                return true;
            }
            if (mouseY < this.listTop || mouseY >= this.listBottom) {
                for (EditBox box : this.textInputs.values()) {
                    box.setFocused(false);
                }
                for (AbstractWidget widget : this.footerWidgets) {
                    if (widget.mouseClicked(mouseX, mouseY, button)) {
                        this.setFocused(widget);
                        return true;
                    }
                }
                return false;
            }
            syncScrollWidgetPositions();
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.draggingScrollbar && button == 0 && maxScroll() > 0) {
            int trackH = Math.max(1, viewportHeight() - 4);
            int maxTrack = Math.max(1, trackH - thumbHeight());
            double deltaY = mouseY - this.dragStartMouseY;
            this.scrollOffset = this.dragStartScroll + (deltaY / maxTrack) * maxScroll();
            clampScroll();
            syncScrollWidgetPositions();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.draggingScrollbar) {
            this.draggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);

        if (!this.scrollWidgets.isEmpty()) {
            // Subtle divider lines marking scrollable area bounds
            graphics.fill(0, this.listTop - 1, this.width, this.listTop, 0x40FFFFFF);
            graphics.fill(0, this.listBottom, this.width, this.listBottom + 1, 0x40FFFFFF);

            boolean inList = mouseY >= this.listTop && mouseY < this.listBottom;
            int effMouseX = inList ? mouseX : -1;
            int effMouseY = inList ? mouseY : -1;

            syncScrollWidgetPositions();
            graphics.enableScissor(0, this.listTop, this.width, this.listBottom);
            for (AbstractWidget widget : this.scrollWidgets) {
                int wy = widget.getY();
                if (wy + widget.getHeight() > this.listTop && wy < this.listBottom) {
                    widget.render(graphics, effMouseX, effMouseY, partialTick);
                }
            }
            int offset = (int) Math.round(this.scrollOffset);
            for (RowLabel label : this.rowLabels) {
                int ly = label.baseY() - offset + 6;
                if (ly >= this.listTop - 10 && ly < this.listBottom) {
                    String clipped = this.font.plainSubstrByWidth(label.text(), label.maxWidth());
                    graphics.drawString(this.font, clipped, label.x(), ly, 0xFFE0E0E0);
                    if (inList && label.tooltip() != null && this.minecraft != null
                            && mouseX >= label.x() && mouseX < label.x() + label.maxWidth()
                            && mouseY >= ly - 6 && mouseY < ly + 14) {
                        this.setTooltipForNextRenderPass(label.tooltip().toCharSequence(this.minecraft));
                    }
                }
            }
            graphics.disableScissor();

            if (maxScroll() > 0) {
                int trackTop = this.listTop + 2;
                int trackBot = this.listBottom - 2;
                int th = thumbHeight();
                int ty = thumbY();
                graphics.fill(this.scrollbarX, trackTop, this.scrollbarX + 6, trackBot, 0x80000000);
                graphics.fill(this.scrollbarX, ty, this.scrollbarX + 6, ty + th, 0xFF808080);
                graphics.fill(this.scrollbarX, ty, this.scrollbarX + 5, ty + th - 1, 0xFFC0C0C0);
            }
        }

        if (this.selectedSide != null && !canEditSide(this.selectedSide)) {
            String reason = disabledReason(this.selectedSide);
            if (reason != null) {
                graphics.drawCenteredString(this.font, reason, this.width / 2, this.height / 2, 0xAAAAAA);
            }
        }
    }

    @Override
    public void onClose() {
        if (!visibleSpecs.isEmpty()) {
            applyTextInputsAndSave();
        }
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
