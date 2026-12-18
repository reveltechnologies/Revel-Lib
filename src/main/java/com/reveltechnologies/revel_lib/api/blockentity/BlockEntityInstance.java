package com.reveltechnologies.revel_lib.api.blockentity;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;

public interface BlockEntityInstance {
    default void tickServer(WorldAccess world, BlockPos pos) {
    }

    default void tickClient(WorldAccess world, BlockPos pos) {
    }

    default void save(DataTag tag) {
    }

    default void load(DataTag tag) {
    }

    default void writeSyncData(DataTag tag) {
        save(tag);
    }

    default void readSyncData(DataTag tag) {
        load(tag);
    }

    default <T> T getCapability(ResourceId capabilityId, Direction side) {
        return null;
    }
}
