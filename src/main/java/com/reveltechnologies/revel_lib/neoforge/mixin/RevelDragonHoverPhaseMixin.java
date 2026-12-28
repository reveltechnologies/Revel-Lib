package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.api.entity.MobAiProfile;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DragonHoverPhase.class)
public abstract class RevelDragonHoverPhaseMixin extends AbstractDragonPhaseInstance {

    public RevelDragonHoverPhaseMixin(EnderDragon dragon) {
        super(dragon);
    }

    @Inject(method = "getFlyTargetLocation", at = @At("HEAD"), cancellable = true)
    private void revel$getFlyTargetLocation(CallbackInfoReturnable<Vec3> cir) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(this.dragon);
        if (state == null || !state.aiProfile.active()) {
            return;
        }
        MobAiProfile ai = state.aiProfile;
        if (ai.sitting()) {
            cir.setReturnValue(this.dragon.position());
            return;
        }
        LivingEntity target = this.dragon.getTarget();
        if (target != null && target.isAlive() && !RevelEntityManager.areEntitiesAllied(this.dragon, target)) {
            cir.setReturnValue(new Vec3(target.getX(), target.getY() + 2.5, target.getZ()));
            return;
        }
        if (ai.movementMode() == MobAiProfile.MovementMode.FOLLOW && state.allianceSpec.ownerUuid() != null && this.dragon.level() instanceof ServerLevel sl) {
            Player owner = sl.getServer().getPlayerList().getPlayer(state.allianceSpec.ownerUuid());
            if (owner != null && owner.level() == sl) {
                cir.setReturnValue(new Vec3(owner.getX(), owner.getY() + 3.5, owner.getZ()));
                return;
            }
        }
        if (ai.movementMode() == MobAiProfile.MovementMode.ANCHOR || ai.movementMode() == MobAiProfile.MovementMode.WANDER) {
            cir.setReturnValue(new Vec3(ai.anchorX(), ai.anchorY() + 3.5, ai.anchorZ()));
            return;
        }
        cir.setReturnValue(this.dragon.position());
    }

    @Inject(method = "isSitting", at = @At("HEAD"), cancellable = true)
    private void revel$isSitting(CallbackInfoReturnable<Boolean> cir) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(this.dragon);
        if (state != null && state.aiProfile.active()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getFlySpeed", at = @At("HEAD"), cancellable = true)
    private void revel$getFlySpeed(CallbackInfoReturnable<Float> cir) {
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(this.dragon);
        if (state != null && state.aiProfile.active() && this.dragon.getTarget() != null) {
            cir.setReturnValue((float) (1.25 * state.aiProfile.flySpeedMultiplier()));
        }
    }
}
