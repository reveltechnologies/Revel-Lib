package com.reveltechnologies.revel_lib.forge;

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
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ForgeRegistryService implements RegistryService {
    private static final Map<String, DeferredRegister<Item>> ITEM_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<Block>> BLOCK_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<SoundEvent>> SOUND_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<ParticleType<?>>> PARTICLE_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<CreativeModeTab>> TAB_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<BlockEntityType<?>>> BE_REGISTERS = new HashMap<>();

    private static final Map<ResourceId, RegistryObject<Block>> REGISTERED_BLOCKS = new LinkedHashMap<>();
    private static final Map<ResourceId, RegistryObject<BlockEntityType<RevelBlockEntity>>> REGISTERED_BE_TYPES = new LinkedHashMap<>();
    private static final Map<ResourceId, BlockEntityTypeSettings> BE_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, ScreenHandler> SCREEN_HANDLERS = new LinkedHashMap<>();
    private static final Map<ResourceId, List<CreativeTabEntry>> EXTRA_TAB_ENTRIES = new LinkedHashMap<>();

    @Override
    public void registerItem(String modId, String name, ItemSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        DeferredRegister<Item> register = ITEM_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(ForgeRegistries.ITEMS, k)
        );
        register.register(name, () -> new RevelItem(id, settings));
        if (settings.creativeTab() != null) {
            addToCreativeTab(settings.creativeTab(), CreativeTabEntry.of(id));
        }
    }

    @Override
    public void registerBlock(String modId, String name, BlockSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        DeferredRegister<Block> blockRegister = BLOCK_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(ForgeRegistries.BLOCKS, k)
        );
        RegistryObject<Block> blockObj = blockRegister.register(name, () -> new RevelBlock(id, settings));
        REGISTERED_BLOCKS.put(id, blockObj);

        if (settings.registerBlockItem()) {
            DeferredRegister<Item> itemRegister = ITEM_REGISTERS.computeIfAbsent(
                    modId, k -> DeferredRegister.create(ForgeRegistries.ITEMS, k)
            );
            itemRegister.register(name, () -> new BlockItem(blockObj.get(), RevelItem.buildProperties(settings.blockItemSettings())));
            ResourceId tab = settings.creativeTab() != null ? settings.creativeTab() : settings.blockItemSettings().creativeTab();
            if (tab != null) {
                addToCreativeTab(tab, CreativeTabEntry.of(id));
            }
        }
    }

    @Override
    public void registerSound(String modId, String name, SoundEventSettings settings) {
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(modId, name);
        DeferredRegister<SoundEvent> register = SOUND_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, k)
        );
        register.register(name, () -> settings.fixedRange() != null
                ? SoundEvent.createFixedRangeEvent(rl, settings.fixedRange())
                : SoundEvent.createVariableRangeEvent(rl));
    }

    @Override
    public void registerParticle(String modId, String name, ParticleSettings settings) {
        DeferredRegister<ParticleType<?>> register = PARTICLE_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, k)
        );
        register.register(name, () -> new SimpleParticleType(settings.overrideLimiter()));
    }

    @Override
    public void registerCreativeTab(String modId, String name, CreativeTabSettings settings) {
        DeferredRegister<CreativeModeTab> register = TAB_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(Registries.CREATIVE_MODE_TAB, k)
        );
        register.register(name, () -> {
            CreativeModeTab.Builder builder = CreativeModeTab.builder()
                    .title(Component.translatable(settings.titleKey()))
                    .icon(() -> {
                        Item icon = ForgeRegistries.ITEMS.getValue(ForgeTypeConverters.toResourceLocation(settings.iconItemId()));
                        return icon != null ? new ItemStack(icon) : ItemStack.EMPTY;
                    })
                    .displayItems((params, output) -> {
                        for (CreativeTabEntry entry : settings.resolvedEntries()) {
                            Item item = ForgeRegistries.ITEMS.getValue(ForgeTypeConverters.toResourceLocation(entry.itemId()));
                            if (item != null) {
                                output.accept(new ItemStack(item, entry.count()), toTabVisibility(entry.visibility()));
                            }
                        }
                    });
            if (settings.searchBar()) {
                builder.withSearchBar();
            }
            if (settings.hideTitle()) {
                builder.hideTitle();
            }
            if (settings.alignedRight()) {
                builder.alignedRight();
            }
            if (settings.backgroundTexture() != null) {
                builder.withBackgroundLocation(ForgeTypeConverters.toResourceLocation(settings.backgroundTexture()));
            }
            if (settings.tabBefore() != null) {
                builder.withTabsBefore(ForgeTypeConverters.toResourceLocation(settings.tabBefore()));
            }
            if (settings.tabAfter() != null) {
                builder.withTabsAfter(ForgeTypeConverters.toResourceLocation(settings.tabAfter()));
            }
            return builder.build();
        });
    }

    @Override
    public void addToCreativeTab(ResourceId tabId, List<CreativeTabEntry> entries) {
        EXTRA_TAB_ENTRIES.computeIfAbsent(tabId, k -> new ArrayList<>()).addAll(entries);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void registerBlockEntity(String modId, String name, BlockEntityTypeSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        BE_SETTINGS.put(id, settings);
        DeferredRegister<BlockEntityType<?>> register = BE_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, k)
        );
        final RegistryObject<BlockEntityType<RevelBlockEntity>>[] holder = new RegistryObject[1];
        RegistryObject<BlockEntityType<RevelBlockEntity>> regObj = register.register(name, () -> {
            List<Block> blocks = new ArrayList<>();
            for (ResourceId blockId : settings.validBlocks()) {
                RegistryObject<Block> obj = REGISTERED_BLOCKS.get(blockId);
                if (obj != null) {
                    blocks.add(obj.get());
                } else {
                    Block b = ForgeRegistries.BLOCKS.getValue(ForgeTypeConverters.toResourceLocation(blockId));
                    if (b != null) {
                        blocks.add(b);
                    }
                }
            }
            return BlockEntityType.Builder.of(
                    (pos, state) -> new RevelBlockEntity(holder[0].get(), pos, state, settings.factory().get()),
                    blocks.toArray(new Block[0])
            ).build(null);
        });
        holder[0] = regObj;
        REGISTERED_BE_TYPES.put(id, regObj);
    }

    @Override
    public void registerScreen(String modId, String name, ScreenHandler handler) {
        SCREEN_HANDLERS.put(ResourceId.of(modId, name), handler);
    }

    public static void attachAll(IEventBus modEventBus) {
        BLOCK_REGISTERS.values().forEach(r -> r.register(modEventBus));
        ITEM_REGISTERS.values().forEach(r -> r.register(modEventBus));
        SOUND_REGISTERS.values().forEach(r -> r.register(modEventBus));
        PARTICLE_REGISTERS.values().forEach(r -> r.register(modEventBus));
        BE_REGISTERS.values().forEach(r -> r.register(modEventBus));
        TAB_REGISTERS.values().forEach(r -> r.register(modEventBus));
        modEventBus.addListener(ForgeRegistryService::onBuildCreativeTabContents);
    }

    private static void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        ResourceId tabId = ForgeTypeConverters.fromResourceLocation(event.getTabKey().location());
        List<CreativeTabEntry> entries = EXTRA_TAB_ENTRIES.get(tabId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        for (CreativeTabEntry entry : entries) {
            Item item = ForgeRegistries.ITEMS.getValue(ForgeTypeConverters.toResourceLocation(entry.itemId()));
            if (item == null) {
                continue;
            }
            ItemStack stack = new ItemStack(item, entry.count());
            CreativeModeTab.TabVisibility vis = toTabVisibility(entry.visibility());
            if (entry.anchorPosition() != CreativeTabEntry.AnchorPosition.NONE && entry.anchorItemId() != null) {
                Item anchor = ForgeRegistries.ITEMS.getValue(ForgeTypeConverters.toResourceLocation(entry.anchorItemId()));
                if (anchor != null) {
                    ItemStack anchorStack = new ItemStack(anchor);
                    if (entry.anchorPosition() == CreativeTabEntry.AnchorPosition.BEFORE) {
                        event.getEntries().putBefore(anchorStack, stack, vis);
                    } else {
                        event.getEntries().putAfter(anchorStack, stack, vis);
                    }
                    continue;
                }
            }
            event.accept(stack, vis);
        }
    }

    private static CreativeModeTab.TabVisibility toTabVisibility(CreativeTabEntry.Visibility vis) {
        return switch (vis) {
            case PARENT_AND_SEARCH_TABS -> CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
            case PARENT_TAB_ONLY -> CreativeModeTab.TabVisibility.PARENT_TAB_ONLY;
            case SEARCH_TAB_ONLY -> CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY;
        };
    }

    public static Map<ResourceId, RegistryObject<Block>> getRegisteredBlocks() {
        return Collections.unmodifiableMap(REGISTERED_BLOCKS);
    }

    public static BlockEntityType<RevelBlockEntity> getBlockEntityType(ResourceId id) {
        RegistryObject<BlockEntityType<RevelBlockEntity>> obj = REGISTERED_BE_TYPES.get(id);
        return obj != null ? obj.get() : null;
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
