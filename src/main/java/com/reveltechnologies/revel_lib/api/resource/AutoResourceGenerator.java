package com.reveltechnologies.revel_lib.api.resource;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockModelSpec;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.block.BlockStateProperty;
import com.reveltechnologies.revel_lib.api.item.ItemModelSpec;
import com.reveltechnologies.revel_lib.api.item.WearableSettings;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Synthesizes virtual Minecraft resource-pack and datapack JSON files (blockstates, split Blockbench
 * models, item models, texture aliases, dual-version 1.20.1 / 1.21.1 loot tables, dual-version
 * custom and accessory/Curios item tags, and dual-version crafting recipes) from declarative
 * {@link BlockSettings}, {@link ItemSettings}, and {@link RecipeSpec}.
 *
 * <p>Modders can drop a single Blockbench {@code .json} and {@code .png} into
 * {@code assets/<modid>/blocks/} or {@code assets/<modid>/items/} and let Revel Lib's platform adapter serve all standard Minecraft
 * paths in memory with zero duplicated files.</p>
 */
public final class AutoResourceGenerator {
    private static final Set<String> SUPPORTED_DISPLAY_SLOTS = Set.of(
            "thirdperson_righthand", "thirdperson_lefthand",
            "firstperson_righthand", "firstperson_lefthand",
            "gui", "head", "ground", "fixed"
    );

    private AutoResourceGenerator() {
    }

    /**
     * Synthesizes all client asset JSONs ({@code assets/...}) for a registered block.
     *
     * @param blockId           the block's registry ID
     * @param settings          the block's settings
     * @param rawBlockbenchJson raw contents of the single Blockbench JSON file when using
     *                          {@link BlockModelSpec.Template#BLOCKBENCH}, or {@code null} otherwise
     * @return map of pack path (e.g. {@code assets/mod/blockstates/foo.json}) to JSON string
     */
    public static Map<String, String> generateBlockAssets(
            ResourceId blockId,
            BlockSettings settings,
            String rawBlockbenchJson
    ) {
        Objects.requireNonNull(blockId, "blockId");
        Objects.requireNonNull(settings, "settings");

        Map<String, String> out = new LinkedHashMap<>();
        BlockModelSpec model = settings.model();
        if (model == null) {
            return out;
        }

        String ns = blockId.namespace();
        String path = blockId.path();
        String baseModelRef = ns + ":block/" + path;

        switch (model.template()) {
            case SURFACE_WIRE -> {
                out.put("assets/" + ns + "/blockstates/" + path + ".json", generateSurfaceWireBlockState());
            }
            case BLOCKBENCH -> {
                BlockbenchModelSpec bb = model.blockbench();
                if (bb == null || rawBlockbenchJson == null || rawBlockbenchJson.isBlank()) {
                    return out;
                }
                Map<String, Object> raw = MiniJson.parseObject(rawBlockbenchJson);
                String textureRef = bb.textureId().toString();

                // 1. Static block model (baseGroup if set, otherwise all elements)
                Set<Integer> baseIndices = bb.baseGroup() != null
                        ? resolveGroupElementIndices(raw, bb.baseGroup())
                        : null;
                if (bb.stateTextureProperty() != null && !bb.stateTextures().isEmpty()) {
                    for (Map.Entry<String, ResourceId> entry : bb.stateTextures().entrySet()) {
                        Map<String, Object> variantModel = buildModelSubset(
                                raw, entry.getValue().toString(), baseIndices, false, false);
                        out.put("assets/" + ns + "/models/block/" + path + "_" + entry.getKey() + ".json",
                                MiniJson.stringify(variantModel));
                    }
                } else {
                    Map<String, Object> baseModel = buildModelSubset(raw, textureRef, baseIndices, false, false);
                    out.put("assets/" + ns + "/models/block/" + path + ".json", MiniJson.stringify(baseModel));
                }

                // 2. Named dynamic part sub-models for BlockEntityRenderer
                for (BlockbenchModelSpec.PartGroup part : bb.partGroups()) {
                    Set<Integer> partIndices = resolveGroupElementIndices(raw, part.groupName());
                    Map<String, Object> partModel = buildModelSubset(raw, textureRef, partIndices, part.stripRotations(), false);
                    ResourceId partId = BlockbenchModelSpec.partModelId(blockId, part.partName());
                    out.put("assets/" + partId.namespace() + "/models/" + partId.path() + ".json", MiniJson.stringify(partModel));
                    if (bb.stateTextureProperty() != null && !bb.stateTextures().isEmpty()) {
                        for (Map.Entry<String, ResourceId> entry : bb.stateTextures().entrySet()) {
                            Map<String, Object> statePartModel = buildModelSubset(
                                    raw, entry.getValue().toString(), partIndices, part.stripRotations(), false);
                            ResourceId statePartId = BlockbenchModelSpec.partModelId(blockId, part.partName(), entry.getKey());
                            out.put("assets/" + statePartId.namespace() + "/models/" + statePartId.path() + ".json",
                                    MiniJson.stringify(statePartModel));
                        }
                    }
                }

                // 3. Blockstate JSON
                if (bb.autoBlockState()) {
                    if (bb.stateTextureProperty() != null && !bb.stateTextures().isEmpty()) {
                        out.put("assets/" + ns + "/blockstates/" + path + ".json",
                                generateStateTextureBlockState(settings, ns, path, bb.stateTextureProperty(), bb.stateTextures()));
                    } else {
                        out.put("assets/" + ns + "/blockstates/" + path + ".json",
                                generateStandardBlockState(settings, baseModelRef));
                    }
                }

                // 4. Item model JSON (all elements combined + Blockbench display transforms, 1.20.1-safe angles)
                if (bb.autoItemModel() && settings.registerBlockItem()) {
                    Map<String, Object> itemModel = buildModelSubset(raw, textureRef, null, false, true);
                    out.put("assets/" + ns + "/models/item/" + path + ".json", MiniJson.stringify(itemModel));
                }
            }
            case CUBE_ALL, CUBE_COLUMN, CUBE_BOTTOM_TOP, ORIENTABLE, CARPET, CROSS -> {
                String parent = switch (model.template()) {
                    case CUBE_ALL -> "minecraft:block/cube_all";
                    case CUBE_COLUMN -> "minecraft:block/cube_column";
                    case CUBE_BOTTOM_TOP -> "minecraft:block/cube_bottom_top";
                    case ORIENTABLE -> model.textures().containsKey("bottom")
                            ? "minecraft:block/orientable_with_bottom"
                            : "minecraft:block/orientable";
                    case CARPET -> "minecraft:block/carpet";
                    case CROSS -> "minecraft:block/cross";
                    default -> throw new IllegalStateException();
                };
                Map<String, Object> defaultTextures = new LinkedHashMap<>();
                model.textures().forEach((k, v) -> defaultTextures.put(k, v.toString()));

                if (model.stateTextureProperty() != null && !model.stateTextures().isEmpty()) {
                    Map<String, ResourceId> stateDummy = new LinkedHashMap<>();
                    for (Map.Entry<String, Map<String, ResourceId>> entry : model.stateTextures().entrySet()) {
                        Map<String, Object> variantTextures = new LinkedHashMap<>(defaultTextures);
                        entry.getValue().forEach((k, v) -> variantTextures.put(k, v.toString()));
                        Map<String, Object> variantModel = new LinkedHashMap<>();
                        variantModel.put("parent", parent);
                        variantModel.put("textures", variantTextures);
                        out.put("assets/" + ns + "/models/block/" + path + "_" + entry.getKey() + ".json",
                                MiniJson.stringify(variantModel));
                        stateDummy.put(entry.getKey(), blockId);
                    }
                    out.put("assets/" + ns + "/blockstates/" + path + ".json",
                            generateStateTextureBlockState(settings, ns, path, model.stateTextureProperty(), stateDummy));
                    if (settings.registerBlockItem()) {
                        Map<String, Object> itemModel = new LinkedHashMap<>();
                        itemModel.put("parent", parent);
                        itemModel.put("textures", defaultTextures);
                        out.put("assets/" + ns + "/models/item/" + path + ".json", MiniJson.stringify(itemModel));
                    }
                } else {
                    Map<String, Object> modelObj = new LinkedHashMap<>();
                    modelObj.put("parent", parent);
                    modelObj.put("textures", defaultTextures);
                    out.put("assets/" + ns + "/models/block/" + path + ".json", MiniJson.stringify(modelObj));
                    out.put("assets/" + ns + "/blockstates/" + path + ".json", generateStandardBlockState(settings, baseModelRef));
                    if (settings.registerBlockItem()) {
                        out.put("assets/" + ns + "/models/item/" + path + ".json",
                                MiniJson.stringify(Map.of("parent", baseModelRef)));
                    }
                }
            }
            case SLAB -> {
                Map<String, Object> tex = new LinkedHashMap<>();
                model.textures().forEach((k, v) -> tex.put(k, v.toString()));
                out.put("assets/" + ns + "/models/block/" + path + ".json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/slab", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_top.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/slab_top", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_double.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/cube_bottom_top", "textures", tex)));
                Map<String, Object> variants = new LinkedHashMap<>();
                variants.put("type=bottom", Map.of("model", baseModelRef));
                variants.put("type=top", Map.of("model", baseModelRef + "_top"));
                variants.put("type=double", Map.of("model", baseModelRef + "_double"));
                out.put("assets/" + ns + "/blockstates/" + path + ".json", MiniJson.stringify(Map.of("variants", variants)));
                if (settings.registerBlockItem()) {
                    out.put("assets/" + ns + "/models/item/" + path + ".json",
                            MiniJson.stringify(Map.of("parent", baseModelRef)));
                }
            }
            case STAIRS -> {
                Map<String, Object> tex = new LinkedHashMap<>();
                model.textures().forEach((k, v) -> tex.put(k, v.toString()));
                out.put("assets/" + ns + "/models/block/" + path + ".json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/stairs", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_inner.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/inner_stairs", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_outer.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/outer_stairs", "textures", tex)));
                out.put("assets/" + ns + "/blockstates/" + path + ".json", generateStairsBlockState(baseModelRef));
                if (settings.registerBlockItem()) {
                    out.put("assets/" + ns + "/models/item/" + path + ".json",
                            MiniJson.stringify(Map.of("parent", baseModelRef)));
                }
            }
            case WALL -> {
                Map<String, Object> tex = new LinkedHashMap<>();
                model.textures().forEach((k, v) -> tex.put(k, v.toString()));
                out.put("assets/" + ns + "/models/block/" + path + "_post.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_wall_post", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_side.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_wall_side", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_side_tall.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_wall_side_tall", "textures", tex)));
                out.put("assets/" + ns + "/blockstates/" + path + ".json", generateWallBlockState(baseModelRef));
                if (settings.registerBlockItem()) {
                    out.put("assets/" + ns + "/models/item/" + path + ".json",
                            MiniJson.stringify(Map.of("parent", "minecraft:block/wall_inventory", "textures", tex)));
                }
            }
            case FENCE -> {
                Map<String, Object> tex = new LinkedHashMap<>();
                model.textures().forEach((k, v) -> tex.put(k, v.toString()));
                out.put("assets/" + ns + "/models/block/" + path + "_post.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/fence_post", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_side.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/fence_side", "textures", tex)));
                out.put("assets/" + ns + "/blockstates/" + path + ".json", generateFenceBlockState(baseModelRef));
                if (settings.registerBlockItem()) {
                    out.put("assets/" + ns + "/models/item/" + path + ".json",
                            MiniJson.stringify(Map.of("parent", "minecraft:block/fence_inventory", "textures", tex)));
                }
            }
            case PANE -> {
                Map<String, Object> tex = new LinkedHashMap<>();
                model.textures().forEach((k, v) -> tex.put(k, v.toString()));
                Map<String, Object> paneOnly = Map.of("pane", tex.getOrDefault("pane", ""));
                out.put("assets/" + ns + "/models/block/" + path + "_post.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_glass_pane_post", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_side.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_glass_pane_side", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_side_alt.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_glass_pane_side_alt", "textures", tex)));
                out.put("assets/" + ns + "/models/block/" + path + "_noside.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_glass_pane_noside", "textures", paneOnly)));
                out.put("assets/" + ns + "/models/block/" + path + "_noside_alt.json",
                        MiniJson.stringify(Map.of("parent", "minecraft:block/template_glass_pane_noside_alt", "textures", paneOnly)));
                out.put("assets/" + ns + "/blockstates/" + path + ".json", generatePaneBlockState(baseModelRef));
                if (settings.registerBlockItem()) {
                    out.put("assets/" + ns + "/models/item/" + path + ".json",
                            MiniJson.stringify(Map.of(
                                    "parent", "minecraft:item/generated",
                                    "textures", Map.of("layer0", tex.getOrDefault("pane", ""))
                            )));
                }
            }
            case CUSTOM -> {
                if (settings.registerBlockItem() && model.customModel() != null) {
                    out.put("assets/" + ns + "/models/item/" + path + ".json",
                            MiniJson.stringify(Map.of("parent", model.customModel().toString())));
                }
            }
        }

        return out;
    }

    /**
     * Synthesizes client asset JSONs ({@code assets/...}) for a registered standalone item.
     */
    public static Map<String, String> generateItemAssets(ResourceId itemId, ItemSettings settings) {
        Objects.requireNonNull(itemId, "itemId");
        Objects.requireNonNull(settings, "settings");

        Map<String, String> out = new LinkedHashMap<>();
        ItemModelSpec model = settings.model();
        if (model == null) {
            return out;
        }

        String ns = itemId.namespace();
        String path = itemId.path();
        Map<String, Object> modelObj = new LinkedHashMap<>();

        switch (model.template()) {
            case GENERATED -> modelObj.put("parent", "minecraft:item/generated");
            case HANDHELD -> modelObj.put("parent", "minecraft:item/handheld");
            case BLOCK, CUSTOM -> {
                if (model.customModel() != null) {
                    modelObj.put("parent", model.customModel().toString());
                }
            }
        }

        if (!model.textures().isEmpty()) {
            Map<String, Object> textures = new LinkedHashMap<>();
            model.textures().forEach((k, v) -> textures.put(k, v.toString()));
            modelObj.put("textures", textures);
        }

        List<Object> overrides = new ArrayList<>();
        if (model.activeTexture() != null) {
            String activeModelRef = ns + ":item/" + path + "_active";
            Map<String, Object> overrideEntry = new LinkedHashMap<>();
            overrideEntry.put("predicate", Map.of("revel_lib:active", 1.0));
            overrideEntry.put("model", activeModelRef);
            overrides.add(overrideEntry);

            Map<String, Object> activeObj = new LinkedHashMap<>();
            if (modelObj.containsKey("parent")) {
                activeObj.put("parent", modelObj.get("parent"));
            }
            activeObj.put("textures", Map.of("layer0", model.activeTexture().toString()));
            out.put("assets/" + ns + "/models/item/" + path + "_active.json", MiniJson.stringify(activeObj));
        }

        if (model.depletedTexture() != null) {
            String depletedModelRef = ns + ":item/" + path + "_depleted";
            Map<String, Object> overrideEntry = new LinkedHashMap<>();
            overrideEntry.put("predicate", Map.of("revel_lib:depleted", 1.0));
            overrideEntry.put("model", depletedModelRef);
            overrides.add(overrideEntry);

            Map<String, Object> depletedObj = new LinkedHashMap<>();
            if (modelObj.containsKey("parent")) {
                depletedObj.put("parent", modelObj.get("parent"));
            }
            depletedObj.put("textures", Map.of("layer0", model.depletedTexture().toString()));
            out.put("assets/" + ns + "/models/item/" + path + "_depleted.json", MiniJson.stringify(depletedObj));
        }

        if (!overrides.isEmpty()) {
            modelObj.put("overrides", overrides);
        }

        if (!modelObj.isEmpty()) {
            out.put("assets/" + ns + "/models/item/" + path + ".json", MiniJson.stringify(modelObj));
        }
        return out;
    }

    /**
     * Returns virtual texture path aliases ({@code assets/<ns>/textures/<path>.png} -> {@code assets/<ns>/<path>.png})
     * so PNGs placed in a unified folder (like {@code assets/<ns>/blocks/<name>.png} or {@code assets/<ns>/items/<name>.png}) are exposed to Minecraft's
     * texture atlas without copying them into {@code textures/block/} or {@code textures/item/}.
     */
    public static Map<String, String> textureAliases(BlockSettings settings) {
        Map<String, String> aliases = new LinkedHashMap<>();
        BlockModelSpec model = settings.model();
        if (model == null) {
            return aliases;
        }
        if (model.template() == BlockModelSpec.Template.BLOCKBENCH && model.blockbench() != null) {
            ResourceId tex = model.blockbench().textureId();
            addUnifiedTextureAlias(aliases, tex);
            model.blockbench().stateTextures().values().forEach(st -> addUnifiedTextureAlias(aliases, st));
        }
        model.textures().values().forEach(tex -> addUnifiedTextureAlias(aliases, tex));
        model.stateTextures().values().forEach(map ->
                map.values().forEach(tex -> addUnifiedTextureAlias(aliases, tex)));
        return aliases;
    }

    public static Map<String, String> textureAliases(ItemSettings settings) {
        Map<String, String> aliases = new LinkedHashMap<>();
        ItemModelSpec model = settings.model();
        if (model != null) {
            model.textures().values().forEach(tex -> addUnifiedTextureAlias(aliases, tex));
            if (model.activeTexture() != null) {
                addUnifiedTextureAlias(aliases, model.activeTexture());
            }
            if (model.depletedTexture() != null) {
                addUnifiedTextureAlias(aliases, model.depletedTexture());
            }
        }
        if (settings.wearable() != null) {
            addUnifiedTextureAlias(aliases, settings.wearable().armorLayerTexture());
            if (settings.wearable().depletedArmorLayerTexture() != null) {
                addUnifiedTextureAlias(aliases, settings.wearable().depletedArmorLayerTexture());
            }
        }
        return aliases;
    }

    /**
     * Synthesizes block loot tables for BOTH Minecraft 1.20.1 ({@code loot_tables/blocks/...})
     * and Minecraft 1.21.1 ({@code loot_table/blocks/...}) from {@link BlockSettings#loot()}.
     */
    public static Map<String, String> generateBlockData(ResourceId blockId, BlockSettings settings) {
        Objects.requireNonNull(blockId, "blockId");
        Objects.requireNonNull(settings, "settings");

        Map<String, String> out = new LinkedHashMap<>();
        BlockLootSpec loot = settings.loot();
        if (loot == null || loot.mode() == BlockLootSpec.Mode.CUSTOM) {
            return out;
        }

        String json = generateLootTableJson(blockId, loot);
        String ns = blockId.namespace();
        String path = blockId.path();
        out.put("data/" + ns + "/loot_tables/blocks/" + path + ".json", json);
        out.put("data/" + ns + "/loot_table/blocks/" + path + ".json", json);
        return out;
    }

    /**
     * Synthesizes dual-version Minecraft 1.20.1 ({@code tags/items/...}) and 1.21.1
     * ({@code tags/item/...}) accessory/Curios item tags for a single item declaring
     * {@link WearableSettings#accessorySlot()}.
     */
    public static Map<String, String> generateItemData(ResourceId itemId, ItemSettings settings) {
        Objects.requireNonNull(itemId, "itemId");
        Objects.requireNonNull(settings, "settings");
        return generateItemData(Map.of(itemId, settings));
    }

    /**
     * Synthesizes dual-version Minecraft 1.20.1 ({@code tags/items/...}) and 1.21.1
     * ({@code tags/item/...}) item tags for a batch of items declaring custom
     * {@link ItemSettings#itemTags()} and/or {@link WearableSettings#accessorySlot()} (Curios and
     * Fabric Trinkets), merging items sharing the same tag into a single JSON per version path.
     *
     * <p>An unqualified accessory slot name such as {@code "head"} emits both the {@code curios}
     * tag ({@code data/curios/tags/items/head.json} and {@code data/curios/tags/item/head.json})
     * and standard Fabric {@code trinkets} slot tags (e.g. {@code trinkets:head/face} and
     * {@code trinkets:head/hat}). Qualified names such as {@code "trinkets:head/hat"} emit only
     * that explicit namespace and path.</p>
     */
    public static Map<String, String> generateItemData(Map<ResourceId, ItemSettings> items) {
        Objects.requireNonNull(items, "items");

        Map<String, Set<String>> grouped = new LinkedHashMap<>();
        for (Map.Entry<ResourceId, ItemSettings> entry : items.entrySet()) {
            ResourceId itemId = Objects.requireNonNull(entry.getKey(), "itemId");
            ItemSettings settings = Objects.requireNonNull(entry.getValue(), "settings");
            for (ResourceId tag : settings.itemTags()) {
                grouped.computeIfAbsent(tag.toString(), ignored -> new LinkedHashSet<>()).add(itemId.toString());
            }
            WearableSettings wearable = settings.wearable();
            if (wearable == null) {
                continue;
            }
            String rawSlot = wearable.accessorySlot();
            if (rawSlot == null || rawSlot.isBlank()) {
                continue;
            }
            String normalized = rawSlot.trim().toLowerCase(Locale.ROOT);
            if (normalized.indexOf(':') >= 0) {
                grouped.computeIfAbsent(normalized, ignored -> new LinkedHashSet<>()).add(itemId.toString());
            } else {
                grouped.computeIfAbsent("curios:" + normalized, ignored -> new LinkedHashSet<>()).add(itemId.toString());
                for (String trinketTag : defaultTrinketsTagsForSlot(normalized)) {
                    grouped.computeIfAbsent(trinketTag, ignored -> new LinkedHashSet<>()).add(itemId.toString());
                }
            }
        }

        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : grouped.entrySet()) {
            String qualified = entry.getKey();
            int colon = qualified.indexOf(':');
            String tagNs = qualified.substring(0, colon);
            String tagPath = qualified.substring(colon + 1);

            Map<String, Object> tagJson = new LinkedHashMap<>();
            tagJson.put("replace", false);
            tagJson.put("values", new ArrayList<>(entry.getValue()));
            String json = MiniJson.stringify(tagJson);

            out.put("data/" + tagNs + "/tags/items/" + tagPath + ".json", json);
            out.put("data/" + tagNs + "/tags/item/" + tagPath + ".json", json);
        }
        return out;
    }

    /**
     * Synthesizes dual-version Minecraft 1.20.1 ({@code tags/items/}) and 1.21.1
     * ({@code tags/item/}) JSON files for a single {@link ItemTagSpec}, including nested and
     * optional ({@code required: false}) tag/item entries.
     */
    public static Map<String, String> generateItemTagData(ItemTagSpec spec) {
        return generateItemTagData(List.of(Objects.requireNonNull(spec, "spec")));
    }

    /**
     * Synthesizes dual-version item tag JSONs for a batch of {@link ItemTagSpec}s, merging
     * entries that target the same tag ID.
     */
    public static Map<String, String> generateItemTagData(List<ItemTagSpec> specs) {
        Objects.requireNonNull(specs, "specs");
        Map<ResourceId, Set<ItemTagSpec.Entry>> grouped = new LinkedHashMap<>();
        for (ItemTagSpec spec : specs) {
            Objects.requireNonNull(spec, "spec");
            grouped.computeIfAbsent(spec.tagId(), ignored -> new LinkedHashSet<>()).addAll(spec.entries());
        }

        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<ResourceId, Set<ItemTagSpec.Entry>> entry : grouped.entrySet()) {
            List<Object> values = new ArrayList<>();
            for (ItemTagSpec.Entry e : entry.getValue()) {
                String ref = (e.isTag() ? "#" : "") + e.id().toString();
                if (e.required()) {
                    values.add(ref);
                } else {
                    Map<String, Object> opt = new LinkedHashMap<>();
                    opt.put("id", ref);
                    opt.put("required", false);
                    values.add(opt);
                }
            }
            Map<String, Object> tagJson = new LinkedHashMap<>();
            tagJson.put("replace", false);
            tagJson.put("values", values);
            String json = MiniJson.stringify(tagJson);

            String ns = entry.getKey().namespace();
            String path = entry.getKey().path();
            out.put("data/" + ns + "/tags/items/" + path + ".json", json);
            out.put("data/" + ns + "/tags/item/" + path + ".json", json);
        }
        return out;
    }

    /**
     * Synthesizes dual-version Minecraft 1.20.1 ({@code data/<ns>/recipes/<path>.json}, result
     * key {@code "item"}) and 1.21.1 ({@code data/<ns>/recipe/<path>.json}, result key
     * {@code "id"}) JSON files for a single {@link RecipeSpec}.
     */
    public static Map<String, String> generateRecipeData(RecipeSpec recipe) {
        Objects.requireNonNull(recipe, "recipe");

        String ns = recipe.id().namespace();
        String path = recipe.id().path();
        if (recipe.type() == RecipeSpec.Type.DYNAMIC) {
            Map<String, Object> dynamicObj = new LinkedHashMap<>();
            dynamicObj.put("type", recipe.id().toString());
            dynamicObj.put("category", "misc");
            String dynamicJson = MiniJson.stringify(dynamicObj);
            Map<String, String> out = new LinkedHashMap<>();
            out.put("data/" + ns + "/recipes/" + path + ".json", dynamicJson);
            out.put("data/" + ns + "/recipe/" + path + ".json", dynamicJson);
            return out;
        }

        Map<String, Object> base = new LinkedHashMap<>();
        switch (recipe.type()) {
            case SHAPELESS -> {
                base.put("type", "minecraft:crafting_shapeless");
                if (recipe.group() != null && !recipe.group().isBlank()) {
                    base.put("group", recipe.group());
                }
                List<Map<String, Object>> ingredients = new ArrayList<>();
                for (RecipeSpec.Ingredient ing : recipe.ingredients()) {
                    ingredients.add(ingredientToJson(ing));
                }
                base.put("ingredients", ingredients);
            }
            case SHAPED -> {
                base.put("type", "minecraft:crafting_shaped");
                if (recipe.group() != null && !recipe.group().isBlank()) {
                    base.put("group", recipe.group());
                }
                base.put("pattern", new ArrayList<>(recipe.pattern()));
                Map<String, Object> key = new LinkedHashMap<>();
                for (Map.Entry<Character, RecipeSpec.Ingredient> entry : recipe.key().entrySet()) {
                    key.put(String.valueOf(entry.getKey()), ingredientToJson(entry.getValue()));
                }
                base.put("key", key);
            }
            case DYNAMIC -> throw new IllegalStateException("Handled above");
            case SMELTING, BLASTING -> {
                base.put("type", recipe.type() == RecipeSpec.Type.SMELTING ? "minecraft:smelting" : "minecraft:blasting");
                if (recipe.group() != null && !recipe.group().isBlank()) {
                    base.put("group", recipe.group());
                }
                base.put("ingredient", ingredientToJson(recipe.cookingIngredient()));
                base.put("experience", recipe.experience());
                base.put("cookingtime", recipe.cookingTime());

                Map<String, Object> legacyCook = new LinkedHashMap<>(base);
                legacyCook.put("result", recipe.resultItem().toString());

                Map<String, Object> modernCook = new LinkedHashMap<>(base);
                modernCook.put("result", Map.of("id", recipe.resultItem().toString()));

                Map<String, String> out = new LinkedHashMap<>();
                out.put("data/" + ns + "/recipes/" + path + ".json", MiniJson.stringify(legacyCook));
                out.put("data/" + ns + "/recipe/" + path + ".json", MiniJson.stringify(modernCook));
                return out;
            }
        }

        Map<String, Object> legacy = new LinkedHashMap<>(base);
        Map<String, Object> legacyResult = new LinkedHashMap<>();
        legacyResult.put("item", recipe.resultItem().toString());
        legacyResult.put("count", recipe.resultCount());
        legacy.put("result", legacyResult);

        Map<String, Object> modern = new LinkedHashMap<>(base);
        Map<String, Object> modernResult = new LinkedHashMap<>();
        modernResult.put("id", recipe.resultItem().toString());
        modernResult.put("count", recipe.resultCount());
        modern.put("result", modernResult);

        Map<String, String> out = new LinkedHashMap<>();
        out.put("data/" + ns + "/recipes/" + path + ".json", MiniJson.stringify(legacy));
        out.put("data/" + ns + "/recipe/" + path + ".json", MiniJson.stringify(modern));
        return out;
    }

    /**
     * Synthesizes dual-version Minecraft 1.20.1 / 1.21.1 JSON files for a list of {@link RecipeSpec}s.
     */
    public static Map<String, String> generateRecipeData(List<RecipeSpec> recipes) {
        Objects.requireNonNull(recipes, "recipes");
        Map<String, String> out = new LinkedHashMap<>();
        for (RecipeSpec recipe : recipes) {
            out.putAll(generateRecipeData(recipe));
        }
        return out;
    }

    /**
     * Synthesizes configured feature, placed feature, and Forge/NeoForge biome modifier JSONs for
     * an {@link OreGenerationSpec}.
     */
    public static Map<String, String> generateOreWorldgenData(OreGenerationSpec spec) {
        Objects.requireNonNull(spec, "spec");
        String ns = spec.id().namespace();
        String path = spec.id().path();
        String featureId = spec.id().toString();

        List<Map<String, Object>> targets = new ArrayList<>();
        targets.add(Map.of(
                "target", Map.of("predicate_type", "minecraft:tag_match", "tag", "minecraft:stone_ore_replaceables"),
                "state", Map.of("Name", spec.stoneOreBlock().toString())
        ));
        if (spec.deepslateOreBlock() != null) {
            targets.add(Map.of(
                    "target", Map.of("predicate_type", "minecraft:tag_match", "tag", "minecraft:deepslate_ore_replaceables"),
                    "state", Map.of("Name", spec.deepslateOreBlock().toString())
            ));
        }

        Map<String, Object> configured = new LinkedHashMap<>();
        configured.put("type", "minecraft:ore");
        configured.put("config", Map.of(
                "size", spec.veinSize(),
                "discard_chance_on_air_exposure", 0.0,
                "targets", targets
        ));

        Map<String, Object> height = new LinkedHashMap<>();
        height.put("type", spec.triangleDistribution() ? "minecraft:trapezoid" : "minecraft:uniform");
        height.put("min_inclusive", Map.of("absolute", spec.minY()));
        height.put("max_inclusive", Map.of("absolute", spec.maxY()));

        Map<String, Object> placed = new LinkedHashMap<>();
        placed.put("feature", featureId);
        placed.put("placement", List.of(
                Map.of("type", "minecraft:count", "count", spec.veinsPerChunk()),
                Map.of("type", "minecraft:in_square"),
                Map.of("type", "minecraft:height_range", "height", height),
                Map.of("type", "minecraft:biome")
        ));

        Map<String, Object> forgeMod = new LinkedHashMap<>();
        forgeMod.put("type", "forge:add_features");
        forgeMod.put("biomes", spec.biomeTag());
        forgeMod.put("features", featureId);
        forgeMod.put("step", "underground_ores");

        Map<String, Object> neoForgeMod = new LinkedHashMap<>();
        neoForgeMod.put("type", "neoforge:add_features");
        neoForgeMod.put("biomes", spec.biomeTag());
        neoForgeMod.put("features", featureId);
        neoForgeMod.put("step", "underground_ores");

        Map<String, String> out = new LinkedHashMap<>();
        out.put("data/" + ns + "/worldgen/configured_feature/" + path + ".json", MiniJson.stringify(configured));
        out.put("data/" + ns + "/worldgen/placed_feature/" + path + ".json", MiniJson.stringify(placed));
        out.put("data/" + ns + "/forge/biome_modifier/" + path + ".json", MiniJson.stringify(forgeMod));
        out.put("data/" + ns + "/neoforge/biome_modifier/" + path + ".json", MiniJson.stringify(neoForgeMod));
        return out;
    }

    public static Map<String, String> generateOreWorldgenData(List<OreGenerationSpec> specs) {
        Objects.requireNonNull(specs, "specs");
        Map<String, String> out = new LinkedHashMap<>();
        for (OreGenerationSpec spec : specs) {
            out.putAll(generateOreWorldgenData(spec));
        }
        return out;
    }

    private static Map<String, Object> ingredientToJson(RecipeSpec.Ingredient ingredient) {
        Map<String, Object> obj = new LinkedHashMap<>();
        obj.put(ingredient.isTag() ? "tag" : "item", ingredient.id().toString());
        return obj;
    }

    private static List<String> defaultTrinketsTagsForSlot(String slot) {
        return switch (slot) {
            case "head" -> List.of("trinkets:head/face", "trinkets:head/hat");
            case "necklace" -> List.of("trinkets:chest/necklace");
            case "back" -> List.of("trinkets:chest/back");
            case "belt" -> List.of("trinkets:legs/belt");
            case "ring" -> List.of("trinkets:hand/ring");
            case "hands", "gloves" -> List.of("trinkets:hand/glove");
            case "feet", "shoes" -> List.of("trinkets:feet/shoes");
            default -> List.of();
        };
    }

    private static void addUnifiedTextureAlias(Map<String, String> aliases, ResourceId tex) {
        if (tex == null || "minecraft".equals(tex.namespace())) {
            return;
        }
        String p = tex.path().endsWith(".png") ? tex.path().substring(0, tex.path().length() - 4) : tex.path();
        if (p.startsWith("blocks/") || p.startsWith("items/")) {
            aliases.put(
                    "assets/" + tex.namespace() + "/textures/" + p + ".png",
                    "assets/" + tex.namespace() + "/" + p + ".png"
            );
            aliases.put(
                    "assets/" + tex.namespace() + "/textures/" + p + ".png.mcmeta",
                    "assets/" + tex.namespace() + "/" + p + ".png.mcmeta"
            );
        }
    }

    private static String generateStairsBlockState(String baseModelRef) {
        Map<String, Object> variants = new LinkedHashMap<>();
        String[] facings = {"east", "west", "south", "north"};
        int[] baseY = {0, 180, 90, 270};
        String[] halves = {"bottom", "top"};
        String[] shapes = {"straight", "inner_left", "inner_right", "outer_left", "outer_right"};

        for (String half : halves) {
            boolean isTop = "top".equals(half);
            for (int f = 0; f < facings.length; f++) {
                String facing = facings[f];
                int yBase = baseY[f];
                for (String shape : shapes) {
                    String model = switch (shape) {
                        case "inner_left", "inner_right" -> baseModelRef + "_inner";
                        case "outer_left", "outer_right" -> baseModelRef + "_outer";
                        default -> baseModelRef;
                    };
                    int y = yBase;
                    if (!isTop) {
                        if ("inner_left".equals(shape) || "outer_left".equals(shape)) {
                            y = (yBase + 270) % 360;
                        }
                    } else {
                        if ("inner_right".equals(shape) || "outer_right".equals(shape)) {
                            y = (yBase + 90) % 360;
                        }
                    }
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("model", model);
                    if (isTop) {
                        entry.put("x", 180);
                    }
                    if (y != 0) {
                        entry.put("y", y);
                    }
                    if (isTop || y != 0) {
                        entry.put("uvlock", true);
                    }
                    variants.put("facing=" + facing + ",half=" + half + ",shape=" + shape, entry);
                }
            }
        }
        return MiniJson.stringify(Map.of("variants", variants));
    }

    private static String generateWallBlockState(String baseModelRef) {
        List<Object> multipart = new ArrayList<>();
        multipart.add(Map.of("when", Map.of("up", "true"), "apply", Map.of("model", baseModelRef + "_post")));
        String[] dirs = {"north", "east", "south", "west"};
        int[] rots = {0, 90, 180, 270};
        for (int i = 0; i < dirs.length; i++) {
            Map<String, Object> low = new LinkedHashMap<>();
            low.put("model", baseModelRef + "_side");
            if (rots[i] != 0) low.put("y", rots[i]);
            low.put("uvlock", true);
            multipart.add(Map.of("when", Map.of(dirs[i], "low"), "apply", low));

            Map<String, Object> tall = new LinkedHashMap<>();
            tall.put("model", baseModelRef + "_side_tall");
            if (rots[i] != 0) tall.put("y", rots[i]);
            tall.put("uvlock", true);
            multipart.add(Map.of("when", Map.of(dirs[i], "tall"), "apply", tall));
        }
        return MiniJson.stringify(Map.of("multipart", multipart));
    }

    private static String generateFenceBlockState(String baseModelRef) {
        List<Object> multipart = new ArrayList<>();
        multipart.add(Map.of("apply", Map.of("model", baseModelRef + "_post")));
        String[] dirs = {"north", "east", "south", "west"};
        int[] rots = {0, 90, 180, 270};
        for (int i = 0; i < dirs.length; i++) {
            Map<String, Object> side = new LinkedHashMap<>();
            side.put("model", baseModelRef + "_side");
            if (rots[i] != 0) side.put("y", rots[i]);
            side.put("uvlock", true);
            multipart.add(Map.of("when", Map.of(dirs[i], "true"), "apply", side));
        }
        return MiniJson.stringify(Map.of("multipart", multipart));
    }

    private static String generatePaneBlockState(String baseModelRef) {
        List<Object> multipart = new ArrayList<>();
        multipart.add(Map.of("apply", Map.of("model", baseModelRef + "_post")));
        multipart.add(Map.of("when", Map.of("north", "true"), "apply", Map.of("model", baseModelRef + "_side")));
        multipart.add(Map.of("when", Map.of("east", "true"), "apply", Map.of("model", baseModelRef + "_side", "y", 90)));
        multipart.add(Map.of("when", Map.of("south", "true"), "apply", Map.of("model", baseModelRef + "_side_alt")));
        multipart.add(Map.of("when", Map.of("west", "true"), "apply", Map.of("model", baseModelRef + "_side_alt", "y", 90)));
        multipart.add(Map.of("when", Map.of("north", "false"), "apply", Map.of("model", baseModelRef + "_noside")));
        multipart.add(Map.of("when", Map.of("east", "false"), "apply", Map.of("model", baseModelRef + "_noside_alt")));
        multipart.add(Map.of("when", Map.of("south", "false"), "apply", Map.of("model", baseModelRef + "_noside_alt", "y", 90)));
        multipart.add(Map.of("when", Map.of("west", "false"), "apply", Map.of("model", baseModelRef + "_noside", "y", 270)));
        return MiniJson.stringify(Map.of("multipart", multipart));
    }

    private static String generateStandardBlockState(BlockSettings settings, String modelRef) {
        String facingProp = findHorizontalFacingProperty(settings);
        Map<String, Object> variants = new LinkedHashMap<>();
        if (facingProp != null) {
            variants.put(facingProp + "=north", Map.of("model", modelRef));
            variants.put(facingProp + "=east", Map.of("model", modelRef, "y", 90));
            variants.put(facingProp + "=south", Map.of("model", modelRef, "y", 180));
            variants.put(facingProp + "=west", Map.of("model", modelRef, "y", 270));
        } else {
            variants.put("", Map.of("model", modelRef));
        }
        return MiniJson.stringify(Map.of("variants", variants));
    }

    private static String generateStateTextureBlockState(
            BlockSettings settings,
            String ns,
            String path,
            String stateProp,
            Map<String, ResourceId> stateTextures
    ) {
        String facingProp = findHorizontalFacingProperty(settings);
        Map<String, Object> variants = new LinkedHashMap<>();
        for (String value : stateTextures.keySet()) {
            String modelRef = ns + ":block/" + path + "_" + value;
            if (facingProp != null) {
                variants.put(facingProp + "=north," + stateProp + "=" + value, Map.of("model", modelRef));
                variants.put(facingProp + "=east," + stateProp + "=" + value, Map.of("model", modelRef, "y", 90));
                variants.put(facingProp + "=south," + stateProp + "=" + value, Map.of("model", modelRef, "y", 180));
                variants.put(facingProp + "=west," + stateProp + "=" + value, Map.of("model", modelRef, "y", 270));
            } else {
                variants.put(stateProp + "=" + value, Map.of("model", modelRef));
            }
        }
        return MiniJson.stringify(Map.of("variants", variants));
    }

    private static String findHorizontalFacingProperty(BlockSettings settings) {
        for (BlockStateProperty<?> prop : settings.stateProperties()) {
            if (prop.kind() == BlockStateProperty.Kind.DIRECTION) {
                return prop.name();
            }
        }
        return null;
    }

    private static String generateSurfaceWireBlockState() {
        List<Object> multipart = new ArrayList<>();

        List<Object> dotConditions = List.of(
                Map.of("north", "none", "east", "none", "south", "none", "west", "none"),
                Map.of("north", "side|up", "east", "side|up"),
                Map.of("east", "side|up", "south", "side|up"),
                Map.of("south", "side|up", "west", "side|up"),
                Map.of("west", "side|up", "north", "side|up")
        );
        multipart.add(Map.of("when", Map.of("OR", dotConditions), "apply", Map.of("model", "minecraft:block/redstone_dust_dot")));
        multipart.add(Map.of("when", Map.of("north", "side|up"), "apply", Map.of("model", "minecraft:block/redstone_dust_side0")));
        multipart.add(Map.of("when", Map.of("south", "side|up"), "apply", Map.of("model", "minecraft:block/redstone_dust_side_alt0")));
        multipart.add(Map.of("when", Map.of("east", "side|up"), "apply", Map.of("model", "minecraft:block/redstone_dust_side_alt1", "y", 270)));
        multipart.add(Map.of("when", Map.of("west", "side|up"), "apply", Map.of("model", "minecraft:block/redstone_dust_side1", "y", 270)));
        multipart.add(Map.of("when", Map.of("north", "up"), "apply", Map.of("model", "minecraft:block/redstone_dust_up")));
        multipart.add(Map.of("when", Map.of("east", "up"), "apply", Map.of("model", "minecraft:block/redstone_dust_up", "y", 90)));
        multipart.add(Map.of("when", Map.of("south", "up"), "apply", Map.of("model", "minecraft:block/redstone_dust_up", "y", 180)));
        multipart.add(Map.of("when", Map.of("west", "up"), "apply", Map.of("model", "minecraft:block/redstone_dust_up", "y", 270)));

        return MiniJson.stringify(Map.of("multipart", multipart));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> buildModelSubset(
            Map<String, Object> raw,
            String unifiedTextureRef,
            Set<Integer> allowedIndices,
            boolean stripAllRotations,
            boolean includeDisplay
    ) {
        Map<String, Object> model = new LinkedHashMap<>();
        if (raw.containsKey("credit")) {
            model.put("credit", raw.get("credit"));
        }
        if (raw.containsKey("texture_size")) {
            model.put("texture_size", raw.get("texture_size"));
        }

        // Rewrite all texture keys from Blockbench export to point to our unified texture
        Map<String, Object> textures = new LinkedHashMap<>();
        if (raw.get("textures") instanceof Map<?, ?> rawTex) {
            for (Object key : rawTex.keySet()) {
                textures.put(String.valueOf(key), unifiedTextureRef);
            }
        }
        textures.putIfAbsent("0", unifiedTextureRef);
        textures.putIfAbsent("particle", unifiedTextureRef);
        model.put("textures", textures);

        // Filter & sanitize elements
        List<Object> outElements = new ArrayList<>();
        if (raw.get("elements") instanceof List<?> rawElements) {
            for (int i = 0; i < rawElements.size(); i++) {
                if (allowedIndices != null && !allowedIndices.contains(i)) {
                    continue;
                }
                if (rawElements.get(i) instanceof Map<?, ?> elemMap) {
                    outElements.add(sanitizeElement((Map<String, Object>) elemMap, stripAllRotations));
                }
            }
        }
        model.put("elements", outElements);

        if (includeDisplay && raw.get("display") instanceof Map<?, ?> rawDisplay) {
            Map<String, Object> cleanDisplay = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : rawDisplay.entrySet()) {
                String slot = String.valueOf(entry.getKey());
                if (SUPPORTED_DISPLAY_SLOTS.contains(slot)) {
                    cleanDisplay.put(slot, entry.getValue());
                }
            }
            if (!cleanDisplay.isEmpty()) {
                model.put("display", cleanDisplay);
            }
        }

        return model;
    }

    private static Map<String, Object> sanitizeElement(Map<String, Object> elem, boolean stripAllRotations) {
        Map<String, Object> copy = new LinkedHashMap<>(elem);
        if (stripAllRotations) {
            copy.remove("rotation");
            return copy;
        }
        if (copy.get("rotation") instanceof Map<?, ?> rotMap) {
            Object angleObj = rotMap.get("angle");
            if (angleObj instanceof Number n) {
                double angle = n.doubleValue();
                if (!isStandardMinecraftAngle(angle)) {
                    // Strip non-22.5° angles (e.g. -12.5°) so 1.20.1 model loading never crashes
                    copy.remove("rotation");
                }
            }
        }
        return copy;
    }

    private static boolean isStandardMinecraftAngle(double angle) {
        double abs = Math.abs(angle);
        return Math.abs(abs - 0.0) < 1e-4
                || Math.abs(abs - 22.5) < 1e-4
                || Math.abs(abs - 45.0) < 1e-4;
    }

    private static Set<Integer> resolveGroupElementIndices(Map<String, Object> raw, String targetGroupName) {
        Set<Integer> indices = new LinkedHashSet<>();
        if (raw.get("groups") instanceof List<?> groups) {
            findGroupIndices(groups, targetGroupName, false, indices);
        }
        return indices;
    }

    private static void findGroupIndices(List<?> nodes, String targetName, boolean insideMatch, Set<Integer> out) {
        for (Object node : nodes) {
            if (node instanceof Number n) {
                if (insideMatch) {
                    out.add(n.intValue());
                }
            } else if (node instanceof Map<?, ?> groupMap) {
                boolean matched = insideMatch || targetName.equals(groupMap.get("name"));
                if (groupMap.get("children") instanceof List<?> children) {
                    findGroupIndices(children, targetName, matched, out);
                }
            }
        }
    }

    private static String generateLootTableJson(ResourceId blockId, BlockLootSpec loot) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("type", "minecraft:block");

        if (loot.mode() == BlockLootSpec.Mode.NONE) {
            root.put("pools", List.of());
            return MiniJson.stringify(root);
        }

        ResourceId dropItem = loot.mode() == BlockLootSpec.Mode.DROP_SELF ? blockId : loot.itemId();
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("type", "minecraft:item");
        entry.put("name", dropItem.toString());

        if (loot.minCount() != 1 || loot.maxCount() != 1) {
            Map<String, Object> countFn = new LinkedHashMap<>();
            countFn.put("function", "minecraft:set_count");
            if (loot.minCount() == loot.maxCount()) {
                countFn.put("count", loot.minCount());
            } else {
                countFn.put("count", Map.of(
                        "type", "minecraft:uniform",
                        "min", loot.minCount(),
                        "max", loot.maxCount()
                ));
            }
            entry.put("functions", List.of(countFn));
        }

        Map<String, Object> pool = new LinkedHashMap<>();
        pool.put("rolls", 1.0);
        pool.put("bonus_rolls", 0.0);
        pool.put("entries", List.of(entry));
        if (loot.survivesExplosion()) {
            pool.put("conditions", List.of(Map.of("condition", "minecraft:survives_explosion")));
        }

        root.put("pools", List.of(pool));
        return MiniJson.stringify(root);
    }
}
