package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EntityTagSpec {
    public record Entry(ResourceId id, boolean isTag, boolean required) {
        public Entry {
            Objects.requireNonNull(id, "id");
        }

        public static Entry entityType(ResourceId id) {
            return new Entry(id, false, true);
        }

        public static Entry optionalEntityType(ResourceId id) {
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
    private final boolean replace;
    private final List<Entry> entries;

    private EntityTagSpec(Builder builder) {
        this.tagId = Objects.requireNonNull(builder.tagId, "tagId");
        this.replace = builder.replace;
        this.entries = List.copyOf(builder.entries);
    }

    public static Builder builder(ResourceId tagId) {
        return new Builder(tagId);
    }

    public ResourceId tagId() {
        return tagId;
    }

    public boolean replace() {
        return replace;
    }

    public List<Entry> entries() {
        return entries;
    }

    public static final class Builder {
        private final ResourceId tagId;
        private boolean replace = false;
        private final List<Entry> entries = new ArrayList<>();

        private Builder(ResourceId tagId) {
            this.tagId = Objects.requireNonNull(tagId, "tagId");
        }

        public Builder replace(boolean replace) {
            this.replace = replace;
            return this;
        }

        public Builder addEntityType(ResourceId entityTypeId) {
            entries.add(Entry.entityType(entityTypeId));
            return this;
        }

        public Builder addOptionalEntityType(ResourceId entityTypeId) {
            entries.add(Entry.optionalEntityType(entityTypeId));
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

        public EntityTagSpec build() {
            return new EntityTagSpec(this);
        }
    }
}
