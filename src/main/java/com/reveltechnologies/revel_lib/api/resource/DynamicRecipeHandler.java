package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Handler for dynamic crafting recipes whose output and remaining items depend on the actual
 * {@link ItemStackData} contents and metadata in the crafting grid.
 */
public interface DynamicRecipeHandler {
    /**
     * Display-only example recipe surfaced to recipe viewers such as JEI, REI, and EMI so dynamic
     * recipes render with concrete input/output stacks (including metadata such as battery charge)
     * and an optional indicator translation key.
     */
    record DisplayExample(ResourceId id, List<ItemStackData> inputs, ItemStackData output, String indicatorKey) {
        public DisplayExample {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(inputs, "inputs");
            Objects.requireNonNull(output, "output");
            inputs = List.copyOf(inputs);
        }
    }

    Optional<ItemStackData> assemble(List<ItemStackData> grid);

    default List<ItemStackData> getRemainingItems(List<ItemStackData> grid) {
        return new ArrayList<>(Collections.nCopies(grid.size(), ItemStackData.EMPTY));
    }

    default List<DisplayExample> getDisplayExamples() {
        return List.of();
    }
}
