package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.event.BlockBreakEvent;
import com.reveltechnologies.revel_lib.api.event.BlockInteractEvent;
import com.reveltechnologies.revel_lib.api.event.BlockPlaceEvent;
import com.reveltechnologies.revel_lib.api.event.ChunkLoadEvent;
import com.reveltechnologies.revel_lib.api.event.EntityInteractEvent;
import com.reveltechnologies.revel_lib.api.event.EntityMountEvent;
import com.reveltechnologies.revel_lib.api.event.EntityRemoveEvent;
import com.reveltechnologies.revel_lib.api.event.EntitySpawnEvent;
import com.reveltechnologies.revel_lib.api.event.EntityTargetEvent;
import com.reveltechnologies.revel_lib.api.event.EventBus;
import com.reveltechnologies.revel_lib.api.event.EventResult;
import com.reveltechnologies.revel_lib.api.event.EventSubscription;
import com.reveltechnologies.revel_lib.api.event.ExplosionDetonateEvent;
import com.reveltechnologies.revel_lib.api.event.LivingDamageEvent;
import com.reveltechnologies.revel_lib.api.event.LivingDeathEvent;
import com.reveltechnologies.revel_lib.api.event.PlayerEvent;
import com.reveltechnologies.revel_lib.api.event.ServerLifecycleEvent;
import com.reveltechnologies.revel_lib.api.event.ServerTickEvent;
import com.reveltechnologies.revel_lib.api.event.WorldTickEvent;
import com.reveltechnologies.revel_lib.api.world.EntityAccess;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class NeoForgeEventBus implements EventBus {
    private static final ConcurrentHashMap<Class<?>, CopyOnWriteArrayList<Consumer<?>>> LISTENERS = new ConcurrentHashMap<>();
    private static final AtomicBoolean HOOKED = new AtomicBoolean(false);
    private static final AtomicLong SERVER_TICKS = new AtomicLong(0L);

    @Override
    public <T> EventSubscription subscribe(Class<T> eventType, Consumer<T> listener) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(listener, "listener");
        CopyOnWriteArrayList<Consumer<?>> list = LISTENERS.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>());
        list.add(listener);
        return () -> list.remove(listener);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T post(T event) {
        Objects.requireNonNull(event, "event");
        List<Consumer<?>> list = LISTENERS.get(event.getClass());
        if (list != null) {
            for (Consumer<?> listener : list) {
                ((Consumer<T>) listener).accept(event);
            }
        }
        return event;
    }

    public static void ensureHooked() {
        if (!HOOKED.compareAndSet(false, true)) {
            return;
        }
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((ServerStartingEvent e) -> EventBus.INSTANCE.post(new ServerLifecycleEvent(ServerLifecycleEvent.Phase.STARTING)));
        bus.addListener((ServerStartedEvent e) -> EventBus.INSTANCE.post(new ServerLifecycleEvent(ServerLifecycleEvent.Phase.STARTED)));
        bus.addListener((ServerStoppingEvent e) -> EventBus.INSTANCE.post(new ServerLifecycleEvent(ServerLifecycleEvent.Phase.STOPPING)));
        bus.addListener((ServerStoppedEvent e) -> EventBus.INSTANCE.post(new ServerLifecycleEvent(ServerLifecycleEvent.Phase.STOPPED)));

        bus.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Pre e) ->
                EventBus.INSTANCE.post(new ServerTickEvent(ServerTickEvent.Phase.START, SERVER_TICKS.get())));
        bus.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) ->
                EventBus.INSTANCE.post(new ServerTickEvent(ServerTickEvent.Phase.END, SERVER_TICKS.incrementAndGet())));

        bus.addListener((LevelTickEvent.Pre e) ->
                EventBus.INSTANCE.post(new WorldTickEvent(new NeoForgeWorldAccess(e.getLevel()), WorldTickEvent.Phase.START)));
        bus.addListener((LevelTickEvent.Post e) ->
                EventBus.INSTANCE.post(new WorldTickEvent(new NeoForgeWorldAccess(e.getLevel()), WorldTickEvent.Phase.END)));

        bus.addListener((ChunkEvent.Load e) -> {
            if (e.getLevel() instanceof Level lvl) {
                EventBus.INSTANCE.post(new ChunkLoadEvent(new NeoForgeWorldAccess(lvl), e.getChunk().getPos().x, e.getChunk().getPos().z, true));
            }
        });
        bus.addListener((ChunkEvent.Unload e) -> {
            if (e.getLevel() instanceof Level lvl) {
                EventBus.INSTANCE.post(new ChunkLoadEvent(new NeoForgeWorldAccess(lvl), e.getChunk().getPos().x, e.getChunk().getPos().z, false));
            }
        });

        bus.addListener((PlayerLoggedInEvent e) -> EventBus.INSTANCE.post(new PlayerEvent(new NeoForgePlayerAccess(e.getEntity()), PlayerEvent.Type.JOIN)));
        bus.addListener((PlayerLoggedOutEvent e) -> EventBus.INSTANCE.post(new PlayerEvent(new NeoForgePlayerAccess(e.getEntity()), PlayerEvent.Type.LEAVE)));
        bus.addListener((PlayerRespawnEvent e) -> EventBus.INSTANCE.post(new PlayerEvent(new NeoForgePlayerAccess(e.getEntity()), PlayerEvent.Type.RESPAWN)));
        bus.addListener((PlayerChangedDimensionEvent e) -> EventBus.INSTANCE.post(new PlayerEvent(new NeoForgePlayerAccess(e.getEntity()), PlayerEvent.Type.CHANGED_DIMENSION)));

        bus.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            Level lvl = e.getLevel();
            BlockPos pos = NeoForgeTypeConverters.fromBlockPos(e.getPos());
            Direction face = e.getFace() != null ? NeoForgeTypeConverters.fromDirection(e.getFace()) : null;
            ResourceId blockId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.BLOCK.getKey(lvl.getBlockState(e.getPos()).getBlock()));
            BlockInteractEvent evt = new BlockInteractEvent(
                    new NeoForgeWorldAccess(lvl),
                    new NeoForgePlayerAccess(e.getEntity()),
                    pos,
                    face,
                    blockId,
                    NeoForgeTypeConverters.fromItemStack(e.getItemStack()),
                    e.getHand() == InteractionHand.MAIN_HAND
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(lvl.isClientSide()));
                if (!lvl.isClientSide()) {
                    e.getEntity().swing(e.getHand(), true);
                }
            }
        });

        bus.addListener((BlockEvent.BreakEvent e) -> {
            if (e.getLevel() instanceof Level lvl) {
                ResourceId blockId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.BLOCK.getKey(e.getState().getBlock()));
                PlayerAccess player = e.getPlayer() != null ? new NeoForgePlayerAccess(e.getPlayer()) : null;
                BlockBreakEvent evt = new BlockBreakEvent(
                        new NeoForgeWorldAccess(lvl),
                        player,
                        NeoForgeTypeConverters.fromBlockPos(e.getPos()),
                        blockId,
                        0
                );
                EventBus.INSTANCE.post(evt);
                if (evt.isCancelled()) {
                    e.setCanceled(true);
                }
            }
        });

        bus.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if (e.getLevel() instanceof Level lvl) {
                ResourceId placed = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.BLOCK.getKey(e.getPlacedBlock().getBlock()));
                ResourceId replaced = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.BLOCK.getKey(e.getBlockSnapshot().getState().getBlock()));
                PlayerAccess player = e.getEntity() instanceof Player p ? new NeoForgePlayerAccess(p) : null;
                BlockPlaceEvent evt = new BlockPlaceEvent(
                        new NeoForgeWorldAccess(lvl),
                        player,
                        NeoForgeTypeConverters.fromBlockPos(e.getPos()),
                        placed,
                        replaced
                );
                EventBus.INSTANCE.post(evt);
                if (evt.isCancelled()) {
                    e.setCanceled(true);
                }
            }
        });

        bus.addListener((PlayerInteractEvent.EntityInteractSpecific e) -> {
            // Leave generic interaction to EntityInteract unless specific needed
        });

        bus.addListener((PlayerInteractEvent.EntityInteract e) -> {
            Entity raw = e.getTarget();
            Entity target = (raw instanceof EnderDragonPart part && part.parentMob != null) ? part.parentMob : raw;
            EntityInteractEvent evt = new EntityInteractEvent(
                    new NeoForgeWorldAccess(e.getLevel()),
                    new NeoForgePlayerAccess(e.getEntity()),
                    new NeoForgeEntityAccess(target),
                    NeoForgeTypeConverters.fromItemStack(e.getItemStack()),
                    e.getHand() == InteractionHand.MAIN_HAND,
                    updated -> e.getEntity().setItemInHand(e.getHand(), NeoForgeTypeConverters.toItemStack(updated))
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled() || evt.result() == EventResult.ALLOW || evt.result() == EventResult.CANCEL) {
                e.setCanceled(true);
                e.setCancellationResult(evt.result() == EventResult.ALLOW
                        ? net.minecraft.world.InteractionResult.sidedSuccess(e.getLevel().isClientSide())
                        : net.minecraft.world.InteractionResult.CONSUME);
                if (!e.getLevel().isClientSide()) {
                    e.getEntity().swing(e.getHand(), true);
                }
            }
        });

        bus.addListener((EntityTickEvent.Pre e) -> {
            if (!e.getEntity().level().isClientSide() && e.getEntity() instanceof Mob mob) {
                RevelMobAiController.onMobTickPre(mob);
                RevelMountController.onMountedMobTick(mob);
            }
        });

        bus.addListener((EntityTickEvent.Post e) -> {
            if (!e.getEntity().level().isClientSide() && e.getEntity() instanceof Mob mob) {
                RevelMobAiController.onMobTickPost(mob);
            }
        });

        bus.addListener((LivingIncomingDamageEvent e) -> {
            LivingEntity entity = e.getEntity();
            Entity attacker = e.getSource().getEntity();
            Entity direct = e.getSource().getDirectEntity();

            // Built-in Revel-Lib alliance & mount fall safety (protects both mount and rider)
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(entity);
            if (e.getSource().is(DamageTypeTags.IS_FALL)) {
                if (state != null && state.mountProfile.enabled() && state.mountProfile.negateFallDamageWhenMounted() && entity.isVehicle()) {
                    e.setCanceled(true);
                    return;
                }
                Entity veh = entity.getVehicle();
                if (veh != null) {
                    RevelEntityManager.EntityState vehState = RevelEntityManager.getStateIfPresent(veh);
                    if (vehState != null && vehState.mountProfile.enabled() && vehState.mountProfile.negateFallDamageWhenMounted()) {
                        e.setCanceled(true);
                        return;
                    }
                }
            }
            if (attacker != null && RevelEntityManager.areEntitiesAllied(entity, attacker)) {
                boolean cancel = true;
                if (attacker instanceof Player && state != null && state.allianceSpec.active() && !state.allianceSpec.preventOwnerFriendlyFire()) {
                    cancel = false;
                }
                if (cancel) {
                    e.setCanceled(true);
                    return;
                }
            }

            ResourceId dmgType = e.getSource().typeHolder().unwrapKey()
                    .map(k -> NeoForgeTypeConverters.fromResourceLocation(k.location()))
                    .orElse(ResourceId.minecraft("generic"));
            LivingDamageEvent evt = new LivingDamageEvent(
                    new NeoForgeWorldAccess(entity.level()),
                    toSnapshot(entity),
                    dmgType,
                    e.getAmount(),
                    new NeoForgeEntityAccess(entity),
                    attacker != null ? new NeoForgeEntityAccess(attacker) : null,
                    direct != null ? new NeoForgeEntityAccess(direct) : null
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
            } else {
                e.setAmount(evt.amount());
            }
        });

        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            LivingEntity entity = e.getEntity();
            Entity killer = e.getSource().getEntity();
            ResourceId dmgType = e.getSource().typeHolder().unwrapKey()
                    .map(k -> NeoForgeTypeConverters.fromResourceLocation(k.location()))
                    .orElse(ResourceId.minecraft("generic"));
            String deathMsg = e.getSource().getLocalizedDeathMessage(entity).getString();
            LivingDeathEvent evt = new LivingDeathEvent(
                    new NeoForgeWorldAccess(entity.level()),
                    toSnapshot(entity),
                    dmgType,
                    new NeoForgeEntityAccess(entity),
                    killer != null ? new NeoForgeEntityAccess(killer) : null,
                    deathMsg
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
            } else if (entity instanceof Player p) {
                EventBus.INSTANCE.post(new PlayerEvent(new NeoForgePlayerAccess(p), PlayerEvent.Type.DEATH));
            }
        });

        bus.addListener((LivingChangeTargetEvent e) -> {
            LivingEntity entity = e.getEntity();
            LivingEntity target = e.getNewAboutToBeSetTarget();
            if (target != null && !RevelMobAiController.canAttack(entity, target)) {
                e.setCanceled(true);
                return;
            }
            EntityTargetEvent evt = new EntityTargetEvent(
                    new NeoForgeWorldAccess(entity.level()),
                    new NeoForgeEntityAccess(entity),
                    target != null ? new NeoForgeEntityAccess(target) : null
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
            }
        });

        bus.addListener((net.neoforged.neoforge.event.entity.EntityMountEvent e) -> {
            if (e.getEntityMounting() == null || e.getEntityBeingMounted() == null) {
                return;
            }
            EntityMountEvent evt = new EntityMountEvent(
                    new NeoForgeWorldAccess(e.getLevel()),
                    new NeoForgeEntityAccess(e.getEntityMounting()),
                    new NeoForgeEntityAccess(e.getEntityBeingMounted()),
                    e.isMounting()
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
            }
        });

        bus.addListener((ExplosionEvent.Detonate e) -> {
            Entity rawSrc = e.getExplosion().getDirectSourceEntity();
            final Entity src = rawSrc != null ? rawSrc : e.getExplosion().getIndirectSourceEntity();
            List<EntityAccess> affected = new ArrayList<>();
            for (Entity ent : e.getAffectedEntities()) {
                affected.add(new NeoForgeEntityAccess(ent));
            }
            var mcPos = e.getExplosion().center();
            ExplosionDetonateEvent evt = new ExplosionDetonateEvent(
                    new NeoForgeWorldAccess(e.getLevel()),
                    new Vec3(mcPos.x, mcPos.y, mcPos.z),
                    e.getExplosion().radius(),
                    src != null ? new NeoForgeEntityAccess(src) : null,
                    affected
            );
            EventBus.INSTANCE.post(evt);
            java.util.Set<java.util.UUID> remaining = new java.util.HashSet<>();
            for (EntityAccess ea : evt.affectedEntities()) {
                remaining.add(ea.uuid());
            }
            e.getAffectedEntities().removeIf(ent -> !remaining.contains(ent.getUUID())
                    || (src != null && RevelEntityManager.areEntitiesAllied(src, ent)));
        });

        bus.addListener((StartTracking e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                RevelEntityManager.syncVisualToPlayer(e.getTarget(), sp);
            }
        });

        bus.addListener((EntityLeaveLevelEvent e) -> {
            if (!e.getLevel().isClientSide()) {
                Entity.RemovalReason rr = e.getEntity().getRemovalReason();
                EntityRemoveEvent.Reason reason = switch (rr) {
                    case KILLED -> EntityRemoveEvent.Reason.KILLED;
                    case DISCARDED -> EntityRemoveEvent.Reason.DISCARDED;
                    case UNLOADED_TO_CHUNK -> EntityRemoveEvent.Reason.UNLOADED_TO_CHUNK;
                    case UNLOADED_WITH_PLAYER -> EntityRemoveEvent.Reason.UNLOADED_WITH_PLAYER;
                    case CHANGED_DIMENSION -> EntityRemoveEvent.Reason.CHANGED_DIMENSION;
                    case null -> EntityRemoveEvent.Reason.OTHER;
                };
                EventBus.INSTANCE.post(new EntityRemoveEvent(
                        new NeoForgeWorldAccess(e.getLevel()),
                        new NeoForgeEntityAccess(e.getEntity()),
                        reason
                ));
            }
        });

        bus.addListener((EntityJoinLevelEvent e) -> {
            Entity entity = e.getEntity();
            if (!e.getLevel().isClientSide()) {
                RevelEntityManager.onEntityJoinServer(entity);
            }
            EntitySpawnEvent evt = new EntitySpawnEvent(
                    new NeoForgeWorldAccess(e.getLevel()),
                    toSnapshot(entity),
                    new NeoForgeEntityAccess(entity),
                    e.loadedFromDisk()
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
            }
        });
    }

    static EntitySnapshot toSnapshot(Entity entity) {
        ResourceId typeId = NeoForgeTypeConverters.fromResourceLocation(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
        Vec3 pos = NeoForgeTypeConverters.fromVec3(entity.position());
        Vec3 center = NeoForgeTypeConverters.fromVec3(entity.getBoundingBox().getCenter());
        return new EntitySnapshot(entity.getId(), typeId, pos, center, entity instanceof Player);
    }
}
