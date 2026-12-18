package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityInstance;

import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public interface WorldAccess {
    boolean isClientSide();

    long getGameTime();

    long getDayTime();

    boolean isDay();

    boolean isNight();

    boolean isRaining();

    boolean isThundering();

    float getSunAngle();

    boolean canSeeSky(BlockPos pos);

    int getSkyLight(BlockPos pos);

    int getBlockLight(BlockPos pos);

    int getRedstoneSignal(BlockPos pos);

    ResourceId getBlockId(BlockPos pos);

    Optional<BlockEntityInstance> getBlockEntity(BlockPos pos);

    <T> Optional<T> getCapability(BlockPos pos, ResourceId capabilityId, Direction side);

    Set<BlockPos> findConnectedBlocks(BlockPos start, Predicate<ResourceId> blockFilter, int maxNodes);

    void setBlock(BlockPos pos, ResourceId blockId);

    void markDirty(BlockPos pos);

    void syncBlockEntity(BlockPos pos);

    void playSound(BlockPos pos, ResourceId soundId, float volume, float pitch);

    void spawnParticle(ResourceId particleId, double x, double y, double z, double vx, double vy, double vz);
}
