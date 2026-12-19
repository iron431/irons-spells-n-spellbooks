package io.redspace.ironsspellbooks.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class RenderHelper {
    public static int colorLerp(float f, int colorA, int colorB) {
        int redA = (colorA >> 16) & 0xFF;
        int greenA = (colorA >> 8) & 0xFF;
        int blueA = colorA & 0xFF;
        int redB = (colorB >> 16) & 0xFF;
        int greenB = (colorB >> 8) & 0xFF;
        int blueB = colorB & 0xFF;
        return color255(
                (int) Mth.lerp(f, redA, redB),
                (int) Mth.lerp(f, greenA, greenB),
                (int) Mth.lerp(f, blueA, blueB)
        );
    }

    public static int color255(int pRed, int pGreen, int pBlue, int pAlpha) {
        return pAlpha << 24 | pRed << 16 | pGreen << 8 | pBlue;
    }

    public static int color255(int pRed, int pGreen, int pBlue) {
        return color255(pRed, pGreen, pBlue, 255);
    }

    public static int colorf(float pRed, float pGreen, float pBlue, float pAlpha) {
        return color255((int) (255 * pRed), (int) (255 * pGreen), (int) (255 * pBlue), (int) (255 * pAlpha));
    }

    public static int colorf(float pRed, float pGreen, float pBlue) {
        return colorf(pRed, pGreen, pBlue, 1f);
    }

    public static QuadBuilder quadBuilder() {
        return new QuadBuilder();
    }

    public static class QuadBuilder {
        List<Vector3f> verticies;
        List<Vector3f> normals;
        List<Vec2> uvs;
        List<Integer> colors;
        Integer light = null;
        Integer overlay = null;
        @Nullable Matrix4f matrix;

        private QuadBuilder() {
            this.verticies = new ArrayList<>();
            this.normals = new ArrayList<>();
            this.uvs = new ArrayList<>();
            this.colors = new IntArrayList();
        }

        public QuadBuilder vertex(float x, float y) {
            this.verticies.add(new Vector3f(x, y, 0));
            return this;
        }

        public QuadBuilder vertex(float x, float y, float z) {
            this.verticies.add(new Vector3f(x, y, z));
            return this;
        }

        public QuadBuilder uv(float u, float v) {
            this.uvs.add(new Vec2(u, v));
            return this;
        }


        public QuadBuilder normal(float x, float y, float z) {
            this.normals.add(new Vector3f(x, y, z));
            return this;
        }

        public QuadBuilder matrix(Matrix4f matrix) {
            this.matrix = matrix;
            return this;
        }

        /**
         * Color in the format 0-1f, rgba
         */
        public QuadBuilder color(Vector4f color) {
            this.colors.add(colorf(color.x, color.y, color.z, color.w));
            return this;
        }

        public QuadBuilder color(int color) {
            this.colors.add(color);
            return this;
        }

        /**
         * Color in the format 0-1f, rgb
         */
        public QuadBuilder color(Vector3f color) {
            return color(new Vector4f(color.x, color.y, color.z, 1f));
        }

        /**
         * Color in the format 0-1f, rgb
         */
        public QuadBuilder color(float r, float g, float b) {
            return color(r, g, b, 1f);
        }

        /**
         * Color in the format 0-1f, rgba
         */
        public QuadBuilder color(float r, float g, float b, float a) {
            return color(new Vector4f(r, g, b, a));
        }

        public QuadBuilder light(int light) {
            this.light = light;
            return this;
        }

        public QuadBuilder overlay(int overlay) {
            this.overlay = overlay;
            return this;
        }

        public void build(VertexConsumer consumer) {
            for (int i = 0; i < verticies.size(); i++) {
                var vertex = verticies.get(i);
                int color;
                if (colors.isEmpty()) {
                    color = 0xFFFFFF;
                } else if (colors.size() == 1 || colors.size() != verticies.size()) {
                    color = colors.get(0);
                } else {
                    color = colors.get(i);
                }
                if (matrix != null) {
                    vertex = matrix.transformPosition(vertex.x, vertex.y, vertex.z, new Vector3f());
                }
                consumer.addVertex(vertex.x, vertex.y, vertex.z).setColor(color);
                if (!uvs.isEmpty()) {
                    consumer.setUv(uvs.get(i).x, uvs.get(i).y);
                }
                if (!normals.isEmpty()) {
                    consumer.setNormal(normals.get(i).x, normals.get(i).y, normals.get(i).z);
                }
                if (light != null) {
                    consumer.setLight(light);
                }
                if (overlay != null) {
                    consumer.setOverlay(overlay);
                }
            }
        }

        /**
         * Draw the four-corner quad through Minecraft 26.3's retained GUI extraction API.
         * The research-screen quads are parallelograms, represented as transformed
         * gradient rectangles so they are queued rather than emitted immediately.
         */
        public void build(GuiGraphicsExtractor graphics) {
            if (verticies.size() < 4) return;
            Vector3f a = verticies.get(0);
            Vector3f b = verticies.get(1);
            Vector3f d = verticies.get(3);
            float dx = b.x - a.x;
            float dy = b.y - a.y;
            float length = (float)Math.sqrt(dx * dx + dy * dy);
            float wx = d.x - a.x;
            float wy = d.y - a.y;
            float width = (float)Math.sqrt(wx * wx + wy * wy);
            if (length <= 0 || width <= 0) return;
            float angle = (float)Math.atan2(dy, dx) - (float)(Math.PI * .5);
            int startColor = colors.isEmpty() ? 0xFFFFFFFF : colors.get(0);
            int endColor = colors.size() > 1 ? colors.get(1) : startColor;
            graphics.pose().pushMatrix();
            graphics.pose().translate(a.x, a.y);
            graphics.pose().rotate(angle);
            graphics.fillGradient((int)-Math.ceil(width * .5f), 0, (int)Math.ceil(width * .5f), (int)Math.ceil(length), startColor, endColor);
            graphics.pose().popMatrix();
        }
    }

    /**
     * Minecraft 26.3 owns the render pipeline definitions. These compatibility
     * factories map the mod's former custom states onto the closest supported
     * emissive/swirl render types without depending on removed RenderStateShard APIs.
     */
    public static final class CustomerRenderType {
        private CustomerRenderType() {}

        public static final Function<Identifier, RenderType> PYRIUM_STAFF_ORB =
                Util.memoize(texture -> net.minecraft.client.renderer.rendertype.RenderTypes.energySwirl(texture, 0, 0));

        public static RenderType darkGlow(Identifier texture) {
            return net.minecraft.client.renderer.rendertype.RenderTypes.energySwirl(texture, 0, 0);
        }

        public static RenderType magic(Identifier texture) {
            return net.minecraft.client.renderer.rendertype.RenderTypes.energySwirl(texture, 0, 0);
        }

        public static RenderType magicNoCull(Identifier texture) {
            return net.minecraft.client.renderer.rendertype.RenderTypes.energySwirl(texture, 0, 0);
        }

        public static RenderType magicSwirl(Identifier texture, float u, float v) {
            return net.minecraft.client.renderer.rendertype.RenderTypes.energySwirl(texture, u, v);
        }
    }
}