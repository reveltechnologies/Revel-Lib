package com.reveltechnologies.revel_lib.api.block;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.resource.BlockbenchModelSpec;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class BlockModelSpec {
    public enum Template {
        CUBE_ALL,
        CUBE_COLUMN,
        CUBE_BOTTOM_TOP,
        ORIENTABLE,
        SLAB,
        STAIRS,
        WALL,
        FENCE,
        PANE,
        CARPET,
        CROSS,
        SURFACE_WIRE,
        BLOCKBENCH,
        CUSTOM
    }

    private final Template template;
    private final ResourceId customModel;
    private final BlockbenchModelSpec blockbench;
    private final Map<String, ResourceId> textures;
    private final String stateTextureProperty;
    private final Map<String, Map<String, ResourceId>> stateTextures;

    private BlockModelSpec(
            Template template,
            ResourceId customModel,
            BlockbenchModelSpec blockbench,
            Map<String, ResourceId> textures
    ) {
        this(template, customModel, blockbench, textures, null, Map.of());
    }

    private BlockModelSpec(
            Template template,
            ResourceId customModel,
            BlockbenchModelSpec blockbench,
            Map<String, ResourceId> textures,
            String stateTextureProperty,
            Map<String, Map<String, ResourceId>> stateTextures
    ) {
        this.template = Objects.requireNonNull(template, "template");
        this.customModel = customModel;
        this.blockbench = blockbench;
        this.textures = Map.copyOf(textures);
        this.stateTextureProperty = stateTextureProperty;
        Map<String, Map<String, ResourceId>> copiedStates = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, ResourceId>> entry : stateTextures.entrySet()) {
            copiedStates.put(entry.getKey(), Map.copyOf(entry.getValue()));
        }
        this.stateTextures = Map.copyOf(copiedStates);
    }

    public static BlockModelSpec cubeAll(ResourceId texture) {
        return new BlockModelSpec(Template.CUBE_ALL, null, null, Map.of("all", Objects.requireNonNull(texture, "texture")));
    }

    public static BlockModelSpec cubeColumn(ResourceId side, ResourceId end) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("end", Objects.requireNonNull(end, "end"));
        return new BlockModelSpec(Template.CUBE_COLUMN, null, null, map);
    }

    public static BlockModelSpec cubeBottomTop(ResourceId side, ResourceId bottom, ResourceId top) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("bottom", Objects.requireNonNull(bottom, "bottom"));
        map.put("top", Objects.requireNonNull(top, "top"));
        return new BlockModelSpec(Template.CUBE_BOTTOM_TOP, null, null, map);
    }

    public static BlockModelSpec orientable(ResourceId front, ResourceId side, ResourceId top) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("front", Objects.requireNonNull(front, "front"));
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("top", Objects.requireNonNull(top, "top"));
        return new BlockModelSpec(Template.ORIENTABLE, null, null, map);
    }

    public static BlockModelSpec orientable(ResourceId front, ResourceId side, ResourceId top, ResourceId bottom) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("front", Objects.requireNonNull(front, "front"));
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("top", Objects.requireNonNull(top, "top"));
        map.put("bottom", Objects.requireNonNull(bottom, "bottom"));
        return new BlockModelSpec(Template.ORIENTABLE, null, null, map);
    }

    public static BlockModelSpec slab(ResourceId texture) {
        Objects.requireNonNull(texture, "texture");
        return slab(texture, texture, texture);
    }

    public static BlockModelSpec slab(ResourceId side, ResourceId bottom, ResourceId top) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("bottom", Objects.requireNonNull(bottom, "bottom"));
        map.put("top", Objects.requireNonNull(top, "top"));
        return new BlockModelSpec(Template.SLAB, null, null, map);
    }

    public static BlockModelSpec stairs(ResourceId texture) {
        Objects.requireNonNull(texture, "texture");
        return stairs(texture, texture, texture);
    }

    public static BlockModelSpec stairs(ResourceId side, ResourceId bottom, ResourceId top) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("side", Objects.requireNonNull(side, "side"));
        map.put("bottom", Objects.requireNonNull(bottom, "bottom"));
        map.put("top", Objects.requireNonNull(top, "top"));
        return new BlockModelSpec(Template.STAIRS, null, null, map);
    }

    public static BlockModelSpec wall(ResourceId texture) {
        return new BlockModelSpec(Template.WALL, null, null, Map.of("wall", Objects.requireNonNull(texture, "texture")));
    }

    public static BlockModelSpec fence(ResourceId texture) {
        return new BlockModelSpec(Template.FENCE, null, null, Map.of("texture", Objects.requireNonNull(texture, "texture")));
    }

    public static BlockModelSpec pane(ResourceId texture) {
        Objects.requireNonNull(texture, "texture");
        return pane(texture, texture);
    }

    public static BlockModelSpec pane(ResourceId paneTexture, ResourceId edgeTexture) {
        Map<String, ResourceId> map = new LinkedHashMap<>();
        map.put("pane", Objects.requireNonNull(paneTexture, "paneTexture"));
        map.put("edge", Objects.requireNonNull(edgeTexture, "edgeTexture"));
        return new BlockModelSpec(Template.PANE, null, null, map);
    }

    public static BlockModelSpec carpet(ResourceId texture) {
        return new BlockModelSpec(Template.CARPET, null, null, Map.of("wool", Objects.requireNonNull(texture, "texture")));
    }

    public static BlockModelSpec cross(ResourceId texture) {
        return new BlockModelSpec(Template.CROSS, null, null, Map.of("cross", Objects.requireNonNull(texture, "texture")));
    }

    /**
     * Synthesizes a full redstone-style multipart blockstate and wire models automatically,
     * tintable via {@link BlockSettings.Builder#tintProvider}.
     */
    public static BlockModelSpec surfaceWire() {
        return new BlockModelSpec(Template.SURFACE_WIRE, null, null, Map.of());
    }

    /**
     * Synthesizes block, part, blockstate, and item models directly from a single unified
     * Blockbench JSON + PNG pair (e.g. {@code assets/<ns>/blocks/<name>.(json|png)}).
     */
    public static BlockModelSpec blockbench(BlockbenchModelSpec spec) {
        return new BlockModelSpec(Template.BLOCKBENCH, null, Objects.requireNonNull(spec, "spec"), Map.of());
    }

    public static BlockModelSpec custom(ResourceId modelId) {
        return new BlockModelSpec(Template.CUSTOM, Objects.requireNonNull(modelId, "modelId"), null, Map.of());
    }

    public static BlockModelSpec custom(ResourceId modelId, Map<String, ResourceId> textures) {
        return new BlockModelSpec(
                Template.CUSTOM,
                Objects.requireNonNull(modelId, "modelId"),
                null,
                Objects.requireNonNull(textures, "textures")
        );
    }

    /**
     * Returns a copy of this spec with a single-texture override for the given block state value
     * (e.g. {@code .withStateTexture("lit", "false", offTex).withStateTexture("lit", "true", onTex)}).
     */
    public BlockModelSpec withStateTexture(String propertyName, String propertyValue, ResourceId singleTexture) {
        Objects.requireNonNull(singleTexture, "singleTexture");
        String key = switch (this.template) {
            case CROSS -> "cross";
            case CARPET -> "wool";
            case FENCE -> "texture";
            case WALL -> "wall";
            default -> "all";
        };
        return withStateTextures(propertyName, propertyValue, Map.of(key, singleTexture));
    }

    /**
     * Returns a copy of this spec with a texture map override for the given block state value.
     */
    public BlockModelSpec withStateTextures(String propertyName, String propertyValue, Map<String, ResourceId> textureMap) {
        Objects.requireNonNull(propertyName, "propertyName");
        Objects.requireNonNull(propertyValue, "propertyValue");
        Objects.requireNonNull(textureMap, "textureMap");
        if (this.stateTextureProperty != null && !this.stateTextureProperty.equals(propertyName)) {
            throw new IllegalArgumentException("Only one stateTextureProperty is supported per BlockModelSpec");
        }
        Map<String, Map<String, ResourceId>> nextStates = new LinkedHashMap<>(this.stateTextures);
        nextStates.put(propertyValue, Map.copyOf(textureMap));
        return new BlockModelSpec(this.template, this.customModel, this.blockbench, this.textures, propertyName, nextStates);
    }

    public Template template() {
        return template;
    }

    public ResourceId customModel() {
        return customModel;
    }

    public BlockbenchModelSpec blockbench() {
        return blockbench;
    }

    public Map<String, ResourceId> textures() {
        return textures;
    }

    public String stateTextureProperty() {
        return stateTextureProperty;
    }

    public Map<String, Map<String, ResourceId>> stateTextures() {
        return stateTextures;
    }
}
