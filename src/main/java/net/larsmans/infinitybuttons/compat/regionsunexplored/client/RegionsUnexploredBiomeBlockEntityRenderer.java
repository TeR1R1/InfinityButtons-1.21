package net.larsmans.infinitybuttons.compat.regionsunexplored.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeAnimation;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeBlockEntity;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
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
 * Client-only BlockEntityRenderer for Regions Unexplored animated biome buttons.
 * Reuses exclusively native {@code regions_unexplored:block/*} textures across all 24
 * {@code (AttachFace, Direction)} orientations, degrades cleanly to static poses when
 * {@code buttonAnimations} is disabled, and applies 32-block idle culling.
 */
public class RegionsUnexploredBiomeBlockEntityRenderer
        extends AbstractCompatBlockEntityRenderer<RegionsUnexploredBiomeBlockEntity> {

    private static final Map<RegionsUnexploredBiomeButton.Variant, ResourceLocation> TOP_TEXTURES =
            createTextures(true);
    private static final Map<RegionsUnexploredBiomeButton.Variant, ResourceLocation> SIDE_TEXTURES =
            createTextures(false);

    public RegionsUnexploredBiomeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Map<RegionsUnexploredBiomeButton.Variant, ResourceLocation> createTextures(boolean top) {
        Map<RegionsUnexploredBiomeButton.Variant, ResourceLocation> map =
                new EnumMap<>(RegionsUnexploredBiomeButton.Variant.class);
        for (RegionsUnexploredBiomeButton.Variant variant : RegionsUnexploredBiomeButton.Variant.values()) {
            String path = top ? variant.topTexturePath() : variant.sideTexturePath();
            map.put(
                    variant,
                    ResourceLocation.fromNamespaceAndPath(
                            RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID,
                            "block/" + path
                    )
            );
        }
        return map;
    }

    @Override
    protected void renderBlockEntity(
            RegionsUnexploredBiomeBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof RegionsUnexploredBiomeButton biomeButton)) {
            return;
        }

        RegionsUnexploredBiomeButton.Variant variant = biomeButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose pose;
        if (!isButtonAnimationsEnabled()) {
            pose = RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean shouldAnimate = shouldAnimateIdle(
                    blockEntity.getBlockPos(), cameraPos, pressed, progress, afterglow
            );
            pose = shouldAnimate
                    ? RegionsUnexploredBiomeAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow
                    )
                    : RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite topSprite = atlas.apply(TOP_TEXTURES.get(variant));
        TextureAtlasSprite sideSprite = atlas.apply(SIDE_TEXTURES.get(variant));

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = RegionsUnexploredBiomeAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        renderBiomeButton(poseStack, bufferSource, topSprite, sideSprite, variant, pose, packedLight, packedOverlay);

        poseStack.popPose();
        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderBiomeButton(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            TextureAtlasSprite topSprite,
            TextureAtlasSprite sideSprite,
            RegionsUnexploredBiomeButton.Variant variant,
            RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose pose,
            int packedLight,
            int packedOverlay
    ) {
        VertexConsumer solidConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        int baseLight = variant == RegionsUnexploredBiomeButton.Variant.ASH_VENT
                ? packedLight
                : LightTexture.FULL_BRIGHT;
        PixelBoxRenderer.renderBox(poseStack, solidConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                topSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                baseLight, packedOverlay, true);

        // Luminous thermal / bioluminescent / volcanic vent cap overlay using the native top sprite
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int glowAlpha = Math.max(40, Math.min(240, Math.round(pose.glowAlpha() * 230.0f)));
        float crestY = h + 0.08f + pose.accentLiftPx() * 0.40f;
        float crestHalf = variant == RegionsUnexploredBiomeButton.Variant.ASH_VENT ? 2.4f : 2.1f;
        float crestHeight = variant == RegionsUnexploredBiomeButton.Variant.BRIMWOOD_MAGMA ? 0.85f : 0.65f;
        int overlayLight = variant == RegionsUnexploredBiomeButton.Variant.ASH_VENT
                ? packedLight
                : LightTexture.FULL_BRIGHT;

        PixelBoxRenderer.renderBox(
                poseStack,
                glowConsumer,
                8.0f - crestHalf, crestY, 8.0f - crestHalf,
                8.0f + crestHalf, crestY + crestHeight, 8.0f + crestHalf,
                topSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                topSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                sideSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                sideSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                sideSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                sideSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                variant.accentRed(), variant.accentGreen(), variant.accentBlue(), glowAlpha,
                overlayLight, packedOverlay, false
        );
    }
}
