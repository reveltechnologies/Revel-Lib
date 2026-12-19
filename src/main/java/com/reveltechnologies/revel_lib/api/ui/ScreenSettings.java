package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ScreenSettings {
    private final String titleKey;
    private final int width;
    private final int height;
    private final ResourceId backgroundTexture;
    private final int syncIntervalTicks;
    private final boolean showPlayerInventory;
    private final List<UiWidget> widgets;

    private ScreenSettings(Builder builder) {
        this.titleKey = builder.titleKey;
        this.width = builder.width;
        this.height = builder.height;
        this.backgroundTexture = builder.backgroundTexture;
        this.syncIntervalTicks = builder.syncIntervalTicks;
        this.showPlayerInventory = builder.showPlayerInventory;
        this.widgets = List.copyOf(builder.widgets);
    }

    public static Builder builder(String titleKey) {
        return new Builder(titleKey);
    }

    public String titleKey() {
        return titleKey;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public ResourceId backgroundTexture() {
        return backgroundTexture;
    }

    public int syncIntervalTicks() {
        return syncIntervalTicks;
    }

    public boolean showPlayerInventory() {
        return showPlayerInventory;
    }

    public List<UiWidget> widgets() {
        return widgets;
    }

    public static final class Builder {
        private final String titleKey;
        private int width = 176;
        private int height = 166;
        private ResourceId backgroundTexture;
        private int syncIntervalTicks = 5;
        private boolean showPlayerInventory = false;
        private final List<UiWidget> widgets = new ArrayList<>();

        public Builder(String titleKey) {
            this.titleKey = Objects.requireNonNull(titleKey, "titleKey");
        }

        public Builder size(int width, int height) {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("width and height must be > 0");
            }
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder backgroundTexture(ResourceId backgroundTexture) {
            this.backgroundTexture = backgroundTexture;
            return this;
        }

        public Builder syncIntervalTicks(int ticks) {
            if (ticks <= 0) {
                throw new IllegalArgumentException("syncIntervalTicks must be > 0");
            }
            this.syncIntervalTicks = ticks;
            return this;
        }

        public Builder showPlayerInventory(boolean showPlayerInventory) {
            this.showPlayerInventory = showPlayerInventory;
            return this;
        }

        public Builder showPlayerInventory() {
            return showPlayerInventory(true);
        }

        public Builder addWidget(UiWidget widget) {
            this.widgets.add(Objects.requireNonNull(widget, "widget"));
            return this;
        }

        public Builder widgets(List<UiWidget> widgets) {
            this.widgets.clear();
            if (widgets != null) {
                widgets.forEach(this::addWidget);
            }
            return this;
        }

        public ScreenSettings build() {
            return new ScreenSettings(this);
        }
    }
}
