package com.reveltechnologies.revel_lib.api.hud;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Declarative specification for a minimal, context-sensitive HUD overlay with optional
 * through-wall block wireframe highlights and subtle scanning audio cues.
 */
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
    private final ResourceId lockAlertSoundId;
    private final float alertVolume;
    private final float alertPitch;
    private final boolean hasWarning;

    private HudOverlaySpec(Builder builder) {
        this.title = builder.title;
        this.accentColorRgb = builder.accentColorRgb;
        this.lines = List.copyOf(builder.lines);
        this.bars = List.copyOf(builder.bars);
        this.highlights = List.copyOf(builder.highlights);
        this.ambientSoundId = builder.ambientSoundId;
        this.ambientVolume = builder.ambientVolume;
        this.ambientPitch = builder.ambientPitch;
        this.lockAlertSoundId = builder.lockAlertSoundId;
        this.alertVolume = builder.alertVolume;
        this.alertPitch = builder.alertPitch;
        this.hasWarning = builder.hasWarning;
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

    public ResourceId lockAlertSoundId() {
        return lockAlertSoundId;
    }

    public float alertVolume() {
        return alertVolume;
    }

    public float alertPitch() {
        return alertPitch;
    }

    public boolean hasWarning() {
        return hasWarning;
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
        private ResourceId lockAlertSoundId;
        private float alertVolume = 0.35f;
        private float alertPitch = 1.0f;
        private boolean hasWarning = false;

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

        public Builder lockAlertSound(ResourceId soundId, float volume, float pitch) {
            this.lockAlertSoundId = soundId;
            this.alertVolume = volume;
            this.alertPitch = pitch;
            return this;
        }

        public Builder hasWarning(boolean hasWarning) {
            this.hasWarning = hasWarning;
            return this;
        }

        public HudOverlaySpec build() {
            return new HudOverlaySpec(this);
        }
    }
}
