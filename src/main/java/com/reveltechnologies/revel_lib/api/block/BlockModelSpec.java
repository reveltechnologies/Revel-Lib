package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.ResourceId;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Describes a block's model template, custom model resource, and texture slot mappings.
 */
public final class BlockModelSpec {
    public enum Template {
        CUBE_ALL,
        CUBE_COLUMN,
        CUBE_BOTTOM_TOP,
        CROSS,
        CUSTOM
    }

    private final Template template;
    private final ResourceId customModel;
    private final Map<String, ResourceId> textures;

    private BlockModelSpec(Template template, ResourceId customModel, Map<String, ResourceId> textures) {
        this.template = Objects.requireNonNull(template, "template");
        this.customModel = customModel;
        this.textures = Map.copyOf(textures);
    }

    public static BlockModelSpec cubeAll(ResourceId texture) {
        return new BlockModelSpec(Template.CUBE_ALL, null, Map.of("all", Objects.requireNonNull(texture, "texture")));
    }

    public static BlockModelSpec cubeColumn(ResourceId side, ResourceId end) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("end", Objects.requireNonNull(end, "end"));
        return new BlockModelSpec(Template.CUBE_COLUMN, null, map);
    }

    public static BlockModelSpec cubeBottomTop(ResourceId side, ResourceId bottom, ResourceId top) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("bottom", Objects.requireNonNull(bottom, "bottom"));
        map.put("top", Objects.requireNonNull(top, "top"));
        return new BlockModelSpec(Template.CUBE_BOTTOM_TOP, null, map);
    }

    public static BlockModelSpec cross(ResourceId texture) {
        return new BlockModelSpec(Template.CROSS, null, Map.of("cross", Objects.requireNonNull(texture, "texture")));
    }

    public static BlockModelSpec custom(ResourceId modelId) {
        return new BlockModelSpec(Template.CUSTOM, Objects.requireNonNull(modelId, "modelId"), Map.of());
    }

    public static BlockModelSpec custom(ResourceId modelId, Map<String, ResourceId> textures) {
        return new BlockModelSpec(
                Template.CUSTOM,
                Objects.requireNonNull(modelId, "modelId"),
                Objects.requireNonNull(textures, "textures")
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
}
