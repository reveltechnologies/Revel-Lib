package com.reveltechnologies.revel_lib.api;

import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.client.KeyMappingSpec;
import com.reveltechnologies.revel_lib.api.command.CommandSpec;
import com.reveltechnologies.revel_lib.api.compat.RecipeViewerInfoSpec;
import com.reveltechnologies.revel_lib.api.config.ConfigService;
import com.reveltechnologies.revel_lib.api.config.ConfigSpec;
import com.reveltechnologies.revel_lib.api.effect.PotionSettings;
import com.reveltechnologies.revel_lib.api.effect.StatusEffectSettings;
import com.reveltechnologies.revel_lib.api.enchantment.EnchantmentSettings;
import com.reveltechnologies.revel_lib.api.entity.EntitySettings;
import com.reveltechnologies.revel_lib.api.fluid.FluidSettings;
import com.reveltechnologies.revel_lib.api.hud.HudOverlayProvider;
import com.reveltechnologies.revel_lib.api.item.CreativeTabEntry;
import com.reveltechnologies.revel_lib.api.item.CreativeTabSettings;
import com.reveltechnologies.revel_lib.api.media.ParticleSettings;
import com.reveltechnologies.revel_lib.api.media.SoundEventSettings;
import com.reveltechnologies.revel_lib.api.resource.AdvancementSpec;
import com.reveltechnologies.revel_lib.api.resource.BlockTagSpec;
import com.reveltechnologies.revel_lib.api.resource.ItemTagSpec;
import com.reveltechnologies.revel_lib.api.resource.OreGenerationSpec;
import com.reveltechnologies.revel_lib.api.resource.RecipeSpec;
import com.reveltechnologies.revel_lib.api.trade.VillagerProfessionSpec;
import com.reveltechnologies.revel_lib.api.trade.VillagerTradeSpec;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;

import java.util.List;
import java.util.ServiceLoader;

public interface RegistryService {
    RegistryService INSTANCE = ServiceLoader.load(RegistryService.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No platform RegistryService implementation found!"));

    void registerItem(String modId, String name, ItemSettings settings);

    default ResourceId registerItem(ResourceId id, ItemSettings settings) {
        registerItem(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerBlock(String modId, String name, BlockSettings settings) {
        throw new UnsupportedOperationException("registerBlock is not implemented by this platform adapter yet.");
    }

    default ResourceId registerBlock(ResourceId id, BlockSettings settings) {
        registerBlock(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerSound(String modId, String name, SoundEventSettings settings) {
        throw new UnsupportedOperationException("registerSound is not implemented by this platform adapter yet.");
    }

    default ResourceId registerSound(ResourceId id, SoundEventSettings settings) {
        registerSound(id.namespace(), id.path(), settings);
        return id;
    }

    default ResourceId registerSound(String modId, String name) {
        return registerSound(ResourceId.of(modId, name), SoundEventSettings.defaults());
    }

    default void registerParticle(String modId, String name, ParticleSettings settings) {
        throw new UnsupportedOperationException("registerParticle is not implemented by this platform adapter yet.");
    }

    default ResourceId registerParticle(ResourceId id, ParticleSettings settings) {
        registerParticle(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerCreativeTab(String modId, String name, CreativeTabSettings settings) {
        throw new UnsupportedOperationException("registerCreativeTab is not implemented by this platform adapter yet.");
    }

    default ResourceId registerCreativeTab(ResourceId id, CreativeTabSettings settings) {
        registerCreativeTab(id.namespace(), id.path(), settings);
        return id;
    }

    default void addToCreativeTab(ResourceId tabId, List<CreativeTabEntry> entries) {
        throw new UnsupportedOperationException("addToCreativeTab is not implemented by this platform adapter yet.");
    }

    default void addToCreativeTab(ResourceId tabId, CreativeTabEntry... entries) {
        addToCreativeTab(tabId, List.of(entries));
    }

    default void registerBlockEntity(String modId, String name, BlockEntityTypeSettings settings) {
        throw new UnsupportedOperationException("registerBlockEntity is not implemented by this platform adapter yet.");
    }

    default ResourceId registerBlockEntity(ResourceId id, BlockEntityTypeSettings settings) {
        registerBlockEntity(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerScreen(String modId, String name, ScreenHandler handler) {
        throw new UnsupportedOperationException("registerScreen is not implemented by this platform adapter yet.");
    }

    default ResourceId registerScreen(ResourceId id, ScreenHandler handler) {
        registerScreen(id.namespace(), id.path(), handler);
        return id;
    }

    default void registerHudOverlay(String modId, String name, HudOverlayProvider provider) {
        throw new UnsupportedOperationException("registerHudOverlay is not implemented by this platform adapter yet.");
    }

    default ResourceId registerHudOverlay(ResourceId id, HudOverlayProvider provider) {
        registerHudOverlay(id.namespace(), id.path(), provider);
        return id;
    }

    default void registerRecipe(RecipeSpec recipe) {
        throw new UnsupportedOperationException("registerRecipe is not implemented by this platform adapter yet.");
    }

    default void registerOreGeneration(OreGenerationSpec spec) {
        throw new UnsupportedOperationException("registerOreGeneration is not implemented by this platform adapter yet.");
    }

    default void registerItemTag(ItemTagSpec spec) {
        throw new UnsupportedOperationException("registerItemTag is not implemented by this platform adapter yet.");
    }

    default void registerRecipeViewerInfo(RecipeViewerInfoSpec spec) {
        throw new UnsupportedOperationException("registerRecipeViewerInfo is not implemented by this platform adapter yet.");
    }

    default void registerConfig(String modId, ConfigSpec spec) {
        ConfigService.INSTANCE.register(modId, spec);
    }

    default void registerCommand(CommandSpec command) {
        throw new UnsupportedOperationException("registerCommand is not implemented by this platform adapter yet.");
    }

    default void registerEntity(String modId, String name, EntitySettings settings) {
        throw new UnsupportedOperationException("registerEntity is not implemented by this platform adapter yet.");
    }

    default ResourceId registerEntity(ResourceId id, EntitySettings settings) {
        registerEntity(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerStatusEffect(String modId, String name, StatusEffectSettings settings) {
        throw new UnsupportedOperationException("registerStatusEffect is not implemented by this platform adapter yet.");
    }

    default ResourceId registerStatusEffect(ResourceId id, StatusEffectSettings settings) {
        registerStatusEffect(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerPotion(String modId, String name, PotionSettings settings) {
        throw new UnsupportedOperationException("registerPotion is not implemented by this platform adapter yet.");
    }

    default ResourceId registerPotion(ResourceId id, PotionSettings settings) {
        registerPotion(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerFluid(String modId, String name, FluidSettings settings) {
        throw new UnsupportedOperationException("registerFluid is not implemented by this platform adapter yet.");
    }

    default ResourceId registerFluid(ResourceId id, FluidSettings settings) {
        registerFluid(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerEnchantment(String modId, String name, EnchantmentSettings settings) {
        throw new UnsupportedOperationException("registerEnchantment is not implemented by this platform adapter yet.");
    }

    default ResourceId registerEnchantment(ResourceId id, EnchantmentSettings settings) {
        registerEnchantment(id.namespace(), id.path(), settings);
        return id;
    }

    default void registerKeyMapping(KeyMappingSpec keyMapping) {
        throw new UnsupportedOperationException("registerKeyMapping is not implemented by this platform adapter yet.");
    }

    default void registerVillagerTrade(VillagerTradeSpec trade) {
        throw new UnsupportedOperationException("registerVillagerTrade is not implemented by this platform adapter yet.");
    }

    default void registerVillagerProfession(VillagerProfessionSpec profession) {
        throw new UnsupportedOperationException("registerVillagerProfession is not implemented by this platform adapter yet.");
    }

    default void registerBlockTag(BlockTagSpec spec) {
        throw new UnsupportedOperationException("registerBlockTag is not implemented by this platform adapter yet.");
    }

    default void registerAdvancement(AdvancementSpec spec) {
        throw new UnsupportedOperationException("registerAdvancement is not implemented by this platform adapter yet.");
    }

    default void registerEntityTag(com.reveltechnologies.revel_lib.api.resource.EntityTagSpec spec) {
        throw new UnsupportedOperationException("registerEntityTag is not implemented by this platform adapter yet.");
    }

    default void registerEntityScreen(ResourceId id, com.reveltechnologies.revel_lib.api.ui.EntityScreenHandler handler) {
        throw new UnsupportedOperationException("registerEntityScreen is not implemented by this platform adapter yet.");
    }

    default void registerDynamicRecipeViewerInfo(java.util.function.Supplier<java.util.List<com.reveltechnologies.revel_lib.api.compat.RecipeViewerInfoSpec>> provider) {
    }
}
