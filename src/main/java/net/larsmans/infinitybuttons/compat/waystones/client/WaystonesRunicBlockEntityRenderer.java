package net.larsmans.infinitybuttons.compat.waystones.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicAnimation;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicBlockEntity;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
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
 * Client-only BlockEntityRenderer for Waystones arcane runic buttons.
 * Renders verified Waystones native stone base textures, fullbright breathing rune overlays,
 * and articulated 3D accents (including the 90-degree rotating Warp Plate lock) across all
 * 24 {@code (AttachFace, Direction)} orientations with smooth {@code partialTick} easing.
 */
public class WaystonesRunicBlockEntityRenderer extends AbstractCompatBlockEntityRenderer<WaystonesRunicBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    // Verified Waystones native block textures (1.21.1, 1.21.4, 1.21.5)
    private static final ResourceLocation ANDESITE_WAYSTONE_TEX = waystonesBlock("andesite_waystone");
    private static final ResourceLocation DEEPSLATE_WAYSTONE_TEX = waystonesBlock("deepslate_waystone");
    private static final ResourceLocation BLACKSTONE_WAYSTONE_TEX = waystonesBlock("blackstone_waystone");
    private static final ResourceLocation END_STONE_WAYSTONE_TEX = waystonesBlock("end_stone_waystone");
    private static final ResourceLocation WARP_PLATE_TEX = waystonesBlock("warp_plate");
    private static final ResourceLocation WAYSTONE_RUNES_TEX = waystonesBlock("waystone_runes");
    private static final ResourceLocation WARP_PLATE_RUNES_TEX = waystonesBlock("warp_plate_runes");
    private static final ResourceLocation WARP_PLATE_LOCK_TEX = waystonesBlock("warp_plate_lock");
    private static final ResourceLocation SHARESTONE_RUNES_TEX = waystonesBlock("sharestone_runes");
    private static final ResourceLocation PORTSTONE_RUNES_TEX = waystonesBlock("portstone_runes");

    public WaystonesRunicBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation waystonesBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(WaystonesCompat.WAYSTONES_MOD_ID, "block/" + path);
    }

    @Override
    protected void renderBlockEntity(
            WaystonesRunicBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof WaystonesRunicButton runicButton)) {
            return;
        }

        WaystonesRunicButton.Variant variant = runicButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        WaystonesRunicAnimation.RunicButtonPose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = WaystonesRunicAnimation.RunicButtonPose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? WaystonesRunicAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow,
                            blockEntity.getInterpolatedSpinPhaseDeg(partialTick),
                            blockEntity.getInterpolatedWavePhaseCycles(partialTick)
                    )
                    : WaystonesRunicAnimation.RunicButtonPose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        // Apply tactile squash-and-stretch and spring micro-tilt anchored at the button base center
        // with geometric lift compensation so tilted corners never clip into the mounting surface.
        float liftY = WaystonesRunicAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderBaseButton(poseStack, bufferSource, atlas, variant, pose, packedLight, packedOverlay);
        renderRunicOverlay(poseStack, bufferSource, atlas, variant, pose, packedOverlay);
        renderRunicAccent(poseStack, bufferSource, atlas, variant, pressed, pose, packedLight, packedOverlay);

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderBaseButton(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            WaystonesRunicButton.Variant variant,
            WaystonesRunicAnimation.RunicButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        ResourceLocation baseTex = switch (variant) {
            case WAYSTONE, SHARESTONE, PORTSTONE -> ANDESITE_WAYSTONE_TEX;
            case DEEPSLATE_WAYSTONE -> DEEPSLATE_WAYSTONE_TEX;
            case BLACKSTONE_WAYSTONE -> BLACKSTONE_WAYSTONE_TEX;
            case END_STONE_WAYSTONE -> END_STONE_WAYSTONE_TEX;
            case WARP_PLATE_LOCK -> WARP_PLATE_TEX;
        };

        TextureAtlasSprite sprite = atlas.apply(baseTex);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);
    }

    private static void renderRunicOverlay(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            WaystonesRunicButton.Variant variant,
            WaystonesRunicAnimation.RunicButtonPose pose,
            int packedOverlay
    ) {
        ResourceLocation overlayId = switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> WAYSTONE_RUNES_TEX;
            case WARP_PLATE_LOCK -> WARP_PLATE_RUNES_TEX;
            case SHARESTONE -> SHARESTONE_RUNES_TEX;
            case PORTSTONE -> PORTSTONE_RUNES_TEX;
        };
        TextureAtlasSprite overlay = atlas.apply(overlayId);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );

        int glowAlpha = Math.max(32, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));
        int r;
        int g;
        int b;
        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                r = 215;
                g = 185;
                b = 255;
            }
            case WARP_PLATE_LOCK -> {
                r = 140;
                g = 248;
                b = 242;
            }
            case SHARESTONE -> {
                r = 232;
                g = 170;
                b = 255;
            }
            case PORTSTONE -> {
                r = 155;
                g = 232;
                b = 255;
            }
            default -> {
                r = 255;
                g = 255;
                b = 255;
            }
        }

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
                r, g, b, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);

        poseStack.popPose();
    }

    private static void renderRunicAccent(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            WaystonesRunicButton.Variant variant,
            boolean pressed,
            WaystonesRunicAnimation.RunicButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        float h = pose.buttonHeightPx();
        float lift = pose.accentLiftPx();
        int glowAlpha = Math.max(48, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));

        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                // Raised arcane sigil plate pulsing at fullbright on the top face
                TextureAtlasSprite runeSprite = atlas.apply(WAYSTONE_RUNES_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        5.4f, h, 5.4f, 10.6f, h + 0.24f + lift * 0.5f, 10.6f,
                        runeSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        runeSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        runeSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                        220, 190, 255, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
            }
            case WARP_PLATE_LOCK -> {
                // Rotating 90-degree Warp Plate lock clasp that lifts slightly when toggled ON
                TextureAtlasSprite lockSprite = atlas.apply(WARP_PLATE_LOCK_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
                );
                float baseY = h + lift;
                poseStack.pushPose();
                poseStack.translate(0.5f, baseY * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.translate(-0.5f, -baseY * PX, -0.5f);
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        5.5f, baseY, 6.2f, 10.5f, baseY + 0.65f, 9.8f,
                        lockSprite, 5.0f, 6.0f, 11.0f, 10.0f,
                        lockSprite, 5.0f, 6.0f, 11.0f, 10.0f,
                        lockSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        lockSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        lockSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        lockSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        255, 255, 255, 255,
                        pressed ? LightTexture.FULL_BRIGHT : packedLight, packedOverlay, !pressed);
                poseStack.popPose();
            }
            case SHARESTONE, PORTSTONE -> {
                // Resonating levitating rune crest spinning while active
                TextureAtlasSprite crestSprite = atlas.apply(
                        variant == WaystonesRunicButton.Variant.SHARESTONE ? SHARESTONE_RUNES_TEX : PORTSTONE_RUNES_TEX
                );
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                float baseY = h + lift;
                int cr = variant == WaystonesRunicButton.Variant.SHARESTONE ? 235 : 155;
                int cg = variant == WaystonesRunicButton.Variant.SHARESTONE ? 175 : 235;
                int cb = 255;
                poseStack.pushPose();
                poseStack.translate(0.5f, baseY * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.translate(-0.5f, -baseY * PX, -0.5f);
                PixelBoxRenderer.renderBox(poseStack, consumer,
                        6.2f, baseY, 6.2f, 9.8f, baseY + 0.62f, 9.8f,
                        crestSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                        crestSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        crestSprite, 6.0f, 14.0f, 10.0f, 16.0f,
                        cr, cg, cb, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
                poseStack.popPose();
            }
        }
    }
}
