package com.reveltechnologies.revel_lib.neoforge.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reveltechnologies.revel_lib.neoforge.NeoForgeTypeConverters;
import com.reveltechnologies.revel_lib.neoforge.RevelEntityManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragonRenderer.class)
public abstract class RevelEnderDragonRendererMixin {

    @Unique
    private static final ThreadLocal<EnderDragon> REVEL$CURRENT_DRAGON = new ThreadLocal<>();

    @Inject(
            method = "render(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD")
    )
    private void revel$beforeRender(EnderDragon entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        REVEL$CURRENT_DRAGON.set(entity);
    }

    @ModifyArg(
            method = "render(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 0
    )
    private RenderType revel$modifyDragonEyesRenderType(RenderType original) {
        EnderDragon dragon = REVEL$CURRENT_DRAGON.get();
        if (dragon != null && original.toString().contains("dragon_eyes.png")) {
            RevelEntityManager.ClientVisualState state = RevelEntityManager.getClientVisualState(dragon.getId());
            if (state != null && state.visualProfile().active() && state.visualProfile().eyeOverlayTexture() != null) {
                return RenderType.eyes(NeoForgeTypeConverters.toResourceLocation(state.visualProfile().eyeOverlayTexture()));
            }
        }
        return original;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN")
    )
    private void revel$afterRender(EnderDragon entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        REVEL$CURRENT_DRAGON.remove();
    }
}
