package io.redspace.ironsspellbooks.entity.spells.wisp;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import io.redspace.ironsspellbooks.render.SimpleGeoEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class WispRenderer extends SimpleGeoEntityRenderer<WispEntity> {
    public static final Identifier textureLocation = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/wisp/wisp.png");

    public WispRenderer(EntityRendererProvider.Context context) {
        super(context, new WispModel());
        this.shadowRadius = 0.3f;
    }

    @Override
    public Identifier getTextureLocation(BasicGeoRenderState state) {
        return textureLocation;
    }

    @Override
    public RenderType getRenderType(BasicGeoRenderState state, Identifier texture) {
        return RenderTypes.energySwirl(texture, 0, 0);
    }
}
