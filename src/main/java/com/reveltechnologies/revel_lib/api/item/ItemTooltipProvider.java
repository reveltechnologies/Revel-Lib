package com.reveltechnologies.revel_lib.api.item;

import java.util.List;

/**
 * Dynamic tooltip provider evaluated per {@link ItemStackData} (for example, to render live
 * segmented battery bars and energy readouts on rechargeable items).
 */
@FunctionalInterface
public interface ItemTooltipProvider {
    List<ItemTooltipLine> getTooltipLines(ItemStackData stack);
}
