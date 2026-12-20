package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.item.ItemStackData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Handler for dynamic crafting recipes whose output and remaining items depend on the actual
 * {@link ItemStackData} contents and metadata in the crafting grid.
 */
public interface DynamicRecipeHandler {
    Optional<ItemStackData> assemble(List<ItemStackData> grid);

    default List<ItemStackData> getRemainingItems(List<ItemStackData> grid) {
        return new ArrayList<>(Collections.nCopies(grid.size(), ItemStackData.EMPTY));
    }
}
