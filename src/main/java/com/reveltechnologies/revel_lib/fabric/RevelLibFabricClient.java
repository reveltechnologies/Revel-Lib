package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.block.BlockRenderLayer;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityTypeSettings;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.ui.ScreenHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Map;

public class RevelLibFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RevelClientBridge.setScreenOpener((screenId, level, pos) -> {
            ScreenHandler handler = FabricRegistryService.getScreenHandler(screenId);
            if (handler != null) {
                Minecraft.getInstance().setScreen(new RevelScreen(handler, level, pos));
            }
        });

        FabricNetworkService.setClientSender((packetId, payload) -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeResourceLocation(FabricTypeConverters.toResourceLocation(packetId));
            buf.writeNbt(FabricTypeConverters.toCompoundTag(payload));
            ClientPlayNetworking.send(FabricNetworkService.CHANNEL_ID, buf);
        });

        ClientPlayNetworking.registerGlobalReceiver(FabricNetworkService.CHANNEL_ID, (client, handler, buf, responseSender) -> {
            ResourceId id = FabricTypeConverters.fromResourceLocation(buf.readResourceLocation());
            CompoundTag nbt = buf.readNbt();
            DataTag data = FabricTypeConverters.fromCompoundTag(nbt);
            client.execute(() -> FabricNetworkService.dispatch(id, data, true));
        });

        for (Map.Entry<ResourceId, Block> entry : FabricRegistryService.getRegisteredBlocks().entrySet()) {
            Block block = entry.getValue();
            if (block instanceof RevelBlock rb) {
                BlockRenderLayer layer = rb.settings().renderLayer();
                RenderType rt = switch (layer) {
                    case SOLID -> RenderType.solid();
                    case CUTOUT -> RenderType.cutout();
                    case CUTOUT_MIPPED -> RenderType.cutoutMipped();
                    case TRANSLUCENT -> RenderType.translucent();
                };
                BlockRenderLayerMap.INSTANCE.putBlock(block, rt);
            }
        }

        for (Map.Entry<ResourceId, BlockEntityTypeSettings> entry : FabricRegistryService.getAllBlockEntitySettings().entrySet()) {
            BlockEntityTypeSettings settings = entry.getValue();
            if (settings.renderer() != null) {
                BlockEntityType<RevelBlockEntity> type = FabricRegistryService.getBlockEntityType(entry.getKey());
                if (type != null) {
                    BlockEntityRenderers.register(type, ctx -> new RevelBlockEntityRenderer(settings.renderer()));
                }
            }
        }
    }
}
