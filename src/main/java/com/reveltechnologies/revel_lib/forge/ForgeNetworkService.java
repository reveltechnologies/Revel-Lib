package com.reveltechnologies.revel_lib.forge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.network.PacketHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class ForgeNetworkService implements NetworkService {
    private static final String PROTOCOL_VERSION = "1";
    private static final Map<ResourceId, PacketHandler> HANDLERS = new ConcurrentHashMap<>();
    private static SimpleChannel channel;

    public static void init() {
        if (channel != null) {
            return;
        }
        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation("revel_lib", "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );
        channel.registerMessage(0, GenericPacket.class, GenericPacket::encode, GenericPacket::decode, GenericPacket::handle);
    }

    @Override
    public void registerPacket(ResourceId packetId, PacketHandler handler) {
        HANDLERS.put(packetId, handler);
    }

    @Override
    public void sendToServer(ResourceId packetId, DataTag payload) {
        if (channel != null) {
            channel.sendToServer(new GenericPacket(packetId, payload));
        }
    }

    @Override
    public void sendToTracking(BlockPos pos, ResourceId packetId, DataTag payload) {
        if (channel != null) {
            channel.send(PacketDistributor.ALL.noArg(), new GenericPacket(packetId, payload));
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

        public static void handle(GenericPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            boolean isClient = ctx.getDirection() == NetworkDirection.PLAY_TO_CLIENT;
            ctx.enqueueWork(() -> {
                PacketHandler handler = HANDLERS.get(msg.packetId);
                if (handler != null) {
                    handler.handle(msg.payload, isClient);
                }
            });
            ctx.setPacketHandled(true);
        }
    }
}
