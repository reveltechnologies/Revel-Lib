package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.ResourceId;
import com.reveltechnologies.revel_lib.api.data.DataTag;
import com.reveltechnologies.revel_lib.api.entity.MountControlProfile;
import com.reveltechnologies.revel_lib.api.event.EventBus;
import com.reveltechnologies.revel_lib.api.event.MountModeChangeEvent;
import com.reveltechnologies.revel_lib.api.network.NetworkService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RevelMountController {
    public static final ResourceId MOUNT_INPUT_PACKET = ResourceId.of("revel_lib", "mount_input");
    private static final ResourceLocation STEP_HEIGHT_ATTR = ResourceLocation.withDefaultNamespace("step_height");

    private static final ConcurrentHashMap<UUID, MountInput> ACTIVE_INPUTS = new ConcurrentHashMap<>();
    private static boolean prevJumpPressed = false;
    private static boolean jumpReleasedSinceFirstPress = false;
    private static long lastJumpTapMs = 0L;

    public record MountInput(float forward, float strafe, boolean jumping, boolean sneaking, boolean sprinting) {
        static final MountInput ZERO = new MountInput(0f, 0f, false, false, false);
    }

    private RevelMountController() {
    }

    public static void registerPackets() {
        NetworkService.INSTANCE.registerPacket(MOUNT_INPUT_PACKET, (payload, isClientbound) -> {
            if (isClientbound) {
                return;
            }
            // NeoForge handles server context separately if needed, or we match local server players by UUID
            UUID playerId = payload.getUuid("player");
            if (playerId == null) {
                return;
            }
            float forward = payload.getFloat("fwd");
            float strafe = payload.getFloat("str");
            boolean jump = payload.getBoolean("jmp");
            boolean sneak = payload.getBoolean("snk");
            boolean sprint = payload.getBoolean("spr");
            boolean toggleMode = payload.getBoolean("tgl");
            ACTIVE_INPUTS.put(playerId, new MountInput(forward, strafe, jump, sneak, sprint));
            if (toggleMode) {
                handleModeToggleRequest(playerId);
            }
        });
    }

    private static void handleModeToggleRequest(UUID playerUuid) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ServerPlayer sp = server.getPlayerList().getPlayer(playerUuid);
        if (sp == null || !(sp.getVehicle() instanceof Mob mount)) {
            return;
        }
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mount);
        if (state == null || !state.mountProfile.enabled() || !state.mountProfile.allowModeSwitch() || !state.mountProfile.allowFlying()) {
            return;
        }
        MountControlProfile oldProfile = state.mountProfile;
        MountControlProfile.MountMode oldMode = oldProfile.activeMode();
        MountControlProfile.MountMode newMode = oldMode == MountControlProfile.MountMode.FLIGHT
                ? MountControlProfile.MountMode.WALK
                : MountControlProfile.MountMode.FLIGHT;

        state.mountProfile = MountControlProfile.builder()
                .enabled(oldProfile.enabled())
                .activeMode(newMode)
                .allowModeSwitch(oldProfile.allowModeSwitch())
                .allowFlying(oldProfile.allowFlying())
                .allowSwimming(oldProfile.allowSwimming())
                .speedMultipliers(oldProfile.groundSpeedMultiplier(), oldProfile.flySpeedMultiplier(), oldProfile.swimSpeedMultiplier())
                .jumpStrength(oldProfile.jumpStrength())
                .negateFallDamageWhenMounted(oldProfile.negateFallDamageWhenMounted())
                .passengerSeatLimit(oldProfile.passengerSeatLimit())
                .flyVerticalSpeeds(oldProfile.flyAscentSpeed(), oldProfile.flyDescentSpeed())
                .build();
        RevelEntityManager.saveState(mount, state);

        EventBus.INSTANCE.post(new MountModeChangeEvent(
                new NeoForgeWorldAccess(sp.level()),
                new NeoForgePlayerAccess(sp),
                new NeoForgeEntityAccess(mount),
                oldMode,
                newMode
        ));
    }

    public static void clientTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.getVehicle() == null || mc.screen != null) {
            prevJumpPressed = false;
            jumpReleasedSinceFirstPress = false;
            return;
        }
        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof LivingEntity)) {
            return;
        }
        boolean jump = mc.options.keyJump.isDown();
        boolean sneak = mc.options.keyShift.isDown();
        boolean sprint = mc.options.keySprint.isDown();
        float forward = (mc.options.keyUp.isDown() ? 1.0f : 0.0f) - (mc.options.keyDown.isDown() ? 1.0f : 0.0f);
        float strafe = (mc.options.keyLeft.isDown() ? 1.0f : 0.0f) - (mc.options.keyRight.isDown() ? 1.0f : 0.0f);

        boolean toggleRequested = false;
        long now = System.currentTimeMillis();
        if (jump && !prevJumpPressed) {
            if (jumpReleasedSinceFirstPress && (now - lastJumpTapMs) <= 320L) {
                toggleRequested = true;
                jumpReleasedSinceFirstPress = false;
                lastJumpTapMs = 0L;
            } else {
                lastJumpTapMs = now;
                jumpReleasedSinceFirstPress = false;
            }
        } else if (!jump && prevJumpPressed && lastJumpTapMs > 0L) {
            jumpReleasedSinceFirstPress = true;
        }
        prevJumpPressed = jump;

        DataTag payload = new DataTag();
        payload.putUuid("player", player.getUUID());
        payload.putFloat("fwd", forward);
        payload.putFloat("str", strafe);
        payload.putBoolean("jmp", jump);
        payload.putBoolean("snk", sneak);
        payload.putBoolean("spr", sprint);
        payload.putBoolean("tgl", toggleRequested);
        PacketDistributor.sendToServer(new NeoForgeNetworkService.RevelPayload(MOUNT_INPUT_PACKET, payload));
    }

    public static void onMountedMobTick(Mob mob) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
        if (state == null) {
            return;
        }
        if (!mob.isVehicle() || !state.mountProfile.enabled()) {
            restoreStepUp(mob, state);
            restoreNoGravity(mob, state);
            return;
        }
        Entity firstPassenger = mob.getFirstPassenger();
        if (!(firstPassenger instanceof Player rider)) {
            restoreStepUp(mob, state);
            restoreNoGravity(mob, state);
            return;
        }

        MountControlProfile mount = state.mountProfile;
        MountInput input = ACTIVE_INPUTS.getOrDefault(rider.getUUID(), MountInput.ZERO);

        // Lock rotation and stop autonomous AI navigation while ridden
        mob.getNavigation().stop();
        mob.setTarget(null);
        mob.setYRot(rider.getYRot());
        mob.yBodyRot = mob.getYRot();
        mob.yHeadRot = mob.getYRot();
        mob.setXRot(Mth.clamp(rider.getXRot() * 0.5f, -45.0f, 45.0f));
        mob.fallDistance = 0.0f;

        applyStepUp(mob, state);

        boolean flyingMode = mount.allowFlying() && (mount.activeMode() == MountControlProfile.MountMode.FLIGHT
                || (RevelEntityManager.isFlyingCapable(mob) && !mount.allowModeSwitch()));
        boolean swimmingMode = mob.isInWater() && mount.allowSwimming()
                && (mount.activeMode() == MountControlProfile.MountMode.SWIM || RevelEntityManager.isAquaticCapable(mob) || mob.isUnderWater());

        double baseSpeed = mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (baseSpeed <= 0.01) {
            baseSpeed = 0.25;
        }

        float yawRad = mob.getYRot() * Mth.DEG_TO_RAD;
        double lookX = -Math.sin(yawRad);
        double lookZ = Math.cos(yawRad);
        double rightX = Math.cos(yawRad);
        double rightZ = Math.sin(yawRad);

        double moveX = lookX * input.forward() + rightX * input.strafe();
        double moveZ = lookZ * input.forward() + rightZ * input.strafe();
        double len = Math.sqrt(moveX * moveX + moveZ * moveZ);
        if (len > 1.0) {
            moveX /= len;
            moveZ /= len;
        }
        double sprintMult = input.sprinting() ? 1.35 : 1.0;

        if (flyingMode) {
            applyNoGravity(mob, state);
            double hSpeed = Mth.clamp(baseSpeed, 0.15, 0.45) * 1.45 * mount.flySpeedMultiplier() * sprintMult;
            double vy = 0.0;
            if (input.jumping()) {
                vy = mount.flyAscentSpeed();
            } else if (input.sneaking()) {
                if (mob.onGround()) {
                    restoreNoGravity(mob, state);
                    rider.stopRiding();
                    return;
                }
                vy = -mount.flyDescentSpeed();
            }
            mob.setDeltaMovement(moveX * hSpeed, vy, moveZ * hSpeed);
        } else if (swimmingMode) {
            restoreNoGravity(mob, state);
            double sSpeed = Mth.clamp(baseSpeed, 0.15, 0.45) * 1.35 * mount.swimSpeedMultiplier() * sprintMult;
            double vy = 0.0;
            if (input.jumping()) {
                vy = 0.28 * mount.swimSpeedMultiplier();
            } else if (input.sneaking()) {
                if (mob.onGround()) {
                    rider.stopRiding();
                    return;
                }
                vy = -0.28 * mount.swimSpeedMultiplier();
            }
            mob.setDeltaMovement(moveX * sSpeed, vy, moveZ * sSpeed);
        } else {
            restoreNoGravity(mob, state);
            // Walk mode (even if swimming mob is on land, clamp ground speed cleanly - #41!)
            double safeBase = Mth.clamp(baseSpeed, 0.15, 0.38);
            double gSpeed = RevelEntityManager.isAquaticCapable(mob)
                    ? Math.min(safeBase, 0.22) * 0.45 * mount.groundSpeedMultiplier()
                    : safeBase * 1.25 * mount.groundSpeedMultiplier() * sprintMult;
            Vec3 cur = mob.getDeltaMovement();
            double vy = cur.y;
            if (input.jumping() && mob.onGround()) {
                vy = mount.jumpStrength();
            }
            mob.setDeltaMovement(moveX * gSpeed, vy, moveZ * gSpeed);
            if (input.sneaking() && mob.onGround()) {
                rider.stopRiding();
            }
        }
        mob.hasImpulse = true;
    }

    private static void applyNoGravity(Mob mob, RevelEntityManager.EntityState state) {
        if (!state.noGravityOverridden) {
            state.savedNoGravity = mob.isNoGravity();
            state.noGravityOverridden = true;
        }
        if (!mob.isNoGravity()) {
            mob.setNoGravity(true);
        }
    }

    private static void restoreNoGravity(Mob mob, RevelEntityManager.EntityState state) {
        if (!state.noGravityOverridden) {
            return;
        }
        state.noGravityOverridden = false;
        mob.setNoGravity(state.savedNoGravity);
    }

    private static void applyStepUp(Mob mob, RevelEntityManager.EntityState state) {
        if (state.stepUpOverridden) {
            return;
        }
        float desired = state.mountProfile.stepHeight();
        if (desired <= 0.0f) {
            return;
        }
        var attrType = BuiltInRegistries.ATTRIBUTE.getHolder(STEP_HEIGHT_ATTR).orElse(null);
        if (attrType == null) {
            return;
        }
        AttributeInstance inst = mob.getAttribute(attrType);
        if (inst != null) {
            state.savedStepUp = (float) inst.getBaseValue();
            if (inst.getBaseValue() < desired) {
                inst.setBaseValue(desired);
                state.stepUpOverridden = true;
            }
        }
    }

    private static void restoreStepUp(Mob mob, RevelEntityManager.EntityState state) {
        if (!state.stepUpOverridden) {
            return;
        }
        state.stepUpOverridden = false;
        var attrType = BuiltInRegistries.ATTRIBUTE.getHolder(STEP_HEIGHT_ATTR).orElse(null);
        if (attrType != null && state.savedStepUp >= 0.0f) {
            AttributeInstance inst = mob.getAttribute(attrType);
            if (inst != null) {
                inst.setBaseValue(state.savedStepUp);
            }
        }
    }
}
