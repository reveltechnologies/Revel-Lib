package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.api.entity.MobAiProfile;
import com.reveltechnologies.revel_lib.neoforge.RevelBossBarAccessor;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherBoss.class)
public abstract class RevelWitherBossMixin implements RevelBossBarAccessor {

    @Shadow
    @Final
    private ServerBossEvent bossEvent;

    @Shadow
    @Final
    private int[] idleHeadUpdates;

    @Shadow
    private int destroyBlocksTick;

    @Override
    public ServerBossEvent revel$getBossEvent() {
        return this.bossEvent;
    }

    @Inject(method = "setAlternativeTarget", at = @At("HEAD"), cancellable = true)
    private void revel$filterAlternativeTarget(int head, int targetId, CallbackInfo ci) {
        if (targetId <= 0) {
            return;
        }
        WitherBoss self = (WitherBoss) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state == null || !state.allianceSpec.active()) {
            return;
        }
        if (state.aiProfile.active() && (state.aiProfile.sitting() || state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE)) {
            ci.cancel();
            return;
        }
        if (state.allianceSpec.disableHostileTargeting()) {
            net.minecraft.world.entity.LivingEntity mainTarget = self.getTarget();
            if (mainTarget == null || !mainTarget.isAlive() || targetId != mainTarget.getId()) {
                ci.cancel();
                return;
            }
        }
        Entity candidate = self.level().getEntity(targetId);
        if (candidate != null && RevelEntityManager.areEntitiesAllied(self, candidate)) {
            ci.cancel();
        }
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"))
    private void revel$suppressIdleWitherHeads(CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state == null || !state.allianceSpec.active() || !state.allianceSpec.suppressIdleHostileActions()) {
            return;
        }
        idleHeadUpdates[0] = 0;
        idleHeadUpdates[1] = 0;
        destroyBlocksTick = 0;
        boolean passiveOrSit = state.aiProfile.active()
                && (state.aiProfile.sitting() || state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE);
        if (passiveOrSit) {
            self.setAlternativeTarget(0, 0);
            self.setAlternativeTarget(1, 0);
            self.setAlternativeTarget(2, 0);
        } else {
            net.minecraft.world.entity.LivingEntity mainTarget = self.getTarget();
            boolean hasValidMain = mainTarget != null && mainTarget.isAlive() && !RevelEntityManager.areEntitiesAllied(self, mainTarget);
            int allowedId = hasValidMain ? mainTarget.getId() : 0;
            for (int head = 1; head <= 2; head++) {
                int tid = self.getAlternativeTarget(head);
                if (tid > 0 && tid != allowedId) {
                    if (state.allianceSpec.disableHostileTargeting()) {
                        self.setAlternativeTarget(head, 0);
                    } else {
                        Entity t = self.level().getEntity(tid);
                        if (t == null || RevelEntityManager.areEntitiesAllied(self, t)) {
                            self.setAlternativeTarget(head, 0);
                        }
                    }
                }
            }
        }
    }
}
