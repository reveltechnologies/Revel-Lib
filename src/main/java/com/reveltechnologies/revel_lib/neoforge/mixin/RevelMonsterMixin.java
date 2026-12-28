package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Monster.class)
public abstract class RevelMonsterMixin {

    @Inject(method = "isPreventingPlayerRest", at = @At("HEAD"), cancellable = true)
    private void revel$isPreventingPlayerRest(Player player, CallbackInfoReturnable<Boolean> cir) {
        Monster self = (Monster) (Object) this;
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(self);
        if (state != null && state.allianceSpec.active() && state.allianceSpec.preventSleepBlocking()) {
            cir.setReturnValue(false);
        }
    }
}
