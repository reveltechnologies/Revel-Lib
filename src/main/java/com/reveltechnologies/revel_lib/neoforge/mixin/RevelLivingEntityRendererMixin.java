package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class RevelLivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {

    @Shadow
    protected M model;

    @Unique
    private boolean revel$shouldForceSitPose(LivingEntity entity) {
        if (entity.isPassenger()) {
            return false;
        }
        RevelEntityManager.ClientVisualState state = RevelEntityManager.getClientVisualState(entity.getId());
        return state != null && state.visualProfile().active() && state.visualProfile().forceSittingPose();
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD")
    )
    private void revel$freezeWalkAnimIfSitting(LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (revel$shouldForceSitPose(entity)) {
            entity.walkAnimation.setSpeed(0.0f);
        }
    }

    @ModifyVariable(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("STORE"),
            ordinal = 0
    )
    private boolean revel$modifyShouldSit(boolean shouldSit, LivingEntity entity) {
        if (!shouldSit && (this.model instanceof HumanoidModel<?> || this.model instanceof IllagerModel<?>) && revel$shouldForceSitPose(entity)) {
            return true;
        }
        return shouldSit;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER)
    )
    private void revel$applySittingOffset(LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if ((this.model instanceof HumanoidModel<?> || this.model instanceof IllagerModel<?>) && revel$shouldForceSitPose(entity)) {
            RevelEntityManager.ClientVisualState state = RevelEntityManager.getClientVisualState(entity.getId());
            float offset = state != null && state.visualProfile().modelYOffset() > 0f
                    ? state.visualProfile().modelYOffset()
                    : 0.45f;
            poseStack.translate(0.0, -offset, 0.0);
        }
    }
}
