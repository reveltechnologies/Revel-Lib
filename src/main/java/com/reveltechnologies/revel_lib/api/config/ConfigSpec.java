package com.reveltechnologies.revel_lib.api.config;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ConfigSpec {
    public record Range<N extends Number & Comparable<N>>(N min, N max) {
        public Range {
            Objects.requireNonNull(min, "min");
            Objects.requireNonNull(max, "max");
            if (min.compareTo(max) > 0) {
                throw new IllegalArgumentException("min must be <= max");
            }
        }
    }

    public record Entry(ConfigValue<?> value, Range<?> range) {
    }

    private final ConfigSide side;
    private final List<Entry> entries;
    private final Map<String, String> sectionComments;
    private final String fileName;
    private final Map<String, String> entryLabels;
    private final Map<String, String> sectionLabels;

    private ConfigSpec(
            ConfigSide side,
            List<Entry> entries,
            Map<String, String> sectionComments,
            String fileName,
            Map<String, String> entryLabels,
            Map<String, String> sectionLabels
    ) {
        this.side = Objects.requireNonNull(side, "side");
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        this.sectionComments = Collections.unmodifiableMap(new LinkedHashMap<>(sectionComments));
        this.fileName = fileName;
        this.entryLabels = Collections.unmodifiableMap(new LinkedHashMap<>(entryLabels));
        this.sectionLabels = Collections.unmodifiableMap(new LinkedHashMap<>(sectionLabels));
    }

    public ConfigSide side() {
        return side;
    }

    public List<Entry> entries() {
        return entries;
    }

    public Map<String, String> sectionComments() {
        return sectionComments;
    }

    public String sectionComment(String section) {
        return sectionComments.get(section);
    }

    /**
     * Optional custom config file name inside {@code config/}. Returns {@code null}
     * to use the default {@code <modId>-<side>.properties}.
     */
    public String fileName() {
        return fileName;
    }

    public Map<String, String> entryLabels() {
        return entryLabels;
    }

    public String entryLabel(String path) {
        return entryLabels.get(path);
    }

    public Map<String, String> sectionLabels() {
        return sectionLabels;
    }

    public String sectionLabel(String section) {
        return sectionLabels.get(section);
    }

    public static Builder builder(ConfigSide side) {
        return new Builder(side);
    }

    public static final class Builder {
        private final ConfigSide side;
        private final Deque<String> sectionStack = new ArrayDeque<>();
        private final List<Entry> entries = new ArrayList<>();
        private final Map<String, String> sectionComments = new LinkedHashMap<>();
        private final Map<String, String> entryLabels = new LinkedHashMap<>();
        private final Map<String, String> sectionLabels = new LinkedHashMap<>();
        private String fileName;
        private String pendingComment;
        private String pendingLabel;

        public Builder(ConfigSide side) {
            this.side = Objects.requireNonNull(side, "side");
        }

        public Builder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public Builder label(String displayName) {
            this.pendingLabel = displayName;
            return this;
        }

        public Builder sectionLabel(String section, String displayName) {
            Objects.requireNonNull(section, "section");
            Objects.requireNonNull(displayName, "displayName");
            sectionLabels.put(section, displayName);
            return this;
        }

        public Builder push(String section) {
            sectionStack.addLast(Objects.requireNonNull(section, "section"));
            String fullSection = String.join(".", sectionStack);
            if (pendingComment != null) {
                sectionComments.put(fullSection, consumeComment());
            }
            if (pendingLabel != null) {
                sectionLabels.put(fullSection, consumeLabel());
            }
            return this;
        }

        public Builder push(String section, String comment) {
            return comment(comment).push(section);
        }

        public Builder pop() {
            if (!sectionStack.isEmpty()) {
                sectionStack.removeLast();
            }
            return this;
        }

        public Builder comment(String comment) {
            this.pendingComment = comment;
            return this;
        }

        public ConfigValue<Boolean> defineBoolean(String key, boolean defaultValue) {
            return addEntry(new ConfigValue<>(fullPath(key), defaultValue, consumeComment()), null);
        }

        public ConfigValue<Integer> defineInt(String key, int defaultValue, int min, int max) {
            return addEntry(new ConfigValue<>(fullPath(key), defaultValue, consumeComment()), new Range<>(min, max));
        }

        public ConfigValue<Long> defineLong(String key, long defaultValue, long min, long max) {
            return addEntry(new ConfigValue<>(fullPath(key), defaultValue, consumeComment()), new Range<>(min, max));
        }

        public ConfigValue<Double> defineDouble(String key, double defaultValue, double min, double max) {
            return addEntry(new ConfigValue<>(fullPath(key), defaultValue, consumeComment()), new Range<>(min, max));
        }

        public ConfigValue<String> defineString(String key, String defaultValue) {
            return addEntry(new ConfigValue<>(fullPath(key), Objects.requireNonNull(defaultValue, "defaultValue"), consumeComment()), null);
        }

        public ConfigValue<List<String>> defineStringList(String key, List<String> defaultValue) {
            return addEntry(new ConfigValue<>(fullPath(key), List.copyOf(Objects.requireNonNull(defaultValue, "defaultValue")), consumeComment()), null);
        }

        public <E extends Enum<E>> ConfigValue<E> defineEnum(String key, E defaultValue) {
            return addEntry(new ConfigValue<>(fullPath(key), Objects.requireNonNull(defaultValue, "defaultValue"), consumeComment()), null);
        }

        public ConfigSpec build() {
            return new ConfigSpec(side, entries, sectionComments, fileName, entryLabels, sectionLabels);
        }

        private String fullPath(String key) {
            Objects.requireNonNull(key, "key");
            if (sectionStack.isEmpty()) {
                return key;
            }
            return String.join(".", sectionStack) + "." + key;
        }

        private String consumeComment() {
            String c = pendingComment;
            pendingComment = null;
            return c;
        }

        private String consumeLabel() {
            String l = pendingLabel;
            pendingLabel = null;
            return l;
        }

        private <T> ConfigValue<T> addEntry(ConfigValue<T> value, Range<?> range) {
            if (pendingLabel != null) {
                entryLabels.put(value.path(), consumeLabel());
            }
            entries.add(new Entry(value, range));
            return value;
        }
    }
}
