package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.Direction;

import java.util.List;
import java.util.Objects;

public final class BlockStateProperty<T> {
    public enum Kind {
        BOOLEAN,
        INTEGER,
        DIRECTION,
        ENUM
    }

    private final String name;
    private final Kind kind;
    private final T defaultValue;
    private final List<T> allowedValues;

    private BlockStateProperty(String name, Kind kind, T defaultValue, List<T> allowedValues) {
        this.name = Objects.requireNonNull(name, "name");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.allowedValues = List.copyOf(allowedValues);
    }

    public static BlockStateProperty<Boolean> bool(String name, boolean defaultValue) {
        return new BlockStateProperty<>(name, Kind.BOOLEAN, defaultValue, List.of(Boolean.FALSE, Boolean.TRUE));
    }

    public static BlockStateProperty<Integer> integer(String name, int min, int max, int defaultValue) {
        if (min > max) {
            throw new IllegalArgumentException("min must be <= max");
        }
        if (defaultValue < min || defaultValue > max) {
            throw new IllegalArgumentException("defaultValue out of range");
        }
        List<Integer> values = new java.util.ArrayList<>(max - min + 1);
        for (int i = min; i <= max; i++) {
            values.add(i);
        }
        return new BlockStateProperty<>(name, Kind.INTEGER, defaultValue, values);
    }

    public static BlockStateProperty<Direction> direction(String name, Direction defaultValue, Direction... allowed) {
        List<Direction> values = allowed == null || allowed.length == 0 ? List.of(Direction.values()) : List.of(allowed);
        if (!values.contains(defaultValue)) {
            throw new IllegalArgumentException("defaultValue not in allowed directions");
        }
        return new BlockStateProperty<>(name, Kind.DIRECTION, defaultValue, values);
    }

    public static BlockStateProperty<Direction> horizontalFacing(String name) {
        return direction(name, Direction.NORTH, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);
    }

    public static <E extends Enum<E>> BlockStateProperty<E> ofEnum(String name, Class<E> enumClass, E defaultValue) {
        Objects.requireNonNull(enumClass, "enumClass");
        return new BlockStateProperty<>(name, Kind.ENUM, defaultValue, List.of(enumClass.getEnumConstants()));
    }

    public String name() {
        return name;
    }

    public Kind kind() {
        return kind;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public List<T> allowedValues() {
        return allowedValues;
    }
}
