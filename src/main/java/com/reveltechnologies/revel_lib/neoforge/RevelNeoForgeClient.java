package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import com.reveltechnologies.revel_lib.api.ItemSettings;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockModelSpec;
import com.reveltechnologies.revel_lib.api.block.BlockRenderLayer;
import com.reveltechnologies.revel_lib.api.block.BlockSettings;
import com.reveltechnologies.revel_lib.api.block.BlockStateSnapshot;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.client.KeyMappingSpec;
import com.reveltechnologies.revel_lib.api.event.ClientChatReceiveEvent;
import com.reveltechnologies.revel_lib.api.event.ClientInteractionEvent;
import com.reveltechnologies.revel_lib.api.event.ClientTickEvent;
import com.reveltechnologies.revel_lib.api.event.EventBus;
import com.reveltechnologies.revel_lib.api.hud.HudLookContext;
import com.reveltechnologies.revel_lib.api.hud.HudOverlayProvider;
import com.reveltechnologies.revel_lib.api.hud.HudOverlaySpec;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.HeldBeamSpec;
import com.reveltechnologies.revel_lib.api.item.ItemModelSpec;
import com.reveltechnologies.revel_lib.api.item.ItemResourceSpec;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.resource.BlockbenchModelSpec;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public final class RevelNeoForgeClient {
    private static final Map<ResourceId, KeyMapping> REGISTERED_KEYS = new LinkedHashMap<>();
    private static final Map<ResourceId, Runnable> KEY_CALLBACKS = new LinkedHashMap<>();
    private static final AtomicLong CLIENT_TICKS = new AtomicLong(0L);
    private static HumanoidModel<LivingEntity> visorArmorModel;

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

        NetworkService.INSTANCE.registerPacket(NeoForgeNetworkService.SCREEN_SYNC_PACKET, (payload, isClientbound) -> {
            if (!isClientbound) {
                return;
            }
            int containerId = payload.getInt("containerId", -1);
            var syncTag = payload.getTag("syncData");
            RevelContainerScreen.onSyncPacketReceived(containerId, syncTag);
        });

        RevelClientBridge.setScreenOpener((screenId, level, pos) -> {
            ScreenHandler handler = NeoForgeRegistryService.getScreenHandler(screenId);
            if (handler != null) {
                Minecraft.getInstance().setScreen(new RevelScreen(handler, level, pos));
            }
        });

        RevelClientBridge.setClientRegistryAccess(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                return mc.level.registryAccess();
            }
            if (mc.getConnection() != null) {
                return mc.getConnection().registryAccess();
            }
            return null;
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
        modEventBus.addListener(RevelNeoForgeClient::onAddLayers);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterAdditionalModels);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterBlockColors);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterItemColors);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterClientExtensions);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterKeyMappings);
        modEventBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(NeoForgeRegistryService.getRevelMenuType(), RevelContainerScreen::new));

        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onClientChat);
        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onInteractionTrigger);
        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onClientLogout);
        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onRenderGui);
        NeoForge.EVENT_BUS.addListener(RevelNeoForgeClient::onRenderLevelStage);
    }

    @SuppressWarnings("deprecation")
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (String modId : NeoForgeConfigService.getRegisteredModIds()) {
                if (!NeoForgeConfigService.isAutoScreenEnabled(modId)) {
                    continue;
                }
                net.neoforged.fml.ModList.get().getModContainerById(modId).ifPresent(container -> {
                    if (container.getCustomExtension(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class).isEmpty()) {
                        container.registerExtensionPoint(
                                net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                                (mc, parent) -> new RevelConfigScreen(parent, modId, container.getModInfo().getDisplayName())
                        );
                    }
                });
            }

            for (Map.Entry<ResourceId, DeferredHolder<Block, Block>> entry : NeoForgeRegistryService.getRegisteredBlocks().entrySet()) {
                Block block = entry.getValue().get();
                BlockSettings settings = NeoForgeRegistryService.getAllBlockSettings().get(entry.getKey());
                if (settings != null) {
                    BlockRenderLayer layer = settings.renderLayer();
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
                        0xFF000000 | (rb.settings().blockTintProvider().getTintRgb(rb.toSnapshot(state), tintIndex) & 0xFFFFFF), block);
            }
        }
    }

    private static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        for (DeferredHolder<Block, Block> holder : NeoForgeRegistryService.getRegisteredBlocks().values()) {
            Block block = holder.get();
            if (block instanceof RevelBlock rb && rb.settings().blockTintProvider() != null && rb.settings().registerBlockItem()) {
                Item blockItem = rb.asItem();
                if (blockItem != Items.AIR) {
                    BlockStateSnapshot defaultSnap = rb.toSnapshot(rb.defaultBlockState());
                    event.register((stack, tintIndex) ->
                            0xFF000000 | (rb.settings().blockTintProvider().getTintRgb(defaultSnap, tintIndex) & 0xFFFFFF), blockItem);
                }
            }
        }
    }

    public static HumanoidModel<LivingEntity> createVisorArmorModel() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.25f, -5.25f, -4.85f, 8.5f, 2.3f, 0.85f)
                .texOffs(2, 17).addBox(-3.3f, -2.95f, -4.82f, 2.4f, 0.65f, 0.82f)
                .texOffs(2, 17).addBox(0.9f, -2.95f, -4.82f, 2.4f, 0.65f, 0.82f)
                .texOffs(24, 16).addBox(-4.45f, -5.75f, -4.95f, 8.9f, 0.55f, 0.95f)
                .texOffs(24, 16).addBox(-4.45f, -5.65f, -4.55f, 0.5f, 1.35f, 5.8f)
                .texOffs(24, 16).addBox(3.95f, -5.65f, -4.55f, 0.5f, 1.35f, 5.8f)
                .texOffs(1, 17).addBox(-4.52f, -5.2f, -4.55f, 0.52f, 1.5f, 2.5f)
                .texOffs(1, 17).addBox(4.0f, -5.2f, -4.55f, 0.52f, 1.5f, 2.5f),
                PartPose.ZERO);
        HumanoidModel<LivingEntity> model = new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
        model.young = false;
        model.setAllVisible(false);
        model.head.visible = true;
        return model;
    }

    public static HumanoidModel<LivingEntity> getVisorArmorModel() {
        if (visorArmorModel == null) {
            visorArmorModel = createVisorArmorModel();
        }
        return visorArmorModel;
    }

    private static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        for (DeferredHolder<Item, Item> holder : NeoForgeRegistryService.getRegisteredItems().values()) {
            Item item = holder.get();
            if (item instanceof RevelArmorItem rai
                    && rai.settings().wearable() != null
                    && rai.settings().wearable().slot() == EquipmentSlot.HEAD
                    && rai.settings().wearable().emissive()) {
                event.registerItem(new IClientItemExtensions() {
                    @Override
                    public HumanoidModel<?> getHumanoidArmorModel(
                            LivingEntity entity,
                            ItemStack stack,
                            net.minecraft.world.entity.EquipmentSlot slot,
                            HumanoidModel<?> original
                    ) {
                        if (slot == net.minecraft.world.entity.EquipmentSlot.HEAD) {
                            HumanoidModel<LivingEntity> m = getVisorArmorModel();
                            m.young = original.young;
                            m.setAllVisible(false);
                            m.head.visible = true;
                            m.head.copyFrom(original.head);
                            return m;
                        }
                        return original;
                    }
                }, item);
            }
        }
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        for (KeyMappingSpec spec : NeoForgeRegistryService.getAllKeyMappings()) {
            InputConstants.Type inputType = spec.isMouse() ? InputConstants.Type.MOUSE : InputConstants.Type.KEYSYM;
            KeyMapping km = new KeyMapping(
                    spec.translationKey(),
                    inputType,
                    spec.defaultKeyCode(),
                    spec.categoryKey()
            );
            REGISTERED_KEYS.put(spec.id(), km);
            KEY_CALLBACKS.put(spec.id(), spec.onPress());
            event.register(km);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            try {
                var renderer = event.getRenderer((EntityType) type);
                if (renderer instanceof LivingEntityRenderer<?, ?> livingRenderer) {
                    livingRenderer.addLayer(new EntityAccessoryRenderLayer(livingRenderer));
                }
            } catch (Throwable ignored) {
            }
        }
        for (PlayerSkin.Model skin : event.getSkins()) {
            var renderer = event.getSkin(skin);
            if (renderer instanceof LivingEntityRenderer<?, ?> livingRenderer) {
                livingRenderer.addLayer(new EntityAccessoryRenderLayer(livingRenderer));
            }
        }
    }

    private static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        RevelMountController.clientTick();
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

    private static void onClientChat(ClientChatReceivedEvent event) {
        String key = "";
        if (event.getMessage().getContents() instanceof TranslatableContents tc) {
            key = tc.getKey();
        }
        boolean overlay = event instanceof ClientChatReceivedEvent.System sys && sys.isOverlay();
        ClientChatReceiveEvent evt = new ClientChatReceiveEvent(key, event.getMessage().getString(), overlay);
        EventBus.INSTANCE.post(evt);
        if (evt.isCancelled()) {
            event.setCanceled(true);
        }
    }

    private static void onInteractionTrigger(InputEvent.InteractionKeyMappingTriggered event) {
        ClientInteractionEvent.Action action;
        if (event.isAttack()) {
            action = ClientInteractionEvent.Action.ATTACK;
        } else if (event.isUseItem()) {
            action = ClientInteractionEvent.Action.USE;
        } else if (event.isPickBlock()) {
            action = ClientInteractionEvent.Action.PICK_ITEM;
        } else {
            return;
        }
        ClientInteractionEvent evt = new ClientInteractionEvent(action);
        EventBus.INSTANCE.post(evt);
        if (evt.isCancelled()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    private static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        RevelEntityManager.clearClientCache();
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

    private static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        boolean drewBeam = false;
        boolean drewProjection = false;

        for (Player player : mc.level.players()) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.isEmpty() || !(stack.getItem() instanceof RevelItem ri)) {
                    continue;
                }
                HeldBeamSpec beam = ri.settings().heldBeam();
                if (beam == null) {
                    continue;
                }
                if (!beam.visibleToAllPlayers() && player != mc.player) {
                    continue;
                }
                ItemStackData data = NeoForgeTypeConverters.fromItemStack(stack);
                if (!data.data().getBoolean(beam.activeDataKey(), false)) {
                    continue;
                }
                String reqKey = beam.requiredPositiveResourceKey();
                if (reqKey != null && !reqKey.isEmpty()) {
                    long defaultCap = ri.settings().resource() != null ? ri.settings().resource().maxCapacity() : 0L;
                    if (data.data().getLong(reqKey, defaultCap) <= 0L) {
                        continue;
                    }
                }

                Vec3 eyePos = player.getEyePosition(partialTick);
                Vec3 look = player.getViewVector(partialTick).normalize();
                double maxDist = Math.max(0.5, beam.maxDistance());
                Vec3 rayEnd = eyePos.add(look.scale(maxDist));

                BlockHitResult blockHit = mc.level.clip(new ClipContext(
                        eyePos, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player
                ));
                Vec3 hitPos = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : rayEnd;
                double hitDistSq = eyePos.distanceToSqr(hitPos);
                boolean hitSomething = blockHit.getType() != HitResult.Type.MISS;

                if (beam.stopAtEntities()) {
                    AABB searchBox = player.getBoundingBox().expandTowards(look.scale(maxDist)).inflate(1.0);
                    EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                            player, eyePos, hitPos, searchBox,
                            e -> !e.isSpectator() && e.isPickable(),
                            hitDistSq
                    );
                    if (entityHit != null) {
                        hitPos = entityHit.getLocation();
                        hitSomething = true;
                    }
                }

                Vec3 start = computeHandBeamOrigin(mc, player, hand, camPos, look, partialTick, event.getCamera());
                Vec3 delta = hitPos.subtract(start);
                Vec3 beamDir = delta.lengthSqr() > 1e-6 ? delta.normalize() : look;
                Vec3 worldUp = Math.abs(beamDir.y) > 0.98 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
                Vec3 beamRight = beamDir.cross(worldUp).normalize();
                Vec3 beamUp = beamRight.cross(beamDir).normalize();

                float r = ((beam.colorRgb() >> 16) & 0xFF) / 255.0f;
                float g = ((beam.colorRgb() >> 8) & 0xFF) / 255.0f;
                float b = (beam.colorRgb() & 0xFF) / 255.0f;
                float halfW = Math.max(0.005f, beam.thickness() * 0.5f);

                VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());
                poseStack.pushPose();
                poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
                Matrix4f mat = poseStack.last().pose();

                drawBeamRibbon(vc, mat, start, hitPos, beamRight.scale(halfW), r, g, b, 0.72f);
                drawBeamRibbon(vc, mat, start, hitPos, beamUp.scale(halfW), r, g, b, 0.72f);
                drawBeamRibbon(vc, mat, start, hitPos, beamRight.scale(halfW * 0.45f), 1.0f, 1.0f, 1.0f, 0.95f);
                drawBeamRibbon(vc, mat, start, hitPos, beamUp.scale(halfW * 0.45f), 1.0f, 1.0f, 1.0f, 0.95f);

                if (hitSomething && beam.impactFlareSize() > 0.0f) {
                    Vec3 dirToStart = start.subtract(hitPos).normalize();
                    Vec3 flareCenter = hitPos.add(dirToStart.scale(0.025));
                    float fs = beam.impactFlareSize() * 0.5f;
                    Vec3 fRight = new Vec3(event.getCamera().getLeftVector()).scale(-fs);
                    Vec3 fUp = new Vec3(event.getCamera().getUpVector()).scale(fs);
                    drawFlareQuad(vc, mat, flareCenter, fRight, fUp, r, g, b, 0.85f);
                    drawFlareQuad(vc, mat, flareCenter, fRight.scale(0.5), fUp.scale(0.5), 1.0f, 1.0f, 1.0f, 1.0f);
                }
                drewBeam = true;

                if (beam.projectionMode() == HeldBeamSpec.ProjectionMode.OTHER_HAND_BLOCK
                        && blockHit.getType() == HitResult.Type.BLOCK) {
                    InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                    ItemStack otherStack = player.getItemInHand(otherHand);
                    if (!otherStack.isEmpty() && otherStack.getItem() instanceof BlockItem bi) {
                        net.minecraft.core.BlockPos projPos = blockHit.getBlockPos().relative(blockHit.getDirection());
                        net.minecraft.world.level.block.state.BlockState projState = bi.getBlock().defaultBlockState();
                        BakedModel projModel = mc.getBlockRenderer().getBlockModel(projState);
                        poseStack.pushPose();
                        poseStack.translate(projPos.getX() + 0.001, projPos.getY() + 0.001, projPos.getZ() + 0.001);
                        poseStack.scale(0.998f, 0.998f, 0.998f);
                        mc.getBlockRenderer().getModelRenderer().renderModel(
                                poseStack.last(),
                                bufferSource.getBuffer(RenderType.translucent()),
                                projState,
                                projModel,
                                r * 0.5f + 0.5f,
                                g * 0.5f + 0.5f,
                                b * 0.5f + 0.5f,
                                LightTexture.FULL_BRIGHT,
                                OverlayTexture.NO_OVERLAY
                        );
                        poseStack.popPose();
                        drewProjection = true;
                    }
                }

                poseStack.popPose();
            }
        }

        if (drewBeam) {
            bufferSource.endBatch(RenderType.lightning());
        }
        if (drewProjection) {
            bufferSource.endBatch(RenderType.translucent());
        }
    }

    private static Vec3 computeHandBeamOrigin(
            Minecraft mc,
            Player player,
            InteractionHand hand,
            Vec3 camPos,
            Vec3 look,
            float partialTick,
            net.minecraft.client.Camera camera
    ) {
        boolean isRightHand = (hand == InteractionHand.MAIN_HAND)
                ? (player.getMainArm() == HumanoidArm.RIGHT)
                : (player.getMainArm() == HumanoidArm.LEFT);
        double sideSign = isRightHand ? 1.0 : -1.0;

        if (player == mc.player && mc.options.getCameraType().isFirstPerson()) {
            double fovScale = 960.0 / (double) mc.options.fov().get().intValue();
            Vec3 nearVec = camera.getNearPlane().getPointOnPlane((float) (sideSign * 0.52), -0.32F).scale(fovScale);
            float swing = player.getAttackAnim(partialTick);
            float swingSin = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
            nearVec = nearVec.yRot(swingSin * 0.5F);
            nearVec = nearVec.xRot(-swingSin * 0.7F);
            return camPos.add(nearVec);
        }

        float bodyYawRad = Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot) * ((float) Math.PI / 180.0F);
        double sin = Mth.sin(bodyYawRad);
        double cos = Mth.cos(bodyYawRad);
        float scale = player.getScale();
        double sideOffset = sideSign * 0.35 * scale;
        double forwardOffset = 0.45 * scale;
        float crouchOffset = player.isCrouching() ? -0.1875F : 0.0F;
        double baseX = Mth.lerp(partialTick, player.xo, player.getX());
        double baseY = Mth.lerp(partialTick, player.yo, player.getY()) + player.getEyeHeight() - 0.60 * scale + crouchOffset;
        double baseZ = Mth.lerp(partialTick, player.zo, player.getZ());
        Vec3 handPos = new Vec3(
                baseX - cos * sideOffset - sin * forwardOffset,
                baseY,
                baseZ - sin * sideOffset + cos * forwardOffset
        );
        return handPos.add(look.scale(0.35 * scale));
    }

    private static void drawBeamRibbon(VertexConsumer vc, Matrix4f mat, Vec3 a, Vec3 b, Vec3 side, float r, float g, float bl, float al) {
        vc.addVertex(mat, (float) (a.x - side.x), (float) (a.y - side.y), (float) (a.z - side.z)).setColor(r, g, bl, al);
        vc.addVertex(mat, (float) (a.x + side.x), (float) (a.y + side.y), (float) (a.z + side.z)).setColor(r, g, bl, al);
        vc.addVertex(mat, (float) (b.x + side.x), (float) (b.y + side.y), (float) (b.z + side.z)).setColor(r, g, bl, al);
        vc.addVertex(mat, (float) (b.x - side.x), (float) (b.y - side.y), (float) (b.z - side.z)).setColor(r, g, bl, al);
    }

    private static void drawFlareQuad(VertexConsumer vc, Matrix4f mat, Vec3 center, Vec3 right, Vec3 up, float r, float g, float bl, float al) {
        vc.addVertex(mat, (float) (center.x - right.x - up.x), (float) (center.y - right.y - up.y), (float) (center.z - right.z - up.z)).setColor(r, g, bl, al);
        vc.addVertex(mat, (float) (center.x + right.x - up.x), (float) (center.y + right.y - up.y), (float) (center.z + right.z - up.z)).setColor(r, g, bl, al);
        vc.addVertex(mat, (float) (center.x + right.x + up.x), (float) (center.y + right.y + up.y), (float) (center.z + right.z + up.z)).setColor(r, g, bl, al);
        vc.addVertex(mat, (float) (center.x - right.x + up.x), (float) (center.y - right.y + up.y), (float) (center.z - right.z + up.z)).setColor(r, g, bl, al);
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
                    event.registerBlockEntityRenderer(type, ctx -> new RevelBlockEntityRenderer(ctx, settings.renderer()));
                }
            }
        }
    }
}
