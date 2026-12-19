package io.redspace.ironsspellbooks.entity.mobs.raise_dead_summons;

import com.geckolib.constant.dataticket.DataTicket;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidRenderer;
import io.redspace.ironsspellbooks.entity.mobs.SummonedSkeleton;
import io.redspace.ironsspellbooks.render.SpellTargetingLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class SummonedSkeletonMultiRenderer extends HumanoidRenderer<SummonedSkeleton> {
    private static final DataTicket<Boolean> RISING = DataTicket.create("irons_spellbooks:skeleton_rising", Boolean.class);
    private static final DataTicket<SummonedSkeleton> ENTITY = DataTicket.create("irons_spellbooks:skeleton_entity", SummonedSkeleton.class);
    private final SkeletonRenderer vanillaRenderer;

    public SummonedSkeletonMultiRenderer(EntityRendererProvider.Context context) {
        super(context, new SummonedSkeletonModel());
        vanillaRenderer = new SkeletonRenderer(context) {
            @Override
            public Identifier getTextureLocation(SkeletonRenderState state) {
                return SummonedSkeletonMultiRenderer.TEXTURE_ALT;
            }
        };
        vanillaRenderer.addLayer(new SpellTargetingLayer.Vanilla(vanillaRenderer));
    }

    public static final Identifier TEXTURE_ALT = Identifier.fromNamespaceAndPath("irons_spellbooks", "textures/entity/summoned_skeleton_alt.png");

    @Override
    public void addRenderData(SummonedSkeleton entity, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(entity, instance, state, partialTick);
        state.addGeckolibData(RISING, entity.isAnimatingRise());
        state.addGeckolibData(ENTITY, entity);
    }

    @Override
    public void submit(HumanoidGeoRenderState state, com.mojang.blaze3d.vertex.PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.getOrDefaultGeckolibData(RISING, false)) {
            super.submit(state, poseStack, collector, camera);
        } else {
            SummonedSkeleton entity = state.getGeckolibData(ENTITY);
            if (entity != null) {
                SkeletonRenderState vanillaState = vanillaRenderer.createRenderState(entity, state.partialTick);
                vanillaRenderer.submit(vanillaState, poseStack, collector, camera);
            }
        }
    }
}
