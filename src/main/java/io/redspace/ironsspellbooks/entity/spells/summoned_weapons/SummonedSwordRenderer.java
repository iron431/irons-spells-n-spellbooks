package io.redspace.ironsspellbooks.entity.spells.summoned_weapons;

import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import io.redspace.ironsspellbooks.render.RenderHelper;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import io.redspace.ironsspellbooks.render.SimpleGeoEntityRenderer;

import java.util.function.Supplier;

public class SummonedSwordRenderer extends SimpleGeoEntityRenderer<SummonedWeaponEntity> {
    public SummonedSwordRenderer(EntityRendererProvider.Context renderManager, Supplier<GeoModel<SummonedWeaponEntity>> model) {
        super(renderManager, model.get());
    }

    @Override
    public void preRenderPass(RenderPassInfo<io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState> info, SubmitNodeCollector collector) {
        info.poseStack().translate(0, info.renderState().boundingBoxHeight * .5f, 0);
        super.preRenderPass(info, collector);
    }

    @Override
    public RenderType getRenderType(io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState state, Identifier texture) {
        return RenderHelper.CustomerRenderType.magic(texture);
    }

    @Override
    public int getRenderColor(SummonedWeaponEntity animatable, Void instance, float partialTick) {
        return 0xFFD3D3D3;
    }
}
