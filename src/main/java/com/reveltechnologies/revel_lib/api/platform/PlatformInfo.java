package com.reveltechnologies.revel_lib.api.platform;

import java.nio.file.Path;
import java.util.Optional;
import java.util.ServiceLoader;

public interface PlatformInfo {
    PlatformInfo INSTANCE = ServiceLoader.load(PlatformInfo.class)
            .findFirst()
            .orElse(new PlatformInfo() {});

    default String loaderName() {
        return "unknown";
    }

    default String minecraftVersion() {
        return "unknown";
    }

    default boolean isModLoaded(String modId) {
        return false;
    }

    default Optional<String> getModVersion(String modId) {
        return Optional.empty();
    }

    default boolean isDevelopmentEnvironment() {
        return false;
    }

    default boolean isClient() {
        return false;
    }

    default Path configDirectory() {
        return Path.of("config");
    }

    default Path gameDirectory() {
        return Path.of(".");
    }
}
