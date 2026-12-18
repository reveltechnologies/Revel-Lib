package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Configuration for registering a custom creative mode tab.
 */
public final class CreativeTabSettings {
    private final String titleKey;
    private final ResourceId iconItemId;
    private final List<ResourceId> entries;

    private CreativeTabSettings(Builder builder) {
        this.titleKey = builder.titleKey;
        this.iconItemId = builder.iconItemId;
        this.entries = List.copyOf(builder.entries);
    }

    public static Builder builder(String titleKey, ResourceId iconItemId) {
        return new Builder(titleKey, iconItemId);
    }

    public String titleKey() {
        return titleKey;
    }

    public ResourceId iconItemId() {
        return iconItemId;
    }

    public List<ResourceId> entries() {
        return entries;
    }

    public static final class Builder {
        private final String titleKey;
        private final ResourceId iconItemId;
        private final List<ResourceId> entries = new ArrayList<>();

        public Builder(String titleKey, ResourceId iconItemId) {
            this.titleKey = Objects.requireNonNull(titleKey, "titleKey");
            this.iconItemId = Objects.requireNonNull(iconItemId, "iconItemId");
        }

        public Builder addEntry(ResourceId itemId) {
            this.entries.add(Objects.requireNonNull(itemId, "itemId"));
            return this;
        }

        public Builder entries(List<ResourceId> entries) {
            this.entries.clear();
            if (entries != null) {
                entries.forEach(this::addEntry);
            }
            return this;
        }

        public CreativeTabSettings build() {
            return new CreativeTabSettings(this);
        }
    }
}
