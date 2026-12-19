package io.redspace.ironsspellbooks.entity.mobs.raise_dead_summons;

import com.geckolib.constant.dataticket.DataTicket;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidRenderer;
import io.redspace.ironsspellbooks.entity.mobs.SummonedZombie;
import io.redspace.ironsspellbooks.render.SpellTargetingLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.Zombie;

public class SummonedZombieMultiRenderer extends HumanoidRenderer<SummonedZombie> {
    private static final DataTicket<Boolean> RISING = DataTicket.create("irons_spellbooks:zombie_rising", Boolean.class);
    private static final DataTicket<SummonedZombie> ENTITY = DataTicket.create("irons_spellbooks:zombie_entity", SummonedZombie.class);
    private final ZombieRenderer vanillaRenderer;

    public SummonedZombieMultiRenderer(EntityRendererProvider.Context context) {
        super(context, new SummonedZombieModel());
        vanillaRenderer = new ZombieRenderer(context) {
            @Override
            public Identifier getTextureLocation(ZombieRenderState state) {
                return SummonedZombieModel.TEXTURE;
            }
        };
        vanillaRenderer.addLayer(new SpellTargetingLayer.Vanilla(vanillaRenderer));
    }

    @Override
    public void addRenderData(SummonedZombie entity, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(entity, instance, state, partialTick);
        state.addGeckolibData(RISING, entity.isAnimatingRise());
        state.addGeckolibData(ENTITY, entity);
    }

    @Override
    public void submit(HumanoidGeoRenderState state, com.mojang.blaze3d.vertex.PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.getOrDefaultGeckolibData(RISING, false)) {
            super.submit(state, poseStack, collector, camera);
        } else {
            SummonedZombie entity = state.getGeckolibData(ENTITY);
            if (entity != null) {
                ZombieRenderState vanillaState = vanillaRenderer.createRenderState(entity, state.partialTick);
                vanillaRenderer.submit(vanillaState, poseStack, collector, camera);
            }
        }
    }
}
