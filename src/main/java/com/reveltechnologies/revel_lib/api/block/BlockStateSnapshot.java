package com.reveltechnologies.revel_lib.api.block;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public final class BlockStateSnapshot {
    private final Map<String, Object> values;

    public BlockStateSnapshot(Map<String, Object> values) {
        this.values = Collections.unmodifiableMap(Objects.requireNonNull(values, "values"));
    }

    @SuppressWarnings("unchecked")
    public <T> T get(BlockStateProperty<T> property) {
        Object val = values.get(property.name());
        return val != null ? (T) val : property.defaultValue();
    }

    public boolean getBoolean(String name) {
        Object val = values.get(name);
        return val instanceof Boolean b && b;
    }

    public int getInt(String name) {
        Object val = values.get(name);
        return val instanceof Number n ? n.intValue() : 0;
    }

    public Map<String, Object> asMap() {
        return values;
    }
}
