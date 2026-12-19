package io.redspace.ironsspellbooks.entity.spells.echoing_strikes;


import io.redspace.ironsspellbooks.render.RenderHelper;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import io.redspace.ironsspellbooks.entity.mobs.BasicGeoRenderState;
import com.geckolib.model.GeoModel;
import io.redspace.ironsspellbooks.render.SimpleGeoEntityRenderer;

import java.util.function.Supplier;

public class MagicSwordRenderer<T extends Entity & GeoEntity> extends SimpleGeoEntityRenderer<T> {
    public MagicSwordRenderer(EntityRendererProvider.Context renderManager, Supplier<GeoModel<T>> model) {
        super(renderManager, model.get());
    }

    private static final DataTicket<Float> YAW = DataTicket.create("irons_spellbooks:magic_sword_yaw", Float.class);
    private static final DataTicket<Float> PITCH = DataTicket.create("irons_spellbooks:magic_sword_pitch", Float.class);
    private static final DataTicket<Float> HEIGHT = DataTicket.create("irons_spellbooks:magic_sword_height", Float.class);

    @Override
    public void addRenderData(T animatable, Void instance, BasicGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        state.addGeckolibData(YAW, Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()));
        state.addGeckolibData(PITCH, -Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot()));
        state.addGeckolibData(HEIGHT, animatable.getBbHeight() * .5f);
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
    public RenderType getRenderType(BasicGeoRenderState state, Identifier texture) {
        return RenderHelper.CustomerRenderType.magic(texture);
    }

    @Override
    public int getRenderColor(T animatable, Void instance, float partialTick) {
        return 0xFFD3D3D3;
    }
}
