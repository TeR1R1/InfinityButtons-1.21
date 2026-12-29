package net.larsmans.infinitybuttons.compat.ad_astra.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButtonAnimation;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButtonBlockEntity;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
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

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Client-only BlockEntityRenderer for Ad Astra airlock console and glowing pillar buttons.
 * Reuses exclusively native {@code ad_astra:block/*} textures across all 24
 * {@code (AttachFace, Direction)} orientations, degrades cleanly to static poses when
 * {@code buttonAnimations} is disabled, and applies 32-block idle culling.
 */
public class AdAstraButtonBlockEntityRenderer extends AbstractCompatBlockEntityRenderer<AdAstraButtonBlockEntity> {

    private static final Map<AdAstraButton.Variant, ResourceLocation> VARIANT_TEXTURES = createVariantTextures();

    public AdAstraButtonBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Map<AdAstraButton.Variant, ResourceLocation> createVariantTextures() {
        Map<AdAstraButton.Variant, ResourceLocation> map = new EnumMap<>(AdAstraButton.Variant.class);
        for (AdAstraButton.Variant variant : AdAstraButton.Variant.values()) {
            map.put(
                    variant,
                    ResourceLocation.fromNamespaceAndPath(
                            AdAstraCompat.AD_ASTRA_MOD_ID,
                            "block/" + variant.texturePath()
                    )
            );
        }
        return map;
    }

    @Override
    protected void renderBlockEntity(
            AdAstraButtonBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof AdAstraButton adAstraButton)) {
            return;
        }

        AdAstraButton.Variant variant = adAstraButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        AdAstraButtonAnimation.AdAstraButtonPose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = AdAstraButtonAnimation.AdAstraButtonPose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? AdAstraButtonAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow
                    )
                    : AdAstraButtonAnimation.AdAstraButtonPose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite sprite = atlas.apply(VARIANT_TEXTURES.get(variant));

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = AdAstraButtonAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        if (variant.isAirlockConsole()) {
            renderAirlockConsole(poseStack, bufferSource, sprite, variant, pose, packedLight, packedOverlay, pressed);
        } else {
            renderGlowingPillar(poseStack, bufferSource, sprite, variant, pose, packedLight, packedOverlay);
        }

        poseStack.popPose();
        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderAirlockConsole(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            TextureAtlasSprite panelSprite,
            AdAstraButton.Variant variant,
            AdAstraButtonAnimation.AdAstraButtonPose pose,
            int packedLight,
            int packedOverlay,
            boolean pressed
    ) {
        VertexConsumer solidConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, solidConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                panelSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                panelSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                panelSprite, 4.0f, sideV1, 12.0f, 16.0f,
                panelSprite, 4.0f, sideV1, 12.0f, 16.0f,
                panelSprite, 4.0f, sideV1, 12.0f, 16.0f,
                panelSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);

        // Luminous airlock status indicator bar using the native alloy panel sprite
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int alpha = Math.max(55, Math.min(245, Math.round(pose.indicatorAlpha() * 240.0f)));
        int r = pressed ? 110 : variant.accentRed();
        int g = pressed ? 255 : variant.accentGreen();
        int b = pressed ? 180 : variant.accentBlue();
        float stripY = h + 0.05f + pose.accentLiftPx() * 0.25f;
        PixelBoxRenderer.renderBox(poseStack, glowConsumer, 5.2f, stripY, 6.2f, 10.8f, stripY + 0.45f, 9.8f,
                panelSprite, 5.0f, 6.0f, 11.0f, 10.0f,
                panelSprite, 5.0f, 6.0f, 11.0f, 10.0f,
                panelSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                panelSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                panelSprite, 6.0f, 15.0f, 10.0f, 16.0f,
                panelSprite, 6.0f, 15.0f, 10.0f, 16.0f,
                r, g, b, alpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);
    }

    private static void renderGlowingPillar(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            TextureAtlasSprite pillarSprite,
            AdAstraButton.Variant variant,
            AdAstraButtonAnimation.AdAstraButtonPose pose,
            int packedLight,
            int packedOverlay
    ) {
        VertexConsumer solidConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        PixelBoxRenderer.renderBox(poseStack, solidConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                pillarSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                pillarSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                pillarSprite, 4.0f, sideV1, 12.0f, 16.0f,
                pillarSprite, 4.0f, sideV1, 12.0f, 16.0f,
                pillarSprite, 4.0f, sideV1, 12.0f, 16.0f,
                pillarSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                LightTexture.FULL_BRIGHT, packedOverlay, true);

        // Breathing luminous energy crown above the glowing pillar cap
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int alpha = Math.max(60, Math.min(235, Math.round(pose.indicatorAlpha() * 225.0f)));
        float crownY = h + 0.08f + pose.accentLiftPx() * 0.45f;
        PixelBoxRenderer.renderBox(poseStack, glowConsumer, 5.0f, crownY, 5.0f, 11.0f, crownY + 0.60f, 11.0f,
                pillarSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                pillarSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                pillarSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                pillarSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                pillarSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                pillarSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                variant.accentRed(), variant.accentGreen(), variant.accentBlue(), alpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);
    }
}
