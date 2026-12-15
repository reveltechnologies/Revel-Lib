package com.reveltechnologies.revel_lib.api;

public record ItemSettings(int maxStackSize, boolean fireResistant) {
    public static ItemSettings defaults() {
        return new ItemSettings(64, false);
    }
}
