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

    private final Template template;
    private final ResourceId customModel;
    private final Map<String, ResourceId> textures;
    private final ResourceId depletedTexture;
    private final ResourceId activeTexture;

    private ItemModelSpec(
            Template template,
            ResourceId customModel,
            Map<String, ResourceId> textures,
            ResourceId depletedTexture
    ) {
        this(template, customModel, textures, depletedTexture, null);
    }

    private ItemModelSpec(
            Template template,
            ResourceId customModel,
            Map<String, ResourceId> textures,
            ResourceId depletedTexture,
            ResourceId activeTexture
    ) {
        this.template = Objects.requireNonNull(template, "template");
        this.customModel = customModel;
        this.textures = Map.copyOf(textures);
        this.depletedTexture = depletedTexture;
        this.activeTexture = activeTexture;
    }

    public static ItemModelSpec generated(ResourceId layer0) {
        return new ItemModelSpec(Template.GENERATED, null, Map.of("layer0", Objects.requireNonNull(layer0, "layer0")), null);
    }

    /**
     * Shorthand for a generated item model whose texture sits in the unified {@code assets/<ns>/items/<name>.png} folder.
     */
    public static ItemModelSpec unifiedGenerated(ResourceId itemId) {
        Objects.requireNonNull(itemId, "itemId");
        return generated(ResourceId.of(itemId.namespace(), "items/" + itemId.path()));
    }

    /**
     * Shorthand for a handheld item model whose texture sits in the unified {@code assets/<ns>/items/<name>.png} folder.
     */
    public static ItemModelSpec unifiedHandheld(ResourceId itemId) {
        Objects.requireNonNull(itemId, "itemId");
        return handheld(ResourceId.of(itemId.namespace(), "items/" + itemId.path()));
    }

    public static ItemModelSpec generated(ResourceId layer0, ResourceId layer1) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("layer0", Objects.requireNonNull(layer0, "layer0"));
        map.put("layer1", Objects.requireNonNull(layer1, "layer1"));
        return new ItemModelSpec(Template.GENERATED, null, map, null);
    }

    public static ItemModelSpec handheld(ResourceId layer0) {
        return new ItemModelSpec(Template.HANDHELD, null, Map.of("layer0", Objects.requireNonNull(layer0, "layer0")), null);
    }

    public static ItemModelSpec blockParent(ResourceId blockModelId) {
        return new ItemModelSpec(Template.BLOCK, Objects.requireNonNull(blockModelId, "blockModelId"), Map.of(), null);
    }

    public static ItemModelSpec custom(ResourceId modelId) {
        return new ItemModelSpec(Template.CUSTOM, Objects.requireNonNull(modelId, "modelId"), Map.of(), null);
    }

    public static ItemModelSpec custom(ResourceId modelId, Map<String, ResourceId> textures) {
        return new ItemModelSpec(
                Template.CUSTOM,
                Objects.requireNonNull(modelId, "modelId"),
                Objects.requireNonNull(textures, "textures"),
                null
        );
    }

    /**
     * Returns a copy of this spec that swaps to {@code depletedTexture} when the item's energy
     * is depleted ({@code revel_lib:depleted == 1.0}).
     */
    public ItemModelSpec withDepletedTexture(ResourceId depletedTexture) {
        return new ItemModelSpec(
                this.template,
                this.customModel,
                this.textures,
                Objects.requireNonNull(depletedTexture, "depletedTexture"),
                this.activeTexture
        );
    }

    /**
     * Returns a copy of this spec that swaps to {@code activeTexture} when the item is toggled
     * active ({@code revel_lib:active == 1.0}).
     */
    public ItemModelSpec withActiveTexture(ResourceId activeTexture) {
        return new ItemModelSpec(
                this.template,
                this.customModel,
                this.textures,
                this.depletedTexture,
                Objects.requireNonNull(activeTexture, "activeTexture")
        );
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

    public ResourceId depletedTexture() {
        return depletedTexture;
    }

    public ResourceId activeTexture() {
        return activeTexture;
    }
}
