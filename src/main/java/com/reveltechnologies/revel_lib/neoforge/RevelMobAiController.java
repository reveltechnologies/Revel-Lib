package com.reveltechnologies.revel_lib.neoforge;

import com.reveltechnologies.revel_lib.api.entity.MobAiProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public final class RevelMobAiController {
    private RevelMobAiController() {
    }

    public static void attachGoals(Mob mob, RevelEntityManager.EntityState state) {
        if (mob == null || state == null || state.aiGoalsAttached || mob.level().isClientSide) {
            return;
        }
        state.aiGoalsAttached = true;

        if (state.allianceSpec.active() && state.allianceSpec.disableHostileTargeting()) {
            suppressNativeHostileTargets(mob);
        }

        mob.goalSelector.addGoal(0, new RevelSitGoal(mob));
        mob.goalSelector.addGoal(2, new RevelCombatAttackGoal(mob));
        mob.goalSelector.addGoal(3, new RevelMovementGoal(mob));

        mob.targetSelector.addGoal(0, new RevelManagedTargetGoal(mob));
    }

    private static void suppressNativeHostileTargets(Mob mob) {
        var wrappedGoals = List.copyOf(mob.targetSelector.getAvailableGoals());
        for (var wrapped : wrappedGoals) {
            Goal goal = wrapped.getGoal();
            if (goal instanceof NearestAttackableTargetGoal<?> && !(goal instanceof RevelManagedTargetGoal)) {
                mob.targetSelector.removeGoal(goal);
            }
        }
    }

    public static boolean canAttack(LivingEntity attacker, LivingEntity target) {
        if (attacker == null || target == null) {
            return false;
        }
        if (RevelEntityManager.areEntitiesAllied(attacker, target)) {
            return false;
        }
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(attacker);
        if (state != null) {
            if (state.aiProfile.active()) {
                if (state.aiProfile.sitting()) {
                    return false;
                }
                if (state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void onMobTickPre(Mob mob) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
        if (state == null || !state.aiProfile.active()) {
            return;
        }
        if (state.pathThrottleTicks > 0) {
            state.pathThrottleTicks--;
        }
        if (state.aiProfile.sitting()) {
            enforceSitVelocityLock(mob, state.aiProfile);
        }
    }

    public static void onMobTickPost(Mob mob) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
        if (state == null || !state.aiProfile.active()) {
            return;
        }
        if (state.aiProfile.sitting()) {
            enforceSitVelocityLock(mob, state.aiProfile);
        } else if (mob.isInWater() && state.aiProfile.swimSpeedMultiplier() != 1.0 && !mob.isVehicle()) {
            // Apply swim boost ONLY inside water (#41)
            Vec3 vel = mob.getDeltaMovement();
            double mult = Mth.clamp(state.aiProfile.swimSpeedMultiplier(), 0.1, 5.0);
            if (vel.horizontalDistanceSqr() > 1.0e-5) {
                mob.setDeltaMovement(vel.x * Math.min(mult, 1.25), vel.y, vel.z * Math.min(mult, 1.25));
            }
        }
    }

    private static void enforceSitVelocityLock(Mob mob, MobAiProfile profile) {
        mob.getNavigation().stop();
        mob.setZza(0.0f);
        mob.setXxa(0.0f);
        mob.setYya(0.0f);
        if (mob.getTarget() != null) {
            mob.setTarget(null);
            mob.setAggressive(false);
        }
        var brain = mob.getBrain();
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
        brain.eraseMemory(MemoryModuleType.ANGRY_AT);
        Vec3 cur = mob.getDeltaMovement();
        boolean flying = RevelEntityManager.isFlyingCapable(mob);
        boolean aquatic = RevelEntityManager.isAquaticCapable(mob) && mob.isInWater();
        if (flying) {
            double vy = (profile.lowerToGroundWhenSitting() && !mob.onGround()) ? -0.10 : 0.0;
            mob.setDeltaMovement(0.0, vy, 0.0);
        } else if (aquatic) {
            mob.setDeltaMovement(0.0, 0.0, 0.0);
        } else {
            mob.setDeltaMovement(0.0, Math.min(cur.y, 0.0), 0.0);
        }
    }

    private static LivingEntity resolveOwner(Mob mob, RevelEntityManager.EntityState state) {
        if (state == null || !state.allianceSpec.active() || state.allianceSpec.ownerUuid() == null) {
            return null;
        }
        UUID ownerId = state.allianceSpec.ownerUuid();
        if (mob.level() instanceof ServerLevel level) {
            Player player = level.getServer().getPlayerList().getPlayer(ownerId);
            if (player != null) {
                return player;
            }
        }
        return mob.level().getPlayerByUUID(ownerId);
    }

    private static boolean trySafeTeleport(Mob mob, Vec3 targetPos, double minDist, double maxDist, boolean allowWater, boolean allowAir) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos center = BlockPos.containing(targetPos);
        boolean flying = RevelEntityManager.isFlyingCapable(mob);
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = level.random.nextIntBetweenInclusive(-(int) Math.ceil(maxDist), (int) Math.ceil(maxDist));
            int dz = level.random.nextIntBetweenInclusive(-(int) Math.ceil(maxDist), (int) Math.ceil(maxDist));
            if (Math.abs(dx) < minDist && Math.abs(dz) < minDist) {
                continue;
            }
            int dy = level.random.nextIntBetweenInclusive(-1, flying ? 3 : 1);
            BlockPos candidate = center.offset(dx, dy, dz);
            if (isSafeTeleportSpot(mob, level, candidate, allowWater, allowAir && flying)) {
                mob.moveTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5, mob.getYRot(), mob.getXRot());
                mob.getNavigation().stop();
                mob.fallDistance = 0.0f;
                return true;
            }
        }
        return false;
    }

    private static boolean isSafeTeleportSpot(Mob mob, ServerLevel level, BlockPos pos, boolean allowWater, boolean allowAirSpot) {
        if (!allowAirSpot) {
            BlockState below = level.getBlockState(pos.below());
            if (!below.isSolid() && (!allowWater || below.getFluidState().isEmpty())) {
                return false;
            }
        }
        double halfW = Math.max(0.3, mob.getBbWidth() * 0.5);
        double height = Math.max(0.5, mob.getBbHeight());
        AABB box = new AABB(
                pos.getX() + 0.5 - halfW, pos.getY(), pos.getZ() + 0.5 - halfW,
                pos.getX() + 0.5 + halfW, pos.getY() + height, pos.getZ() + 0.5 + halfW
        );
        return level.noCollision(mob, box) && (allowWater || !level.containsAnyLiquid(box));
    }

    private static final class RevelSitGoal extends Goal {
        private final Mob mob;

        RevelSitGoal(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            return state != null && state.aiProfile.active() && state.aiProfile.sitting() && !mob.isVehicle();
        }

        @Override
        public void start() {
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state != null) {
                enforceSitVelocityLock(mob, state.aiProfile);
            }
        }

        @Override
        public void tick() {
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state != null) {
                enforceSitVelocityLock(mob, state.aiProfile);
            }
        }
    }

    private static final class RevelMovementGoal extends Goal {
        private final Mob mob;
        private int cooldown = 0;

        RevelMovementGoal(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (mob.isVehicle()) {
                return false;
            }
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state == null || !state.aiProfile.active() || state.aiProfile.sitting()) {
                return false;
            }
            if (mob.getTarget() != null && mob.getTarget().isAlive()) {
                return false;
            }
            MobAiProfile ai = state.aiProfile;
            if (ai.movementMode() == MobAiProfile.MovementMode.FOLLOW) {
                LivingEntity owner = resolveOwner(mob, state);
                return owner != null && owner.level() == mob.level()
                        && mob.distanceToSqr(owner) >= ai.followStartDistance() * ai.followStartDistance();
            }
            if (ai.movementMode() == MobAiProfile.MovementMode.ANCHOR || ai.movementMode() == MobAiProfile.MovementMode.WANDER) {
                double distSq = mob.distanceToSqr(ai.anchorX(), ai.anchorY(), ai.anchorZ());
                return distSq > ai.anchorRadius() * ai.anchorRadius() || (ai.movementMode() == MobAiProfile.MovementMode.WANDER && mob.getRandom().nextInt(60) == 0);
            }
            return false;
        }

        @Override
        public void tick() {
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state == null || !state.aiProfile.active()) {
                return;
            }
            MobAiProfile ai = state.aiProfile;
            if (ai.movementMode() == MobAiProfile.MovementMode.FOLLOW) {
                LivingEntity owner = resolveOwner(mob, state);
                if (owner == null || owner.level() != mob.level()) {
                    return;
                }
                mob.getLookControl().setLookAt(owner, 10.0f, mob.getMaxHeadXRot());
                double distSq = mob.distanceToSqr(owner);
                if (distSq <= ai.followStopDistance() * ai.followStopDistance()) {
                    mob.getNavigation().stop();
                    return;
                }
                if (ai.allowTeleport() && distSq >= ai.teleportStartDistance() * ai.teleportStartDistance()) {
                    if (trySafeTeleport(mob, owner.position(), ai.teleportMinDistance(), ai.teleportMaxDistance(), ai.allowWaterTeleport(), ai.allowAirTeleport())) {
                        return;
                    }
                }
                if (cooldown > 0) {
                    cooldown--;
                    return;
                }
                double speed = ai.speedModifier() * (RevelEntityManager.isFlyingCapable(mob) ? ai.flySpeedMultiplier() : 1.0);
                if (RevelEntityManager.isFlyingCapable(mob)) {
                    cooldown = mob.getBbWidth() > 1.5f ? 20 : 15;
                    mob.getMoveControl().setWantedPosition(owner.getX(), owner.getY() + 1.5, owner.getZ(), speed);
                } else {
                    boolean ok = mob.getNavigation().moveTo(owner, speed);
                    cooldown = nextMoveCooldown(mob, state, ok);
                }
            } else if (ai.movementMode() == MobAiProfile.MovementMode.ANCHOR || ai.movementMode() == MobAiProfile.MovementMode.WANDER) {
                double distSq = mob.distanceToSqr(ai.anchorX(), ai.anchorY(), ai.anchorZ());
                if (distSq > Math.max(4096.0, ai.anchorRadius() * ai.anchorRadius() * 4.0)) {
                    mob.moveTo(ai.anchorX() + 0.5, ai.anchorY(), ai.anchorZ() + 0.5);
                    mob.getNavigation().stop();
                    return;
                }
                if (distSq > ai.anchorRadius() * ai.anchorRadius()) {
                    if (cooldown-- <= 0) {
                        if (RevelEntityManager.isFlyingCapable(mob)) {
                            cooldown = mob.getBbWidth() > 1.5f ? 20 : 15;
                            mob.getMoveControl().setWantedPosition(ai.anchorX(), ai.anchorY() + 1.5, ai.anchorZ(), ai.speedModifier() * ai.flySpeedMultiplier());
                        } else {
                            boolean ok = mob.getNavigation().moveTo(ai.anchorX(), ai.anchorY(), ai.anchorZ(), ai.speedModifier());
                            cooldown = nextMoveCooldown(mob, state, ok);
                        }
                    }
                } else if (ai.movementMode() == MobAiProfile.MovementMode.WANDER && cooldown-- <= 0
                        && (RevelEntityManager.isFlyingCapable(mob) || mob.getNavigation().isDone())) {
                    double rx = ai.anchorX() + (mob.getRandom().nextDouble() * 2.0 - 1.0) * Math.max(2.0, ai.anchorRadius() * 0.75);
                    double rz = ai.anchorZ() + (mob.getRandom().nextDouble() * 2.0 - 1.0) * Math.max(2.0, ai.anchorRadius() * 0.75);
                    if (RevelEntityManager.isFlyingCapable(mob)) {
                        cooldown = 40 + mob.getRandom().nextInt(60);
                        double ry = ai.anchorY() + 1.0 + mob.getRandom().nextDouble() * 2.5;
                        mob.getMoveControl().setWantedPosition(rx, ry, rz, ai.speedModifier() * 0.8 * ai.flySpeedMultiplier());
                    } else {
                        boolean ok = mob.getNavigation().moveTo(rx, ai.anchorY(), rz, ai.speedModifier() * 0.8);
                        cooldown = ok ? (40 + mob.getRandom().nextInt(60)) : nextMoveCooldown(mob, state, false);
                    }
                }
            }
        }
    }

    private static int nextMoveCooldown(Mob mob, RevelEntityManager.EntityState state, boolean pathSuccess) {
        if (pathSuccess) {
            state.pathFailBackoffTicks = 0;
            return mob.getBbWidth() > 1.5f ? 20 : 12;
        }
        int base = mob.getBbWidth() > 1.5f ? 30 : 20;
        state.pathFailBackoffTicks = Math.min(100, Math.max(base, state.pathFailBackoffTicks * 2));
        return state.pathFailBackoffTicks;
    }

    private static boolean hasNativeAttackCapability(Mob mob) {
        if (mob instanceof RangedAttackMob
                || mob instanceof WitherBoss
                || mob instanceof EnderDragon
                || mob instanceof Warden
                || mob instanceof Creeper
                || mob instanceof Blaze
                || mob instanceof Ghast
                || mob instanceof Guardian
                || mob instanceof Shulker
                || mob instanceof Evoker
                || mob instanceof Witch
                || mob instanceof Breeze) {
            return true;
        }
        for (var wrapped : mob.goalSelector.getAvailableGoals()) {
            Goal g = wrapped.getGoal();
            if (g instanceof MeleeAttackGoal
                    || g instanceof RangedAttackGoal
                    || g instanceof RangedBowAttackGoal
                    || g instanceof RangedCrossbowAttackGoal
                    || g instanceof SwellGoal) {
                return true;
            }
        }
        return false;
    }

    private static final class RevelCombatAttackGoal extends Goal {
        private final Mob mob;
        private int attackCooldown = 0;
        private int pathCooldown = 0;

        RevelCombatAttackGoal(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (mob.isVehicle()) {
                return false;
            }
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state == null || !state.aiProfile.active() || state.aiProfile.sitting()
                    || state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE) {
                return false;
            }
            boolean forceBowOverride = state.aiProfile.preferRangedAttack()
                    && mob.getMainHandItem().getItem() instanceof BowItem
                    && !(mob instanceof RangedAttackMob);
            if (hasNativeAttackCapability(mob) && !forceBowOverride) {
                return false;
            }
            LivingEntity target = mob.getTarget();
            return target != null && target.isAlive() && !RevelEntityManager.areEntitiesAllied(mob, target);
        }

        @Override
        public boolean canContinueToUse() {
            if (!canUse()) {
                return false;
            }
            LivingEntity target = mob.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state != null && state.aiProfile.movementMode() == MobAiProfile.MovementMode.ANCHOR) {
                double maxLeash = state.aiProfile.anchorRadius() + 10.0;
                if (target.distanceToSqr(state.aiProfile.anchorX(), state.aiProfile.anchorY(), state.aiProfile.anchorZ()) > maxLeash * maxLeash) {
                    mob.setTarget(null);
                    return false;
                }
            }
            return true;
        }

        @Override
        public void stop() {
            mob.getNavigation().stop();
            mob.stopUsingItem();
            mob.setAggressive(false);
        }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            if (target == null || !target.isAlive()) {
                mob.setTarget(null);
                return;
            }
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state == null) {
                return;
            }
            MobAiProfile ai = state.aiProfile;
            mob.getLookControl().setLookAt(target, 30.0f, 30.0f);
            double distSq = mob.distanceToSqr(target);

            if (ai.preferRangedAttack() && mob.getMainHandItem().getItem() instanceof BowItem) {
                if (distSq <= 256.0 && mob.hasLineOfSight(target)) {
                    mob.getNavigation().stop();
                    if (attackCooldown <= 0) {
                        shootManagedArrow(mob, target);
                        attackCooldown = Math.max(15, ai.meleeCooldownTicks());
                    }
                } else if (pathCooldown-- <= 0) {
                    if (RevelEntityManager.isFlyingCapable(mob)) {
                        pathCooldown = mob.getBbWidth() > 1.5f ? 20 : 12;
                        mob.getMoveControl().setWantedPosition(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), ai.speedModifier() * ai.flySpeedMultiplier());
                    } else {
                        boolean ok = mob.getNavigation().moveTo(target, ai.speedModifier());
                        pathCooldown = nextMoveCooldown(mob, state, ok);
                    }
                }
                if (attackCooldown > 0) {
                    attackCooldown--;
                }
                return;
            }

            double reach = Math.max(2.0, mob.getBbWidth() * 1.5 + target.getBbWidth() * 0.5 + 0.8);
            if (distSq <= reach * reach) {
                mob.getNavigation().stop();
                if (attackCooldown <= 0) {
                    attackCooldown = ai.meleeCooldownTicks();
                    mob.swing(InteractionHand.MAIN_HAND);
                    if (mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                        mob.doHurtTarget(target);
                    } else if (ai.meleeAttackDamageFallback() > 0.0) {
                        target.hurt(mob.damageSources().mobAttack(mob), (float) ai.meleeAttackDamageFallback());
                    }
                }
            } else if (pathCooldown-- <= 0) {
                if (RevelEntityManager.isFlyingCapable(mob)) {
                    pathCooldown = mob.getBbWidth() > 1.5f ? 20 : 10;
                    mob.getMoveControl().setWantedPosition(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), ai.speedModifier() * ai.flySpeedMultiplier());
                } else {
                    boolean ok = mob.getNavigation().moveTo(target, ai.speedModifier());
                    pathCooldown = nextMoveCooldown(mob, state, ok);
                }
            }
            if (attackCooldown > 0) {
                attackCooldown--;
            }
        }

        private static void shootManagedArrow(Mob mob, LivingEntity target) {
            ItemStack bow = mob.getMainHandItem();
            ItemStack ammo = mob.getProjectile(bow);
            AbstractArrow arrow = ProjectileUtil.getMobArrow(mob, ammo.isEmpty() ? new ItemStack(Items.ARROW) : ammo, 1.0f, bow);
            double dx = target.getX() - mob.getX();
            double dy = target.getY(0.3333333) - arrow.getY();
            double dz = target.getZ() - mob.getZ();
            double horiz = Math.sqrt(dx * dx + dz * dz);
            arrow.shoot(dx, dy + horiz * 0.2, dz, 1.6f, 4.0f);
            mob.playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 1.0f / (mob.getRandom().nextFloat() * 0.4f + 0.8f));
            mob.level().addFreshEntity(arrow);
        }
    }

    private static final class RevelManagedTargetGoal extends TargetGoal {
        private LivingEntity pendingTarget;
        private int scanCooldown = 0;

        RevelManagedTargetGoal(Mob mob) {
            super(mob, false);
        }

        @Override
        public boolean canUse() {
            RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
            if (state == null || !state.aiProfile.active() || state.aiProfile.sitting()) {
                return false;
            }
            MobAiProfile ai = state.aiProfile;
            if (ai.combatStance() == MobAiProfile.CombatStance.PASSIVE) {
                return false;
            }
            if (mob.getTarget() != null && mob.getTarget().isAlive() && !RevelEntityManager.areEntitiesAllied(mob, mob.getTarget())) {
                return false;
            }
            LivingEntity owner = resolveOwner(mob, state);

            // 1. Retaliate against direct attacker (fresh within 100 ticks)
            if (ai.retaliateWhenHurt()) {
                LivingEntity attacker = mob.getLastHurtByMob();
                if (attacker != null && (mob.tickCount - mob.getLastHurtByMobTimestamp()) <= 100 && isValidTarget(attacker, ai)) {
                    pendingTarget = attacker;
                    return true;
                }
            }

            // 2. Defend owner or assist owner's strike (fresh within 100 ticks, within 24 blocks)
            if (owner != null && owner.level() == mob.level() && mob.distanceToSqr(owner) <= 576.0) {
                LivingEntity ownerHurtBy = owner.getLastHurtByMob();
                if (ownerHurtBy != null && (owner.tickCount - owner.getLastHurtByMobTimestamp()) <= 100 && isValidTarget(ownerHurtBy, ai)) {
                    pendingTarget = ownerHurtBy;
                    return true;
                }
                if (ai.combatStance() == MobAiProfile.CombatStance.ASSIST || ai.combatStance() == MobAiProfile.CombatStance.AGGRESSIVE) {
                    LivingEntity ownerAttacked = owner.getLastHurtMob();
                    if (ownerAttacked != null && (owner.tickCount - owner.getLastHurtMobTimestamp()) <= 100 && isValidTarget(ownerAttacked, ai)) {
                        pendingTarget = ownerAttacked;
                        return true;
                    }
                }
            }

            // 3. Defend co-owned allied mobs within 16 blocks
            if (ai.defendAllies() && state.allianceSpec.ownerUuid() != null && scanCooldown <= 0) {
                List<Mob> nearby = mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(16.0));
                for (Mob ally : nearby) {
                    if (ally == mob) {
                        continue;
                    }
                    UUID allyOwner = RevelEntityManager.getManagedOwnerUuid(ally);
                    if (state.allianceSpec.ownerUuid().equals(allyOwner)) {
                        LivingEntity threat = ally.getLastHurtByMob();
                        if (isValidTarget(threat, ai)) {
                            pendingTarget = threat;
                            return true;
                        }
                    }
                }
            }

            // 4. Aggressive scan for untamed hostiles
            if (ai.combatStance() == MobAiProfile.CombatStance.AGGRESSIVE && scanCooldown-- <= 0) {
                scanCooldown = 12;
                double radius = ai.movementMode() == MobAiProfile.MovementMode.ANCHOR ? ai.anchorRadius() : 16.0;
                Vec3 center = ai.movementMode() == MobAiProfile.MovementMode.ANCHOR
                        ? new Vec3(ai.anchorX(), ai.anchorY(), ai.anchorZ())
                        : mob.position();
                AABB box = new AABB(center, center).inflate(radius);
                List<LivingEntity> candidates = mob.level().getEntitiesOfClass(LivingEntity.class, box);
                LivingEntity closest = null;
                double bestDist = Double.MAX_VALUE;
                for (LivingEntity cand : candidates) {
                    if (!(cand instanceof Enemy) || !isValidTarget(cand, ai)) {
                        continue;
                    }
                    double d = mob.distanceToSqr(cand);
                    if (d < bestDist) {
                        bestDist = d;
                        closest = cand;
                    }
                }
                if (closest != null) {
                    pendingTarget = closest;
                    return true;
                }
            }
            return false;
        }

        private boolean isValidTarget(LivingEntity target, MobAiProfile ai) {
            if (target == null || !target.isAlive() || target == mob) {
                return false;
            }
            if (RevelEntityManager.areEntitiesAllied(mob, target)) {
                return false;
            }
            if (target instanceof Mob tm && tm.isNoAi()) {
                return false;
            }
            if (ai.movementMode() == MobAiProfile.MovementMode.ANCHOR) {
                double maxLeash = ai.anchorRadius() + 10.0;
                if (target.distanceToSqr(ai.anchorX(), ai.anchorY(), ai.anchorZ()) > maxLeash * maxLeash) {
                    return false;
                }
            }
            return mob.canAttack(target);
        }

        @Override
        public void start() {
            mob.setTarget(pendingTarget);
            super.start();
        }
    }
}
