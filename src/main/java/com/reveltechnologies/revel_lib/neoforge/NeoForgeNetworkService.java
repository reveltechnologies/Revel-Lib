package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.network.PacketHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NeoForgeNetworkService implements NetworkService {
    public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("revel_lib", "main");
    public static final ResourceId OPEN_SCREEN_PACKET = ResourceId.of("revel_lib", "open_screen");
    public static final ResourceId SCREEN_ACTION_PACKET = ResourceId.of("revel_lib", "screen_action");
    public static final ResourceId SCREEN_SYNC_PACKET = ResourceId.of("revel_lib", "screen_sync");
    private static final Map<ResourceId, PacketHandler> HANDLERS = new ConcurrentHashMap<>();

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playBidirectional(RevelPayload.TYPE, RevelPayload.CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    PacketHandler handler = HANDLERS.get(payload.packetId());
                    if (handler != null) {
                        handler.handle(payload.payload(), context.flow().isClientbound());
                    }
                })
        );
    }

    @Override
    public void registerPacket(ResourceId packetId, PacketHandler handler) {
        HANDLERS.put(packetId, handler);
    }

    @Override
    public void sendToServer(ResourceId packetId, DataTag payload) {
        PacketDistributor.sendToServer(new RevelPayload(packetId, payload));
    }

    @Override
    public void sendToTracking(BlockPos pos, ResourceId packetId, DataTag payload) {
        PacketDistributor.sendToAllPlayers(new RevelPayload(packetId, payload));
    }

    @Override
    public void sendToPlayer(UUID playerUuid, ResourceId packetId, DataTag payload) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(playerUuid);
        if (player != null) {
            PacketDistributor.sendToPlayer(player, new RevelPayload(packetId, payload));
        }
    }

    @Override
    public void sendToAllPlayers(ResourceId packetId, DataTag payload) {
        PacketDistributor.sendToAllPlayers(new RevelPayload(packetId, payload));
    }

    @Override
    public void sendToDimension(ResourceId dimensionId, ResourceId packetId, DataTag payload) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, NeoForgeTypeConverters.toResourceLocation(dimensionId));
        ServerLevel level = server.getLevel(key);
        if (level != null) {
            PacketDistributor.sendToPlayersInDimension(level, new RevelPayload(packetId, payload));
        }
    }

    @Override
    public void sendToNearby(ResourceId dimensionId, Vec3 center, double radius, ResourceId packetId, DataTag payload) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, NeoForgeTypeConverters.toResourceLocation(dimensionId));
        ServerLevel level = server.getLevel(key);
        if (level != null) {
            PacketDistributor.sendToPlayersNear(level, null, center.x(), center.y(), center.z(), radius, new RevelPayload(packetId, payload));
        }
    }

    public record RevelPayload(ResourceId packetId, DataTag payload) implements CustomPacketPayload {
        public static final Type<RevelPayload> TYPE = new Type<>(CHANNEL_ID);
        public static final StreamCodec<FriendlyByteBuf, RevelPayload> CODEC = StreamCodec.of(
                (buf, msg) -> {
                    buf.writeResourceLocation(NeoForgeTypeConverters.toResourceLocation(msg.packetId));
                    buf.writeNbt(NeoForgeTypeConverters.toCompoundTag(msg.payload));
                },
                buf -> {
                    ResourceId id = NeoForgeTypeConverters.fromResourceLocation(buf.readResourceLocation());
                    CompoundTag nbt = buf.readNbt();
                    return new RevelPayload(id, NeoForgeTypeConverters.fromCompoundTag(nbt));
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
