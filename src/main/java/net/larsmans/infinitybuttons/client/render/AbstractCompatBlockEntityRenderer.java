package net.larsmans.infinitybuttons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * Shared client-only base {@link BlockEntityRenderer} for mod-compat animated button renderers.
 * Centralizes the cross-version {@code BlockEntityRenderer.render} signature bridge, camera
 * position forwarding, global {@code buttonAnimations} toggle checks, 32-block idle animation
 * distance culling, and common block-orientation matrix transforms using only vanilla Minecraft
 * and Blaze3D APIs.
 *
 * @param <T> the block entity type rendered by the concrete compat renderer
 */
public abstract class AbstractCompatBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    public static final double IDLE_ANIMATION_CULL_DIST_SQ = 32.0 * 32.0;
    private static final float IDLE_ACTIVITY_EPSILON = 0.001f;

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
        renderBlockEntity(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay, cameraPos);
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
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        renderBlockEntity(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay, cameraPos);
    }
    //?}

    protected abstract void renderBlockEntity(
            T blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    );

    protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
    }

    public static boolean isButtonAnimationsEnabled() {
        return InfinityButtonsConfig.client().buttonAnimations();
    }

    public static boolean isWithinIdleAnimationRange(BlockPos pos, Vec3 cameraPos) {
        return pos == null || cameraPos == null || pos.distToCenterSqr(cameraPos) <= IDLE_ANIMATION_CULL_DIST_SQ;
    }

    public static boolean shouldAnimateIdle(
            BlockPos pos,
            Vec3 cameraPos,
            boolean pressed,
            float progress,
            float afterglow
    ) {
        return pressed
                || progress > IDLE_ACTIVITY_EPSILON
                || afterglow > IDLE_ACTIVITY_EPSILON
                || isWithinIdleAnimationRange(pos, cameraPos);
    }

    public static void applyFaceAndFacingTransform(PoseStack poseStack, AttachFace face, Direction facing) {
        poseStack.translate(0.5f, 0.5f, 0.5f);
        float yRot = face == AttachFace.CEILING
                ? facingToYRot(facing) + 180.0f
                : facingToYRot(facing);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        switch (face) {
            case WALL -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
            case CEILING -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0f));
            case FLOOR -> {
            }
        }
        poseStack.translate(-0.5f, -0.5f, -0.5f);
    }

    public static float facingToYRot(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }
}
