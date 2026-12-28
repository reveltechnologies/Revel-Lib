package com.reveltechnologies.revel_lib.api.data;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class DataTag {
    private final Map<String, Object> values = new LinkedHashMap<>();

    public void putInt(String key, int value) {
        values.put(Objects.requireNonNull(key, "key"), value);
    }

    public int getInt(String key, int defaultValue) {
        Object v = values.get(key);
        return v instanceof Number n ? n.intValue() : defaultValue;
    }

    public int getInt(String key) {
        return getInt(key, 0);
    }

    public void putLong(String key, long value) {
        values.put(Objects.requireNonNull(key, "key"), value);
    }

    public long getLong(String key, long defaultValue) {
        Object v = values.get(key);
        return v instanceof Number n ? n.longValue() : defaultValue;
    }

    public long getLong(String key) {
        return getLong(key, 0L);
    }

    public void putFloat(String key, float value) {
        values.put(Objects.requireNonNull(key, "key"), value);
    }

    public float getFloat(String key, float defaultValue) {
        Object v = values.get(key);
        return v instanceof Number n ? n.floatValue() : defaultValue;
    }

    public float getFloat(String key) {
        return getFloat(key, 0f);
    }

    public void putDouble(String key, double value) {
        values.put(Objects.requireNonNull(key, "key"), value);
    }

    public double getDouble(String key, double defaultValue) {
        Object v = values.get(key);
        return v instanceof Number n ? n.doubleValue() : defaultValue;
    }

    public double getDouble(String key) {
        return getDouble(key, 0.0);
    }

    public void putBoolean(String key, boolean value) {
        values.put(Objects.requireNonNull(key, "key"), value);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        Object v = values.get(key);
        return v instanceof Boolean b ? b : defaultValue;
    }

    public boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    public void putString(String key, String value) {
        values.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(value, "value"));
    }

    public String getString(String key, String defaultValue) {
        Object v = values.get(key);
        return v instanceof String s ? s : defaultValue;
    }

    public String getString(String key) {
        return getString(key, "");
    }

    public void putTag(String key, DataTag tag) {
        values.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(tag, "tag"));
    }

    public DataTag getTag(String key) {
        Object v = values.get(key);
        return v instanceof DataTag t ? t : new DataTag();
    }

    public void putUuid(String key, UUID value) {
        values.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(value, "value").toString());
    }

    public UUID getUuid(String key) {
        Object v = values.get(key);
        if (v instanceof UUID u) {
            return u;
        }
        if (v instanceof String s && !s.isBlank()) {
            try {
                return UUID.fromString(s);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    public void putBlockPos(String key, BlockPos pos) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(pos, "pos");
        DataTag tag = new DataTag();
        tag.putInt("x", pos.x());
        tag.putInt("y", pos.y());
        tag.putInt("z", pos.z());
        values.put(key, tag);
    }

    public BlockPos getBlockPos(String key) {
        Object v = values.get(key);
        if (v instanceof DataTag t && t.contains("x") && t.contains("y") && t.contains("z")) {
            return new BlockPos(t.getInt("x"), t.getInt("y"), t.getInt("z"));
        }
        return null;
    }

    public void putResourceId(String key, ResourceId id) {
        values.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(id, "id").toString());
    }

    public ResourceId getResourceId(String key) {
        Object v = values.get(key);
        if (v instanceof ResourceId id) {
            return id;
        }
        if (v instanceof String s && !s.isBlank()) {
            return ResourceId.parse(s);
        }
        return null;
    }

    public void putStringList(String key, List<String> list) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(list, "list");
        values.put(key, new ArrayList<>(list));
    }

    public List<String> getStringList(String key) {
        Object v = values.get(key);
        if (v instanceof List<?> list) {
            List<String> out = new ArrayList<>(list.size());
            for (Object item : list) {
                if (item instanceof String s) {
                    out.add(s);
                }
            }
            return Collections.unmodifiableList(out);
        }
        return List.of();
    }

    public void putTagList(String key, List<DataTag> list) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(list, "list");
        List<DataTag> copies = new ArrayList<>(list.size());
        for (DataTag tag : list) {
            copies.add(Objects.requireNonNull(tag, "tag").copy());
        }
        values.put(key, copies);
    }

    public List<DataTag> getTagList(String key) {
        Object v = values.get(key);
        if (v instanceof List<?> list) {
            List<DataTag> out = new ArrayList<>(list.size());
            for (Object item : list) {
                if (item instanceof DataTag t) {
                    out.add(t);
                }
            }
            return Collections.unmodifiableList(out);
        }
        return List.of();
    }

    public DataTag copy() {
        DataTag clone = new DataTag();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String k = entry.getKey();
            Object v = entry.getValue();
            if (v instanceof DataTag t) {
                clone.values.put(k, t.copy());
            } else if (v instanceof List<?> list) {
                List<Object> copiedList = new ArrayList<>(list.size());
                for (Object item : list) {
                    if (item instanceof DataTag dt) {
                        copiedList.add(dt.copy());
                    } else {
                        copiedList.add(item);
                    }
                }
                clone.values.put(k, copiedList);
            } else {
                clone.values.put(k, v);
            }
        }
        return clone;
    }

    public boolean contains(String key) {
        return values.containsKey(key);
    }

    public void remove(String key) {
        values.remove(key);
    }

    public Set<String> keys() {
        return Collections.unmodifiableSet(values.keySet());
    }

    public Map<String, Object> asMap() {
        return Collections.unmodifiableMap(values);
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DataTag other)) {
            return false;
        }
        return Objects.equals(this.values, other.values);
    }

    @Override
    public int hashCode() {
        return this.values.hashCode();
    }
}
