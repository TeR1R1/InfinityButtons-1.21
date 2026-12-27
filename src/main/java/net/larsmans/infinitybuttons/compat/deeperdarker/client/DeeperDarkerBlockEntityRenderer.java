package net.larsmans.infinitybuttons.compat.deeperdarker.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerAnimation;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntity;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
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
 * Client-only BlockEntityRenderer for Deeper and Darker interactive sculk mechanisms.
 * Renders jaw-bite texture switching, sonic transmitter resonance rings, porous sculk gleam
 * 7-frame breathing cycles, and sculpted ancient vase wobble across all 24 orientations.
 */
public class DeeperDarkerBlockEntityRenderer implements BlockEntityRenderer<DeeperDarkerBlockEntity> {

    private static final float PX = 1.0f / 16.0f;
    private static final double IDLE_ANIMATION_CULL_DIST_SQ = 32.0 * 32.0;

    // Verified Deeper and Darker block textures
    private static final ResourceLocation SCULK_JAW_TEX = ddBlock("sculk_jaw");
    private static final ResourceLocation SCULK_JAW_BITING_TEX = ddBlock("sculk_jaw_biting");
    private static final ResourceLocation SCULK_GLEAM_TEX = ddBlock("sculk_gleam");
    private static final ResourceLocation ANCIENT_VASE_TEX = ddBlock("ancient_vase");
    private static final ResourceLocation[] POROUS_GLEAM_FRAMES = new ResourceLocation[]{
        ddBlock("porous_sculk_gleam_0"),
        ddBlock("porous_sculk_gleam_1"),
        ddBlock("porous_sculk_gleam_2"),
        ddBlock("porous_sculk_gleam_3"),
        ddBlock("porous_sculk_gleam_4"),
        ddBlock("porous_sculk_gleam_5"),
        ddBlock("porous_sculk_gleam_6")
    };
    private static final ResourceLocation VANILLA_SCULK_SHRIEKER_TOP =
            ResourceLocation.fromNamespaceAndPath("minecraft", "block/sculk_shrieker_top");
    private static final ResourceLocation VANILLA_SCULK_SENSOR_TOP =
            ResourceLocation.fromNamespaceAndPath("minecraft", "block/sculk_sensor_top");

    public DeeperDarkerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation ddBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "block/" + path);
    }

    //? if >=1.21.5 {
    /*@Override
    public void render(
            DeeperDarkerBlockEntity blockEntity,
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
            DeeperDarkerBlockEntity blockEntity,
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
            DeeperDarkerBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof DeeperDarkerButton ddButton)) {
            return;
        }

        DeeperDarkerButton.Variant variant = ddButton.getVariant();
        float progress = blockEntity.getInterpolatedProgress(partialTick);
        float afterglow = blockEntity.getAfterglowFactor(partialTick);
        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        boolean isNearCamera = cameraPos == null
                || blockEntity.getBlockPos().distToCenterSqr(cameraPos) <= IDLE_ANIMATION_CULL_DIST_SQ;
        boolean shouldAnimate = pressed || progress > 0.001f || afterglow > 0.001f || isNearCamera;

        DeeperDarkerAnimation.DeeperDarkerPose pose = shouldAnimate
                ? DeeperDarkerAnimation.solvePose(
                        variant,
                        progress,
                        blockEntity.getInterpolatedPhaseTicks(partialTick),
                        blockEntity.getInterpolatedAmbientTicks(partialTick),
                        pressed,
                        afterglow
                )
                : DeeperDarkerAnimation.DeeperDarkerPose.restFor(variant);

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        float liftY = DeeperDarkerAnimation.computeBaseLiftBlocks(variant, pose);
        poseStack.pushPose();
        poseStack.translate(0.5f, liftY, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDeg()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDeg()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.translate(-0.5f, 0.0f, -0.5f);

        if (variant == DeeperDarkerButton.Variant.ANCIENT_VASE) {
            renderAncientVase(poseStack, bufferSource, atlas, pressed, pose, packedLight, packedOverlay);
        } else {
            renderSculkButtonBase(poseStack, bufferSource, atlas, variant, pressed, pose, packedLight, packedOverlay);
            renderSculkAccent(poseStack, bufferSource, atlas, variant, pressed, pose, packedLight, packedOverlay);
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

    private static void renderSculkButtonBase(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            DeeperDarkerButton.Variant variant,
            boolean pressed,
            DeeperDarkerAnimation.DeeperDarkerPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite topSprite;
        TextureAtlasSprite sideSprite;
        int light = packedLight;

        switch (variant) {
            case SCULK_JAW -> {
                topSprite = atlas.apply(pressed ? SCULK_JAW_BITING_TEX : SCULK_JAW_TEX);
                sideSprite = atlas.apply(SCULK_JAW_TEX);
            }
            case SCULK_TRANSMITTER -> {
                topSprite = atlas.apply(VANILLA_SCULK_SHRIEKER_TOP);
                sideSprite = atlas.apply(SCULK_GLEAM_TEX);
            }
            case POROUS_SCULK_GLEAM -> {
                int frame = Math.max(0, Math.min(POROUS_GLEAM_FRAMES.length - 1, pose.gleamFrame()));
                topSprite = atlas.apply(POROUS_GLEAM_FRAMES[frame]);
                sideSprite = topSprite;
                light = pressed ? LightTexture.FULL_BRIGHT : packedLight;
            }
            default -> {
                topSprite = atlas.apply(SCULK_GLEAM_TEX);
                sideSprite = topSprite;
            }
        }

        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        float h = pose.buttonHeightPx();
        float sideV1 = Math.max(0.0f, 16.0f - h);
        renderBox(poseStack, consumer, 4.0f, 0.0f, 4.0f, 12.0f, h, 12.0f,
                topSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                sideSprite, 4.0f, sideV1, 12.0f, 16.0f,
                255, 255, 255, 255,
                light, packedOverlay, true);
    }

    private static void renderSculkAccent(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            DeeperDarkerButton.Variant variant,
            boolean pressed,
            DeeperDarkerAnimation.DeeperDarkerPose pose,
            int packedLight,
            int packedOverlay
    ) {
        float h = pose.buttonHeightPx();
        float lift = pose.accentLiftPx();
        int glowAlpha = Math.max(36, Math.min(255, Math.round(pose.glowAlpha() * 255.0f)));

        switch (variant) {
            case SCULK_JAW -> {
                // Articulated biting fang ridges that clamp inward when pressed
                TextureAtlasSprite jawSprite = atlas.apply(pressed ? SCULK_JAW_BITING_TEX : SCULK_JAW_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
                );
                float clampIn = Math.min(1.2f, lift * 2.2f);
                renderBox(poseStack, consumer,
                        4.8f, h, 4.6f + clampIn * 0.5f, 11.2f, h + 0.42f, 6.2f + clampIn * 0.5f,
                        jawSprite, 5.0f, 5.0f, 11.0f, 7.0f,
                        jawSprite, 5.0f, 5.0f, 11.0f, 7.0f,
                        jawSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        jawSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        jawSprite, 5.0f, 14.0f, 7.0f, 16.0f,
                        jawSprite, 5.0f, 14.0f, 7.0f, 16.0f,
                        245, 255, 255, 255,
                        packedLight, packedOverlay, true);
                renderBox(poseStack, consumer,
                        4.8f, h, 9.8f - clampIn * 0.5f, 11.2f, h + 0.42f, 11.4f - clampIn * 0.5f,
                        jawSprite, 5.0f, 9.0f, 11.0f, 11.0f,
                        jawSprite, 5.0f, 9.0f, 11.0f, 11.0f,
                        jawSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        jawSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        jawSprite, 9.0f, 14.0f, 11.0f, 16.0f,
                        jawSprite, 9.0f, 14.0f, 11.0f, 16.0f,
                        245, 255, 255, 255,
                        packedLight, packedOverlay, true);
            }
            case SCULK_TRANSMITTER -> {
                // Resonant fullbright sonic core crystal that lifts & spins on sonic pulse
                TextureAtlasSprite coreSprite = atlas.apply(VANILLA_SCULK_SENSOR_TOP);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                float baseY = h + lift;
                poseStack.pushPose();
                poseStack.translate(0.5f, baseY * PX, 0.5f);
                poseStack.mulPose(Axis.YP.rotationDegrees(pose.accentSpinDeg()));
                poseStack.scale(pose.glowScale(), 1.0f, pose.glowScale());
                poseStack.translate(-0.5f, -baseY * PX, -0.5f);
                renderBox(poseStack, consumer,
                        5.8f, baseY, 5.8f, 10.2f, baseY + 0.55f, 10.2f,
                        coreSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        coreSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                        coreSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        coreSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        coreSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        coreSprite, 5.0f, 14.0f, 11.0f, 16.0f,
                        90, 245, 235, glowAlpha,
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
                poseStack.popPose();
            }
            case POROUS_SCULK_GLEAM -> {
                // Breathing fullbright bioluminescent aura veil
                TextureAtlasSprite gleamSprite = atlas.apply(SCULK_GLEAM_TEX);
                VertexConsumer consumer = bufferSource.getBuffer(
                        RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                );
                poseStack.pushPose();
                poseStack.translate(0.5f, 0.0f, 0.5f);
                poseStack.scale(pose.glowScale(), 1.0f, pose.glowScale());
                poseStack.translate(-0.5f, 0.0f, -0.5f);
                renderBox(poseStack, consumer,
                        3.92f, 0.04f, 3.92f, 12.08f, h + 0.12f + lift * 0.4f, 12.08f,
                        gleamSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                        gleamSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                        gleamSprite, 4.0f, 14.0f, 12.0f, 16.0f,
                        gleamSprite, 4.0f, 14.0f, 12.0f, 16.0f,
                        gleamSprite, 4.0f, 14.0f, 12.0f, 16.0f,
                        gleamSprite, 4.0f, 14.0f, 12.0f, 16.0f,
                        185, 255, 160, Math.min(200, glowAlpha),
                        LightTexture.FULL_BRIGHT, packedOverlay, false);
                poseStack.popPose();
            }
            default -> {
            }
        }
    }

    private static void renderAncientVase(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            boolean pressed,
            DeeperDarkerAnimation.DeeperDarkerPose pose,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite vaseSprite = atlas.apply(ANCIENT_VASE_TEX);
        VertexConsumer consumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        float sinkOffset = 8.0f - pose.buttonHeightPx();
        float bodyTop = Math.max(4.6f, 6.0f - sinkOffset * 0.75f);
        float neckTop = bodyTop + 1.1f;
        float rimTop = neckTop + 0.9f;

        // Vase body
        renderBox(poseStack, consumer, 4.8f, 0.0f, 4.8f, 11.2f, bodyTop, 11.2f,
                vaseSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                vaseSprite, 4.0f, 4.0f, 12.0f, 12.0f,
                vaseSprite, 4.0f, 6.0f, 12.0f, 16.0f,
                vaseSprite, 4.0f, 6.0f, 12.0f, 16.0f,
                vaseSprite, 4.0f, 6.0f, 12.0f, 16.0f,
                vaseSprite, 4.0f, 6.0f, 12.0f, 16.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);

        // Vase neck
        renderBox(poseStack, consumer, 5.8f, bodyTop, 5.8f, 10.2f, neckTop, 10.2f,
                vaseSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                vaseSprite, 6.0f, 6.0f, 10.0f, 10.0f,
                vaseSprite, 6.0f, 3.0f, 10.0f, 6.0f,
                vaseSprite, 6.0f, 3.0f, 10.0f, 6.0f,
                vaseSprite, 6.0f, 3.0f, 10.0f, 6.0f,
                vaseSprite, 6.0f, 3.0f, 10.0f, 6.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);

        // Vase rim
        renderBox(poseStack, consumer, 5.2f, neckTop, 5.2f, 10.8f, rimTop, 10.8f,
                vaseSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                vaseSprite, 5.0f, 5.0f, 11.0f, 11.0f,
                vaseSprite, 5.0f, 1.0f, 11.0f, 3.0f,
                vaseSprite, 5.0f, 1.0f, 11.0f, 3.0f,
                vaseSprite, 5.0f, 1.0f, 11.0f, 3.0f,
                vaseSprite, 5.0f, 1.0f, 11.0f, 3.0f,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);

        if (pressed || pose.glowAlpha() > 0.25f) {
            TextureAtlasSprite soulGlow = atlas.apply(SCULK_GLEAM_TEX);
            VertexConsumer glowConsumer = bufferSource.getBuffer(
                    RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
            );
            int glowAlpha = Math.max(30, Math.min(220, Math.round(pose.glowAlpha() * 235.0f)));
            renderBox(poseStack, glowConsumer, 6.2f, rimTop - 0.2f, 6.2f, 9.8f, rimTop + 0.15f + pose.accentLiftPx(), 9.8f,
                    soulGlow, 6.0f, 6.0f, 10.0f, 10.0f,
                    soulGlow, 6.0f, 6.0f, 10.0f, 10.0f,
                    soulGlow, 6.0f, 14.0f, 10.0f, 16.0f,
                    soulGlow, 6.0f, 14.0f, 10.0f, 16.0f,
                    soulGlow, 6.0f, 14.0f, 10.0f, 16.0f,
                    soulGlow, 6.0f, 14.0f, 10.0f, 16.0f,
                    90, 235, 235, glowAlpha,
                    LightTexture.FULL_BRIGHT, packedOverlay, false);
        }
    }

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
