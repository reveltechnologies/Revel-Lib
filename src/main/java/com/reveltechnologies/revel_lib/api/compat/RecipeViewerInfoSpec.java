package com.reveltechnologies.revel_lib.api.compat;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.resource.DynamicRecipeHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Declarative recipe-viewer (JEI / REI / EMI) info page and custom workstation example set.
 */
public final class RecipeViewerInfoSpec {
    private final ResourceId id;
    private final List<ResourceId> targetItems;
    private final ResourceId workstation;
    private final String titleKey;
    private final List<String> descriptionKeys;
    private final List<DynamicRecipeHandler.DisplayExample> examples;

    private RecipeViewerInfoSpec(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "id");
        this.targetItems = List.copyOf(builder.targetItems);
        this.workstation = builder.workstation;
        this.titleKey = builder.titleKey;
        this.descriptionKeys = List.copyOf(builder.descriptionKeys);
        this.examples = List.copyOf(builder.examples);
    }

    public static Builder builder(ResourceId id) {
        return new Builder(id);
    }

    public ResourceId id() {
        return id;
    }

    public List<ResourceId> targetItems() {
        return targetItems;
    }

    public ResourceId workstation() {
        return workstation;
    }

    public String titleKey() {
        return titleKey;
    }

    public List<String> descriptionKeys() {
        return descriptionKeys;
    }

    public List<DynamicRecipeHandler.DisplayExample> examples() {
        return examples;
    }

    public static final class Builder {
        private final ResourceId id;
        private final List<ResourceId> targetItems = new ArrayList<>();
        private ResourceId workstation;
        private String titleKey;
        private final List<String> descriptionKeys = new ArrayList<>();
        private final List<DynamicRecipeHandler.DisplayExample> examples = new ArrayList<>();

        private Builder(ResourceId id) {
            this.id = Objects.requireNonNull(id, "id");
        }

        public Builder addTarget(ResourceId itemId) {
            targetItems.add(Objects.requireNonNull(itemId, "itemId"));
            return this;
        }

        public Builder addTargets(Iterable<ResourceId> itemIds) {
            Objects.requireNonNull(itemIds, "itemIds");
            itemIds.forEach(this::addTarget);
            return this;
        }

        public Builder workstation(ResourceId workstation) {
            this.workstation = workstation;
            return this;
        }

        public Builder titleKey(String titleKey) {
            this.titleKey = titleKey;
            return this;
        }

        public Builder addDescriptionKey(String descriptionKey) {
            descriptionKeys.add(Objects.requireNonNull(descriptionKey, "descriptionKey"));
            return this;
        }

        public Builder addExample(DynamicRecipeHandler.DisplayExample example) {
            examples.add(Objects.requireNonNull(example, "example"));
            return this;
        }

        public RecipeViewerInfoSpec build() {
            return new RecipeViewerInfoSpec(this);
        }
    }
}
