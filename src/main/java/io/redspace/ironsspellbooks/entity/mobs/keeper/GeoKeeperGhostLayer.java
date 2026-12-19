package io.redspace.ironsspellbooks.entity.mobs.keeper;

import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.render.RenderHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class GeoKeeperGhostLayer extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    private static final Identifier TEXTURE = IronsSpellbooks.id("textures/entity/keeper/keeper_ghost.png");

    public GeoKeeperGhostLayer(com.geckolib.renderer.base.GeoRenderer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> renderer) {
        super(renderer);
    }

    @Override
    public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        AbstractSpellCastingMob entity = info.getGeckolibData(KeeperRenderer.ENTITY);
        if (entity == null || entity.hurtTime <= 0) return;
        float alpha = (float)entity.hurtTime / Math.max(1, entity.hurtDuration);
        float f = info.renderState().ageInTicks;
        collector.submitCustomGeometry(info.poseStack(), RenderTypes.energySwirl(TEXTURE, f * .02f % 1f, f * .01f % 1f),
                (pose, buffer) -> info.model().render(info, buffer, LightCoordsUtil.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, RenderHelper.colorf(.15f * alpha, .02f * alpha, 0f, 1f)));
    }
}
