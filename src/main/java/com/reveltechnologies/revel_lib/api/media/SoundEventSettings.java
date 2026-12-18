package com.reveltechnologies.revel_lib.api.media;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Configuration for registering a custom sound event.
 */
public final class SoundEventSettings {
    private final String subtitleKey;
    private final Float fixedRange;
    private final boolean stream;
    private final int attenuationDistance;
    private final List<ResourceId> soundFiles;

    private SoundEventSettings(Builder builder) {
        this.subtitleKey = builder.subtitleKey;
        this.fixedRange = builder.fixedRange;
        this.stream = builder.stream;
        this.attenuationDistance = builder.attenuationDistance;
        this.soundFiles = List.copyOf(builder.soundFiles);
    }

    public static SoundEventSettings defaults() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public String subtitleKey() {
        return subtitleKey;
    }

    /**
     * Optional fixed range in blocks. When {@code null}, variable range is used.
     */
    public Float fixedRange() {
        return fixedRange;
    }

    public boolean stream() {
        return stream;
    }

    public int attenuationDistance() {
        return attenuationDistance;
    }

    /**
     * Sound file identifiers (without {@code .ogg}) referenced in {@code sounds.json}.
     */
    public List<ResourceId> soundFiles() {
        return soundFiles;
    }

    public static final class Builder {
        private String subtitleKey;
        private Float fixedRange;
        private boolean stream;
        private int attenuationDistance = 16;
        private final List<ResourceId> soundFiles = new ArrayList<>();

        public Builder subtitleKey(String subtitleKey) {
            this.subtitleKey = subtitleKey;
            return this;
        }

        public Builder fixedRange(float range) {
            if (range <= 0f) {
                throw new IllegalArgumentException("fixedRange must be > 0");
            }
            this.fixedRange = range;
            return this;
        }

        public Builder stream(boolean stream) {
            this.stream = stream;
            return this;
        }

        public Builder attenuationDistance(int distance) {
            if (distance <= 0) {
                throw new IllegalArgumentException("attenuationDistance must be > 0");
            }
            this.attenuationDistance = distance;
            return this;
        }

        public Builder addSoundFile(ResourceId soundFile) {
            this.soundFiles.add(Objects.requireNonNull(soundFile, "soundFile"));
            return this;
        }

        public Builder soundFiles(List<ResourceId> soundFiles) {
            this.soundFiles.clear();
            if (soundFiles != null) {
                soundFiles.forEach(this::addSoundFile);
            }
            return this;
        }

        public SoundEventSettings build() {
            return new SoundEventSettings(this);
        }
    }
}
