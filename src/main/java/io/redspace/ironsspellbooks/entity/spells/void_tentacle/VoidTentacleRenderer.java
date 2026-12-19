package io.redspace.ironsspellbooks.entity.spells.void_tentacle;

import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import io.redspace.ironsspellbooks.render.GeoLivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

public class VoidTentacleRenderer extends GeoLivingEntityRenderer<VoidTentacle> {
    public VoidTentacleRenderer(EntityRendererProvider.Context context) {
        super(context, new VoidTentacleModel());
        getRenderLayers().add(new VoidTentacleEmissiveLayer(this));
        this.shadowRadius = 1f;
    }

    @Override
    public void addRenderData(VoidTentacle animatable, Void instance, BasicGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        state.addGeckolibData(VoidTentacleModel.ANIMATION_SEED, (float) (animatable.getX() * animatable.getZ()) % 173);
        state.addGeckolibData(VoidTentacleModel.ANIMATION_TIME, animatable.tickCount + partialTick);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<BasicGeoRenderState> info, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(info, snapshots);
        float seed = info.getOrDefaultGeckolibData(VoidTentacleModel.ANIMATION_SEED, 0f);
        float time = info.getOrDefaultGeckolibData(VoidTentacleModel.ANIMATION_TIME, 0f);
        float f = (seed + time) * .55f;
        float tween = Mth.clamp(time < 15 ? (time - 5) / 10f : time > 240 ? 1 - (time - 240) / 50f : 1f, 0, 1);
        String[] names = {"root", "segment_1", "segment_2", "segment_3", "segment_4"};
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            snapshots.ifPresent(names[i], bone -> {
                float intensity = 3f - index * .2f;
                bone.setRotX(Mth.lerp(tween, bone.getRotX(), intensity * Mth.DEG_TO_RAD * noise(f + 100 + index)));
                bone.setRotZ(Mth.lerp(tween, bone.getRotZ(), intensity * Mth.DEG_TO_RAD * noise(f + index)));
            });
        }
        snapshots.ifPresent("root", bone -> bone.setRotY(Mth.DEG_TO_RAD * (noise(f + 150) * .25f + time)));
    }

    private static float noise(float f) {
        return (Mth.sin(f * .1f) + Mth.sin(f * .25f) + 2 * Mth.sin(f * .333f) + 3 * Mth.sin(f * .5f) + 4 * Mth.sin(f)) * 1.5f;
    }
}