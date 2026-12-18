package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.network.PacketHandler;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public class FabricNetworkService implements NetworkService {
    public static final ResourceLocation CHANNEL_ID = new ResourceLocation("revel_lib", "main");
    private static final Map<ResourceId, PacketHandler> HANDLERS = new ConcurrentHashMap<>();
    private static BiConsumer<ResourceId, DataTag> clientSender = (id, payload) -> {};
    private static MinecraftServer activeServer;

    public static void initServer() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> activeServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> activeServer = null);
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL_ID, (server, player, handler, buf, responseSender) -> {
            ResourceId id = FabricTypeConverters.fromResourceLocation(buf.readResourceLocation());
            CompoundTag nbt = buf.readNbt();
            DataTag data = FabricTypeConverters.fromCompoundTag(nbt);
            server.execute(() -> dispatch(id, data, false));
        });
    }

    public static void setClientSender(BiConsumer<ResourceId, DataTag> sender) {
        clientSender = sender;
    }

    public static void dispatch(ResourceId packetId, DataTag payload, boolean isClientSide) {
        PacketHandler handler = HANDLERS.get(packetId);
        if (handler != null) {
            handler.handle(payload, isClientSide);
        }
    }

    @Override
    public void registerPacket(ResourceId packetId, PacketHandler handler) {
        HANDLERS.put(packetId, handler);
    }

    @Override
    public void sendToServer(ResourceId packetId, DataTag payload) {
        clientSender.accept(packetId, payload);
    }

    @Override
    public void sendToTracking(BlockPos pos, ResourceId packetId, DataTag payload) {
        if (activeServer == null) {
            return;
        }
        for (ServerPlayer player : activeServer.getPlayerList().getPlayers()) {
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeResourceLocation(FabricTypeConverters.toResourceLocation(packetId));
            buf.writeNbt(FabricTypeConverters.toCompoundTag(payload));
            ServerPlayNetworking.send(player, CHANNEL_ID, buf);
        }
    }
}
