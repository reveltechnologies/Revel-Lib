package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockRenderLayer;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Map;

public final class RevelNeoForgeClient {
    private RevelNeoForgeClient() {
    }

    public static void register(IEventBus modEventBus) {
        RevelClientBridge.setScreenOpener((screenId, level, pos) -> {
            ScreenHandler handler = NeoForgeRegistryService.getScreenHandler(screenId);
            if (handler != null) {
                Minecraft.getInstance().setScreen(new RevelScreen(handler, level, pos));
            }
        });
        modEventBus.addListener(RevelNeoForgeClient::onClientSetup);
        modEventBus.addListener(RevelNeoForgeClient::onRegisterRenderers);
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
        });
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
