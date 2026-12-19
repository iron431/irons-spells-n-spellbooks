package io.redspace.ironsspellbooks.render;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
public class GlowingEyesLayer {
    public static final Identifier EYE_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/purple_eyes.png");

    @SuppressWarnings("rawtypes")
    public static class Vanilla extends RenderLayer {
        public Vanilla(RenderLayerParent parent) { super(parent); }
        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, EntityRenderState state, float yRot, float xRot) {}
    }

    public static class Geo extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
        public Geo(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer) { super(renderer); }
        @Override
        public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {}
        @Override
        public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {}
    }

    public static EyeType getEyeType(LivingEntity entity) {
        if (entity.hasEffect(MobEffectRegistry.ABYSSAL_SHROUD)) return EyeType.Abyssal;
        if (entity.hasEffect(MobEffectRegistry.PLANAR_SIGHT)) return EyeType.Planar_Sight;
        return EyeType.None;
    }

    public static float getEyeScale(LivingEntity entity) {
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is(ItemRegistry.SHADOWWALKER_HELMET.get())) return EyeType.Ender_Armor.scale;
        if (entity.hasEffect(MobEffectRegistry.ABYSSAL_SHROUD)) return EyeType.Abyssal.scale;
        if (entity.hasEffect(MobEffectRegistry.PLANAR_SIGHT)) return EyeType.Planar_Sight.scale;
        return EyeType.None.scale;
    }

    public enum EyeType {
        None(0, 0, 0, 0), Abyssal(1f, 1f, 1f, 1f), Planar_Sight(.42f, .258f, .96f, 1f), Ender_Armor(.816f, 0f, 1f, 1.15f);
        public final float r, g, b, scale;
        EyeType(float r, float g, float b, float scale) { this.r = r; this.g = g; this.b = b; this.scale = scale; }
    }
}
