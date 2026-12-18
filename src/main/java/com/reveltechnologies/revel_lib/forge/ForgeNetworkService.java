package com.reveltechnologies.revel_lib.forge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.network.PacketHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ForgeNetworkService implements NetworkService {
    private static final Map<ResourceId, PacketHandler> HANDLERS = new ConcurrentHashMap<>();
    private static SimpleChannel channel;

    public static void init() {
        if (channel != null) {
            return;
        }
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath("revel_lib", "main"))
                .networkProtocolVersion(1)
                .simpleChannel();
        channel.messageBuilder(GenericPacket.class, 0)
                .encoder(GenericPacket::encode)
                .decoder(GenericPacket::decode)
                .consumerMainThread(GenericPacket::handle)
                .add();
    }

    @Override
    public void registerPacket(ResourceId packetId, PacketHandler handler) {
        HANDLERS.put(packetId, handler);
    }

    @Override
    public void sendToServer(ResourceId packetId, DataTag payload) {
        if (channel != null) {
            channel.send(new GenericPacket(packetId, payload), PacketDistributor.SERVER.noArg());
        }
    }

    @Override
    public void sendToTracking(BlockPos pos, ResourceId packetId, DataTag payload) {
        if (channel != null) {
            channel.send(new GenericPacket(packetId, payload), PacketDistributor.ALL.noArg());
        }
    }

    public static final class GenericPacket {
        private final ResourceId packetId;
        private final DataTag payload;

        public GenericPacket(ResourceId packetId, DataTag payload) {
            this.packetId = packetId;
            this.payload = payload;
        }

        public static void encode(GenericPacket msg, FriendlyByteBuf buf) {
            buf.writeResourceLocation(ForgeTypeConverters.toResourceLocation(msg.packetId));
            buf.writeNbt(ForgeTypeConverters.toCompoundTag(msg.payload));
        }

        public static GenericPacket decode(FriendlyByteBuf buf) {
            ResourceId id = ForgeTypeConverters.fromResourceLocation(buf.readResourceLocation());
            CompoundTag nbt = buf.readNbt();
            return new GenericPacket(id, ForgeTypeConverters.fromCompoundTag(nbt));
        }

        public static void handle(GenericPacket msg, CustomPayloadEvent.Context ctx) {
            PacketHandler handler = HANDLERS.get(msg.packetId);
            if (handler != null) {
                handler.handle(msg.payload, ctx.isClientSide());
            }
            ctx.setPacketHandled(true);
        }
    }
}
