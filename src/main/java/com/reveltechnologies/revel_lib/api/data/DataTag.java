package com.reveltechnologies.revel_lib.api.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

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
}
