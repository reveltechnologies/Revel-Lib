package com.reveltechnologies.revel_lib.api.item;

import java.util.List;
@FunctionalInterface
public interface ItemTooltipProvider {
    List<ItemTooltipLine> getTooltipLines(ItemStackData stack);
}
