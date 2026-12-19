package io.redspace.ironsspellbooks.entity.mobs.dead_king_boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironslib.util.Color;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderHelper;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class DeadKingSoulRenderer extends EntityRenderer<DeadKingSoulEntity, DeadKingSoulRenderer.SoulRenderState> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(IronsSpellbooks.id("dead_king_orb_model"), "main");
    public static final ModelLayerLocation CROWN_CUBE_LAYER_LOCATION = new ModelLayerLocation(IronsSpellbooks.id("dead_king_soul_crown_cube"), "main");
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/magic_missile/magic_missile.png");
    private static final Identifier CROWN_TEXTURE = IronsSpellbooks.id("textures/entity/dead_king/dead_king_crown.png");
    private final ModelPart body;
    private final ModelPart crownCube;

    public static final class SoulRenderState extends EntityRenderState {
        public Vec3 motion = Vec3.ZERO;
    }

    public DeadKingSoulRenderer(Context context) {
        super(context);
        this.body = context.bakeLayer(MODEL_LAYER_LOCATION).getChild("body");
        this.crownCube = context.bakeLayer(CROWN_CUBE_LAYER_LOCATION).getChild("cube");
    }

    @Override
    public SoulRenderState createRenderState() {
        return new SoulRenderState();
    }

    @Override
    public void extractRenderState(DeadKingSoulEntity entity, SoulRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.motion = entity.getDeltaMovement();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(4.0F, 4.0F, 4.0F, -8.0F, -8.0F, -8.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 48, 24);
    }

    public static LayerDefinition createCrownCubeLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 48, 48);
    }

    @Override
    public void submit(SoulRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        float age = state.ageInTicks;
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * 1.5, 0);
        poseStack.scale(1.5f, -1.5f, 1.5f);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(age)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(Mth.sin(age / 100f) * 6f)));
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(CROWN_TEXTURE),
                (pose, buffer) -> renderPart(crownCube, pose, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY, -1));
        poseStack.popPose();

        Vec3 motion = state.motion;
        float xRot = -((float) (Mth.atan2(motion.horizontalDistance(), motion.y) * (double) (180F / (float) Math.PI)) - 90.0F);
        float yRot = -((float) (Mth.atan2(motion.z, motion.x) * (double) (180F / (float) Math.PI)) + 90.0F);
        float f = age;
        float noise = ((Mth.sin(f * .37f) + Mth.cos(f * .09f)) / 3 + 2) * .25f;
        float noise1 = ((Mth.cos(f * .065f) + Mth.sin(f * .09f)) / 3) * .15f;
        float noise2 = ((Mth.sin(f * .05f) + Mth.cos(f * .07f)) / 3) * .15f;
        float noise3 = ((Mth.sin(f * .08f) + Mth.cos(f * .05f)) / 3) * .15f;
        Color color = new Color(0x2ac9cf);

        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yRot)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(xRot)));
        poseStack.scale(0.75f, 0.75f, 0.75f);
        poseStack.translate(noise1, noise2, noise3);
        submitOrb(poseStack, collector, 1f, noise, .25f, 255, 255, 255);
        submitOrb(poseStack, collector, .6f, noise, 1f, color.red(), color.blue(), color.green());
        submitOrb(poseStack, collector, .4f, noise, 1.5f, color.red(), color.blue(), color.green());
        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

    private void submitOrb(PoseStack poseStack, SubmitNodeCollector collector, float intensity, float jitter, float scale, int r, int g, int b) {
        poseStack.pushPose();
        float s = scale + jitter;
        poseStack.scale(s, s, s);
        int color = RenderHelper.colorf(r * intensity / 255f, g * intensity / 255f, b * intensity / 255f, intensity);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(),
                (pose, buffer) -> renderPart(body, pose, buffer, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color));
        poseStack.popPose();
    }

    private static void renderPart(ModelPart part, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        PoseStack stack = new PoseStack();
        stack.last().pose().set(pose.pose());
        stack.last().normal().set(pose.normal());
        part.render(stack, buffer, light, overlay, color);
    }
}
