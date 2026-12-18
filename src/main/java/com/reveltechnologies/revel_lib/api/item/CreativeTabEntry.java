package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record CreativeTabEntry(
        ResourceId itemId,
        int order,
        int count,
        Visibility visibility,
        ResourceId anchorItemId,
        AnchorPosition anchorPosition
) {
    public enum Visibility {
        PARENT_AND_SEARCH_TABS,
        PARENT_TAB_ONLY,
        SEARCH_TAB_ONLY
    }

    public enum AnchorPosition {
        NONE,
        BEFORE,
        AFTER
    }

    public CreativeTabEntry {
        Objects.requireNonNull(itemId, "itemId");
        Objects.requireNonNull(visibility, "visibility");
        Objects.requireNonNull(anchorPosition, "anchorPosition");
        if (count < 1 || count > 99) {
            throw new IllegalArgumentException("count must be in [1, 99]");
        }
        if (anchorPosition != AnchorPosition.NONE && anchorItemId == null) {
            throw new IllegalArgumentException("anchorItemId must be non-null when anchorPosition is " + anchorPosition);
        }
    }

    public static CreativeTabEntry of(ResourceId itemId) {
        return new CreativeTabEntry(itemId, 0, 1, Visibility.PARENT_AND_SEARCH_TABS, null, AnchorPosition.NONE);
    }

    public static CreativeTabEntry ordered(ResourceId itemId, int order) {
        return new CreativeTabEntry(itemId, order, 1, Visibility.PARENT_AND_SEARCH_TABS, null, AnchorPosition.NONE);
    }

    public static CreativeTabEntry before(ResourceId anchorItemId, ResourceId itemId) {
        return new CreativeTabEntry(itemId, 0, 1, Visibility.PARENT_AND_SEARCH_TABS, anchorItemId, AnchorPosition.BEFORE);
    }

    public static CreativeTabEntry after(ResourceId anchorItemId, ResourceId itemId) {
        return new CreativeTabEntry(itemId, 0, 1, Visibility.PARENT_AND_SEARCH_TABS, anchorItemId, AnchorPosition.AFTER);
    }

    public static Builder builder(ResourceId itemId) {
        return new Builder(itemId);
    }

    public static final class Builder {
        private final ResourceId itemId;
        private int order = 0;
        private int count = 1;
        private Visibility visibility = Visibility.PARENT_AND_SEARCH_TABS;
        private ResourceId anchorItemId;
        private AnchorPosition anchorPosition = AnchorPosition.NONE;

        public Builder(ResourceId itemId) {
            this.itemId = Objects.requireNonNull(itemId, "itemId");
        }

        public Builder order(int order) {
            this.order = order;
            return this;
        }

        public Builder count(int count) {
            this.count = count;
            return this;
        }

        public Builder visibility(Visibility visibility) {
            this.visibility = Objects.requireNonNull(visibility, "visibility");
            return this;
        }

        public Builder before(ResourceId targetItemId) {
            this.anchorItemId = Objects.requireNonNull(targetItemId, "targetItemId");
            this.anchorPosition = AnchorPosition.BEFORE;
            return this;
        }

        public Builder after(ResourceId targetItemId) {
            this.anchorItemId = Objects.requireNonNull(targetItemId, "targetItemId");
            this.anchorPosition = AnchorPosition.AFTER;
            return this;
        }

        public CreativeTabEntry build() {
            return new CreativeTabEntry(itemId, order, count, visibility, anchorItemId, anchorPosition);
        }
    }
}
