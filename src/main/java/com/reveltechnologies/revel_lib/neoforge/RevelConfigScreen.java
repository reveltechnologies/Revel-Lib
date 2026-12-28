package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.config.ConfigSide;
import com.reveltechnologies.revel_lib.api.config.ConfigSpec;
import com.reveltechnologies.revel_lib.api.config.ConfigValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Native Minecraft config screen automatically registered in NeoForge's Mods menu
 * for every mod that registers a Revel Lib {@link ConfigSpec}.
 */
public class RevelConfigScreen extends Screen {
    private final Screen parent;
    private final String modId;
    private final List<ConfigSpec> visibleSpecs = new ArrayList<>();
    private final Map<ConfigSpec.Entry, EditBox> textInputs = new LinkedHashMap<>();

    public RevelConfigScreen(Screen parent, String modId, String displayName) {
        super(Component.literal(displayName + " Config"));
        this.parent = parent;
        this.modId = modId;
    }

    private List<ConfigSpec> resolveVisibleSpecs() {
        List<ConfigSpec> specs = new ArrayList<>();
        boolean allowServer = this.minecraft == null
                || this.minecraft.level == null
                || this.minecraft.hasSingleplayerServer();
        for (ConfigSpec spec : NeoForgeConfigService.getSpecs(modId)) {
            if (spec.side() != ConfigSide.SERVER || allowServer) {
                specs.add(spec);
            }
        }
        return specs;
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();
        this.visibleSpecs.clear();
        this.visibleSpecs.addAll(resolveVisibleSpecs());
        this.textInputs.clear();

        int centerX = this.width / 2;
        int y = 40;
        int rowWidth = 220;

        for (ConfigSpec spec : visibleSpecs) {
            for (ConfigSpec.Entry entry : spec.entries()) {
                ConfigValue<?> val = entry.value();
                Object current = val.get();
                String label = prettyLabel(val.path());
                Tooltip tooltip = (val.comment() != null && !val.comment().isBlank())
                        ? Tooltip.create(Component.literal(val.comment()))
                        : null;

                if (current instanceof Boolean b) {
                    Button btn = Button.builder(
                            Component.literal(label + ": " + (b ? "ON" : "OFF")),
                            button -> {
                                @SuppressWarnings("unchecked")
                                ConfigValue<Boolean> boolVal = (ConfigValue<Boolean>) val;
                                boolVal.set(!boolVal.get());
                                button.setMessage(Component.literal(label + ": " + (boolVal.get() ? "ON" : "OFF")));
                            }
                    ).bounds(centerX - rowWidth / 2, y, rowWidth, 20).build();
                    if (tooltip != null) {
                        btn.setTooltip(tooltip);
                    }
                    this.addRenderableWidget(btn);
                } else if (current instanceof Enum<?> enumVal) {
                    Button btn = Button.builder(
                            Component.literal(label + ": " + prettyEnum(enumVal.name())),
                            button -> {
                                Enum<?> next = nextEnum(val.get());
                                setEnumValue(val, next);
                                button.setMessage(Component.literal(label + ": " + prettyEnum(next.name())));
                            }
                    ).bounds(centerX - rowWidth / 2, y, rowWidth, 20).build();
                    if (tooltip != null) {
                        btn.setTooltip(tooltip);
                    }
                    this.addRenderableWidget(btn);
                } else {
                    EditBox box = new EditBox(this.font, centerX - rowWidth / 2, y, rowWidth, 20, Component.literal(label));
                    box.setMaxLength(256);
                    box.setValue(String.valueOf(current));
                    if (tooltip != null) {
                        box.setTooltip(tooltip);
                    }
                    this.addRenderableWidget(box);
                    textInputs.put(entry, box);
                }
                y += 24;
            }
        }

        int footerY = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), btn -> {
            for (ConfigSpec spec : visibleSpecs) {
                for (ConfigSpec.Entry entry : spec.entries()) {
                    entry.value().reset();
                }
            }
            this.init(this.minecraft, this.width, this.height);
        }).bounds(centerX - 104, footerY, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> {
            applyTextInputsAndSave();
            this.onClose();
        }).bounds(centerX + 4, footerY, 100, 20).build());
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

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
