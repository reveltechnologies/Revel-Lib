package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(EndDragonFight.class)
public abstract class RevelEnderDragonFightMixin {

    @Shadow
    @Final
    private ServerBossEvent dragonEvent;

    @Shadow
    private UUID dragonUUID;

    @Inject(method = "createNewDragon", at = @At("RETURN"))
    private void revel$onCreateNewDragon(CallbackInfoReturnable<EnderDragon> cir) {
        EnderDragon dragon = cir.getReturnValue();
        if (dragon == null) {
            return;
        }
        RevelEntityManager.EntityState state = RevelEntityManager.getStateIfPresent(dragon);
        if (state != null && state.visualProfile.active() && state.visualProfile.hideBossBar()) {
            dragon.setDragonFight(null);
            this.dragonUUID = null;
            if (this.dragonEvent != null) {
                this.dragonEvent.setVisible(false);
                this.dragonEvent.removeAllPlayers();
            }
        }
    }
}
