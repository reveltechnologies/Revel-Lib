package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.block.BlockStateProperty;
import com.reveltechnologies.revel_lib.api.block.BlockStateSnapshot;
import com.reveltechnologies.revel_lib.api.blockentity.BlockEntityInstance;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;
import com.reveltechnologies.revel_lib.api.media.BeamEffectSpec;
import com.reveltechnologies.revel_lib.api.world.DamageSpec;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.RayFilter;
import com.reveltechnologies.revel_lib.api.world.RayHitResult;
import com.reveltechnologies.revel_lib.api.world.SmeltingRecipeResult;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;
import com.reveltechnologies.revel_lib.api.world.WorldEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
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
    public int getRedstoneSignal(BlockPos pos, Direction side) {
        return level.getSignal(NeoForgeTypeConverters.toBlockPos(pos.relative(side)), NeoForgeTypeConverters.toDirection(side));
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
    public boolean isBlockRegistered(ResourceId blockId) {
        return BuiltInRegistries.BLOCK.containsKey(NeoForgeTypeConverters.toResourceLocation(blockId));
    }

    @Override
    public void removeBlock(BlockPos pos) {
        level.removeBlock(NeoForgeTypeConverters.toBlockPos(pos), false);
    }

    @Override
    public void triggerWorldEffect(ResourceId effectId, BlockPos pos, boolean visualOnly) {
        if (WorldEvents.LIGHTNING_STRIKE.equals(effectId) && level instanceof ServerLevel serverLevel) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
            if (bolt != null) {
                bolt.moveTo(pos.x() + 0.5, pos.y(), pos.z() + 0.5);
                bolt.setVisualOnly(visualOnly);
                serverLevel.addFreshEntity(bolt);
            }
        }
    }

    @Override
    public void explode(BlockPos pos, float power, boolean causesFire, boolean breaksBlocks) {
        if (!level.isClientSide()) {
            Level.ExplosionInteraction mode = breaksBlocks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
            level.explode(null, pos.x() + 0.5, pos.y() + 0.5, pos.z() + 0.5, power, causesFire, mode);
        }
    }

    @Override
    public BlockStateSnapshot getBlockState(BlockPos pos) {
        BlockState state = level.getBlockState(NeoForgeTypeConverters.toBlockPos(pos));
        if (state.getBlock() instanceof RevelBlock rb) {
            return rb.toSnapshot(state);
        }
        return new BlockStateSnapshot(Map.of());
    }

    @Override
    public <T> void setBlockStateProperty(BlockPos pos, BlockStateProperty<T> property, T value) {
        net.minecraft.core.BlockPos mcPos = NeoForgeTypeConverters.toBlockPos(pos);
        BlockState state = level.getBlockState(mcPos);
        if (state.getBlock() instanceof RevelBlock rb) {
            BlockState updated = rb.applyProperty(state, property, value);
            if (updated != state) {
                level.setBlock(mcPos, updated, 3);
            }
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
    public void updateComparatorOutput(BlockPos pos) {
        net.minecraft.core.BlockPos mcPos = NeoForgeTypeConverters.toBlockPos(pos);
        BlockState state = level.getBlockState(mcPos);
        level.updateNeighbourForOutputSignal(mcPos, state.getBlock());
        markDirty(pos);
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
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(options, x, y, z, 1, vx, vy, vz, 0.0);
            } else {
                level.addParticle(options, x, y, z, vx, vy, vz);
            }
        }
    }

    @Override
    public Optional<SmeltingRecipeResult> findSmeltingRecipe(ResourceId inputItemId) {
        Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(inputItemId));
        if (item == null) {
            return Optional.empty();
        }
        ItemStack input = new ItemStack(item);
        return level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level)
                .map(holder -> {
                    SmeltingRecipe recipe = holder.value();
                    ItemStack result = recipe.getResultItem(level.registryAccess());
                    ResourceId outId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ITEM.getKey(result.getItem()));
                    return new SmeltingRecipeResult(outId, result.getCount(), recipe.getCookingTime(), recipe.getExperience());
                });
    }

    @Override
    public int getFuelBurnTime(ResourceId itemId) {
        Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(itemId));
        if (item == null) {
            return 0;
        }
        return new ItemStack(item).getBurnTime(RecipeType.SMELTING);
    }

    @Override
    public void openScreen(ResourceId screenId, BlockPos pos) {
        if (level.isClientSide()) {
            RevelClientBridge.openScreen(screenId, level, NeoForgeTypeConverters.toBlockPos(pos));
        } else if (level instanceof ServerLevel sl) {
            net.minecraft.world.entity.player.Player nearest = sl.getNearestPlayer(pos.x() + 0.5, pos.y() + 0.5, pos.z() + 0.5, 16.0, false);
            if (nearest instanceof net.minecraft.server.level.ServerPlayer sp) {
                NeoForgeRegistryService.openContainerScreen(sp, screenId, NeoForgeTypeConverters.toBlockPos(pos));
            }
        }
    }

    @Override
    public Optional<EquipmentSlot> getArmorSlot(ResourceId itemId) {
        Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(itemId));
        if (item instanceof ArmorItem armor) {
            return Optional.of(NeoForgeTypeConverters.fromEquipmentSlot(armor.getEquipmentSlot()));
        }
        if (item instanceof RevelItem ri && ri.settings().wearable() != null) {
            return Optional.of(ri.settings().wearable().slot());
        }
        return Optional.empty();
    }

    @Override
    public List<EntitySnapshot> findLivingEntities(Vec3 min, Vec3 max) {
        AABB box = new AABB(min.x(), min.y(), min.z(), max.x(), max.y(), max.z());
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);
        List<EntitySnapshot> out = new ArrayList<>(entities.size());
        for (LivingEntity le : entities) {
            out.add(NeoForgeEventBus.toSnapshot(le));
        }
        return out;
    }

    @Override
    public boolean damageEntity(int entityId, DamageSpec spec) {
        Entity entity = level.getEntity(entityId);
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        var source = spec.bypassArmor() ? level.damageSources().magic() : level.damageSources().lightningBolt();
        return living.hurt(source, spec.amount());
    }

    @Override
    public void spawnBeamEffect(Vec3 from, Vec3 to, BeamEffectSpec spec) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        ParticleOptions particle = ParticleTypes.ELECTRIC_SPARK;
        if (spec.trailParticle() != null) {
            ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(NeoForgeTypeConverters.toResourceLocation(spec.trailParticle()));
            if (type instanceof ParticleOptions opts) {
                particle = opts;
            }
        }
        int steps = Math.max(4, (int) Math.ceil(from.distanceTo(to) * 4.0));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double x = from.x() + (to.x() - from.x()) * t;
            double y = from.y() + (to.y() - from.y()) * t;
            double z = from.z() + (to.z() - from.z()) * t;
            if (spec.style() == BeamEffectSpec.Style.JAGGED && i > 0 && i < steps && spec.amplitude() > 0.0f) {
                x += (sl.random.nextDouble() - 0.5) * spec.amplitude();
                y += (sl.random.nextDouble() - 0.5) * spec.amplitude();
                z += (sl.random.nextDouble() - 0.5) * spec.amplitude();
            }
            sl.sendParticles(particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public ResourceId dimensionId() {
        return NeoForgeTypeConverters.fromResourceLocation(level.dimension().location());
    }

    @Override
    public ResourceId biomeId(BlockPos pos) {
        return level.getBiome(NeoForgeTypeConverters.toBlockPos(pos)).unwrapKey()
                .map(k -> NeoForgeTypeConverters.fromResourceLocation(k.location()))
                .orElse(ResourceId.minecraft("plains"));
    }

    @Override
    public boolean isLoaded(BlockPos pos) {
        return level.isLoaded(NeoForgeTypeConverters.toBlockPos(pos));
    }

    @Override
    public void dropItem(Vec3 position, ItemStackData stack) {
        ItemStack mcStack = NeoForgeTypeConverters.toItemStack(stack);
        if (!mcStack.isEmpty()) {
            ItemEntity entity = new ItemEntity(level, position.x(), position.y(), position.z(), mcStack);
            level.addFreshEntity(entity);
        }
    }

    @Override
    public Optional<EntitySnapshot> spawnEntity(ResourceId entityType, Vec3 position, DataTag nbt) {
        if (!(level instanceof ServerLevel sl)) {
            return Optional.empty();
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(NeoForgeTypeConverters.toResourceLocation(entityType));
        if (type == null) {
            return Optional.empty();
        }
        Entity entity = type.create(sl);
        if (entity == null) {
            return Optional.empty();
        }
        entity.moveTo(position.x(), position.y(), position.z());
        if (sl.addFreshEntity(entity)) {
            return Optional.of(NeoForgeEventBus.toSnapshot(entity));
        }
        return Optional.empty();
    }

    @Override
    public Optional<PlayerAccess> getNearestPlayer(Vec3 position, double maxDistance) {
        Player p = level.getNearestPlayer(position.x(), position.y(), position.z(), maxDistance, false);
        return p != null ? Optional.of(new NeoForgePlayerAccess(p)) : Optional.empty();
    }

    @Override
    public List<PlayerAccess> findPlayers(Vec3 min, Vec3 max) {
        AABB box = new AABB(min.x(), min.y(), min.z(), max.x(), max.y(), max.z());
        List<Player> players = level.getEntitiesOfClass(Player.class, box);
        List<PlayerAccess> out = new ArrayList<>(players.size());
        for (Player p : players) {
            out.add(new NeoForgePlayerAccess(p));
        }
        return out;
    }

    @Override
    public Optional<PlayerAccess> getPlayerByUuid(UUID uuid) {
        Player p = level.getPlayerByUUID(uuid);
        return p != null ? Optional.of(new NeoForgePlayerAccess(p)) : Optional.empty();
    }

    @Override
    public boolean applyStatusEffect(int entityId, StatusEffectSpec effect) {
        Entity entity = level.getEntity(entityId);
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT.get(NeoForgeTypeConverters.toResourceLocation(effect.effectId()));
        if (mobEffect == null) {
            return false;
        }
        return living.addEffect(new MobEffectInstance(
                BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect),
                effect.durationTicks(),
                effect.amplifier(),
                false,
                effect.showParticles(),
                effect.showIcon()
        ));
    }

    @Override
    public void setEntityVelocity(int entityId, Vec3 velocity) {
        Entity entity = level.getEntity(entityId);
        if (entity != null) {
            entity.setDeltaMovement(velocity.x(), velocity.y(), velocity.z());
            entity.hurtMarked = true;
        }
    }

    @Override
    public DataTag getWorldData(ResourceId id) {
        if (!(level instanceof ServerLevel sl)) {
            return new DataTag();
        }
        String key = id.namespace() + "_" + id.path();
        RevelSavedData saved = sl.getDataStorage().computeIfAbsent(RevelSavedData.FACTORY, key);
        return saved.data.copy();
    }

    @Override
    public void saveWorldData(ResourceId id, DataTag data) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        String key = id.namespace() + "_" + id.path();
        RevelSavedData saved = sl.getDataStorage().computeIfAbsent(RevelSavedData.FACTORY, key);
        saved.data = data.copy();
        saved.setDirty();
    }

    private static final class RevelSavedData extends SavedData {
        static final Factory<RevelSavedData> FACTORY = new Factory<>(
                RevelSavedData::new,
                RevelSavedData::load
        );

        DataTag data = new DataTag();

        static RevelSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
            RevelSavedData sd = new RevelSavedData();
            sd.data = NeoForgeTypeConverters.fromCompoundTag(tag);
            return sd;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.merge(NeoForgeTypeConverters.toCompoundTag(data));
            return tag;
        }
    }
}
