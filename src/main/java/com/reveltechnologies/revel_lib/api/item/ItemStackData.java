package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;

import java.util.Objects;

/**
 * Lightweight, loader-agnostic item stack representation with optional {@link DataTag} metadata
 * (such as stored battery energy) for block entity inventories, interactions, and UIs.
 */
public record ItemStackData(ResourceId itemId, int count, DataTag data) {
    public static final ItemStackData EMPTY = new ItemStackData(ResourceId.minecraft("air"), 0, new DataTag());

    public ItemStackData {
        Objects.requireNonNull(itemId, "itemId");
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (data == null) {
            data = new DataTag();
        }
        if (count == 0 || ResourceId.minecraft("air").equals(itemId)) {
            itemId = ResourceId.minecraft("air");
            count = 0;
            data = new DataTag();
        }
    }

    public ItemStackData(ResourceId itemId, int count) {
        this(itemId, count, new DataTag());
    }

    public static ItemStackData of(ResourceId itemId, int count) {
        return new ItemStackData(itemId, count, new DataTag());
    }

    public static ItemStackData of(ResourceId itemId, int count, DataTag data) {
        return new ItemStackData(itemId, count, data);
    }

    public boolean isEmpty() {
        return count <= 0 || ResourceId.minecraft("air").equals(itemId);
    }

    public ItemStackData withCount(int newCount) {
        return newCount <= 0 ? EMPTY : new ItemStackData(itemId, newCount, copyTag(data));
    }

    public ItemStackData withData(DataTag newData) {
        return isEmpty() ? EMPTY : new ItemStackData(itemId, count, newData != null ? newData : new DataTag());
    }

    public void save(DataTag tag, String keyPrefix) {
        if (isEmpty()) {
            tag.putString(keyPrefix + "_id", "");
            tag.putInt(keyPrefix + "_count", 0);
            tag.remove(keyPrefix + "_data");
        } else {
            tag.putString(keyPrefix + "_id", itemId.toString());
            tag.putInt(keyPrefix + "_count", count);
            if (data != null && !data.isEmpty()) {
                tag.putTag(keyPrefix + "_data", copyTag(data));
            }
        }
    }

    public static ItemStackData load(DataTag tag, String keyPrefix) {
        String idStr = tag.getString(keyPrefix + "_id", "");
        int cnt = tag.getInt(keyPrefix + "_count", 0);
        if (idStr.isBlank() || cnt <= 0) {
            return EMPTY;
        }
        DataTag extra = tag.contains(keyPrefix + "_data") ? copyTag(tag.getTag(keyPrefix + "_data")) : new DataTag();
        return new ItemStackData(ResourceId.parse(idStr), cnt, extra);
    }

    private static DataTag copyTag(DataTag source) {
        DataTag copy = new DataTag();
        if (source == null || source.isEmpty()) {
            return copy;
        }
        for (String key : source.keys()) {
            Object val = source.asMap().get(key);
            if (val instanceof Integer i) copy.putInt(key, i);
            else if (val instanceof Long l) copy.putLong(key, l);
            else if (val instanceof Float f) copy.putFloat(key, f);
            else if (val instanceof Double d) copy.putDouble(key, d);
            else if (val instanceof Boolean b) copy.putBoolean(key, b);
            else if (val instanceof String s) copy.putString(key, s);
            else if (val instanceof DataTag t) copy.putTag(key, copyTag(t));
        }
        return copy;
    }
}
