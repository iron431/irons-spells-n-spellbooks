package io.redspace.ironsspellbooks.entity.spells.spectral_hammer;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import io.redspace.ironsspellbooks.render.GeoLivingEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec2;

public class SpectralHammerRenderer extends GeoLivingEntityRenderer<SpectralHammer> {
    private static final DataTicket<Vec2> SWIRL_OFFSET = DataTicket.create("irons_spellbooks:spectral_hammer_swirl", Vec2.class);

    public SpectralHammerRenderer(EntityRendererProvider.Context context) {
        super(context, new SpectralHammerModel());
        this.shadowRadius = 0.3f;
    }

    @Override
    public Identifier getTextureLocation(BasicGeoRenderState state) {
        return SpectralHammerModel.textureResource;
    }

    @Override
    public void addRenderData(SpectralHammer entity, Void instance, BasicGeoRenderState state, float partialTick) {
        super.addRenderData(entity, instance, state, partialTick);
        state.addGeckolibData(SWIRL_OFFSET, getEnergySwirlOffset(entity, partialTick));
    }

    @Override
    public void preRenderPass(RenderPassInfo<BasicGeoRenderState> info, SubmitNodeCollector collector) {
        info.poseStack().scale(2, 2, 2);
        super.preRenderPass(info, collector);
    }

    @Override
    public RenderType getRenderType(BasicGeoRenderState state, Identifier texture) {
        Vec2 offset = state.getOrDefaultGeckolibData(SWIRL_OFFSET, Vec2.ZERO);
        return RenderTypes.energySwirl(texture, offset.x, offset.y);
    }

    private static float shittyNoise(float f) {
        return (float) (Math.sin(f / 4) + 2 * Math.sin(f / 3) + 3 * Math.sin(f / 2) + 4 * Math.sin(f)) * .25f;
    }

    public static Vec2 getEnergySwirlOffset(SpectralHammer entity, float partialTicks, int offset) {
        float f = (entity.tickCount + partialTicks) * .02f;
        return new Vec2(shittyNoise(1.2f * f + offset), shittyNoise(f + 456 + offset));
    }

    public static Vec2 getEnergySwirlOffset(SpectralHammer entity, float partialTicks) {
        return getEnergySwirlOffset(entity, partialTicks, 0);
    }
}
