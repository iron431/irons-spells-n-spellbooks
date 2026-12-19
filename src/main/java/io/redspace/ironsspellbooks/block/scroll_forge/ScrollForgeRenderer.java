package io.redspace.ironsspellbooks.block.scroll_forge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ScrollForgeRenderer implements BlockEntityRenderer<ScrollForgeTile, ScrollForgeRenderer.State> {
    private static final Identifier PAPER_TEXTURE = Identifier.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/block/scroll_forge_paper.png");
    public static class State extends BlockEntityRenderState {
        @Nullable public ItemStackRenderState ink;
        @Nullable public ItemStackRenderState focus;
        public boolean paper;
        public int facingDegrees;
    }

    private final ItemModelResolver itemModelResolver;
    public ScrollForgeRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(ScrollForgeTile tile, State state, float partialTick, Vec3 cameraPosition,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        ItemStack inkStack = tile.getStackInSlot(0);
        ItemStack focusStack = tile.getStackInSlot(2);
        ItemStack paperStack = tile.getStackInSlot(1);
        state.ink = null;
        state.focus = null;
        if (!inkStack.isEmpty() && inkStack.getItem() instanceof InkItem) {
            state.ink = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(state.ink, inkStack, ItemDisplayContext.FIXED, tile.getLevel(), null, (int)tile.getBlockPos().asLong());
        }
        if (!focusStack.isEmpty() && focusStack.is(ModTags.SCHOOL_FOCUS)) {
            state.focus = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(state.focus, focusStack, ItemDisplayContext.FIXED, tile.getLevel(), null, (int)tile.getBlockPos().asLong()+1);
        }
        state.paper = !paperStack.isEmpty() && paperStack.is(Items.PAPER);
        state.facingDegrees = 0;
        if (tile.getLevel() != null && tile.getLevel().getBlockState(tile.getBlockPos()).getBlock() instanceof ScrollForgeBlock) {
            Direction facing = tile.getLevel().getBlockState(tile.getBlockPos()).getValue(BlockStateProperties.HORIZONTAL_FACING);
            state.facingDegrees = switch (facing) {
                case NORTH -> 180;
                case EAST -> 90;
                case WEST -> -90;
                default -> 0;
            };
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.ink != null) submitItem(state.ink, 0.175, 0.876, 0.25, 15, state, poseStack, collector);
        if (state.focus != null) submitItem(state.focus, 0.75, 0.876, 0.4, 5, state, poseStack, collector);
        if (state.paper) {
            poseStack.pushPose();
            rotatePoseWithBlock(poseStack, state.facingDegrees);
            poseStack.translate(0.5, 0.876, 0.7);
            poseStack.rotateDegrees(Axis.YP, 85);
            poseStack.rotateDegrees(Axis.XP, 180);
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(PAPER_TEXTURE), (pose, consumer) -> drawQuad(0.45f, pose, consumer, state.lightCoords));
            poseStack.popPose();
        }
    }

    private void submitItem(ItemStackRenderState item, double x, double y, double z, float rotation,
                            State state, PoseStack poseStack, SubmitNodeCollector collector) {
        poseStack.pushPose();
        rotatePoseWithBlock(poseStack, state.facingDegrees);
        poseStack.translate(x, y, z);
        poseStack.rotateDegrees(Axis.XP, -90);
        poseStack.rotateDegrees(Axis.YP, 180);
        poseStack.rotateDegrees(Axis.ZP, -rotation);
        poseStack.scale(0.45f, 0.45f, 0.45f);
        item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static void drawQuad(float width, PoseStack.Pose pose, VertexConsumer consumer, int light) {
        float h = width * 0.5f;
        vertex(pose, consumer, -h, -h, 0, 0, 1, light);
        vertex(pose, consumer, h, -h, 0, 0, 0, light);
        vertex(pose, consumer, h, h, 0, 1, 0, light);
        vertex(pose, consumer, -h, h, 0, 1, 1, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, int light) {
        consumer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, -1, 0);
    }

    private static void rotatePoseWithBlock(PoseStack poseStack, int degrees) {
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.rotateDegrees(Axis.YP, degrees);
        poseStack.translate(-0.5, -0.5, -0.5);
    }
}
