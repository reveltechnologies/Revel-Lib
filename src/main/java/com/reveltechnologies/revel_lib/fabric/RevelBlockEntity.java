package com.reveltechnologies.revel_lib.fabric;

import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityInstance;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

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
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        DataTag data = new DataTag();
        instance.save(data);
        tag.put("revel_data", FabricTypeConverters.toCompoundTag(data));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("revel_data")) {
            instance.load(FabricTypeConverters.fromCompoundTag(tag.getCompound("revel_data")));
        }
        if (tag.contains("revel_sync")) {
            instance.readSyncData(FabricTypeConverters.fromCompoundTag(tag.getCompound("revel_sync")));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        DataTag data = new DataTag();
        instance.writeSyncData(data);
        tag.put("revel_sync", FabricTypeConverters.toCompoundTag(data));
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
