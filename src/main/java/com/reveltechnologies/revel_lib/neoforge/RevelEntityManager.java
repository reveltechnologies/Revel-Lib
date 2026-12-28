package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.entity.EntityAllianceSpec;
import com.reveltechnologies.revel_lib.api.entity.EntityTypeSummary;
import com.reveltechnologies.revel_lib.api.entity.EntityVisualProfile;
import com.reveltechnologies.revel_lib.api.entity.MobAiProfile;
import com.reveltechnologies.revel_lib.api.entity.MountControlProfile;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.network.PacketDistributor;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class RevelEntityManager {
    public static final String ROOT_NBT_KEY = "revel_lib";
    public static final ResourceId ENTITY_VISUAL_SYNC_PACKET = ResourceId.of("revel_lib", "entity_visual_sync");

    private static final ConcurrentHashMap<Integer, ClientVisualState> CLIENT_VISUAL_CACHE = new ConcurrentHashMap<>();

    private static final Function<Entity, UUID> NO_EXTERNAL_OWNER = e -> null;
    private static final ClassValue<Function<Entity, UUID>> EXTERNAL_OWNER_LOOKUP = new ClassValue<>() {
        @Override
        protected Function<Entity, UUID> computeValue(Class<?> type) {
            return resolveExternalOwnerExtractor(type);
        }
    };

    private RevelEntityManager() {
    }

    public record ClientVisualState(EntityVisualProfile visualProfile, boolean sitting) {
    }

    public static final class EntityState {
        public EntityAllianceSpec allianceSpec = EntityAllianceSpec.INACTIVE;
        public MobAiProfile aiProfile = MobAiProfile.INACTIVE;
        public MountControlProfile mountProfile = MountControlProfile.DISABLED;
        public EntityVisualProfile visualProfile = EntityVisualProfile.NONE;
        public CompoundTag customDataRoot = new CompoundTag();
        public boolean aiGoalsAttached = false;
        public boolean suppressedWitherBar = false;
        public float savedStepUp = -1.0f;
        public boolean stepUpOverridden = false;
        public boolean savedNoGravity = false;
        public boolean noGravityOverridden = false;
        public int pathThrottleTicks = 0;
        public int pathFailBackoffTicks = 0;
    }

    public static void registerPackets() {
        NetworkService.INSTANCE.registerPacket(ENTITY_VISUAL_SYNC_PACKET, (payload, isClientbound) -> {
            if (!isClientbound) {
                return;
            }
            int entityId = payload.getInt("id", -1);
            if (entityId < 0) {
                return;
            }
            if (!payload.getBoolean("active", false)) {
                CLIENT_VISUAL_CACHE.remove(entityId);
                return;
            }
            EntityVisualProfile visual = decodeVisualProfile(NeoForgeTypeConverters.toCompoundTag(payload.getTag("visual")));
            boolean sitting = payload.getBoolean("sitting", false);
            CLIENT_VISUAL_CACHE.put(entityId, new ClientVisualState(visual, sitting));
        });
    }

    public static ClientVisualState getClientVisualState(int entityId) {
        return CLIENT_VISUAL_CACHE.get(entityId);
    }

    public static void clearClientCache() {
        CLIENT_VISUAL_CACHE.clear();
    }

    public static EntityState getStateIfPresent(Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof RevelEntityStateHolder holder && holder.revel$isStateChecked()) {
            return holder.revel$getState();
        }
        if (entity.level().isClientSide) {
            return null;
        }
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(ROOT_NBT_KEY, Tag.TAG_COMPOUND)) {
            if (entity instanceof RevelEntityStateHolder holder) {
                holder.revel$setState(null);
                holder.revel$setStateChecked(true);
            }
            return null;
        }
        EntityState loaded = loadFromCompound(persistent.getCompound(ROOT_NBT_KEY));
        if (entity instanceof RevelEntityStateHolder holder) {
            holder.revel$setState(loaded);
            holder.revel$setStateChecked(true);
        }
        return loaded;
    }

    public static EntityState getOrCreateState(Entity entity) {
        EntityState existing = getStateIfPresent(entity);
        if (existing != null) {
            return existing;
        }
        EntityState created = new EntityState();
        if (entity instanceof RevelEntityStateHolder holder) {
            holder.revel$setState(created);
            holder.revel$setStateChecked(true);
        }
        return created;
    }

    public static void saveState(Entity entity, EntityState state) {
        if (entity == null || state == null || entity.level().isClientSide) {
            return;
        }
        if (entity instanceof RevelEntityStateHolder holder) {
            holder.revel$setState(state);
            holder.revel$setStateChecked(true);
        }
        CompoundTag root = new CompoundTag();
        if (state.allianceSpec.active()) {
            root.put("alliance", encodeAlliance(state.allianceSpec));
        }
        if (state.aiProfile.active()) {
            root.put("ai", encodeAiProfile(state.aiProfile));
        }
        if (state.mountProfile.enabled()) {
            root.put("mount", encodeMountProfile(state.mountProfile));
        }
        if (state.visualProfile.active()) {
            root.put("visual", encodeVisualProfile(state.visualProfile));
        }
        if (!state.customDataRoot.isEmpty()) {
            root.put("custom_data", state.customDataRoot.copy());
        }
        if (root.isEmpty()) {
            entity.getPersistentData().remove(ROOT_NBT_KEY);
        } else {
            entity.getPersistentData().put(ROOT_NBT_KEY, root);
        }
    }

    public static void syncVisualToTracking(Entity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) {
            return;
        }
        EntityState state = getStateIfPresent(entity);
        DataTag payload = buildSyncPayload(entity.getId(), state);
        PacketDistributor.sendToPlayersTrackingEntity(entity, new NeoForgeNetworkService.RevelPayload(ENTITY_VISUAL_SYNC_PACKET, payload));
    }

    public static void syncVisualToPlayer(Entity entity, ServerPlayer player) {
        if (entity == null || player == null) {
            return;
        }
        EntityState state = getStateIfPresent(entity);
        if (state == null || (!state.visualProfile.active() && !state.aiProfile.active())) {
            return;
        }
        DataTag payload = buildSyncPayload(entity.getId(), state);
        PacketDistributor.sendToPlayer(player, new NeoForgeNetworkService.RevelPayload(ENTITY_VISUAL_SYNC_PACKET, payload));
    }

    private static DataTag buildSyncPayload(int entityId, EntityState state) {
        DataTag payload = new DataTag();
        payload.putInt("id", entityId);
        if (state == null || (!state.visualProfile.active() && !state.aiProfile.sitting())) {
            payload.putBoolean("active", false);
            return payload;
        }
        payload.putBoolean("active", true);
        payload.putTag("visual", NeoForgeTypeConverters.fromCompoundTag(encodeVisualProfile(state.visualProfile)));
        payload.putBoolean("sitting", state.aiProfile.active() && state.aiProfile.sitting());
        return payload;
    }

    public static void onEntityJoinServer(Entity entity) {
        if (entity == null || entity.level().isClientSide) {
            return;
        }
        EntityState state = getStateIfPresent(entity);
        if (state == null) {
            return;
        }
        if (state.aiProfile.active() && entity instanceof Mob mob && !state.aiGoalsAttached) {
            RevelMobAiController.attachGoals(mob, state);
        }
        if (state.aiProfile.active()) {
            applySittingPoseState(entity, state.aiProfile.sitting());
        }
        if (state.visualProfile.active() && state.visualProfile.hideBossBar()) {
            applyBossBarSuppression(entity);
        }
    }

    public static void applySittingPoseState(Entity entity, boolean sitting) {
        if (entity == null || entity.level().isClientSide) {
            return;
        }
        if (entity instanceof TamableAnimal tamable) {
            tamable.setOrderedToSit(sitting);
            tamable.setInSittingPose(sitting);
        }
        if (entity instanceof Fox fox) {
            fox.setSitting(sitting);
        }
        if (entity instanceof Panda panda) {
            panda.sit(sitting);
        }
        if (entity instanceof Camel camel) {
            if (sitting && !camel.isCamelSitting()) {
                camel.sitDown();
            } else if (!sitting && camel.isCamelSitting()) {
                camel.standUp();
            }
        }
    }

    public static void applyBossBarSuppression(Entity entity) {
        if (entity instanceof WitherBoss wither) {
            ServerBossEvent bossEvent = ((RevelBossBarAccessor) (Object) wither).revel$getBossEvent();
            if (bossEvent != null) {
                bossEvent.setVisible(false);
                bossEvent.removeAllPlayers();
            }
        } else if (entity instanceof EnderDragon dragon) {
            dragon.setDragonFight(null);
        }
    }

    public static UUID getManagedOwnerUuid(Entity entity) {
        EntityState state = getStateIfPresent(entity);
        if (state != null && state.allianceSpec.active()) {
            return state.allianceSpec.ownerUuid();
        }
        return null;
    }

    public static UUID getExternalOwnerUuid(Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof OwnableEntity ownable) {
            return ownable.getOwnerUUID();
        }
        if (entity instanceof AbstractHorse horse) {
            return horse.getOwnerUUID();
        }
        return EXTERNAL_OWNER_LOOKUP.get(entity.getClass()).apply(entity);
    }

    private static Entity resolveRootEntity(Entity entity) {
        Entity cur = entity;
        for (int i = 0; i < 3 && cur != null; i++) {
            Entity next = null;
            if (cur instanceof Projectile proj) {
                next = proj.getOwner();
            } else if (cur instanceof Vex vex) {
                next = vex.getOwner();
            } else if (cur instanceof EvokerFangs fangs) {
                next = fangs.getOwner();
            } else if (cur instanceof AreaEffectCloud cloud) {
                next = cloud.getOwner();
            }
            if (next == null || next == cur) {
                break;
            }
            cur = next;
        }
        return cur;
    }

    public static boolean areEntitiesAllied(Entity first, Entity second) {
        if (first == null || second == null) {
            return false;
        }
        Entity rootFirst = resolveRootEntity(first);
        Entity rootSecond = resolveRootEntity(second);
        if (first == second || rootFirst == rootSecond || first.hasPassenger(second) || second.hasPassenger(first)) {
            return true;
        }
        EntityState firstState = getStateIfPresent(rootFirst);
        EntityState secondState = getStateIfPresent(rootSecond);
        if (firstState != null && firstState.allianceSpec.active() && firstState.allianceSpec.protectOwner()) {
            if (rootSecond instanceof Player player && firstState.allianceSpec.isAlliedPlayer(player.getUUID())) {
                return true;
            }
        }
        if (secondState != null && secondState.allianceSpec.active() && secondState.allianceSpec.protectOwner()) {
            if (rootFirst instanceof Player player && secondState.allianceSpec.isAlliedPlayer(player.getUUID())) {
                return true;
            }
        }
        if (firstState != null && secondState != null
                && firstState.allianceSpec.active() && secondState.allianceSpec.active()
                && firstState.allianceSpec.ownerUuid() != null
                && firstState.allianceSpec.ownerUuid().equals(secondState.allianceSpec.ownerUuid())
                && (firstState.allianceSpec.protectAlliesFromFriendlyFire() || secondState.allianceSpec.protectAlliesFromFriendlyFire())) {
            return true;
        }
        return false;
    }

    public static boolean isFlyingCapable(Entity entity) {
        return entity instanceof FlyingAnimal
                || entity instanceof FlyingMob
                || entity instanceof Bat
                || entity instanceof Phantom
                || entity instanceof Ghast
                || entity instanceof Allay
                || entity instanceof Vex
                || entity instanceof Bee
                || entity instanceof Parrot
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss
                || entity instanceof Blaze
                || entity instanceof Breeze
                || (entity instanceof Mob mob && (
                        mob.getNavigation() instanceof FlyingPathNavigation
                        || mob.getMoveControl() instanceof FlyingMoveControl
                        || mob.getAttribute(Attributes.FLYING_SPEED) != null));
    }

    public static boolean isAquaticCapable(Entity entity) {
        return entity instanceof WaterAnimal
                || entity instanceof Axolotl
                || entity instanceof Turtle
                || entity instanceof Guardian
                || entity instanceof Drowned
                || entity instanceof Frog
                || (entity instanceof Mob mob && mob.getNavigation() instanceof WaterBoundPathNavigation);
    }

    public static List<EntityTypeSummary> listEntityTypes() {
        List<EntityTypeSummary> list = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (id == null) {
                continue;
            }
            SpawnEggItem egg = SpawnEggItem.byId(type);
            ResourceId eggId = egg != null ? NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ITEM.getKey(egg)) : null;
            double maxHealth = 20.0;
            if (type.getCategory() != MobCategory.MISC && DefaultAttributes.hasSupplier((EntityType<? extends LivingEntity>) type)) {
                AttributeSupplier supplier = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
                if (supplier.hasAttribute(Attributes.MAX_HEALTH)) {
                    maxHealth = supplier.getBaseValue(Attributes.MAX_HEALTH);
                }
            }
            boolean hostile = type.getCategory() == MobCategory.MONSTER;
            boolean aquatic = type.getCategory() == MobCategory.WATER_CREATURE
                    || type.getCategory() == MobCategory.UNDERGROUND_WATER_CREATURE
                    || type.getCategory() == MobCategory.WATER_AMBIENT
                    || type.getCategory() == MobCategory.AXOLOTLS;
            list.add(new EntityTypeSummary(
                    NeoForgeTypeConverters.fromResourceLocation(id),
                    type.getDescriptionId(),
                    eggId,
                    maxHealth,
                    hostile,
                    false,
                    aquatic,
                    type.canSummon()
            ));
        }
        return list;
    }

    public static boolean isEntityInTag(ResourceId entityTypeId, ResourceId tagId) {
        if (entityTypeId == null || tagId == null) {
            return false;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(NeoForgeTypeConverters.toResourceLocation(entityTypeId));
        if (type == null) {
            return false;
        }
        TagKey<EntityType<?>> key = TagKey.create(Registries.ENTITY_TYPE, NeoForgeTypeConverters.toResourceLocation(tagId));
        return type.is(key);
    }

    public static EntityAccess wrap(Entity entity) {
        return entity == null ? null : new NeoForgeEntityAccess(entity);
    }

    private static Function<Entity, UUID> resolveExternalOwnerExtractor(Class<?> type) {
        if (OwnableEntity.class.isAssignableFrom(type) || AbstractHorse.class.isAssignableFrom(type)) {
            return NO_EXTERNAL_OWNER;
        }
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        String[] uuidMethods = {"getOwnerUUID", "getOwnerId", "getOwnerUniqueId", "getTamerUUID"};
        for (String name : uuidMethods) {
            try {
                var m = type.getMethod(name);
                if (m.getReturnType() == UUID.class) {
                    MethodHandle mh = lookup.unreflect(m);
                    return entity -> {
                        try {
                            return (UUID) mh.invoke(entity);
                        } catch (Throwable ignored) {
                            return null;
                        }
                    };
                }
            } catch (NoSuchMethodException | IllegalAccessException ignored) {
            }
        }
        String[] entityMethods = {"getOwner", "getTamer"};
        for (String name : entityMethods) {
            try {
                var m = type.getMethod(name);
                if (Entity.class.isAssignableFrom(m.getReturnType())) {
                    MethodHandle mh = lookup.unreflect(m);
                    return entity -> {
                        try {
                            Object res = mh.invoke(entity);
                            return res instanceof Entity owner ? owner.getUUID() : null;
                        } catch (Throwable ignored) {
                            return null;
                        }
                    };
                }
            } catch (NoSuchMethodException | IllegalAccessException ignored) {
            }
        }
        return NO_EXTERNAL_OWNER;
    }

    private static EntityState loadFromCompound(CompoundTag root) {
        EntityState state = new EntityState();
        if (root.contains("alliance", Tag.TAG_COMPOUND)) {
            state.allianceSpec = decodeAlliance(root.getCompound("alliance"));
        }
        if (root.contains("ai", Tag.TAG_COMPOUND)) {
            state.aiProfile = decodeAiProfile(root.getCompound("ai"));
        }
        if (root.contains("mount", Tag.TAG_COMPOUND)) {
            state.mountProfile = decodeMountProfile(root.getCompound("mount"));
        }
        if (root.contains("visual", Tag.TAG_COMPOUND)) {
            state.visualProfile = decodeVisualProfile(root.getCompound("visual"));
        }
        if (root.contains("custom_data", Tag.TAG_COMPOUND)) {
            state.customDataRoot = root.getCompound("custom_data").copy();
        }
        return state;
    }

    private static CompoundTag encodeAlliance(EntityAllianceSpec spec) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("active", spec.active());
        if (spec.ownerUuid() != null) {
            tag.putUUID("owner", spec.ownerUuid());
        }
        if (!spec.alliedPlayers().isEmpty()) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (UUID id : spec.alliedPlayers()) {
                list.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));
            }
            tag.put("allies", list);
        }
        tag.putBoolean("protectOwner", spec.protectOwner());
        tag.putBoolean("protectAllies", spec.protectAlliesFromFriendlyFire());
        tag.putBoolean("preventOwnerFF", spec.preventOwnerFriendlyFire());
        tag.putBoolean("disableHostile", spec.disableHostileTargeting());
        tag.putBoolean("suppressIdle", spec.suppressIdleHostileActions());
        tag.putBoolean("preventSleepBlock", spec.preventSleepBlocking());
        return tag;
    }

    private static EntityAllianceSpec decodeAlliance(CompoundTag tag) {
        if (!tag.getBoolean("active")) {
            return EntityAllianceSpec.INACTIVE;
        }
        EntityAllianceSpec.Builder b = EntityAllianceSpec.builder().active(true);
        if (tag.hasUUID("owner")) {
            b.ownerUuid(tag.getUUID("owner"));
        }
        if (tag.contains("allies", Tag.TAG_LIST)) {
            var list = tag.getList("allies", Tag.TAG_STRING);
            Set<UUID> allies = new LinkedHashSet<>();
            for (int i = 0; i < list.size(); i++) {
                try {
                    allies.add(UUID.fromString(list.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
            b.alliedPlayers(allies);
        }
        return b.protectOwner(tag.getBoolean("protectOwner"))
                .protectAlliesFromFriendlyFire(tag.getBoolean("protectAllies"))
                .preventOwnerFriendlyFire(tag.getBoolean("preventOwnerFF"))
                .disableHostileTargeting(tag.getBoolean("disableHostile"))
                .suppressIdleHostileActions(tag.getBoolean("suppressIdle"))
                .preventSleepBlocking(tag.getBoolean("preventSleepBlock"))
                .build();
    }

    private static CompoundTag encodeAiProfile(MobAiProfile p) {
        CompoundTag t = new CompoundTag();
        t.putBoolean("active", p.active());
        t.putBoolean("sitting", p.sitting());
        t.putString("moveMode", p.movementMode().name());
        t.putString("stance", p.combatStance().name());
        t.putDouble("fStart", p.followStartDistance());
        t.putDouble("fStop", p.followStopDistance());
        t.putDouble("tpStart", p.teleportStartDistance());
        t.putDouble("tpMin", p.teleportMinDistance());
        t.putDouble("tpMax", p.teleportMaxDistance());
        t.putDouble("speed", p.speedModifier());
        t.putDouble("ax", p.anchorX());
        t.putDouble("ay", p.anchorY());
        t.putDouble("az", p.anchorZ());
        t.putDouble("ar", p.anchorRadius());
        t.putBoolean("allowTp", p.allowTeleport());
        t.putBoolean("lowerSit", p.lowerToGroundWhenSitting());
        t.putDouble("flyMult", p.flySpeedMultiplier());
        t.putDouble("swimMult", p.swimSpeedMultiplier());
        t.putDouble("meleeDmg", p.meleeAttackDamageFallback());
        t.putInt("meleeCd", p.meleeCooldownTicks());
        t.putBoolean("tpWater", p.allowWaterTeleport());
        t.putBoolean("tpAir", p.allowAirTeleport());
        t.putBoolean("ranged", p.preferRangedAttack());
        t.putBoolean("defAllies", p.defendAllies());
        t.putBoolean("retaliate", p.retaliateWhenHurt());
        return t;
    }

    private static MobAiProfile decodeAiProfile(CompoundTag t) {
        if (!t.getBoolean("active")) {
            return MobAiProfile.INACTIVE;
        }
        MobAiProfile.MovementMode mode = MobAiProfile.MovementMode.FOLLOW;
        try {
            mode = MobAiProfile.MovementMode.valueOf(t.getString("moveMode"));
        } catch (IllegalArgumentException ignored) {
        }
        MobAiProfile.CombatStance stance = MobAiProfile.CombatStance.DEFENSIVE;
        try {
            stance = MobAiProfile.CombatStance.valueOf(t.getString("stance"));
        } catch (IllegalArgumentException ignored) {
        }
        return MobAiProfile.builder()
                .active(true)
                .sitting(t.getBoolean("sitting"))
                .movementMode(mode)
                .combatStance(stance)
                .followDistances(t.getDouble("fStart"), t.getDouble("fStop"))
                .teleportDistances(t.getDouble("tpStart"), t.getDouble("tpMin"), t.getDouble("tpMax"))
                .speedModifier(t.contains("speed") ? t.getDouble("speed") : 1.0)
                .anchor(t.getDouble("ax"), t.getDouble("ay"), t.getDouble("az"), t.contains("ar") ? t.getDouble("ar") : 16.0)
                .allowTeleport(!t.contains("allowTp") || t.getBoolean("allowTp"))
                .lowerToGroundWhenSitting(!t.contains("lowerSit") || t.getBoolean("lowerSit"))
                .flySpeedMultiplier(t.contains("flyMult") ? t.getDouble("flyMult") : 1.0)
                .swimSpeedMultiplier(t.contains("swimMult") ? t.getDouble("swimMult") : 1.0)
                .meleeAttack(t.contains("meleeDmg") ? t.getDouble("meleeDmg") : 4.0, t.contains("meleeCd") ? t.getInt("meleeCd") : 20)
                .teleportEnvironments(t.getBoolean("tpWater"), !t.contains("tpAir") || t.getBoolean("tpAir"))
                .preferRangedAttack(!t.contains("ranged") || t.getBoolean("ranged"))
                .defendAllies(!t.contains("defAllies") || t.getBoolean("defAllies"))
                .retaliateWhenHurt(!t.contains("retaliate") || t.getBoolean("retaliate"))
                .build();
    }

    private static CompoundTag encodeMountProfile(MountControlProfile p) {
        CompoundTag t = new CompoundTag();
        t.putBoolean("enabled", p.enabled());
        t.putString("mode", p.activeMode().name());
        t.putBoolean("switch", p.allowModeSwitch());
        t.putBoolean("fly", p.allowFlying());
        t.putBoolean("swim", p.allowSwimming());
        t.putDouble("gMult", p.groundSpeedMultiplier());
        t.putDouble("fMult", p.flySpeedMultiplier());
        t.putDouble("sMult", p.swimSpeedMultiplier());
        t.putFloat("jump", p.jumpStrength());
        t.putBoolean("noFall", p.negateFallDamageWhenMounted());
        t.putInt("seats", p.passengerSeatLimit());
        t.putDouble("fAsc", p.flyAscentSpeed());
        t.putDouble("fDesc", p.flyDescentSpeed());
        return t;
    }

    private static MountControlProfile decodeMountProfile(CompoundTag t) {
        if (!t.getBoolean("enabled")) {
            return MountControlProfile.DISABLED;
        }
        MountControlProfile.MountMode mode = MountControlProfile.MountMode.WALK;
        try {
            mode = MountControlProfile.MountMode.valueOf(t.getString("mode"));
        } catch (IllegalArgumentException ignored) {
        }
        return MountControlProfile.builder()
                .enabled(true)
                .activeMode(mode)
                .allowModeSwitch(t.getBoolean("switch"))
                .allowFlying(t.getBoolean("fly"))
                .allowSwimming(!t.contains("swim") || t.getBoolean("swim"))
                .speedMultipliers(
                        t.contains("gMult") ? t.getDouble("gMult") : 1.0,
                        t.contains("fMult") ? t.getDouble("fMult") : 1.0,
                        t.contains("sMult") ? t.getDouble("sMult") : 1.0
                )
                .jumpStrength(t.contains("jump") ? t.getFloat("jump") : 0.7f)
                .negateFallDamageWhenMounted(!t.contains("noFall") || t.getBoolean("noFall"))
                .passengerSeatLimit(Math.max(1, t.getInt("seats")))
                .flyVerticalSpeeds(
                        t.contains("fAsc") ? t.getDouble("fAsc") : 0.35,
                        t.contains("fDesc") ? t.getDouble("fDesc") : 0.35
                )
                .build();
    }

    private static CompoundTag encodeVisualProfile(EntityVisualProfile p) {
        CompoundTag t = new CompoundTag();
        t.putBoolean("active", p.active());
        t.putBoolean("hideBoss", p.hideBossBar());
        t.putBoolean("sitPose", p.forceSittingPose());
        t.putBoolean("band", p.renderAccessoryBand());
        if (p.bandTexture() != null) {
            t.putString("bandTex", p.bandTexture().toString());
        }
        t.putInt("bandRgb", p.bandColorRgb());
        t.putBoolean("glint", p.hasGlint());
        t.putBoolean("badge", p.renderBadge());
        t.putInt("badgeRgb", p.badgeColorRgb());
        t.putFloat("bSize", p.bandSizeMultiplier());
        t.putFloat("bY", p.bandYOffset());
        t.putFloat("bZ", p.bandZOffset());
        t.putFloat("bPitch", p.bandPitchDeg());
        t.putFloat("bYaw", p.bandYawDeg());
        t.putFloat("bRoll", p.bandRollDeg());
        if (p.eyeOverlayTexture() != null) {
            t.putString("eyeTex", p.eyeOverlayTexture().toString());
        }
        t.putFloat("modelY", p.modelYOffset());
        return t;
    }

    private static EntityVisualProfile decodeVisualProfile(CompoundTag t) {
        if (t == null || !t.getBoolean("active")) {
            return EntityVisualProfile.NONE;
        }
        EntityVisualProfile.Builder b = EntityVisualProfile.builder()
                .active(true)
                .hideBossBar(t.getBoolean("hideBoss"))
                .forceSittingPose(t.getBoolean("sitPose"))
                .renderAccessoryBand(t.getBoolean("band"))
                .bandColorRgb(t.contains("bandRgb") ? t.getInt("bandRgb") : 0xFFFFFF)
                .hasGlint(t.getBoolean("glint"))
                .renderBadge(t.getBoolean("badge"), t.contains("badgeRgb") ? t.getInt("badgeRgb") : 0xFFD700)
                .bandTransform(
                        t.contains("bSize") ? t.getFloat("bSize") : 1.0f,
                        t.getFloat("bY"),
                        t.getFloat("bZ"),
                        t.getFloat("bPitch"),
                        t.getFloat("bYaw"),
                        t.getFloat("bRoll")
                )
                .modelYOffset(t.getFloat("modelY"));
        if (t.contains("bandTex") && !t.getString("bandTex").isBlank()) {
            b.bandTexture(ResourceId.parse(t.getString("bandTex")));
        }
        if (t.contains("eyeTex") && !t.getString("eyeTex").isBlank()) {
            b.eyeOverlayTexture(ResourceId.parse(t.getString("eyeTex")));
        }
        return b.build();
    }
}
