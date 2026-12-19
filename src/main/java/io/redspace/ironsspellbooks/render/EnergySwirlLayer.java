package io.redspace.ironsspellbooks.render;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import java.util.function.Predicate;
public class EnergySwirlLayer {
    public static final Identifier EVASION_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/evasion.png");
    public static final Identifier CHARGE_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/charged.png");
    private static final int COLOR = RenderHelper.colorf(.8f, .8f, .8f);

    /**
     * The 26.3 vanilla layer API only receives extracted render state. This compatibility layer
     * is retained for registration; entity-effect extraction is handled by the GeckoLib layer below.
     */
    @SuppressWarnings("rawtypes")
    public static class Vanilla extends RenderLayer {
        public static final ModelLayerLocation ENERGY_LAYER = new ModelLayerLocation(
                Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "energy_layer"), "main");

        public Vanilla(RenderLayerParent renderer, Identifier texture, Predicate<LivingEntity> shouldRender) {
            super(renderer);
        }

        public Vanilla(RenderLayerParent renderer, Identifier texture, Holder<MobEffect> shouldRenderFlag) {
            this(renderer, texture, living -> living.hasEffect(shouldRenderFlag));
        }

        @Override
        public void submit(com.mojang.blaze3d.vertex.PoseStack poseStack, SubmitNodeCollector collector,
                           int lightCoords, EntityRenderState state, float yRot, float xRot) {
            // No entity reference is exposed in the 26.3 render-layer submit pass.
        }
    }

    public static class Geo extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
        private static final DataTicket<Boolean> SHOULD_RENDER = DataTicket.create("irons_spellbooks:energy_swirl", Boolean.class);
        private final Identifier texture;
        private final Predicate<LivingEntity> shouldRenderFlag;

        public Geo(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer, Identifier texture,
                   Holder<MobEffect> shouldRenderFlag) {
            this(renderer, texture, living -> living.hasEffect(shouldRenderFlag));
        }

        public Geo(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer, Identifier texture,
                   Predicate<LivingEntity> shouldRenderFlag) {
            super(renderer);
            this.texture = texture;
            this.shouldRenderFlag = shouldRenderFlag;
        }

        @Override
        public void addRenderData(AbstractSpellCastingMob animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
            state.addGeckolibData(SHOULD_RENDER, shouldRenderFlag.test(animatable));
        }

        @Override
        public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
            if (!info.getOrDefaultGeckolibData(SHOULD_RENDER, false)) return;
            float age = (float) info.renderState().getAnimatableAge();
            var renderType = RenderTypes.energySwirl(texture, age * 0.02F % 1.0F, age * 0.01F % 1.0F);
            getRenderer().submitRenderTasks(info, collector.order(0), renderType);
        }
    }
}
