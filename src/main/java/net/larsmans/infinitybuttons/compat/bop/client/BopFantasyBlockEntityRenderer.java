package net.larsmans.infinitybuttons.compat.bop.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyBlockEntity;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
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
 * Client-only BlockEntityRenderer for Biomes O' Plenty fantasy biome buttons.
 * Renders verified BoP base textures, fullbright breathing emissive overlays,
 * and articulated 3D biome accents across all 24 {@code (AttachFace, Direction)}
 * orientations with smooth {@code partialTick}-interpolated nonlinear easing.
 */
public class BopFantasyBlockEntityRenderer extends AbstractCompatBlockEntityRenderer<BopFantasyBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    // Verified Biomes O' Plenty block textures (1.21.1, 1.21.4, 1.21.5)
    private static final ResourceLocation GLOWSHROOM_TEX = bopBlock("glowshroom_block");
    private static final ResourceLocation ROSE_QUARTZ_TEX = bopBlock("rose_quartz_block");
    private static final ResourceLocation POROUS_FLESH_TEX = bopBlock("porous_flesh");
    private static final ResourceLocation FLESH_TEX = bopBlock("flesh");
    private static final ResourceLocation BRIMSTONE_TOP_TEX = bopBlock("brimstone_fumarole");
    private static final ResourceLocation BRIMSTONE_SIDE_TEX = bopBlock("brimstone_fumarole_side");

    // Custom animated emissive overlays
    private static final ResourceLocation GLOWSHROOM_OVERLAY = ibOverlay("glowshroom_button_glow");
    private static final ResourceLocation ROSE_QUARTZ_OVERLAY = ibOverlay("rose_quartz_shimmer");
    private static final ResourceLocation FLESH_OVERLAY = ibOverlay("flesh_pulse_overlay");
    private static final ResourceLocation BRIMSTONE_OVERLAY = ibOverlay("brimstone_ember_glow");

    public BopFantasyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation bopBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(BopCompat.BOP_MOD_ID, "block/" + path);
    }

    private static ResourceLocation ibOverlay(String path) {
        return ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "block/bop/" + path);
    }

    @Override
    protected void renderBlockEntity(
            BopFantasyBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof BopFantasyButton fantasyButton)) {
            return;
        }

        BopFantasyButton.Variant variant = fantasyButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        BopFantasyAnimation.FantasyButtonPose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = BopFantasyAnimation.FantasyButtonPose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? BopFantasyAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow,
                            blockEntity.getInterpolatedSpinPhaseDeg(partialTick),
                            blockEntity.getInterpolatedWavePhaseCycles(partialTick)
                    )
                    : BopFantasyAnimation.FantasyButtonPose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        // Apply tactile squash-and-stretch and spring micro-tilt anchored at the button base center
        // with geometric lift compensation so tilted corners never clip into the mounting surface.
        float liftY = BopFantasyAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderBaseButton(poseStack, bufferSource, atlas, variant, pressed, pose, packedLight, packedOverlay);
        renderEmissiveOverlay(poseStack, bufferSource, atlas, variant, pose, packedOverlay);
        renderBiomeAccent(poseStack, bufferSource, atlas, variant, pressed, pose, packedLight, packedOverlay);

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderBaseButton(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            BopFantasyButton.Variant variant,
            boolean pressed,
            BopFantasyAnimation.FantasyButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite topSprite;
        TextureAtlasSprite sideSprite;
        int alpha = 255;
        RenderType renderType;

        switch (variant) {
            case GLOWSHROOM -> {
                topSprite = atlas.apply(GLOWSHROOM_TEX);
                sideSprite = topSprite;
                renderType = RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
            }
            case ROSE_QUARTZ -> {
                topSprite = atlas.apply(ROSE_QUARTZ_TEX);
                sideSprite = topSprite;
                alpha = 232;
                renderType = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
            }
            case FLESH -> {
                topSprite = atlas.apply(pressed ? FLESH_TEX : POROUS_FLESH_TEX);
                sideSprite = topSprite;
                renderType = RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
            }
            case BRIMSTONE_FUMAROLE -> {
                topSprite = atlas.apply(BRIMSTONE_TOP_TEX);
                sideSprite = atlas.apply(BRIMSTONE_SIDE_TEX);
                renderType = RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
            }
            default -> throw new IllegalStateException("Unexpected variant: " + variant);
        }

        VertexConsumer consumer = bufferSource.getBuffer(renderType);
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                topSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, alpha,
                packedLight, packedOverlay, true);
    }

    private static void renderEmissiveOverlay(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            BopFantasyButton.Variant variant,
            BopFantasyAnimation.FantasyButtonPose pose,
            int packedOverlay
    ) {
        ResourceLocation overlayId = switch (variant) {
            case GLOWSHROOM -> GLOWSHROOM_OVERLAY;
            case ROSE_QUARTZ -> ROSE_QUARTZ_OVERLAY;
            case FLESH -> FLESH_OVERLAY;
            case BRIMSTONE_FUMAROLE -> BRIMSTONE_OVERLAY;
        };
        TextureAtlasSprite overlay = atlas.apply(overlayId);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );

        int glowAlpha = Math.max(24, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.scale(pose.glowScale(), 1.0f, pose.glowScale());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        PixelBoxRenderer.renderBox(poseStack, consumer, 3.92f, 0.02f, 3.92f, 12.08f, h + 0.06f, 12.08f,
                overlay, 4.0f, 4.0f, 12.0f, 12.0f,
                overlay, 4.0f, 4.0f, 12.0f, 12.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                overlay, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);

        poseStack.popPose();
    }

    private static void renderBiomeAccent(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            BopFantasyButton.Variant variant,
            boolean pressed,
            BopFantasyAnimation.FantasyButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        float h = pose.buttonHeightPx();
        float lift = pose.accentLiftPx();
        int glowAlpha = Math.max(40, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));

        switch (variant) {
            case GLOWSHROOM -> {
                // Softly breathing bioluminescent spore-cap crown
                TextureAtlasSprite glowSprite = atlas.apply(GLOWSHROOM_OVERLAY);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                poseStack.pushPose();
                poseStack.translate(0.5f, (h + lift * 0.5f) * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.translate(-0.5f, -(h + lift * 0.5f) * PX, -0.5f);
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        5.2f, h, 5.2f, 10.8f, h + 0.38f + lift * 0.45f, 10.8f,
                        glowSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        glowSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        glowSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        glowSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        glowSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        glowSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        155, 255, 248, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
                poseStack.popPose();
            }
            case ROSE_QUARTZ -> {
                // Faceted central rose-quartz crystal prism that levitates & rotates softly while toggled ON
                TextureAtlasSprite crystalSprite = atlas.apply(ROSE_QUARTZ_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                float baseY = h + lift;
                poseStack.pushPose();
                poseStack.translate(0.5f, baseY * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.translate(-0.5f, -baseY * PX, -0.5f);
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        6.4f, baseY, 6.4f, 9.6f, baseY + 0.72f, 9.6f,
                        crystalSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                        crystalSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                        crystalSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crystalSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crystalSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crystalSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        255, 210, 235, pressed ? 245 : 210,
                        pressed ? LightTexture.FULL_BRIGHT : packedLight, packedOverlay, !pressed);
                poseStack.popPose();
            }
            case FLESH -> {
                // Organic pulsing visceral nodule driven by the lub-dub heartbeat wave
                TextureAtlasSprite fleshSprite = atlas.apply(pressed ? FLESH_TEX : POROUS_FLESH_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
                );
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        5.6f, h, 5.6f, 10.4f, h + 0.28f + lift * 0.8f, 10.4f,
                        fleshSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        fleshSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        fleshSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        fleshSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        fleshSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        fleshSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        255, 230, 235, 255,
                        packedLight, packedOverlay, true);
            }
            case BRIMSTONE_FUMAROLE -> {
                // Fullbright smoldering volcanic ember core flaring at the vent mouth
                TextureAtlasSprite emberSprite = atlas.apply(BRIMSTONE_OVERLAY);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        5.5f, h - 0.04f, 5.5f, 10.5f, h + 0.16f + lift * 0.65f, 10.5f,
                        emberSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        emberSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        emberSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        emberSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        emberSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        emberSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        255, 195, 95, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
            }
        }
    }
}
