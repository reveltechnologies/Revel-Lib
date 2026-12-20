package com.reveltechnologies.revel_lib.api.item;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class ItemTooltipLine {
    public record Segment(String text, int colorRgb) {
        public Segment {
            Objects.requireNonNull(text, "text");
        }
    }

    private static final int COLOR_BRACKET = 0x6A788E;
    private static final int COLOR_UNFILLED = 0x384252;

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

    public static ItemTooltipLine progressBar(long value, long max, int barWidth, int filledColorRgb, int emptyColorRgb) {
        int width = Math.max(1, barWidth);
        long safeMax = Math.max(0L, max);
        long clamped = safeMax > 0L ? Math.max(0L, Math.min(safeMax, value)) : 0L;
        double ratio = safeMax > 0L ? (double) clamped / (double) safeMax : 0.0;
        int filled = (int) Math.round(ratio * width);
        if (clamped > 0L && filled == 0) {
            filled = 1;
        }
        int unfilled = width - filled;
        int pct = (int) Math.round(ratio * 100.0);

        return segmented(
                new Segment("[", COLOR_BRACKET),
                new Segment("|".repeat(filled), filledColorRgb & 0xFFFFFF),
                new Segment("|".repeat(unfilled), emptyColorRgb & 0xFFFFFF),
                new Segment("] ", COLOR_BRACKET),
                new Segment(pct + "%", filledColorRgb & 0xFFFFFF)
        );
    }

    public static ItemTooltipLine progressBar(long value, long max, int barWidth) {
        long safeMax = Math.max(0L, max);
        long clamped = safeMax > 0L ? Math.max(0L, Math.min(safeMax, value)) : 0L;
        double ratio = safeMax > 0L ? (double) clamped / (double) safeMax : 0.0;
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
        return progressBar(clamped, safeMax, barWidth, filledColor, COLOR_UNFILLED);
    }

    public static ItemTooltipLine resourceReadout(String label, long value, long max, String unit, int colorRgb) {
        long safeMax = Math.max(0L, max);
        long clamped = safeMax > 0L ? Math.max(0L, Math.min(safeMax, value)) : 0L;
        String suffix = (unit == null || unit.isEmpty()) ? "" : " " + unit;
        return of(label + ": " + formatCompact(clamped) + " / " + formatCompact(safeMax) + suffix, colorRgb & 0xFFFFFF);
    }

    public List<Segment> segments() {
        return segments;
    }

    private static String formatCompact(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
