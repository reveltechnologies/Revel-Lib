package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Declarative, version-agnostic crafting recipe definition that {@link AutoResourceGenerator}
 * synthesizes into both Minecraft 1.20.1 ({@code data/<ns>/recipes/<path>.json}) and 1.21.1
 * ({@code data/<ns>/recipe/<path>.json}) formats with zero duplicate JSON files.
 */
public final class RecipeSpec {
    public enum Type {
        SHAPELESS,
        SHAPED,
        DYNAMIC
    }

    public record Ingredient(ResourceId id, boolean isTag) {
        public Ingredient {
            Objects.requireNonNull(id, "id");
        }

        public static Ingredient item(ResourceId id) {
            return new Ingredient(id, false);
        }

        public static Ingredient tag(ResourceId tagId) {
            return new Ingredient(tagId, true);
        }
    }

    private final ResourceId id;
    private final Type type;
    private final ResourceId resultItem;
    private final int resultCount;
    private final String group;
    private final List<Ingredient> ingredients;
    private final List<String> pattern;
    private final Map<Character, Ingredient> key;
    private final DynamicRecipeHandler dynamicHandler;

    private RecipeSpec(
            ResourceId id,
            Type type,
            ResourceId resultItem,
            int resultCount,
            String group,
            List<Ingredient> ingredients,
            List<String> pattern,
            Map<Character, Ingredient> key,
            DynamicRecipeHandler dynamicHandler
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.type = Objects.requireNonNull(type, "type");
        if (type == Type.DYNAMIC) {
            this.resultItem = resultItem;
            this.dynamicHandler = Objects.requireNonNull(dynamicHandler, "dynamicHandler");
        } else {
            this.resultItem = Objects.requireNonNull(resultItem, "resultItem");
            this.dynamicHandler = dynamicHandler;
        }
        if (resultCount < 1) {
            throw new IllegalArgumentException("resultCount must be >= 1");
        }
        this.resultCount = resultCount;
        this.group = group;
        this.ingredients = List.copyOf(ingredients);
        this.pattern = List.copyOf(pattern);
        this.key = Collections.unmodifiableMap(new LinkedHashMap<>(key));

        if (type == Type.SHAPELESS && this.ingredients.isEmpty()) {
            throw new IllegalArgumentException("Shapeless recipe must have at least one ingredient");
        }
        if (type == Type.SHAPED) {
            if (this.pattern.isEmpty()) {
                throw new IllegalArgumentException("Shaped recipe must have a non-empty pattern");
            }
            if (this.key.isEmpty()) {
                throw new IllegalArgumentException("Shaped recipe must have a non-empty key map");
            }
        }
    }

    public static RecipeSpec shapeless(
            ResourceId id,
            ResourceId resultItem,
            int resultCount,
            List<Ingredient> ingredients
    ) {
        Objects.requireNonNull(ingredients, "ingredients");
        return new RecipeSpec(id, Type.SHAPELESS, resultItem, resultCount, null, ingredients, List.of(), Map.of(), null);
    }

    public static RecipeSpec shapeless(
            ResourceId id,
            ResourceId resultItem,
            int resultCount,
            Ingredient... ingredients
    ) {
        Objects.requireNonNull(ingredients, "ingredients");
        return shapeless(id, resultItem, resultCount, List.of(ingredients));
    }

    public static RecipeSpec shapeless(
            ResourceId id,
            ResourceId resultItem,
            Ingredient... ingredients
    ) {
        return shapeless(id, resultItem, 1, ingredients);
    }

    public static RecipeSpec shaped(
            ResourceId id,
            ResourceId resultItem,
            int resultCount,
            List<String> pattern,
            Map<Character, Ingredient> key
    ) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(key, "key");
        return new RecipeSpec(id, Type.SHAPED, resultItem, resultCount, null, List.of(), pattern, key, null);
    }

    public static RecipeSpec shaped(
            ResourceId id,
            ResourceId resultItem,
            List<String> pattern,
            Map<Character, Ingredient> key
    ) {
        return shaped(id, resultItem, 1, pattern, key);
    }

    public static RecipeSpec dynamic(ResourceId id, DynamicRecipeHandler handler) {
        return new RecipeSpec(id, Type.DYNAMIC, null, 1, null, List.of(), List.of(), Map.of(), handler);
    }

    public RecipeSpec withGroup(String group) {
        return new RecipeSpec(id, type, resultItem, resultCount, group, ingredients, pattern, key, dynamicHandler);
    }

    public ResourceId id() {
        return id;
    }

    public Type type() {
        return type;
    }

    public ResourceId resultItem() {
        return resultItem;
    }

    public int resultCount() {
        return resultCount;
    }

    public String group() {
        return group;
    }

    public List<Ingredient> ingredients() {
        return ingredients;
    }

    public List<String> pattern() {
        return pattern;
    }

    public Map<Character, Ingredient> key() {
        return key;
    }

    public DynamicRecipeHandler dynamicHandler() {
        return dynamicHandler;
    }
}
