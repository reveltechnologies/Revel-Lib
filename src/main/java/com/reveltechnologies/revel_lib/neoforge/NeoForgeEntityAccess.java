package com.reveltechnologies.revel_lib.neoforge;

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
import com.reveltechnologies.revel_lib.api.world.DamageSpec;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import com.reveltechnologies.revel_lib.api.world.WorldAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class NeoForgeEntityAccess implements EntityAccess {
    private final Entity entity;

    public NeoForgeEntityAccess(Entity entity) {
        this.entity = entity;
    }

    public Entity entity() {
        return entity;
    }

    @Override
    public UUID uuid() {
        return entity.getUUID();
    }

    @Override
    public int networkId() {
        return entity.getId();
    }

    @Override
    public ResourceId typeId() {
        return NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    @Override
    public String typeTranslationKey() {
        return entity.getType().getDescriptionId();
    }

    @Override
    public String displayName() {
        return entity.getDisplayName().getString();
    }

    @Override
    public String customName() {
        return entity.hasCustomName() && entity.getCustomName() != null ? entity.getCustomName().getString() : "";
    }

    @Override
    public boolean hasCustomName() {
        return entity.hasCustomName();
    }

    @Override
    public boolean isAlive() {
        return entity.isAlive();
    }

    @Override
    public boolean isRemoved() {
        return entity.isRemoved();
    }

    @Override
    public boolean isPlayer() {
        return entity instanceof Player;
    }

    @Override
    public boolean isLiving() {
        return entity instanceof LivingEntity;
    }

    @Override
    public boolean isMob() {
        return entity instanceof Mob;
    }

    @Override
    public boolean isHostile() {
        return entity instanceof Enemy;
    }

    @Override
    public boolean isAnimal() {
        return entity instanceof Animal;
    }

    @Override
    public boolean isFlyingCapable() {
        return RevelEntityManager.isFlyingCapable(entity);
    }

    @Override
    public boolean isAquaticCapable() {
        return RevelEntityManager.isAquaticCapable(entity);
    }

    @Override
    public boolean isInEntityTag(ResourceId tagId) {
        if (tagId == null) {
            return false;
        }
        TagKey<EntityType<?>> key = TagKey.create(Registries.ENTITY_TYPE, NeoForgeTypeConverters.toResourceLocation(tagId));
        return entity.getType().is(key);
    }

    @Override
    public boolean isVanillaTamable() {
        return entity instanceof TamableAnimal || entity instanceof AbstractHorse || entity instanceof OwnableEntity;
    }

    @Override
    public boolean isVanillaTamed() {
        if (entity instanceof TamableAnimal tamable) {
            return tamable.isTame();
        }
        if (entity instanceof AbstractHorse horse) {
            return horse.isTamed();
        }
        if (entity instanceof OwnableEntity ownable) {
            return ownable.getOwnerUUID() != null;
        }
        return false;
    }

    @Override
    public boolean setVanillaTamed(UUID ownerUuid) {
        if (ownerUuid == null) {
            return false;
        }
        if (entity instanceof TamableAnimal tamable) {
            tamable.setTame(true, true);
            tamable.setOwnerUUID(ownerUuid);
            return true;
        }
        if (entity instanceof AbstractHorse horse) {
            horse.setTamed(true);
            horse.setOwnerUUID(ownerUuid);
            return true;
        }
        return false;
    }

    @Override
    public UUID getExternalOwnerUuid() {
        return RevelEntityManager.getExternalOwnerUuid(entity);
    }

    @Override
    public boolean isSaddleableVanilla() {
        return entity instanceof Saddleable s && s.isSaddleable();
    }

    @Override
    public boolean isVanillaSaddled() {
        return entity instanceof Saddleable s && s.isSaddled();
    }

    @Override
    public void setVanillaSaddled(boolean saddled) {
        if (entity instanceof AbstractHorse horse) {
            horse.getSlot(400).set(saddled ? new ItemStack(Items.SADDLE) : ItemStack.EMPTY);
        } else if (entity instanceof Saddleable saddleable && saddled) {
            saddleable.equipSaddle(new ItemStack(Items.SADDLE), null);
        }
    }

    @Override
    public boolean hasVanillaInventory() {
        return entity instanceof AbstractHorse || entity instanceof Mob;
    }

    @Override
    public boolean isHumanoidArmorUser() {
        return entity instanceof Zombie
                || entity instanceof AbstractSkeleton
                || entity instanceof AbstractPiglin
                || entity instanceof AbstractIllager
                || entity instanceof AbstractVillager
                || entity instanceof Witch
                || entity instanceof ArmorStand
                || entity instanceof Breeze;
    }

    @Override
    public boolean supportsBodyArmor() {
        return entity instanceof LivingEntity le && le.canUseSlot(net.minecraft.world.entity.EquipmentSlot.BODY);
    }

    @Override
    public boolean supportsHands() {
        return isHumanoidArmorUser()
                || entity instanceof Fox
                || entity instanceof Allay
                || entity instanceof Vex
                || entity instanceof EnderMan
                || entity instanceof Panda
                || entity instanceof Dolphin;
    }

    @Override
    public boolean supportsChestStorage() {
        return entity instanceof AbstractChestedHorse;
    }

    @Override
    public boolean isVanillaChested() {
        return entity instanceof AbstractChestedHorse chested && chested.hasChest();
    }

    @Override
    public void setVanillaChested(boolean chested) {
        if (entity instanceof AbstractChestedHorse horse) {
            horse.setChest(chested);
            try {
                var m = AbstractHorse.class.getDeclaredMethod("createInventory");
                m.setAccessible(true);
                m.invoke(horse);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public float width() {
        return entity.getBbWidth();
    }

    @Override
    public float height() {
        return entity.getBbHeight();
    }

    @Override
    public float health() {
        return entity instanceof LivingEntity le ? le.getHealth() : 0f;
    }

    @Override
    public float maxHealth() {
        return entity instanceof LivingEntity le ? le.getMaxHealth() : 0f;
    }

    @Override
    public void setHealth(float health) {
        if (entity instanceof LivingEntity le) {
            le.setHealth(health);
        }
    }

    @Override
    public void heal(float amount) {
        if (entity instanceof LivingEntity le) {
            le.heal(amount);
        }
    }

    @Override
    public int airSupply() {
        return entity.getAirSupply();
    }

    @Override
    public int maxAirSupply() {
        return entity.getMaxAirSupply();
    }

    @Override
    public void setAirSupply(int air) {
        entity.setAirSupply(air);
    }

    @Override
    public boolean isPersistenceRequired() {
        return entity instanceof Mob mob && mob.isPersistenceRequired();
    }

    @Override
    public void setPersistenceRequired(boolean required) {
        if (entity instanceof Mob mob && required) {
            mob.setPersistenceRequired();
        }
    }

    @Override
    public boolean isSilent() {
        return entity.isSilent();
    }

    @Override
    public void setSilent(boolean silent) {
        entity.setSilent(silent);
    }

    @Override
    public boolean isInvulnerable() {
        return entity.isInvulnerable();
    }

    @Override
    public void setInvulnerable(boolean invulnerable) {
        entity.setInvulnerable(invulnerable);
    }

    @Override
    public void setInvulnerableTicks(int ticks) {
        entity.invulnerableTime = Math.max(0, ticks);
    }

    @Override
    public void setRemainingFireTicks(int ticks) {
        entity.setRemainingFireTicks(ticks);
    }

    @Override
    public void clearEffects() {
        if (entity instanceof LivingEntity le) {
            le.removeAllEffects();
        }
    }

    @Override
    public DataTag saveNbt() {
        DataTag out = new DataTag();
        CompoundTag tag = new CompoundTag();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (id != null) {
            tag.putString("id", id.toString());
        }
        entity.saveWithoutId(tag);
        out.putString("revel_raw_snbt", tag.toString());
        out.putResourceId("type", typeId());
        return out;
    }

    @Override
    public ResourceId dimensionId() {
        return NeoForgeTypeConverters.fromResourceLocation(entity.level().dimension().location());
    }

    @Override
    public WorldAccess world() {
        return new NeoForgeWorldAccess(entity.level());
    }

    @Override
    public Vec3 position() {
        return NeoForgeTypeConverters.fromVec3(entity.position());
    }

    @Override
    public Vec3 eyePosition() {
        return NeoForgeTypeConverters.fromVec3(entity.getEyePosition());
    }

    @Override
    public Vec3 lookVector() {
        return NeoForgeTypeConverters.fromVec3(entity.getLookAngle());
    }

    @Override
    public void teleportTo(Vec3 pos) {
        entity.teleportTo(pos.x(), pos.y(), pos.z());
        entity.fallDistance = 0f;
    }

    @Override
    public void teleportTo(ResourceId dimensionId, Vec3 pos, float yaw, float pitch) {
        if (entity.level() instanceof ServerLevel currentLevel) {
            MinecraftServer server = currentLevel.getServer();
            ResourceKey<Level> targetKey = ResourceKey.create(Registries.DIMENSION, NeoForgeTypeConverters.toResourceLocation(dimensionId));
            ServerLevel targetLevel = server.getLevel(targetKey);
            if (targetLevel != null) {
                if (targetLevel == currentLevel) {
                    entity.teleportTo(pos.x(), pos.y(), pos.z());
                    entity.setYRot(yaw);
                    entity.setXRot(pitch);
                } else {
                    entity.teleportTo(targetLevel, pos.x(), pos.y(), pos.z(), Set.of(), yaw, pitch);
                }
                entity.fallDistance = 0f;
                return;
            }
        }
        teleportTo(pos);
    }

    @Override
    public Vec3 deltaMovement() {
        return NeoForgeTypeConverters.fromVec3(entity.getDeltaMovement());
    }

    @Override
    public void setDeltaMovement(Vec3 velocity) {
        entity.setDeltaMovement(NeoForgeTypeConverters.toVec3(velocity));
        entity.hasImpulse = true;
    }

    @Override
    public float yaw() {
        return entity.getYRot();
    }

    @Override
    public float pitch() {
        return entity.getXRot();
    }

    @Override
    public void setRotation(float yaw, float pitch) {
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        if (entity instanceof LivingEntity le) {
            le.setYBodyRot(yaw);
            le.setYHeadRot(yaw);
        }
    }

    @Override
    public boolean isInWater() {
        return entity.isInWater();
    }

    @Override
    public boolean isInLava() {
        return entity.isInLava();
    }

    @Override
    public boolean onGround() {
        return entity.onGround();
    }

    @Override
    public boolean isSleeping() {
        return entity instanceof LivingEntity le && le.isSleeping();
    }

    @Override
    public boolean hasNoGravity() {
        return entity.isNoGravity();
    }

    @Override
    public void setNoGravity(boolean noGravity) {
        entity.setNoGravity(noGravity);
    }

    @Override
    public ItemStackData getEquipment(EquipmentSlot slot) {
        if (!(entity instanceof LivingEntity le)) {
            return ItemStackData.EMPTY;
        }
        net.minecraft.world.entity.EquipmentSlot mcSlot = toMcSlot(slot);
        return NeoForgeTypeConverters.fromItemStack(le.getItemBySlot(mcSlot));
    }

    @Override
    public void setEquipment(EquipmentSlot slot, ItemStackData stack) {
        if (entity instanceof LivingEntity le) {
            le.setItemSlot(toMcSlot(slot), NeoForgeTypeConverters.toItemStack(stack));
            if (le instanceof Mob mob) {
                mob.setDropChance(toMcSlot(slot), 1.0f);
            }
        }
    }

    @Override
    public void dropItemOnGround(ItemStackData stack) {
        ItemStack mc = NeoForgeTypeConverters.toItemStack(stack);
        if (!mc.isEmpty() && !entity.level().isClientSide) {
            entity.spawnAtLocation(mc);
        }
    }

    @Override
    public EntityAccess getTarget() {
        if (entity instanceof Mob mob && mob.getTarget() != null) {
            return new NeoForgeEntityAccess(mob.getTarget());
        }
        return null;
    }

    @Override
    public void setTarget(EntityAccess target) {
        if (entity instanceof Mob mob) {
            LivingEntity livingTarget = target instanceof NeoForgeEntityAccess ea && ea.entity() instanceof LivingEntity le ? le : null;
            mob.setTarget(livingTarget);
        }
    }

    @Override
    public void clearTarget() {
        if (entity instanceof Mob mob) {
            mob.setTarget(null);
            mob.setAggressive(false);
            mob.getNavigation().stop();
        }
        if (entity instanceof LivingEntity le) {
            le.setLastHurtByMob(null);
            le.setLastHurtMob(null);
            le.stopUsingItem();
            var brain = le.getBrain();
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.eraseMemory(MemoryModuleType.ANGRY_AT);
            brain.eraseMemory(MemoryModuleType.UNIVERSAL_ANGER);
        }
        if (entity instanceof NeutralMob neutral) {
            neutral.stopBeingAngry();
        }
        if (entity instanceof WitherBoss wither) {
            wither.setAlternativeTarget(0, 0);
            wither.setAlternativeTarget(1, 0);
            wither.setAlternativeTarget(2, 0);
        }
    }

    @Override
    public EntityAccess getLastHurtBy() {
        if (entity instanceof LivingEntity le && le.getLastHurtByMob() != null) {
            return new NeoForgeEntityAccess(le.getLastHurtByMob());
        }
        return null;
    }

    @Override
    public void resetTemporaryCombatState() {
        clearTarget();
        if (entity instanceof NeutralMob neutral) {
            neutral.stopBeingAngry();
        }
        if (entity instanceof Bee bee) {
            bee.setRemainingPersistentAngerTime(0);
            // Reset hasStung cleanly via reflection fallback or entity flag 4 on Bee if needed;
            // using save/load or reflection once handles all versions cleanly
            resetBeeStungFlag(bee);
        }
        if (entity instanceof Creeper creeper) {
            creeper.setSwellDir(-1);
        }
    }

    private static void resetBeeStungFlag(Bee bee) {
        try {
            var method = Bee.class.getDeclaredMethod("setHasStung", boolean.class);
            method.setAccessible(true);
            method.invoke(bee, false);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public EntityAccess getVehicle() {
        return entity.getVehicle() != null ? new NeoForgeEntityAccess(entity.getVehicle()) : null;
    }

    @Override
    public List<EntityAccess> getPassengers() {
        List<EntityAccess> out = new ArrayList<>();
        for (Entity passenger : entity.getPassengers()) {
            out.add(new NeoForgeEntityAccess(passenger));
        }
        return out;
    }

    @Override
    public boolean startRiding(EntityAccess vehicle) {
        if (vehicle instanceof NeoForgeEntityAccess ea) {
            return entity.startRiding(ea.entity(), true);
        }
        return false;
    }

    @Override
    public void stopRiding() {
        entity.stopRiding();
    }

    @Override
    public boolean hurt(DamageSpec damage, EntityAccess attacker) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return false;
        }
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, NeoForgeTypeConverters.toResourceLocation(damage.damageType()));
        var holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key).orElse(null);
        Entity src = attacker instanceof NeoForgeEntityAccess ea ? ea.entity() : null;
        DamageSource ds = holder != null ? new DamageSource(holder, src, src) : level.damageSources().generic();
        return entity.hurt(ds, damage.amount());
    }

    @Override
    public void discard() {
        entity.discard();
    }

    @Override
    public void kill() {
        entity.kill();
    }

    @Override
    public void addEffect(StatusEffectSpec effect) {
        if (!(entity instanceof LivingEntity le)) {
            return;
        }
        MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT.get(NeoForgeTypeConverters.toResourceLocation(effect.effectId()));
        if (mobEffect != null) {
            le.addEffect(new MobEffectInstance(
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect),
                    effect.durationTicks(),
                    effect.amplifier(),
                    false,
                    effect.showParticles(),
                    effect.showIcon()
            ));
        }
    }

    @Override
    public void removeEffect(ResourceId effectId) {
        if (!(entity instanceof LivingEntity le)) {
            return;
        }
        MobEffect mobEffect = BuiltInRegistries.MOB_EFFECT.get(NeoForgeTypeConverters.toResourceLocation(effectId));
        if (mobEffect != null) {
            le.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect));
        }
    }

    @Override
    public void spawnParticles(ResourceId particleId, int count, double spreadX, double spreadY, double spreadZ, double speed) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        ParticleType<?> pt = BuiltInRegistries.PARTICLE_TYPE.get(NeoForgeTypeConverters.toResourceLocation(particleId));
        if (pt instanceof ParticleOptions opts) {
            level.sendParticles(opts, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(), count, spreadX, spreadY, spreadZ, speed);
        }
    }

    @Override
    public void playSound(ResourceId soundId, float volume, float pitch) {
        SoundEvent se = BuiltInRegistries.SOUND_EVENT.get(NeoForgeTypeConverters.toResourceLocation(soundId));
        if (se != null) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), se, SoundSource.NEUTRAL, volume, pitch);
        }
    }

    @Override
    public void playAmbientSound() {
        if (entity instanceof Mob mob) {
            mob.playAmbientSound();
        }
    }

    @Override
    public ResourceId getSpawnEggItem() {
        SpawnEggItem egg = SpawnEggItem.byId(entity.getType());
        return egg != null ? NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ITEM.getKey(egg)) : null;
    }

    @Override
    public DataTag getCustomData(String namespace) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        if (state == null || !state.customDataRoot.contains(namespace, Tag.TAG_COMPOUND)) {
            return new DataTag();
        }
        return NeoForgeTypeConverters.fromCompoundTag(state.customDataRoot.getCompound(namespace));
    }

    @Override
    public void setCustomData(String namespace, DataTag data) {
        RevelEntityManager.EntityState state = RevelEntityManager.getOrCreateState(entity);
        if (data == null || data.isEmpty()) {
            state.customDataRoot.remove(namespace);
        } else {
            state.customDataRoot.put(namespace, NeoForgeTypeConverters.toCompoundTag(data));
        }
        RevelEntityManager.saveState(entity, state);
    }

    @Override
    public boolean hasCustomData(String namespace) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        return state != null && state.customDataRoot.contains(namespace, Tag.TAG_COMPOUND);
    }

    @Override
    public void removeCustomData(String namespace) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        if (state != null) {
            state.customDataRoot.remove(namespace);
            RevelEntityManager.saveState(entity, state);
        }
    }

    @Override
    public void setAllianceSpec(EntityAllianceSpec spec) {
        RevelEntityManager.EntityState state = RevelEntityManager.getOrCreateState(entity);
        state.allianceSpec = spec == null ? EntityAllianceSpec.INACTIVE : spec;
        RevelEntityManager.saveState(entity, state);
    }

    @Override
    public EntityAllianceSpec getAllianceSpec() {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        return state != null ? state.allianceSpec : EntityAllianceSpec.INACTIVE;
    }

    @Override
    public void setAiProfile(MobAiProfile profile) {
        RevelEntityManager.EntityState state = RevelEntityManager.getOrCreateState(entity);
        state.aiProfile = profile == null ? MobAiProfile.INACTIVE : profile;
        RevelEntityManager.saveState(entity, state);
        if (state.aiProfile.active() && entity instanceof Mob mob && !state.aiGoalsAttached) {
            RevelMobAiController.attachGoals(mob, state);
        }
        if (state.aiProfile.active()) {
            RevelEntityManager.applySittingPoseState(entity, state.aiProfile.sitting());
        }
        RevelEntityManager.syncVisualToTracking(entity);
    }

    @Override
    public MobAiProfile getAiProfile() {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        return state != null ? state.aiProfile : MobAiProfile.INACTIVE;
    }

    @Override
    public void setMountProfile(MountControlProfile profile) {
        RevelEntityManager.EntityState state = RevelEntityManager.getOrCreateState(entity);
        state.mountProfile = profile == null ? MountControlProfile.DISABLED : profile;
        RevelEntityManager.saveState(entity, state);
    }

    @Override
    public MountControlProfile getMountProfile() {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        return state != null ? state.mountProfile : MountControlProfile.DISABLED;
    }

    @Override
    public void setVisualProfile(EntityVisualProfile profile) {
        RevelEntityManager.EntityState state = RevelEntityManager.getOrCreateState(entity);
        state.visualProfile = profile == null ? EntityVisualProfile.NONE : profile;
        RevelEntityManager.saveState(entity, state);
        if (state.visualProfile.active() && state.visualProfile.hideBossBar()) {
            RevelEntityManager.applyBossBarSuppression(entity);
        }
        RevelEntityManager.syncVisualToTracking(entity);
    }

    @Override
    public EntityVisualProfile getVisualProfile() {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        return state != null ? state.visualProfile : EntityVisualProfile.NONE;
    }

    @Override
    public void notifyAiStateChanged() {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
        if (state != null && state.aiProfile.active() && entity instanceof Mob mob) {
            if (!state.aiGoalsAttached) {
                RevelMobAiController.attachGoals(mob, state);
            }
            if (state.aiProfile.sitting() || state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE) {
                clearTarget();
            }
        }
    }

    @Override
    public PlayerAccess asPlayer() {
        return entity instanceof Player p ? new NeoForgePlayerAccess(p) : null;
    }

    @Override
    public EntitySnapshot toSnapshot() {
        return NeoForgeEventBus.toSnapshot(entity);
    }

    private static net.minecraft.world.entity.EquipmentSlot toMcSlot(EquipmentSlot slot) {
        if ("BODY".equals(slot.name())) {
            return net.minecraft.world.entity.EquipmentSlot.BODY;
        }
        return NeoForgeTypeConverters.toEquipmentSlot(slot);
    }
}
