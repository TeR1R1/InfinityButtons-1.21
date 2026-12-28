package net.larsmans.infinitybuttons.compat.supplementaries.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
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
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Client-only {@link AbstractCompatBlockEntityRenderer} for Supplementaries decorative mechanism buttons.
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
        extends AbstractCompatBlockEntityRenderer<SupplementariesMechanismBlockEntity> {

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
    private static final ResourceLocation TEX_HOURGLASS_SAND =
            ResourceLocation.withDefaultNamespace("block/red_sand");
    private static final ResourceLocation TEX_WATER = ResourceLocation.withDefaultNamespace("block/water_still");

    private static final int SAND_TINT_R = 220;
    private static final int SAND_TINT_G = 72;
    private static final int SAND_TINT_B = 56;

    // Verified per-face UVs matching hourglass_button.json and supplementaries:block/hourglass
    public static final PixelBoxRenderer.BoxFaceUvs HOURGLASS_BOTTOM_CAP_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(0.0f, 14.0f, 8.0f, 16.0f),
            new PixelBoxRenderer.FaceUv(8.0f, 8.0f, 16.0f, 16.0f),
            new PixelBoxRenderer.FaceUv(8.0f, 8.0f, 16.0f, 16.0f)
    );
    public static final PixelBoxRenderer.BoxFaceUvs HOURGLASS_TOP_CAP_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 8.0f, 2.0f),
            new PixelBoxRenderer.FaceUv(8.0f, 8.0f, 16.0f, 16.0f),
            new PixelBoxRenderer.FaceUv(8.0f, 8.0f, 16.0f, 16.0f)
    );
    public static final PixelBoxRenderer.BoxFaceUvs HOURGLASS_LOWER_BULB_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(1.0f, 9.0f, 7.0f, 14.0f),
            new PixelBoxRenderer.FaceUv(10.0f, 0.0f, 16.0f, 6.0f),
            null
    );
    public static final PixelBoxRenderer.BoxFaceUvs HOURGLASS_UPPER_BULB_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(1.0f, 2.0f, 7.0f, 7.0f),
            null,
            new PixelBoxRenderer.FaceUv(10.0f, 0.0f, 16.0f, 6.0f)
    );
    public static final PixelBoxRenderer.BoxFaceUvs HOURGLASS_WAIST_UVS = PixelBoxRenderer.BoxFaceUvs.sidesOnly(
            new PixelBoxRenderer.FaceUv(3.0f, 7.0f, 5.0f, 9.0f)
    );

    // 3D faucet valve stem and 1px-thick non-overlapping cross-handle UVs (supplementaries:block/faucet)
    private static final PixelBoxRenderer.BoxFaceUvs FAUCET_STEM_UVS = PixelBoxRenderer.BoxFaceUvs.sidesOnly(
            new PixelBoxRenderer.FaceUv(6.0f, 0.0f, 8.0f, 1.0f)
    );
    private static final PixelBoxRenderer.BoxFaceUvs FAUCET_CROSS_EW_UVS = PixelBoxRenderer.BoxFaceUvs.of(
            new PixelBoxRenderer.FaceUv(10.0f, 2.0f, 16.0f, 4.0f),
            new PixelBoxRenderer.FaceUv(10.0f, 2.0f, 16.0f, 4.0f),
            new PixelBoxRenderer.FaceUv(10.0f, 2.0f, 16.0f, 3.0f),
            new PixelBoxRenderer.FaceUv(10.0f, 3.0f, 16.0f, 4.0f),
            new PixelBoxRenderer.FaceUv(6.0f, 0.0f, 8.0f, 1.0f),
            new PixelBoxRenderer.FaceUv(6.0f, 0.0f, 8.0f, 1.0f)
    );
    private static final PixelBoxRenderer.BoxFaceUvs FAUCET_CROSS_NORTH_UVS = PixelBoxRenderer.BoxFaceUvs.of(
            new PixelBoxRenderer.FaceUv(12.0f, 0.0f, 14.0f, 2.0f),
            new PixelBoxRenderer.FaceUv(12.0f, 0.0f, 14.0f, 2.0f),
            new PixelBoxRenderer.FaceUv(6.0f, 0.0f, 8.0f, 1.0f),
            null,
            new PixelBoxRenderer.FaceUv(12.0f, 0.0f, 14.0f, 1.0f),
            new PixelBoxRenderer.FaceUv(12.0f, 1.0f, 14.0f, 2.0f)
    );
    private static final PixelBoxRenderer.BoxFaceUvs FAUCET_CROSS_SOUTH_UVS = PixelBoxRenderer.BoxFaceUvs.of(
            new PixelBoxRenderer.FaceUv(12.0f, 4.0f, 14.0f, 6.0f),
            new PixelBoxRenderer.FaceUv(12.0f, 4.0f, 14.0f, 6.0f),
            null,
            new PixelBoxRenderer.FaceUv(6.0f, 0.0f, 8.0f, 1.0f),
            new PixelBoxRenderer.FaceUv(12.0f, 4.0f, 14.0f, 5.0f),
            new PixelBoxRenderer.FaceUv(12.0f, 5.0f, 14.0f, 6.0f)
    );

    // Per-face UVs matching crank_button.json (supplementaries:block/crank_handle)
    private static final PixelBoxRenderer.BoxFaceUvs CRANK_AXLE_UVS = PixelBoxRenderer.BoxFaceUvs.of(
            new PixelBoxRenderer.FaceUv(7.0f, 12.0f, 9.0f, 16.0f),
            new PixelBoxRenderer.FaceUv(7.0f, 12.0f, 9.0f, 16.0f),
            new PixelBoxRenderer.FaceUv(14.0f, 14.0f, 16.0f, 16.0f),
            new PixelBoxRenderer.FaceUv(0.0f, 0.0f, 2.0f, 2.0f),
            new PixelBoxRenderer.FaceUv(6.0f, 12.0f, 10.0f, 14.0f),
            new PixelBoxRenderer.FaceUv(6.0f, 12.0f, 10.0f, 14.0f)
    );
    private static final PixelBoxRenderer.BoxFaceUvs CRANK_UPPER_ARM_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(7.0f, 5.0f, 9.0f, 12.0f),
            new PixelBoxRenderer.FaceUv(0.0f, 14.0f, 2.0f, 16.0f),
            null
    );
    private static final PixelBoxRenderer.BoxFaceUvs CRANK_LOWER_STUB_UVS = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
            new PixelBoxRenderer.FaceUv(7.0f, 14.0f, 9.0f, 16.0f),
            null,
            new PixelBoxRenderer.FaceUv(14.0f, 14.0f, 16.0f, 16.0f)
    );

    public SupplementariesMechanismBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static ResourceLocation getHourglassSandTexture() {
        return TEX_HOURGLASS_SAND;
    }

    @Override
    protected void renderBlockEntity(
            SupplementariesMechanismBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            Vec3 cameraPos
    ) {
        BlockState state = blockEntity.getBlockState();
        Block block = state.getBlock();
        if (!(block instanceof SupplementariesMechanismButton mechanismButton)) {
            return;
        }

        boolean animate = isButtonAnimationsEnabled();
        boolean pressed = state.getValue(SupplementariesMechanismButton.PRESSED);
        Direction facing = state.getValue(SupplementariesMechanismButton.FACING);
        float activeTicks = animate ? blockEntity.getInterpolatedActiveTicks(partialTick) : 0.0f;
        float releaseTicks = animate ? blockEntity.getInterpolatedReleaseTicks(partialTick) : 0.0f;

        poseStack.pushPose();
        // Align local model coordinates (authored for facing=NORTH) to the block's horizontal facing
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingToYRot(facing)));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        if (block instanceof FaucetButton) {
            VertexConsumer cutoutConsumer = bufferSource.getBuffer(
                    RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
            );
            renderFaucetValve(poseStack, cutoutConsumer, bufferSource, animate, pressed, activeTicks, releaseTicks,
                    packedLight, packedOverlay);
        } else if (block instanceof CrankButton) {
            VertexConsumer cutoutConsumer = bufferSource.getBuffer(
                    RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
            );
            renderCrankHandle(poseStack, cutoutConsumer, animate, pressed, activeTicks, releaseTicks,
                    packedLight, packedOverlay);
        } else if (block instanceof HourglassButton) {
            renderHourglass(poseStack, bufferSource, animate, pressed, activeTicks, releaseTicks,
                    mechanismButton.getPressTicks(), packedLight, packedOverlay);
        }

        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderFaucetValve(
            PoseStack poseStack,
            VertexConsumer cutoutConsumer,
            MultiBufferSource bufferSource,
            boolean animate,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite faucetSprite = blockSprite(TEX_FAUCET);
        float valveAngle = animate
                ? MechanismAnimationCurves.evaluateFaucetValveAngle(pressed, activeTicks, releaseTicks)
                : (pressed ? -135.0f : 0.0f);
        float liftPx = animate
                ? MechanismAnimationCurves.evaluateFaucetValveLiftPx(pressed, activeTicks, releaseTicks)
                : (pressed ? 0.45f : 0.0f);

        poseStack.pushPose();
        // Pivot around valve stem center (8, 13.5, 9) in block pixels
        poseStack.translate(8.0f * PIXEL, (13.5f + liftPx) * PIXEL, 9.0f * PIXEL);
        poseStack.mulPose(Axis.YP.rotationDegrees(valveAngle));
        poseStack.translate(-8.0f * PIXEL, -13.5f * PIXEL, -9.0f * PIXEL);

        PoseStack.Pose valvePose = poseStack.last();

        // Valve stem [7, 13, 8] -> [9, 14, 10]
        PixelBoxRenderer.renderBox(valvePose, cutoutConsumer, faucetSprite,
                7.0f, 13.0f, 8.0f, 9.0f, 14.0f, 10.0f,
                FAUCET_STEM_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        // 3D 1px-thick cross-valve wheel [5..11, 14..15, 6..12] as 3 non-overlapping boxes
        PixelBoxRenderer.renderBox(valvePose, cutoutConsumer, faucetSprite,
                5.0f, 14.0f, 8.0f, 11.0f, 15.0f, 10.0f,
                FAUCET_CROSS_EW_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        PixelBoxRenderer.renderBox(valvePose, cutoutConsumer, faucetSprite,
                7.0f, 14.0f, 6.0f, 9.0f, 15.0f, 8.0f,
                FAUCET_CROSS_NORTH_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        PixelBoxRenderer.renderBox(valvePose, cutoutConsumer, faucetSprite,
                7.0f, 14.0f, 10.0f, 9.0f, 15.0f, 12.0f,
                FAUCET_CROSS_SOUTH_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        poseStack.popPose();

        // Pulsing translucent water bead emerging beneath the spout while active
        if (animate && pressed && activeTicks >= 2.0f) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(activeTicks * 0.65));
            float dropBottom = 3.8f + (1.0f - pulse) * 0.9f;
            TextureAtlasSprite waterSprite = blockSprite(TEX_WATER);
            VertexConsumer waterConsumer = bufferSource.getBuffer(
                    RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
            );
            PixelBoxRenderer.renderBox(poseStack.last(), waterConsumer, waterSprite,
                    7.2f, dropBottom, 7.2f, 8.8f, 5.4f, 8.8f,
                    PixelBoxRenderer.BoxFaceUvs.all(PixelBoxRenderer.FaceUv.full()),
                    63, 118, 228, 210, packedLight, packedOverlay, true);
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderCrankHandle(
            PoseStack poseStack,
            VertexConsumer consumer,
            boolean animate,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite handleSprite = blockSprite(TEX_CRANK_HANDLE);
        float angle = animate
                ? MechanismAnimationCurves.evaluateCrankAngle(pressed, activeTicks, releaseTicks)
                : (pressed ? 90.0f : 0.0f);
        float plungePx = animate
                ? MechanismAnimationCurves.evaluateCrankPlungePx(pressed, activeTicks, releaseTicks)
                : (pressed ? 0.35f : 0.0f);

        poseStack.pushPose();
        // Pivot around hub center (8, 8, 12) and plunge slightly into the wall plate when engaged
        poseStack.translate(8.0f * PIXEL, 8.0f * PIXEL, (12.0f + plungePx) * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.translate(-8.0f * PIXEL, -8.0f * PIXEL, -12.0f * PIXEL);

        PoseStack.Pose crankPose = poseStack.last();

        // Central axle [7, 7, 10] -> [9, 9, 14]
        PixelBoxRenderer.renderBox(crankPose, consumer, handleSprite,
                7.0f, 7.0f, 10.0f, 9.0f, 9.0f, 14.0f,
                CRANK_AXLE_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        // Upper wooden crank arm [7, 9, 11] -> [9, 16, 13]
        PixelBoxRenderer.renderBox(crankPose, consumer, handleSprite,
                7.0f, 9.0f, 11.0f, 9.0f, 16.0f, 13.0f,
                CRANK_UPPER_ARM_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        // Counterweight lower stub [7, 5, 11] -> [9, 7, 13]
        PixelBoxRenderer.renderBox(crankPose, consumer, handleSprite,
                7.0f, 5.0f, 11.0f, 9.0f, 7.0f, 13.0f,
                CRANK_LOWER_STUB_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderHourglass(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            boolean animate,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int totalPressTicks,
            int packedLight,
            int packedOverlay
    ) {
        TextureAtlasSprite frameSprite = blockSprite(TEX_HOURGLASS);
        TextureAtlasSprite sandSprite = blockSprite(TEX_HOURGLASS_SAND);

        boolean isFlipping = animate && pressed && activeTicks < MechanismAnimationCurves.HOURGLASS_FLIP_DURATION;
        float flipAngle = animate
                ? MechanismAnimationCurves.evaluateHourglassFlipAngle(pressed, activeTicks)
                : 0.0f;
        float verticalOffsetPx = animate
                ? MechanismAnimationCurves.evaluateHourglassVerticalOffsetPx(pressed, activeTicks, releaseTicks)
                : (pressed ? -0.6f : 0.0f);
        float releaseTilt = animate
                ? MechanismAnimationCurves.evaluateHourglassReleaseTilt(pressed, releaseTicks)
                : 0.0f;

        poseStack.pushPose();
        poseStack.translate(8.0f * PIXEL, (8.0f + verticalOffsetPx) * PIXEL, 8.0f * PIXEL);
        poseStack.mulPose(Axis.ZP.rotationDegrees(flipAngle + releaseTilt));
        poseStack.translate(-8.0f * PIXEL, -8.0f * PIXEL, -8.0f * PIXEL);

        PoseStack.Pose pose = poseStack.last();

        // Pass 1: Render opaque 3D redstone sand first so translucent glass blends cleanly over it
        VertexConsumer solidSandConsumer = bufferSource.getBuffer(
                RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS)
        );
        if (isFlipping) {
            // During the 180° flip, sand rides inside the rotating lower bulb (which becomes the upper bulb)
            renderSandBox(pose, solidSandConsumer, sandSprite,
                    5.5f, 2.25f, 5.5f, 10.5f, 6.5f, 10.5f,
                    packedLight, packedOverlay, true, true);
        } else {
            float drain = animate
                    ? MechanismAnimationCurves.evaluateHourglassSandDrain(pressed, activeTicks, totalPressTicks)
                    : (pressed ? 0.0f : 1.0f);
            float upperHeight = 4.25f * (1.0f - drain);
            float lowerHeight = 4.25f * drain;

            if (upperHeight > 0.08f) {
                renderSandBox(pose, solidSandConsumer, sandSprite,
                        5.5f, 9.25f, 5.5f, 10.5f, 9.25f + upperHeight, 10.5f,
                        packedLight, packedOverlay, true, true);
            }
            if (lowerHeight > 0.08f) {
                renderSandBox(pose, solidSandConsumer, sandSprite,
                        5.5f, 2.25f, 5.5f, 10.5f, 2.25f + lowerHeight, 10.5f,
                        packedLight, packedOverlay, true, true);
            }
            if (animate && pressed && drain > 0.01f && drain < 0.97f) {
                // Slender falling sand stream through the waist
                renderSandBox(pose, solidSandConsumer, sandSprite,
                        7.45f, 2.25f + lowerHeight, 7.45f, 8.55f, 9.5f, 8.55f,
                        packedLight, packedOverlay, false, false);
            }
        }

        // Pass 2: Render solid brass caps with exact per-face UVs (seamless full [4,0,4]->[12,2,12] base)
        VertexConsumer brassConsumer = bufferSource.getBuffer(
                RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)
        );
        PixelBoxRenderer.renderBox(pose, brassConsumer, frameSprite,
                4.0f, 0.0f, 4.0f, 12.0f, 2.0f, 12.0f,
                HOURGLASS_BOTTOM_CAP_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        PixelBoxRenderer.renderBox(pose, brassConsumer, frameSprite,
                4.0f, 14.0f, 4.0f, 12.0f, 16.0f, 12.0f,
                HOURGLASS_TOP_CAP_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        // Pass 3: Render translucent glass bulbs and waist last so internal 3D sand remains clearly visible
        VertexConsumer glassConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
        );
        PixelBoxRenderer.renderBox(pose, glassConsumer, frameSprite,
                5.0f, 2.0f, 5.0f, 11.0f, 7.0f, 11.0f,
                HOURGLASS_LOWER_BULB_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        PixelBoxRenderer.renderBox(pose, glassConsumer, frameSprite,
                5.0f, 9.0f, 5.0f, 11.0f, 14.0f, 11.0f,
                HOURGLASS_UPPER_BULB_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);
        PixelBoxRenderer.renderBox(pose, glassConsumer, frameSprite,
                7.0f, 7.0f, 7.0f, 9.0f, 9.0f, 9.0f,
                HOURGLASS_WAIST_UVS, 255, 255, 255, 255, packedLight, packedOverlay, true);

        poseStack.popPose();
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void renderSandBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sandSprite,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            int packedLight,
            int packedOverlay,
            boolean renderTop,
            boolean renderBottom
    ) {
        float widthPx = Math.min(16.0f, Math.max(1.0f, x2Px - x1Px));
        float heightPx = Math.min(16.0f, Math.max(0.5f, y2Px - y1Px));
        float depthPx = Math.min(16.0f, Math.max(1.0f, z2Px - z1Px));

        float uStart = (16.0f - widthPx) * 0.5f;
        float uEnd = uStart + widthPx;
        float vStart = Math.max(0.0f, 16.0f - heightPx);
        float capVStart = (16.0f - depthPx) * 0.5f;
        float capVEnd = capVStart + depthPx;

        PixelBoxRenderer.FaceUv sideUv = new PixelBoxRenderer.FaceUv(uStart, vStart, uEnd, 16.0f);
        PixelBoxRenderer.FaceUv capUv = new PixelBoxRenderer.FaceUv(uStart, capVStart, uEnd, capVEnd);
        PixelBoxRenderer.BoxFaceUvs sandUvs = PixelBoxRenderer.BoxFaceUvs.sidesAndCaps(
                sideUv,
                renderTop ? capUv : null,
                renderBottom ? capUv : null
        );
        PixelBoxRenderer.renderBox(pose, consumer, sandSprite,
                x1Px, y1Px, z1Px, x2Px, y2Px, z2Px,
                sandUvs, SAND_TINT_R, SAND_TINT_G, SAND_TINT_B, 255,
                packedLight, packedOverlay, true);
    }

    private static TextureAtlasSprite blockSprite(ResourceLocation textureLocation) {
        return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(textureLocation);
    }
}
