package com.reveltechnologies.revel_lib.api.hud;

import java.util.Optional;

@FunctionalInterface
public interface HudOverlayProvider {
    Optional<HudOverlaySpec> evaluate(HudLookContext context);
}
