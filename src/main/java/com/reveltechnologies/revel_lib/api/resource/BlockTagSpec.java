package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BlockTagSpec {
    public record Entry(String id, boolean required) {
        public Entry {
            Objects.requireNonNull(id, "id");
            if (id.isBlank()) {
                throw new IllegalArgumentException("Entry id must not be blank");
            }
        }
    }

    private final ResourceId tagId;
    private final boolean replace;
    private final List<Entry> entries;

    private BlockTagSpec(ResourceId tagId, boolean replace, List<Entry> entries) {
        this.tagId = Objects.requireNonNull(tagId, "tagId");
        this.replace = replace;
        this.entries = List.copyOf(entries);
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

        public Builder(ResourceId tagId) {
            this.tagId = Objects.requireNonNull(tagId, "tagId");
        }

        public Builder replace(boolean replace) {
            this.replace = replace;
            return this;
        }

        public Builder addBlock(ResourceId blockId) {
            entries.add(new Entry(Objects.requireNonNull(blockId, "blockId").toString(), true));
            return this;
        }

        public Builder addOptionalBlock(ResourceId blockId) {
            entries.add(new Entry(Objects.requireNonNull(blockId, "blockId").toString(), false));
            return this;
        }

        public Builder addTag(ResourceId nestedTagId) {
            entries.add(new Entry("#" + Objects.requireNonNull(nestedTagId, "nestedTagId"), true));
            return this;
        }

        public Builder addOptionalTag(ResourceId nestedTagId) {
            entries.add(new Entry("#" + Objects.requireNonNull(nestedTagId, "nestedTagId"), false));
            return this;
        }

        public BlockTagSpec build() {
            return new BlockTagSpec(tagId, replace, entries);
        }
    }
}
