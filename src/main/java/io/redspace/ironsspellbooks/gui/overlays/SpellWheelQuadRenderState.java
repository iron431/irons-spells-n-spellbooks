package io.redspace.ironsspellbooks.gui.overlays;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

/** Exact per-vertex GUI quad used by the original spell wheel, queued for 26.3's GUI renderer. */
final class SpellWheelQuadRenderState implements GuiElementRenderState {
    private static final RenderPipeline PIPELINE = RenderPipelines.GUI;
    private static final TextureSetup TEXTURE = TextureSetup.noTexture();
    private final Matrix3x2f pose;
    private final float[] xy;
    private final int[] colors;
    private final ScreenRectangle bounds;

    SpellWheelQuadRenderState(Matrix3x2fc pose, float[] xy, int[] colors) {
        this.pose = new Matrix3x2f(pose);
        this.xy = xy.clone();
        this.colors = colors.clone();
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        Vector2f point = new Vector2f();
        for (int i = 0; i < xy.length; i += 2) {
            this.pose.transformPosition(xy[i], xy[i + 1], point);
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }
        this.bounds = new ScreenRectangle((int)Math.floor(minX), (int)Math.floor(minY),
                Math.max(1, (int)Math.ceil(maxX) - (int)Math.floor(minX)),
                Math.max(1, (int)Math.ceil(maxY) - (int)Math.floor(minY)));
    }

    @Override public void buildVertices(VertexConsumer consumer) {
        for (int i = 0; i < xy.length; i += 2) {
            consumer.addVertexWith2DPose(pose, xy[i], xy[i + 1]).setColor(colors[i / 2]);
        }
    }
    @Override public RenderPipeline pipeline() { return PIPELINE; }
    @Override public TextureSetup textureSetup() { return TEXTURE; }
    @Override public ScreenRectangle scissorArea() { return null; }
    @Override public ScreenRectangle bounds() { return bounds; }
}
