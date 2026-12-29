package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.RegistryService;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.client.KeyMappingSpec;
import com.reveltechnologies.revel_lib.api.command.CommandArgType;
import com.reveltechnologies.revel_lib.api.command.CommandContext;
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
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;
import com.reveltechnologies.revel_lib.api.media.ParticleSettings;
import com.reveltechnologies.revel_lib.api.media.SoundEventSettings;
import com.reveltechnologies.revel_lib.api.resource.AdvancementSpec;
import com.reveltechnologies.revel_lib.api.resource.BlockTagSpec;
import com.reveltechnologies.revel_lib.api.resource.EntityTagSpec;
import com.reveltechnologies.revel_lib.api.resource.ItemTagSpec;
import com.reveltechnologies.revel_lib.api.resource.OreGenerationSpec;
import com.reveltechnologies.revel_lib.api.resource.RecipeSpec;
import com.reveltechnologies.revel_lib.api.trade.VillagerProfessionSpec;
import com.reveltechnologies.revel_lib.api.trade.VillagerTradeSpec;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.ui.EntityScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import com.reveltechnologies.revel_lib.api.ui.ScreenSettings;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class NeoForgeRegistryService implements RegistryService {
    private static final Map<String, DeferredRegister<Item>> ITEM_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<Block>> BLOCK_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<SoundEvent>> SOUND_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<ParticleType<?>>> PARTICLE_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<CreativeModeTab>> TAB_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<BlockEntityType<?>>> BE_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<RecipeSerializer<?>>> RECIPE_SERIALIZER_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<MobEffect>> EFFECT_REGISTERS = new HashMap<>();
    private static final Map<String, DeferredRegister<Potion>> POTION_REGISTERS = new HashMap<>();
    private static final DeferredRegister<MenuType<?>> MENU_REGISTER = DeferredRegister.create(Registries.MENU, "revel_lib");
    private static final DeferredHolder<MenuType<?>, MenuType<RevelContainerMenu>> REVEL_MENU_TYPE =
            MENU_REGISTER.register("screen", () -> IMenuTypeExtension.create(RevelContainerMenu::new));

    private static final Map<ResourceId, DeferredHolder<Block, Block>> REGISTERED_BLOCKS = new LinkedHashMap<>();
    private static final Map<ResourceId, BlockSettings> BLOCK_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, DeferredHolder<Item, Item>> REGISTERED_ITEMS = new LinkedHashMap<>();
    private static final Map<ResourceId, ItemSettings> ITEM_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, DeferredHolder<BlockEntityType<?>, BlockEntityType<RevelBlockEntity>>> REGISTERED_BE_TYPES = new LinkedHashMap<>();
    private static final Map<ResourceId, BlockEntityTypeSettings> BE_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, ScreenHandler> SCREEN_HANDLERS = new LinkedHashMap<>();
    private static final Map<ResourceId, EntityScreenHandler> ENTITY_SCREEN_HANDLERS = new LinkedHashMap<>();
    private static final Map<ResourceId, HudOverlayProvider> HUD_OVERLAYS = new LinkedHashMap<>();
    private static final Map<ResourceId, List<CreativeTabEntry>> EXTRA_TAB_ENTRIES = new LinkedHashMap<>();
    private static final List<RecipeSpec> RECIPES = new ArrayList<>();
    private static final List<OreGenerationSpec> ORE_GENERATIONS = new ArrayList<>();
    private static final List<ItemTagSpec> ITEM_TAGS = new ArrayList<>();
    private static final List<BlockTagSpec> BLOCK_TAGS = new ArrayList<>();
    private static final List<EntityTagSpec> ENTITY_TAGS = new ArrayList<>();
    private static final List<AdvancementSpec> ADVANCEMENTS = new ArrayList<>();
    private static final List<RecipeViewerInfoSpec> VIEWER_INFOS = new ArrayList<>();
    private static final List<java.util.function.Supplier<List<RecipeViewerInfoSpec>>> DYNAMIC_VIEWER_INFO_PROVIDERS = new ArrayList<>();
    private static final List<CommandSpec> COMMANDS = new ArrayList<>();
    private static final List<KeyMappingSpec> KEY_MAPPINGS = new ArrayList<>();
    private static final List<VillagerTradeSpec> VILLAGER_TRADES = new ArrayList<>();
    private static final Map<ResourceId, VillagerProfessionSpec> VILLAGER_PROFESSIONS = new LinkedHashMap<>();
    private static final Map<ResourceId, PotionSettings> POTION_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, FluidSettings> FLUID_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, EnchantmentSettings> ENCHANTMENT_SETTINGS = new LinkedHashMap<>();
    private static final Map<ResourceId, EntitySettings> ENTITY_SETTINGS = new LinkedHashMap<>();

    @Override
    public void registerItem(String modId, String name, ItemSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        ITEM_SETTINGS.put(id, settings);
        DeferredRegister<Item> register = ITEM_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(Registries.ITEM, k)
        );
        DeferredHolder<Item, Item> holder = register.register(
                name,
                () -> settings.wearable() != null
                        ? new RevelArmorItem(id, settings)
                        : new RevelItem(id, settings)
        );
        REGISTERED_ITEMS.put(id, holder);
        if (settings.creativeTab() != null) {
            addToCreativeTab(settings.creativeTab(), CreativeTabEntry.of(id));
        }
    }

    @Override
    public void registerBlock(String modId, String name, BlockSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        BLOCK_SETTINGS.put(id, settings);
        DeferredRegister<Block> blockRegister = BLOCK_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(Registries.BLOCK, k)
        );
        DeferredHolder<Block, Block> blockObj = blockRegister.register(name, () ->
                settings.fallingBlock() ? new RevelFallingBlock(id, settings) : new RevelBlock(id, settings));
        REGISTERED_BLOCKS.put(id, blockObj);

        if (settings.registerBlockItem()) {
            ITEM_SETTINGS.put(id, settings.blockItemSettings());
            DeferredRegister<Item> itemRegister = ITEM_REGISTERS.computeIfAbsent(
                    modId, k -> DeferredRegister.create(Registries.ITEM, k)
            );
            DeferredHolder<Item, Item> itemHolder = itemRegister.register(
                    name,
                    () -> new BlockItem(blockObj.get(), RevelItem.buildProperties(settings.blockItemSettings()))
            );
            REGISTERED_ITEMS.put(id, itemHolder);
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
                modId, k -> DeferredRegister.create(Registries.SOUND_EVENT, k)
        );
        register.register(name, () -> settings.fixedRange() != null
                ? SoundEvent.createFixedRangeEvent(rl, settings.fixedRange())
                : SoundEvent.createVariableRangeEvent(rl));
    }

    @Override
    public void registerParticle(String modId, String name, ParticleSettings settings) {
        DeferredRegister<ParticleType<?>> register = PARTICLE_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(Registries.PARTICLE_TYPE, k)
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
                        Item icon = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(settings.iconItemId()));
                        return icon != null ? new ItemStack(icon) : ItemStack.EMPTY;
                    })
                    .displayItems((params, output) -> {
                        Set<String> seen = new HashSet<>();
                        for (CreativeTabEntry entry : settings.resolvedEntries()) {
                            String key = entry.itemId() + "#" + entry.count();
                            if (!seen.add(key)) {
                                continue;
                            }
                            Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(entry.itemId()));
                            if (item != null) {
                                ItemStack stack = new ItemStack(item, entry.count());
                                if (!stack.isEmpty()) {
                                    output.accept(stack, toTabVisibility(entry.visibility()));
                                }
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
            if (settings.tabBefore() != null) {
                builder.withTabsBefore(NeoForgeTypeConverters.toResourceLocation(settings.tabBefore()));
            }
            if (settings.tabAfter() != null) {
                builder.withTabsAfter(NeoForgeTypeConverters.toResourceLocation(settings.tabAfter()));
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
                modId, k -> DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, k)
        );
        final DeferredHolder<BlockEntityType<?>, BlockEntityType<RevelBlockEntity>>[] holder = new DeferredHolder[1];
        DeferredHolder<BlockEntityType<?>, BlockEntityType<RevelBlockEntity>> regObj = register.register(name, () -> {
            List<Block> blocks = new ArrayList<>();
            for (ResourceId blockId : settings.validBlocks()) {
                DeferredHolder<Block, Block> obj = REGISTERED_BLOCKS.get(blockId);
                if (obj != null) {
                    blocks.add(obj.get());
                } else {
                    Block b = BuiltInRegistries.BLOCK.get(NeoForgeTypeConverters.toResourceLocation(blockId));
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

    @Override
    public void registerHudOverlay(String modId, String name, HudOverlayProvider provider) {
        HUD_OVERLAYS.put(ResourceId.of(modId, name), provider);
    }

    @Override
    public void registerRecipe(RecipeSpec recipe) {
        RECIPES.add(recipe);
        if (recipe.type() == RecipeSpec.Type.DYNAMIC && recipe.dynamicHandler() != null) {
            DeferredRegister<RecipeSerializer<?>> reg = RECIPE_SERIALIZER_REGISTERS.computeIfAbsent(
                    recipe.id().namespace(),
                    k -> DeferredRegister.create(Registries.RECIPE_SERIALIZER, k)
            );
            reg.register(recipe.id().path(), () -> new RevelDynamicRecipe.Serializer(recipe.dynamicHandler()));
        }
    }

    @Override
    public void registerOreGeneration(OreGenerationSpec spec) {
        ORE_GENERATIONS.add(spec);
    }

    @Override
    public void registerItemTag(ItemTagSpec spec) {
        ITEM_TAGS.add(spec);
    }

    @Override
    public void registerBlockTag(BlockTagSpec spec) {
        BLOCK_TAGS.add(spec);
    }

    @Override
    public void registerEntityTag(EntityTagSpec spec) {
        ENTITY_TAGS.add(spec);
    }

    @Override
    public void registerAdvancement(AdvancementSpec spec) {
        ADVANCEMENTS.add(spec);
    }

    @Override
    public void registerRecipeViewerInfo(RecipeViewerInfoSpec spec) {
        VIEWER_INFOS.add(spec);
    }

    @Override
    public void registerDynamicRecipeViewerInfo(java.util.function.Supplier<List<RecipeViewerInfoSpec>> provider) {
        if (provider != null) {
            DYNAMIC_VIEWER_INFO_PROVIDERS.add(provider);
        }
    }

    @Override
    public void registerEntityScreen(ResourceId id, EntityScreenHandler handler) {
        ENTITY_SCREEN_HANDLERS.put(id, handler);
    }

    @Override
    public void registerConfig(String modId, ConfigSpec spec) {
        ConfigService.INSTANCE.register(modId, spec);
    }

    @Override
    public void registerCommand(CommandSpec command) {
        COMMANDS.add(command);
    }

    @Override
    public void registerStatusEffect(String modId, String name, StatusEffectSettings settings) {
        DeferredRegister<MobEffect> reg = EFFECT_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(Registries.MOB_EFFECT, k)
        );
        reg.register(name, () -> new MobEffect(
                NeoForgeTypeConverters.toMobEffectCategory(settings.category()),
                settings.colorRgb()
        ) {
            @Override
            public boolean isInstantenous() {
                return settings.instant();
            }

            @Override
            public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
                return settings.behavior().shouldApplyTick(duration, amplifier);
            }
        });
    }

    @Override
    public void registerPotion(String modId, String name, PotionSettings settings) {
        ResourceId id = ResourceId.of(modId, name);
        POTION_SETTINGS.put(id, settings);
        DeferredRegister<Potion> reg = POTION_REGISTERS.computeIfAbsent(
                modId, k -> DeferredRegister.create(Registries.POTION, k)
        );
        reg.register(name, () -> {
            List<MobEffectInstance> instances = new ArrayList<>();
            for (StatusEffectSpec spec : settings.effects()) {
                MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(NeoForgeTypeConverters.toResourceLocation(spec.effectId()));
                if (effect != null) {
                    instances.add(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect),
                            spec.durationTicks(),
                            spec.amplifier(),
                            false,
                            spec.showParticles(),
                            spec.showIcon()
                    ));
                }
            }
            return new Potion(name, instances.toArray(new MobEffectInstance[0]));
        });
    }

    @Override
    public void registerFluid(String modId, String name, FluidSettings settings) {
        FLUID_SETTINGS.put(ResourceId.of(modId, name), settings);
    }

    @Override
    public void registerEnchantment(String modId, String name, EnchantmentSettings settings) {
        ENCHANTMENT_SETTINGS.put(ResourceId.of(modId, name), settings);
    }

    @Override
    public void registerEntity(String modId, String name, EntitySettings settings) {
        ENTITY_SETTINGS.put(ResourceId.of(modId, name), settings);
    }

    @Override
    public void registerKeyMapping(KeyMappingSpec keyMapping) {
        KEY_MAPPINGS.add(keyMapping);
    }

    @Override
    public void registerVillagerTrade(VillagerTradeSpec trade) {
        VILLAGER_TRADES.add(trade);
    }

    @Override
    public void registerVillagerProfession(VillagerProfessionSpec profession) {
        VILLAGER_PROFESSIONS.put(profession.id(), profession);
    }

    public static void attachAll(IEventBus modEventBus) {
        BLOCK_REGISTERS.values().forEach(r -> r.register(modEventBus));
        ITEM_REGISTERS.values().forEach(r -> r.register(modEventBus));
        SOUND_REGISTERS.values().forEach(r -> r.register(modEventBus));
        PARTICLE_REGISTERS.values().forEach(r -> r.register(modEventBus));
        BE_REGISTERS.values().forEach(r -> r.register(modEventBus));
        TAB_REGISTERS.values().forEach(r -> r.register(modEventBus));
        RECIPE_SERIALIZER_REGISTERS.values().forEach(r -> r.register(modEventBus));
        EFFECT_REGISTERS.values().forEach(r -> r.register(modEventBus));
        POTION_REGISTERS.values().forEach(r -> r.register(modEventBus));
        MENU_REGISTER.register(modEventBus);

        com.reveltechnologies.revel_lib.api.network.NetworkService.INSTANCE.registerPacket(
                NeoForgeNetworkService.SCREEN_ACTION_PACKET,
                (payload, isClientbound) -> {
                    if (isClientbound) {
                        return;
                    }
                    var server = ServerLifecycleHooks.getCurrentServer();
                    if (server == null) {
                        return;
                    }
                    String screenIdStr = payload.getString("screenId", "");
                    String dimStr = payload.getString("dimension", "minecraft:overworld");
                    int x = payload.getInt("x", 0);
                    int y = payload.getInt("y", 0);
                    int z = payload.getInt("z", 0);
                    int entityId = payload.getInt("entityId", -1);
                    String type = payload.getString("type", "");
                    String actionId = payload.getString("actionId", "");
                    ResourceId parsedScreenId = ResourceId.parse(screenIdStr);
                    ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, NeoForgeTypeConverters.toResourceLocation(ResourceId.parse(dimStr)));
                    ServerLevel sl = server.getLevel(key);
                    if (sl == null) {
                        return;
                    }
                    NeoForgeWorldAccess worldAccess = new NeoForgeWorldAccess(sl);
                    if (entityId >= 0) {
                        EntityScreenHandler eHandler = getEntityScreenHandler(parsedScreenId);
                        Entity target = sl.getEntity(entityId);
                        if (eHandler == null || target == null) {
                            return;
                        }
                        NeoForgeEntityAccess entityAccess = new NeoForgeEntityAccess(target);
                        for (ServerPlayer sp : sl.players()) {
                            if (sp.containerMenu instanceof RevelContainerMenu rcm && rcm.isEntityScreen() && rcm.entityId() == entityId) {
                                NeoForgePlayerAccess playerAccess = new NeoForgePlayerAccess(sp);
                                switch (type) {
                                    case "button" -> eHandler.onButtonClick(playerAccess, entityAccess, actionId);
                                    case "toggle" -> eHandler.onToggleChanged(playerAccess, entityAccess, actionId, payload.getBoolean("bool", false));
                                    case "slider" -> eHandler.onSliderChanged(playerAccess, entityAccess, actionId, payload.getDouble("double", 0.0));
                                    case "text" -> eHandler.onTextChanged(playerAccess, entityAccess, actionId, payload.getString("text", ""));
                                    case "scroll" -> eHandler.onMouseScroll(playerAccess, entityAccess, payload.getDouble("double", 0.0));
                                    default -> {}
                                }
                                rcm.syncNow();
                            }
                        }
                        return;
                    }
                    ScreenHandler handler = getScreenHandler(parsedScreenId);
                    if (handler == null) {
                        return;
                    }
                    com.reveltechnologies.revel_lib.api.BlockPos apiPos = new com.reveltechnologies.revel_lib.api.BlockPos(x, y, z);
                    net.minecraft.core.BlockPos mcPos = NeoForgeTypeConverters.toBlockPos(apiPos);
                    java.util.UUID senderUuid = payload.getUuid("playerUuid");
                    switch (type) {
                        case "button" -> {
                            handler.onButtonClick(worldAccess, apiPos, actionId);
                            if (!actionId.isEmpty()) {
                                sl.players().forEach(p -> {
                                    if (senderUuid != null && !senderUuid.equals(p.getUUID())) {
                                        return;
                                    }
                                    if (p.containerMenu instanceof RevelContainerMenu rcm && rcm.pos().equals(mcPos)) {
                                        var sd = rcm.latestSyncData();
                                        if (sd != null && actionId.equals(sd.getString("revel_deposit_matching_action", ""))) {
                                            rcm.depositMatchingFromPlayer(p);
                                        }
                                    }
                                });
                            }
                        }
                        case "toggle" -> handler.onToggleChanged(worldAccess, apiPos, actionId, payload.getBoolean("bool", false));
                        case "slider" -> handler.onSliderChanged(worldAccess, apiPos, actionId, payload.getDouble("double", 0.0));
                        case "text" -> handler.onTextChanged(worldAccess, apiPos, actionId, payload.getString("text", ""));
                        case "scroll" -> handler.onMouseScroll(worldAccess, apiPos, payload.getDouble("double", 0.0));
                        case "take_all" -> {
                            try {
                                int slotIdx = Integer.parseInt(actionId);
                                sl.players().forEach(p -> {
                                    if (senderUuid != null && !senderUuid.equals(p.getUUID())) {
                                        return;
                                    }
                                    if (p.containerMenu instanceof RevelContainerMenu rcm && rcm.pos().equals(mcPos)) {
                                        rcm.takeAllFromMachineSlot(p, slotIdx);
                                    }
                                });
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        case "deposit_all" -> {
                            try {
                                int slotIdx = Integer.parseInt(actionId);
                                sl.players().forEach(p -> {
                                    if (senderUuid != null && !senderUuid.equals(p.getUUID())) {
                                        return;
                                    }
                                    if (p.containerMenu instanceof RevelContainerMenu rcm && rcm.pos().equals(mcPos)) {
                                        rcm.depositAllMatchingFromPlayer(p, slotIdx);
                                    }
                                });
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        case "quick_take" -> {
                            try {
                                int slotIdx = Integer.parseInt(actionId);
                                sl.players().forEach(p -> {
                                    if (senderUuid != null && !senderUuid.equals(p.getUUID())) {
                                        return;
                                    }
                                    if (p.containerMenu instanceof RevelContainerMenu rcm && rcm.pos().equals(mcPos)) {
                                        rcm.quickMoveStack(p, slotIdx);
                                        rcm.broadcastChanges();
                                    }
                                });
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        default -> {}
                    }
                    sl.players().forEach(p -> {
                        if (p.containerMenu instanceof RevelContainerMenu rcm) {
                            rcm.syncNow();
                        }
                    });
                }
        );

        modEventBus.addListener(NeoForgeRegistryService::onBuildCreativeTabContents);
        modEventBus.addListener(NeoForgeRegistryService::onAddPackFinders);

        NeoForge.EVENT_BUS.addListener(NeoForgeRegistryService::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(NeoForgeRegistryService::onRegisterBrewingRecipes);
        NeoForge.EVENT_BUS.addListener(NeoForgeRegistryService::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(NeoForgeRegistryService::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.isCanceled()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        ResourceId heldId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        for (Map.Entry<ResourceId, BlockSettings> entry : BLOCK_SETTINGS.entrySet()) {
            BlockSettings blockSettings = entry.getValue();
            if (!heldId.equals(blockSettings.placedByItem())) {
                continue;
            }
            Level level = event.getLevel();
            BlockPos clickedPos = event.getPos();
            Direction face = event.getFace() != null ? event.getFace() : Direction.UP;
            BlockPos placePos = level.getBlockState(clickedPos).canBeReplaced() ? clickedPos : clickedPos.relative(face);
            if (!level.getBlockState(placePos).canBeReplaced()) {
                return;
            }
            if (RevelBlock.isSurfaceWire(blockSettings)) {
                BlockPos belowPos = placePos.below();
                if (!level.getBlockState(belowPos).isFaceSturdy(level, belowPos, Direction.UP)) {
                    return;
                }
            }
            DeferredHolder<Block, Block> blockHolder = REGISTERED_BLOCKS.get(entry.getKey());
            if (blockHolder == null) {
                return;
            }
            Block block = blockHolder.get();
            if (!level.isClientSide()) {
                BlockState targetState = block instanceof RevelBlock rb
                        ? rb.computeConnectionState(rb.defaultBlockState(), level, placePos)
                        : block.defaultBlockState();
                level.setBlock(placePos, targetState, Block.UPDATE_ALL);
                SoundType soundType = targetState.getSoundType(level, placePos, event.getEntity());
                level.playSound(
                        null,
                        placePos,
                        soundType.getPlaceSound(),
                        SoundSource.BLOCKS,
                        (soundType.getVolume() + 1.0f) / 2.0f,
                        soundType.getPitch() * 0.8f
                );
                Player player = event.getEntity();
                if (player != null && !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
            return;
        }
    }

    public static MenuType<RevelContainerMenu> getRevelMenuType() {
        return REVEL_MENU_TYPE.get();
    }

    public static void openContainerScreen(ServerPlayer player, ResourceId screenId, BlockPos pos) {
        ScreenHandler handler = getScreenHandler(screenId);
        if (handler == null) {
            return;
        }
        DataTag data = new DataTag();
        handler.writeSyncData(new NeoForgeWorldAccess(player.level()), NeoForgeTypeConverters.fromBlockPos(pos), data);
        ScreenSettings settings = handler.buildScreen(new NeoForgeWorldAccess(player.level()), NeoForgeTypeConverters.fromBlockPos(pos), data);
        final RevelContainerMenu[] createdMenu = new RevelContainerMenu[1];
        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, playerInv, p) -> {
                            RevelContainerMenu menu = new RevelContainerMenu(containerId, playerInv, screenId, pos);
                            createdMenu[0] = menu;
                            return menu;
                        },
                        Component.translatable(settings.titleKey())
                ),
                buf -> {
                    DataTag initial = (createdMenu[0] != null && createdMenu[0].latestSyncData() != null)
                            ? createdMenu[0].latestSyncData()
                            : data;
                    buf.writeBoolean(false);
                    buf.writeResourceLocation(NeoForgeTypeConverters.toResourceLocation(screenId));
                    buf.writeBlockPos(pos);
                    buf.writeNbt(NeoForgeTypeConverters.toCompoundTag(initial));
                }
        );
    }

    public static void openEntityScreen(ServerPlayer player, ResourceId screenId, Entity entity) {
        EntityScreenHandler handler = getEntityScreenHandler(screenId);
        if (handler == null || entity == null) {
            return;
        }
        DataTag data = new DataTag();
        handler.writeSyncData(new NeoForgePlayerAccess(player), new NeoForgeEntityAccess(entity), data);
        ScreenSettings settings = handler.buildScreen(new NeoForgePlayerAccess(player), new NeoForgeEntityAccess(entity), data);
        Component title = settings.titleKey().isBlank() ? entity.getDisplayName() : Component.translatable(settings.titleKey());
        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, playerInv, p) -> new RevelContainerMenu(containerId, playerInv, screenId, entity.getId()),
                        title
                ),
                buf -> {
                    buf.writeBoolean(true);
                    buf.writeResourceLocation(NeoForgeTypeConverters.toResourceLocation(screenId));
                    buf.writeInt(entity.getId());
                    buf.writeNbt(NeoForgeTypeConverters.toCompoundTag(data));
                }
        );
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        RevelVirtualPack pack = new RevelVirtualPack(event.getPackType());
        var mcPack = pack.createPack();
        if (mcPack != null) {
            event.addRepositorySource(consumer -> consumer.accept(mcPack));
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandBuildContext buildCtx = event.getBuildContext();
        for (CommandSpec spec : COMMANDS) {
            if (!spec.isArgument()) {
                LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal(spec.name());
                buildCommandNode(node, spec, buildCtx, List.of());
                event.getDispatcher().register(node);
            }
        }
    }

    private static void buildCommandNode(
            ArgumentBuilder<CommandSourceStack, ?> builder,
            CommandSpec spec,
            CommandBuildContext buildCtx,
            List<CommandSpec> argPath
    ) {
        if (spec.permissionLevel() > 0) {
            builder.requires(src -> src.hasPermission(spec.permissionLevel()));
        }
        List<CommandSpec> nextPath = argPath;
        if (spec.isArgument()) {
            nextPath = new ArrayList<>(argPath);
            nextPath.add(spec);
        }
        final List<CommandSpec> capturedArgs = List.copyOf(nextPath);
        if (spec.executor() != null) {
            builder.executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                ServerPlayer player = src.getPlayer();
                Map<String, Object> args = new HashMap<>();
                for (CommandSpec arg : capturedArgs) {
                    try {
                        Object val = switch (arg.argType()) {
                            case STRING, GREEDY_STRING -> StringArgumentType.getString(ctx, arg.name());
                            case INT -> IntegerArgumentType.getInteger(ctx, arg.name());
                            case LONG -> LongArgumentType.getLong(ctx, arg.name());
                            case DOUBLE -> DoubleArgumentType.getDouble(ctx, arg.name());
                            case BOOLEAN -> BoolArgumentType.getBool(ctx, arg.name());
                            case PLAYER -> new NeoForgePlayerAccess(EntityArgument.getPlayer(ctx, arg.name()));
                            case BLOCK_POS -> NeoForgeTypeConverters.fromBlockPos(BlockPosArgument.getLoadedBlockPos(ctx, arg.name()));
                            case VEC3 -> NeoForgeTypeConverters.fromVec3(Vec3Argument.getVec3(ctx, arg.name()));
                            case ENTITY_TYPE -> NeoForgeTypeConverters.fromResourceLocation(
                                    ResourceArgument.getSummonableEntityType(ctx, arg.name()).key().location());
                            case DATA_TAG -> {
                                CompoundTag tag = CompoundTagArgument.getCompoundTag(ctx, arg.name());
                                DataTag dt = NeoForgeTypeConverters.fromCompoundTag(tag);
                                dt.putString("revel_raw_snbt", tag.toString());
                                yield dt;
                            }
                            case RESOURCE_ID -> NeoForgeTypeConverters.fromResourceLocation(ResourceLocationArgument.getId(ctx, arg.name()));
                        };
                        if (val != null) {
                            args.put(arg.name(), val);
                        }
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                CommandContext revelCtx = new CommandContext(
                        new NeoForgeWorldAccess(src.getLevel()),
                        player != null ? new NeoForgePlayerAccess(player) : null,
                        args,
                        msg -> src.sendSuccess(() -> Component.literal(msg), false),
                        msg -> src.sendFailure(Component.literal(msg))
                );
                return spec.executor().applyAsInt(revelCtx);
            });
        }
        for (CommandSpec child : spec.children()) {
            ArgumentBuilder<CommandSourceStack, ?> childNode;
            if (!child.isArgument()) {
                childNode = Commands.literal(child.name());
            } else {
                childNode = switch (child.argType()) {
                    case STRING -> Commands.argument(child.name(), StringArgumentType.word());
                    case GREEDY_STRING -> Commands.argument(child.name(), StringArgumentType.greedyString());
                    case INT -> Commands.argument(child.name(), IntegerArgumentType.integer());
                    case LONG -> Commands.argument(child.name(), LongArgumentType.longArg());
                    case DOUBLE -> Commands.argument(child.name(), DoubleArgumentType.doubleArg());
                    case BOOLEAN -> Commands.argument(child.name(), BoolArgumentType.bool());
                    case BLOCK_POS -> Commands.argument(child.name(), BlockPosArgument.blockPos());
                    case VEC3 -> Commands.argument(child.name(), Vec3Argument.vec3());
                    case ENTITY_TYPE -> Commands.argument(child.name(), ResourceArgument.resource(buildCtx, Registries.ENTITY_TYPE))
                            .suggests(SuggestionProviders.SUMMONABLE_ENTITIES);
                    case DATA_TAG -> Commands.argument(child.name(), CompoundTagArgument.compoundTag());
                    case PLAYER -> Commands.argument(child.name(), EntityArgument.player());
                    case RESOURCE_ID -> Commands.argument(child.name(), ResourceLocationArgument.id());
                };
            }
            buildCommandNode(childNode, child, buildCtx, capturedArgs);
            builder.then(childNode);
        }
    }

    private static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder builder = event.getBuilder();
        for (Map.Entry<ResourceId, PotionSettings> entry : POTION_SETTINGS.entrySet()) {
            PotionSettings ps = entry.getValue();
            if (ps.basePotion() == null || ps.brewingIngredient() == null) {
                continue;
            }
            Optional<Holder.Reference<Potion>> baseOpt = BuiltInRegistries.POTION.getHolder(NeoForgeTypeConverters.toResourceLocation(ps.basePotion()));
            Optional<Holder.Reference<Potion>> outOpt = BuiltInRegistries.POTION.getHolder(NeoForgeTypeConverters.toResourceLocation(entry.getKey()));
            Item ingredient = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(ps.brewingIngredient()));
            if (baseOpt.isPresent() && outOpt.isPresent() && ingredient != null) {
                builder.addMix(baseOpt.get(), ingredient, outOpt.get());
            }
        }
    }

    private static void onVillagerTrades(VillagerTradesEvent event) {
        ResourceId profId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType()));
        for (VillagerTradeSpec trade : VILLAGER_TRADES) {
            if (!trade.professionId().equals(profId)) {
                continue;
            }
            event.getTrades().computeIfAbsent(trade.level(), k -> new ArrayList<>()).add((trader, random) -> {
                ItemStack costA = NeoForgeTypeConverters.toItemStack(trade.costA());
                ItemStack costB = NeoForgeTypeConverters.toItemStack(trade.costB());
                ItemStack result = NeoForgeTypeConverters.toItemStack(trade.result());
                if (costB.isEmpty()) {
                    return new MerchantOffer(
                            new ItemCost(costA.getItem(), costA.getCount()),
                            result,
                            trade.maxUses(),
                            trade.villagerXp(),
                            trade.priceMultiplier()
                    );
                }
                return new MerchantOffer(
                        new ItemCost(costA.getItem(), costA.getCount()),
                        Optional.of(new ItemCost(costB.getItem(), costB.getCount())),
                        result,
                        trade.maxUses(),
                        trade.villagerXp(),
                        trade.priceMultiplier()
                );
            });
        }
    }

    private static void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        ResourceId tabId = NeoForgeTypeConverters.fromResourceLocation(event.getTabKey().location());
        List<CreativeTabEntry> entries = EXTRA_TAB_ENTRIES.get(tabId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        for (CreativeTabEntry entry : entries) {
            Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(entry.itemId()));
            if (item == null) {
                continue;
            }
            ItemStack stack = new ItemStack(item, entry.count());
            if (stack.isEmpty()) {
                continue;
            }
            CreativeModeTab.TabVisibility vis = toTabVisibility(entry.visibility());
            boolean inParent = vis != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY && event.getParentEntries().contains(stack);
            boolean inSearch = vis != CreativeModeTab.TabVisibility.PARENT_TAB_ONLY && event.getSearchEntries().contains(stack);
            if (inParent || inSearch) {
                continue;
            }
            if (entry.anchorPosition() != CreativeTabEntry.AnchorPosition.NONE && entry.anchorItemId() != null) {
                Item anchor = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(entry.anchorItemId()));
                if (anchor != null) {
                    ItemStack anchorStack = new ItemStack(anchor);
                    if (entry.anchorPosition() == CreativeTabEntry.AnchorPosition.BEFORE) {
                        event.insertBefore(anchorStack, stack, vis);
                    } else {
                        event.insertAfter(anchorStack, stack, vis);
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

    public static Map<ResourceId, DeferredHolder<Block, Block>> getRegisteredBlocks() {
        return Collections.unmodifiableMap(REGISTERED_BLOCKS);
    }

    public static Map<ResourceId, BlockSettings> getAllBlockSettings() {
        return Collections.unmodifiableMap(BLOCK_SETTINGS);
    }

    public static Map<ResourceId, DeferredHolder<Item, Item>> getRegisteredItems() {
        return Collections.unmodifiableMap(REGISTERED_ITEMS);
    }

    public static Map<ResourceId, ItemSettings> getAllItemSettings() {
        return Collections.unmodifiableMap(ITEM_SETTINGS);
    }

    public static BlockEntityType<RevelBlockEntity> getBlockEntityType(ResourceId id) {
        DeferredHolder<BlockEntityType<?>, BlockEntityType<RevelBlockEntity>> obj = REGISTERED_BE_TYPES.get(id);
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

    public static EntityScreenHandler getEntityScreenHandler(ResourceId id) {
        return ENTITY_SCREEN_HANDLERS.get(id);
    }

    public static boolean isRevelBlock(Block block) {
        return block instanceof RevelBlock || block instanceof RevelFallingBlock;
    }

    public static Map<ResourceId, HudOverlayProvider> getAllHudOverlays() {
        return Collections.unmodifiableMap(HUD_OVERLAYS);
    }

    public static List<RecipeSpec> getAllRecipes() {
        return Collections.unmodifiableList(RECIPES);
    }

    public static List<OreGenerationSpec> getAllOreGenerations() {
        return Collections.unmodifiableList(ORE_GENERATIONS);
    }

    public static List<ItemTagSpec> getAllItemTags() {
        return Collections.unmodifiableList(ITEM_TAGS);
    }

    public static List<BlockTagSpec> getAllBlockTags() {
        return Collections.unmodifiableList(BLOCK_TAGS);
    }

    public static List<EntityTagSpec> getAllEntityTags() {
        return Collections.unmodifiableList(ENTITY_TAGS);
    }

    public static List<AdvancementSpec> getAllAdvancements() {
        return Collections.unmodifiableList(ADVANCEMENTS);
    }

    public static List<RecipeViewerInfoSpec> getAllRecipeViewerInfos() {
        List<RecipeViewerInfoSpec> out = new ArrayList<>(VIEWER_INFOS);
        for (var provider : DYNAMIC_VIEWER_INFO_PROVIDERS) {
            try {
                List<RecipeViewerInfoSpec> extra = provider.get();
                if (extra != null) {
                    out.addAll(extra);
                }
            } catch (Throwable ignored) {
            }
        }
        return Collections.unmodifiableList(out);
    }

    public static List<KeyMappingSpec> getAllKeyMappings() {
        return Collections.unmodifiableList(KEY_MAPPINGS);
    }

    public static Map<ResourceId, FluidSettings> getAllFluidSettings() {
        return Collections.unmodifiableMap(FLUID_SETTINGS);
    }

    public static Map<ResourceId, EnchantmentSettings> getAllEnchantments() {
        return Collections.unmodifiableMap(ENCHANTMENT_SETTINGS);
    }

    public static Map<ResourceId, EntitySettings> getAllEntities() {
        return Collections.unmodifiableMap(ENTITY_SETTINGS);
    }
}
