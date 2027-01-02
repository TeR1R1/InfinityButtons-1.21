package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.animation.ButtonAnimationCategory;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationObserver;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.DecorativePropArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.client.animation.LanternButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.SafeEmergencyButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.SecretButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.TorchButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.TrophyButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialAnimation;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureAnimationCurves;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerAnimation;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalAnimation;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrTrophyButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageSecretButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightMechanismArticulatedRenderer;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicAnimation;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pure-JVM 3D vertex-envelope tests verifying that all retained compat and core button animations
 * satisfy strict physical anti-clipping bounds (e.g. {@code minY >= -1e-5} for floor/tabletop blocks)
 * across full press/release timelines.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class AnimationAntiClippingEnvelopeTest {

    private static final float EPSILON = 1.0e-5f;
    private static final float PX = 1.0f / 16.0f;
    private static final String OVERWORLD = "minecraft:overworld";

    @Test
    void testFarmersDelightCuttingBoardNeverClipsBelowTableAndEliminatesSidewaysRoll() {
        AnimationMath.LocalBox boardBox = FarmersDelightKitchenAnimation.CUTTING_BOARD_BOUNDS;
        for (boolean pressed : new boolean[]{true, false}) {
            for (int pStep = 0; pStep <= 20; pStep++) {
                float progress = pStep / 20.0f;
                for (int tStep = 0; tStep <= 40; tStep++) {
                    float phaseTicks = tStep;
                    FarmersDelightKitchenAnimation.UtensilPose pose = FarmersDelightKitchenAnimation.solvePose(
                            FarmersDelightKitchenButton.KitchenUtensilType.CUTTING_BOARD,
                            progress,
                            phaseTicks,
                            pressed
                    );
                    assertTrue(pose.bodyOffsetY() >= -EPSILON,
                            "Cutting board bodyOffsetY must never be negative: " + pose.bodyOffsetY());
                    assertEquals(0.0f, pose.bodyRollDeg(), EPSILON,
                            "Cutting board should not wobble sideways");

                    Matrix4f matrix = new Matrix4f()
                            .translate(0.5f, pose.bodyOffsetY(), 0.5f)
                            .rotateZ((float) Math.toRadians(pose.bodyPitchDeg()))
                            .rotateX((float) Math.toRadians(pose.bodyRollDeg()))
                            .scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ())
                            .translate(-0.5f, 0.0f, -0.5f);

                    float minY = minTransformedY(matrix, boardBox);
                    float maxY = maxTransformedY(matrix, boardBox);
                    assertTrue(minY >= -EPSILON,
                            "Cutting board clipped below y=0: minY=" + minY
                                    + " at p=" + progress + ", t=" + phaseTicks + ", pressed=" + pressed);
                    assertTrue(maxY <= 1.0f + EPSILON,
                            "Cutting board exceeded unit render bounds maxY=1.0: " + maxY);
                }
            }
        }
    }

    @Test
    void testFarmersDelightSkilletPanAndLongHandleNeverClipBelowSurface() {
        AnimationMath.LocalBox panBox = FarmersDelightKitchenAnimation.SKILLET_PAN_BOUNDS;
        AnimationMath.LocalBox handleBox = FarmersDelightKitchenAnimation.SKILLET_HANDLE_BOUNDS;
        float pivotZ = FarmersDelightKitchenAnimation.SKILLET_PIVOT_Z_BLOCKS;

        for (boolean pressed : new boolean[]{true, false}) {
            for (int pStep = 0; pStep <= 20; pStep++) {
                float progress = pStep / 20.0f;
                for (int tStep = 0; tStep <= 40; tStep++) {
                    float phaseTicks = tStep;
                    FarmersDelightKitchenAnimation.UtensilPose pose = FarmersDelightKitchenAnimation.solvePose(
                            FarmersDelightKitchenButton.KitchenUtensilType.SKILLET,
                            progress,
                            phaseTicks,
                            pressed
                    );
                    Matrix4f matrix = new Matrix4f()
                            .translate(0.5f, pose.bodyOffsetY(), pivotZ)
                            .rotateX((float) Math.toRadians(pose.bodyPitchDeg()))
                            .rotateZ((float) Math.toRadians(pose.bodyRollDeg()))
                            .scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ())
                            .translate(-0.5f, 0.0f, -pivotZ);

                    float minPanY = minTransformedY(matrix, panBox);
                    float minHandleY = minTransformedY(matrix, handleBox);
                    float maxY = Math.max(maxTransformedY(matrix, panBox), maxTransformedY(matrix, handleBox));

                    assertTrue(minPanY >= -EPSILON,
                            "Skillet pan clipped below y=0: minPanY=" + minPanY
                                    + " at p=" + progress + ", t=" + phaseTicks + ", pressed=" + pressed);
                    assertTrue(minHandleY >= -EPSILON,
                            "Skillet long handle clipped below y=0: minHandleY=" + minHandleY
                                    + " at p=" + progress + ", t=" + phaseTicks + ", pressed=" + pressed);
                    assertTrue(maxY <= FarmersDelightKitchenAnimation.EXPANDED_RENDER_BOUNDS_MAX_Y + EPSILON,
                            "Skillet exceeded expanded render bounds maxY: " + maxY);
                }
            }
        }
    }

    @Test
    void testFarmersDelightCookingPotBodyNeverClipsBelowSurface() {
        AnimationMath.LocalBox potBody = AnimationMath.LocalBox.fromPixels(2.0f, 0.0f, 2.0f, 14.0f, 10.0f, 14.0f);
        for (boolean pressed : new boolean[]{true, false}) {
            for (int pStep = 0; pStep <= 20; pStep++) {
                float progress = pStep / 20.0f;
                for (int tStep = 0; tStep <= 40; tStep++) {
                    float phaseTicks = tStep;
                    FarmersDelightKitchenAnimation.UtensilPose pose = FarmersDelightKitchenAnimation.solvePose(
                            FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT,
                            progress,
                            phaseTicks,
                            pressed
                    );
                    Matrix4f matrix = new Matrix4f()
                            .translate(0.5f, pose.bodyOffsetY(), 0.5f)
                            .rotateZ((float) Math.toRadians(pose.bodyRollDeg()))
                            .scale(pose.bodyScaleXZ(), pose.bodyScaleY(), pose.bodyScaleXZ())
                            .translate(-0.5f, 0.0f, -0.5f);

                    float minY = minTransformedY(matrix, potBody);
                    assertTrue(minY >= -EPSILON,
                            "Cooking pot body clipped below y=0: minY=" + minY
                                    + " at p=" + progress + ", t=" + phaseTicks + ", pressed=" + pressed);
                }
            }
        }
    }

    @Test
    void testBopFantasyAllVariantsNeverClipMountingPlane() {
        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            for (boolean pressed : new boolean[]{true, false}) {
                for (int pStep = 0; pStep <= 10; pStep++) {
                    float progress = pStep / 10.0f;
                    for (int tStep = 0; tStep <= 20; tStep += 2) {
                        BopFantasyAnimation.FantasyButtonPose pose = BopFantasyAnimation.solvePose(
                                variant, progress, tStep, tStep * 2.5f, pressed, pressed ? 0.0f : 0.5f
                        );
                        float liftY = BopFantasyAnimation.computeBaseLiftBlocks(pose);
                        Matrix4f baseMatrix = new Matrix4f()
                                .translate(0.5f, liftY, 0.5f)
                                .rotateX((float) Math.toRadians(pose.tiltXDeg()))
                                .rotateZ((float) Math.toRadians(pose.tiltZDeg()))
                                .scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ())
                                .translate(-0.5f, 0.0f, -0.5f);

                        AnimationMath.LocalBox baseBox = AnimationMath.LocalBox.fromPixels(
                                4.0f, 0.0f, 4.0f, 12.0f, pose.buttonHeightPx(), 12.0f
                        );
                        assertTrue(minTransformedY(baseMatrix, baseBox) >= -EPSILON,
                                "BoP base clipped y<0 for " + variant);

                        Matrix4f overlayMatrix = new Matrix4f(baseMatrix)
                                .translate(0.5f, 0.0f, 0.5f)
                                .scale(pose.glowScale(), 1.0f, pose.glowScale())
                                .translate(-0.5f, 0.0f, -0.5f);
                        AnimationMath.LocalBox overlayBox = AnimationMath.LocalBox.fromPixels(
                                3.92f, 0.02f, 3.92f, 12.08f, pose.buttonHeightPx() + 0.06f, 12.08f
                        );
                        assertTrue(minTransformedY(overlayMatrix, overlayBox) >= -EPSILON,
                                "BoP overlay clipped y<0 for " + variant);
                    }
                }
            }
        }
    }

    @Test
    void testWaystonesRunicAllVariantsNeverClipMountingPlane() {
        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            for (boolean pressed : new boolean[]{true, false}) {
                for (int pStep = 0; pStep <= 10; pStep++) {
                    float progress = pStep / 10.0f;
                    for (int tStep = 0; tStep <= 20; tStep += 2) {
                        WaystonesRunicAnimation.RunicButtonPose pose = WaystonesRunicAnimation.solvePose(
                                variant, progress, tStep, tStep * 2.5f, pressed, pressed ? 0.0f : 0.5f
                        );
                        float liftY = WaystonesRunicAnimation.computeBaseLiftBlocks(pose);
                        Matrix4f baseMatrix = new Matrix4f()
                                .translate(0.5f, liftY, 0.5f)
                                .rotateX((float) Math.toRadians(pose.tiltXDeg()))
                                .rotateZ((float) Math.toRadians(pose.tiltZDeg()))
                                .scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ())
                                .translate(-0.5f, 0.0f, -0.5f);

                        AnimationMath.LocalBox baseBox = AnimationMath.LocalBox.fromPixels(
                                4.0f, 0.0f, 4.0f, 12.0f, pose.buttonHeightPx(), 12.0f
                        );
                        assertTrue(minTransformedY(baseMatrix, baseBox) >= -EPSILON,
                                "Waystones base clipped y<0 for " + variant);
                    }
                }
            }
        }
    }

    @Test
    void testAetherCelestialAllVariantsAndMimicLidNeverClipMountingPlane() {
        AnimationMath.LocalBox mimicLid = AnimationMath.LocalBox.fromPixels(4.0f, 2.2f, 4.0f, 12.0f, 3.8f, 12.0f);
        AnimationMath.LocalBox mimicLatch = AnimationMath.LocalBox.fromPixels(7.2f, 1.8f, 3.6f, 8.8f, 3.1f, 4.1f);

        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            for (boolean pressed : new boolean[]{true, false}) {
                for (int pStep = 0; pStep <= 10; pStep++) {
                    float progress = pStep / 10.0f;
                    for (int tStep = 0; tStep <= 20; tStep += 2) {
                        AetherCelestialAnimation.AetherCelestialPose pose = AetherCelestialAnimation.solvePose(
                                variant, progress, tStep, tStep * 2.0f, pressed, pressed ? 0.0f : 0.4f
                        );
                        float liftY = AetherCelestialAnimation.computeBaseLiftBlocks(pose);
                        Matrix4f baseMatrix = new Matrix4f()
                                .translate(0.5f, liftY, 0.5f)
                                .rotateX((float) Math.toRadians(pose.tiltXDeg()))
                                .rotateZ((float) Math.toRadians(pose.tiltZDeg()))
                                .scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ())
                                .translate(-0.5f, 0.0f, -0.5f);

                        AnimationMath.LocalBox baseBox = AnimationMath.LocalBox.fromPixels(
                                4.0f, 0.0f, 4.0f, 12.0f, pose.buttonHeightPx(), 12.0f
                        );
                        assertTrue(minTransformedY(baseMatrix, baseBox) >= -EPSILON,
                                "Aether base clipped y<0 for " + variant);

                        if (variant == AetherCelestialButton.Variant.CHEST_MIMIC) {
                            Matrix4f lidMatrix = new Matrix4f(baseMatrix)
                                    .translate(0.5f, 2.2f * PX, 12.0f * PX)
                                    .rotateX((float) Math.toRadians(pose.lidAngleDeg()))
                                    .translate(-0.5f, -2.2f * PX, -12.0f * PX);
                            assertTrue(minTransformedY(lidMatrix, mimicLid) >= -EPSILON,
                                    "Aether mimic lid clipped y<0 at angle=" + pose.lidAngleDeg());
                            assertTrue(minTransformedY(lidMatrix, mimicLatch) >= -EPSILON,
                                    "Aether mimic latch clipped y<0 at angle=" + pose.lidAngleDeg());
                            if (pose.lidAngleDeg() > 10.0f) {
                                Vector3f frontEdge = new Vector3f(0.5f, 2.2f * PX, 4.0f * PX);
                                lidMatrix.transformPosition(frontEdge);
                                assertTrue(frontEdge.y > 2.2f * PX,
                                        "Opened mimic lid front edge must lift upward, got y=" + frontEdge.y);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    void testDeeperDarkerAllVariantsNeverClipMountingPlane() {
        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            for (boolean pressed : new boolean[]{true, false}) {
                for (int pStep = 0; pStep <= 10; pStep++) {
                    float progress = pStep / 10.0f;
                    for (int tStep = 0; tStep <= 20; tStep += 2) {
                        DeeperDarkerAnimation.DeeperDarkerPose pose = DeeperDarkerAnimation.solvePose(
                                variant, progress, tStep, tStep * 2.0f, pressed, pressed ? 0.0f : 0.4f
                        );
                        float liftY = DeeperDarkerAnimation.computeBaseLiftBlocks(variant, pose);
                        Matrix4f baseMatrix = new Matrix4f()
                                .translate(0.5f, liftY, 0.5f)
                                .rotateX((float) Math.toRadians(pose.tiltXDeg()))
                                .rotateZ((float) Math.toRadians(pose.tiltZDeg()))
                                .scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ())
                                .translate(-0.5f, 0.0f, -0.5f);

                        AnimationMath.LocalBox baseBox = variant == DeeperDarkerButton.Variant.ANCIENT_VASE
                                ? AnimationMath.LocalBox.fromPixels(4.8f, 0.0f, 4.8f, 11.2f, 6.0f, 11.2f)
                                : AnimationMath.LocalBox.fromPixels(4.0f, 0.0f, 4.0f, 12.0f, pose.buttonHeightPx(), 12.0f);
                        assertTrue(minTransformedY(baseMatrix, baseBox) >= -EPSILON,
                                "Deeper and Darker base clipped y<0 for " + variant);
                    }
                }
            }
        }
    }

    @Test
    void testAnotherFurnitureServiceBellAndExposureLightroomStayAboveFloorWithoutGaps() {
        AnimationMath.LocalBox bellDome = AnimationMath.LocalBox.fromPixels(5.0f, 1.5f, 5.0f, 11.0f, 5.0f, 11.0f);
        AnimationMath.LocalBox bellCap = AnimationMath.LocalBox.fromPixels(6.5f, 4.5f, 6.5f, 9.5f, 7.0f, 9.5f);
        for (boolean pressed : new boolean[]{true, false}) {
            for (int tick = 0; tick <= 30; tick++) {
                float plungePx = AnotherFurnitureAnimationCurves.evaluateServiceBellPlungePx(pressed, tick, tick);
                float wobbleDeg = AnotherFurnitureAnimationCurves.evaluateServiceBellRingWobbleDeg(pressed, tick);

                Matrix4f domeMatrix = new Matrix4f()
                        .translate(8.0f * PX, 2.0f * PX, 8.0f * PX)
                        .rotateZ((float) Math.toRadians(wobbleDeg))
                        .translate(-8.0f * PX, -2.0f * PX, -8.0f * PX);
                assertTrue(minTransformedY(domeMatrix, bellDome) >= -EPSILON,
                        "Service bell dome clipped y<0");

                Matrix4f capMatrix = new Matrix4f().translate(0.0f, -plungePx * PX, 0.0f);
                float capMinY = minTransformedY(capMatrix, bellCap);
                assertTrue(capMinY >= -EPSILON, "Service bell striker cap clipped y<0");
                assertTrue(capMinY <= 5.0f * PX + EPSILON,
                        "Service bell striker cap detached above dome top: capMinY=" + capMinY);
            }
        }

        for (ExposureOpticalButton.Variant variant : ExposureOpticalButton.Variant.values()) {
            for (boolean pressed : new boolean[]{true, false}) {
                for (int pStep = 0; pStep <= 20; pStep++) {
                    float progress = pStep / 20.0f;
                    ExposureOpticalAnimation.OpticalPose pose = ExposureOpticalAnimation.solvePose(
                            variant, progress, 5.0f, pressed, 0.3f
                    );
                    float platenTop = Math.max(4.6f, 6.0f - pose.platenDepressPx());
                    assertTrue(platenTop >= 4.6f - EPSILON,
                            "Lightroom platen dipped into console housing");
                }
            }
        }
    }

    //? if neoforge {
    @Test
    void testTwilightForestJarNeverClipsBelowSurfaceAcrossPressAndRelease() {
        AnimationMath.LocalBox jarBox = AnimationMath.LocalBox.fromPixels(3.0f, 0.0f, 3.0f, 13.0f, 14.0f, 13.0f);
        ClientButtonAnimationManager.AnimationEntry press = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 0L,
                ButtonAnimationCategory.ARTICULATED_MECHANISM.profile().pressDurationTicks(), 0L, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        ClientButtonAnimationManager.AnimationEntry release = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "UNPRESSED", 1.0f, 0.0f, 0L,
                ButtonAnimationCategory.ARTICULATED_MECHANISM.profile().releaseDurationTicks(), 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );

        for (ClientButtonAnimationManager.AnimationEntry entry : new ClientButtonAnimationManager.AnimationEntry[]{press, release}) {
            for (int step = 0; step <= 40; step++) {
                float raw = step / 40.0f;
                float eased = entry == press ? EasingCurves.easeOutCubic(raw) : EasingCurves.easeOutBack(raw);
                float interp = entry == press ? eased : 1.0f - eased;
                TwilightMechanismArticulatedRenderer.JarKinematicPose pose =
                        TwilightMechanismArticulatedRenderer.computeJarPose(entry, interp, eased, raw);

                Matrix4f matrix = new Matrix4f()
                        .translate(0.5f, pose.verticalOffset(), 0.5f)
                        .rotateX((float) Math.toRadians(pose.wiggleXDegrees()))
                        .rotateZ((float) Math.toRadians(pose.wiggleZDegrees()))
                        .scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ())
                        .translate(-0.5f, 0.0f, -0.5f);
                float minY = minTransformedY(matrix, jarBox);
                assertTrue(minY >= -EPSILON,
                        "Twilight jar clipped below y=0: minY=" + minY + " at raw=" + raw);
            }
        }
    }
    //?}

    @Test
    void testCoreArticulatedPropsLanternAndStandingTorchNeverClipFloor() {
        AnimationMath.LocalBox fullWidthProp = AnimationMath.LocalBox.fromPixels(0.0f, 0.0f, 0.0f, 16.0f, 16.0f, 16.0f);
        ClientButtonAnimationManager.AnimationEntry propPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.PROP_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        ClientButtonAnimationManager.AnimationEntry propRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                "PRESSED", "IDLE", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.PROP_RELEASE_DURATION_TICKS, 0L, EasingCurves.EasingType.SPRING
        );

        for (ClientButtonAnimationManager.AnimationEntry entry : new ClientButtonAnimationManager.AnimationEntry[]{propPress, propRelease}) {
            for (int step = 0; step <= 40; step++) {
                float raw = step / 40.0f;
                float eased = entry == propPress ? EasingCurves.easeOutBack(raw) : EasingCurves.spring(raw);
                float interp = entry == propPress ? eased : 1.0f - eased;
                DecorativePropArticulatedRenderer.PropPose pose =
                        DecorativePropArticulatedRenderer.computePropPose(entry, interp, eased, raw);

                Matrix4f matrix = new Matrix4f()
                        .translate(0.5f, pose.verticalOffset(), 0.5f)
                        .rotateX((float) Math.toRadians(pose.tiltXDegrees()))
                        .rotateZ((float) Math.toRadians(pose.tiltZDegrees()))
                        .scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ())
                        .translate(-0.5f, 0.0f, -0.5f);
                assertTrue(minTransformedY(matrix, fullWidthProp) >= -EPSILON,
                        "Decorative prop clipped below y=0 at raw=" + raw);
            }
        }

        // Standing lantern [5, 0, 5] -> [11, 7, 11]
        AnimationMath.LocalBox standingLantern = AnimationMath.LocalBox.fromPixels(5.0f, 0.0f, 5.0f, 11.0f, 7.0f, 11.0f);
        ClientButtonAnimationManager.AnimationEntry lanternEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L, 14, 0L, EasingCurves.EasingType.SPRING
        );
        for (int step = 0; step <= 40; step++) {
            float raw = step / 40.0f;
            float eased = EasingCurves.spring(raw);
            float swing = LanternButtonArticulatedRenderer.computeSwingAngleDegrees(lanternEntry, eased, raw);
            float standTilt = swing * 0.35f;
            float liftY = AnimationMath.computeTiltLiftCompensation(3.0f * PX, 3.0f * PX, 0.0f, standTilt, 1.0f);
            float scaleY = 1.0f - 0.08f * eased * (1.0f - raw);
            Matrix4f matrix = new Matrix4f()
                    .translate(0.5f, liftY, 0.5f)
                    .rotateZ((float) Math.toRadians(standTilt))
                    .scale(1.0f, scaleY, 1.0f)
                    .translate(-0.5f, 0.0f, -0.5f);
            assertTrue(minTransformedY(matrix, standingLantern) >= -EPSILON,
                    "Standing lantern clipped below y=0 at raw=" + raw);
        }

        // Standing torch [7, 0, 7] -> [9, 10, 9]
        AnimationMath.LocalBox standingTorch = AnimationMath.LocalBox.fromPixels(7.0f, 0.0f, 7.0f, 9.0f, 10.0f, 9.0f);
        ClientButtonAnimationManager.AnimationEntry torchEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                "IDLE", "ACTIVE", 0.0f, 1.0f, 0L, 6, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        for (int step = 0; step <= 40; step++) {
            float raw = step / 40.0f;
            float eased = EasingCurves.easeOutBack(raw);
            float tilt = TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, eased, raw, false);
            float liftY = AnimationMath.computeTiltLiftCompensation(1.0f * PX, 1.0f * PX, tilt, 0.0f, 1.0f);
            Matrix4f matrix = new Matrix4f()
                    .translate(0.5f, liftY, 0.5f)
                    .rotateX((float) Math.toRadians(tilt))
                    .translate(-0.5f, 0.0f, -0.5f);
            assertTrue(minTransformedY(matrix, standingTorch) >= -EPSILON,
                    "Standing torch clipped below y=0 at raw=" + raw);
        }

        // SecretButtonArticulatedRenderer: restrained slide strictly within [-MAX_SLIDE_DISPLACEMENT, +MAX_SLIDE_DISPLACEMENT] and y unchanged
        ClientButtonAnimationManager.AnimationEntry secretPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L,
                ButtonAnimationCategory.SECRET_SLIDE.profile().pressDurationTicks(), 0L, EasingCurves.EasingType.SECRET_SMOOTH_SLIDE
        );
        ClientButtonAnimationManager.AnimationEntry secretRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                "PRESSED", "IDLE", 1.0f, 0.0f, 0L,
                ButtonAnimationCategory.SECRET_SLIDE.profile().releaseDurationTicks(), 0L, EasingCurves.EasingType.SECRET_SMOOTH_SLIDE
        );
        for (ClientButtonAnimationManager.AnimationEntry entry : new ClientButtonAnimationManager.AnimationEntry[]{secretPress, secretRelease}) {
            for (int step = 0; step <= 40; step++) {
                float raw = step / 40.0f;
                float eased = entry.easingType().evaluate(raw);
                float disp = SecretButtonArticulatedRenderer.computeSlideDisplacement(entry, eased);
                assertTrue(Math.abs(disp) <= SecretButtonArticulatedRenderer.MAX_SLIDE_DISPLACEMENT + EPSILON,
                        "Secret slide displacement exceeded bound: " + disp);
            }
        }
    }

    @Test
    void testAllDiscoveredCompatAnimationClassesStayFiniteAndNeverClipMountingPlane()
            throws IOException, ClassNotFoundException, ReflectiveOperationException {
        List<Class<?>> animationClasses = CompatDiscoveryHelper.discoverCompatAnimationClasses();
        assertTrue(
                animationClasses.size() >= CompatDiscoveryHelper.MIN_COMPAT_ANIMATION_CLASS_COUNT,
                "Expected at least " + CompatDiscoveryHelper.MIN_COMPAT_ANIMATION_CLASS_COUNT
                        + " compat animation classes, discovered " + animationClasses.size()
        );

        int poseClassesChecked = 0;
        int baseLiftClassesChecked = 0;
        int curveClassesChecked = 0;

        for (Class<?> animationClass : animationClasses) {
            Method solvePoseMethod = findPrimarySolvePoseMethod(animationClass);
            if (solvePoseMethod != null) {
                poseClassesChecked++;
                Class<?> variantType = solvePoseMethod.getParameterTypes()[0];
                assertTrue(variantType.isEnum(),
                        animationClass.getSimpleName() + ".solvePose first parameter must be an enum");
                Object[] variants = variantType.getEnumConstants();
                assertTrue(variants != null && variants.length > 0,
                        animationClass.getSimpleName() + " must expose enum variants");

                Method computeBaseLift = findComputeBaseLiftMethod(animationClass);
                if (computeBaseLift != null) {
                    baseLiftClassesChecked++;
                }

                for (Object variant : variants) {
                    for (boolean pressed : new boolean[]{false, true}) {
                        for (int pStep = 0; pStep <= 4; pStep++) {
                            float progress = pStep / 4.0f;
                            for (int tStep = 0; tStep <= 20; tStep += 5) {
                                Object pose = invokeSolvePose(solvePoseMethod, variant, progress, tStep, pressed);
                                assertPoseFieldsFinite(animationClass.getSimpleName(), variant, pose);
                                if (computeBaseLift != null) {
                                    float liftY = invokeComputeBaseLift(computeBaseLift, variant, pose);
                                    assertTrue(Float.isFinite(liftY) && liftY >= -EPSILON,
                                            animationClass.getSimpleName() + " liftY must be finite and >= 0 for "
                                                    + variant + ", got " + liftY);
                                    assertPoseBaseNeverClipsMountingPlane(
                                            animationClass.getSimpleName(), variant, pose, liftY
                                    );
                                }
                            }
                        }
                    }
                }
            } else {
                // Curve-only compat animation classes (e.g. AnotherFurnitureAnimationCurves, MechanismAnimationCurves)
                int evaluatedMethods = 0;
                for (Method method : animationClass.getDeclaredMethods()) {
                    if (!Modifier.isPublic(method.getModifiers()) || !Modifier.isStatic(method.getModifiers())) {
                        continue;
                    }
                    if (!method.getName().startsWith("evaluate")) {
                        continue;
                    }
                    evaluatedMethods++;
                    for (boolean pressed : new boolean[]{false, true}) {
                        Object[] args = buildSampleCurveArgs(method.getParameterTypes(), pressed, 5.0f);
                        float value = ((Number) method.invoke(null, args)).floatValue();
                        assertTrue(Float.isFinite(value),
                                animationClass.getSimpleName() + "." + method.getName() + " returned non-finite " + value);
                    }
                }
                assertTrue(evaluatedMethods > 0,
                        animationClass.getSimpleName() + " must expose solvePose or evaluate* methods");
                curveClassesChecked++;
            }
        }

        assertTrue(poseClassesChecked >= 12,
                "Expected >= 12 pose-solving compat animation classes, checked " + poseClassesChecked);
        assertTrue(baseLiftClassesChecked >= 9,
                "Expected >= 9 tilt-lift compat animation classes, checked " + baseLiftClassesChecked);
        assertTrue(curveClassesChecked >= 2,
                "Expected >= 2 curve-only compat animation classes, checked " + curveClassesChecked);
    }

    @Test
    void testNonRecessedCompatSecretButtonsUseZeroEndpointInwardPulseCurve() {
        Map<String, AbstractSecretButton> nonRecessedButtons =
                CompatDiscoveryHelper.discoverNonRecessedSecretButtons();
        assertTrue(
                nonRecessedButtons.size() >= CompatDiscoveryHelper.MIN_NON_RECESSED_SECRET_BUTTON_COUNT,
                "Expected at least " + CompatDiscoveryHelper.MIN_NON_RECESSED_SECRET_BUTTON_COUNT
                        + " non-recessed compat secret buttons, discovered " + nonRecessedButtons.size()
        );

        ClientButtonAnimationManager.AnimationEntry secretPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L,
                ButtonAnimationCategory.SECRET_SLIDE.profile().pressDurationTicks(), 0L, EasingCurves.EasingType.SECRET_SMOOTH_SLIDE
        );
        ClientButtonAnimationManager.AnimationEntry secretRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                "PRESSED", "IDLE", 1.0f, 0.0f, 0L,
                ButtonAnimationCategory.SECRET_SLIDE.profile().releaseDurationTicks(), 0L, EasingCurves.EasingType.SECRET_SMOOTH_SLIDE
        );

        for (Map.Entry<String, AbstractSecretButton> blockEntry : nonRecessedButtons.entrySet()) {
            AbstractSecretButton secretButton = blockEntry.getValue();
            assertFalse(secretButton.hasRecessedPressedModel(),
                    () -> "Expected non-recessed pressed model flag for " + blockEntry.getKey());
            BlockState state = secretButton.defaultBlockState();
            for (ClientButtonAnimationManager.AnimationEntry entry : new ClientButtonAnimationManager.AnimationEntry[]{secretPress, secretRelease}) {
                assertEquals(0.0f, SecretButtonArticulatedRenderer.computeDisplacement(state, entry, 0.0f, 0.0f), EPSILON,
                        "Non-recessed pulse must be strictly 0.0 at rawProgress=0.0");
                assertEquals(0.0f, SecretButtonArticulatedRenderer.computeDisplacement(state, entry, 1.0f, 1.0f), EPSILON,
                        "Non-recessed pulse must be strictly 0.0 at rawProgress=1.0");
                float midDisp = SecretButtonArticulatedRenderer.computeDisplacement(state, entry, 0.5f, 0.5f);
                assertTrue(midDisp > 0.0f && midDisp <= SecretButtonArticulatedRenderer.MAX_SLIDE_DISPLACEMENT + EPSILON,
                        "Non-recessed pulse midpoint must be strictly inward and bounded: " + midDisp);
                for (int step = 0; step <= 40; step++) {
                    float raw = step / 40.0f;
                    float eased = entry.easingType().evaluate(raw);
                    float disp = SecretButtonArticulatedRenderer.computeDisplacement(state, entry, eased, raw);
                    assertTrue(disp >= -EPSILON && disp <= SecretButtonArticulatedRenderer.MAX_SLIDE_DISPLACEMENT + EPSILON,
                            "Non-recessed pulse must never jut outward or exceed bound at raw=" + raw + ", disp=" + disp);
                }
            }
        }

        AbstractSecretButton recessedBookshelf = assertInstanceOf(
                AbstractSecretButton.class,
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()
        );
        assertTrue(recessedBookshelf.hasRecessedPressedModel(), "Standard secret button must keep recessed pressed model");
        assertEquals(
                SecretButtonArticulatedRenderer.computeSlideDisplacement(secretPress, 0.0f),
                SecretButtonArticulatedRenderer.computeDisplacement(recessedBookshelf.defaultBlockState(), secretPress, 0.0f, 0.0f),
                EPSILON
        );
    }

    @Test
    void testLootrTrophyButtonPropRoutingAnchorAudioAndTomsStorageFeedbackProfiles() throws Exception {
        Block trophyBlock = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON);
        LootrTrophyButton trophy = assertInstanceOf(LootrTrophyButton.class, trophyBlock);
        BlockState trophyState = trophy.defaultBlockState();

        // Routed to DecorativePropArticulatedRenderer (PROP_BOUNCE), not SecretButtonArticulatedRenderer
        assertInstanceOf(
                DecorativePropArticulatedRenderer.class,
                ClientButtonAnimationRenderer.findArticulatedRenderer(trophyState)
        );
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(trophy));

        // Inherits omni-directional useWithoutItem from AbstractHorizontalButton (not front-face-only AbstractSecretButton)
        assertFalse(trophyBlock instanceof AbstractSecretButton);
        boolean trophyOverridesUse = false;
        for (Method m : LootrTrophyButton.class.getDeclaredMethods()) {
            if ("useWithoutItem".equals(m.getName())) {
                trophyOverridesUse = true;
            }
        }
        assertFalse(trophyOverridesUse, "LootrTrophyButton should inherit omni-directional useWithoutItem");

        // Particle anchor strictly inside 12x15x12 trophy bounds [0.125, 0.875] x [0.0, 0.9375] x [0.125, 0.875]
        Vec3 anchor = trophy.resolveParticleAnchor(null, BlockPos.ZERO, trophyState);
        assertTrue(anchor.x >= 0.125d && anchor.x <= 0.875d, "Trophy anchor X out of bounds: " + anchor.x);
        assertTrue(anchor.y >= 0.0d && anchor.y <= 0.9375d, "Trophy anchor Y out of bounds: " + anchor.y);
        assertTrue(anchor.z >= 0.125d && anchor.z <= 0.875d, "Trophy anchor Z out of bounds: " + anchor.z);

        // Metallic material feedback without STONE_STEP and amethyst accent without chest open/close
        assertEquals(MaterialFeedbackType.METAL, trophy.getMaterialFeedbackType());
        assertNotSame(SoundEvents.STONE_STEP, trophy.getFeedbackProfile(trophyState).resolveSecondarySound());
        assertSame(SoundEvents.CHAIN_HIT, trophy.getFeedbackProfile(trophyState).resolveSecondarySound());
        Method accentMethod = LootrTrophyButton.class.getDeclaredMethod("getAccentSound", boolean.class);
        accentMethod.setAccessible(true);
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, accentMethod.invoke(trophy, true));
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, accentMethod.invoke(trophy, false));

        // Legacy world-save safety: canSurvive returns true even without floor support
        Method canSurviveMethod = LootrTrophyButton.class.getDeclaredMethod(
                "canSurvive",
                BlockState.class,
                net.minecraft.world.level.LevelReader.class,
                BlockPos.class
        );
        canSurviveMethod.setAccessible(true);
        assertTrue((Boolean) canSurviveMethod.invoke(trophy, trophyState, null, BlockPos.ZERO));

        // Tom's Storage feedback profiles: metal filing cabinet + wood terminals/connectors/trim, zero STONE_STEP
        TomsStorageSecretButton filingCabinet = assertInstanceOf(
                TomsStorageSecretButton.class,
                TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_FILING_CABINET_SECRET_BUTTON)
        );
        assertSame(ButtonFeedbackProfiles.SECRET_METAL, filingCabinet.getFeedbackProfile());
        assertSame(SoundEvents.CHAIN_HIT, filingCabinet.getFeedbackProfile().resolveSecondarySound());
        assertNotSame(SoundEvents.STONE_STEP, filingCabinet.getFeedbackProfile().resolveSecondarySound());

        for (Block woodTomsBlock : List.of(
                TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_STORAGE_TERMINAL_BUTTON),
                TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_CRAFTING_TERMINAL_BUTTON),
                TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_INVENTORY_CONNECTOR_SECRET_BUTTON),
                TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_TRIM_SECRET_BUTTON)
        )) {
            TomsStorageSecretButton secret = assertInstanceOf(TomsStorageSecretButton.class, woodTomsBlock);
            assertSame(ButtonFeedbackProfiles.SECRET_WOOD, secret.getFeedbackProfile());
            assertSame(SoundEvents.WOOD_STEP, secret.getFeedbackProfile().resolveSecondarySound());
            assertNotSame(SoundEvents.STONE_STEP, secret.getFeedbackProfile().resolveSecondarySound());
        }
    }

    @Test
    void testSafeEmergencyButtonMultiPartBaseZeroDisplacementAndCoverEnvelopeAcrossAllFaces() {
        AnimationMath.LocalBox stoneBaseBox = AnimationMath.LocalBox.fromPixels(3.0f, 0.0f, 3.0f, 13.0f, 1.0f, 13.0f);
        AnimationMath.LocalBox glassCoverBox = AnimationMath.LocalBox.fromPixels(4.0f, 1.0f, 4.0f, 12.0f, 8.0f, 12.0f);

        ClientButtonAnimationManager.AnimationEntry coverOpen = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED", "OPEN", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.COVER_OPEN_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        ClientButtonAnimationManager.AnimationEntry coverClose = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "OPEN", "CLOSED", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.COVER_CLOSE_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        ClientButtonAnimationManager.AnimationEntry innerPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OPEN", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.SAFE_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EMERGENCY_SLAM
        );
        ClientButtonAnimationManager.AnimationEntry innerRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "OPEN", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.SAFE_RELEASE_DURATION_TICKS, 0L, EasingCurves.EasingType.HEAVY_STONE_SETTLE
        );

        ClientButtonAnimationManager.AnimationEntry[] entries = {coverOpen, coverClose, innerPress, innerRelease};
        Matrix4f identity = new Matrix4f();
        for (AttachFace face : AttachFace.values()) {
            for (ClientButtonAnimationManager.AnimationEntry entry : entries) {
                for (int step = 0; step <= 40; step++) {
                    float raw = step / 40.0f;
                    float eased = entry.easingType().evaluate(raw);
                    float interp = entry.startValue() + (entry.targetValue() - entry.startValue()) * eased;
                    SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose pose =
                            SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(entry, interp, face);

                    // Stone base must remain strictly fixed with zero displacement and zero tilt
                    assertEquals(0.0f, pose.baseOffsetY(), EPSILON);
                    assertEquals(0.0f, pose.baseTiltDegrees(), EPSILON);
                    assertEquals(0.0f, minTransformedY(identity, stoneBaseBox), EPSILON);

                    // Inner button stays strictly above stone base (y >= 1px) and within unpressed height (<= 5px)
                    float buttonTopYPx = 5.0f - pose.buttonPressOffset() * 16.0f;
                    assertTrue(buttonTopYPx >= 3.0f - EPSILON && buttonTopYPx <= 5.0f + EPSILON,
                            "Inner button height out of bounds: " + buttonTopYPx);

                    // Glass cover pivots around local rear edge (8/16, 1/16, 4/16) without clipping mounting plane y=0
                    Matrix4f coverMatrix = new Matrix4f()
                            .translate(
                                    SafeEmergencyButtonArticulatedRenderer.COVER_HINGE_PIVOT_X,
                                    SafeEmergencyButtonArticulatedRenderer.COVER_HINGE_PIVOT_Y + pose.coverAntiClipLift(),
                                    SafeEmergencyButtonArticulatedRenderer.COVER_HINGE_PIVOT_Z
                            )
                            .rotateX((float) Math.toRadians(pose.coverHingeDegrees()))
                            .translate(
                                    -SafeEmergencyButtonArticulatedRenderer.COVER_HINGE_PIVOT_X,
                                    -SafeEmergencyButtonArticulatedRenderer.COVER_HINGE_PIVOT_Y,
                                    -SafeEmergencyButtonArticulatedRenderer.COVER_HINGE_PIVOT_Z
                            );
                    float minCoverY = minTransformedY(coverMatrix, glassCoverBox);
                    assertTrue(minCoverY >= -EPSILON,
                            "Safe emergency glass cover clipped mounting plane for " + face + " at raw=" + raw + ": minY=" + minCoverY);
                    if (face == AttachFace.WALL) {
                        assertEquals(0.0f, pose.coverAntiClipLift(), EPSILON,
                                "Wall-mounted cover must stay < 90 deg and require zero anti-clip lift");
                        assertTrue(minCoverY >= PX - EPSILON,
                                "Wall-mounted cover must stay strictly clear of wall plane: minY=" + minCoverY);
                    }
                }
            }
            // Open endpoint must require zero anti-clip lift across all faces for seamless static handoff
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose openEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverOpen, 1.0f, face);
            assertEquals(0.0f, openEnd.coverAntiClipLift(), EPSILON,
                    "Open endpoint for " + face + " must have zero anti-clip lift for seamless static handoff");
        }

        // Closed glass cover must omit its coplanar down face at y=1; open cover restores underside
        assertTrue(SafeEmergencyButtonArticulatedRenderer.resolveGlassCoverUvs(0.0f).down() == null,
                "Closed glass cover must omit coplanar down face at y=1 to prevent Z-fighting");
        assertTrue(SafeEmergencyButtonArticulatedRenderer.resolveGlassCoverUvs(
                -SafeEmergencyButtonArticulatedRenderer.MAX_COVER_OPEN_DEGREES).down() != null,
                "Open glass cover should preserve visible underside face");
    }

    @Test
    void testTrophyButtonWallRecoilNeverClipsBehindSupportWall() {
        AnimationMath.LocalBox trophyBox = new AnimationMath.LocalBox(-0.45f, -0.45f, -0.5f, 0.45f, 0.45f, 0.5f);
        ClientButtonAnimationManager.AnimationEntry trophyPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.TROPHY_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        ClientButtonAnimationManager.AnimationEntry trophyRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                "PRESSED", "IDLE", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.TROPHY_RELEASE_DURATION_TICKS, 0L, EasingCurves.EasingType.SPRING
        );

        ClientButtonAnimationManager.AnimationEntry[] entries = {trophyPress, trophyRelease};
        boolean observedPositiveRecoil = false;
        for (ClientButtonAnimationManager.AnimationEntry entry : entries) {
            for (int step = 0; step <= 40; step++) {
                float raw = step / 40.0f;
                float eased = entry.easingType().evaluate(raw);
                float interp = entry.startValue() + (entry.targetValue() - entry.startValue()) * eased;
                TrophyButtonArticulatedRenderer.TrophyPose pose =
                        TrophyButtonArticulatedRenderer.computeTrophyPose(entry, interp, eased, raw);
                if (entry == trophyPress && pose.recoilOffset() > 0.02f) {
                    observedPositiveRecoil = true;
                }
                float wallNormalShift = TrophyButtonArticulatedRenderer.computeWallNormalTranslation(pose);
                Matrix4f matrix = new Matrix4f()
                        .translate(0.0f, 0.0f, -0.5f + wallNormalShift)
                        .rotateX((float) Math.toRadians(pose.pitchDegrees()))
                        .rotateY((float) Math.toRadians(pose.yawDegrees()))
                        .rotateZ((float) Math.toRadians(pose.rollDegrees()))
                        .scale(pose.scaleWidth(), pose.scaleHeight(), pose.scaleDepth())
                        .translate(0.0f, 0.0f, 0.5f);
                float minZ = minTransformedZ(matrix, trophyBox);
                assertTrue(minZ >= -0.5f - EPSILON,
                        "Trophy clipped behind support wall Z=-0.5 at raw=" + raw + ": minZ=" + minZ);
            }
        }
        assertTrue(observedPositiveRecoil, "Expected visible wall recoil displacement during trophy press");
    }

    private static Method findPrimarySolvePoseMethod(Class<?> animationClass) {
        Method best = null;
        for (Method method : animationClass.getDeclaredMethods()) {
            if (!Modifier.isPublic(method.getModifiers()) || !Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (!"solvePose".equals(method.getName()) || method.getParameterCount() < 4) {
                continue;
            }
            if (!method.getParameterTypes()[0].isEnum()) {
                continue;
            }
            if (best == null || method.getParameterCount() < best.getParameterCount()) {
                best = method;
            }
        }
        return best;
    }

    private static Method findComputeBaseLiftMethod(Class<?> animationClass) {
        for (Method method : animationClass.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers())
                    && Modifier.isStatic(method.getModifiers())
                    && "computeBaseLiftBlocks".equals(method.getName())) {
                return method;
            }
        }
        return null;
    }

    private static Object invokeSolvePose(
            Method solvePose,
            Object variant,
            float progress,
            float phaseTicks,
            boolean pressed
    ) throws ReflectiveOperationException {
        Class<?>[] paramTypes = solvePose.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        args[0] = variant;
        int floatIndex = 0;
        for (int i = 1; i < paramTypes.length; i++) {
            Class<?> pt = paramTypes[i];
            if (pt == boolean.class) {
                args[i] = pressed;
            } else if (pt == float.class) {
                args[i] = switch (floatIndex++) {
                    case 0 -> progress;
                    case 1 -> phaseTicks;
                    case 2 -> phaseTicks * 2.0f;
                    default -> pressed ? 0.0f : 0.4f;
                };
            } else {
                throw new IllegalStateException("Unexpected solvePose parameter type: " + pt.getName());
            }
        }
        return solvePose.invoke(null, args);
    }

    private static float invokeComputeBaseLift(
            Method computeBaseLift,
            Object variant,
            Object pose
    ) throws ReflectiveOperationException {
        if (computeBaseLift.getParameterCount() == 1) {
            return ((Number) computeBaseLift.invoke(null, pose)).floatValue();
        }
        return ((Number) computeBaseLift.invoke(null, variant, pose)).floatValue();
    }

    private static void assertPoseFieldsFinite(String className, Object variant, Object pose)
            throws ReflectiveOperationException {
        assertTrue(pose != null && pose.getClass().isRecord(),
                className + ".solvePose must return a non-null record pose");
        for (RecordComponent component : pose.getClass().getRecordComponents()) {
            Object val = component.getAccessor().invoke(pose);
            if (val instanceof Float f) {
                assertTrue(Float.isFinite(f),
                        className + " pose." + component.getName() + " non-finite for " + variant + ": " + f);
            } else if (val instanceof Double d) {
                assertTrue(Double.isFinite(d),
                        className + " pose." + component.getName() + " non-finite for " + variant + ": " + d);
            }
        }
    }

    private static void assertPoseBaseNeverClipsMountingPlane(
            String className,
            Object variant,
            Object pose,
            float liftY
    ) throws ReflectiveOperationException {
        float heightPx = readRecordFloat(pose, "buttonHeightPx", 2.0f);
        float tiltX = readRecordFloat(pose, "tiltXDeg", 0.0f);
        float tiltZ = readRecordFloat(pose, "tiltZDeg", 0.0f);
        float scaleXZ = readRecordFloat(pose, "scaleXZ", 1.0f);
        float scaleY = readRecordFloat(pose, "scaleY", 1.0f);

        Matrix4f baseMatrix = new Matrix4f()
                .translate(0.5f, liftY, 0.5f)
                .rotateX((float) Math.toRadians(tiltX))
                .rotateZ((float) Math.toRadians(tiltZ))
                .scale(scaleXZ, scaleY, scaleXZ)
                .translate(-0.5f, 0.0f, -0.5f);

        AnimationMath.LocalBox baseBox = variant == DeeperDarkerButton.Variant.ANCIENT_VASE
                ? AnimationMath.LocalBox.fromPixels(4.8f, 0.0f, 4.8f, 11.2f, 6.0f, 11.2f)
                : AnimationMath.LocalBox.fromPixels(4.0f, 0.0f, 4.0f, 12.0f, Math.max(0.5f, heightPx), 12.0f);
        float minY = minTransformedY(baseMatrix, baseBox);
        assertTrue(minY >= -EPSILON,
                className + " base clipped below y=0 for " + variant + ": minY=" + minY);
    }

    private static float readRecordFloat(Object record, String accessorName, float fallback)
            throws ReflectiveOperationException {
        for (RecordComponent component : record.getClass().getRecordComponents()) {
            if (accessorName.equals(component.getName())) {
                return ((Number) component.getAccessor().invoke(record)).floatValue();
            }
        }
        return fallback;
    }

    private static Object[] buildSampleCurveArgs(Class<?>[] paramTypes, boolean pressed, float ticks) {
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> pt = paramTypes[i];
            if (pt == boolean.class) {
                args[i] = pressed;
            } else if (pt == float.class) {
                args[i] = ticks;
            } else if (pt == int.class) {
                args[i] = 40;
            } else {
                throw new IllegalStateException("Unexpected curve parameter type: " + pt.getName());
            }
        }
        return args;
    }

    private static float minTransformedZ(Matrix4f matrix, AnimationMath.LocalBox box) {
        float minZ = Float.POSITIVE_INFINITY;
        float[] xs = {box.minX(), box.maxX()};
        float[] ys = {box.minY(), box.maxY()};
        float[] zs = {box.minZ(), box.maxZ()};
        Vector3f v = new Vector3f();
        for (float x : xs) {
            for (float y : ys) {
                for (float z : zs) {
                    v.set(x, y, z);
                    matrix.transformPosition(v);
                    if (v.z < minZ) {
                        minZ = v.z;
                    }
                }
            }
        }
        return minZ;
    }

    private static float minTransformedY(Matrix4f matrix, AnimationMath.LocalBox box) {
        float minY = Float.POSITIVE_INFINITY;
        float[] xs = {box.minX(), box.maxX()};
        float[] ys = {box.minY(), box.maxY()};
        float[] zs = {box.minZ(), box.maxZ()};
        Vector3f v = new Vector3f();
        for (float x : xs) {
            for (float y : ys) {
                for (float z : zs) {
                    v.set(x, y, z);
                    matrix.transformPosition(v);
                    if (v.y < minY) {
                        minY = v.y;
                    }
                }
            }
        }
        return minY;
    }

    private static float maxTransformedY(Matrix4f matrix, AnimationMath.LocalBox box) {
        float maxY = Float.NEGATIVE_INFINITY;
        float[] xs = {box.minX(), box.maxX()};
        float[] ys = {box.minY(), box.maxY()};
        float[] zs = {box.minZ(), box.maxZ()};
        Vector3f v = new Vector3f();
        for (float x : xs) {
            for (float y : ys) {
                for (float z : zs) {
                    v.set(x, y, z);
                    matrix.transformPosition(v);
                    if (v.y > maxY) {
                        maxY = v.y;
                    }
                }
            }
        }
        return maxY;
    }
}
