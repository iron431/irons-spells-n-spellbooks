package io.redspace.ironsspellbooks.entity.mobs.dead_king_boss;

import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class DeadKingEmissiveLayer extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
    public static final Identifier TEXTURE_NORMAL = IronsSpellbooks.id("textures/entity/dead_king/dead_king_glowing.png");
    public static final Identifier TEXTURE_ENRAGED = IronsSpellbooks.id("textures/entity/dead_king/dead_king_enraged_glowing.png");
    public static final Identifier TEXTURE_NORMAL_OMINOUS = IronsSpellbooks.id("textures/entity/dead_king/ominous/dead_king_glowing_ominous.png");
    public static final Identifier TEXTURE_ENRAGED_OMINOUS = IronsSpellbooks.id("textures/entity/dead_king/ominous/dead_king_enraged_glowing_ominous.png");

    public DeadKingEmissiveLayer(com.geckolib.renderer.base.GeoRenderer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> renderer) {
        super(renderer);
    }

    public static Identifier currentTexture(AbstractSpellCastingMob entity) {
        if (entity instanceof DeadKingBoss boss) {
            boolean enraged = boss.isPhase(DeadKingBoss.Phases.FinalPhase);
            if (boss.isOminous()) return enraged ? TEXTURE_ENRAGED_OMINOUS : TEXTURE_NORMAL_OMINOUS;
            return enraged ? TEXTURE_ENRAGED : TEXTURE_NORMAL;
        }
        return TEXTURE_NORMAL;
    }

    @Override
    public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        AbstractSpellCastingMob entity = info.getGeckolibData(DeadKingRenderer.ENTITY);
        if (!(entity instanceof DeadKingBoss) || info.renderState().isInvisible) return;
        collector.submitCustomGeometry(info.poseStack(), RenderTypes.entityTranslucentEmissive(currentTexture(entity)),
                (pose, buffer) -> {
                    // This is a deferred render callback: restore the exact entity/model
                    // pose captured by the collector before applying the shared bone snapshots.
                    // Omitting this matrix made the emissive copy render at stale world transforms.
                    var poseStack = info.poseStack();
                    poseStack.pushPose();
                    try {
                        poseStack.last().set(pose);
                        info.renderPosed(() -> info.model().render(info, buffer,
                                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1));
                    } finally {
                        poseStack.popPose();
                    }
                });
    }
}
