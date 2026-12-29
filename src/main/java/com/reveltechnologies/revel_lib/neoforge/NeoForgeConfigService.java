package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.config.ConfigService;
import com.reveltechnologies.revel_lib.api.config.ConfigSide;
import com.reveltechnologies.revel_lib.api.config.ConfigSpec;
import com.reveltechnologies.revel_lib.api.config.ConfigValue;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class NeoForgeConfigService implements ConfigService {
    private static final ConcurrentHashMap<String, CopyOnWriteArrayList<ConfigSpec>> SPECS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, CopyOnWriteArrayList<Runnable>> LISTENERS = new ConcurrentHashMap<>();
    private static final Set<String> DISABLED_CONFIG_SCREENS = ConcurrentHashMap.newKeySet();

    @Override
    public void register(String modId, ConfigSpec spec) {
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(spec, "spec");
        SPECS.computeIfAbsent(modId, k -> new CopyOnWriteArrayList<>()).add(spec);
        loadOrCreate(modId, spec);
    }

    @Override
    public void addReloadListener(String modId, Runnable listener) {
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(listener, "listener");
        LISTENERS.computeIfAbsent(modId, k -> new CopyOnWriteArrayList<>()).add(listener);
    }

    @Override
    public void reload(String modId) {
        CopyOnWriteArrayList<ConfigSpec> list = SPECS.get(modId);
        if (list != null) {
            for (ConfigSpec spec : list) {
                loadOrCreate(modId, spec);
            }
        }
        CopyOnWriteArrayList<Runnable> callbacks = LISTENERS.get(modId);
        if (callbacks != null) {
            for (Runnable r : callbacks) {
                r.run();
            }
        }
    }

    @Override
    public void setAutoConfigScreenEnabled(String modId, boolean enabled) {
        Objects.requireNonNull(modId, "modId");
        if (enabled) {
            DISABLED_CONFIG_SCREENS.remove(modId);
        } else {
            DISABLED_CONFIG_SCREENS.add(modId);
        }
    }

    @Override
    public boolean isAutoConfigScreenEnabled(String modId) {
        return isAutoScreenEnabled(modId);
    }

    public static boolean isAutoScreenEnabled(String modId) {
        return !DISABLED_CONFIG_SCREENS.contains(modId);
    }

    public static Set<String> getRegisteredModIds() {
        return Set.copyOf(SPECS.keySet());
    }

    public static List<ConfigSpec> getSpecs(String modId) {
        CopyOnWriteArrayList<ConfigSpec> list = SPECS.get(modId);
        return list == null ? List.of() : List.copyOf(list);
    }

    public static void save(String modId, ConfigSpec spec) {
        Path path = fileFor(modId, spec);
        Properties props = new Properties();
        for (ConfigSpec.Entry entry : spec.entries()) {
            ConfigValue<?> value = entry.value();
            props.setProperty(value.path(), serializeValue(value.get()));
        }
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                props.store(writer, modId + " " + spec.side().name().toLowerCase(Locale.ROOT) + " config");
            }
        } catch (IOException ignored) {
        }
        CopyOnWriteArrayList<Runnable> callbacks = LISTENERS.get(modId);
        if (callbacks != null) {
            for (Runnable r : callbacks) {
                r.run();
            }
        }
    }

    private static Path fileFor(String modId, ConfigSpec spec) {
        String custom = spec.fileName();
        if (custom != null && !custom.isBlank()) {
            String safe = Path.of(custom.trim()).getFileName().toString();
            if (!safe.isEmpty()) {
                return FMLPaths.CONFIGDIR.get().resolve(safe);
            }
        }
        return FMLPaths.CONFIGDIR.get().resolve(modId + "-" + spec.side().name().toLowerCase(Locale.ROOT) + ".properties");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void loadOrCreate(String modId, ConfigSpec spec) {
        Path path = fileFor(modId, spec);
        Properties props = new Properties();
        boolean dirty = !Files.isRegularFile(path);
        if (!dirty) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException ignored) {
                dirty = true;
            }
        }

        for (ConfigSpec.Entry entry : spec.entries()) {
            ConfigValue value = entry.value();
            String raw = props.getProperty(value.path());
            if (raw == null) {
                props.setProperty(value.path(), serializeValue(value.defaultValue()));
                value.reset();
                dirty = true;
                continue;
            }
            Object def = value.defaultValue();
            try {
                if (def instanceof Boolean) {
                    value.set(Boolean.parseBoolean(raw.trim()));
                } else if (def instanceof Integer) {
                    int parsed = Integer.parseInt(raw.trim());
                    if (entry.range() != null) {
                        int min = ((Number) entry.range().min()).intValue();
                        int max = ((Number) entry.range().max()).intValue();
                        parsed = Math.max(min, Math.min(max, parsed));
                    }
                    value.set(parsed);
                } else if (def instanceof Long) {
                    long parsed = Long.parseLong(raw.trim());
                    if (entry.range() != null) {
                        long min = ((Number) entry.range().min()).longValue();
                        long max = ((Number) entry.range().max()).longValue();
                        parsed = Math.max(min, Math.min(max, parsed));
                    }
                    value.set(parsed);
                } else if (def instanceof Double) {
                    double parsed = Double.parseDouble(raw.trim());
                    if (entry.range() != null) {
                        double min = ((Number) entry.range().min()).doubleValue();
                        double max = ((Number) entry.range().max()).doubleValue();
                        parsed = Math.max(min, Math.min(max, parsed));
                    }
                    value.set(parsed);
                } else if (def instanceof String) {
                    value.set(raw);
                } else if (def instanceof List) {
                    if (raw.isBlank()) {
                        value.set(List.of());
                    } else {
                        value.set(Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
                    }
                } else if (def instanceof Enum<?> enumDef) {
                    value.set(Enum.valueOf(enumDef.getDeclaringClass(), raw.trim()));
                }
            } catch (Exception ignored) {
                value.reset();
                props.setProperty(value.path(), serializeValue(def));
                dirty = true;
            }
        }

        if (dirty) {
            try {
                Files.createDirectories(path.getParent());
                try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    props.store(writer, modId + " " + spec.side().name().toLowerCase(Locale.ROOT) + " config");
                }
            } catch (IOException ignored) {
            }
        }
    }

    private static String serializeValue(Object value) {
        if (value instanceof List<?> list) {
            return String.join(",", list.stream().map(String::valueOf).toList());
        }
        return String.valueOf(value);
    }
}
