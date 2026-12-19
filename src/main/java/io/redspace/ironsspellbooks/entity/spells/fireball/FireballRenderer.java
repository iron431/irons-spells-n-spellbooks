package io.redspace.ironsspellbooks.entity.spells.fireball;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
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
import org.joml.Matrix4f;

public class FireballRenderer extends EntityRenderer<Projectile, FireballRenderer.FireballRenderState> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(IronsSpellbooks.id("fireball_model"), "main");
    public static final Identifier BASE_TEXTURE = IronsSpellbooks.id("textures/entity/fireball/fireball_core.png");
    public static final Identifier[] FIRE_TEXTURES = {
            IronsSpellbooks.id("textures/entity/fireball/fire_0.png"), IronsSpellbooks.id("textures/entity/fireball/fire_1.png"),
            IronsSpellbooks.id("textures/entity/fireball/fire_2.png"), IronsSpellbooks.id("textures/entity/fireball/fire_3.png")
    };
    protected final ModelPart body;
    protected final ModelPart outline;
    protected final float scale;

    public static class FireballRenderState extends EntityRenderState {
        public float xRot;
        public float yRot;
        public boolean magic;
    }

    public FireballRenderer(Context context, float scale) {
        super(context);
        ModelPart root = context.bakeLayer(MODEL_LAYER_LOCATION);
        this.body = root.getChild("body");
        this.outline = root.getChild("outline");
        this.scale = scale;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -4, 8, 8, 8), PartPose.ZERO);
        root.addOrReplaceChild("outline", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -4, 8, 8, 16), PartPose.ZERO);
        return LayerDefinition.create(mesh, 48, 24);
    }

    protected Identifier getBaseTexture(FireballRenderState state) {
        return BASE_TEXTURE;
    }

    protected Identifier getFireTexture(FireballRenderState state) {
        return FIRE_TEXTURES[((int) state.ageInTicks / 2) % FIRE_TEXTURES.length];
    }

    @Override
    public FireballRenderState createRenderState() {
        return new FireballRenderState();
    }

    @Override
    public void extractRenderState(Projectile entity, FireballRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.magic = entity instanceof AbstractMagicProjectile;
    }

    @Override
    public void submit(FireballRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0, state.boundingBoxHeight * .5f, 0);
        poseStack.scale(scale, scale, scale);
        float yaw = state.magic ? state.yRot + 180 : -state.yRot;
        float pitch = state.magic ? state.xRot : -state.xRot;
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yaw)));
        poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(pitch)));
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(getBaseTexture(state)), body, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        poseStack.scale(1.15f, 1.15f, 1.15f);
        Identifier fireTexture = getFireTexture(state);
        RenderSubmitUtils.submitPart(collector, poseStack, RenderTypes.entityCutoutCull(fireTexture), outline, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
