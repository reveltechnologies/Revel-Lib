package com.reveltechnologies.revel_lib.forge;

import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityInstance;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class RevelBlockEntity extends BlockEntity {
    private final BlockEntityInstance instance;

    public RevelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, BlockEntityInstance instance) {
        super(type, pos, state);
        this.instance = instance;
    }

    public BlockEntityInstance getInstance() {
        return instance;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        DataTag data = new DataTag();
        instance.save(data);
        tag.put("revel_data", ForgeTypeConverters.toCompoundTag(data));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("revel_data")) {
            instance.load(ForgeTypeConverters.fromCompoundTag(tag.getCompound("revel_data")));
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        DataTag data = new DataTag();
        instance.writeSyncData(data);
        tag.put("revel_sync", ForgeTypeConverters.toCompoundTag(data));
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        if (tag.contains("revel_sync")) {
            instance.readSyncData(ForgeTypeConverters.fromCompoundTag(tag.getCompound("revel_sync")));
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null && tag.contains("revel_sync")) {
            instance.readSyncData(ForgeTypeConverters.fromCompoundTag(tag.getCompound("revel_sync")));
        }
    }
}
