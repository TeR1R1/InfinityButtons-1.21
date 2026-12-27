package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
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
import net.larsmans.infinitybuttons.block.custom.consolebutton.LargeConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.SmallConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedOvenSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pure-JVM contract tests for the 6-category differentiated button animation architecture:
 * verifies category classification across all core and compat button families, distinct physical
 * curve signatures (wooden spring overshoot, monotonic heavy stone without overshoot, metal
 * two-stage mechanical detent, emergency slam + heavy return, high-damped secret slide), and
 * strict anti-clipping bounds across all sampled frames and mounting orientations.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class ButtonAnimationDifferentiationTest {

    private static final float EPSILON = 1.0e-5f;
    private static final String OVERWORLD = "minecraft:overworld";

    @Test
    void testAllSixCategoriesMapRepresentativeCoreAndCompatButtonsAccurately() {
        assertEquals(6, ButtonAnimationCategory.values().length);

        // 1. WOODEN
        assertEquals(ButtonAnimationCategory.WOODEN, ButtonAnimationCategory.classifyType(WoodenButton.class));
        assertEquals(ButtonAnimationCategory.WOODEN, ButtonAnimationCategory.classify(InfinityButtonsBlocks.OAK_LARGE_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.WOODEN, ButtonAnimationCategory.classify(InfinityButtonsBlocks.BAMBOO_LARGE_BUTTON.get()));

        // 2. STONE_MINERAL
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classifyType(StoneButton.class));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classifyType(PrismarineButton.class));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classifyType(EmeraldButton.class));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classifyType(DiamondButton.class));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classify(InfinityButtonsBlocks.STONE_LARGE_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classify(InfinityButtonsBlocks.DEEPSLATE_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classify(InfinityButtonsBlocks.DIAMOND_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.STONE_MINERAL, ButtonAnimationCategory.classify(InfinityButtonsBlocks.EMERALD_BUTTON.get()));

        // 3. METAL_PRECISION
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(CopperButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(WaxedCopperButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(StickyCopperButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(ArrowButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(ConsoleButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(SmallConsoleButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(LargeConsoleButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(LetterButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(DoorbellButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(Doorbell.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classifyType(LampButton.class));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classify(InfinityButtonsBlocks.COPPER_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classify(InfinityButtonsBlocks.IRON_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classify(InfinityButtonsBlocks.CONSOLE_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classify(InfinityButtonsBlocks.DOORBELL_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.METAL_PRECISION, ButtonAnimationCategory.classify(InfinityButtonsBlocks.LAMP_BUTTON.get()));

        // 4. EMERGENCY_SAFETY
        assertEquals(ButtonAnimationCategory.EMERGENCY_SAFETY, ButtonAnimationCategory.classifyType(EmergencyButton.class));
        assertEquals(ButtonAnimationCategory.EMERGENCY_SAFETY, ButtonAnimationCategory.classifyType(SafeEmergencyButton.class));
        assertEquals(ButtonAnimationCategory.EMERGENCY_SAFETY, ButtonAnimationCategory.classify(InfinityButtonsBlocks.FANCY_EMERGENCY_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.EMERGENCY_SAFETY, ButtonAnimationCategory.classify(InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get()));

        // 5. SECRET_SLIDE
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classifyType(BookshelfSecretButton.class));
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classifyType(PlankSecretButton.class));
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classifyType(FallingButton.class));
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classifyType(HandcraftedOvenSecretButton.class));
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(InfinityButtonsBlocks.SAND_BUTTON.get()));
        assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(InfinityButtonsBlocks.GRAVEL_BUTTON.get()));

        // 6. ARTICULATED_MECHANISM (core + compat BER/articulated mechanisms)
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(TorchButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(WallTorchButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(RedstoneTorchButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(RedstoneWallTorchButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(LanternButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(TrophyButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(HandcraftedTrophyButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(DecorativePropButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(HandcraftedPropButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(FarmersDelightKitchenButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(HourglassButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(FaucetButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(CrankButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(ServiceBellButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(ExposureOpticalButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(WaystonesRunicButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(AetherCelestialButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(BopFantasyButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(DeeperDarkerButton.class));
        //? if neoforge {
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(CarminiteReactorButton.class));
        assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classifyType(TwilightJarButton.class));
        //?}
    }

    @Test
    void testAllRegisteredCoreBlocksCoverAllSixCategoriesWithDistinctProfiles() {
        EnumSet<ButtonAnimationCategory> covered = EnumSet.noneOf(ButtonAnimationCategory.class);
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            ButtonAnimationCategory category = ButtonAnimationCategory.classify(entry.get());
            assertNotNull(category, () -> "Category must not be null for " + entry.getId());
            covered.add(category);
        }
        assertEquals(EnumSet.allOf(ButtonAnimationCategory.class), covered,
                "All 6 animation categories must be represented by registered core blocks");

        // Every category must have a unique (pressEasing, releaseEasing, pressDuration, releaseDuration) signature
        Set<String> signatures = new HashSet<>();
        for (ButtonAnimationCategory category : ButtonAnimationCategory.values()) {
            ButtonAnimationProfile profile = category.profile();
            String signature = profile.pressEasing() + "|" + profile.releaseEasing()
                    + "|" + profile.pressDurationTicks() + "|" + profile.releaseDurationTicks();
            assertTrue(signatures.add(signature),
                    "Duplicate curve/timing profile signature detected for " + category + ": " + signature);
        }
    }

    @Test
    void testWoodenReleaseHasSpringOvershootWhileStoneIsStrictlyMonotonicWithoutOvershoot() {
        ButtonAnimationProfile wood = ButtonAnimationCategory.WOODEN.profile();
        ButtonAnimationProfile stone = ButtonAnimationCategory.STONE_MINERAL.profile();

        assertTrue(wood.allowReleaseOvershoot());
        assertFalse(stone.allowReleaseOvershoot());
        assertTrue(wood.pressDurationTicks() < stone.pressDurationTicks(),
                "Wooden buttons should press faster than heavy stone buttons");
        assertTrue(wood.releaseDurationTicks() < stone.releaseDurationTicks(),
                "Wooden buttons should rebound faster than heavy stone buttons");

        // Wooden release: exhibits clear but restrained spring overshoot above 1.0
        float woodReleasePeak = Float.NEGATIVE_INFINITY;
        for (int i = 0; i <= 100; i++) {
            float value = wood.evaluateRelease(i / 100.0f);
            if (value > woodReleasePeak) {
                woodReleasePeak = value;
            }
        }
        assertTrue(woodReleasePeak > 1.04f && woodReleasePeak < 1.18f,
                "Wooden release must exhibit restrained spring overshoot in (1.04, 1.18), got " + woodReleasePeak);

        // Stone press & release: strictly monotonic in [0, 1] with zero overshoot, and heavier initial inertia
        assertStrictlyMonotonicZeroOvershoot(stone.pressEasing(), "STONE_MINERAL press");
        assertStrictlyMonotonicZeroOvershoot(stone.releaseEasing(), "STONE_MINERAL release");
        assertTrue(stone.evaluatePress(0.20f) < wood.evaluatePress(0.20f) - 0.25f,
                "Stone press must have noticeable initial inertial resistance compared to wood");
    }

    @Test
    void testMetalPrecisionExhibitsTwoStageDetentSlopeSignatureWithoutBounce() {
        ButtonAnimationProfile metal = ButtonAnimationCategory.METAL_PRECISION.profile();
        assertFalse(metal.allowReleaseOvershoot());

        assertStrictlyMonotonicZeroOvershoot(metal.pressEasing(), "METAL_PRECISION press");
        assertStrictlyMonotonicZeroOvershoot(metal.releaseEasing(), "METAL_PRECISION release");

        // Verify two-stage detent slope profile on press: fast stage 1, sharp drop at detent plateau, fast stage 2
        float dt = 0.02f;
        float slopeStage1 = (metal.evaluatePress(0.12f + dt) - metal.evaluatePress(0.12f)) / dt;
        float slopeDetent = (metal.evaluatePress(0.46f + dt) - metal.evaluatePress(0.46f)) / dt;
        float slopeStage2 = (metal.evaluatePress(0.62f + dt) - metal.evaluatePress(0.62f)) / dt;

        assertTrue(slopeStage1 > slopeDetent * 3.0f,
                "Metal press stage 1 slope (" + slopeStage1 + ") must exceed detent plateau slope (" + slopeDetent + ")");
        assertTrue(slopeStage2 > slopeDetent * 3.0f,
                "Metal press stage 2 snap slope (" + slopeStage2 + ") must exceed detent plateau slope (" + slopeDetent + ")");

        // Verify two-stage detent breakaway signature on release as well
        float relSlopeStage1 = (metal.evaluateRelease(0.08f + dt) - metal.evaluateRelease(0.08f)) / dt;
        float relSlopeDetent = (metal.evaluateRelease(0.36f + dt) - metal.evaluateRelease(0.36f)) / dt;
        float relSlopeStage2 = (metal.evaluateRelease(0.50f + dt) - metal.evaluateRelease(0.50f)) / dt;

        assertTrue(relSlopeStage1 > relSlopeDetent * 3.0f,
                "Metal release stage 1 slope (" + relSlopeStage1 + ") must exceed detent slope (" + relSlopeDetent + ")");
        assertTrue(relSlopeStage2 > relSlopeDetent * 3.0f,
                "Metal release stage 2 snap slope (" + relSlopeStage2 + ") must exceed detent slope (" + relSlopeDetent + ")");
    }

    @Test
    void testEmergencySlamAndSecretSmoothSlideCurveCharacteristics() {
        ButtonAnimationProfile emergency = ButtonAnimationCategory.EMERGENCY_SAFETY.profile();
        assertStrictlyMonotonicZeroOvershoot(emergency.pressEasing(), "EMERGENCY_SAFETY press");
        assertStrictlyMonotonicZeroOvershoot(emergency.releaseEasing(), "EMERGENCY_SAFETY release");
        assertTrue(emergency.evaluatePress(0.25f) > 0.65f,
                "Emergency press must slam down rapidly in the first quarter, got " + emergency.evaluatePress(0.25f));
        assertTrue(emergency.releaseDurationTicks() >= 10,
                "Emergency release should be heavy and deliberate");

        ButtonAnimationProfile secret = ButtonAnimationCategory.SECRET_SLIDE.profile();
        assertFalse(secret.allowReleaseOvershoot());
        assertStrictlyMonotonicZeroOvershoot(secret.pressEasing(), "SECRET_SLIDE press");
        assertStrictlyMonotonicZeroOvershoot(secret.releaseEasing(), "SECRET_SLIDE release");
        // Smooth S-curve starts gently (no abrupt jump) and settles gently at end
        assertTrue(secret.evaluatePress(0.10f) < 0.05f,
                "Secret slide should begin gently without abrupt pop, got " + secret.evaluatePress(0.10f));
        assertEquals(0.5f, secret.evaluatePress(0.5f), EPSILON);
    }

    @Test
    void testAllSixCategoriesSatisfyStrictAntiClippingAcrossAllMountingFaces() {
        for (ButtonAnimationCategory category : ButtonAnimationCategory.values()) {
            ButtonAnimationProfile profile = category.profile();
            ClientButtonAnimationRenderer.PressAnimationProfile pressProfile = profile.toPressAnimationProfile();

            ClientButtonAnimationManager.AnimationEntry pressEntry = new ClientButtonAnimationManager.AnimationEntry(
                    OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                    "UNPRESSED", "PRESSED", 0.0f, 1.0f, 0L,
                    profile.pressDurationTicks(), 0L, profile.pressEasing()
            );
            ClientButtonAnimationManager.AnimationEntry releaseEntry = new ClientButtonAnimationManager.AnimationEntry(
                    OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                    "PRESSED", "UNPRESSED", 1.0f, 0.0f, 0L,
                    profile.releaseDurationTicks(), 0L, profile.releaseEasing()
            );

            for (Direction pressDir : Direction.values()) {
                for (ClientButtonAnimationManager.AnimationEntry entry : new ClientButtonAnimationManager.AnimationEntry[]{pressEntry, releaseEntry}) {
                    for (int step = 0; step <= 50; step++) {
                        float raw = step / 50.0f;
                        float eased = entry.easingType().evaluate(raw);
                        ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform transform =
                                ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                        pressDir, pressProfile, entry, eased, raw
                                );

                        assertTrue(transform.scaleX() > 0.0f && transform.scaleY() > 0.0f && transform.scaleZ() > 0.0f,
                                "All scales must remain strictly positive for " + category);

                        // Verify mounting-face vertices stay locked and interior vertices never penetrate support face
                        if (pressDir == Direction.DOWN) {
                            // FLOOR: y in [0, 3/16] must remain >= 0
                            assertEquals(0.0f, transform.transformY(0.0f), EPSILON);
                            assertTrue(transform.transformY(3.0f / 16.0f) >= -EPSILON,
                                    "Floor button clipped below y=0 for " + category + " at raw=" + raw);
                        } else if (pressDir == Direction.UP) {
                            // CEILING: y in [13/16, 1] must remain <= 1
                            assertEquals(1.0f, transform.transformY(1.0f), EPSILON);
                            assertTrue(transform.transformY(13.0f / 16.0f) <= 1.0f + EPSILON,
                                    "Ceiling button penetrated above y=1 for " + category + " at raw=" + raw);
                        } else if (pressDir == Direction.NORTH) {
                            assertEquals(0.0f, transform.transformZ(0.0f), EPSILON);
                            assertTrue(transform.transformZ(3.0f / 16.0f) >= -EPSILON);
                        } else if (pressDir == Direction.SOUTH) {
                            assertEquals(1.0f, transform.transformZ(1.0f), EPSILON);
                            assertTrue(transform.transformZ(13.0f / 16.0f) <= 1.0f + EPSILON);
                        } else if (pressDir == Direction.WEST) {
                            assertEquals(0.0f, transform.transformX(0.0f), EPSILON);
                            assertTrue(transform.transformX(3.0f / 16.0f) >= -EPSILON);
                        } else if (pressDir == Direction.EAST) {
                            assertEquals(1.0f, transform.transformX(1.0f), EPSILON);
                            assertTrue(transform.transformX(13.0f / 16.0f) <= 1.0f + EPSILON);
                        }
                    }
                }
            }
        }
    }

    private static void assertStrictlyMonotonicZeroOvershoot(EasingCurves.EasingType easing, String label) {
        assertEquals(0.0f, easing.evaluate(0.0f), EPSILON, label + " must start at 0");
        assertEquals(1.0f, easing.evaluate(1.0f), EPSILON, label + " must end at 1");
        float prev = -1.0f;
        for (int i = 0; i <= 100; i++) {
            float t = i / 100.0f;
            float value = easing.evaluate(t);
            assertTrue(value >= prev - EPSILON,
                    label + " must be monotonically non-decreasing at t=" + t + " (prev=" + prev + ", curr=" + value + ")");
            assertTrue(value >= -EPSILON && value <= 1.0f + EPSILON,
                    label + " must have zero overshoot in [0, 1] at t=" + t + ", got " + value);
            prev = value;
        }
    }
}
