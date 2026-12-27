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
 * Renders glowing printing texture and depressing platen for {@code lightroom_print_button}.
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
        boolean shouldAnimate = pressed || progress > 0.001f
                || afterglow > 0.001f || isNearCamera;

        ExposureOpticalAnimation.OpticalPose pose = shouldAnimate
                ? ExposureOpticalAnimation.solvePose(
                        variant,
                        progress,
                        blockEntity.getInterpolatedPhaseTicks(partialTick),
                        pressed,
                        afterglow
                )
                : ExposureOpticalAnimation.OpticalPose.restFor(variant);

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);

        poseStack.pushPose();
        applyFaceAndFacingTransform(poseStack, face, facing);

        renderLightroomPrint(poseStack, bufferSource, atlas, pressed, pose, packedLight, packedOverlay);

        poseStack.popPose();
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
