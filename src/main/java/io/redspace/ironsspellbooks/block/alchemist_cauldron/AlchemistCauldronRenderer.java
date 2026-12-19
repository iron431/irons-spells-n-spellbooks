package io.redspace.ironsspellbooks.block.alchemist_cauldron;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.gui.overlays.ScreenTooltipOverlay;
import it.unimi.dsi.fastutil.objects.ObjectIntImmutablePair;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector2i;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class AlchemistCauldronRenderer implements BlockEntityRenderer<AlchemistCauldronTile, AlchemistCauldronRenderer.State> {
    private record FloatingItem(ItemStackRenderState item, float x, float y, float z, float rotation) {}
    private record FluidLayer(TextureAtlasSprite sprite, int color, float opacity, int light) {}

    public static class State extends BlockEntityRenderState {
        public final List<FloatingItem> items = new ArrayList<>();
        public final List<FluidLayer> fluids = new ArrayList<>();
        public float waterOffset;
        public int waterFrame;
    }

    private final ItemModelResolver itemModelResolver;
    private final net.minecraft.client.resources.model.sprite.SpriteGetter sprites;

    public AlchemistCauldronRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
        this.sprites = context.sprites();
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(AlchemistCauldronTile cauldron, State state, float partialTick, Vec3 cameraPosition,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(cauldron, state, partialTick, cameraPosition, breakProgress);
        state.items.clear();
        state.fluids.clear();
        if (cauldron.getLevel() == null) return;

        int waterLevel = cauldron.getFluidAmount();
        state.waterOffset = cauldron.getLiquidSurfaceHeight();
        state.waterFrame = (int)((cauldron.getLevel().getGameTime() / 3L) % 32L);
        if (waterLevel > 0) {
            float totalFluid = waterLevel;
            float runningFluid = totalFluid;
            for (FluidStack fluid : cauldron.fluidInventory.fluids()) {
                var fluidId = fluid.getFluid().builtInRegistryHolder().key().identifier();
                var texture = net.minecraft.resources.Identifier.fromNamespaceAndPath("irons_spellbooks", "block/water_still");
                TextureAtlasSprite sprite = sprites.get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, texture));
                int color = cauldron.getAverageWaterColor();
                int skylight = state.lightCoords >> 4 & 15;
                int luminosity = Math.max(skylight, fluid.getFluidType().getLightLevel(fluid));
                int fluidLight = state.lightCoords & 0xF00000 | luminosity << 4;
                float opacity = runningFluid / totalFluid;
                runningFluid -= fluid.getAmount();
                state.fluids.add(new FluidLayer(sprite, color, opacity, fluidLight));
            }
        }

        var floatingItems = cauldron.inputItems;
        for (int i = 0; i < floatingItems.size(); i++) {
            ItemStack stack = floatingItems.get(i);
            if (!stack.isEmpty()) {
                double time = waterLevel > 0 ? cauldron.getLevel().getGameTime() + partialTick : 15;
                Vec2 offset = getFloatingItemOffset(time, i * 587);
                float rotation = (float)(((time + i * 213) / (i + 1) * 1.5) % 360);
                ItemStackRenderState itemState = new ItemStackRenderState();
                itemModelResolver.updateForTopItem(itemState, stack, ItemDisplayContext.FIXED, cauldron.getLevel(), null,
                        (int)cauldron.getBlockPos().asLong() + i);
                state.items.add(new FloatingItem(itemState, offset.x, state.waterOffset + i * 0.01f, offset.y, rotation));
            }
        }

        var player = Minecraft.getInstance().player;
        if (player != null && Math.abs(player.getX() - cauldron.getBlockPos().getX()) < 5
                && Math.abs(player.getY() - cauldron.getBlockPos().getY()) < 5
                && Math.abs(player.getZ() - cauldron.getBlockPos().getZ()) < 5
                && player.isCrouching()
                && Minecraft.getInstance().hitResult instanceof BlockHitResult hit
                && hit.getBlockPos().equals(cauldron.getBlockPos())) {
            List<Component> text = new ArrayList<>();
            text.add(Component.translatable("block.irons_spellbooks.alchemist_cauldron").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.WHITE));
            var fluids = cauldron.fluidInventory.fluids();
            if (fluids.isEmpty()) {
                text.add(Component.translatable("ui.irons_spellbooks.empty").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            } else {
                List<ObjectIntImmutablePair<MutableComponent>> fluidInfo = new ArrayList<>();
                for (int i = fluids.size() - 1; i >= 0; i--) {
                    var fluid = fluids.get(i);
                    fluidInfo.add(new ObjectIntImmutablePair<>(fluid.getFluidType().getDescription(fluid).copy().withStyle(ChatFormatting.DARK_AQUA), fluid.getAmount()));
                }
                for (ObjectIntImmutablePair<MutableComponent> info : fluidInfo) {
                    text.add(Component.literal("  ").append(info.left()).append(": ")
                            .append(Component.literal(info.rightInt() + "mb").withStyle(ChatFormatting.GOLD)));
                }
            }
            ScreenTooltipOverlay.renderTooltip(text, (sw, sh, mx, my, tw, th) -> new Vector2i(sw / 2 + 30, sh / 2 - th / 2));
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        for (FluidLayer fluid : state.fluids) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS), (pose, buffer) ->
                    renderFluidQuad(pose, buffer, fluid, state.waterOffset, state.waterFrame));
        }
        for (FloatingItem floating : state.items) {
            poseStack.pushPose();
            poseStack.translate(floating.x, floating.y, floating.z);
            poseStack.rotateDegrees(Axis.YP, floating.rotation);
            poseStack.rotateDegrees(Axis.XP, 90);
            poseStack.scale(0.4f, 0.4f, 0.4f);
            floating.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    private static void renderFluidQuad(PoseStack.Pose pose, VertexConsumer consumer, FluidLayer fluid, float y, int frame) {
        float padding = 1 / 16f;
        TextureAtlasSprite sprite = fluid.sprite;
        float u0 = sprite.getU(padding), u1 = sprite.getU(1 - padding);
        float frameSize = 1f / 32f;
        float v0 = sprite.getV((frame + padding) * frameSize), v1 = sprite.getV((frame + 1 - padding) * frameSize);
        int color = fluid.color;
        int r = (color >> 16) & 255, g = (color >> 8) & 255, b = color & 255;
        fluidVertex(pose, consumer, 1-padding, y, padding, u1, v0, r,g,b,fluid.opacity,fluid.light);
        fluidVertex(pose, consumer, padding, y, padding, u0, v0, r,g,b,fluid.opacity,fluid.light);
        fluidVertex(pose, consumer, padding, y, 1-padding, u0, v1, r,g,b,fluid.opacity,fluid.light);
        fluidVertex(pose, consumer, 1-padding, y, 1-padding, u1, v1, r,g,b,fluid.opacity,fluid.light);
    }

    private static void fluidVertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z,
                                    float u, float v, int r, int g, int b, float alpha, int light) {
        consumer.addVertex(pose, x, y, z).setColor(r, g, b, (int)(alpha * 255))
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    private static Vec2 getFloatingItemOffset(double time, int offset) {
        float xspeed = offset % 2 == 0 ? .0075f : .025f * (1 + (offset % 88) * .001f);
        float yspeed = offset % 2 == 0 ? .025f : .0075f * (1 + (offset % 88) * .001f);
        double x = (time + offset) * xspeed;
        x = (Math.abs((x % 2) - 1) + 1) / 2;
        double y = (time + offset + 4356) * yspeed;
        y = (Math.abs((y % 2) - 1) + 1) / 2;
        x = net.minecraft.util.Mth.lerp(x, -.2f, .75f);
        y = net.minecraft.util.Mth.lerp(y, -.2f, .75f);
        return new Vec2((float)x, (float)y);
    }
}
