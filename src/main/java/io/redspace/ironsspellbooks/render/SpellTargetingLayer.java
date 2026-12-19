package io.redspace.ironsspellbooks.render;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.capabilities.magic.MultiTargetEntityCastData;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.entity.mobs.HumanoidGeoRenderState;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;
public class SpellTargetingLayer {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/entity/target/heal.png");
    private static final DataTicket<Boolean> ACTIVE = DataTicket.create("irons_spellbooks:target_active", Boolean.class);
    private static final DataTicket<Vector3f> COLOR = DataTicket.create("irons_spellbooks:target_color", Vector3f.class);
    private static final DataTicket<Float> WIDTH = DataTicket.create("irons_spellbooks:target_width", Float.class);
    private static final DataTicket<Float> HEIGHT = DataTicket.create("irons_spellbooks:target_height", Float.class);

    @SuppressWarnings("rawtypes")
    public static class Vanilla extends RenderLayer {
        public Vanilla(RenderLayerParent renderer) { super(renderer); }
        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                           EntityRenderState state, float yRot, float xRot) {}
    }

    public static class Geo extends GeoRenderLayer<AbstractSpellCastingMob, Void, HumanoidGeoRenderState> {
        public Geo(GeoEntityRenderer<AbstractSpellCastingMob, HumanoidGeoRenderState> renderer) { super(renderer); }

        @Override
        public void addRenderData(AbstractSpellCastingMob entity, Void instance, HumanoidGeoRenderState state, float partialTick) {
            boolean active = shouldRender(entity);
            state.addGeckolibData(ACTIVE, active);
            if (!active) return;
            AABB box = entity.getBoundingBox();
            state.addGeckolibData(WIDTH, (float)box.getXsize());
            state.addGeckolibData(HEIGHT, (float)box.getYsize());
            state.addGeckolibData(COLOR, getTargetingColor(entity));
        }

        @Override
        public void submitRenderTask(RenderPassInfo<HumanoidGeoRenderState> info, SubmitNodeCollector collector) {
            HumanoidGeoRenderState state = info.renderState();
            if (!state.getOrDefaultGeckolibData(ACTIVE, false)) return;
            float width = state.getOrDefaultGeckolibData(WIDTH, 0.6f);
            float height = state.getOrDefaultGeckolibData(HEIGHT, 1.8f);
            Vector3f color = state.getGeckolibData(COLOR);
            if (color == null) return;
            color = new Vector3f(color).mul(0.4f);
            PoseStack poseStack = info.poseStack();
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.XP, 180);
            poseStack.translate(0, -height / 2.0, 0);
            poseStack.translate(0, 1.5 - height, 0);
            Vector3f finalColor = color;
            collector.submitCustomGeometry(poseStack, RenderTypes.energySwirl(TEXTURE, 0, 0),
                    (pose, consumer) -> renderTargetQuad(pose, consumer, width * .55f, height, finalColor, state.lightCoords));
            poseStack.popPose();
        }
    }

    private static Vector3f getTargetingColor(LivingEntity entity) {
        if (ClientMagicData.getRecasts().hasRecastsActive()) {
            for (RecastInstance recast : ClientMagicData.getRecasts().getActiveRecasts()) {
                if (recast.getCastData() instanceof MultiTargetEntityCastData targets && targets.isTargeted(entity)) {
                    return new Vector3f(SpellRegistry.getSpell(recast.getSpellId()).getTargetingColor());
                }
            }
        }
        return new Vector3f(SpellRegistry.getSpell(ClientMagicData.getTargetingData().spellId).getTargetingColor());
    }

    private static void renderTargetQuad(PoseStack.Pose pose, VertexConsumer consumer, float halfWidth, float height,
                                         Vector3f color, int light) {
        int r = (int)(color.x * 255), g = (int)(color.y * 255), b = (int)(color.z * 255);
        quad(pose, consumer, -halfWidth, halfWidth, halfWidth, halfWidth, height, r,g,b,light);
        quad(pose, consumer, halfWidth, halfWidth, -halfWidth, halfWidth, height, r,g,b,light);
        quad(pose, consumer, halfWidth, -halfWidth, -halfWidth, -halfWidth, height, r,g,b,light);
        quad(pose, consumer, -halfWidth, -halfWidth, halfWidth, -halfWidth, height, r,g,b,light);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer, float x1, float z1, float x2, float z2,
                             float height, int r, int g, int b, int light) {
        consumer.addVertex(pose, x1, height, z1).setColor(r,g,b,255).setUv(0,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
        consumer.addVertex(pose, x1, 0, z1).setColor(r,g,b,255).setUv(0,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
        consumer.addVertex(pose, x2, 0, z2).setColor(r,g,b,255).setUv(1,0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
        consumer.addVertex(pose, x2, height, z2).setColor(r,g,b,255).setUv(1,1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }

    public static boolean shouldRender(LivingEntity entity) {
        if (ClientMagicData.getRecasts().hasRecastsActive()) {
            for (RecastInstance recast : ClientMagicData.getRecasts().getActiveRecasts()) {
                if (recast.getCastData() instanceof MultiTargetEntityCastData targets && targets.isTargeted(entity)) return true;
            }
        }
        return ClientMagicData.getTargetingData().isTargeted(entity);
    }
}
