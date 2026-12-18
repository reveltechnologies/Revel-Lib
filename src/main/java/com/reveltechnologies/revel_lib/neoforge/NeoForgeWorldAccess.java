package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityInstance;
import com.reveltechnologies.revel_lib.api.world.RayFilter;
import com.reveltechnologies.revel_lib.api.world.RayHitResult;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

public final class NeoForgeWorldAccess implements WorldAccess {
    private final Level level;

    public NeoForgeWorldAccess(Level level) {
        this.level = level;
    }

    public Level level() {
        return level;
    }

    @Override
    public boolean isClientSide() {
        return level.isClientSide();
    }

    @Override
    public long getGameTime() {
        return level.getGameTime();
    }

    @Override
    public long getDayTime() {
        return level.getDayTime();
    }

    @Override
    public boolean isDay() {
        return level.isDay();
    }

    @Override
    public boolean isNight() {
        return level.isNight();
    }

    @Override
    public boolean isRaining() {
        return level.isRaining();
    }

    @Override
    public boolean isThundering() {
        return level.isThundering();
    }

    @Override
    public float getSunAngle() {
        return (float) Math.toDegrees(level.getSunAngle(0.0f));
    }

    @Override
    public boolean canSeeSky(BlockPos pos) {
        return level.canSeeSky(NeoForgeTypeConverters.toBlockPos(pos));
    }

    @Override
    public int getSkyLight(BlockPos pos) {
        return level.getBrightness(LightLayer.SKY, NeoForgeTypeConverters.toBlockPos(pos));
    }

    @Override
    public int getBlockLight(BlockPos pos) {
        return level.getBrightness(LightLayer.BLOCK, NeoForgeTypeConverters.toBlockPos(pos));
    }

    @Override
    public int getRedstoneSignal(BlockPos pos) {
        return level.getBestNeighborSignal(NeoForgeTypeConverters.toBlockPos(pos));
    }

    @Override
    public ResourceId getBlockId(BlockPos pos) {
        Block block = level.getBlockState(NeoForgeTypeConverters.toBlockPos(pos)).getBlock();
        return NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.BLOCK.getKey(block));
    }

    @Override
    public boolean isAir(BlockPos pos) {
        return level.getBlockState(NeoForgeTypeConverters.toBlockPos(pos)).isAir();
    }

    @Override
    public boolean isBlockSolid(BlockPos pos) {
        net.minecraft.core.BlockPos mcPos = NeoForgeTypeConverters.toBlockPos(pos);
        return !level.getBlockState(mcPos).getCollisionShape(level, mcPos).isEmpty();
    }

    @Override
    public boolean isBlockOpaque(BlockPos pos) {
        return level.getBlockState(NeoForgeTypeConverters.toBlockPos(pos)).canOcclude();
    }

    @Override
    public RayHitResult raycast(Vec3 origin, Vec3 direction, double maxDistance, RayFilter filter) {
        Vec3 norm = direction.normalize();
        Vec3 end = origin.add(norm.scale(maxDistance));
        ClipContext.Block blockMode = switch (filter) {
            case SOLID, FLUIDS -> ClipContext.Block.COLLIDER;
            case OPAQUE -> ClipContext.Block.VISUAL;
            case NON_AIR -> ClipContext.Block.OUTLINE;
        };
        ClipContext.Fluid fluidMode = filter == RayFilter.FLUIDS ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE;
        BlockHitResult hit = level.clip(new ClipContext(
                NeoForgeTypeConverters.toVec3(origin),
                NeoForgeTypeConverters.toVec3(end),
                blockMode,
                fluidMode,
                CollisionContext.empty()
        ));
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = NeoForgeTypeConverters.fromBlockPos(hit.getBlockPos());
            Vec3 hitLoc = NeoForgeTypeConverters.fromVec3(hit.getLocation());
            return RayHitResult.hit(
                    hitPos,
                    getBlockId(hitPos),
                    NeoForgeTypeConverters.fromDirection(hit.getDirection()),
                    hitLoc,
                    origin.distanceTo(hitLoc)
            );
        }
        return RayHitResult.miss(end, maxDistance);
    }

    @Override
    public Optional<BlockEntityInstance> getBlockEntity(BlockPos pos) {
        BlockEntity be = level.getBlockEntity(NeoForgeTypeConverters.toBlockPos(pos));
        if (be instanceof RevelBlockEntity rbe) {
            return Optional.of(rbe.getInstance());
        }
        return Optional.empty();
    }

    @Override
    public <T> Optional<T> getCapability(BlockPos pos, ResourceId capabilityId, Direction side) {
        return getBlockEntity(pos).map(be -> be.getCapability(capabilityId, side));
    }

    @Override
    public Set<BlockPos> findConnectedBlocks(BlockPos start, Predicate<ResourceId> blockFilter, int maxNodes) {
        Set<BlockPos> visited = new LinkedHashSet<>();
        if (maxNodes <= 0) {
            return visited;
        }
        Queue<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && visited.size() < maxNodes) {
            BlockPos current = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (!visited.contains(next) && blockFilter.test(getBlockId(next))) {
                    visited.add(next);
                    queue.add(next);
                    if (visited.size() >= maxNodes) {
                        break;
                    }
                }
            }
        }
        return visited;
    }

    @Override
    public void setBlock(BlockPos pos, ResourceId blockId) {
        Block block = BuiltInRegistries.BLOCK.get(NeoForgeTypeConverters.toResourceLocation(blockId));
        if (block != null) {
            level.setBlock(NeoForgeTypeConverters.toBlockPos(pos), block.defaultBlockState(), 3);
        }
    }

    @Override
    public void markDirty(BlockPos pos) {
        BlockEntity be = level.getBlockEntity(NeoForgeTypeConverters.toBlockPos(pos));
        if (be != null) {
            be.setChanged();
        }
    }

    @Override
    public void syncBlockEntity(BlockPos pos) {
        net.minecraft.core.BlockPos mcPos = NeoForgeTypeConverters.toBlockPos(pos);
        BlockState state = level.getBlockState(mcPos);
        level.sendBlockUpdated(mcPos, state, state, 3);
    }

    @Override
    public void playSound(BlockPos pos, ResourceId soundId, float volume, float pitch) {
        level.playSound(
                null,
                NeoForgeTypeConverters.toBlockPos(pos),
                NeoForgeTypeConverters.lookupSound(soundId),
                SoundSource.BLOCKS,
                volume,
                pitch
        );
    }

    @Override
    public void spawnParticle(ResourceId particleId, double x, double y, double z, double vx, double vy, double vz) {
        ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(NeoForgeTypeConverters.toResourceLocation(particleId));
        if (type instanceof ParticleOptions options) {
            level.addParticle(options, x, y, z, vx, vy, vz);
        }
    }
}
