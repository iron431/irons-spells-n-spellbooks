package io.redspace.ironsspellbooks.entity.mobs.ice_spider;

import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.GeoEntityRenderer;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class IceSpiderRenderer extends GeoEntityRenderer<IceSpiderEntity, HumanoidGeoRenderState> {
    private static final DataTicket<Vec3> NORMAL = DataTicket.create("irons_spellbooks:ice_spider_normal", Vec3.class);

    public IceSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new IceSpiderModel());
    }

@Override
    public HumanoidGeoRenderState createRenderState(IceSpiderEntity animatable, Void instance) {
        return new HumanoidGeoRenderState();
    }

@Override
    public void addRenderData(IceSpiderEntity animatable, Void instance, HumanoidGeoRenderState state, float partialTick) {
        super.addRenderData(animatable, instance, state, partialTick);
        double dx = animatable.getX() - animatable.xo;
        double dz = animatable.getZ() - animatable.zo;
        boolean moving = dx * dx + dz * dz > 2.5E-5;
        state.addGeckolibData(DataTickets.IS_MOVING, moving);
        state.addGeckolibData(NORMAL, Utils.lerp(partialTick, animatable.lastNormal, animatable.normal));
    }

    @Override
    public void preRenderPass(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
        Vec3 normal = info.getGeckolibData(NORMAL);
        if (normal != null) {
            Vector3f direction = new Vector3f((float)normal.x, (float)normal.y, (float)normal.z);
            info.poseStack().mulPose(new Matrix4f().rotation(Utils.rotationBetweenVectors(new Vector3f(0,1,0), direction)));
        }
        super.preRenderPass(info, collector);
    }

    @Override
    protected float getDeathMaxRotation(com.geckolib.renderer.base.GeoRenderState state) {
        return 180f;
    }
}
