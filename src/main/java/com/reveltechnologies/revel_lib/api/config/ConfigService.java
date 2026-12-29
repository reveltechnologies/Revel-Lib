package com.reveltechnologies.revel_lib.api.config;

import java.util.Objects;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public interface ConfigService {
    ConfigService INSTANCE = ServiceLoader.load(ConfigService.class)
            .findFirst()
            .orElseGet(InMemoryConfigService::new);

    void register(String modId, ConfigSpec spec);

    default void register(String modId, ConfigSpec spec, Runnable onReload) {
        register(modId, spec);
        if (onReload != null) {
            addReloadListener(modId, onReload);
        }
    }

    default void addReloadListener(String modId, Runnable listener) {
    }

    default void reload(String modId) {
    }

    /**
     * Allows a mod to opt out of Revel Lib automatically registering its default
     * Mods-menu config screen ({@code RevelConfigScreen}). Defaults to {@code true}.
     */
    default void setAutoConfigScreenEnabled(String modId, boolean enabled) {
    }

    default boolean isAutoConfigScreenEnabled(String modId) {
        return true;
    }

    final class InMemoryConfigService implements ConfigService {
        private final ConcurrentHashMap<String, CopyOnWriteArrayList<Runnable>> listeners = new ConcurrentHashMap<>();

        @Override
        public void register(String modId, ConfigSpec spec) {
            Objects.requireNonNull(modId, "modId");
            Objects.requireNonNull(spec, "spec");
        }

        @Override
        public void addReloadListener(String modId, Runnable listener) {
            Objects.requireNonNull(modId, "modId");
            Objects.requireNonNull(listener, "listener");
            listeners.computeIfAbsent(modId, ignored -> new CopyOnWriteArrayList<>()).add(listener);
        }

        @Override
        public void reload(String modId) {
            CopyOnWriteArrayList<Runnable> list = listeners.get(modId);
            if (list != null) {
                for (Runnable r : list) {
                    r.run();
                }
            }
        }
    }
}
