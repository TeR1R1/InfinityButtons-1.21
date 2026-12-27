package net.larsmans.infinitybuttons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
//? if >=1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}

/**
 * Shared client-only base {@link BlockEntityRenderer} for mod-compat animated button renderers.
 * Centralizes the cross-version {@code BlockEntityRenderer.render} signature bridge and common
 * block-orientation matrix transforms using only vanilla Minecraft and Blaze3D APIs.
 *
 * @param <T> the block entity type rendered by the concrete compat renderer
 */
public abstract class AbstractCompatBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    protected AbstractCompatBlockEntityRenderer() {
    }

    //? if >=1.21.5 {
    /*@Override
    public final void render(
            T blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        renderBlockEntity(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }
    *///?} else {
    @Override
    public final void render(
            T blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        renderBlockEntity(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }
    //?}

    protected abstract void renderBlockEntity(
            T blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    );

    protected static void applyFaceAndFacingTransform(PoseStack poseStack, AttachFace face, Direction facing) {
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        switch (face) {
            case WALL -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
            case CEILING -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0f));
            case FLOOR -> {
            }
        }
        poseStack.translate(-0.5f, -0.5f, -0.5f);
    }

    protected static float facingToYRot(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }
}
