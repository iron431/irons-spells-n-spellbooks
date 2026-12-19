package io.redspace.ironsspellbooks.block.statue.tyros_statue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.geckolib.renderer.base.RenderPassInfo;
import io.redspace.ironslib.statue.block.statue_block.AbstractStatueBlock;
import io.redspace.ironslib.statue.block.statue_block.StaticModel;
import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlockEntity;
import io.redspace.ironslib.statue.block.statue_block.player.PlayerStatueBlockRenderer;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public class TyrosStatueBlockRenderer implements BlockEntityRenderer<DecorativeStatueBlockEntity, TyrosStatueBlockRenderer.TyrosRenderState> {
    public static class TyrosRenderState extends PlayerStatueBlockRenderer.PlayerStatueBlockRenderState {
        public ItemStackRenderState heldWeapon;
        public boolean renderCrumblingOverlay;
    }

    private final StaticModel model;
    private final ItemModelResolver itemModelResolver;

    public TyrosStatueBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
        this.model = new StaticModel(IronsSpellbooks.id("geo/statue/tyros_statue"), IronsSpellbooks.id("textures/entity/statue/tyros.png")) {
            @Override
            public RenderType getRenderType(PlayerStatueBlockRenderer.PlayerStatueBlockRenderState renderState, Identifier texture) {
                if (renderState instanceof TyrosRenderState tyros
                        && tyros.renderCrumblingOverlay && tyros.breakProgress != null) {
                    int stage = Mth.clamp(tyros.breakProgress.progress(), 0, 9);
                    return Minecraft.getInstance().gameRenderer.useImprovedTransparency()
                            ? ModelBakery.DESTROY_TYPES_OIT.get(stage)
                            : ModelBakery.DESTROY_TYPES.get(stage);
                }
                return RenderTypes.entityCutout(texture);
            }

            @Override
            public void submitRenderTasks(RenderPassInfo<PlayerStatueBlockRenderer.PlayerStatueBlockRenderState> pass,
                                          OrderedSubmitNodeCollector collector, RenderType renderType) {
                TyrosRenderState breakingState = pass.renderState() instanceof TyrosRenderState tyros
                        && tyros.renderCrumblingOverlay && tyros.breakProgress != null ? tyros : null;
                PoseStack modelPoseStack = pass.poseStack();
                collector.submitCustomGeometry(modelPoseStack, renderType, (submittedPose, buffer) -> {
                    modelPoseStack.pushPose();
                    try {
                        // GeckoLib defers model geometry submission. Restore the exact
                        // pose captured when the render pass was created before emitting
                        // vertices; using the mutable outer pose stack here shifts bones
                        // into the camera and makes parts of the statue fill the screen.
                        modelPoseStack.last().set(submittedPose);

                        final VertexConsumer renderBuffer = breakingState != null
                                ? new SheetedDecalTextureGenerator(buffer, breakingState.breakProgress.cameraPose(), 1.0F)
                                : buffer;

                        pass.renderPosed(() -> pass.model().render(
                                pass, renderBuffer, pass.packedLight(), pass.packedOverlay(), pass.renderColor()
                        ));
                    } finally {
                        modelPoseStack.popPose();
                    }
                });
            }

            @Override
            public boolean firePreRenderEvent(RenderPassInfo<PlayerStatueBlockRenderer.PlayerStatueBlockRenderState> pass, SubmitNodeCollector renderTasks) {
                pass.model().getBone("right_arm").ifPresent(rightArm -> pass.addPerBoneRender(rightArm, (bonePass, bone, collector) -> {
                    if (bonePass.renderState() instanceof TyrosRenderState tyros
                            && !tyros.renderCrumblingOverlay && tyros.heldWeapon != null) {
                        PoseStack weaponPose = bonePass.poseStack();
                        // Per-bone tasks are submitted at the bone pivot in GeckoLib 26.3.
                        // The 1.21.1 renderBone callback ran after the pivot was reversed;
                        // restore that exact bone-local origin before applying the legacy item pose.
                        bone.translateAwayFromPivotPoint(weaponPose);
                        weaponPose.translate(0.25f, 1.0f, 0.2f);
                        weaponPose.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(180)));
                        weaponPose.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(90)));
                        weaponPose.mulPose(new Matrix4f().rotation(Axis.ZP.rotationDegrees(70)));
                        tyros.heldWeapon.submit(weaponPose, collector, bonePass.packedLight(), bonePass.packedOverlay(), 0);
                    }
                }));
                return true;
            }
        };
    }

    @Override
    public TyrosRenderState createRenderState() {
        return new TyrosRenderState();
    }

    @Override
    public void extractRenderState(DecorativeStatueBlockEntity statueBlock, TyrosRenderState state,
                                   float partialTick, Vec3 cameraPosition,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(statueBlock, state, partialTick, cameraPosition, breakProgress);
        state.blockState = statueBlock.getBlockState();
        state.statueTextureHolder = null;
        state.statueData = null;
        state.heldWeapon = new ItemStackRenderState();

        // Reuse the real Hellrazor item, but force the original grey stone_scythe model.
        ItemStack weapon = ItemRegistry.HELLRAZOR.get().getDefaultInstance();
        weapon.set(DataComponents.ITEM_MODEL, IronsSpellbooks.id("stone_scythe"));
        itemModelResolver.updateForTopItem(state.heldWeapon, weapon, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                statueBlock.getLevel(), null, (int) statueBlock.getBlockPos().asLong());

        if (statueBlock.isPrimary()) {
            state.statueTextureHolder = io.redspace.ironslib.statue.client.StatueTextureManager.NULL;
        }
    }

    // The model is a 2x4x2 multiblock and extends beyond the primary block's
    // unit AABB. Keep the original 1.21.1 infinite render bounds so camera
    // frustum changes cannot incorrectly cull the statue.
    @Override
    public AABB getRenderBoundingBox(DecorativeStatueBlockEntity blockEntity) {
        return AABB.INFINITE;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public void submit(TyrosRenderState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState camera) {
        if (!(state.blockState.getBlock() instanceof AbstractStatueBlock statue)) {
            return;
        }

        boolean renderStatue = state.statueTextureHolder != null;
        boolean renderCracks = state.breakProgress != null;
        if (!renderStatue && !renderCracks) {
            return;
        }

        poseStack.pushPose();

        // Only the primary block draws the statue normally. If another part of
        // the 2x4x2 multiblock is being hit, move that part's renderer back to
        // the common origin so its crack overlay covers the complete model.
        if (!renderStatue) {
            poseStack.translate(
                    -state.blockState.getValue(AbstractStatueBlock.X_POS),
                    -state.blockState.getValue(AbstractStatueBlock.Y_POS),
                    -state.blockState.getValue(AbstractStatueBlock.Z_POS)
            );
        }

        poseStack.translate(statue.xSize * .5f, 0, statue.zSize * .5f);
        poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(
                -RotationSegment.convertToDegrees(state.blockState.getValue(SkullBlock.ROTATION)))));
        // Original Tyros render scale from 1.21.1.
        poseStack.scale(1.7f, 1.7f, 1.7f);

        if (renderStatue) {
            model.performRenderPass(state, poseStack, collector, camera);
        }

        if (renderCracks) {
            state.renderCrumblingOverlay = true;
            try {
                model.performRenderPass(state, poseStack, collector, camera);
            } finally {
                state.renderCrumblingOverlay = false;
            }
        }

        poseStack.popPose();
    }
}
