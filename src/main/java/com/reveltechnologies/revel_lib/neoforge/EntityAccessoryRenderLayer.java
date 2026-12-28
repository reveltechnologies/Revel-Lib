package com.reveltechnologies.revel_lib.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reveltechnologies.revel_lib.api.entity.EntityVisualProfile;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.function.Function;

public final class EntityAccessoryRenderLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation DEFAULT_BAND_TEX = ResourceLocation.withDefaultNamespace("textures/block/white_wool.png");
    private static final Function<EntityModel<?>, ModelPart> NO_PART = m -> null;

    private static final ClassValue<Function<EntityModel<?>, ModelPart>> HEAD_PART_RESOLVER = new ClassValue<>() {
        @Override
        protected Function<EntityModel<?>, ModelPart> computeValue(Class<?> type) {
            for (String fieldName : new String[]{"head", "neck", "body", "root"}) {
                Field f = findField(type, fieldName);
                if (f != null && ModelPart.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return model -> {
                        try {
                            return (ModelPart) f.get(model);
                        } catch (IllegalAccessException ignored) {
                            return null;
                        }
                    };
                }
            }
            return NO_PART;
        }
    };

    public EntityAccessoryRenderLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        RevelEntityManager.ClientVisualState state = RevelEntityManager.getClientVisualState(entity.getId());
        if (state == null || state.visualProfile() == null) {
            return;
        }
        EntityVisualProfile profile = state.visualProfile();
        if (!profile.active() || !profile.renderAccessoryBand() || entity.isInvisible()) {
            return;
        }

        ModelPart anchor = resolveAnchorPart(getParentModel());
        if (anchor == null) {
            return;
        }

        poseStack.pushPose();
        anchor.translateAndRotate(poseStack);

        poseStack.translate(0.0f, profile.bandYOffset(), profile.bandZOffset());
        if (profile.bandPitchDeg() != 0.0f) poseStack.mulPose(Axis.XP.rotationDegrees(profile.bandPitchDeg()));
        if (profile.bandYawDeg() != 0.0f) poseStack.mulPose(Axis.YP.rotationDegrees(profile.bandYawDeg()));
        if (profile.bandRollDeg() != 0.0f) poseStack.mulPose(Axis.ZP.rotationDegrees(profile.bandRollDeg()));
        float s = profile.bandSizeMultiplier();
        poseStack.scale(s, s, s);

        ResourceLocation tex = profile.bandTexture() != null
                ? NeoForgeTypeConverters.toResourceLocation(profile.bandTexture())
                : DEFAULT_BAND_TEX;

        int argb = 0xFF000000 | (profile.bandColorRgb() & 0xFFFFFF);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));
        renderBandCuboid(poseStack, vc, packedLight, argb, -0.26f, -0.05f, -0.26f, 0.52f, 0.12f, 0.52f);

        if (profile.hasGlint()) {
            VertexConsumer glint = buffer.getBuffer(RenderType.entityGlint());
            renderBandCuboid(poseStack, glint, packedLight, 0xFFFFFFFF, -0.262f, -0.052f, -0.262f, 0.524f, 0.124f, 0.524f);
        }

        if (profile.renderBadge()) {
            int badgeArgb = 0xFF000000 | (profile.badgeColorRgb() & 0xFFFFFF);
            renderBandCuboid(poseStack, vc, packedLight, badgeArgb, -0.06f, 0.04f, -0.30f, 0.12f, 0.10f, 0.05f);
        }

        poseStack.popPose();
    }

    private static ModelPart resolveAnchorPart(EntityModel<?> model) {
        if (model instanceof HumanoidModel<?> h) {
            return h.head;
        }
        if (model instanceof QuadrupedModel<?> q) {
            return HEAD_PART_RESOLVER.get(q.getClass()).apply(q);
        }
        if (model instanceof HierarchicalModel<?> h) {
            Optional<ModelPart> part = h.getAnyDescendantWithName("head");
            if (part.isPresent()) {
                return part.get();
            }
            part = h.getAnyDescendantWithName("neck");
            if (part.isPresent()) {
                return part.get();
            }
            return h.root();
        }
        ModelPart resolved = HEAD_PART_RESOLVER.get(model.getClass()).apply(model);
        if (resolved != null) {
            return resolved;
        }
        if (model instanceof AgeableListModel<?> ageable) {
            // Avoid reflection errors; return null if no field found
            return null;
        }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static void renderBandCuboid(PoseStack poseStack, VertexConsumer vc, int light, int argb, float x, float y, float z, float w, float h, float d) {
        PoseStack.Pose pose = poseStack.last();
        int r = FastColor.ARGB32.red(argb);
        int g = FastColor.ARGB32.green(argb);
        int b = FastColor.ARGB32.blue(argb);
        int a = FastColor.ARGB32.alpha(argb);
        float x2 = x + w;
        float y2 = y + h;
        float z2 = z + d;
        // Front (z), Back (z2), Left (x), Right (x2), Top (y2), Bottom (y)
        quad(pose, vc, light, r, g, b, a, x, y, z, x2, y, z, x2, y2, z, x, y2, z, 0, 0, -1);
        quad(pose, vc, light, r, g, b, a, x2, y, z2, x, y, z2, x, y2, z2, x2, y2, z2, 0, 0, 1);
        quad(pose, vc, light, r, g, b, a, x, y, z2, x, y, z, x, y2, z, x, y2, z2, -1, 0, 0);
        quad(pose, vc, light, r, g, b, a, x2, y, z, x2, y, z2, x2, y2, z2, x2, y2, z, 1, 0, 0);
        quad(pose, vc, light, r, g, b, a, x, y2, z, x2, y2, z, x2, y2, z2, x, y2, z2, 0, 1, 0);
        quad(pose, vc, light, r, g, b, a, x, y, z2, x2, y, z2, x2, y, z, x, y, z, 0, -1, 0);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc, int light, int r, int g, int b, int a,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float nx, float ny, float nz) {
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x4, y4, z4).setColor(r, g, b, a).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
