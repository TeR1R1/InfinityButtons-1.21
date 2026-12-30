package net.larsmans.infinitybuttons.compat.bwg.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneAnimation;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneBlockEntity;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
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
 * Client-only BlockEntityRenderer for Oh The Biomes We've Gone animated arcane and frost buttons.
 * Reuses exclusively native {@code biomeswevegone:block/*} textures across all 24
 * {@code (AttachFace, Direction)} orientations, degrades cleanly to static poses when
 * {@code buttonAnimations} is disabled, and applies 32-block idle culling.
 */
public class BwgArcaneBlockEntityRenderer
        extends AbstractCompatBlockEntityRenderer<BwgArcaneBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    private static final Map<BwgArcaneButton.Variant, ResourceLocation> VARIANT_TEXTURES =
            createVariantTextures();

    public BwgArcaneBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Map<BwgArcaneButton.Variant, ResourceLocation> createVariantTextures() {
        Map<BwgArcaneButton.Variant, ResourceLocation> map =
                new EnumMap<>(BwgArcaneButton.Variant.class);
        for (BwgArcaneButton.Variant variant : BwgArcaneButton.Variant.values()) {
            map.put(
                    variant,
                    ResourceLocation.fromNamespaceAndPath(
                            BwgCompat.BWG_MOD_ID,
                            "block/" + variant.texturePath()
                    )
            );
        }
        return map;
    }

    @Override
    protected void renderBlockEntity(
            BwgArcaneBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof BwgArcaneButton arcaneButton)) {
            return;
        }

        BwgArcaneButton.Variant variant = arcaneButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        BwgArcaneAnimation.BwgArcanePose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = BwgArcaneAnimation.BwgArcanePose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? BwgArcaneAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow,
                            blockEntity.getInterpolatedSpinPhaseDeg(partialTick),
                            blockEntity.getInterpolatedWavePhaseCycles(partialTick)
                    )
                    : BwgArcaneAnimation.BwgArcanePose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite sprite = atlas.apply(VARIANT_TEXTURES.get(variant));

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = BwgArcaneAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderArcaneButton(poseStack, bufferSource, sprite, variant, pose, packedLight, packedOverlay);

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderArcaneButton(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            TextureAtlasSprite sprite,
            BwgArcaneButton.Variant variant,
            BwgArcaneAnimation.BwgArcanePose pose,
            int packedLight,
            int packedOverlay
    ) {
        RenderType bodyRenderType = variant.isTranslucent()
                ? RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                : RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer bodyConsumer = bufferSource.getBuffer(bodyRenderType);
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        int bodyAlpha = variant.isTranslucent() ? 225 : 255;
        PixelBoxRenderer.renderBox(poseStack, bodyConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, bodyAlpha,
                packedLight, packedOverlay, true);

        // Levitating arcane rune / frost crystal shimmer crest using the same native texture
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int glowAlpha = Math.max(55, Math.min(245, Math.round(pose.glowAlpha() * 230.0f)));
        float crestY = h + 0.14f + pose.accentLiftPx() * 0.45f;
        float crestHalf = variant.isTranslucent() ? 2.0f : 2.2f;
        float crestHeight = variant.isTranslucent() ? 0.80f : 0.68f;

        poseStack.pushPose();
        poseStack.translate(0.5f, crestY * PX, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
        poseStack.translate(-0.5f, -crestY * PX, -0.5f);

        PixelBoxRenderer.renderBox(
                poseStack,
                glowConsumer,
                8.0f - crestHalf, crestY, 8.0f - crestHalf,
                8.0f + crestHalf, crestY + crestHeight, 8.0f + crestHalf,
                sprite, 5.0f, 5.0f, 11.0f, 11.0f,
                sprite, 5.0f, 5.0f, 11.0f, 11.0f,
                sprite, 5.0f, 14.0f, 11.0f, 16.0f,
                sprite, 5.0f, 14.0f, 11.0f, 16.0f,
                sprite, 5.0f, 14.0f, 11.0f, 16.0f,
                sprite, 5.0f, 14.0f, 11.0f, 16.0f,
                variant.accentRed(), variant.accentGreen(), variant.accentBlue(), glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false
        );
        poseStack.popPose();
    }
}
