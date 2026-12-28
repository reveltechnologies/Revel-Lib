package com.reveltechnologies.revel_lib.api.world;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.entity.EntityAllianceSpec;
import com.reveltechnologies.revel_lib.api.entity.EntityVisualProfile;
import com.reveltechnologies.revel_lib.api.entity.MobAiProfile;
import com.reveltechnologies.revel_lib.api.entity.MountControlProfile;
import com.reveltechnologies.revel_lib.api.item.EquipmentSlot;
import com.reveltechnologies.revel_lib.api.item.ItemStackData;
import com.reveltechnologies.revel_lib.api.item.StatusEffectSpec;

import java.util.List;
import java.util.UUID;

public interface EntityAccess {
    UUID uuid();

    int networkId();

    ResourceId typeId();

    String typeTranslationKey();

    String displayName();

    String customName();

    boolean hasCustomName();

    boolean isAlive();

    boolean isRemoved();

    boolean isPlayer();

    boolean isLiving();

    boolean isMob();

    boolean isHostile();

    boolean isAnimal();

    boolean isFlyingCapable();

    boolean isAquaticCapable();

    boolean isInEntityTag(ResourceId tagId);

    boolean isVanillaTamable();

    boolean isVanillaTamed();

    boolean setVanillaTamed(UUID ownerUuid);

    UUID getExternalOwnerUuid();

    boolean isSaddleableVanilla();

    boolean isVanillaSaddled();

    default void setVanillaSaddled(boolean saddled) {
    }

    boolean hasVanillaInventory();

    default boolean isHumanoidArmorUser() {
        return false;
    }

    default boolean supportsBodyArmor() {
        return false;
    }

    default boolean supportsHands() {
        return false;
    }

    default boolean supportsChestStorage() {
        return false;
    }

    default boolean isVanillaChested() {
        return false;
    }

    default void setVanillaChested(boolean chested) {
    }

    default void clearEffects() {
    }

    default void setInvulnerableTicks(int ticks) {
    }

    default DataTag saveNbt() {
        return new DataTag();
    }

    float width();

    float height();

    float health();

    float maxHealth();

    void setHealth(float health);

    void heal(float amount);

    int airSupply();

    int maxAirSupply();

    void setAirSupply(int air);

    boolean isPersistenceRequired();

    void setPersistenceRequired(boolean required);

    boolean isSilent();

    void setSilent(boolean silent);

    boolean isInvulnerable();

    void setInvulnerable(boolean invulnerable);

    void setRemainingFireTicks(int ticks);

    default void clearFire() {
        setRemainingFireTicks(0);
    }

    ResourceId dimensionId();

    WorldAccess world();

    Vec3 position();

    Vec3 eyePosition();

    Vec3 lookVector();

    void teleportTo(Vec3 pos);

    void teleportTo(ResourceId dimensionId, Vec3 pos, float yaw, float pitch);

    Vec3 deltaMovement();

    void setDeltaMovement(Vec3 velocity);

    float yaw();

    float pitch();

    void setRotation(float yaw, float pitch);

    boolean isInWater();

    boolean isInLava();

    boolean onGround();

    boolean isSleeping();

    boolean hasNoGravity();

    void setNoGravity(boolean noGravity);

    ItemStackData getEquipment(EquipmentSlot slot);

    void setEquipment(EquipmentSlot slot, ItemStackData stack);

    void dropItemOnGround(ItemStackData stack);

    EntityAccess getTarget();

    void setTarget(EntityAccess target);

    void clearTarget();

    EntityAccess getLastHurtBy();

    void resetTemporaryCombatState();

    EntityAccess getVehicle();

    List<EntityAccess> getPassengers();

    boolean startRiding(EntityAccess vehicle);

    void stopRiding();

    boolean hurt(DamageSpec damage, EntityAccess attacker);

    void discard();

    void kill();

    void addEffect(StatusEffectSpec effect);

    void removeEffect(ResourceId effectId);

    void spawnParticles(ResourceId particleId, int count, double spreadX, double spreadY, double spreadZ, double speed);

    void playSound(ResourceId soundId, float volume, float pitch);

    default void playAmbientSound() {
    }

    ResourceId getSpawnEggItem();

    DataTag getCustomData(String namespace);

    void setCustomData(String namespace, DataTag data);

    boolean hasCustomData(String namespace);

    void removeCustomData(String namespace);

    void setAllianceSpec(EntityAllianceSpec spec);

    EntityAllianceSpec getAllianceSpec();

    void setAiProfile(MobAiProfile profile);

    MobAiProfile getAiProfile();

    void setMountProfile(MountControlProfile profile);

    MountControlProfile getMountProfile();

    void setVisualProfile(EntityVisualProfile profile);

    EntityVisualProfile getVisualProfile();

    void notifyAiStateChanged();

    PlayerAccess asPlayer();

    EntitySnapshot toSnapshot();
}
