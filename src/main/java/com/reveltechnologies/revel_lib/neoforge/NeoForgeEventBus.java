package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.BlockPos;
import com.reveltechnologies.revel_lib.api.Direction;
import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.Vec3;
import com.reveltechnologies.revel_lib.api.event.BlockBreakEvent;
import com.reveltechnologies.revel_lib.api.event.BlockInteractEvent;
import com.reveltechnologies.revel_lib.api.event.BlockPlaceEvent;
import com.reveltechnologies.revel_lib.api.event.ChunkLoadEvent;
import com.reveltechnologies.revel_lib.api.event.EntitySpawnEvent;
import com.reveltechnologies.revel_lib.api.event.EventBus;
import com.reveltechnologies.revel_lib.api.event.EventSubscription;
import com.reveltechnologies.revel_lib.api.event.LivingDamageEvent;
import com.reveltechnologies.revel_lib.api.event.LivingDeathEvent;
import com.reveltechnologies.revel_lib.api.event.PlayerEvent;
import com.reveltechnologies.revel_lib.api.event.ServerLifecycleEvent;
import com.reveltechnologies.revel_lib.api.event.ServerTickEvent;
import com.reveltechnologies.revel_lib.api.event.WorldTickEvent;
import com.reveltechnologies.revel_lib.api.world.EntitySnapshot;
import com.reveltechnologies.revel_lib.api.world.PlayerAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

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

        bus.addListener((Pre e) -> {
            LivingEntity entity = e.getEntity();
            ResourceId dmgType = e.getSource().typeHolder().unwrapKey()
                    .map(k -> NeoForgeTypeConverters.fromResourceLocation(k.location()))
                    .orElse(ResourceId.minecraft("generic"));
            LivingDamageEvent evt = new LivingDamageEvent(
                    new NeoForgeWorldAccess(entity.level()),
                    toSnapshot(entity),
                    dmgType,
                    e.getNewDamage()
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setNewDamage(0.0f);
            } else {
                e.setNewDamage(evt.amount());
            }
        });

        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            LivingEntity entity = e.getEntity();
            ResourceId dmgType = e.getSource().typeHolder().unwrapKey()
                    .map(k -> NeoForgeTypeConverters.fromResourceLocation(k.location()))
                    .orElse(ResourceId.minecraft("generic"));
            LivingDeathEvent evt = new LivingDeathEvent(
                    new NeoForgeWorldAccess(entity.level()),
                    toSnapshot(entity),
                    dmgType
            );
            EventBus.INSTANCE.post(evt);
            if (evt.isCancelled()) {
                e.setCanceled(true);
            } else if (entity instanceof Player p) {
                EventBus.INSTANCE.post(new PlayerEvent(new NeoForgePlayerAccess(p), PlayerEvent.Type.DEATH));
            }
        });

        bus.addListener((EntityJoinLevelEvent e) -> {
            Entity entity = e.getEntity();
            EntitySpawnEvent evt = new EntitySpawnEvent(
                    new NeoForgeWorldAccess(e.getLevel()),
                    toSnapshot(entity)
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
