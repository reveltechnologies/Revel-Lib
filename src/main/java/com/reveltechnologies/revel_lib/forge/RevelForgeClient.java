package com.reveltechnologies.revel_lib.forge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockRenderLayer;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;

public final class RevelForgeClient {
    private RevelForgeClient() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RevelForgeClient::onClientSetup);
        modEventBus.addListener(RevelForgeClient::onRegisterRenderers);
    }

    @SuppressWarnings("deprecation")
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Map.Entry<ResourceId, RegistryObject<Block>> entry : ForgeRegistryService.getRegisteredBlocks().entrySet()) {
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
        for (Map.Entry<ResourceId, BlockEntityTypeSettings> entry : ForgeRegistryService.getAllBlockEntitySettings().entrySet()) {
            BlockEntityTypeSettings settings = entry.getValue();
            if (settings.renderer() != null) {
                BlockEntityType<RevelBlockEntity> type = ForgeRegistryService.getBlockEntityType(entry.getKey());
                if (type != null) {
                    event.registerBlockEntityRenderer(type, ctx -> new RevelBlockEntityRenderer(settings.renderer()));
                }
            }
        }
    }

    public static void openScreen(ResourceId screenId, Level level, BlockPos pos) {
        ScreenHandler handler = ForgeRegistryService.getScreenHandler(screenId);
        if (handler != null) {
            Minecraft.getInstance().setScreen(new RevelScreen(handler, level, pos));
        }
    }
}

