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
        CROSS,
        SURFACE_WIRE,
        BLOCKBENCH,
        CUSTOM
    }

    private final Template template;
    private final ResourceId customModel;
    private final BlockbenchModelSpec blockbench;
    private final Map<String, ResourceId> textures;

    private BlockModelSpec(Template template, ResourceId customModel, BlockbenchModelSpec blockbench, Map<String, ResourceId> textures) {
        this.template = Objects.requireNonNull(template, "template");
        this.customModel = customModel;
        this.blockbench = blockbench;
        this.textures = Map.copyOf(textures);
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
     * Blockbench JSON + PNG pair (e.g. {@code assets/<ns>/revel/<name>.(json|png)}).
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
}
