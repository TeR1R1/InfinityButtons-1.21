package net.larsmans.infinitybuttons.client.render;

import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.CompiledClass;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButtonAnimation;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialAnimation;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimation;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneAnimation;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerAnimation;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightAnimation;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeAnimation;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalAnimation;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicAnimation;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompatRendererAnimationPolicyTest {

    private static final float EPSILON = 1.0e-5f;

    private static final Set<String> ALL_COMPAT_RENDERERS = Set.of(
            "net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureMechanismBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.bumblezone.client.BumblezoneBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.bwg.client.BwgArcaneBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.regionsunexplored.client.RegionsUnexploredBiomeBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer"
    );

    private static final Set<String> IDLE_CULLED_COMPAT_RENDERERS = Set.of(
            "net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.bumblezone.client.BumblezoneBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.bwg.client.BwgArcaneBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.regionsunexplored.client.RegionsUnexploredBiomeBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer",
            "net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer"
    );

    @Test
    void testIdleAnimationDistanceCullingBoundaries() {
        assertEquals(32.0 * 32.0, AbstractCompatBlockEntityRenderer.IDLE_ANIMATION_CULL_DIST_SQ, 1.0e-9);

        BlockPos origin = BlockPos.ZERO;
        Vec3 exactBoundary = new Vec3(32.5, 0.5, 0.5);
        Vec3 justOutside = new Vec3(32.501, 0.5, 0.5);
        Vec3 nearCenter = new Vec3(0.5, 0.5, 0.5);

        assertTrue(AbstractCompatBlockEntityRenderer.isWithinIdleAnimationRange(origin, null));
        assertTrue(AbstractCompatBlockEntityRenderer.isWithinIdleAnimationRange(null, justOutside));
        assertTrue(AbstractCompatBlockEntityRenderer.isWithinIdleAnimationRange(origin, nearCenter));
        assertTrue(AbstractCompatBlockEntityRenderer.isWithinIdleAnimationRange(origin, exactBoundary));
        assertFalse(AbstractCompatBlockEntityRenderer.isWithinIdleAnimationRange(origin, justOutside));

        // Idle & beyond 32 blocks -> culled
        assertFalse(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.0f, 0.0f));
        assertFalse(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.001f, 0.001f));
        assertFalse(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(
                origin, justOutside, false, Float.NaN, Float.NaN));

        // Active or within 32 blocks or null camera -> animated
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, true, 0.0f, 0.0f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.002f, 0.0f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.0f, 0.002f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, exactBoundary, false, 0.0f, 0.0f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, null, false, 0.0f, 0.0f));
    }

    @Test
    void testEternalStarlightStaticAndRestPosesAreFiniteAndStill() {
        for (EternalStarlightButton.Variant variant : EternalStarlightButton.Variant.values()) {
            EternalStarlightAnimation.EternalStarlightPose rest =
                    EternalStarlightAnimation.EternalStarlightPose.restFor(variant);
            EternalStarlightAnimation.EternalStarlightPose staticUnpressed =
                    EternalStarlightAnimation.EternalStarlightPose.staticFor(variant, false);
            EternalStarlightAnimation.EternalStarlightPose staticPressed =
                    EternalStarlightAnimation.EternalStarlightPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static Eternal Starlight pose should depress height for " + variant);
            for (EternalStarlightAnimation.EternalStarlightPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.glowAlpha(), pose.accentLiftPx(), pose.accentSpinDeg());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
                assertEquals(0.0f, pose.accentSpinDeg(), EPSILON);
            }
        }
    }

    @Test
    void testBumblezoneStaticAndRestPosesAreFiniteAndStill() {
        for (BumblezoneAnimatedButton.Variant variant : BumblezoneAnimatedButton.Variant.values()) {
            BumblezoneAnimation.BumblezonePose rest =
                    BumblezoneAnimation.BumblezonePose.restFor(variant);
            BumblezoneAnimation.BumblezonePose staticUnpressed =
                    BumblezoneAnimation.BumblezonePose.staticFor(variant, false);
            BumblezoneAnimation.BumblezonePose staticPressed =
                    BumblezoneAnimation.BumblezonePose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertEquals(0.0f, staticUnpressed.tiltXDeg());
            assertEquals(0.0f, staticUnpressed.tiltZDeg());
            assertEquals(0.0f, staticPressed.tiltXDeg());
            assertEquals(0.0f, staticPressed.tiltZDeg());
            assertEquals(1.0f, staticUnpressed.scaleXZ());
            assertEquals(1.0f, staticUnpressed.scaleY());
            assertEquals(1.0f, staticPressed.scaleXZ());
            assertEquals(1.0f, staticPressed.scaleY());
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static pose should sit lower than unpressed static pose for " + variant);
            assertTrue(staticPressed.glowAlpha() > staticUnpressed.glowAlpha(),
                    "Pressed static pose should glow brighter than unpressed static pose for " + variant);
        }
    }

    @Test
    void testBwgArcaneStaticAndRestPosesAreFiniteAndStill() {
        for (BwgArcaneButton.Variant variant : BwgArcaneButton.Variant.values()) {
            BwgArcaneAnimation.BwgArcanePose rest =
                    BwgArcaneAnimation.BwgArcanePose.restFor(variant);
            BwgArcaneAnimation.BwgArcanePose staticUnpressed =
                    BwgArcaneAnimation.BwgArcanePose.staticFor(variant, false);
            BwgArcaneAnimation.BwgArcanePose staticPressed =
                    BwgArcaneAnimation.BwgArcanePose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertEquals(0.0f, staticUnpressed.tiltXDeg());
            assertEquals(0.0f, staticUnpressed.tiltZDeg());
            assertEquals(0.0f, staticPressed.tiltXDeg());
            assertEquals(0.0f, staticPressed.tiltZDeg());
            assertEquals(1.0f, staticUnpressed.scaleXZ());
            assertEquals(1.0f, staticUnpressed.scaleY());
            assertEquals(1.0f, staticPressed.scaleXZ());
            assertEquals(1.0f, staticPressed.scaleY());
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static pose should sit lower than unpressed static pose for " + variant);
            assertTrue(staticPressed.glowAlpha() > staticUnpressed.glowAlpha(),
                    "Pressed static pose should glow brighter than unpressed static pose for " + variant);
        }
    }

    @Test
    void testRegionsUnexploredStaticAndRestPosesAreFiniteAndStill() {
        for (RegionsUnexploredBiomeButton.Variant variant : RegionsUnexploredBiomeButton.Variant.values()) {
            RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose rest =
                    RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose.restFor(variant);
            RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose staticUnpressed =
                    RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose.staticFor(variant, false);
            RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose staticPressed =
                    RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static Regions Unexplored pose should depress height for " + variant);
            for (RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.glowAlpha(), pose.accentLiftPx());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
            }
        }
    }

    @Test
    void testAdAstraStaticAndRestPosesAreFiniteAndStill() {
        for (AdAstraButton.Variant variant : AdAstraButton.Variant.values()) {
            AdAstraButtonAnimation.AdAstraButtonPose rest =
                    AdAstraButtonAnimation.AdAstraButtonPose.restFor(variant);
            AdAstraButtonAnimation.AdAstraButtonPose staticUnpressed =
                    AdAstraButtonAnimation.AdAstraButtonPose.staticFor(variant, false);
            AdAstraButtonAnimation.AdAstraButtonPose staticPressed =
                    AdAstraButtonAnimation.AdAstraButtonPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static Ad Astra pose should depress height for " + variant);
            for (AdAstraButtonAnimation.AdAstraButtonPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.indicatorAlpha(), pose.accentLiftPx());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
            }
        }
    }

    @Test
    void testAetherStaticAndRestPosesAreFiniteAndStill() {
        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            AetherCelestialAnimation.AetherCelestialPose rest =
                    AetherCelestialAnimation.AetherCelestialPose.restFor(variant);
            AetherCelestialAnimation.AetherCelestialPose staticUnpressed =
                    AetherCelestialAnimation.AetherCelestialPose.staticFor(variant, false);
            AetherCelestialAnimation.AetherCelestialPose staticPressed =
                    AetherCelestialAnimation.AetherCelestialPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            for (AetherCelestialAnimation.AetherCelestialPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.glowAlpha(), pose.accentLiftPx(), pose.accentSpinDeg(), pose.lidAngleDeg());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
                assertEquals(0.0f, pose.accentSpinDeg(), EPSILON);
            }
        }
    }

    @Test
    void testBopStaticAndRestPosesAreFiniteAndStill() {
        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            BopFantasyAnimation.FantasyButtonPose rest = BopFantasyAnimation.FantasyButtonPose.restFor(variant);
            BopFantasyAnimation.FantasyButtonPose staticUnpressed =
                    BopFantasyAnimation.FantasyButtonPose.staticFor(variant, false);
            BopFantasyAnimation.FantasyButtonPose staticPressed =
                    BopFantasyAnimation.FantasyButtonPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static BoP pose should depress height for " + variant);
            for (BopFantasyAnimation.FantasyButtonPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.glowAlpha(), pose.glowScale(), pose.accentLiftPx(), pose.accentSpinDeg());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
                assertEquals(1.0f, pose.glowScale(), EPSILON);
                assertEquals(0.0f, pose.accentSpinDeg(), EPSILON);
            }
        }
    }

    @Test
    void testWaystonesStaticAndRestPosesAreFiniteAndStill() {
        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            WaystonesRunicAnimation.RunicButtonPose rest = WaystonesRunicAnimation.RunicButtonPose.restFor(variant);
            WaystonesRunicAnimation.RunicButtonPose staticUnpressed =
                    WaystonesRunicAnimation.RunicButtonPose.staticFor(variant, false);
            WaystonesRunicAnimation.RunicButtonPose staticPressed =
                    WaystonesRunicAnimation.RunicButtonPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static Waystones pose should depress height for " + variant);
            for (WaystonesRunicAnimation.RunicButtonPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.glowAlpha(), pose.glowScale(), pose.accentLiftPx(), pose.accentSpinDeg());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
                assertEquals(1.0f, pose.glowScale(), EPSILON);
            }
            if (variant == WaystonesRunicButton.Variant.WARP_PLATE_LOCK) {
                assertEquals(0.0f, staticUnpressed.accentSpinDeg(), EPSILON);
                assertEquals(90.0f, staticPressed.accentSpinDeg(), EPSILON);
            } else {
                assertEquals(0.0f, staticUnpressed.accentSpinDeg(), EPSILON);
                assertEquals(0.0f, staticPressed.accentSpinDeg(), EPSILON);
            }
        }
    }

    @Test
    void testDeeperDarkerStaticAndRestPosesAreFiniteAndStill() {
        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            DeeperDarkerAnimation.DeeperDarkerPose rest = DeeperDarkerAnimation.DeeperDarkerPose.restFor(variant);
            DeeperDarkerAnimation.DeeperDarkerPose staticUnpressed =
                    DeeperDarkerAnimation.DeeperDarkerPose.staticFor(variant, false);
            DeeperDarkerAnimation.DeeperDarkerPose staticPressed =
                    DeeperDarkerAnimation.DeeperDarkerPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.buttonHeightPx() < staticUnpressed.buttonHeightPx(),
                    "Pressed static DeeperDarker pose should depress height for " + variant);
            for (DeeperDarkerAnimation.DeeperDarkerPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.buttonHeightPx(), pose.scaleXZ(), pose.scaleY(), pose.tiltXDeg(), pose.tiltZDeg(),
                        pose.glowAlpha(), pose.glowScale(), pose.accentLiftPx(), pose.accentSpinDeg());
                assertEquals(1.0f, pose.scaleXZ(), EPSILON);
                assertEquals(1.0f, pose.scaleY(), EPSILON);
                assertEquals(0.0f, pose.tiltXDeg(), EPSILON);
                assertEquals(0.0f, pose.tiltZDeg(), EPSILON);
                assertEquals(1.0f, pose.glowScale(), EPSILON);
                assertEquals(0.0f, pose.accentSpinDeg(), EPSILON);
                assertTrue(pose.gleamFrame() >= 0 && pose.gleamFrame() <= 6);
            }
        }
    }

    @Test
    void testExposureStaticAndRestPosesAreFiniteAndStill() {
        for (ExposureOpticalButton.Variant variant : ExposureOpticalButton.Variant.values()) {
            ExposureOpticalAnimation.OpticalPose rest = ExposureOpticalAnimation.OpticalPose.restFor(variant);
            ExposureOpticalAnimation.OpticalPose staticUnpressed =
                    ExposureOpticalAnimation.OpticalPose.staticFor(variant, false);
            ExposureOpticalAnimation.OpticalPose staticPressed =
                    ExposureOpticalAnimation.OpticalPose.staticFor(variant, true);

            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            assertTrue(staticPressed.platenDepressPx() > staticUnpressed.platenDepressPx());
            assertTrue(staticPressed.safelightGlow() > staticUnpressed.safelightGlow());
            for (ExposureOpticalAnimation.OpticalPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.platenDepressPx(), pose.safelightGlow());
            }
        }
    }

    @Test
    void testFarmersDelightStaticAndRestPosesAreFiniteAndStill() {
        for (FarmersDelightKitchenButton.KitchenUtensilType type
                : FarmersDelightKitchenButton.KitchenUtensilType.values()) {
            FarmersDelightKitchenAnimation.UtensilPose rest =
                    FarmersDelightKitchenAnimation.UtensilPose.restFor(type);
            FarmersDelightKitchenAnimation.UtensilPose staticUnpressed =
                    FarmersDelightKitchenAnimation.UtensilPose.staticFor(type, false);
            FarmersDelightKitchenAnimation.UtensilPose staticPressed =
                    FarmersDelightKitchenAnimation.UtensilPose.staticFor(type, true);

            assertEquals(FarmersDelightKitchenAnimation.UtensilPose.REST, rest);
            assertEquals(staticUnpressed, rest);
            assertNotEquals(staticUnpressed, staticPressed);
            for (FarmersDelightKitchenAnimation.UtensilPose pose : List.of(staticUnpressed, staticPressed)) {
                assertFinite(pose.bodyOffsetY(), pose.bodyPitchDeg(), pose.bodyRollDeg(),
                        pose.bodyScaleXZ(), pose.bodyScaleY(), pose.lidAngleDeg(),
                        pose.lidLiftBlocks(), pose.spoonRiseBlocks(), pose.spoonTiltDeg());
                assertEquals(0.0f, pose.bodyPitchDeg(), EPSILON);
                assertEquals(0.0f, pose.bodyRollDeg(), EPSILON);
                assertEquals(1.0f, pose.bodyScaleXZ(), EPSILON);
                assertEquals(1.0f, pose.bodyScaleY(), EPSILON);
            }
        }
    }

    @Test
    void testAllEightCompatRenderersExtendSharedBaseAndCheckButtonAnimations()
            throws IOException, ClassNotFoundException {
        List<CompiledClass> allClasses = BytecodeConstantPoolScanner.scanMainModClasses();
        Set<String> discoveredCompatRenderers = new TreeSet<>();
        for (CompiledClass compiledClass : allClasses) {
            String binaryName = compiledClass.binaryName();
            if (binaryName.startsWith("net.larsmans.infinitybuttons.compat.")
                    && binaryName.endsWith("BlockEntityRenderer")
                    && !binaryName.contains("$")) {
                discoveredCompatRenderers.add(binaryName);
            }
        }
        assertEquals(new TreeSet<>(ALL_COMPAT_RENDERERS), discoveredCompatRenderers,
                "Expected all 8 compat BlockEntityRenderers to be discovered");

        ClassLoader loader = CompatRendererAnimationPolicyTest.class.getClassLoader();
        for (String rendererClassName : ALL_COMPAT_RENDERERS) {
            Class<?> rendererClass = Class.forName(rendererClassName, false, loader);
            assertSame(AbstractCompatBlockEntityRenderer.class, rendererClass.getSuperclass(),
                    rendererClassName + " must extend AbstractCompatBlockEntityRenderer");

            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(rendererClassName);
            assertFalse(pool.findReferencesContaining("isButtonAnimationsEnabled").isEmpty(),
                    rendererClassName + " must check AbstractCompatBlockEntityRenderer.isButtonAnimationsEnabled()");
        }

        for (String culledRendererClassName : IDLE_CULLED_COMPAT_RENDERERS) {
            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(culledRendererClassName);
            assertFalse(pool.findReferencesContaining("shouldAnimateIdle").isEmpty(),
                    culledRendererClassName + " must use AbstractCompatBlockEntityRenderer.shouldAnimateIdle(...)");
        }
    }

    @Test
    void testAllEightCompatRenderersDelegateToPixelBoxRenderer() throws IOException, ClassNotFoundException {
        ClassLoader loader = CompatRendererAnimationPolicyTest.class.getClassLoader();
        for (String rendererClassName : ALL_COMPAT_RENDERERS) {
            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(rendererClassName);
            assertTrue(pool.classNames().contains("net/larsmans/infinitybuttons/client/render/PixelBoxRenderer"),
                    rendererClassName + " must delegate box rendering to PixelBoxRenderer");
            assertTrue(pool.findReferencesContaining("emitQuad").isEmpty(),
                    rendererClassName + " must not define or reference a private emitQuad copy");

            Class<?> rendererClass = Class.forName(rendererClassName, false, loader);
            for (Method method : rendererClass.getDeclaredMethods()) {
                assertNotEquals("renderBox", method.getName(),
                        rendererClassName + " must not define a private renderBox copy");
                assertNotEquals("emitQuad", method.getName(),
                        rendererClassName + " must not define a private emitQuad copy");
            }
        }
    }

    private static void assertFinite(float... values) {
        for (float v : values) {
            assertTrue(Float.isFinite(v), "Expected finite float value, got: " + v);
        }
    }
}
