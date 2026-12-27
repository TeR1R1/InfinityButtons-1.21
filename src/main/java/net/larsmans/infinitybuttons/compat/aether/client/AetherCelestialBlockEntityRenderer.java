package net.larsmans.infinitybuttons.compat.aether.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialAnimation;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialBlockEntity;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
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
 * Client-only BlockEntityRenderer for The Aether celestial buttons.
 * Renders elastic Blue Aercloud cushions, glowing Aether Altar stardust pedestals,
 * and hinged Chest Mimic lids across all 24 {@code (AttachFace, Direction)} orientations.
 * Degrades cleanly to static poses when {@code buttonAnimations} is disabled.
 */
public class AetherCelestialBlockEntityRenderer implements BlockEntityRenderer<AetherCelestialBlockEntity> {

    private static final float PX = 1.0f / 16.0f;
    private static final double IDLE_ANIMATION_CULL_DIST_SQ = 32.0 * 32.0;

    // The Aether block textures
    private static final ResourceLocation BLUE_AERCLOUD_TEX = aetherBlock("natural/blue_aercloud");
    private static final ResourceLocation ALTAR_TOP_TEX = aetherBlock("utility/altar_top");
    private static final ResourceLocation ALTAR_SIDE_TEX = aetherBlock("utility/altar_side");
    private static final ResourceLocation ALTAR_BOTTOM_TEX = aetherBlock("utility/altar_bottom");
    private static final ResourceLocation SKYROOT_PLANKS_TEX = aetherBlock("construction/skyroot_planks");
    private static final ResourceLocation GOLD_BLOCK_TEX =
            ResourceLocation.fromNamespaceAndPath("minecraft", "block/gold_block");
    private static final ResourceLocation QUARTZ_BLOCK_TEX =
            ResourceLocation.fromNamespaceAndPath("minecraft", "block/quartz_block_top");

    public AetherCelestialBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation aetherBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(AetherCompat.AETHER_MOD_ID, "block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            AetherCelestialBlockEntity blockEntity,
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
            AetherCelestialBlockEntity blockEntity,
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
            AetherCelestialBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof AetherCelestialButton celestialButton)) {
            return;
        }

        AetherCelestialButton.Variant variant = celestialButton.getVariant();
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        AetherCelestialAnimation.AetherCelestialPose pose;
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            pose = AetherCelestialAnimation.AetherCelestialPose.staticFor(variant, pressed);
        } else {
            float progress = blockEntity.getInterpolatedProgress(partialTick);
            float afterglow = blockEntity.getAfterglowFactor(partialTick);
            boolean isNearCamera = cameraPos == null
                    || blockEntity.getBlockPos().distToCenterSqr(cameraPos) <= IDLE_ANIMATION_CULL_DIST_SQ;
            boolean shouldAnimate = pressed || progress > 0.001f || afterglow > 0.001f || isNearCamera;
            pose = shouldAnimate
                    ? AetherCelestialAnimation.solvePose(
                            variant,
                            progress,
                            blockEntity.getInterpolatedPhaseTicks(partialTick),
                            blockEntity.getInterpolatedAmbientTicks(partialTick),
                            pressed,
                            afterglow
                    )
                    : AetherCelestialAnimation.AetherCelestialPose.restFor(variant);
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = AetherCelestialAnimation.computeBaseLiftBlocks(pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        switch (variant) {
            case BLUE_AERCLOUD -> renderBlueAercloud(poseStack, bufferSource, atlas, pose, packedLight, packedOverlay);
            case AETHER_ALTAR -> renderAetherAltar(poseStack, bufferSource, atlas, pose, packedLight, packedOverlay);
            case CHEST_MIMIC -> renderChestMimic(poseStack, bufferSource, atlas, pose, packedLight, packedOverlay);
        }

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void applyFaceAndFacingTransform(PoseStack poseStack, AttachFace face, Direction facing) {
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

    private static float facingToYRot(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }

    private static void renderBlueAercloud(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            AetherCelestialAnimation.AetherCelestialPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite cloudSprite = atlas.apply(BLUE_AERCLOUD_TEX);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                cloudSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                cloudSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                cloudSprite, 4.0f, sideV1, 12.0f, 16.0f,
                cloudSprite, 4.0f, sideV1, 12.0f, 16.0f,
                cloudSprite, 4.0f, sideV1, 12.0f, 16.0f,
                cloudSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 218,
                packedLight, packedOverlay, true);

        // Luminous sky-blue crest cushion accent
        int glowAlpha = Math.max(40, Math.min(220, Math.round(pose.glowAlpha() * 210.0f)));
        float crestY = h + 0.05f + pose.accentLiftPx() * 0.35f;
        renderBox(poseStack, consumer, 5.2f, crestY, 5.2f, 10.8f, crestY + 0.55f, 10.8f,
                cloudSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                cloudSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                cloudSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                cloudSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                cloudSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                cloudSprite, 5.0f, 15.0f, 11.0f, 16.0f,
                168, 224, 255, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);
    }

    private static void renderAetherAltar(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            AetherCelestialAnimation.AetherCelestialPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite topSprite = atlas.apply(ALTAR_TOP_TEX);
        TextureAtlasSprite sideSprite = atlas.apply(ALTAR_SIDE_TEX);
        TextureAtlasSprite bottomSprite = atlas.apply(ALTAR_BOTTOM_TEX);
        VertexConsumer solidConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        renderBox(poseStack, solidConsumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                topSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                bottomSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);

        // Levitating rotating golden ambrosium charge core above the altar
        TextureAtlasSprite goldSprite = atlas.apply(GOLD_BLOCK_TEX);
        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        int glowAlpha = Math.max(55, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));
        float orbY = h + 0.45f + pose.accentLiftPx();

        poseStack.pushPose();
        poseStack.translate(0.5f, orbY * PX, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
        poseStack.translate(-0.5f, -orbY * PX, -0.5f);

        renderBox(poseStack, glowConsumer, 6.5f, orbY, 6.5f, 9.5f, orbY + 1.5f, 9.5f,
                goldSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                goldSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                goldSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                goldSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                goldSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                goldSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                255, 232, 130, glowAlpha,
                LightTexture.FULL_BRIGHT, packedOverlay, false);
        poseStack.popPose();
    }

    private static void renderChestMimic(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            AetherCelestialAnimation.AetherCelestialPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite woodSprite = atlas.apply(SKYROOT_PLANKS_TEX);
        TextureAtlasSprite latchSprite = atlas.apply(GOLD_BLOCK_TEX);
        TextureAtlasSprite teethSprite = atlas.apply(QUARTZ_BLOCK_TEX);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        // Lower chest mimic body (height 2.2 px)
        renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, 2.2f, 12.0f,
                woodSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                woodSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                woodSprite, 4.0f, 13.8f, 12.0f, 16.0f,
                woodSprite, 4.0f, 13.8f, 12.0f, 16.0f,
                woodSprite, 4.0f, 13.8f, 12.0f, 16.0f,
                woodSprite, 4.0f, 13.8f, 12.0f, 16.0f,
                215, 180, 135, 255,
                packedLight, packedOverlay, true);

        // Subtle mimic teeth ridge revealed when lid opens
        if (pose.lidAngleDeg() > 5.0f) {
            renderBox(poseStack, consumer, 4.8f, 1.9f, 4.5f, 11.2f, 2.6f, 5.4f,
                    teethSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                    teethSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                    teethSprite, 4.0f, 12.0f, 12.0f, 16.0f,
                    teethSprite, 4.0f, 12.0f, 12.0f, 16.0f,
                    teethSprite, 4.0f, 12.0f, 12.0f, 16.0f,
                    teethSprite, 4.0f, 12.0f, 12.0f, 16.0f,
                    245, 240, 225, 255,
                    packedLight, packedOverlay, true);
        }

        // Hinged chest lid rotating upward around back hinge (y = 2.2px, z = 12.0px)
        poseStack.pushPose();
        poseStack.translate(0.5f, 2.2f * PX, 12.0f * PX);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.lidAngleDeg()));
        poseStack.translate(-0.5f, -2.2f * PX, -12.0f * PX);

        renderBox(poseStack, consumer, 4.0f, 2.2f, 4.0f, 12.0f, 3.8f, 12.0f,
                woodSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                woodSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                woodSprite, 4.0f, 12.0f, 12.0f, 14.0f,
                woodSprite, 4.0f, 12.0f, 12.0f, 14.0f,
                woodSprite, 4.0f, 12.0f, 12.0f, 14.0f,
                woodSprite, 4.0f, 12.0f, 12.0f, 14.0f,
                235, 200, 155, 255,
                packedLight, packedOverlay, true);

        // Front golden chest latch attached to the lid
        renderBox(poseStack, consumer, 7.2f, 1.8f, 3.6f, 8.8f, 3.1f, 4.1f,
                latchSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                latchSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                latchSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                latchSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                latchSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                latchSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                255, 230, 120, 255,
                packedLight, packedOverlay, true);

        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            TextureAtlasSprite upSprite, float upU1, float upV1, float upU2, float upV2,
            TextureAtlasSprite downSprite, float dnU1, float dnV1, float dnU2, float dnV2,
            TextureAtlasSprite northSprite, float nU1, float nV1, float nU2, float nV2,
            TextureAtlasSprite southSprite, float sU1, float sV1, float sU2, float sV2,
            TextureAtlasSprite westSprite, float wU1, float wV1, float wU2, float wV2,
            TextureAtlasSprite eastSprite, float eU1, float eV1, float eU2, float eV2,
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay,
            boolean shadeFaces
    ) {
        float x1 = x1Px * PX;
        float y1 = y1Px * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float y2 = y2Px * PX;
        float z2 = z2Px * PX;
        PoseStack.Pose pose = poseStack.last();

        float sUp = 1.0f;
        float sDown = shadeFaces ? 0.5f : 1.0f;
        float sNs = shadeFaces ? 0.8f : 1.0f;
        float sEw = shadeFaces ? 0.6f : 1.0f;

        emitQuad(pose, consumer, upSprite, upU1, upV1, upU2, upV2,
                x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                0, 1, 0, r, g, b, a, sUp, packedLight, packedOverlay);
        emitQuad(pose, consumer, downSprite, dnU1, dnV1, dnU2, dnV2,
                x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                0, -1, 0, r, g, b, a, sDown, packedLight, packedOverlay);
        emitQuad(pose, consumer, northSprite, nU1, nV1, nU2, nV2,
                x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                0, 0, -1, r, g, b, a, sNs, packedLight, packedOverlay);
        emitQuad(pose, consumer, southSprite, sU1, sV1, sU2, sV2,
                x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                0, 0, 1, r, g, b, a, sNs, packedLight, packedOverlay);
        emitQuad(pose, consumer, westSprite, wU1, wV1, wU2, wV2,
                x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                -1, 0, 0, r, g, b, a, sEw, packedLight, packedOverlay);
        emitQuad(pose, consumer, eastSprite, eU1, eV1, eU2, eV2,
                x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1,
                1, 0, 0, r, g, b, a, sEw, packedLight, packedOverlay);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float u1Px, float v1Px, float u2Px, float v2Px,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float nx, float ny, float nz,
            int r, int g, int b, int a,
            float shade,
            int packedLight,
            int packedOverlay
    ) {
        float u1 = sprite.getU(u1Px * PX);
        float v1 = sprite.getV(v1Px * PX);
        float u2 = sprite.getU(u2Px * PX);
        float v2 = sprite.getV(v2Px * PX);
        int cr = Math.round(r * shade);
        int cg = Math.round(g * shade);
        int cb = Math.round(b * shade);

        consumer.addVertex(pose, x1, y1, z1).setColor(cr, cg, cb, a).setUv(u1, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(cr, cg, cb, a).setUv(u1, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(cr, cg, cb, a).setUv(u2, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x4, y4, z4).setColor(cr, cg, cb, a).setUv(u2, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
    }
}
