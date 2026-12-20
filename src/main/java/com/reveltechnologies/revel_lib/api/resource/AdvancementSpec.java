package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class AdvancementSpec {
    public enum Frame {
        TASK,
        GOAL,
        CHALLENGE
    }

    private final ResourceId id;
    private final ResourceId parent;
    private final ResourceId iconItem;
    private final String titleKey;
    private final String descriptionKey;
    private final Frame frame;
    private final boolean showToast;
    private final boolean announceToChat;
    private final boolean hidden;
    private final ResourceId backgroundTexture;
    private final List<ResourceId> triggerInventoryItems;
    private final ResourceId rewardRecipe;
    private final int rewardExperience;

    private AdvancementSpec(Builder builder) {
        this.id = builder.id;
        this.parent = builder.parent;
        this.iconItem = builder.iconItem;
        this.titleKey = builder.titleKey;
        this.descriptionKey = builder.descriptionKey;
        this.frame = builder.frame;
        this.showToast = builder.showToast;
        this.announceToChat = builder.announceToChat;
        this.hidden = builder.hidden;
        this.backgroundTexture = builder.backgroundTexture;
        this.triggerInventoryItems = List.copyOf(builder.triggerInventoryItems);
        this.rewardRecipe = builder.rewardRecipe;
        this.rewardExperience = builder.rewardExperience;
    }

    public static Builder builder(ResourceId id, ResourceId iconItem, String titleKey, String descriptionKey) {
        return new Builder(id, iconItem, titleKey, descriptionKey);
    }

    public ResourceId id() {
        return id;
    }

    public ResourceId parent() {
        return parent;
    }

    public ResourceId iconItem() {
        return iconItem;
    }

    public String titleKey() {
        return titleKey;
    }

    public String descriptionKey() {
        return descriptionKey;
    }

    public Frame frame() {
        return frame;
    }

    public boolean showToast() {
        return showToast;
    }

    public boolean announceToChat() {
        return announceToChat;
    }

    public boolean hidden() {
        return hidden;
    }

    public ResourceId backgroundTexture() {
        return backgroundTexture;
    }

    public List<ResourceId> triggerInventoryItems() {
        return triggerInventoryItems;
    }

    public ResourceId rewardRecipe() {
        return rewardRecipe;
    }

    public int rewardExperience() {
        return rewardExperience;
    }

    public static final class Builder {
        private final ResourceId id;
        private ResourceId parent;
        private final ResourceId iconItem;
        private final String titleKey;
        private final String descriptionKey;
        private Frame frame = Frame.TASK;
        private boolean showToast = true;
        private boolean announceToChat = true;
        private boolean hidden = false;
        private ResourceId backgroundTexture;
        private final List<ResourceId> triggerInventoryItems = new ArrayList<>();
        private ResourceId rewardRecipe;
        private int rewardExperience = 0;

        public Builder(ResourceId id, ResourceId iconItem, String titleKey, String descriptionKey) {
            this.id = Objects.requireNonNull(id, "id");
            this.iconItem = Objects.requireNonNull(iconItem, "iconItem");
            this.titleKey = Objects.requireNonNull(titleKey, "titleKey");
            this.descriptionKey = Objects.requireNonNull(descriptionKey, "descriptionKey");
        }

        public Builder parent(ResourceId parent) {
            this.parent = parent;
            return this;
        }

        public Builder frame(Frame frame) {
            this.frame = Objects.requireNonNull(frame, "frame");
            return this;
        }

        public Builder showToast(boolean showToast) {
            this.showToast = showToast;
            return this;
        }

        public Builder announceToChat(boolean announceToChat) {
            this.announceToChat = announceToChat;
            return this;
        }

        public Builder hidden(boolean hidden) {
            this.hidden = hidden;
            return this;
        }

        public Builder backgroundTexture(ResourceId backgroundTexture) {
            this.backgroundTexture = backgroundTexture;
            return this;
        }

        public Builder requireItem(ResourceId itemId) {
            this.triggerInventoryItems.add(Objects.requireNonNull(itemId, "itemId"));
            return this;
        }

        public Builder rewardRecipe(ResourceId rewardRecipe) {
            this.rewardRecipe = rewardRecipe;
            return this;
        }

        public Builder rewardExperience(int rewardExperience) {
            if (rewardExperience < 0) {
                throw new IllegalArgumentException("rewardExperience must be >= 0");
            }
            this.rewardExperience = rewardExperience;
            return this;
        }

        public AdvancementSpec build() {
            return new AdvancementSpec(this);
        }
    }
}
