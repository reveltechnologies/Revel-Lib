package com.reveltechnologies.revel_lib.api.world;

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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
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

    default int getRedstoneSignal(BlockPos pos, Direction side) {
        return getRedstoneSignal(pos.relative(side));
    }

    ResourceId getBlockId(BlockPos pos);

    boolean isAir(BlockPos pos);

    boolean isBlockSolid(BlockPos pos);

    boolean isBlockOpaque(BlockPos pos);

    RayHitResult raycast(Vec3 origin, Vec3 direction, double maxDistance, RayFilter filter);

    default RayHitResult raycastFromBlock(BlockPos pos, float pitchDegrees, float yawDegrees, double maxDistance, RayFilter filter) {
        Vec3 dir = Vec3.fromAngles(pitchDegrees, yawDegrees).normalize();
        Vec3 origin = Vec3.blockCenter(pos).add(dir.scale(0.55));
        return raycast(origin, dir, maxDistance, filter);
    }

    default boolean isRayClear(Vec3 origin, Vec3 direction, double maxDistance, RayFilter filter) {
        return !raycast(origin, direction, maxDistance, filter).hit();
    }

    default boolean isAngleClear(BlockPos pos, float pitchDegrees, float yawDegrees, double maxDistance, RayFilter filter) {
        return !raycastFromBlock(pos, pitchDegrees, yawDegrees, maxDistance, filter).hit();
    }

    default boolean isDirectionClear(BlockPos pos, Direction direction, int maxDistance, RayFilter filter) {
        Vec3 dir = Vec3.fromDirection(direction);
        Vec3 origin = Vec3.blockCenter(pos).add(dir.scale(0.55));
        return !raycast(origin, dir, maxDistance, filter).hit();
    }

    Optional<BlockEntityInstance> getBlockEntity(BlockPos pos);

    <T> Optional<T> getCapability(BlockPos pos, ResourceId capabilityId, Direction side);

    Set<BlockPos> findConnectedBlocks(BlockPos start, Predicate<ResourceId> blockFilter, int maxNodes);

    void setBlock(BlockPos pos, ResourceId blockId);

    default boolean isBlockRegistered(ResourceId blockId) {
        return false;
    }

    default void removeBlock(BlockPos pos) {
        setBlock(pos, ResourceId.minecraft("air"));
    }

    default void triggerWorldEffect(ResourceId effectId, BlockPos pos, boolean visualOnly) {
    }

    default void explode(BlockPos pos, float power, boolean causesFire, boolean breaksBlocks) {
    }

    default BlockStateSnapshot getBlockState(BlockPos pos) {
        return new BlockStateSnapshot(Map.of());
    }

    default <T> void setBlockStateProperty(BlockPos pos, BlockStateProperty<T> property, T value) {
        throw new UnsupportedOperationException("setBlockStateProperty is not implemented by this platform adapter yet.");
    }

    void markDirty(BlockPos pos);

    default void updateComparatorOutput(BlockPos pos) {
        markDirty(pos);
    }

    void syncBlockEntity(BlockPos pos);

    void playSound(BlockPos pos, ResourceId soundId, float volume, float pitch);

    void spawnParticle(ResourceId particleId, double x, double y, double z, double vx, double vy, double vz);

    default Optional<SmeltingRecipeResult> findSmeltingRecipe(ResourceId inputItemId) {
        return Optional.empty();
    }

    default int getFuelBurnTime(ResourceId itemId) {
        return 0;
    }

    default void openScreen(ResourceId screenId, BlockPos pos) {
    }

    default void openScreen(PlayerAccess player, ResourceId screenId, BlockPos pos) {
        if (player != null) {
            player.openScreen(screenId, pos);
        } else {
            openScreen(screenId, pos);
        }
    }

    default Optional<EquipmentSlot> getArmorSlot(ResourceId itemId) {
        return Optional.empty();
    }

    default List<EntitySnapshot> findLivingEntities(Vec3 min, Vec3 max) {
        return List.of();
    }

    default boolean damageEntity(int entityId, DamageSpec spec) {
        return false;
    }

    default void spawnBeamEffect(Vec3 from, Vec3 to, BeamEffectSpec spec) {
    }

    default ResourceId dimensionId() {
        return ResourceId.minecraft("overworld");
    }

    default ResourceId biomeId(BlockPos pos) {
        return ResourceId.minecraft("plains");
    }

    default boolean isLoaded(BlockPos pos) {
        return true;
    }

    default void dropItem(Vec3 position, ItemStackData stack) {
    }

    default Optional<EntitySnapshot> spawnEntity(ResourceId entityType, Vec3 position, DataTag nbt) {
        return Optional.empty();
    }

    default Optional<PlayerAccess> getNearestPlayer(Vec3 position, double maxDistance) {
        return Optional.empty();
    }

    default List<PlayerAccess> findPlayers(Vec3 min, Vec3 max) {
        return List.of();
    }

    default Optional<PlayerAccess> getPlayerByUuid(UUID uuid) {
        return Optional.empty();
    }

    default boolean applyStatusEffect(int entityId, StatusEffectSpec effect) {
        return false;
    }

    default void setEntityVelocity(int entityId, Vec3 velocity) {
    }

    default DataTag getWorldData(ResourceId id) {
        return new DataTag();
    }

    default void saveWorldData(ResourceId id, DataTag data) {
    }

    default void scheduleTick(BlockPos pos, int delayTicks, Runnable task) {
    }

    default Optional<EntityAccess> getEntity(UUID uuid) {
        return Optional.empty();
    }

    default Optional<EntityAccess> getEntity(int entityId) {
        return Optional.empty();
    }

    default List<EntityAccess> findEntities(Vec3 min, Vec3 max) {
        return List.of();
    }

    default Optional<EntityAccess> spawnLiveEntity(ResourceId entityType, Vec3 position, DataTag nbt) {
        return Optional.empty();
    }

    default Optional<WorldAccess> getDimensionWorld(ResourceId dimensionId) {
        return dimensionId().equals(dimensionId) ? Optional.of(this) : Optional.empty();
    }

    default boolean spawnProjectile(ResourceId projectileType, EntityAccess shooter, Vec3 origin, Vec3 direction, float speed, float inaccuracy) {
        return false;
    }

    default void explode(EntityAccess source, Vec3 position, float power, boolean causesFire, boolean breaksBlocks) {
        explode(new BlockPos((int) Math.floor(position.x()), (int) Math.floor(position.y()), (int) Math.floor(position.z())), power, causesFire, breaksBlocks);
    }

    default List<com.reveltechnologies.revel_lib.api.entity.EntityTypeSummary> listEntityTypes() {
        return List.of();
    }

    default boolean isEntityInTag(ResourceId entityType, ResourceId tagId) {
        return false;
    }

    default void openEntityScreen(ResourceId screenId, EntityAccess entity) {
    }

    default void broadcastServerMessage(String text) {
    }

    default String translateKey(String key) {
        return key;
    }

    default List<PlayerAccess> onlinePlayers() {
        return List.of();
    }

    default String resolvePlayerName(UUID playerUuid) {
        return getPlayerByUuid(playerUuid).map(PlayerAccess::name).orElse(null);
    }

    default boolean isBlockInTag(BlockPos pos, ResourceId tagId) {
        return false;
    }

    default String getDyeColor(ResourceId itemId) {
        return null;
    }

    default Optional<EntityAccess> respawnFromNbt(Vec3 position, DataTag entityNbt) {
        return Optional.empty();
    }
}
