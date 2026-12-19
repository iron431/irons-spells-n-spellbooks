package io.redspace.ironsspellbooks.entity.spells.fiery_dagger;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import io.redspace.ironsspellbooks.render.SimpleGeoEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class FieryDaggerRenderer extends SimpleGeoEntityRenderer<FieryDaggerEntity> {
    private static final DataTicket<Float> YAW = DataTicket.create("irons_spellbooks:fiery_dagger_yaw", Float.class);
    private static final DataTicket<Float> PITCH = DataTicket.create("irons_spellbooks:fiery_dagger_pitch", Float.class);
    private static final DataTicket<Float> HEIGHT = DataTicket.create("irons_spellbooks:fiery_dagger_height", Float.class);

    public FieryDaggerRenderer(EntityRendererProvider.Context context) {
        super(context, new FieryDaggerModel());
    }

    @Override
    public void addRenderData(FieryDaggerEntity entity, Void instance, BasicGeoRenderState state, float partialTick) {
        super.addRenderData(entity, instance, state, partialTick);
        Vec3 motion = entity.deltaMovementOld.add(entity.getDeltaMovement().subtract(entity.deltaMovementOld).scale(partialTick));
        float xRot = (float)(Mth.atan2(motion.horizontalDistance(), motion.y) * (180.0 / Math.PI)) - 90.0f;
        float yRot = -((float)(Mth.atan2(motion.z, motion.x) * (180.0 / Math.PI)) - 90.0f);
        state.addGeckolibData(YAW, yRot);
        state.addGeckolibData(PITCH, xRot);
        state.addGeckolibData(HEIGHT, entity.getBbHeight() * .5f);
    }

    @Override
    public void preRenderPass(RenderPassInfo<BasicGeoRenderState> info, SubmitNodeCollector collector) {
        var pose = info.poseStack();
        pose.translate(0, info.getGeckolibData(HEIGHT), 0);
        pose.rotateDegrees(com.mojang.math.Axis.YP, info.getGeckolibData(YAW));
        pose.rotateDegrees(com.mojang.math.Axis.XP, info.getGeckolibData(PITCH));
        super.preRenderPass(info, collector);
    }

    @Override
    public int getRenderColor(FieryDaggerEntity entity, Void instance, float partialTick) {
        return 0xFFD3D3D3;
    }
}
