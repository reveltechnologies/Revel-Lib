package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;

import java.util.Objects;

/**
 * Lightweight, loader-agnostic item stack representation for block entity inventories and UIs.
 */
public record ItemStackData(ResourceId itemId, int count) {
    public static final ItemStackData EMPTY = new ItemStackData(ResourceId.minecraft("air"), 0);

    public ItemStackData {
        Objects.requireNonNull(itemId, "itemId");
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (count == 0 || ResourceId.minecraft("air").equals(itemId)) {
            itemId = ResourceId.minecraft("air");
            count = 0;
        }
    }

    public static ItemStackData of(ResourceId itemId, int count) {
        return new ItemStackData(itemId, count);
    }

    public boolean isEmpty() {
        return count <= 0 || ResourceId.minecraft("air").equals(itemId);
    }

    public ItemStackData withCount(int newCount) {
        return newCount <= 0 ? EMPTY : new ItemStackData(itemId, newCount);
    }

    public void save(DataTag tag, String keyPrefix) {
        if (isEmpty()) {
            tag.putString(keyPrefix + "_id", "");
            tag.putInt(keyPrefix + "_count", 0);
        } else {
            tag.putString(keyPrefix + "_id", itemId.toString());
            tag.putInt(keyPrefix + "_count", count);
        }
    }

    public static ItemStackData load(DataTag tag, String keyPrefix) {
        String idStr = tag.getString(keyPrefix + "_id", "");
        int cnt = tag.getInt(keyPrefix + "_count", 0);
        if (idStr.isBlank() || cnt <= 0) {
            return EMPTY;
        }
        return new ItemStackData(ResourceId.parse(idStr), cnt);
    }
}
