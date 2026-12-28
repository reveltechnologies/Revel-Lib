package com.reveltechnologies.revel_lib.api.ui;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Objects;

public record TabButtonWidget(
        String id,
        int x,
        int y,
        int width,
        int height,
        ResourceId normalSprite,
        ResourceId selectedSprite,
        ResourceId iconItemId,
        boolean selected,
        String tooltip,
        String actionId
) implements UiWidget {
    private static final ResourceId DEFAULT_TAB_SPRITE = ResourceId.minecraft("recipe_book/tab");
    private static final ResourceId DEFAULT_TAB_SELECTED_SPRITE = ResourceId.minecraft("recipe_book/tab_selected");

    public TabButtonWidget {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(normalSprite, "normalSprite");
        Objects.requireNonNull(selectedSprite, "selectedSprite");
        Objects.requireNonNull(iconItemId, "iconItemId");
        Objects.requireNonNull(actionId, "actionId");
        tooltip = tooltip == null ? "" : tooltip;
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("TabButtonWidget size must be positive");
        }
    }

    public static TabButtonWidget recipeBookTab(
            String id,
            int x,
            int y,
            ResourceId iconItemId,
            boolean selected,
            String tooltip,
            String actionId
    ) {
        return new TabButtonWidget(
                id,
                x,
                y,
                35,
                27,
                DEFAULT_TAB_SPRITE,
                DEFAULT_TAB_SELECTED_SPRITE,
                iconItemId,
                selected,
                tooltip,
                actionId
        );
    }
}
