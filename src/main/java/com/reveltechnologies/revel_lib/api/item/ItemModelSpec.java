package com.reveltechnologies.revel_lib.api.item;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ItemModelSpec {
    public enum Template {
        GENERATED,
        HANDHELD,
        BLOCK,
        CUSTOM
    }

    public static final ResourceId PREDICATE_EMPTY = ResourceId.of("revel_lib", "empty");
    public static final ResourceId PREDICATE_ACTIVE = ResourceId.of("revel_lib", "active");

    private final Template template;
    private final ResourceId customModel;
    private final Map<String, ResourceId> textures;
    private final Map<ResourceId, ResourceId> predicateTextures;

    private ItemModelSpec(
            Template template,
            ResourceId customModel,
            Map<String, ResourceId> textures,
            Map<ResourceId, ResourceId> predicateTextures
    ) {
        this.template = Objects.requireNonNull(template, "template");
        this.customModel = customModel;
        this.textures = Map.copyOf(textures);
        this.predicateTextures = Map.copyOf(predicateTextures);
    }

    public static ItemModelSpec generated(ResourceId layer0) {
        return new ItemModelSpec(Template.GENERATED, null, Map.of("layer0", Objects.requireNonNull(layer0, "layer0")), Map.of());
    }

    public static ItemModelSpec unifiedGenerated(ResourceId itemId) {
        Objects.requireNonNull(itemId, "itemId");
        return generated(ResourceId.of(itemId.namespace(), "items/" + itemId.path()));
    }

    public static ItemModelSpec unifiedHandheld(ResourceId itemId) {
        Objects.requireNonNull(itemId, "itemId");
        return handheld(ResourceId.of(itemId.namespace(), "items/" + itemId.path()));
    }

    public static ItemModelSpec generated(ResourceId layer0, ResourceId layer1) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("layer0", Objects.requireNonNull(layer0, "layer0"));
        map.put("layer1", Objects.requireNonNull(layer1, "layer1"));
        return new ItemModelSpec(Template.GENERATED, null, map, Map.of());
    }

    public static ItemModelSpec handheld(ResourceId layer0) {
        return new ItemModelSpec(Template.HANDHELD, null, Map.of("layer0", Objects.requireNonNull(layer0, "layer0")), Map.of());
    }

    public static ItemModelSpec blockParent(ResourceId blockModelId) {
        return new ItemModelSpec(Template.BLOCK, Objects.requireNonNull(blockModelId, "blockModelId"), Map.of(), Map.of());
    }

    public static ItemModelSpec custom(ResourceId modelId) {
        return new ItemModelSpec(Template.CUSTOM, Objects.requireNonNull(modelId, "modelId"), Map.of(), Map.of());
    }

    public static ItemModelSpec custom(ResourceId modelId, Map<String, ResourceId> textures) {
        return new ItemModelSpec(
                Template.CUSTOM,
                Objects.requireNonNull(modelId, "modelId"),
                Objects.requireNonNull(textures, "textures"),
                Map.of()
        );
    }

    public ItemModelSpec withPredicateTexture(ResourceId predicateId, ResourceId textureId) {
        Objects.requireNonNull(predicateId, "predicateId");
        Objects.requireNonNull(textureId, "textureId");
        Map<ResourceId, ResourceId> next = new LinkedHashMap<>(this.predicateTextures);
        next.put(predicateId, textureId);
        return new ItemModelSpec(this.template, this.customModel, this.textures, next);
    }

    public Template template() {
        return template;
    }

    public ResourceId customModel() {
        return customModel;
    }

    public Map<String, ResourceId> textures() {
        return textures;
    }

    public Map<ResourceId, ResourceId> predicateTextures() {
        return predicateTextures;
    }
}
