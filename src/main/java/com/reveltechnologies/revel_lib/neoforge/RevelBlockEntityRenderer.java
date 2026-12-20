package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reveltechnologies.revel_lib.api.render.BlockEntityRenderer;
import com.reveltechnologies.revel_lib.api.render.PartTransform;
import com.reveltechnologies.revel_lib.api.render.RenderCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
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
                new NeoForgeWorldAccess(level),
                NeoForgeTypeConverters.fromBlockPos(blockEntity.getBlockPos()),
                partialTick,
                commands
        );
        Minecraft mc = Minecraft.getInstance();
        for (RenderCommand cmd : commands) {
            PartTransform t = cmd.transform();
            poseStack.pushPose();
            int light = cmd.fullBright() ? LightTexture.FULL_BRIGHT : packedLight;

            if (cmd.kind() == RenderCommand.Kind.ITEM || cmd.kind() == RenderCommand.Kind.ARMOR_PIECE) {
                poseStack.translate(t.translateX(), t.translateY(), t.translateZ());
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

                Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(cmd.modelId()));
                if (item != null) {
                    mc.getItemRenderer().renderStatic(
                            new ItemStack(item),
                            ItemDisplayContext.FIXED,
                            light,
                            packedOverlay,
                            poseStack,
                            bufferSource,
                            level,
                            0
                    );
                }
            } else {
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

                BakedModel model = mc.getModelManager().getModel(
                        ModelResourceLocation.standalone(NeoForgeTypeConverters.toResourceLocation(cmd.modelId()))
                );
                if (model != null) {
                    float r = ((cmd.tintRgb() >> 16) & 0xFF) / 255.0f;
                    float g = ((cmd.tintRgb() >> 8) & 0xFF) / 255.0f;
                    float b = (cmd.tintRgb() & 0xFF) / 255.0f;
                    RenderType rt = cmd.alpha() < 0.99f ? RenderType.translucent() : RenderType.cutout();
                    mc.getBlockRenderer().getModelRenderer().renderModel(
                            poseStack.last(),
                            bufferSource.getBuffer(rt),
                            blockEntity.getBlockState(),
                            model,
                            r, g, b,
                            light,
                            packedOverlay
                    );
                }
            }
            poseStack.popPose();
        }
    }
}
