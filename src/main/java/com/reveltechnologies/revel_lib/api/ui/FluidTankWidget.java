package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record FluidTankWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        ResourceId fluidId,
        int amountMb,
        int capacityMb,
        int tintColorRgb
) implements UiWidget {
    public FluidTankWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(fluidId, "fluidId");
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("FluidTankWidget size must be positive");
        }
        if (capacityMb < 0 || amountMb < 0) {
            throw new IllegalArgumentException("fluid amounts must be >= 0");
        }
        tintColorRgb = tintColorRgb & 0xFFFFFF;
    }

    public float fillRatio() {
        return capacityMb <= 0 ? 0.0f : Math.max(0.0f, Math.min(1.0f, (float) amountMb / (float) capacityMb));
    }
}
