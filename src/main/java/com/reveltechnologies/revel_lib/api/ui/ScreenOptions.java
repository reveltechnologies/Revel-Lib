package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.data.DataTag;

/**
 * Typed, builder-based configuration for {@link ScreenHandler} and {@link EntityScreenHandler}.
 *
 * <p>All optional behaviors default to standard vanilla Minecraft behavior via
 * {@link #vanillaDefaults()}. Only properties explicitly set on a builder are written
 * by {@link #applyTo(DataTag)}, keeping raw {@code writeSyncData} keys backwards-compatible.</p>
 */
public final class ScreenOptions {
    public enum SlotStyle {
        VANILLA,
        CUSTOM_TEXTURE,
        LIGHT_3D,
        DARK_3D
    }

    private static final ScreenOptions VANILLA_DEFAULTS = new Builder().build();

    private final Integer playerInvX;
    private final Integer playerInvY;
    private final Integer hotbarY;
    private final Integer invLabelY;
    private final Integer invLabelColorRgb;
    private final Boolean hidePlayerInv;
    private final Integer bottomMargin;
    private final SlotStyle slotStyle;
    private final Boolean panelBezel;
    private final Boolean flatProgressBar;
    private final Integer progressBgRgb;
    private final Integer progressBorderRgb;
    private final Boolean slotBounce;
    private final Boolean compactSlotCounts;
    private final String countFontTexture;
    private final Integer countFontBaseU;
    private final Integer countFontV;
    private final Integer countFontHeight;
    private final Integer countFontStep;
    private final Integer countFontDotU;
    private final Integer countFontKU;
    private final Integer countFontMU;
    private final Integer countFontBU;
    private final Integer countFontTexW;
    private final Integer countFontTexH;
    private final Integer scrollbarX;
    private final Integer scrollbarY;
    private final Integer scrollbarW;
    private final Integer scrollbarH;
    private final String scrollbarAction;
    private final Integer recipeViewerSyncMode;
    private final Boolean shiftDoubleClick;
    private final Boolean shiftDrag;
    private final Boolean nativeSummaryGroup;
    private final Integer summaryColumns;
    private final String summaryOrder;
    private final String depositMatchingAction;

    private ScreenOptions(Builder b) {
        this.playerInvX = b.playerInvX;
        this.playerInvY = b.playerInvY;
        this.hotbarY = b.hotbarY;
        this.invLabelY = b.invLabelY;
        this.invLabelColorRgb = b.invLabelColorRgb;
        this.hidePlayerInv = b.hidePlayerInv;
        this.bottomMargin = b.bottomMargin;
        this.slotStyle = b.slotStyle;
        this.panelBezel = b.panelBezel;
        this.flatProgressBar = b.flatProgressBar;
        this.progressBgRgb = b.progressBgRgb;
        this.progressBorderRgb = b.progressBorderRgb;
        this.slotBounce = b.slotBounce;
        this.compactSlotCounts = b.compactSlotCounts;
        this.countFontTexture = b.countFontTexture;
        this.countFontBaseU = b.countFontBaseU;
        this.countFontV = b.countFontV;
        this.countFontHeight = b.countFontHeight;
        this.countFontStep = b.countFontStep;
        this.countFontDotU = b.countFontDotU;
        this.countFontKU = b.countFontKU;
        this.countFontMU = b.countFontMU;
        this.countFontBU = b.countFontBU;
        this.countFontTexW = b.countFontTexW;
        this.countFontTexH = b.countFontTexH;
        this.scrollbarX = b.scrollbarX;
        this.scrollbarY = b.scrollbarY;
        this.scrollbarW = b.scrollbarW;
        this.scrollbarH = b.scrollbarH;
        this.scrollbarAction = b.scrollbarAction;
        this.recipeViewerSyncMode = b.recipeViewerSyncMode;
        this.shiftDoubleClick = b.shiftDoubleClick;
        this.shiftDrag = b.shiftDrag;
        this.nativeSummaryGroup = b.nativeSummaryGroup;
        this.summaryColumns = b.summaryColumns;
        this.summaryOrder = b.summaryOrder;
        this.depositMatchingAction = b.depositMatchingAction;
    }

    public static ScreenOptions vanillaDefaults() {
        return VANILLA_DEFAULTS;
    }

    public static Builder builder() {
        return new Builder();
    }

    public void applyTo(DataTag out) {
        if (out == null) {
            return;
        }
        if (playerInvX != null) out.putInt("revel_player_inv_x", playerInvX);
        if (playerInvY != null) out.putInt("revel_player_inv_y", playerInvY);
        if (hotbarY != null) out.putInt("revel_hotbar_y", hotbarY);
        if (invLabelY != null) out.putInt("revel_inv_label_y", invLabelY);
        if (invLabelColorRgb != null) out.putInt("revel_inv_label_color", invLabelColorRgb);
        if (hidePlayerInv != null) out.putBoolean("revel_hide_player_inv", hidePlayerInv);
        if (bottomMargin != null) out.putInt("revel_bottom_margin", bottomMargin);
        if (slotStyle != null) {
            switch (slotStyle) {
                case VANILLA -> {
                    out.putBoolean("revel_custom_slot_textures", false);
                    out.putString("revel_slot_style", "");
                }
                case CUSTOM_TEXTURE -> {
                    out.putBoolean("revel_custom_slot_textures", true);
                    out.putString("revel_slot_style", "");
                }
                case LIGHT_3D -> {
                    out.putBoolean("revel_custom_slot_textures", false);
                    out.putString("revel_slot_style", "light_3d");
                }
                case DARK_3D -> {
                    out.putBoolean("revel_custom_slot_textures", false);
                    out.putString("revel_slot_style", "dark_3d");
                }
            }
        }
        if (panelBezel != null) out.putBoolean("revel_panel_bezel", panelBezel);
        if (flatProgressBar != null) out.putBoolean("revel_flat_progress_bar", flatProgressBar);
        if (progressBgRgb != null) out.putInt("revel_progress_bg_rgb", progressBgRgb);
        if (progressBorderRgb != null) out.putInt("revel_progress_border_rgb", progressBorderRgb);
        if (slotBounce != null) out.putBoolean("revel_slot_bounce", slotBounce);
        if (compactSlotCounts != null) out.putBoolean("revel_compact_slot_counts", compactSlotCounts);
        if (countFontTexture != null) out.putString("revel_count_font_texture", countFontTexture);
        if (countFontBaseU != null) out.putInt("revel_count_font_u", countFontBaseU);
        if (countFontV != null) out.putInt("revel_count_font_v", countFontV);
        if (countFontHeight != null) out.putInt("revel_count_font_h", countFontHeight);
        if (countFontStep != null) out.putInt("revel_count_font_step", countFontStep);
        if (countFontDotU != null) out.putInt("revel_count_font_dot_u", countFontDotU);
        if (countFontKU != null) out.putInt("revel_count_font_k_u", countFontKU);
        if (countFontMU != null) out.putInt("revel_count_font_m_u", countFontMU);
        if (countFontBU != null) out.putInt("revel_count_font_b_u", countFontBU);
        if (countFontTexW != null) out.putInt("revel_count_font_tex_w", countFontTexW);
        if (countFontTexH != null) out.putInt("revel_count_font_tex_h", countFontTexH);
        if (scrollbarX != null) out.putInt("revel_scrollbar_x", scrollbarX);
        if (scrollbarY != null) out.putInt("revel_scrollbar_y", scrollbarY);
        if (scrollbarW != null) out.putInt("revel_scrollbar_w", scrollbarW);
        if (scrollbarH != null) out.putInt("revel_scrollbar_h", scrollbarH);
        if (scrollbarAction != null) out.putString("revel_scrollbar_action", scrollbarAction);
        if (recipeViewerSyncMode != null) out.putInt("revel_recipe_viewer_sync", recipeViewerSyncMode);
        if (shiftDoubleClick != null) out.putBoolean("revel_shift_double_click", shiftDoubleClick);
        if (shiftDrag != null) out.putBoolean("revel_shift_drag", shiftDrag);
        if (nativeSummaryGroup != null) out.putBoolean("revel_native_summary_group", nativeSummaryGroup);
        if (summaryColumns != null) out.putInt("revel_summary_columns", summaryColumns);
        if (summaryOrder != null) out.putString("revel_summary_order", summaryOrder);
        if (depositMatchingAction != null) out.putString("revel_deposit_matching_action", depositMatchingAction);
    }

    public static final class Builder {
        private Integer playerInvX;
        private Integer playerInvY;
        private Integer hotbarY;
        private Integer invLabelY;
        private Integer invLabelColorRgb;
        private Boolean hidePlayerInv;
        private Integer bottomMargin;
        private SlotStyle slotStyle;
        private Boolean panelBezel;
        private Boolean flatProgressBar;
        private Integer progressBgRgb;
        private Integer progressBorderRgb;
        private Boolean slotBounce;
        private Boolean compactSlotCounts;
        private String countFontTexture;
        private Integer countFontBaseU;
        private Integer countFontV;
        private Integer countFontHeight;
        private Integer countFontStep;
        private Integer countFontDotU;
        private Integer countFontKU;
        private Integer countFontMU;
        private Integer countFontBU;
        private Integer countFontTexW;
        private Integer countFontTexH;
        private Integer scrollbarX;
        private Integer scrollbarY;
        private Integer scrollbarW;
        private Integer scrollbarH;
        private String scrollbarAction;
        private Integer recipeViewerSyncMode;
        private Boolean shiftDoubleClick;
        private Boolean shiftDrag;
        private Boolean nativeSummaryGroup;
        private Integer summaryColumns;
        private String summaryOrder;
        private String depositMatchingAction;

        public Builder playerInventory(int x, int y, int hotbarY) {
            this.playerInvX = x;
            this.playerInvY = y;
            this.hotbarY = hotbarY;
            return this;
        }

        public Builder playerInventoryX(int x) {
            this.playerInvX = x;
            return this;
        }

        public Builder inventoryLabel(int y, int colorRgb) {
            this.invLabelY = y;
            this.invLabelColorRgb = colorRgb;
            return this;
        }

        public Builder inventoryLabelColor(int colorRgb) {
            this.invLabelColorRgb = colorRgb;
            return this;
        }

        public Builder hidePlayerInventory(boolean hide) {
            this.hidePlayerInv = hide;
            return this;
        }

        public Builder bottomMargin(int pixels) {
            this.bottomMargin = pixels;
            return this;
        }

        public Builder slotStyle(SlotStyle style) {
            this.slotStyle = style;
            return this;
        }

        public Builder panelBezel(boolean enabled) {
            this.panelBezel = enabled;
            return this;
        }

        public Builder flatProgressBar(int bgRgb, int borderRgb) {
            this.flatProgressBar = true;
            this.progressBgRgb = bgRgb;
            this.progressBorderRgb = borderRgb;
            return this;
        }

        public Builder slotBounce(boolean enabled) {
            this.slotBounce = enabled;
            return this;
        }

        public Builder compactSlotCounts(boolean enabled) {
            this.compactSlotCounts = enabled;
            return this;
        }

        public Builder bitmapCountFont(
                String texture,
                int baseU, int v, int height, int step,
                int dotU, int kU, int mU, int bU,
                int texW, int texH
        ) {
            this.countFontTexture = texture;
            this.countFontBaseU = baseU;
            this.countFontV = v;
            this.countFontHeight = height;
            this.countFontStep = step;
            this.countFontDotU = dotU;
            this.countFontKU = kU;
            this.countFontMU = mU;
            this.countFontBU = bU;
            this.countFontTexW = texW;
            this.countFontTexH = texH;
            return this;
        }

        public Builder scrollbar(int x, int y, int width, int height, String actionId) {
            this.scrollbarX = x;
            this.scrollbarY = y;
            this.scrollbarW = width;
            this.scrollbarH = height;
            this.scrollbarAction = actionId;
            return this;
        }

        public Builder recipeViewerSyncMode(int mode) {
            this.recipeViewerSyncMode = mode;
            return this;
        }

        public Builder shiftDoubleClick(boolean enabled) {
            this.shiftDoubleClick = enabled;
            return this;
        }

        public Builder shiftDrag(boolean enabled) {
            this.shiftDrag = enabled;
            return this;
        }

        public Builder nativeSummaryGrouping(boolean enabled, int columns, String order) {
            this.nativeSummaryGroup = enabled;
            this.summaryColumns = columns;
            this.summaryOrder = order;
            return this;
        }

        public Builder depositMatchingAction(String actionId) {
            this.depositMatchingAction = actionId;
            return this;
        }

        public ScreenOptions build() {
            return new ScreenOptions(this);
        }
    }
}
