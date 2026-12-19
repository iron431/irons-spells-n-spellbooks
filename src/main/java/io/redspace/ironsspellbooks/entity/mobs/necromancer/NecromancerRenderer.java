package io.redspace.ironsspellbooks.entity.mobs.necromancer;

import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class NecromancerRenderer extends AbstractSpellCastingMobRenderer {
    public NecromancerRenderer(EntityRendererProvider.Context context) {
        super(context, new NecromancerModel());
    }

    @Override
    public RenderType getRenderType(HumanoidGeoRenderState state, Identifier texture) {
        return state.isInvisible ? RenderTypes.entityTranslucent(texture) : RenderTypes.entityCutout(texture);
    }
}
