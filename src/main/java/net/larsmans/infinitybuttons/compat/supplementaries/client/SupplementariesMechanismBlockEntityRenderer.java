package net.larsmans.infinitybuttons.compat.supplementaries.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.MechanismAnimationCurves;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.5 {
/*import net.minecraft.world.phys.Vec3;
*///?}

/**
 * Client-only {@link BlockEntityRenderer} for Supplementaries decorative mechanism buttons.
 * Renders smooth {@code partialTick}-interpolated nonlinear animations for:
 * <ul>
 *   <li>{@link FaucetButton}: rotating cross-valve wheel with screw-thread lift, pressure micro-tremor,
 *       and pulsing spout water bead.</li>
 *   <li>{@link CrankButton}: spring-loaded wooden crank shaft and handle rotating 90° with overshoot
 *       and damped recoil.</li>
 *   <li>{@link HourglassButton}: 180° flipping glass-and-brass assembly with real-time upper-to-lower
 *       redstone sand drainage, falling sand stream, and damped brass settle.</li>
 * </ul>
 */
public class SupplementariesMechanismBlockEntityRenderer
        implements BlockEntityRenderer<SupplementariesMechanismBlockEntity> {

    private static final float PIXEL = 1.0f / 16.0f;

    private static final ResourceLocation TEX_FAUCET = ResourceLocation.fromNamespaceAndPath(
            SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, "block/faucet"
    );
    private static final ResourceLocation TEX_CRANK_HANDLE = ResourceLocation.fromNamespaceAndPath(
            SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, "block/crank_handle"
    );
    private static final ResourceLocation TEX_HOURGLASS = ResourceLocation.fromNamespaceAndPath(
            SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, "block/hourglass"
    );
    private static final ResourceLocation TEX_HOURGLASS_SAND = ResourceLocation.fromNamespaceAndPath(
            SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, "block/hourglass_redstone"
    );
    private static final ResourceLocation TEX_WATER = ResourceLocation.withDefaultNamespace("block/water_still");

    public SupplementariesMechanismBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    //? if >=1.21.5 {
    /*public void render(
            SupplementariesMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        renderInternal(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }
    *///?} else {
    public void render(
            SupplementariesMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        renderInternal(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }
    //?}

    private void renderInternal(
            SupplementariesMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof SupplementariesMechanismButton mechanismButton)) {
            return;
        }

        boolean pressed = state.getValue(SupplementariesMechanismButton.PRESSED);
        Direction facing = state.getValue(SupplementariesMechanismButton.FACING);
        float activeTicks = blockEntity.getInterpolatedActiveTicks(partialTick);
        float releaseTicks = blockEntity.getInterpolatedReleaseTicks(partialTick);

        poseStack.pushPose();
        // Align local model coordinates (authored for facing=NORTH) to the block's horizontal facing
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToDegrees(facing)));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        VertexConsumer cutoutConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );

        if (block instanceof FaucetButton) {
            renderFaucetValve(poseStack, cutoutConsumer, bufferSource, pressed, activeTicks, releaseTicks,
                    packedLight, packedOverlay);
        } else if (block instanceof CrankButton) {
            renderCrankHandle(poseStack, cutoutConsumer, pressed, activeTicks, releaseTicks,
                    packedLight, packedOverlay);
        } else if (block instanceof HourglassButton) {
            renderHourglass(poseStack, cutoutConsumer, pressed, activeTicks, releaseTicks,
                    mechanismButton.getPressTicks(), packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    private static void renderFaucetValve(
            PoseStack poseStack,
            VertexConsumer cutoutConsumer,
            MultiBufferSource bufferSource,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite faucetSprite = blockSprite(TEX_FAUCET);
        float valveAngle = MechanismAnimationCurves.evaluateFaucetValveAngle(pressed, activeTicks, releaseTicks);
        float liftPx = MechanismAnimationCurves.evaluateFaucetValveLiftPx(pressed, activeTicks, releaseTicks);

        poseStack.pushPose();
        // Pivot around valve stem center (8, 13.5, 9) in block pixels
        poseStack.translate(8.0f * PIXEL, (13.5f + liftPx) * PIXEL, 9.0f * PIXEL);
        poseStack.mulPose(Axis.YP.rotationDegrees(valveAngle));
        poseStack.translate(-8.0f * PIXEL, -13.5f * PIXEL, -9.0f * PIXEL);

        // Valve stem [7, 13, 8] -> [9, 14, 10]
        renderBox(poseStack.last(), cutoutConsumer, faucetSprite,
                7.0f, 13.0f, 8.0f, 9.0f, 14.0f, 10.0f,
                6.0f, 0.0f, 8.0f, 1.0f,
                255, 255, 255, 255, packedLight, packedOverlay, false, false);

        // Top cross-valve wheel plane [5, 14.02, 6] -> [11, 14.02, 12]
        renderHorizontalPlane(poseStack.last(), cutoutConsumer, faucetSprite,
                5.0f, 14.02f, 6.0f, 11.0f, 12.0f,
                10.0f, 0.0f, 16.0f, 6.0f,
                255, 255, 255, 255, packedLight, packedOverlay);

        poseStack.popPose();

        // Pulsing translucent water bead emerging beneath the spout while active
        if (pressed && activeTicks >= 2.0f) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(activeTicks * 0.65));
            float dropBottom = 3.8f + (1.0f - pulse) * 0.9f;
            TextureAtlasSprite waterSprite = blockSprite(TEX_WATER);
            VertexConsumer waterConsumer = bufferSource.getBuffer(
                    RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
            );
            renderBox(poseStack.last(), waterConsumer, waterSprite,
                    7.2f, dropBottom, 7.2f, 8.8f, 5.4f, 8.8f,
                    0.0f, 0.0f, 16.0f, 16.0f,
                    63, 118, 228, 210, packedLight, packedOverlay, true, true);
        }
    }

    private static void renderCrankHandle(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite handleSprite = blockSprite(TEX_CRANK_HANDLE);
        float angle = MechanismAnimationCurves.evaluateCrankAngle(pressed, activeTicks, releaseTicks);
        float plungePx = MechanismAnimationCurves.evaluateCrankPlungePx(pressed, activeTicks, releaseTicks);

        poseStack.pushPose();
        // Pivot around hub center (8, 8, 12) and plunge slightly into the wall plate when engaged
        poseStack.translate(8.0f * PIXEL, 8.0f * PIXEL, (12.0f + plungePx) * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.translate(-8.0f * PIXEL, -8.0f * PIXEL, -12.0f * PIXEL);

        // Central axle [7, 7, 10] -> [9, 9, 14]
        renderBox(poseStack.last(), consumer, handleSprite,
                7.0f, 7.0f, 10.0f, 9.0f, 9.0f, 14.0f,
                6.0f, 12.0f, 10.0f, 14.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, true);

        // Upper wooden crank arm [7, 9, 11] -> [9, 16, 13]
        renderBox(poseStack.last(), consumer, handleSprite,
                7.0f, 9.0f, 11.0f, 9.0f, 16.0f, 13.0f,
                7.0f, 5.0f, 9.0f, 12.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, false);

        // Counterweight lower stub [7, 5, 11] -> [9, 7, 13]
        renderBox(poseStack.last(), consumer, handleSprite,
                7.0f, 5.0f, 11.0f, 9.0f, 7.0f, 13.0f,
                7.0f, 14.0f, 9.0f, 16.0f,
                255, 255, 255, 255, packedLight, packedOverlay, false, true);

        poseStack.popPose();
    }

    private static void renderHourglass(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int totalPressTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite frameSprite = blockSprite(TEX_HOURGLASS);
        TextureAtlasSprite sandSprite = blockSprite(TEX_HOURGLASS_SAND);

        boolean isFlipping = pressed && activeTicks < MechanismAnimationCurves.HOURGLASS_FLIP_DURATION;
        float flipAngle = MechanismAnimationCurves.evaluateHourglassFlipAngle(pressed, activeTicks);
        float verticalOffsetPx = MechanismAnimationCurves.evaluateHourglassVerticalOffsetPx(
                pressed, activeTicks, releaseTicks
        );
        float releaseTilt = MechanismAnimationCurves.evaluateHourglassReleaseTilt(pressed, releaseTicks);

        poseStack.pushPose();
        poseStack.translate(8.0f * PIXEL, (8.0f + verticalOffsetPx) * PIXEL, 8.0f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(flipAngle + releaseTilt));
        poseStack.translate(-8.0f * PIXEL, -8.0f * PIXEL, -8.0f * PIXEL);

        PoseStack.Pose pose = poseStack.last();

        // Bottom brass cap [4, 0.5, 4] -> [12, 2, 12]
        renderBox(pose, consumer, frameSprite,
                4.0f, 0.5f, 4.0f, 12.0f, 2.0f, 12.0f,
                0.0f, 14.0f, 8.0f, 16.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, true);

        // Top brass cap [4, 14, 4] -> [12, 16, 12]
        renderBox(pose, consumer, frameSprite,
                4.0f, 14.0f, 4.0f, 12.0f, 16.0f, 12.0f,
                0.0f, 0.0f, 8.0f, 2.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, true);

        // Lower glass bulb [5, 2, 5] -> [11, 7, 11]
        renderBox(pose, consumer, frameSprite,
                5.0f, 2.0f, 5.0f, 11.0f, 7.0f, 11.0f,
                1.0f, 9.0f, 7.0f, 14.0f,
                255, 255, 255, 255, packedLight, packedOverlay, true, false);

        // Upper glass bulb [5, 9, 5] -> [11, 14, 11]
        renderBox(pose, consumer, frameSprite,
                5.0f, 9.0f, 5.0f, 11.0f, 14.0f, 11.0f,
                1.0f, 2.0f, 7.0f, 7.0f,
                255, 255, 255, 255, packedLight, packedOverlay, false, true);

        // Narrow glass waist [7, 7, 7] -> [9, 9, 9]
        renderBox(pose, consumer, frameSprite,
                7.0f, 7.0f, 7.0f, 9.0f, 9.0f, 9.0f,
                3.0f, 7.0f, 5.0f, 9.0f,
                255, 255, 255, 255, packedLight, packedOverlay, false, false);

        // Dynamic redstone sand rendering
        if (isFlipping) {
            // During the 180° flip, sand rides inside the rotating lower bulb (which becomes the upper bulb)
            renderBox(pose, consumer, sandSprite,
                    5.5f, 2.25f, 5.5f, 10.5f, 6.5f, 10.5f,
                    0.0f, 0.0f, 16.0f, 16.0f,
                    255, 255, 255, 255, packedLight, packedOverlay, true, true);
        } else {
            float drain = MechanismAnimationCurves.evaluateHourglassSandDrain(pressed, activeTicks, totalPressTicks);
            float upperHeight = 4.25f * (1.0f - drain);
            float lowerHeight = 4.25f * drain;

            if (upperHeight > 0.08f) {
                renderBox(pose, consumer, sandSprite,
                        5.5f, 9.25f, 5.5f, 10.5f, 9.25f + upperHeight, 10.5f,
                        0.0f, 0.0f, 16.0f, 16.0f,
                        255, 255, 255, 255, packedLight, packedOverlay, true, true);
            }
            if (lowerHeight > 0.08f) {
                renderBox(pose, consumer, sandSprite,
                        5.5f, 2.25f, 5.5f, 10.5f, 2.25f + lowerHeight, 10.5f,
                        0.0f, 0.0f, 16.0f, 16.0f,
                        255, 255, 255, 255, packedLight, packedOverlay, true, true);
            }
            if (pressed && drain > 0.01f && drain < 0.97f) {
                // Slender falling sand stream through the waist
                renderBox(pose, consumer, sandSprite,
                        7.45f, 2.25f + lowerHeight, 7.45f, 8.55f, 9.5f, 8.55f,
                        6.0f, 0.0f, 10.0f, 16.0f,
                        255, 255, 255, 255, packedLight, packedOverlay, false, false);
            }
        }

        poseStack.popPose();
    }

    private static TextureAtlasSprite blockSprite(ResourceLocation textureLocation) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(textureLocation);
    }

    private static float facingToDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> -90.0f;
            case SOUTH -> 180.0f;
            case WEST -> 90.0f;
            default -> 0.0f;
        };
    }

    private static void renderHorizontalPlane(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px,
            float yPx,
            float z1Px,
            float x2Px,
            float z2Px,
            float u1Px,
            float v1Px,
            float u2Px,
            float v2Px,
            int r,
            int g,
            int b,
            int a,
            int light,
            int overlay
    ) {
        float x1 = x1Px * PIXEL;
        float y = yPx * PIXEL;
        float z1 = z1Px * PIXEL;
        float x2 = x2Px * PIXEL;
        float z2 = z2Px * PIXEL;
        float u0 = sprite.getU(u1Px * PIXEL);
        float v0 = sprite.getV(v1Px * PIXEL);
        float u1 = sprite.getU(u2Px * PIXEL);
        float v1 = sprite.getV(v2Px * PIXEL);

        vertex(pose, consumer, x1, y, z1, r, g, b, a, u0, v0, overlay, light, 0.0f, 1.0f, 0.0f);
        vertex(pose, consumer, x1, y, z2, r, g, b, a, u0, v1, overlay, light, 0.0f, 1.0f, 0.0f);
        vertex(pose, consumer, x2, y, z2, r, g, b, a, u1, v1, overlay, light, 0.0f, 1.0f, 0.0f);
        vertex(pose, consumer, x2, y, z1, r, g, b, a, u1, v0, overlay, light, 0.0f, 1.0f, 0.0f);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px,
            float y1Px,
            float z1Px,
            float x2Px,
            float y2Px,
            float z2Px,
            float u1Px,
            float v1Px,
            float u2Px,
            float v2Px,
            int r,
            int g,
            int b,
            int a,
            int light,
            int overlay,
            boolean renderTop,
            boolean renderBottom
    ) {
        float x1 = x1Px * PIXEL;
        float y1 = y1Px * PIXEL;
        float z1 = z1Px * PIXEL;
        float x2 = x2Px * PIXEL;
        float y2 = y2Px * PIXEL;
        float z2 = z2Px * PIXEL;

        float u0 = sprite.getU(u1Px * PIXEL);
        float v0 = sprite.getV(v1Px * PIXEL);
        float u1 = sprite.getU(u2Px * PIXEL);
        float v1 = sprite.getV(v2Px * PIXEL);

        // North (-Z)
        vertex(pose, consumer, x2, y2, z1, r, g, b, a, u0, v0, overlay, light, 0.0f, 0.0f, -1.0f);
        vertex(pose, consumer, x2, y1, z1, r, g, b, a, u0, v1, overlay, light, 0.0f, 0.0f, -1.0f);
        vertex(pose, consumer, x1, y1, z1, r, g, b, a, u1, v1, overlay, light, 0.0f, 0.0f, -1.0f);
        vertex(pose, consumer, x1, y2, z1, r, g, b, a, u1, v0, overlay, light, 0.0f, 0.0f, -1.0f);

        // South (+Z)
        vertex(pose, consumer, x1, y2, z2, r, g, b, a, u0, v0, overlay, light, 0.0f, 0.0f, 1.0f);
        vertex(pose, consumer, x1, y1, z2, r, g, b, a, u0, v1, overlay, light, 0.0f, 0.0f, 1.0f);
        vertex(pose, consumer, x2, y1, z2, r, g, b, a, u1, v1, overlay, light, 0.0f, 0.0f, 1.0f);
        vertex(pose, consumer, x2, y2, z2, r, g, b, a, u1, v0, overlay, light, 0.0f, 0.0f, 1.0f);

        // West (-X)
        vertex(pose, consumer, x1, y2, z1, r, g, b, a, u0, v0, overlay, light, -1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x1, y1, z1, r, g, b, a, u0, v1, overlay, light, -1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x1, y1, z2, r, g, b, a, u1, v1, overlay, light, -1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x1, y2, z2, r, g, b, a, u1, v0, overlay, light, -1.0f, 0.0f, 0.0f);

        // East (+X)
        vertex(pose, consumer, x2, y2, z2, r, g, b, a, u0, v0, overlay, light, 1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x2, y1, z2, r, g, b, a, u0, v1, overlay, light, 1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x2, y1, z1, r, g, b, a, u1, v1, overlay, light, 1.0f, 0.0f, 0.0f);
        vertex(pose, consumer, x2, y2, z1, r, g, b, a, u1, v0, overlay, light, 1.0f, 0.0f, 0.0f);

        if (renderTop) {
            vertex(pose, consumer, x1, y2, z1, r, g, b, a, u0, v0, overlay, light, 0.0f, 1.0f, 0.0f);
            vertex(pose, consumer, x1, y2, z2, r, g, b, a, u0, v1, overlay, light, 0.0f, 1.0f, 0.0f);
            vertex(pose, consumer, x2, y2, z2, r, g, b, a, u1, v1, overlay, light, 0.0f, 1.0f, 0.0f);
            vertex(pose, consumer, x2, y2, z1, r, g, b, a, u1, v0, overlay, light, 0.0f, 1.0f, 0.0f);
        }

        if (renderBottom) {
            vertex(pose, consumer, x1, y1, z2, r, g, b, a, u0, v0, overlay, light, 0.0f, -1.0f, 0.0f);
            vertex(pose, consumer, x1, y1, z1, r, g, b, a, u0, v1, overlay, light, 0.0f, -1.0f, 0.0f);
            vertex(pose, consumer, x2, y1, z1, r, g, b, a, u1, v1, overlay, light, 0.0f, -1.0f, 0.0f);
            vertex(pose, consumer, x2, y1, z2, r, g, b, a, u1, v0, overlay, light, 0.0f, -1.0f, 0.0f);
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void vertex(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            int r,
            int g,
            int b,
            int a,
            float u,
            float v,
            int overlay,
            int light,
            float nx,
            float ny,
            float nz
    ) {
        consumer.addVertex(pose, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
