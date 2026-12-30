package net.larsmans.infinitybuttons.compat.eternalstarlight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightAnimation;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntity;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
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
 * Client-only BlockEntityRenderer for Eternal Starlight animated crystal and core buttons.
 * Reuses exclusively native {@code eternal_starlight:block/*} textures across all 24
 * {@code (AttachFace, Direction)} orientations, degrades cleanly to static poses when
 * {@code buttonAnimations} is disabled, and applies 32-block idle culling.
 */
public class EternalStarlightBlockEntityRenderer
        extends AbstractCompatBlockEntityRenderer<EternalStarlightBlockEntity> {

    private static final float PX = 1.0f / 16.0f;

    private static final Map<EternalStarlightButton.Variant, ResourceLocation> VARIANT_TEXTURES =
            createVariantTextures();

    public EternalStarlightBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Map<EternalStarlightButton.Variant, ResourceLocation> createVariantTextures() {
        Map<EternalStarlightButton.Variant, ResourceLocation> map =
                new EnumMap<>(EternalStarlightButton.Variant.class);
        for (EternalStarlightButton.Variant variant : EternalStarlightButton.Variant.values()) {
            map.put(
                    variant,
                    ResourceLocation.fromNamespaceAndPath(
                            EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID,
                            "block/" + variant.texturePath()
                    )
            );
        }
        return map;
    }

    @Override
    protected void renderBlockEntity(
            EternalStarlightBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof EternalStarlightButton starlightButton)) {
            return;
        }

        EternalStarlightButton.Variant variant = starlightButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        EternalStarlightAnimation.EternalStarlightPose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = EternalStarlightAnimation.EternalStarlightPose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? EternalStarlightAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow,
                            blockEntity.getInterpolatedSpinPhaseDeg(partialTick),
                            blockEntity.getInterpolatedWavePhaseCycles(partialTick)
                    )
                    : EternalStarlightAnimation.EternalStarlightPose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite sprite = atlas.apply(VARIANT_TEXTURES.get(variant));

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = EternalStarlightAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderStarlightButton(poseStack, bufferSource, sprite, variant, pose, packedLight, packedOverlay);

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderStarlightButton(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            TextureAtlasSprite sprite,
            EternalStarlightButton.Variant variant,
            EternalStarlightAnimation.EternalStarlightPose pose,
            int packedLight,
            int packedOverlay
    ) {
        VertexConsumer solidConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        int baseLight = variant == EternalStarlightButton.Variant.BLAZING_STARCORE
                ? LightTexture.FULL_BRIGHT
                : packedLight;
        PixelBoxRenderer.renderBox(poseStack, solidConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                sprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                baseLight, packedOverlay, true);

        // Luminous levitating starlight crystal / core crest using the same native texture
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int glowAlpha = Math.max(55, Math.min(245, Math.round(pose.glowAlpha() * 235.0f)));
        float crestY = h + 0.12f + pose.accentLiftPx() * 0.45f;
        float crestHalf = variant == EternalStarlightButton.Variant.ECLIPSE_CORE ? 1.8f : 2.2f;
        float crestHeight = variant == EternalStarlightButton.Variant.ECLIPSE_CORE ? 1.1f : 0.70f;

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
