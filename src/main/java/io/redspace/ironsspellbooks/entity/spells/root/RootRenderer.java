package io.redspace.ironsspellbooks.entity.spells.root;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import io.redspace.ironsspellbooks.render.GeoLivingEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class RootRenderer extends GeoLivingEntityRenderer<RootEntity> {
    private static final DataTicket<Float> ROOT_SCALE = DataTicket.create("irons_spellbooks:root_scale", Float.class);

    public RootRenderer(EntityRendererProvider.Context context) {
        super(context, new RootModel());
    }

    @Override
    public void addRenderData(RootEntity entity, Void instance, BasicGeoRenderState state, float partialTick) {
        super.addRenderData(entity, instance, state, partialTick);
        var rooted = entity.getFirstPassenger();
        state.addGeckolibData(ROOT_SCALE, rooted == null ? 1f : rooted.getBbWidth() / 0.6f);
    }

    @Override
    public void preRenderPass(RenderPassInfo<BasicGeoRenderState> info, SubmitNodeCollector collector) {
        info.poseStack().scale(info.getGeckolibData(ROOT_SCALE), info.getGeckolibData(ROOT_SCALE), info.getGeckolibData(ROOT_SCALE));
        super.preRenderPass(info, collector);
    }
}
