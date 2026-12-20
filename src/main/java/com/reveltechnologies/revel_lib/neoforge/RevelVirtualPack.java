package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockModelSpec;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.enchantment.EnchantmentSettings;
import com.reveltechnologies.revel_lib.api.fluid.FluidSettings;
import com.reveltechnologies.revel_lib.api.resource.AdvancementSpec;
import com.reveltechnologies.revel_lib.api.resource.AutoResourceGenerator;
import com.reveltechnologies.revel_lib.api.resource.BlockTagSpec;
import com.reveltechnologies.revel_lib.api.resource.ItemTagSpec;
import com.reveltechnologies.revel_lib.api.resource.OreGenerationSpec;
import com.reveltechnologies.revel_lib.api.resource.RecipeSpec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class RevelVirtualPack implements PackResources {
    private final PackLocationInfo locationInfo;
    private final PackType packType;
    private final Map<String, byte[]> files = new HashMap<>();
    private final Map<String, String> textureAliases = new HashMap<>();
    private final Set<String> namespaces = new HashSet<>();

    public RevelVirtualPack(PackType packType) {
        this.packType = packType;
        String id = packType == PackType.CLIENT_RESOURCES ? "revel_lib_virtual_assets" : "revel_lib_virtual_data";
        String title = packType == PackType.CLIENT_RESOURCES ? "Revel Lib Generated Assets" : "Revel Lib Generated Data";
        this.locationInfo = new PackLocationInfo(id, Component.literal(title), PackSource.BUILT_IN, Optional.empty());
        buildEntries();
    }

    public Pack createPack() {
        return Pack.readMetaAndCreate(
                locationInfo,
                new Pack.ResourcesSupplier() {
                    @Override
                    public PackResources openPrimary(PackLocationInfo info) {
                        return RevelVirtualPack.this;
                    }

                    @Override
                    public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                        return RevelVirtualPack.this;
                    }
                },
                packType,
                new PackSelectionConfig(true, Pack.Position.TOP, true)
        );
    }

    private void buildEntries() {
        if (packType == PackType.CLIENT_RESOURCES) {
            for (Map.Entry<ResourceId, BlockSettings> entry : NeoForgeRegistryService.getAllBlockSettings().entrySet()) {
                ResourceId id = entry.getKey();
                BlockSettings settings = entry.getValue();
                String rawModelJson = null;
                BlockModelSpec model = settings.model();
                if (model != null && model.template() == BlockModelSpec.Template.BLOCKBENCH && model.blockbench() != null) {
                    rawModelJson = readModResourceAsString(model.blockbench().assetId().namespace(),
                            "assets/" + model.blockbench().assetId().namespace() + "/" + model.blockbench().modelResourcePath());
                }
                AutoResourceGenerator.generateBlockAssets(id, settings, rawModelJson).forEach(this::putText);
                textureAliases.putAll(AutoResourceGenerator.textureAliases(settings));
            }
            for (Map.Entry<ResourceId, ItemSettings> entry : NeoForgeRegistryService.getAllItemSettings().entrySet()) {
                AutoResourceGenerator.generateItemAssets(entry.getKey(), entry.getValue()).forEach(this::putText);
                textureAliases.putAll(AutoResourceGenerator.textureAliases(entry.getValue()));
            }
            for (FluidSettings fluidSettings : NeoForgeRegistryService.getAllFluidSettings().values()) {
                textureAliases.putAll(AutoResourceGenerator.textureAliases(fluidSettings));
            }
            for (String aliasPath : textureAliases.keySet()) {
                registerNamespace(aliasPath);
            }
        } else {
            for (Map.Entry<ResourceId, BlockSettings> entry : NeoForgeRegistryService.getAllBlockSettings().entrySet()) {
                AutoResourceGenerator.generateBlockData(entry.getKey(), entry.getValue()).forEach(this::putText);
            }
            AutoResourceGenerator.generateBlockTagData(NeoForgeRegistryService.getAllBlockSettings()).forEach(this::putText);
            List<BlockTagSpec> blockTags = NeoForgeRegistryService.getAllBlockTags();
            if (!blockTags.isEmpty()) {
                AutoResourceGenerator.generateBlockTagData(blockTags).forEach(this::putText);
            }
            AutoResourceGenerator.generateItemData(NeoForgeRegistryService.getAllItemSettings()).forEach(this::putText);
            List<ItemTagSpec> itemTags = NeoForgeRegistryService.getAllItemTags();
            if (!itemTags.isEmpty()) {
                AutoResourceGenerator.generateItemTagData(itemTags).forEach(this::putText);
            }
            List<RecipeSpec> recipes = NeoForgeRegistryService.getAllRecipes();
            if (!recipes.isEmpty()) {
                AutoResourceGenerator.generateRecipeData(recipes).forEach(this::putText);
            }
            List<OreGenerationSpec> ores = NeoForgeRegistryService.getAllOreGenerations();
            if (!ores.isEmpty()) {
                AutoResourceGenerator.generateOreWorldgenData(ores).forEach(this::putText);
            }
            List<AdvancementSpec> advancements = NeoForgeRegistryService.getAllAdvancements();
            if (!advancements.isEmpty()) {
                AutoResourceGenerator.generateAdvancementData(advancements).forEach(this::putText);
            }
            for (Map.Entry<ResourceId, EnchantmentSettings> entry : NeoForgeRegistryService.getAllEnchantments().entrySet()) {
                AutoResourceGenerator.generateEnchantmentData(entry.getKey(), entry.getValue()).forEach(this::putText);
            }
        }
    }

    private void putText(String path, String content) {
        if (path == null || content == null) {
            return;
        }
        files.put(path, content.getBytes(StandardCharsets.UTF_8));
        registerNamespace(path);
    }

    private void registerNamespace(String path) {
        String prefix = packType == PackType.CLIENT_RESOURCES ? "assets/" : "data/";
        if (path.startsWith(prefix)) {
            int slash = path.indexOf('/', prefix.length());
            if (slash > prefix.length()) {
                namespaces.add(path.substring(prefix.length(), slash));
            }
        }
    }

    private static String readModResourceAsString(String namespace, String resourcePath) {
        byte[] bytes = readModResourceBytes(namespace, resourcePath);
        return bytes != null ? new String(bytes, StandardCharsets.UTF_8) : null;
    }

    private static byte[] readModResourceBytes(String namespace, String resourcePath) {
        if (ModList.get() != null) {
            var containerOpt = ModList.get().getModContainerById(namespace);
            if (containerOpt.isPresent()) {
                Path p = containerOpt.get().getModInfo().getOwningFile().getFile().findResource(resourcePath.split("/"));
                if (p != null && Files.isRegularFile(p)) {
                    try {
                        return Files.readAllBytes(p);
                    } catch (IOException ignored) {
                    }
                }
            }
        }
        try (InputStream is = RevelVirtualPack.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is != null) {
                return is.readAllBytes();
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        return null;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        if (type != this.packType) {
            return null;
        }
        String key = (type == PackType.CLIENT_RESOURCES ? "assets/" : "data/") + location.getNamespace() + "/" + location.getPath();
        byte[] direct = files.get(key);
        if (direct != null) {
            return () -> new ByteArrayInputStream(direct);
        }
        String aliasTarget = textureAliases.get(key);
        if (aliasTarget != null) {
            byte[] aliased = readModResourceBytes(location.getNamespace(), aliasTarget);
            if (aliased != null) {
                return () -> new ByteArrayInputStream(aliased);
            }
        }
        if (key.endsWith(".png.mcmeta")) {
            String pngKey = key.substring(0, key.length() - ".mcmeta".length());
            String pngAliasTarget = textureAliases.get(pngKey);
            if (pngAliasTarget != null) {
                byte[] mcmetaBytes = readModResourceBytes(location.getNamespace(), pngAliasTarget + ".mcmeta");
                if (mcmetaBytes != null) {
                    return () -> new ByteArrayInputStream(mcmetaBytes);
                }
            }
        }
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        if (type != this.packType) {
            return;
        }
        String prefix = (type == PackType.CLIENT_RESOURCES ? "assets/" : "data/") + namespace + "/" + path;
        for (Map.Entry<String, byte[]> entry : files.entrySet()) {
            String k = entry.getKey();
            if (k.startsWith(prefix)) {
                String rel = k.substring(((type == PackType.CLIENT_RESOURCES ? "assets/" : "data/") + namespace + "/").length());
                byte[] bytes = entry.getValue();
                output.accept(ResourceLocation.fromNamespaceAndPath(namespace, rel), () -> new ByteArrayInputStream(bytes));
            }
        }
        for (Map.Entry<String, String> entry : textureAliases.entrySet()) {
            String k = entry.getKey();
            if (k.startsWith(prefix)) {
                String rel = k.substring(((type == PackType.CLIENT_RESOURCES ? "assets/" : "data/") + namespace + "/").length());
                String target = entry.getValue();
                byte[] aliased = readModResourceBytes(namespace, target);
                if (aliased != null) {
                    output.accept(ResourceLocation.fromNamespaceAndPath(namespace, rel), () -> new ByteArrayInputStream(aliased));
                }
                byte[] mcmeta = readModResourceBytes(namespace, target + ".mcmeta");
                if (mcmeta != null) {
                    output.accept(ResourceLocation.fromNamespaceAndPath(namespace, rel + ".mcmeta"), () -> new ByteArrayInputStream(mcmeta));
                }
            }
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return type == this.packType ? namespaces : Set.of();
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) {
        if ("pack".equals(deserializer.getMetadataSectionName())) {
            int format = packType == PackType.CLIENT_RESOURCES ? 34 : 48;
            String json = "{\"description\":\"Revel Lib generated resources\",\"pack_format\":" + format + "}";
            try {
                com.google.gson.JsonObject obj = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
                return deserializer.fromJson(obj);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    @Override
    public PackLocationInfo location() {
        return locationInfo;
    }

    @Override
    public void close() {
    }
}
