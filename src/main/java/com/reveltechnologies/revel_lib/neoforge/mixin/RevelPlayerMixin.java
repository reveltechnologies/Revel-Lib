package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.api.entity.MountControlProfile;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class RevelPlayerMixin {

    @Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true)
    private void revel$preventMidAirOrSwimSneakDismount(CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;
        Entity vehicle = self.getVehicle();
        if (!(vehicle instanceof Mob mob)) {
            return;
        }
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(mob);
        if (state == null || !state.mountProfile.enabled()) {
            return;
        }
        MountControlProfile mount = state.mountProfile;
        boolean flying = mount.allowFlying() && (mount.activeMode() == MountControlProfile.MountMode.FLIGHT
                || (RevelEntityManager.isFlyingCapable(mob) && !mount.allowModeSwitch()));
        boolean swimming = mob.isInWater() && mount.allowSwimming()
                && (mount.activeMode() == MountControlProfile.MountMode.SWIM
                || RevelEntityManager.isAquaticCapable(mob)
                || mob.isUnderWater());
        if ((flying && !mob.onGround()) || (swimming && !mob.onGround())) {
            cir.setReturnValue(false);
        }
    }
}
