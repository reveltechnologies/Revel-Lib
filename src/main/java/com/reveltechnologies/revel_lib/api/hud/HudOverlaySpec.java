package com.reveltechnologies.revel_lib.api.hud;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
public final class HudOverlaySpec {
    public record HudLine(String text, int colorRgb) {
        public HudLine {
            Objects.requireNonNull(text, "text");
            colorRgb = colorRgb & 0xFFFFFF;
        }
    }

    public record HudBar(String label, float ratio, int fillColorRgb) {
        public HudBar {
            Objects.requireNonNull(label, "label");
            ratio = Math.max(0.0f, Math.min(1.0f, ratio));
            fillColorRgb = fillColorRgb & 0xFFFFFF;
        }
    }

    public record WireframeHighlight(BlockPos pos, int colorRgb, float alpha, boolean throughWalls) {
        public WireframeHighlight {
            Objects.requireNonNull(pos, "pos");
            colorRgb = colorRgb & 0xFFFFFF;
            alpha = Math.max(0.0f, Math.min(1.0f, alpha));
        }
    }

    private final String title;
    private final int accentColorRgb;
    private final List<HudLine> lines;
    private final List<HudBar> bars;
    private final List<WireframeHighlight> highlights;
    private final ResourceId ambientSoundId;
    private final float ambientVolume;
    private final float ambientPitch;
    private final ResourceId triggerSoundId;
    private final float triggerVolume;
    private final float triggerPitch;
    private final boolean triggerActive;

    private HudOverlaySpec(Builder builder) {
        this.title = builder.title;
        this.accentColorRgb = builder.accentColorRgb;
        this.lines = List.copyOf(builder.lines);
        this.bars = List.copyOf(builder.bars);
        this.highlights = List.copyOf(builder.highlights);
        this.ambientSoundId = builder.ambientSoundId;
        this.ambientVolume = builder.ambientVolume;
        this.ambientPitch = builder.ambientPitch;
        this.triggerSoundId = builder.triggerSoundId;
        this.triggerVolume = builder.triggerVolume;
        this.triggerPitch = builder.triggerPitch;
        this.triggerActive = builder.triggerActive;
    }

    public static Builder builder(String title) {
        return new Builder(title);
    }

    public String title() {
        return title;
    }

    public int accentColorRgb() {
        return accentColorRgb;
    }

    public List<HudLine> lines() {
        return lines;
    }

    public List<HudBar> bars() {
        return bars;
    }

    public List<WireframeHighlight> highlights() {
        return highlights;
    }

    public ResourceId ambientSoundId() {
        return ambientSoundId;
    }

    public float ambientVolume() {
        return ambientVolume;
    }

    public float ambientPitch() {
        return ambientPitch;
    }

    public ResourceId triggerSoundId() {
        return triggerSoundId;
    }

    public float triggerVolume() {
        return triggerVolume;
    }

    public float triggerPitch() {
        return triggerPitch;
    }

    public boolean triggerActive() {
        return triggerActive;
    }

    public static final class Builder {
        private final String title;
        private int accentColorRgb = 0x66E0FF;
        private final List<HudLine> lines = new ArrayList<>();
        private final List<HudBar> bars = new ArrayList<>();
        private final List<WireframeHighlight> highlights = new ArrayList<>();
        private ResourceId ambientSoundId;
        private float ambientVolume = 0.12f;
        private float ambientPitch = 1.0f;
        private ResourceId triggerSoundId;
        private float triggerVolume = 0.35f;
        private float triggerPitch = 1.0f;
        private boolean triggerActive = false;

        public Builder(String title) {
            this.title = Objects.requireNonNull(title, "title");
        }

        public Builder accentColor(int colorRgb) {
            this.accentColorRgb = colorRgb & 0xFFFFFF;
            return this;
        }

        public Builder addLine(String text, int colorRgb) {
            this.lines.add(new HudLine(text, colorRgb));
            return this;
        }

        public Builder addBar(String label, float ratio, int fillColorRgb) {
            this.bars.add(new HudBar(label, ratio, fillColorRgb));
            return this;
        }

        public Builder addHighlight(BlockPos pos, int colorRgb, float alpha, boolean throughWalls) {
            this.highlights.add(new WireframeHighlight(pos, colorRgb, alpha, throughWalls));
            return this;
        }

        public Builder ambientSound(ResourceId soundId, float volume, float pitch) {
            this.ambientSoundId = soundId;
            this.ambientVolume = volume;
            this.ambientPitch = pitch;
            return this;
        }

        public Builder triggerSound(ResourceId soundId, float volume, float pitch) {
            this.triggerSoundId = soundId;
            this.triggerVolume = volume;
            this.triggerPitch = pitch;
            return this;
        }

        public Builder triggerActive(boolean triggerActive) {
            this.triggerActive = triggerActive;
            return this;
        }

        public HudOverlaySpec build() {
            return new HudOverlaySpec(this);
        }
    }
}
