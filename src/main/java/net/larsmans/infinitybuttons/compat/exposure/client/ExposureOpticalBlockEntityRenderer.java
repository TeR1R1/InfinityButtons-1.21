package net.larsmans.infinitybuttons.compat.exposure.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalAnimation;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalBlockEntity;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * Client-only BlockEntityRenderer for Exposure optical-mechanical buttons.
 * Renders glowing printing texture and depressing platen for {@code lightroom_print_button}.
 */
public class ExposureOpticalBlockEntityRenderer implements BlockEntityRenderer<ExposureOpticalBlockEntity> {

    private static final double IDLE_ANIMATION_CULL_DIST_SQ = 32.0 * 32.0;

    // Exposure block textures (with vanilla fallbacks resolved cleanly by atlas)
    private static final ResourceLocation LIGHTROOM_TOP = exposureBlock("lightroom_top");
    private static final ResourceLocation LIGHTROOM_TOP_PRINTING = exposureBlock("lightroom_top_printing");
    private static final ResourceLocation LIGHTROOM_FRONT = exposureBlock("lightroom_front");
    private static final ResourceLocation LIGHTROOM_FRONT_PRINTING = exposureBlock("lightroom_front_printing");
    private static final ResourceLocation LIGHTROOM_SIDE = exposureBlock("lightroom_side");
    private static final ResourceLocation LIGHTROOM_BOTTOM = exposureBlock("lightroom_bottom");

    public ExposureOpticalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation exposureBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(ExposureCompat.EXPOSURE_MOD_ID, "block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            ExposureOpticalBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        renderInternal(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay, cameraPos);
    }
    *///?} else {
    @Override
    public void render(
            ExposureOpticalBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        renderInternal(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay, cameraPos);
    }
    //?}

    private void renderInternal(
            ExposureOpticalBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof ExposureOpticalButton opticalButton)) {
            return;
        }

        ExposureOpticalButton.Variant variant = opticalButton.getVariant();
        float progress = blockEntity.getInterpolatedProgress(partialTick);
        float afterglow = blockEntity.getAfterglowFactor(partialTick);
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : variant.defaultFace();
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        boolean isNearCamera = cameraPos == null
                || blockEntity.getBlockPos().distToCenterSqr(cameraPos) <= IDLE_ANIMATION_CULL_DIST_SQ;
        boolean shouldAnimate = pressed || progress > 0.001f
                || afterglow > 0.001f || isNearCamera;

        ExposureOpticalAnimation.OpticalPose pose = shouldAnimate
                ? ExposureOpticalAnimation.solvePose(
                        variant,
                        progress,
                        blockEntity.getInterpolatedPhaseTicks(partialTick),
                        pressed,
                        afterglow
                )
                : ExposureOpticalAnimation.OpticalPose.restFor(variant);

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        renderLightroomPrint(poseStack, bufferSource, atlas, pressed, pose, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void renderLightroomPrint(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            boolean pressed,
            ExposureOpticalAnimation.OpticalPose pose,
            int packedLight,
            int packedOverlay
    ) {
        VertexConsumer cutout = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        TextureAtlasSprite topSprite = atlas.apply(pressed ? LIGHTROOM_TOP_PRINTING : LIGHTROOM_TOP);
        TextureAtlasSprite frontSprite = atlas.apply(pressed ? LIGHTROOM_FRONT_PRINTING : LIGHTROOM_FRONT);
        TextureAtlasSprite sideSprite = atlas.apply(LIGHTROOM_SIDE);
        TextureAtlasSprite bottomSprite = atlas.apply(LIGHTROOM_BOTTOM);

        int housingLight = pressed ? LightTexture.FULL_BRIGHT : packedLight;

        // Main tabletop lightroom console box [2, 0, 2] -> [14, 4.5, 14] with proportional per-face UVs
        PixelBoxRenderer.renderBox(poseStack, cutout,
                2.0f, 0.0f, 2.0f, 14.0f, 4.5f, 14.0f,
                topSprite, 2.0f, 2.0f, 14.0f, 14.0f,
                bottomSprite, 2.0f, 2.0f, 14.0f, 14.0f,
                frontSprite, 2.0f, 11.5f, 14.0f, 16.0f,
                sideSprite, 2.0f, 11.5f, 14.0f, 16.0f,
                sideSprite, 2.0f, 11.5f, 14.0f, 16.0f,
                sideSprite, 2.0f, 11.5f, 14.0f, 16.0f,
                255, 255, 255, 255, housingLight, packedOverlay, true);

        // Depressing top print platen [3.2, 4.5, 3.2] -> [12.8, platenTop, 12.8]
        float platenTop = Math.max(4.6f, 6.0f - pose.platenDepressPx());
        float platenSideV1 = Math.max(0.0f, 16.0f - platenTop);
        PixelBoxRenderer.BoxFaceUvs platenUvs = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
                new PixelBoxRenderer.FaceUv(3.2f, platenSideV1, 12.8f, 11.5f),
                new PixelBoxRenderer.FaceUv(3.2f, 3.2f, 12.8f, 12.8f),
                new PixelBoxRenderer.FaceUv(3.2f, 3.2f, 12.8f, 12.8f)
        );
        PixelBoxRenderer.renderBox(poseStack.last(), cutout, topSprite,
                3.2f, 4.5f, 3.2f, 12.8f, platenTop, 12.8f,
                platenUvs, 255, 255, 255, 255, housingLight, packedOverlay, true);

        // Warm darkroom red safelight glow overlay
        if (pose.safelightGlow() > 0.15f) {
            VertexConsumer glow = bufferSource.getBuffer(
                    RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
            );
            int alpha = Math.max(20, Math.min(180, Math.round(pose.safelightGlow() * 170.0f)));
            PixelBoxRenderer.renderBox(poseStack.last(), glow, topSprite,
                    3.0f, 4.4f, 3.0f, 13.0f, platenTop + 0.15f, 13.0f,
                    platenUvs, 235, 58, 48, alpha, LightTexture.FULL_BRIGHT, packedOverlay, false);
        }
    }

    private static void applyFaceAndFacingTransform(PoseStack poseStack, AttachFace face, Direction facing) {
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        switch (face) {
            case FLOOR -> {
            }
            case CEILING -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0f));
            case WALL -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        }
        poseStack.translate(-0.5f, -0.5f, -0.5f);
    }

    private static float facingToYRot(Direction facing) {
        return switch (facing) {
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            case EAST -> 270.0f;
            default -> 0.0f;
        };
    }
}
