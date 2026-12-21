package io.redspace.ironsspellbooks.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import io.redspace.ironsspellbooks.entity.spells.SpinAttackModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

@OnlyIn(Dist.CLIENT)
public class GeoSpinAttackLayer extends GeoRenderLayer<AbstractSpellCastingMob> {
    private static final float VANILLA_MODEL_ORIGIN_HEIGHT = 1.501F;

    public GeoSpinAttackLayer(GeoRenderer<AbstractSpellCastingMob> entityRendererIn) {
        super(entityRendererIn);
    }

    private GeoModel<AbstractSpellCastingMob> modelProvider;

    public GeoSpinAttackLayer(AbstractSpellCastingMobRenderer entityRendererIn) {
        super(entityRendererIn);
        modelProvider = new SpinAttackModel();
    }

    @Override
    public void render(PoseStack poseStack, AbstractSpellCastingMob animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (!animatable.isAutoSpinAttack()) {
            return;
        }
        BakedGeoModel ringModel = modelProvider.getBakedModel(modelProvider.getModelResource(animatable));
        GeoBone ring = ringModel.getBone("bb_main").orElseThrow();
        RenderType ringRenderType = RenderType.entityCutoutNoCull(modelProvider.getTextureResource(animatable));
        float ageInTicks = animatable.tickCount + partialTick;
        for (int i = 0; i < 3; i++) {
            float scale = 0.75F * i;
            ring.updateScale(scale, scale, scale);
            // vanilla draws this layer upside down: its turn runs the other way and its heights count down from the model origin
            ring.updateRotation(0, ageInTicks * (45 + i * 5) * Mth.DEG_TO_RAD, 0);
            ring.updatePosition(0, (VANILLA_MODEL_ORIGIN_HEIGHT - scale * (-0.2F + 0.6F * i)) * 16, 0);
            getRenderer().actuallyRender(poseStack, animatable, ringModel, ringRenderType, bufferSource, bufferSource.getBuffer(ringRenderType), true, partialTick, LightTexture.FULL_BRIGHT, packedOverlay, -1);
        }
    }
}