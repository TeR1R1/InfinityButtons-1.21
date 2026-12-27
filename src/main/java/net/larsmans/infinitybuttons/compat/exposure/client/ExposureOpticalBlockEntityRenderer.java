package net.larsmans.infinitybuttons.compat.exposure.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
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
 * Renders shutter button depression + film advance lever + flash glare for
 * {@code camera_shutter_button}, glowing printing texture + depressing platen for
 * {@code lightroom_print_button}, and top-hinged frame tilt for
 * {@code photograph_frame_secret_button}.
 */
public class ExposureOpticalBlockEntityRenderer implements BlockEntityRenderer<ExposureOpticalBlockEntity> {

    private static final float PX = 1.0f / 16.0f;
    private static final double IDLE_ANIMATION_CULL_DIST_SQ = 32.0 * 32.0;

    // Exposure block textures (with vanilla fallbacks resolved cleanly by atlas)
    private static final ResourceLocation LIGHTROOM_TOP = exposureBlock("lightroom_top");
    private static final ResourceLocation LIGHTROOM_TOP_PRINTING = exposureBlock("lightroom_top_printing");
    private static final ResourceLocation LIGHTROOM_FRONT = exposureBlock("lightroom_front");
    private static final ResourceLocation LIGHTROOM_FRONT_PRINTING = exposureBlock("lightroom_front_printing");
    private static final ResourceLocation LIGHTROOM_SIDE = exposureBlock("lightroom_side");
    private static final ResourceLocation LIGHTROOM_BOTTOM = exposureBlock("lightroom_bottom");

    // Vanilla structural textures for camera housing, shutter button, and wooden frame
    private static final ResourceLocation CAMERA_BODY_TEX = vanillaBlock("polished_blackstone");
    private static final ResourceLocation CAMERA_METAL_TEX = vanillaBlock("iron_block");
    private static final ResourceLocation CAMERA_FLASH_TEX = vanillaBlock("sea_lantern");
    private static final ResourceLocation FRAME_WOOD_TEX = vanillaBlock("oak_planks");
    private static final ResourceLocation FRAME_MATTE_TEX = vanillaBlock("white_wool");
    private static final ResourceLocation FRAME_PHOTO_TEX = vanillaBlock("light_gray_wool");

    private record BoxBounds(float x1, float y1, float z1, float x2, float y2, float z2) {
    }

    private record BoxColor(int r, int g, int b, int a, boolean shadeFaces) {
        static final BoxColor WHITE_SHADED = new BoxColor(255, 255, 255, 255, true);
    }

    private record FaceSprites(
            TextureAtlasSprite up,
            TextureAtlasSprite down,
            TextureAtlasSprite north,
            TextureAtlasSprite south,
            TextureAtlasSprite west,
            TextureAtlasSprite east
    ) {
        static FaceSprites uniform(TextureAtlasSprite sprite) {
            return new FaceSprites(sprite, sprite, sprite, sprite, sprite, sprite);
        }
    }

    public ExposureOpticalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ResourceLocation exposureBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath(ExposureCompat.EXPOSURE_MOD_ID, "block/" + path);
    }

    private static ResourceLocation vanillaBlock(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", "block/" + path);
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
        float flashTicks = blockEntity.getInterpolatedFlashTicks(partialTick);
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
        boolean shouldAnimate = pressed || progress > 0.001f || flashTicks > 0.001f
                || afterglow > 0.001f || isNearCamera;

        ExposureOpticalAnimation.OpticalPose pose = shouldAnimate
                ? ExposureOpticalAnimation.solvePose(
                        variant,
                        progress,
                        blockEntity.getInterpolatedPhaseTicks(partialTick),
                        flashTicks,
                        pressed,
                        afterglow
                )
                : ExposureOpticalAnimation.OpticalPose.restFor(variant);

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        switch (variant) {
            case CAMERA_SHUTTER -> renderCameraShutter(
                    poseStack, bufferSource, atlas, pose, packedLight, packedOverlay
            );
            case LIGHTROOM_PRINT -> renderLightroomPrint(
                    poseStack, bufferSource, atlas, pressed, pose, packedLight, packedOverlay
            );
            case PHOTOGRAPH_FRAME_SECRET -> renderPhotographFrame(
                    poseStack, bufferSource, atlas, pose, packedLight, packedOverlay
            );
        }

        poseStack.popPose();
    }

    private static void renderCameraShutter(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ExposureOpticalAnimation.OpticalPose pose,
            int packedLight,
            int packedOverlay
    ) {
        VertexConsumer cutout = bufferSource.getBuffer(RenderType.cutout());
        TextureAtlasSprite bodySprite = atlas.apply(CAMERA_BODY_TEX);
        TextureAtlasSprite metalSprite = atlas.apply(CAMERA_METAL_TEX);
        TextureAtlasSprite flashSprite = atlas.apply(CAMERA_FLASH_TEX);

        // Base camera top-plate housing
        renderBox(poseStack, cutout, new BoxBounds(3.5f, 0.0f, 4.5f, 12.5f, 1.8f, 11.5f),
                FaceSprites.uniform(bodySprite), BoxColor.WHITE_SHADED, packedLight, packedOverlay);

        // Metallic shutter collar
        renderBox(poseStack, cutout, new BoxBounds(4.8f, 1.8f, 5.8f, 8.2f, 2.3f, 9.2f),
                FaceSprites.uniform(metalSprite), BoxColor.WHITE_SHADED, packedLight, packedOverlay);

        // Depressing shutter release button
        float buttonTop = Math.max(2.0f, 3.6f - pose.shutterDepressPx());
        renderBox(poseStack, cutout, new BoxBounds(5.3f, 2.0f, 6.3f, 7.7f, buttonTop, 8.7f),
                FaceSprites.uniform(metalSprite), new BoxColor(230, 230, 235, 255, true),
                packedLight, packedOverlay);

        // Film advance lever rotating around right spool pivot
        poseStack.pushPose();
        poseStack.translate(10.5f * PX, 2.2f * PX, 8.0f * PX);
        poseStack.mulPose(Axis.YP.rotationDegrees(-pose.leverAngleDeg()));
        poseStack.translate(-10.5f * PX, -2.2f * PX, -8.0f * PX);
        renderBox(poseStack, cutout, new BoxBounds(9.8f, 1.8f, 7.3f, 11.2f, 2.6f, 8.7f),
                FaceSprites.uniform(metalSprite), BoxColor.WHITE_SHADED, packedLight, packedOverlay);
        renderBox(poseStack, cutout, new BoxBounds(10.2f, 2.0f, 7.6f, 12.8f, 2.5f, 8.4f),
                FaceSprites.uniform(metalSprite), new BoxColor(200, 200, 208, 255, true),
                packedLight, packedOverlay);
        poseStack.popPose();

        // Flash window
        int flashLight = pose.flashIntensity() > 0.05f ? LightTexture.FULL_BRIGHT : packedLight;
        renderBox(poseStack, cutout, new BoxBounds(8.8f, 1.8f, 5.1f, 11.8f, 2.8f, 6.6f),
                FaceSprites.uniform(flashSprite), BoxColor.WHITE_SHADED, flashLight, packedOverlay);

        // Momentary flash glare bloom
        if (pose.flashIntensity() > 0.02f) {
            VertexConsumer glow = bufferSource.getBuffer(RenderType.translucent());
            int alpha = Math.max(24, Math.min(235, Math.round(pose.flashIntensity() * 235.0f)));
            float expand = pose.flashIntensity() * 0.65f;
            renderBox(poseStack, glow,
                    new BoxBounds(8.6f - expand, 1.7f, 4.9f - expand,
                            12.0f + expand, 3.0f + expand, 6.8f + expand),
                    FaceSprites.uniform(flashSprite),
                    new BoxColor(255, 250, 224, alpha, false),
                    LightTexture.FULL_BRIGHT, packedOverlay);
        }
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
        VertexConsumer cutout = bufferSource.getBuffer(RenderType.cutout());
        TextureAtlasSprite topSprite = atlas.apply(pressed ? LIGHTROOM_TOP_PRINTING : LIGHTROOM_TOP);
        TextureAtlasSprite frontSprite = atlas.apply(pressed ? LIGHTROOM_FRONT_PRINTING : LIGHTROOM_FRONT);
        TextureAtlasSprite sideSprite = atlas.apply(LIGHTROOM_SIDE);
        TextureAtlasSprite bottomSprite = atlas.apply(LIGHTROOM_BOTTOM);

        int housingLight = pressed ? LightTexture.FULL_BRIGHT : packedLight;

        // Main tabletop lightroom console box
        FaceSprites consoleSprites = new FaceSprites(
                topSprite, bottomSprite, frontSprite, sideSprite, sideSprite, sideSprite
        );
        renderBox(poseStack, cutout, new BoxBounds(2.0f, 0.0f, 2.0f, 14.0f, 4.5f, 14.0f),
                consoleSprites, BoxColor.WHITE_SHADED, housingLight, packedOverlay);

        // Depressing top print platen
        float platenTop = Math.max(4.6f, 6.0f - pose.platenDepressPx());
        renderBox(poseStack, cutout, new BoxBounds(3.2f, 4.5f, 3.2f, 12.8f, platenTop, 12.8f),
                FaceSprites.uniform(topSprite), BoxColor.WHITE_SHADED, housingLight, packedOverlay);

        // Warm darkroom red safelight glow overlay
        if (pose.safelightGlow() > 0.15f) {
            VertexConsumer glow = bufferSource.getBuffer(RenderType.translucent());
            int alpha = Math.max(20, Math.min(180, Math.round(pose.safelightGlow() * 170.0f)));
            renderBox(poseStack, glow, new BoxBounds(3.0f, 4.4f, 3.0f, 13.0f, platenTop + 0.15f, 13.0f),
                    FaceSprites.uniform(topSprite),
                    new BoxColor(235, 58, 48, alpha, false),
                    LightTexture.FULL_BRIGHT, packedOverlay);
        }
    }

    private static void renderPhotographFrame(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Function<ResourceLocation, TextureAtlasSprite> atlas,
            ExposureOpticalAnimation.OpticalPose pose,
            int packedLight,
            int packedOverlay
    ) {
        VertexConsumer cutout = bufferSource.getBuffer(RenderType.cutout());
        TextureAtlasSprite woodSprite = atlas.apply(FRAME_WOOD_TEX);
        TextureAtlasSprite matteSprite = atlas.apply(FRAME_MATTE_TEX);
        TextureAtlasSprite photoSprite = atlas.apply(FRAME_PHOTO_TEX);

        // Pivot gently around the top hanging nail axis (in local floor-aligned space, top edge is z = 2px)
        poseStack.pushPose();
        poseStack.translate(8.0f * PX, 1.0f * PX, 2.5f * PX);
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.frameTiltDeg()));
        poseStack.translate(-8.0f * PX, -1.0f * PX, -2.5f * PX);

        // Outer wooden picture frame
        renderBox(poseStack, cutout, new BoxBounds(2.0f, 0.0f, 2.0f, 14.0f, 1.5f, 14.0f),
                FaceSprites.uniform(woodSprite), BoxColor.WHITE_SHADED, packedLight, packedOverlay);

        // White matte border
        renderBox(poseStack, cutout, new BoxBounds(3.2f, 1.5f, 3.2f, 12.8f, 1.85f, 12.8f),
                FaceSprites.uniform(matteSprite), BoxColor.WHITE_SHADED, packedLight, packedOverlay);

        // Center photograph print inset
        renderBox(poseStack, cutout, new BoxBounds(4.2f, 1.85f, 4.2f, 11.8f, 2.05f, 11.8f),
                FaceSprites.uniform(photoSprite), new BoxColor(224, 218, 206, 255, true),
                packedLight, packedOverlay);

        poseStack.popPose();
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

    private static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            BoxBounds bounds,
            FaceSprites sprites,
            BoxColor color,
            int packedLight,
            int packedOverlay
    ) {
        float x1 = bounds.x1() * PX;
        float y1 = bounds.y1() * PX;
        float z1 = bounds.z1() * PX;
        float x2 = bounds.x2() * PX;
        float y2 = bounds.y2() * PX;
        float z2 = bounds.z2() * PX;
        PoseStack.Pose pose = poseStack.last();

        float sDown = color.shadeFaces() ? 0.5f : 1.0f;
        float sNs = color.shadeFaces() ? 0.8f : 1.0f;
        float sEw = color.shadeFaces() ? 0.6f : 1.0f;

        emitQuad(pose, consumer, sprites.up(),
                new float[]{x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1},
                new float[]{0, 1, 0}, color, 1.0f, packedLight, packedOverlay);
        emitQuad(pose, consumer, sprites.down(),
                new float[]{x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2},
                new float[]{0, -1, 0}, color, sDown, packedLight, packedOverlay);
        emitQuad(pose, consumer, sprites.north(),
                new float[]{x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1},
                new float[]{0, 0, -1}, color, sNs, packedLight, packedOverlay);
        emitQuad(pose, consumer, sprites.south(),
                new float[]{x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2},
                new float[]{0, 0, 1}, color, sNs, packedLight, packedOverlay);
        emitQuad(pose, consumer, sprites.west(),
                new float[]{x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2},
                new float[]{-1, 0, 0}, color, sEw, packedLight, packedOverlay);
        emitQuad(pose, consumer, sprites.east(),
                new float[]{x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1},
                new float[]{1, 0, 0}, color, sEw, packedLight, packedOverlay);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float[] corners,
            float[] normal,
            BoxColor color,
            float shade,
            int packedLight,
            int packedOverlay
    ) {
        float u1 = sprite.getU0();
        float v1 = sprite.getV0();
        float u2 = sprite.getU1();
        float v2 = sprite.getV1();
        int cr = Math.round(color.r() * shade);
        int cg = Math.round(color.g() * shade);
        int cb = Math.round(color.b() * shade);
        int a = color.a();
        float nx = normal[0];
        float ny = normal[1];
        float nz = normal[2];

        consumer.addVertex(pose, corners[0], corners[1], corners[2]).setColor(cr, cg, cb, a).setUv(u1, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, corners[3], corners[4], corners[5]).setColor(cr, cg, cb, a).setUv(u1, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, corners[6], corners[7], corners[8]).setColor(cr, cg, cb, a).setUv(u2, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, corners[9], corners[10], corners[11]).setColor(cr, cg, cb, a).setUv(u2, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
    }
}
