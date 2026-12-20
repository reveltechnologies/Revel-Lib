package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Declarative item tag definition supporting items, nested tags, and optional ({@code required: false})
 * entries for cross-mod compatibility across Minecraft 1.20.1 ({@code tags/items/}) and 1.21.1
 * ({@code tags/item/}).
 */
public final class ItemTagSpec {
    public record Entry(ResourceId id, boolean isTag, boolean required) {
        public Entry {
            Objects.requireNonNull(id, "id");
        }

        public static Entry item(ResourceId id) {
            return new Entry(id, false, true);
        }

        public static Entry optionalItem(ResourceId id) {
            return new Entry(id, false, false);
        }

        public static Entry tag(ResourceId tagId) {
            return new Entry(tagId, true, true);
        }

        public static Entry optionalTag(ResourceId tagId) {
            return new Entry(tagId, true, false);
        }
    }

    private final ResourceId tagId;
    private final List<Entry> entries;

    private ItemTagSpec(Builder builder) {
        this.tagId = Objects.requireNonNull(builder.tagId, "tagId");
        this.entries = List.copyOf(builder.entries);
    }

    public static Builder builder(ResourceId tagId) {
        return new Builder(tagId);
    }

    public ResourceId tagId() {
        return tagId;
    }

    public List<Entry> entries() {
        return entries;
    }

    public static final class Builder {
        private final ResourceId tagId;
        private final List<Entry> entries = new ArrayList<>();

        private Builder(ResourceId tagId) {
            this.tagId = Objects.requireNonNull(tagId, "tagId");
        }

        public Builder addItem(ResourceId itemId) {
            entries.add(Entry.item(itemId));
            return this;
        }

        public Builder addOptionalItem(ResourceId itemId) {
            entries.add(Entry.optionalItem(itemId));
            return this;
        }

        public Builder addTag(ResourceId nestedTagId) {
            entries.add(Entry.tag(nestedTagId));
            return this;
        }

        public Builder addOptionalTag(ResourceId nestedTagId) {
            entries.add(Entry.optionalTag(nestedTagId));
            return this;
        }

        public ItemTagSpec build() {
            return new ItemTagSpec(this);
        }
    }
}
