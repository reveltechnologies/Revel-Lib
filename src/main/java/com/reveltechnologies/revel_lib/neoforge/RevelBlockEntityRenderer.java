package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reveltechnologies.revel_lib.api.render.BlockEntityRenderer;
import com.reveltechnologies.revel_lib.api.render.PartTransform;
import com.reveltechnologies.revel_lib.api.render.RenderCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class RevelBlockEntityRenderer implements net.minecraft.client.renderer.blockentity.BlockEntityRenderer<RevelBlockEntity> {
    private final BlockEntityRenderer delegate;
    private final HumanoidModel<LivingEntity> innerArmorModel;
    private final HumanoidModel<LivingEntity> outerArmorModel;
    private final HumanoidModel<LivingEntity> visorArmorModel;

    public RevelBlockEntityRenderer(BlockEntityRendererProvider.Context ctx, BlockEntityRenderer delegate) {
        this.delegate = delegate;
        this.innerArmorModel = new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        this.outerArmorModel = new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        this.innerArmorModel.young = false;
        this.outerArmorModel.young = false;
        this.visorArmorModel = RevelNeoForgeClient.createVisorArmorModel();
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(RevelBlockEntity blockEntity) {
        return new net.minecraft.world.phys.AABB(blockEntity.getBlockPos()).inflate(0.5, 1.5, 0.5);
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

            if (cmd.kind() == RenderCommand.Kind.ARMOR_PIECE) {
                Item item = BuiltInRegistries.ITEM.get(NeoForgeTypeConverters.toResourceLocation(cmd.modelId()));
                if (item != null) {
                    ItemStack stack = new ItemStack(item);
                    EquipmentSlot mcSlot = cmd.equipmentSlot() != null
                            ? NeoForgeTypeConverters.toEquipmentSlot(cmd.equipmentSlot())
                            : EquipmentSlot.HEAD;
                    if (item instanceof ArmorItem armorItem) {
                        boolean isVisor = armorItem instanceof RevelArmorItem rai
                                && rai.settings().wearable() != null
                                && rai.settings().wearable().slot() == com.reveltechnologies.revel_lib.api.item.EquipmentSlot.HEAD
                                && rai.settings().wearable().emissive()
                                && mcSlot == EquipmentSlot.HEAD;
                        boolean isInner = (mcSlot == EquipmentSlot.LEGS);
                        HumanoidModel<LivingEntity> model = isVisor ? visorArmorModel : (isInner ? innerArmorModel : outerArmorModel);
                        model.young = false;
                        model.setAllVisible(false);
                        if (isVisor) {
                            model.head.loadPose(PartPose.ZERO);
                            model.head.visible = true;
                        } else {
                            switch (mcSlot) {
                                case HEAD -> {
                                    model.head.visible = true;
                                    model.hat.visible = true;
                                }
                                case CHEST -> {
                                    model.body.visible = true;
                                    model.rightArm.visible = true;
                                    model.leftArm.visible = true;
                                }
                                case LEGS -> {
                                    model.body.visible = true;
                                    model.rightLeg.visible = true;
                                    model.leftLeg.visible = true;
                                }
                                case FEET -> {
                                    model.rightLeg.visible = true;
                                    model.leftLeg.visible = true;
                                }
                                default -> {
                                }
                            }
                        }
                        int armorLight = isVisor ? LightTexture.FULL_BRIGHT : light;

                        float sx = t.scaleX() * 0.9375f;
                        float sy = t.scaleY() * 0.9375f;
                        float sz = t.scaleZ() * 0.9375f;
                        poseStack.translate(t.translateX(), t.translateY() + 1.501 * sy, t.translateZ());
                        if (t.rotYDegrees() != 0f) {
                            poseStack.mulPose(Axis.YP.rotationDegrees(t.rotYDegrees()));
                        }
                        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f));
                        poseStack.scale(sx, sy, sz);

                        for (ArmorMaterial.Layer layer : armorItem.getMaterial().value().layers()) {
                            ResourceLocation tex = armorItem.getArmorTexture(stack, null, mcSlot, layer, isInner);
                            if (tex == null) {
                                tex = layer.texture(isInner);
                            }
                            int color = layer.dyeable() ? (0xFF000000 | DyedItemColor.getOrDefault(stack, 0xFFA06540)) : 0xFFFFFFFF;
                            VertexConsumer vc = bufferSource.getBuffer(RenderType.armorCutoutNoCull(tex));
                            model.renderToBuffer(poseStack, vc, armorLight, OverlayTexture.NO_OVERLAY, color);
                        }
                    } else if (mcSlot == EquipmentSlot.HEAD) {
                        float sy = t.scaleY() * 0.9375f;
                        poseStack.translate(t.translateX(), t.translateY() + 1.75 * sy, t.translateZ());
                        if (t.rotYDegrees() != 0f) {
                            poseStack.mulPose(Axis.YP.rotationDegrees(t.rotYDegrees()));
                        }
                        poseStack.scale(0.625f * t.scaleX(), 0.625f * t.scaleY(), 0.625f * t.scaleZ());
                        mc.getItemRenderer().renderStatic(
                                stack,
                                ItemDisplayContext.HEAD,
                                light,
                                packedOverlay,
                                poseStack,
                                bufferSource,
                                level,
                                0
                        );
                    }
                }
            } else if (cmd.kind() == RenderCommand.Kind.ITEM) {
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
                    float alpha = Math.max(0.0f, Math.min(1.0f, cmd.alpha()));
                    RenderType rt = alpha < 0.99f ? RenderType.translucent() : RenderType.cutout();
                    renderTintedModel(
                            poseStack.last(),
                            bufferSource.getBuffer(rt),
                            blockEntity.getBlockState(),
                            model,
                            r, g, b, alpha,
                            light,
                            packedOverlay,
                            cmd.fullBright()
                    );
                }
            }
            poseStack.popPose();
        }
    }

    private static void renderTintedModel(
            PoseStack.Pose pose,
            VertexConsumer vc,
            BlockState state,
            BakedModel model,
            float r, float g, float b, float alpha,
            int light,
            int packedOverlay,
            boolean fullBright
    ) {
        RandomSource random = RandomSource.create(42L);
        for (Direction dir : Direction.values()) {
            random.setSeed(42L);
            for (BakedQuad quad : model.getQuads(state, dir, random)) {
                float shade = (!fullBright && quad.isShade()) ? faceShade(quad.getDirection()) : 1.0f;
                vc.putBulkData(pose, quad, r * shade, g * shade, b * shade, alpha, light, packedOverlay);
            }
        }
        random.setSeed(42L);
        for (BakedQuad quad : model.getQuads(state, null, random)) {
            float shade = (!fullBright && quad.isShade()) ? faceShade(quad.getDirection()) : 1.0f;
            vc.putBulkData(pose, quad, r * shade, g * shade, b * shade, alpha, light, packedOverlay);
        }
    }

    private static float faceShade(Direction dir) {
        if (dir == null) {
            return 1.0f;
        }
        return switch (dir) {
            case UP -> 1.0f;
            case NORTH, SOUTH -> 0.8f;
            case EAST, WEST -> 0.6f;
            case DOWN -> 0.5f;
        };
    }
}
