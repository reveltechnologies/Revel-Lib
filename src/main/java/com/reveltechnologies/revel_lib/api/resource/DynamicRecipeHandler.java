package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
public interface DynamicRecipeHandler {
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
