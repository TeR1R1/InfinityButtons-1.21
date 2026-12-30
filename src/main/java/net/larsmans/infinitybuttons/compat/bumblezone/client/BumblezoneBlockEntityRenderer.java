package net.larsmans.infinitybuttons.compat.bumblezone.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedBlockEntity;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimation;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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
 * Client-only BlockEntityRenderer for The Bumblezone animated buttons.
 * Uses exclusively native {@code the_bumblezone:block/...} textures across all 24
 * {@code (AttachFace, Direction)} orientations, degrades cleanly to static poses when
 * {@code buttonAnimations} is disabled, and culls idle animations beyond 32 blocks.
 */
public class BumblezoneBlockEntityRenderer extends AbstractCompatBlockEntityRenderer<BumblezoneAnimatedBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    // Exclusively native The Bumblezone block textures
    private static final ResourceLocation GLISTERING_HONEY_CRYSTAL_TEX =
            bumblezoneBlock("glistering_honey_crystal/glistering_honey_crystal_1");
    private static final ResourceLocation ROYAL_JELLY_TOP_TEX =
            bumblezoneBlock("royal_jelly_block_top");
    private static final ResourceLocation ROYAL_JELLY_SIDE_TEX =
            bumblezoneBlock("royal_jelly_block_side");
    private static final ResourceLocation ROYAL_JELLY_BOTTOM_TEX =
            bumblezoneBlock("royal_jelly_block_bottom");
    private static final ResourceLocation LUMINESCENT_WAX_CHANNEL_TEX =
            bumblezoneBlock("luminescent_wax/channel");

    public BumblezoneBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation bumblezoneBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(BumblezoneCompat.BUMBLEZONE_MOD_ID, "block/" + path);
    }

    @Override
    protected void renderBlockEntity(
            BumblezoneAnimatedBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof BumblezoneAnimatedButton bumblezoneButton)) {
            return;
        }

        BumblezoneAnimatedButton.Variant variant = bumblezoneButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        BumblezoneAnimation.BumblezonePose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = BumblezoneAnimation.BumblezonePose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? BumblezoneAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow,
                            blockEntity.getInterpolatedSpinPhaseDeg(partialTick),
                            blockEntity.getInterpolatedWavePhaseCycles(partialTick)
                    )
                    : BumblezoneAnimation.BumblezonePose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = BumblezoneAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        switch (variant) {
            case GLISTERING_HONEY_CRYSTAL -> renderGlisteringHoneyCrystal(
                    poseStack, bufferSource, atlas, pose, packedLight, packedOverlay);
            case ROYAL_JELLY -> renderRoyalJelly(
                    poseStack, bufferSource, atlas, pose, packedLight, packedOverlay);
            case LUMINESCENT_WAX -> renderLuminescentWax(
                    poseStack, bufferSource, atlas, pose, packedLight, packedOverlay);
        }

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderGlisteringHoneyCrystal(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            BumblezoneAnimation.BumblezonePose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite crystalSprite = atlas.apply(GLISTERING_HONEY_CRYSTAL_TEX);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                crystalSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                crystalSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                crystalSprite, 4.0f, sideV1, 12.0f, 16.0f,
                crystalSprite, 4.0f, sideV1, 12.0f, 16.0f,
                crystalSprite, 4.0f, sideV1, 12.0f, 16.0f,
                crystalSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 226,
                packedLight, packedOverlay, true);

        // Resonant crystal facet shimmer using the same native honey crystal texture
        int glowAlpha = Math.max(48, Math.min(235, Math.round(pose.glowAlpha() * 225.0f)));
        float crestY = h + 0.10f + pose.accentLiftPx() * 0.45f;
        poseStack.pushPose();
        poseStack.translate(0.5f, crestY * PX, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
        poseStack.translate(-0.5f, -crestY * PX, -0.5f);
        PixelBoxRenderer.renderBox(poseStack, consumer, 5.5f, crestY, 5.5f, 10.5f, crestY + 0.65f, 10.5f,
                crystalSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                crystalSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                crystalSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                crystalSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                crystalSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                crystalSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                255, 232, 140, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);
        poseStack.popPose();
    }

    private static void renderRoyalJelly(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            BumblezoneAnimation.BumblezonePose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite topSprite = atlas.apply(ROYAL_JELLY_TOP_TEX);
        TextureAtlasSprite sideSprite = atlas.apply(ROYAL_JELLY_SIDE_TEX);
        TextureAtlasSprite bottomSprite = atlas.apply(ROYAL_JELLY_BOTTOM_TEX);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                topSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                bottomSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 224,
                packedLight, packedOverlay, true);

        // Viscous glossy royal jelly meniscus cap
        int glowAlpha = Math.max(36, Math.min(200, Math.round(pose.glowAlpha() * 190.0f)));
        float capY = h + 0.04f + pose.accentLiftPx() * 0.25f;
        PixelBoxRenderer.renderBox(poseStack, consumer, 5.0f, capY, 5.0f, 11.0f, capY + 0.40f, 11.0f,
                topSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                bottomSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                sideSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                sideSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                sideSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                sideSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                255, 220, 110, glowAlpha,
                packedLight, packedOverlay, false);
    }

    private static void renderLuminescentWax(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            BumblezoneAnimation.BumblezonePose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite waxSprite = atlas.apply(LUMINESCENT_WAX_CHANNEL_TEX);
        VertexConsumer solidConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, solidConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                waxSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                waxSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                waxSprite, 4.0f, sideV1, 12.0f, 16.0f,
                waxSprite, 4.0f, sideV1, 12.0f, 16.0f,
                waxSprite, 4.0f, sideV1, 12.0f, 16.0f,
                waxSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);

        // Luminescent wax glow core using the same native luminescent wax channel texture
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int glowAlpha = Math.max(50, Math.min(245, Math.round(pose.glowAlpha() * 240.0f)));
        float crestY = h + 0.05f + pose.accentLiftPx() * 0.30f;
        PixelBoxRenderer.renderBox(poseStack, glowConsumer, 5.2f, crestY, 5.2f, 10.8f, crestY + 0.50f, 10.8f,
                waxSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                waxSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                waxSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                waxSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                waxSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                waxSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                255, 244, 150, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);
    }
}
