package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class CreativeTabSettings {
    private final String titleKey;
    private final ResourceId iconItemId;
    private final ResourceId backgroundTexture;
    private final boolean searchBar;
    private final boolean hideTitle;
    private final boolean alignedRight;
    private final ResourceId tabBefore;
    private final ResourceId tabAfter;
    private final List<CreativeTabEntry> entries;

    private CreativeTabSettings(Builder builder) {
        this.titleKey = builder.titleKey;
        this.iconItemId = builder.iconItemId;
        this.backgroundTexture = builder.backgroundTexture;
        this.searchBar = builder.searchBar;
        this.hideTitle = builder.hideTitle;
        this.alignedRight = builder.alignedRight;
        this.tabBefore = builder.tabBefore;
        this.tabAfter = builder.tabAfter;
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

    public ResourceId backgroundTexture() {
        return backgroundTexture;
    }

    public boolean searchBar() {
        return searchBar;
    }

    public boolean hideTitle() {
        return hideTitle;
    }

    public boolean alignedRight() {
        return alignedRight;
    }

    public ResourceId tabBefore() {
        return tabBefore;
    }

    public ResourceId tabAfter() {
        return tabAfter;
    }

    public List<CreativeTabEntry> entries() {
        return entries;
    }

    public List<CreativeTabEntry> resolvedEntries() {
        List<CreativeTabEntry> base = new ArrayList<>();
        List<CreativeTabEntry> anchored = new ArrayList<>();
        for (CreativeTabEntry entry : entries) {
            if (entry.anchorPosition() == CreativeTabEntry.AnchorPosition.NONE) {
                base.add(entry);
            } else {
                anchored.add(entry);
            }
        }

        base.sort(Comparator.comparingInt(CreativeTabEntry::order));

        for (CreativeTabEntry entry : anchored) {
            int targetIdx = -1;
            for (int i = 0; i < base.size(); i++) {
                if (base.get(i).itemId().equals(entry.anchorItemId())) {
                    targetIdx = i;
                    break;
                }
            }
            if (targetIdx < 0) {
                base.add(entry);
            } else if (entry.anchorPosition() == CreativeTabEntry.AnchorPosition.BEFORE) {
                base.add(targetIdx, entry);
            } else {
                base.add(targetIdx + 1, entry);
            }
        }

        return List.copyOf(base);
    }

    public static final class Builder {
        private final String titleKey;
        private final ResourceId iconItemId;
        private ResourceId backgroundTexture;
        private boolean searchBar = false;
        private boolean hideTitle = false;
        private boolean alignedRight = false;
        private ResourceId tabBefore;
        private ResourceId tabAfter;
        private final List<CreativeTabEntry> entries = new ArrayList<>();

        public Builder(String titleKey, ResourceId iconItemId) {
            this.titleKey = Objects.requireNonNull(titleKey, "titleKey");
            this.iconItemId = Objects.requireNonNull(iconItemId, "iconItemId");
        }

        public Builder backgroundTexture(ResourceId backgroundTexture) {
            this.backgroundTexture = backgroundTexture;
            return this;
        }

        public Builder searchBar(boolean searchBar) {
            this.searchBar = searchBar;
            return this;
        }

        public Builder searchBar() {
            return searchBar(true);
        }

        public Builder hideTitle(boolean hideTitle) {
            this.hideTitle = hideTitle;
            return this;
        }

        public Builder alignedRight(boolean alignedRight) {
            this.alignedRight = alignedRight;
            return this;
        }

        public Builder tabBefore(ResourceId otherTabId) {
            this.tabBefore = otherTabId;
            return this;
        }

        public Builder tabAfter(ResourceId otherTabId) {
            this.tabAfter = otherTabId;
            return this;
        }

        public Builder addEntry(ResourceId itemId) {
            this.entries.add(CreativeTabEntry.of(itemId));
            return this;
        }

        public Builder addEntry(ResourceId itemId, int order) {
            this.entries.add(CreativeTabEntry.ordered(itemId, order));
            return this;
        }

        public Builder addEntry(CreativeTabEntry entry) {
            this.entries.add(Objects.requireNonNull(entry, "entry"));
            return this;
        }

        public Builder addEntries(ResourceId... itemIds) {
            Objects.requireNonNull(itemIds, "itemIds");
            for (ResourceId itemId : itemIds) {
                addEntry(itemId);
            }
            return this;
        }

        public Builder addBefore(ResourceId targetItemId, ResourceId itemId) {
            this.entries.add(CreativeTabEntry.before(targetItemId, itemId));
            return this;
        }

        public Builder addAfter(ResourceId targetItemId, ResourceId itemId) {
            this.entries.add(CreativeTabEntry.after(targetItemId, itemId));
            return this;
        }

        public Builder entries(List<CreativeTabEntry> entries) {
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
