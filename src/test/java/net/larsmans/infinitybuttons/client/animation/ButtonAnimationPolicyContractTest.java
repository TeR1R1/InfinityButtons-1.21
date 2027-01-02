package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.CopperButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.DiamondButton;
import net.larsmans.infinitybuttons.block.custom.button.EmeraldButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.button.StickyCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.button.WaxedCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exhaustive policy contract suite for the 6-category button animation architecture:
 * - Audits EVERY registered core and compat block so none silently fall through unclassified.
 * - Verifies pairwise physical parameter and curve differentiation across all 6 categories and
 *   all 7 specialized physical easing curves.
 * - Guards boundary finiteness and endpoint convergence for {@link SafeEmergencyButtonArticulatedRenderer}
 *   cover-hinge anti-clipping math and category-driven surface-anchored press transforms.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class ButtonAnimationPolicyContractTest {

    private static final float EPSILON = 1.0e-5f;
    private static final String OVERWORLD = "minecraft:overworld";

    private static final List<EasingCurves.EasingType> SEVEN_PHYSICAL_CURVES = List.of(
            EasingCurves.EasingType.WOOD_SPRING_REBOUND,
            EasingCurves.EasingType.HEAVY_STONE_PRESS,
            EasingCurves.EasingType.HEAVY_STONE_SETTLE,
            EasingCurves.EasingType.TWO_STAGE_DETENT,
            EasingCurves.EasingType.METAL_DETENT_RELEASE,
            EasingCurves.EasingType.EMERGENCY_SLAM,
            EasingCurves.EasingType.SECRET_SMOOTH_SLIDE
    );

    @Test
    void testAllRegisteredCoreAndCompatBlocksClassifyIntoExpectedSemanticCategory() {
        Map<String, Block> allBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(allBlocks.isEmpty(), "Expected registered blocks");

        Map<ButtonAnimationCategory, Integer> counts = new EnumMap<>(ButtonAnimationCategory.class);
        for (ButtonAnimationCategory cat : ButtonAnimationCategory.values()) {
            counts.put(cat, 0);
        }

        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, Block> entry : allBlocks.entrySet()) {
            String blockId = entry.getKey();
            Block block = entry.getValue();
            ButtonAnimationCategory actual = ButtonAnimationCategory.classify(block);
            assertNotNull(actual, () -> "Null category for " + blockId);

            ButtonAnimationCategory expected = resolveExpectedSemanticCategory(block);
            if (expected == null) {
                failures.add(blockId + " (" + block.getClass().getName()
                        + "): fell through without an explicit semantic category rule (classified as " + actual + ")");
            } else if (actual != expected) {
                failures.add(blockId + " (" + block.getClass().getSimpleName()
                        + "): expected " + expected + " but classified as " + actual);
            }
            counts.put(actual, counts.get(actual) + 1);
        }

        assertTrue(failures.isEmpty(),
                () -> "Button animation category classification failures:\n - " + String.join("\n - ", failures));
        for (ButtonAnimationCategory cat : ButtonAnimationCategory.values()) {
            assertTrue(counts.get(cat) > 0,
                    "Expected at least one registered block in category " + cat);
        }
    }

    @Test
    void testAllSixCategoriesAndSevenPhysicalEasingCurvesRemainDistinguishable() {
        ButtonAnimationCategory[] categories = ButtonAnimationCategory.values();
        assertEquals(6, categories.length);

        // 1. Validate profile <-> PressAnimationProfile fidelity and finite positive parameters
        for (ButtonAnimationCategory cat : categories) {
            ButtonAnimationProfile profile = cat.profile();
            assertEquals(cat, profile.category());
            assertTrue(profile.pressDurationTicks() >= 1 && profile.releaseDurationTicks() >= 1);
            assertTrue(Float.isFinite(profile.pressStartStretch()) && profile.pressStartStretch() > 0.0f);
            assertTrue(Float.isFinite(profile.releaseStartCompression()) && profile.releaseStartCompression() > 0.0f);
            assertTrue(Float.isFinite(profile.lateralSquash()) && profile.lateralSquash() > 0.0f);

            ClientButtonAnimationRenderer.PressAnimationProfile pressProfile = profile.toPressAnimationProfile();
            assertEquals(profile.pressStartStretch(), pressProfile.pressStartStretch(), EPSILON);
            assertEquals(profile.releaseStartCompression(), pressProfile.releaseStartCompression(), EPSILON);
            assertEquals(profile.lateralSquash(), pressProfile.lateralSquash(), EPSILON);

            // Endpoint convergence for every category's press and release evaluators
            assertEquals(0.0f, profile.evaluatePress(0.0f), EPSILON);
            assertEquals(1.0f, profile.evaluatePress(1.0f), EPSILON);
            assertEquals(0.0f, profile.evaluateRelease(0.0f), EPSILON);
            assertEquals(1.0f, profile.evaluateRelease(1.0f), EPSILON);
        }

        // 2. Pairwise differentiation across all 15 category pairs: must differ in curve shape or physical params
        for (int i = 0; i < categories.length; i++) {
            for (int j = i + 1; j < categories.length; j++) {
                ButtonAnimationProfile a = categories[i].profile();
                ButtonAnimationProfile b = categories[j].profile();
                float maxCurveDiff = 0.0f;
                for (int step = 1; step < 50; step++) {
                    float t = step / 50.0f;
                    maxCurveDiff = Math.max(maxCurveDiff, Math.abs(a.evaluatePress(t) - b.evaluatePress(t)));
                    maxCurveDiff = Math.max(maxCurveDiff, Math.abs(a.evaluateRelease(t) - b.evaluateRelease(t)));
                }
                boolean timingDiffers = a.pressDurationTicks() != b.pressDurationTicks()
                        || a.releaseDurationTicks() != b.releaseDurationTicks();
                boolean deformationDiffers = Math.abs(a.pressStartStretch() - b.pressStartStretch()) > 0.01f
                        || Math.abs(a.releaseStartCompression() - b.releaseStartCompression()) > 0.01f
                        || Math.abs(a.lateralSquash() - b.lateralSquash()) > 0.004f;
                assertTrue(maxCurveDiff > 0.04f || (timingDiffers && deformationDiffers),
                        "Categories " + a.category() + " and " + b.category()
                                + " collapsed into nearly identical animations (maxCurveDiff=" + maxCurveDiff + ")");
            }
        }

        // 3. All 7 specialized physical curves must be finite on extreme inputs, converge 0->1, and differ pairwise
        float[] edgeInputs = {-10.0f, -0.01f, 0.0f, 0.25f, 0.5f, 0.75f, 1.0f, 1.5f,
            Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY};
        for (EasingCurves.EasingType curve : SEVEN_PHYSICAL_CURVES) {
            assertEquals(0.0f, curve.evaluate(0.0f), EPSILON, curve + " must start at 0");
            assertEquals(1.0f, curve.evaluate(1.0f), EPSILON, curve + " must end at 1");
            for (float input : edgeInputs) {
                float out = curve.evaluate(input);
                assertTrue(Float.isFinite(out), curve + " produced non-finite value " + out + " for input " + input);
            }
            float maxDiffFromLinear = maxCurveDelta(curve, EasingCurves.EasingType.LINEAR);
            assertTrue(maxDiffFromLinear > 0.05f,
                    curve + " must remain distinguishable from LINEAR (delta=" + maxDiffFromLinear + ")");
        }

        for (int i = 0; i < SEVEN_PHYSICAL_CURVES.size(); i++) {
            for (int j = i + 1; j < SEVEN_PHYSICAL_CURVES.size(); j++) {
                EasingCurves.EasingType c1 = SEVEN_PHYSICAL_CURVES.get(i);
                EasingCurves.EasingType c2 = SEVEN_PHYSICAL_CURVES.get(j);
                float delta = maxCurveDelta(c1, c2);
                assertTrue(delta > 0.03f,
                        "Physical curves " + c1 + " and " + c2 + " are insufficiently distinct (delta=" + delta + ")");
            }
        }
    }

    @Test
    void testSafeEmergencyCoverMathAndCategoryAnimationBoundariesAreFiniteAndConvergent() {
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
        ClientButtonAnimationManager.AnimationEntry nonCoverPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OPEN", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.SAFE_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EMERGENCY_SLAM
        );

        // SafeEmergencyPose and computeCoverAntiClipLift boundaries across all AttachFaces
        assertEquals(
                SafeEmergencyButtonArticulatedRenderer.WALL_MAX_COVER_OPEN_DEGREES,
                SafeEmergencyButtonArticulatedRenderer.resolveMaxCoverOpenDegrees(AttachFace.WALL),
                EPSILON
        );
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(0.0f), EPSILON);
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(15.0f), EPSILON);
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(Float.NaN), EPSILON);
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(Float.POSITIVE_INFINITY), EPSILON);
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(
                0.0f,
                SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(
                        -SafeEmergencyButtonArticulatedRenderer.WALL_MAX_COVER_OPEN_DEGREES
                ),
                EPSILON
        );
        assertTrue(SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(-110.0f) > 0.0f,
                "Cover anti-clip lift must activate when hinged past 98.2 degrees");

        for (AttachFace face : AttachFace.values()) {
            float maxOpen = SafeEmergencyButtonArticulatedRenderer.resolveMaxCoverOpenDegrees(face);

            // Opening endpoints: closed (0) -> open (-maxOpen), base welded, zero anti-clip lift at endpoints
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose openStart =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverOpen, 0.0f, face);
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose openEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverOpen, 1.0f, face);
            assertEquals(0.0f, openStart.baseOffsetY(), EPSILON);
            assertEquals(0.0f, openStart.baseTiltDegrees(), EPSILON);
            assertEquals(0.0f, openStart.buttonPressOffset(), EPSILON);
            assertEquals(0.0f, openStart.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, openStart.coverAntiClipLift(), EPSILON);

            assertEquals(0.0f, openEnd.baseOffsetY(), EPSILON);
            assertEquals(0.0f, openEnd.baseTiltDegrees(), EPSILON);
            assertEquals(0.0f, openEnd.buttonPressOffset(), EPSILON);
            assertEquals(-maxOpen, openEnd.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, openEnd.coverAntiClipLift(), EPSILON);

            // Closing endpoints: open (-maxOpen) -> closed (0)
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose closeStart =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverClose, 1.0f, face);
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose closeEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverClose, 0.0f, face);
            assertEquals(-maxOpen, closeStart.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, closeStart.coverAntiClipLift(), EPSILON);
            assertEquals(0.0f, closeEnd.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, closeEnd.coverAntiClipLift(), EPSILON);
            assertEquals(0.0f, closeEnd.baseOffsetY(), EPSILON);
            assertEquals(0.0f, closeEnd.baseTiltDegrees(), EPSILON);

            // Non-cover press keeps cover open at -maxOpen and base welded while depressing inner button
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose pressStart =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(nonCoverPress, 0.0f, face);
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose pressEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(nonCoverPress, 1.0f, face);
            assertEquals(-maxOpen, pressStart.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, pressStart.coverAntiClipLift(), EPSILON);
            assertEquals(0.0f, pressStart.buttonPressOffset(), EPSILON);
            assertEquals(-maxOpen, pressEnd.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, pressEnd.coverAntiClipLift(), EPSILON);
            assertEquals(SafeEmergencyButtonArticulatedRenderer.MAX_BUTTON_PRESS_OFFSET,
                    pressEnd.buttonPressOffset(), EPSILON);
            assertEquals(0.0f, pressEnd.baseOffsetY(), EPSILON);
            assertEquals(0.0f, pressEnd.baseTiltDegrees(), EPSILON);

            for (int step = 0; step <= 40; step++) {
                float raw = step / 40.0f;
                for (ClientButtonAnimationManager.AnimationEntry entry : List.of(coverOpen, coverClose, nonCoverPress)) {
                    float eased = entry.easingType().evaluate(raw);
                    float interpolated = entry.startValue() + (entry.targetValue() - entry.startValue()) * eased;
                    SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose pose =
                            SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(entry, interpolated, face);
                    assertTrue(
                            Float.isFinite(pose.baseOffsetY())
                                    && Float.isFinite(pose.baseTiltDegrees())
                                    && Float.isFinite(pose.buttonPressOffset())
                                    && Float.isFinite(pose.coverHingeDegrees())
                                    && Float.isFinite(pose.coverAntiClipLift()),
                            "SafeEmergencyPose must stay finite for face=" + face + " at raw=" + raw
                    );
                    assertEquals(0.0f, pose.baseOffsetY(), EPSILON, "Base offset must remain zero");
                    assertEquals(0.0f, pose.baseTiltDegrees(), EPSILON, "Base tilt must remain zero");
                    assertTrue(pose.coverAntiClipLift() >= 0.0f,
                            "Cover anti-clip lift must never be negative, got " + pose.coverAntiClipLift());
                    if (face == AttachFace.WALL) {
                        assertEquals(0.0f, pose.coverAntiClipLift(), EPSILON,
                                "Wall cover must stay within zero-lift range at raw=" + raw);
                    }
                }
            }
        }

        // Category surface-anchored transforms must stay finite, bounded, and converge to (1, 1, 1)
        for (ButtonAnimationCategory category : ButtonAnimationCategory.values()) {
            ButtonAnimationProfile profile = category.profile();
            ClientButtonAnimationRenderer.PressAnimationProfile pressProfile = profile.toPressAnimationProfile();
            ClientButtonAnimationManager.AnimationEntry press = new ClientButtonAnimationManager.AnimationEntry(
                    OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                    "UNPRESSED", "PRESSED", 0.0f, 1.0f, 0L, profile.pressDurationTicks(), 0L, profile.pressEasing()
            );
            ClientButtonAnimationManager.AnimationEntry release = new ClientButtonAnimationManager.AnimationEntry(
                    OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                    "PRESSED", "UNPRESSED", 1.0f, 0.0f, 0L, profile.releaseDurationTicks(), 0L, profile.releaseEasing()
            );
            for (Direction dir : Direction.values()) {
                for (ClientButtonAnimationManager.AnimationEntry entry : List.of(press, release)) {
                    for (int step = 0; step <= 20; step++) {
                        float raw = step / 20.0f;
                        float eased = entry.easingType().evaluate(raw);
                        ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform t =
                                ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                        dir, pressProfile, entry, eased, raw
                                );
                        assertTrue(Float.isFinite(t.scaleX()) && Float.isFinite(t.scaleY()) && Float.isFinite(t.scaleZ()));
                        assertTrue(t.scaleX() >= ClientButtonAnimationRenderer.MIN_SURFACE_AXIS_SCALE - EPSILON
                                && t.scaleX() <= ClientButtonAnimationRenderer.MAX_SURFACE_AXIS_SCALE + EPSILON);
                        assertTrue(t.scaleY() >= ClientButtonAnimationRenderer.MIN_SURFACE_AXIS_SCALE - EPSILON
                                && t.scaleY() <= ClientButtonAnimationRenderer.MAX_SURFACE_AXIS_SCALE + EPSILON);
                        assertTrue(t.scaleZ() >= ClientButtonAnimationRenderer.MIN_SURFACE_AXIS_SCALE - EPSILON
                                && t.scaleZ() <= ClientButtonAnimationRenderer.MAX_SURFACE_AXIS_SCALE + EPSILON);
                    }
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform end =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    dir, pressProfile, entry, 1.0f, 1.0f
                            );
                    assertEquals(1.0f, end.scaleX(), EPSILON);
                    assertEquals(1.0f, end.scaleY(), EPSILON);
                    assertEquals(1.0f, end.scaleZ(), EPSILON);
                }
            }
        }
    }

    private static ButtonAnimationCategory resolveExpectedSemanticCategory(Block block) {
        if (block instanceof EntityBlock
                || block instanceof TorchButton
                || block instanceof RedstoneTorchButton
                || block instanceof LanternButton
                || block instanceof TrophyButton
                || block instanceof DecorativePropButton) {
            return ButtonAnimationCategory.ARTICULATED_MECHANISM;
        }
        //? if neoforge {
        if (block instanceof CarminiteReactorButton || block instanceof TwilightJarButton) {
            return ButtonAnimationCategory.ARTICULATED_MECHANISM;
        }
        //?}
        if (block instanceof SafeEmergencyButton || block instanceof EmergencyButton) {
            return ButtonAnimationCategory.EMERGENCY_SAFETY;
        }
        if (block instanceof AbstractSecretButton || block instanceof FallingButton) {
            return ButtonAnimationCategory.SECRET_SLIDE;
        }
        if (block instanceof WoodenButton) {
            return ButtonAnimationCategory.WOODEN;
        }
        if (block instanceof CopperButton
                || block instanceof WaxedCopperButton
                || block instanceof StickyCopperButton
                || block instanceof ArrowButton
                || block instanceof ConsoleButton
                || block instanceof LetterButton
                || block instanceof DoorbellButton
                || block instanceof LampButton) {
            return ButtonAnimationCategory.METAL_PRECISION;
        }
        if (block instanceof StoneButton
                || block instanceof PrismarineButton
                || block instanceof EmeraldButton
                || block instanceof DiamondButton) {
            return ButtonAnimationCategory.STONE_MINERAL;
        }
        return null;
    }

    private static float maxCurveDelta(EasingCurves.EasingType a, EasingCurves.EasingType b) {
        float maxDelta = 0.0f;
        for (int i = 1; i < 100; i++) {
            float t = i / 100.0f;
            maxDelta = Math.max(maxDelta, Math.abs(a.evaluate(t) - b.evaluate(t)));
        }
        return maxDelta;
    }
}
