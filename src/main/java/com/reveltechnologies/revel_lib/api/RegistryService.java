package com.reveltechnologies.revel_lib.api;

import java.util.ServiceLoader;

public interface RegistryService {
    RegistryService INSTANCE = ServiceLoader.load(RegistryService.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No platform RegistryService implementation found!"));

    void registerItem(String modId, String name, ItemSettings settings);
}
