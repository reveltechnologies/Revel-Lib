package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.network.PacketHandler;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public class FabricNetworkService implements NetworkService {
    public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("revel_lib", "main");
    private static final Map<ResourceId, PacketHandler> HANDLERS = new ConcurrentHashMap<>();
    private static BiConsumer<ResourceId, DataTag> clientSender = (id, payload) -> {};
    private static MinecraftServer activeServer;

    public static void initServer() {
        PayloadTypeRegistry.playC2S().register(RevelPayload.TYPE, RevelPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RevelPayload.TYPE, RevelPayload.CODEC);
        ServerLifecycleEvents.SERVER_STARTED.register(server -> activeServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> activeServer = null);
        ServerPlayNetworking.registerGlobalReceiver(RevelPayload.TYPE, (payload, context) ->
                context.server().execute(() -> dispatch(payload.packetId(), payload.payload(), false))
        );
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
        RevelPayload msg = new RevelPayload(packetId, payload);
        for (ServerPlayer player : activeServer.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, msg);
        }
    }

    public record RevelPayload(ResourceId packetId, DataTag payload) implements CustomPacketPayload {
        public static final Type<RevelPayload> TYPE = new Type<>(CHANNEL_ID);
        public static final StreamCodec<FriendlyByteBuf, RevelPayload> CODEC = StreamCodec.of(
                (buf, msg) -> {
                    buf.writeResourceLocation(FabricTypeConverters.toResourceLocation(msg.packetId));
                    buf.writeNbt(FabricTypeConverters.toCompoundTag(msg.payload));
                },
                buf -> {
                    ResourceId id = FabricTypeConverters.fromResourceLocation(buf.readResourceLocation());
                    CompoundTag nbt = buf.readNbt();
                    return new RevelPayload(id, FabricTypeConverters.fromCompoundTag(nbt));
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
