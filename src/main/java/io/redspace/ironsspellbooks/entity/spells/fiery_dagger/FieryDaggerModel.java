package io.redspace.ironsspellbooks.entity.spells.fiery_dagger;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.render.RenderHelper;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import com.geckolib.model.GeoModel;

public class FieryDaggerModel extends GeoModel<FieryDaggerEntity> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/fiery_dagger.png");
    public static final Identifier MODEL = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "geo/fiery_dagger");

    @Override
    public Identifier getModelResource(com.geckolib.renderer.base.GeoRenderState state) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(com.geckolib.renderer.base.GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(FieryDaggerEntity animatable) {
        return AbstractSpellCastingMob.animationInstantCast;
    }

    public @Nullable RenderType getRenderType(FieryDaggerEntity animatable, Identifier texture) {
        return RenderHelper.CustomerRenderType.magic(TEXTURE);
    }
}
