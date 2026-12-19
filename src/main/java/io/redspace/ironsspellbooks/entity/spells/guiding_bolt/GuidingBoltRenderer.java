package io.redspace.ironsspellbooks.entity.spells.guiding_bolt;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.render.RenderSubmitUtils;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class GuidingBoltRenderer extends EntityRenderer<GuidingBoltProjectile, GuidingBoltRenderer.State> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "guiding_bolt_model"), "main");
    private static final Identifier BASE_TEXTURE = IronsSpellbooks.id("textures/entity/guiding_bolt/guiding_bolt.png");
    private static final Identifier[] FIRE_TEXTURES = {
            IronsSpellbooks.id("textures/entity/guiding_bolt/fire_1.png"), IronsSpellbooks.id("textures/entity/guiding_bolt/fire_2.png"),
            IronsSpellbooks.id("textures/entity/guiding_bolt/fire_3.png"), IronsSpellbooks.id("textures/entity/guiding_bolt/fire_4.png"),
            IronsSpellbooks.id("textures/entity/guiding_bolt/fire_5.png"), IronsSpellbooks.id("textures/entity/guiding_bolt/fire_6.png"),
            IronsSpellbooks.id("textures/entity/guiding_bolt/fire_7.png")
    };

    protected final ModelPart body;
    protected final ModelPart outline;

    public static class State extends EntityRenderState {
        public float xRot;
        public float yRot;
        public Identifier fireTexture = FIRE_TEXTURES[0];
    }

    public GuidingBoltRenderer(Context context) {
        super(context);
        ModelPart root = context.bakeLayer(MODEL_LAYER_LOCATION);
        this.body = root.getChild("body");
        this.outline = root.getChild("outline");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F), PartPose.ZERO);
        root.addOrReplaceChild("outline", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 16.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 48, 24);
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(GuidingBoltProjectile entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 motion = entity.getDeltaMovement();
        state.xRot = -((float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180.0 / Math.PI)) - 90.0f);
        state.yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180.0 / Math.PI)) + 90.0f);
        state.fireTexture = FIRE_TEXTURES[entity.tickCount % FIRE_TEXTURES.length];
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot);
        poseStack.rotateDegrees(Axis.XP, state.xRot);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.energySwirl(BASE_TEXTURE, 0, 0), body, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        poseStack.scale(.4f, .4f, .4f);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.energySwirl(state.fireTexture, 0, 0), outline, net.minecraft.util.LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
