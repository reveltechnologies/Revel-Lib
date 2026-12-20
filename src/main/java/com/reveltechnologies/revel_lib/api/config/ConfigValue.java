package com.reveltechnologies.revel_lib.api.config;

import java.util.Objects;
import java.util.function.Supplier;

public final class ConfigValue<T> implements Supplier<T> {
    private final String path;
    private final T defaultValue;
    private final String comment;
    private volatile T value;

    public ConfigValue(String path, T defaultValue, String comment) {
        this.path = Objects.requireNonNull(path, "path");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.comment = comment;
        this.value = defaultValue;
    }

    public String path() {
        return path;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public String comment() {
        return comment;
    }

    @Override
    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public void reset() {
        this.value = defaultValue;
    }
}
