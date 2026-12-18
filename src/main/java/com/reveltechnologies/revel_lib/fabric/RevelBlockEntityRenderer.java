package com.reveltechnologies.revel_lib.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reveltechnologies.revel_lib.api.render.BlockEntityRenderer;
import com.reveltechnologies.revel_lib.api.render.PartTransform;
import com.reveltechnologies.revel_lib.api.render.RenderCommand;
import net.fabricmc.fabric.api.client.model.BakedModelManagerHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class RevelBlockEntityRenderer implements net.minecraft.client.renderer.blockentity.BlockEntityRenderer<RevelBlockEntity> {
    private final BlockEntityRenderer delegate;

    public RevelBlockEntityRenderer(BlockEntityRenderer delegate) {
        this.delegate = delegate;
    }

    @Override
    public void render(
            RevelBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }
        List<RenderCommand> commands = new ArrayList<>();
        delegate.render(
                blockEntity.getInstance(),
                new FabricWorldAccess(level),
                FabricTypeConverters.fromBlockPos(blockEntity.getBlockPos()),
                partialTick,
                commands
        );
        Minecraft mc = Minecraft.getInstance();
        for (RenderCommand cmd : commands) {
            BakedModel model = BakedModelManagerHelper.getModel(
                    mc.getModelManager(),
                    FabricTypeConverters.toResourceLocation(cmd.modelId())
            );
            if (model == null) {
                continue;
            }
            PartTransform t = cmd.transform();
            poseStack.pushPose();
            poseStack.translate(t.translateX(), t.translateY(), t.translateZ());
            poseStack.translate(t.pivotX(), t.pivotY(), t.pivotZ());
            if (t.rotXDegrees() != 0f) {
                poseStack.mulPose(Axis.XP.rotationDegrees(t.rotXDegrees()));
            }
            if (t.rotYDegrees() != 0f) {
                poseStack.mulPose(Axis.YP.rotationDegrees(t.rotYDegrees()));
            }
            if (t.rotZDegrees() != 0f) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(t.rotZDegrees()));
            }
            poseStack.scale(t.scaleX(), t.scaleY(), t.scaleZ());
            poseStack.translate(-t.pivotX(), -t.pivotY(), -t.pivotZ());

            float r = ((cmd.tintRgb() >> 16) & 0xFF) / 255.0f;
            float g = ((cmd.tintRgb() >> 8) & 0xFF) / 255.0f;
            float b = (cmd.tintRgb() & 0xFF) / 255.0f;
            int light = cmd.fullBright() ? LightTexture.FULL_BRIGHT : packedLight;

            mc.getBlockRenderer().getModelRenderer().renderModel(
                    poseStack.last(),
                    bufferSource.getBuffer(RenderType.cutout()),
                    blockEntity.getBlockState(),
                    model,
                    r, g, b,
                    light,
                    packedOverlay
            );
            poseStack.popPose();
        }
    }
}
