package com.reveltechnologies.revel_lib.api.item;

import java.util.Objects;

public record ItemResourceSpec(
        String dataKey,
        long maxCapacity,
        long craftCost,
        int barColorRgb
) {
    public ItemResourceSpec {
        Objects.requireNonNull(dataKey, "dataKey");
        if (dataKey.isBlank()) {
            throw new IllegalArgumentException("dataKey must not be blank");
        }
        if (maxCapacity < 0L) {
            throw new IllegalArgumentException("maxCapacity must be >= 0");
        }
        if (craftCost < 0L) {
            throw new IllegalArgumentException("craftCost must be >= 0");
        }
        barColorRgb = barColorRgb & 0xFFFFFF;
    }

    public static Builder builder(String dataKey) {
        return new Builder(dataKey);
    }

    public static final class Builder {
        private final String dataKey;
        private long maxCapacity = 0L;
        private long craftCost = 0L;
        private int barColorRgb = 0x3CCDFF;

        public Builder(String dataKey) {
            this.dataKey = Objects.requireNonNull(dataKey, "dataKey");
        }

        public Builder maxCapacity(long maxCapacity) {
            this.maxCapacity = maxCapacity;
            return this;
        }

        public Builder craftCost(long craftCost) {
            this.craftCost = craftCost;
            return this;
        }

        public Builder barColorRgb(int barColorRgb) {
            this.barColorRgb = barColorRgb;
            return this;
        }

        public ItemResourceSpec build() {
            return new ItemResourceSpec(dataKey, maxCapacity, craftCost, barColorRgb);
        }
    }
}
