package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.RegistryService;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.item.CreativeTabEntry;
import com.reveltechnologies.revel_lib.api.item.CreativeTabSettings;
import com.reveltechnologies.revel_lib.api.media.ParticleSettings;
import com.reveltechnologies.revel_lib.api.media.SoundEventSettings;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FabricRegistryService implements RegistryService {
    private static final Map<ResourceId, Block> REGISTERED_BLOCKS = new LinkedHashMap<>();
    private static final Map<ResourceId, BlockEntityType<RevelBlockEntity>> REGISTERED_BE_TYPES = new LinkedHashMap<>();
    private static final Map<ResourceId, BlockEntityTypeSettings> BE_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, ScreenHandler> SCREEN_HANDLERS = new LinkedHashMap<>();

    @Override
    public void registerItem(String modId, String name, ItemSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        ResourceLocation rl = FabricTypeConverters.toResourceLocation(id);
        RevelItem item = Registry.register(BuiltInRegistries.ITEM, rl, new RevelItem(id, settings));
        if (settings.burnTimeTicks() > 0) {
            FuelRegistry.INSTANCE.add(item, settings.burnTimeTicks());
        }
        if (settings.creativeTab() != null) {
            addToCreativeTab(settings.creativeTab(), CreativeTabEntry.of(id));
        }
    }

    @Override
    public void registerBlock(String modId, String name, BlockSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        ResourceLocation rl = FabricTypeConverters.toResourceLocation(id);
        RevelBlock block = Registry.register(BuiltInRegistries.BLOCK, rl, new RevelBlock(id, settings));
        REGISTERED_BLOCKS.put(id, block);

        if (settings.registerBlockItem()) {
            BlockItem blockItem = Registry.register(
                    BuiltInRegistries.ITEM,
                    rl,
                    new BlockItem(block, RevelItem.buildProperties(settings.blockItemSettings()))
            );
            if (settings.blockItemSettings().burnTimeTicks() > 0) {
                FuelRegistry.INSTANCE.add(blockItem, settings.blockItemSettings().burnTimeTicks());
            }
            ResourceId tab = settings.creativeTab() != null ? settings.creativeTab() : settings.blockItemSettings().creativeTab();
            if (tab != null) {
                addToCreativeTab(tab, CreativeTabEntry.of(id));
            }
        }
    }

    @Override
    public void registerSound(String modId, String name, SoundEventSettings settings) {
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(modId, name);
        SoundEvent event = settings.fixedRange() != null
                ? SoundEvent.createFixedRangeEvent(rl, settings.fixedRange())
                : SoundEvent.createVariableRangeEvent(rl);
        Registry.register(BuiltInRegistries.SOUND_EVENT, rl, event);
    }

    @Override
    public void registerParticle(String modId, String name, ParticleSettings settings) {
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(modId, name);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, rl, FabricParticleTypes.simple(settings.overrideLimiter()));
    }

    @Override
    public void registerCreativeTab(String modId, String name, CreativeTabSettings settings) {
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(modId, name);
        CreativeModeTab.Builder builder = FabricItemGroup.builder()
                .title(Component.translatable(settings.titleKey()))
                .icon(() -> {
                    Item icon = BuiltInRegistries.ITEM.get(FabricTypeConverters.toResourceLocation(settings.iconItemId()));
                    return icon != null ? new ItemStack(icon) : ItemStack.EMPTY;
                })
                .displayItems((params, output) -> {
                    for (CreativeTabEntry entry : settings.resolvedEntries()) {
                        Item item = BuiltInRegistries.ITEM.get(FabricTypeConverters.toResourceLocation(entry.itemId()));
                        if (item != null) {
                            output.accept(new ItemStack(item, entry.count()), toTabVisibility(entry.visibility()));
                        }
                    }
                });
        if (settings.hideTitle()) {
            builder.hideTitle();
        }
        if (settings.alignedRight()) {
            builder.alignedRight();
        }
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, rl, builder.build());
    }

    @Override
    public void addToCreativeTab(ResourceId tabId, List<CreativeTabEntry> entries) {
        ResourceKey<CreativeModeTab> key = ResourceKey.create(
                Registries.CREATIVE_MODE_TAB,
                FabricTypeConverters.toResourceLocation(tabId)
        );
        List<CreativeTabEntry> copy = List.copyOf(entries);
        ItemGroupEvents.modifyEntriesEvent(key).register(tabEntries -> {
            for (CreativeTabEntry entry : copy) {
                Item item = BuiltInRegistries.ITEM.get(FabricTypeConverters.toResourceLocation(entry.itemId()));
                if (item == null) {
                    continue;
                }
                ItemStack stack = new ItemStack(item, entry.count());
                if (entry.anchorPosition() != CreativeTabEntry.AnchorPosition.NONE && entry.anchorItemId() != null) {
                    Item anchor = BuiltInRegistries.ITEM.get(FabricTypeConverters.toResourceLocation(entry.anchorItemId()));
                    if (anchor != null) {
                        if (entry.anchorPosition() == CreativeTabEntry.AnchorPosition.BEFORE) {
                            tabEntries.addBefore(anchor, stack);
                        } else {
                            tabEntries.addAfter(anchor, stack);
                        }
                        continue;
                    }
                }
                tabEntries.accept(stack, toTabVisibility(entry.visibility()));
            }
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public void registerBlockEntity(String modId, String name, BlockEntityTypeSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        ResourceLocation rl = FabricTypeConverters.toResourceLocation(id);
        BE_SETTINGS.put(id, settings);

        List<Block> blocks = new ArrayList<>();
        for (ResourceId blockId : settings.validBlocks()) {
            Block b = REGISTERED_BLOCKS.get(blockId);
            if (b == null) {
                b = BuiltInRegistries.BLOCK.get(FabricTypeConverters.toResourceLocation(blockId));
            }
            if (b != null) {
                blocks.add(b);
            }
        }

        final BlockEntityType<RevelBlockEntity>[] holder = new BlockEntityType[1];
        BlockEntityType<RevelBlockEntity> type = FabricBlockEntityTypeBuilder.create(
                (pos, state) -> new RevelBlockEntity(holder[0], pos, state, settings.factory().get()),
                blocks.toArray(new Block[0])
        ).build();
        holder[0] = type;

        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, rl, type);
        REGISTERED_BE_TYPES.put(id, type);
    }

    @Override
    public void registerScreen(String modId, String name, ScreenHandler handler) {
        SCREEN_HANDLERS.put(ResourceId.of(modId, name), handler);
    }

    private static CreativeModeTab.TabVisibility toTabVisibility(CreativeTabEntry.Visibility vis) {
        return switch (vis) {
            case PARENT_AND_SEARCH_TABS -> CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
            case PARENT_TAB_ONLY -> CreativeModeTab.TabVisibility.PARENT_TAB_ONLY;
            case SEARCH_TAB_ONLY -> CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY;
        };
    }

    public static Map<ResourceId, Block> getRegisteredBlocks() {
        return Collections.unmodifiableMap(REGISTERED_BLOCKS);
    }

    public static BlockEntityType<RevelBlockEntity> getBlockEntityType(ResourceId id) {
        return REGISTERED_BE_TYPES.get(id);
    }

    public static BlockEntityTypeSettings getBlockEntitySettings(ResourceId id) {
        return BE_SETTINGS.get(id);
    }

    public static Map<ResourceId, BlockEntityTypeSettings> getAllBlockEntitySettings() {
        return Collections.unmodifiableMap(BE_SETTINGS);
    }

    public static ScreenHandler getScreenHandler(ResourceId id) {
        return SCREEN_HANDLERS.get(id);
    }
}
