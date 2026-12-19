package io.redspace.ironsspellbooks.render;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.effect.EchoingStrikesData;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
public class EchoingStrikesHologramLayer {
    @SuppressWarnings("rawtypes")
    public static class Vanilla extends RenderLayer {
        public Vanilla(RenderLayerParent parent) { super(parent); }
        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, EntityRenderState state, float yRot, float xRot) {}
    }

    public static class Geo extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
        public Geo(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer) { super(renderer); }
        @Override
        public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {}
        @Override
        public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {}
    }

    private static float getRenderPercent(LivingEntity entity) {
        return EchoingStrikesData.has(entity) ? Mth.clamp((EchoingStrikesData.get(entity).vfxTimestamp - entity.tickCount) / 20f, 0, 1) : 0;
    }
}
