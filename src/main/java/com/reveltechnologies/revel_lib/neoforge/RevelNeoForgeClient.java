package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockModelSpec;
import com.reveltechnologies.revel_lib.api.block.BlockRenderLayer;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.client.KeyMappingSpec;
import com.reveltechnologies.revel_lib.api.event.ClientTickEvent;
import com.reveltechnologies.revel_lib.api.event.EventBus;
import com.reveltechnologies.revel_lib.api.hud.HudLookContext;
import com.reveltechnologies.revel_lib.api.hud.HudOverlayProvider;
import com.reveltechnologies.revel_lib.api.hud.HudOverlaySpec;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.ItemModelSpec;
import com.reveltechnologies.revel_lib.api.item.ItemResourceSpec;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.resource.BlockbenchModelSpec;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public final class RevelNeoForgeClient {
    private static final Map<ResourceId, KeyMapping> REGISTERED_KEYS = new LinkedHashMap<>();
    private static final Map<ResourceId, Runnable> KEY_CALLBACKS = new LinkedHashMap<>();
    private static final AtomicLong CLIENT_TICKS = new AtomicLong(0L);

    private RevelNeoForgeClient() {
    }

    public static void register(IEventBus modEventBus) {
        NetworkService.INSTANCE.registerPacket(NeoForgeNetworkService.OPEN_SCREEN_PACKET, (payload, isClientbound) -> {
            if (!isClientbound) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return;
            }
            String screenIdStr = payload.getString("screenId", "");
            if (screenIdStr.isEmpty()) {
                return;
            }
            int x = payload.getInt("x", 0);
            int y = payload.getInt("y", 0);
            int z = payload.getInt("z", 0);
            RevelClientBridge.openScreen(ResourceId.parse(screenIdStr), mc.level, new net.minecraft.core.BlockPos(x, y, z));
        });

        RevelClientBridge.setScreenOpener((screenId, level, pos) -> {
            ScreenHandler handler = NeoForgeRegistryService.getScreenHandler(screenId);
            if (handler != null) {
                Minecraft.getInstance().setScreen(new RevelScreen(handler, level, pos));
            }
        });

        NeoForgeClientService.installClientHandlers(
                id -> {
                    KeyMapping km = REGISTERED_KEYS.get(id);
                    return km != null && km.isDown();
                },
                () -> Minecraft.getInstance().screen != null,
                msg -> {
                    Player p = Minecraft.getInstance().player;
                    if (p != null) {
                        p.displayClientMessage(Component.literal(msg), true);
                    }
                },
                () -> {
                    Player p = Minecraft.getInstance().player;
                    return p != null ? Optional.of(new NeoForgePlayerAccess(p)) : Optional.empty();
                }
        );

        modEventBus.addListener(RevelNeoForgeClient::onClientSetup);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterRenderers);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterAdditionalModels);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterBlockColors);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterKeyMappings);
        modEventBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(NeoForgeRegistryService.getRevelMenuType(), RevelContainerScreen::new));

        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onRenderGui);
    }

    @SuppressWarnings("deprecation")
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Map.Entry<ResourceId, DeferredHolder<Block, Block>> entry : NeoForgeRegistryService.getRegisteredBlocks().entrySet()) {
                Block block = entry.getValue().get();
                if (block instanceof RevelBlock rb) {
                    BlockRenderLayer layer = rb.settings().renderLayer();
                    RenderType rt = switch (layer) {
                        case SOLID -> RenderType.solid();
                        case CUTOUT -> RenderType.cutout();
                        case CUTOUT_MIPPED -> RenderType.cutoutMipped();
                        case TRANSLUCENT -> RenderType.translucent();
                    };
                    ItemBlockRenderTypes.setRenderLayer(block, rt);
                }
            }

            for (Map.Entry<ResourceId, DeferredHolder<Item, Item>> entry : NeoForgeRegistryService.getRegisteredItems().entrySet()) {
                ItemSettings settings = NeoForgeRegistryService.getAllItemSettings().get(entry.getKey());
                if (settings == null || settings.model() == null || settings.model().predicateTextures().isEmpty()) {
                    continue;
                }
                Item item = entry.getValue().get();
                for (ResourceId predicateId : settings.model().predicateTextures().keySet()) {
                    ItemProperties.register(item, NeoForgeTypeConverters.toResourceLocation(predicateId), (stack, level, entity, seed) -> {
                        ItemStackData data = NeoForgeTypeConverters.fromItemStack(stack);
                        if (ItemModelSpec.PREDICATE_EMPTY.equals(predicateId)) {
                            ItemResourceSpec res = settings.resource();
                            if (res != null && res.maxCapacity() > 0L) {
                                long stored = data.data().getLong(res.dataKey(), res.maxCapacity());
                                return stored <= 0L ? 1.0f : 0.0f;
                            }
                            return 0.0f;
                        }
                        if (ItemModelSpec.PREDICATE_ACTIVE.equals(predicateId)) {
                            if (settings.heldBeam() != null) {
                                return data.data().getBoolean(settings.heldBeam().activeDataKey(), false) ? 1.0f : 0.0f;
                            }
                            return data.data().getBoolean("revel_lib_active", false) ? 1.0f : 0.0f;
                        }
                        return data.data().getFloat(predicateId.path(), 0.0f);
                    });
                }
            }
        });
    }

    private static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        for (DeferredHolder<Block, Block> holder : NeoForgeRegistryService.getRegisteredBlocks().values()) {
            Block block = holder.get();
            if (block instanceof RevelBlock rb && rb.settings().blockTintProvider() != null) {
                event.register((state, level, pos, tintIndex) ->
                        rb.settings().blockTintProvider().getTintRgb(rb.toSnapshot(state), tintIndex), block);
            }
        }
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        for (KeyMappingSpec spec : NeoForgeRegistryService.getAllKeyMappings()) {
            KeyMapping km = new KeyMapping(
                    spec.translationKey(),
                    InputConstants.Type.KEYSYM,
                    spec.defaultKeyCode(),
                    spec.categoryKey()
            );
            REGISTERED_KEYS.put(spec.id(), km);
            KEY_CALLBACKS.put(spec.id(), spec.onPress());
            event.register(km);
        }
    }

    private static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        for (Map.Entry<ResourceId, KeyMapping> entry : REGISTERED_KEYS.entrySet()) {
            while (entry.getValue().consumeClick()) {
                Runnable cb = KEY_CALLBACKS.get(entry.getKey());
                if (cb != null) {
                    cb.run();
                }
            }
        }
        EventBus.INSTANCE.post(new ClientTickEvent(ClientTickEvent.Phase.END, CLIENT_TICKS.incrementAndGet()));
    }

    private static void onRenderGui(RenderGuiEvent.Post event) {
        Map<ResourceId, HudOverlayProvider> overlays = NeoForgeRegistryService.getAllHudOverlays();
        if (overlays.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.screen != null) {
            return;
        }
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        Map<EquipmentSlot, ItemStackData> equipment = new LinkedHashMap<>();
        equipment.put(EquipmentSlot.HEAD, NeoForgeTypeConverters.fromItemStack(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)));
        equipment.put(EquipmentSlot.CHEST, NeoForgeTypeConverters.fromItemStack(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)));
        equipment.put(EquipmentSlot.LEGS, NeoForgeTypeConverters.fromItemStack(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS)));
        equipment.put(EquipmentSlot.FEET, NeoForgeTypeConverters.fromItemStack(mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET)));

        HudLookContext lookCtx = new HudLookContext(
                new NeoForgeWorldAccess(mc.level),
                NeoForgeTypeConverters.fromBlockPos(hit.getBlockPos()),
                NeoForgeTypeConverters.fromDirection(hit.getDirection()),
                NeoForgeTypeConverters.fromItemStack(mc.player.getMainHandItem()),
                NeoForgeTypeConverters.fromItemStack(mc.player.getOffhandItem()),
                equipment
        );

        GuiGraphics g = event.getGuiGraphics();
        int x = mc.getWindow().getGuiScaledWidth() / 2 + 12;
        int y = mc.getWindow().getGuiScaledHeight() / 2 - 24;

        for (HudOverlayProvider provider : overlays.values()) {
            Optional<HudOverlaySpec> specOpt = provider.evaluate(lookCtx);
            if (specOpt.isEmpty()) {
                continue;
            }
            HudOverlaySpec spec = specOpt.get();
            int width = Math.max(110, mc.font.width(spec.title()) + 12);
            for (HudOverlaySpec.HudLine line : spec.lines()) {
                width = Math.max(width, mc.font.width(line.text()) + 12);
            }
            int height = 14 + spec.bars().size() * 10 + spec.lines().size() * 10 + 4;
            g.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xCC000000 | spec.accentColorRgb());
            g.fill(x, y, x + width, y + height, 0xCC101620);
            g.drawString(mc.font, spec.title(), x + 5, y + 4, 0xFF000000 | spec.accentColorRgb(), true);
            int cy = y + 15;
            for (HudOverlaySpec.HudBar bar : spec.bars()) {
                int bw = width - 10;
                g.fill(x + 5, cy, x + 5 + bw, cy + 5, 0xFF283240);
                g.fill(x + 5, cy, x + 5 + Math.round(bw * bar.ratio()), cy + 5, 0xFF000000 | bar.fillColorRgb());
                cy += 9;
            }
            for (HudOverlaySpec.HudLine line : spec.lines()) {
                g.drawString(mc.font, line.text(), x + 5, cy, 0xFF000000 | line.colorRgb(), false);
                cy += 10;
            }
            y += height + 6;
        }
    }

    private static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        for (Map.Entry<ResourceId, BlockSettings> entry : NeoForgeRegistryService.getAllBlockSettings().entrySet()) {
            ResourceId blockId = entry.getKey();
            BlockModelSpec model = entry.getValue().model();
            if (model == null || model.template() != BlockModelSpec.Template.BLOCKBENCH || model.blockbench() == null) {
                continue;
            }
            BlockbenchModelSpec bb = model.blockbench();
            for (BlockbenchModelSpec.PartGroup pg : bb.partGroups()) {
                ResourceId basePartId = BlockbenchModelSpec.partModelId(blockId, pg.partName());
                event.register(ModelResourceLocation.standalone(NeoForgeTypeConverters.toResourceLocation(basePartId)));
                for (String stateVal : bb.stateTextures().keySet()) {
                    ResourceId statePartId = BlockbenchModelSpec.partModelId(blockId, pg.partName(), stateVal);
                    event.register(ModelResourceLocation.standalone(NeoForgeTypeConverters.toResourceLocation(statePartId)));
                }
            }
        }
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (Map.Entry<ResourceId, BlockEntityTypeSettings> entry : NeoForgeRegistryService.getAllBlockEntitySettings().entrySet()) {
            BlockEntityTypeSettings settings = entry.getValue();
            if (settings.renderer() != null) {
                BlockEntityType<RevelBlockEntity> type = NeoForgeRegistryService.getBlockEntityType(entry.getKey());
                if (type != null) {
                    event.registerBlockEntityRenderer(type, ctx -> new RevelBlockEntityRenderer(settings.renderer()));
                }
            }
        }
    }
}
