package io.redspace.ironsspellbooks.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class RenderSubmitUtils {
    private RenderSubmitUtils() {}

    public static void submitPart(SubmitNodeCollector collector, PoseStack poseStack, RenderType renderType,
                                  ModelPart part, int light, int overlay, int color) {
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            PoseStack stack = new PoseStack();
            stack.last().pose().set(pose.pose());
            stack.last().normal().set(pose.normal());
            part.render(stack, buffer, light, overlay, color);
        });
    }
}
