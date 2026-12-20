package com.reveltechnologies.revel_lib.api.item;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Dynamic item tooltip line composed of colored text segments, including built-in helpers for
 * rendering segmented energy bars (e.g. {@code [||||||||||||||||||||||||||||||] 80%}).
 */
public final class ItemTooltipLine {
    public record Segment(String text, int colorRgb) {
        public Segment {
            Objects.requireNonNull(text, "text");
        }
    }

    private static final int COLOR_BRACKET = 0x6A788E;
    private static final int COLOR_UNFILLED = 0x384252;
    private static final int COLOR_READOUT = 0xA8C8E8;

    private final List<Segment> segments;

    private ItemTooltipLine(List<Segment> segments) {
        this.segments = List.copyOf(segments);
    }

    public static ItemTooltipLine of(String text, int colorRgb) {
        return new ItemTooltipLine(List.of(new Segment(text, colorRgb)));
    }

    public static ItemTooltipLine segmented(List<Segment> segments) {
        return new ItemTooltipLine(Objects.requireNonNull(segments, "segments"));
    }

    public static ItemTooltipLine segmented(Segment... segments) {
        return new ItemTooltipLine(List.of(Objects.requireNonNull(segments, "segments")));
    }

    /**
     * Builds a color-coded segmented energy bar line:
     * {@code [||||||||||||||||||||||||||||||] 100%}.
     */
    public static ItemTooltipLine energyBar(long stored, long capacity, int barWidth) {
        int width = Math.max(1, barWidth);
        long safeCap = Math.max(0L, capacity);
        long clamped = safeCap > 0L ? Math.max(0L, Math.min(safeCap, stored)) : 0L;
        double ratio = safeCap > 0L ? (double) clamped / (double) safeCap : 0.0;
        int filled = (int) Math.round(ratio * width);
        if (clamped > 0L && filled == 0) {
            filled = 1;
        }
        int unfilled = width - filled;
        int pct = (int) Math.round(ratio * 100.0);

        int filledColor;
        if (ratio < 0.20) {
            filledColor = 0xFF4444;
        } else if (ratio < 0.50) {
            filledColor = 0xFFAA33;
        } else if (ratio < 0.85) {
            filledColor = 0x3CCDFF;
        } else {
            filledColor = 0x44FF99;
        }

        return segmented(
                new Segment("[", COLOR_BRACKET),
                new Segment("|".repeat(filled), filledColor),
                new Segment("|".repeat(unfilled), COLOR_UNFILLED),
                new Segment("] ", COLOR_BRACKET),
                new Segment(pct + "%", filledColor)
        );
    }

    /**
     * Builds a compact numeric readout line: {@code Energy: 8,000 / 10,000 E}.
     */
    public static ItemTooltipLine energyReadout(long stored, long capacity) {
        long safeCap = Math.max(0L, capacity);
        long clamped = safeCap > 0L ? Math.max(0L, Math.min(safeCap, stored)) : 0L;
        return of("Energy: " + formatCompact(clamped) + " / " + formatCompact(safeCap) + " E", COLOR_READOUT);
    }

    public List<Segment> segments() {
        return segments;
    }

    private static String formatCompact(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
