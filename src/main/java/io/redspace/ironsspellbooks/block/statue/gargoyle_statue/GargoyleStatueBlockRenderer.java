package io.redspace.ironsspellbooks.block.statue.gargoyle_statue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.redspace.ironslib.statue.block.statue_block.StaticModel;
import io.redspace.ironslib.statue.block.statue_block.decorative.DecorativeStatueBlockEntity;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class GargoyleStatueBlockRenderer implements BlockEntityRenderer<DecorativeStatueBlockEntity> {
    // the wings and horns reach past the block
    private static final AABB RENDER_BOUNDS = new AABB(-0.5, 0, -0.5, 1.5, 2.5, 1.5);

    private final StaticModel model = new StaticModel(IronsSpellbooks.MODID, "gargoyle");

    public GargoyleStatueBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull DecorativeStatueBlockEntity statueBlock, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!statueBlock.isPrimary()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5f, 0, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(-RotationSegment.convertToDegrees(statueBlock.getBlockState().getValue(GargoyleStatueBlock.ROTATION))));
        this.model.render(poseStack, RenderType::entityCutoutNoCull, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(@NotNull DecorativeStatueBlockEntity blockEntity) {
        return RENDER_BOUNDS.move(blockEntity.getBlockPos());
    }
}
