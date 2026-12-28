package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.api.entity.MobAiProfile;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import com.reveltechnologies.revel_lib.neoforge.RevelMobAiController;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EnderDragon.class)
public abstract class RevelEnderDragonMixin {

    @Inject(method = "knockBack", at = @At("HEAD"), cancellable = true)
    private void revel$preventAlliedKnockBack(ServerLevel level, List<Entity> entities, CallbackInfo ci) {
        EnderDragon self = (EnderDragon) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state == null || !state.allianceSpec.active()) {
            return;
        }
        if (state.aiProfile.active() && (state.aiProfile.sitting() || state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE)) {
            ci.cancel();
            return;
        }
        entities.removeIf(e -> RevelEntityManager.areEntitiesAllied(self, e));
    }

    @Inject(method = "hurt(Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
    private void revel$preventAlliedDragonHurt(List<Entity> entities, CallbackInfo ci) {
        EnderDragon self = (EnderDragon) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state == null || !state.allianceSpec.active()) {
            return;
        }
        if (state.aiProfile.active() && (state.aiProfile.sitting() || state.aiProfile.combatStance() == MobAiProfile.CombatStance.PASSIVE)) {
            ci.cancel();
            return;
        }
        entities.removeIf(e -> RevelEntityManager.areEntitiesAllied(self, e));
    }

    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true)
    private void revel$dragonCanAttack(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (!RevelMobAiController.canAttack(self, target)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "checkWalls(Lnet/minecraft/world/phys/AABB;)Z", at = @At("HEAD"), cancellable = true)
    private void revel$preventWallBreaking(AABB box, CallbackInfoReturnable<Boolean> cir) {
        EnderDragon self = (EnderDragon) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state != null && state.allianceSpec.active()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void revel$managedDragonAiStepPre(CallbackInfo ci) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state != null && state.aiProfile.active()) {
            if (self.getPhaseManager().getCurrentPhase().getPhase() != EnderDragonPhase.HOVERING) {
                self.getPhaseManager().setPhase(EnderDragonPhase.HOVERING);
            }
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void revel$managedDragonAiStepPost(CallbackInfo ci) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (self.level().isClientSide() || self.isVehicle()) {
            return;
        }
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state != null && state.aiProfile.active() && state.aiProfile.sitting()) {
            var mov = self.getDeltaMovement();
            double vy = (state.aiProfile.lowerToGroundWhenSitting() && !self.onGround()) ? -0.05 : 0.0;
            self.setDeltaMovement(mov.x * 0.5, vy, mov.z * 0.5);
        }
    }
}
