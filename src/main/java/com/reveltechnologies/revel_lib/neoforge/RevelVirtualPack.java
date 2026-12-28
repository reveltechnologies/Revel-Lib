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
    private final Set<String> wearableTextureKeys = new HashSet<>();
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
                Map<String, String> itemAliases = AutoResourceGenerator.textureAliases(entry.getValue());
                textureAliases.putAll(itemAliases);
                if (entry.getValue().wearable() != null) {
                    var wearable = entry.getValue().wearable();
                    wearableTextureKeys.addAll(itemAliases.keySet());
                    ResourceId baseTex = wearable.armorLayerTexture();
                    if (baseTex != null) {
                        String baseKey = "assets/" + baseTex.namespace() + "/textures/" + baseTex.path() + ".png";
                        wearableTextureKeys.add(baseKey);
                        if (wearable.isAnimated() && wearable.animationFrames() > 1) {
                            String aliasTarget = itemAliases.getOrDefault(baseKey, "assets/" + baseTex.namespace() + "/" + baseTex.path() + ".png");
                            byte[] stripBytes = readModResourceBytes(baseTex.namespace(), aliasTarget);
                            if (stripBytes != null) {
                                try {
                                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new ByteArrayInputStream(stripBytes));
                                    if (img != null) {
                                        int frames = wearable.animationFrames();
                                        int frameHeight = img.getHeight() / frames;
                                        if (frameHeight > 0) {
                                            for (int i = 0; i < frames; i++) {
                                                java.awt.image.BufferedImage frame = img.getSubimage(0, i * frameHeight, img.getWidth(), frameHeight);
                                                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                                                javax.imageio.ImageIO.write(frame, "PNG", baos);
                                                String frameKey = "assets/" + baseTex.namespace() + "/textures/" + baseTex.path() + "_frame_" + i + ".png";
                                                files.put(frameKey, baos.toByteArray());
                                                registerNamespace(frameKey);
                                            }
                                        }
                                    }
                                } catch (IOException ignored) {
                                }
                            }
                        }
                    }
                    for (ResourceId stateTex : wearable.stateTextures().values()) {
                        if (stateTex != null) {
                            wearableTextureKeys.add("assets/" + stateTex.namespace() + "/textures/" + stateTex.path() + ".png");
                        }
                    }
                }
            }
            for (FluidSettings fluidSettings : NeoForgeRegistryService.getAllFluidSettings().values()) {
                textureAliases.putAll(AutoResourceGenerator.textureAliases(fluidSettings));
            }
            Set<String> extraAtlasDirs = new java.util.TreeSet<>();
            for (String aliasPath : textureAliases.keySet()) {
                registerNamespace(aliasPath);
                int texIdx = aliasPath.indexOf("/textures/");
                if (texIdx >= 0) {
                    int start = texIdx + "/textures/".length();
                    int nextSlash = aliasPath.indexOf('/', start);
                    if (nextSlash > start) {
                        String dir = aliasPath.substring(start, nextSlash);
                        if (!"block".equals(dir) && !"item".equals(dir)) {
                            extraAtlasDirs.add(dir);
                        }
                    }
                }
            }
            if (!extraAtlasDirs.isEmpty()) {
                StringBuilder sources = new StringBuilder();
                boolean first = true;
                for (String dir : extraAtlasDirs) {
                    if (!first) {
                        sources.append(',');
                    }
                    first = false;
                    sources.append("{\"type\":\"directory\",\"source\":\"").append(dir)
                            .append("\",\"prefix\":\"").append(dir).append("/\"}");
                }
                putText("assets/minecraft/atlases/blocks.json", "{\"sources\":[" + sources + "]}");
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
            List<com.reveltechnologies.revel_lib.api.resource.EntityTagSpec> entityTags = NeoForgeRegistryService.getAllEntityTags();
            if (!entityTags.isEmpty()) {
                AutoResourceGenerator.generateEntityTagData(entityTags).forEach(this::putText);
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

    private static byte[] stripUtf8Bom(byte[] bytes) {
        if (bytes != null && bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF) {
            return java.util.Arrays.copyOfRange(bytes, 3, bytes.length);
        }
        return bytes;
    }

    private static String readModResourceAsString(String namespace, String resourcePath) {
        byte[] bytes = readModResourceBytes(namespace, resourcePath);
        if (bytes == null) {
            return null;
        }
        return new String(stripUtf8Bom(bytes), StandardCharsets.UTF_8);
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

    private static byte[] cropWearableStripIfNeeded(String key, byte[] bytes) {
        if (bytes == null || bytes.length == 0 || !key.endsWith(".png")) {
            return bytes;
        }
        try {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(new ByteArrayInputStream(bytes));
            if (img != null && img.getWidth() == 64 && img.getHeight() > 32 && img.getHeight() % 32 == 0) {
                java.awt.image.BufferedImage cropped = img.getSubimage(0, 0, 64, 32);
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                javax.imageio.ImageIO.write(cropped, "PNG", baos);
                return baos.toByteArray();
            }
        } catch (IOException ignored) {
        }
        return bytes;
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
                byte[] out = wearableTextureKeys.contains(key) ? cropWearableStripIfNeeded(key, aliased) : aliased;
                return () -> new ByteArrayInputStream(out);
            }
        }
        if (key.endsWith(".png.mcmeta")) {
            String pngKey = key.substring(0, key.length() - ".mcmeta".length());
            String pngAliasTarget = textureAliases.get(pngKey);
            if (pngAliasTarget != null) {
                byte[] mcmetaBytes = stripUtf8Bom(readModResourceBytes(location.getNamespace(), pngAliasTarget + ".mcmeta"));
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
        String normalizedPath = (path != null && !path.isEmpty() && !path.endsWith("/")) ? (path + "/") : (path == null ? "" : path);
        String prefix = (type == PackType.CLIENT_RESOURCES ? "assets/" : "data/") + namespace + "/" + normalizedPath;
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
                byte[] mcmeta = stripUtf8Bom(readModResourceBytes(namespace, target + ".mcmeta"));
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
