package net.larsmans.infinitybuttons.compat.eternalstarlight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.animation.ButtonAnimationCategory;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class EternalStarlightBlockEntityTest {

    @AfterEach
    void resetClientConfig() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testRegistryCountsAndSoundFallbacks() {
        assertEquals("eternal_starlight", EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID);
        assertEquals(11, EternalStarlightBlocks.BLOCKS.getEntries().size());
        assertEquals(9, EternalStarlightItems.ITEMS.getEntries().size());
        assertEquals(1, EternalStarlightBlockEntities.BLOCK_ENTITIES.getEntries().size());

        assertEquals("eternal_starlight:block.ether.transform", EternalStarlightSoundHelper.SOUND_ETHER_TRANSFORM.toString());
        assertEquals("eternal_starlight:entity.starlight_golem.prepare_charge",
                EternalStarlightSoundHelper.SOUND_GOLEM_PREPARE_CHARGE.toString());
        assertEquals("eternal_starlight:entity.starlight_golem.prepare_beam",
                EternalStarlightSoundHelper.SOUND_GOLEM_PREPARE_BEAM.toString());
        assertEquals("eternal_starlight:entity.starfire.whoosh", EternalStarlightSoundHelper.SOUND_STARFIRE_WHOOSH.toString());

        assertEquals(SoundEvents.AMETHYST_BLOCK_CHIME, EternalStarlightSoundHelper.resolveEtherTransformSound());
        assertEquals(SoundEvents.BEACON_ACTIVATE, EternalStarlightSoundHelper.resolveGolemPrepareChargeSound());
        assertEquals(SoundEvents.BEACON_DEACTIVATE, EternalStarlightSoundHelper.resolveGolemPrepareBeamSound());
        assertEquals(SoundEvents.BLAZE_SHOOT, EternalStarlightSoundHelper.resolveStarfireWhooshSound());

        RandomSource random = RandomSource.create(99L);
        for (int i = 0; i < 20; i++) {
            float pitch = EternalStarlightSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Pitch out of range: " + pitch);
        }
    }

    @Test
    void testTooltipKeysAreBareSuffixesAndEclipseCoreIsToggleable() {
        for (EternalStarlightButton.Variant variant : EternalStarlightButton.Variant.values()) {
            EternalStarlightButton button = constructTestBlock(
                    () -> new EternalStarlightButton(
                            TestBlockFactory.withTestId(EternalStarlightButton.createProperties(variant), variant.blockId()),
                            variant
                    )
            );
            String key = button.getTooltipKey();
            assertEquals(variant.blockId(), key);
            assertFalse(key.startsWith("infinitybuttons.tooltip."),
                    "Tooltip key must be bare suffix without prefix: " + key);
            assertEquals(variant == EternalStarlightButton.Variant.ECLIPSE_CORE, button.isToggleable(),
                    "Only eclipse_core_button should be toggleable");
        }
    }

    @Test
    void testAnimationCategoriesDisguiseAndRecipeViewerIntegration() {
        for (RegistryEntry<? extends Block> entry : EternalStarlightBlocks.BLOCKS.getEntries()) {
            String path = entry.getId().getPath();
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof BigBrickSecretButton,
                        "Expected BigBrickSecretButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(block),
                        "Expected SECRET_SLIDE category for " + entry.getId());
                assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block),
                        "Expected SECRET_BUTTON disguise category for " + entry.getId());
                assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block),
                        "Expected RecipeViewerInfoHelper secret info inclusion for " + entry.getId());
                assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                        "Disguise state should resolve to null when eternal_starlight is absent");
            } else if (path.contains("torch")) {
                assertTrue(block instanceof TorchButton || block instanceof RedstoneTorchButton,
                        "Expected torch button hierarchy for " + entry.getId());
                assertEquals(DisguiseHelper.Category.TORCH_BUTTON, DisguiseHelper.getCategory(block),
                        "Expected TORCH_BUTTON disguise category for " + entry.getId());
                assertTrue(RecipeViewerInfoHelper.isTorchButtonInfoBlock(block),
                        "Expected RecipeViewerInfoHelper torch info inclusion for " + entry.getId());
                if (block instanceof TorchButton && !(block instanceof WallTorchButton)) {
                    assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                            "Doomed torch disguise should resolve to null when eternal_starlight is absent");
                }
                if (block instanceof RedstoneTorchButton && !(block instanceof RedstoneWallTorchButton)) {
                    assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                            "Doomed redstone torch disguise should resolve to null when eternal_starlight is absent");
                }
            } else {
                assertTrue(block instanceof EternalStarlightButton,
                        "Expected EternalStarlightButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classify(block),
                        "Expected ARTICULATED_MECHANISM category for " + entry.getId());
            }
        }

        // Verify lazy RedstoneTorchButton and RedstoneWallTorchButton disguise resolution
        AtomicReference<Block> target = new AtomicReference<>(Blocks.AIR);
        AtomicInteger calls = new AtomicInteger();
        RedstoneTorchButton lazyStanding = constructTestBlock(() -> new RedstoneTorchButton(
                TestBlockFactory.testBlockProperties("lazy_doomed_redstone_torch_test"),
                false,
                () -> {
                    calls.incrementAndGet();
                    return target.get();
                }
        ));
        assertEquals(0, calls.get(), "Lazy disguise supplier must not be evaluated during construction");
        assertNull(lazyStanding.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(lazyStanding.defaultBlockState()));

        target.set(Blocks.REDSTONE_TORCH);
        assertSame(Blocks.REDSTONE_TORCH, lazyStanding.getJadeBlock());
        assertEquals(Blocks.REDSTONE_TORCH.defaultBlockState(),
                DisguiseHelper.resolveDisguiseState(lazyStanding.defaultBlockState()));

        // Verify BigBrickSecretButton disguise resolves cleanly when target block exists
        BigBrickSecretButton withTarget = constructTestBlock(
                () -> new BigBrickSecretButton(
                        TestBlockFactory.withTestId(
                                CompatBlockFactory.secretProperties(
                                        MapColor.DEEPSLATE,
                                        SoundType.DEEPSLATE,
                                        true,
                                        3.0f,
                                        6.0f
                                ),
                                "test_eternal_starlight_secret_button"
                        ),
                        () -> Blocks.CHISELED_DEEPSLATE,
                        EternalStarlightBlocks.STARLIGHT_SECRET_PROFILE
                )
        );
        BlockState resolved = DisguiseHelper.resolveDisguiseState(withTarget.defaultBlockState());
        assertNotNull(resolved);
        assertEquals(Blocks.CHISELED_DEEPSLATE, resolved.getBlock());
    }

    @Test
    void testAll24OrientationsAndLightLevels() {
        for (EternalStarlightButton.Variant variant : EternalStarlightButton.Variant.values()) {
            EternalStarlightButton button = constructTestBlock(
                    () -> new EternalStarlightButton(
                            TestBlockFactory.withTestId(EternalStarlightButton.createProperties(variant), variant.blockId()),
                            variant
                    )
            );
            int combinations = 0;
            for (AttachFace face : AttachFace.values()) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    for (boolean pressed : new boolean[]{false, true}) {
                        BlockState state = button.defaultBlockState()
                                .setValue(EternalStarlightButton.FACE, face)
                                .setValue(EternalStarlightButton.FACING, dir)
                                .setValue(AbstractButton.PRESSED, pressed);
                        assertEquals(variant.lightLevel(pressed), state.getLightEmission());
                        combinations++;
                    }
                }
            }
            assertEquals(24, combinations, "Expected 24 (AttachFace, Direction, PRESSED) combinations");
        }
    }

    @Test
    void testPoseMathStaticFallbackIdleCullingAndAntiClipping(@TempDir Path tempDir) throws Exception {
        for (EternalStarlightButton.Variant variant : EternalStarlightButton.Variant.values()) {
            EternalStarlightAnimation.EternalStarlightPose rest =
                    EternalStarlightAnimation.EternalStarlightPose.restFor(variant);
            EternalStarlightAnimation.EternalStarlightPose staticPressed =
                    EternalStarlightAnimation.EternalStarlightPose.staticFor(variant, true);

            assertEquals(0.0f, rest.tiltXDeg());
            assertEquals(0.0f, rest.tiltZDeg());
            assertTrue(staticPressed.buttonHeightPx() < rest.buttonHeightPx(),
                    "Pressed static pose should depress button height for " + variant);
            assertTrue(staticPressed.glowAlpha() > rest.glowAlpha(),
                    "Pressed static pose should brighten glow for " + variant);

            for (float p : new float[]{0.0f, 0.35f, 0.7f, 1.0f}) {
                for (float phase : new float[]{0.0f, 2.0f, 8.0f, 25.0f}) {
                    EternalStarlightAnimation.EternalStarlightPose pose = EternalStarlightAnimation.solvePose(
                            variant, p, phase, 12.0f, p > 0.5f, 0.4f
                    );
                    assertTrue(pose.buttonHeightPx() >= 0.85f, "Button height must remain non-degenerate");
                    assertTrue(pose.glowAlpha() >= 0.0f && pose.glowAlpha() <= 1.0f);
                    float lift = EternalStarlightAnimation.computeBaseLiftBlocks(pose);
                    assertTrue(lift >= 0.0f, "Base lift compensation must be non-negative");
                }
            }
        }

        // Verify real AbstractCompatBlockEntityRenderer.shouldAnimateIdle boundary, active/afterglow exemptions, and null camera guard
        BlockPos origin = BlockPos.ZERO;
        Vec3 exactBoundary = new Vec3(32.5, 0.5, 0.5);
        Vec3 justOutside = new Vec3(32.501, 0.5, 0.5);
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, exactBoundary, false, 0.0f, 0.0f));
        assertFalse(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.0f, 0.0f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, true, 0.0f, 0.0f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.01f, 0.0f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, justOutside, false, 0.0f, 0.01f));
        assertTrue(AbstractCompatBlockEntityRenderer.shouldAnimateIdle(origin, null, false, 0.0f, 0.0f));

        // Invoke real EternalStarlightBlockEntityRenderer in static fallback (buttonAnimations=false) and far-culled idle paths
        TextureAtlasSprite stubSprite = allocateStubSprite();
        TestableEternalStarlightRenderer renderer = new TestableEternalStarlightRenderer(stubSprite);
        EternalStarlightButton button = constructTestBlock(
                () -> new EternalStarlightButton(
                        TestBlockFactory.withTestId(
                                EternalStarlightButton.createProperties(EternalStarlightButton.Variant.BLUE_STARLIGHT_CRYSTAL),
                                EternalStarlightButton.Variant.BLUE_STARLIGHT_CRYSTAL.blockId()
                        ),
                        EternalStarlightButton.Variant.BLUE_STARLIGHT_CRYSTAL
                )
        );
        BlockEntityType<EternalStarlightBlockEntity> type = constructTestBlockEntityType(button);
        BlockState unpressedState = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressedState = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        EternalStarlightBlockEntity unpressedBe = new EternalStarlightBlockEntity(type, origin, unpressedState);
        EternalStarlightBlockEntity pressedBe = new EternalStarlightBlockEntity(type, origin, pressedState);

        InfinityButtonsConfig.ClientConfig disabledConfig = new InfinityButtonsConfig.ClientConfig(
                false, true, true, false, true, true
        );
        InfinityButtonsConfig.saveClient(tempDir, disabledConfig);
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(AbstractCompatBlockEntityRenderer.isButtonAnimationsEnabled());

        List<Float> staticUnpressedYs = renderAndCollectY(renderer, unpressedBe, new Vec3(2.0, 0.5, 0.5));
        List<Float> staticPressedYs = renderAndCollectY(renderer, pressedBe, new Vec3(2.0, 0.5, 0.5));
        assertFalse(staticUnpressedYs.isEmpty(), "Static unpressed BER render must emit vertices");
        assertFalse(staticPressedYs.isEmpty(), "Static pressed BER render must emit vertices");
        float maxUnpressedY = staticUnpressedYs.stream().max(Float::compare).orElseThrow();
        float maxPressedY = staticPressedYs.stream().max(Float::compare).orElseThrow();
        assertTrue(maxPressedY < maxUnpressedY,
                "Static fallback pressed geometry must sit lower than unpressed geometry ("
                        + maxPressedY + " vs " + maxUnpressedY + ")");

        // With buttonAnimations=true and camera beyond 32 blocks, idle block entity renders rest pose cleanly
        InfinityButtonsConfig.resetDefaults();
        assertTrue(AbstractCompatBlockEntityRenderer.isButtonAnimationsEnabled());
        List<Float> culledIdleYs = renderAndCollectY(renderer, unpressedBe, justOutside);
        assertEquals(staticUnpressedYs.size(), culledIdleYs.size(),
                "Far idle-culled BER render should emit the same rest geometry vertex count as static unpressed");
        assertEquals(maxUnpressedY, culledIdleYs.stream().max(Float::compare).orElseThrow(), 1.0e-5f,
                "Far idle-culled BER render should match static rest height");
    }

    private static List<Float> renderAndCollectY(
            TestableEternalStarlightRenderer renderer,
            EternalStarlightBlockEntity blockEntity,
            Vec3 cameraPos
    ) {
        List<Float> ys = new ArrayList<>();
        MultiBufferSource bufferSource = renderType -> createYRecordingVertexConsumer(ys);
        renderer.renderForTest(
                blockEntity,
                0.5f,
                new PoseStack(),
                bufferSource,
                LightTexture.pack(4, 2),
                OverlayTexture.NO_OVERLAY,
                cameraPos
        );
        return ys;
    }

    private static VertexConsumer createYRecordingVertexConsumer(List<Float> ys) {
        return (VertexConsumer) Proxy.newProxyInstance(
                VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class},
                (proxy, method, args) -> {
                    if ("addVertex".equals(method.getName()) && args != null) {
                        if (args.length == 4 && args[0] instanceof PoseStack.Pose pose) {
                            Vector4f v = pose.pose().transform(new Vector4f(
                                    ((Number) args[1]).floatValue(),
                                    ((Number) args[2]).floatValue(),
                                    ((Number) args[3]).floatValue(),
                                    1.0f
                            ));
                            ys.add(v.y);
                        } else if (args.length == 4 && args[0] instanceof Matrix4f matrix) {
                            Vector4f v = matrix.transform(new Vector4f(
                                    ((Number) args[1]).floatValue(),
                                    ((Number) args[2]).floatValue(),
                                    ((Number) args[3]).floatValue(),
                                    1.0f
                            ));
                            ys.add(v.y);
                        } else if (args.length == 3) {
                            ys.add(((Number) args[1]).floatValue());
                        }
                    }
                    return proxy;
                }
        );
    }

    private static TextureAtlasSprite allocateStubSprite() throws ReflectiveOperationException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        Object unsafe = theUnsafeField.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return (TextureAtlasSprite) allocateInstance.invoke(unsafe, TextureAtlasSprite.class);
    }

    private static final class TestableEternalStarlightRenderer extends EternalStarlightBlockEntityRenderer {
        private final TextureAtlasSprite sprite;

        private TestableEternalStarlightRenderer(TextureAtlasSprite sprite) {
            super(null);
            this.sprite = sprite;
        }

        @Override
        protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
            return loc -> this.sprite;
        }

        private void renderForTest(
                EternalStarlightBlockEntity blockEntity,
                float partialTick,
                PoseStack poseStack,
                MultiBufferSource bufferSource,
                int packedLight,
                int packedOverlay,
                Vec3 cameraPos
        ) {
            this.renderBlockEntity(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay, cameraPos);
        }
    }

    @Test
    void testBlockEntityTickingAfterglowAndClientOnlyParticles() throws Exception {
        for (EternalStarlightButton.Variant variant : EternalStarlightButton.Variant.values()) {
            EternalStarlightButton button = constructTestBlock(
                    () -> new EternalStarlightButton(
                            TestBlockFactory.withTestId(EternalStarlightButton.createProperties(variant), variant.blockId()),
                            variant
                    )
            );
            BlockEntityType<EternalStarlightBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(2, 64, -3);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 1337L);
            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 1337L);

            EternalStarlightBlockEntity be = new EternalStarlightBlockEntity(type, pos, unpressed);
            assertFalse(be.isPressedState());
            assertEquals(0.0f, be.getInterpolatedProgress(1.0f));

            // Pressing advances animation progress toward 1.0 and emits client particles
            for (int i = 0; i < 12; i++) {
                EternalStarlightBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            assertTrue(be.isPressedState());
            assertEquals(1.0f, be.getInterpolatedProgress(1.0f), 0.001f);

            // Releasing triggers afterglow decay and returns progress toward 0.0
            EternalStarlightBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            assertTrue(be.getAfterglowFactor(1.0f) > 0.0f, "Expected active afterglow right after release");
            for (int i = 0; i < 20; i++) {
                EternalStarlightBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertEquals(0.0f, be.getInterpolatedProgress(1.0f), 0.001f);
            assertEquals(0.0f, be.getAfterglowFactor(1.0f), 0.001f);

            // Verify expected particle types observed on client
            assertFalse(clientLevel.particles().isEmpty(), "Expected client-side particles for " + variant);
            Set<ParticleOptions> expectedActive = Set.of(
                    ParticleTypes.END_ROD,
                    ParticleTypes.PORTAL,
                    ParticleTypes.FLAME,
                    EternalStarlightButton.accentDustFor(variant)
            );
            assertTrue(clientLevel.particles().stream().map(RecordingClientLevel.RecordedParticle::particle)
                            .anyMatch(expectedActive::contains),
                    "Expected starlight particles for " + variant + ", observed: " + clientLevel.particles());

            // Server level must never emit particles
            EternalStarlightBlockEntity serverBe = new EternalStarlightBlockEntity(type, pos, unpressed);
            for (int i = 0; i < 10; i++) {
                EternalStarlightBlockEntity.clientTick(serverLevel, pos, pressed, serverBe);
            }
            assertTrue(serverLevel.particles().isEmpty(), "Server level must never emit particles");
        }
    }

    @Test
    void testEclipseCoreSpinContinuityAcrossHighAmbientTicksAndWrap() {
        EternalStarlightButton eclipseCore = constructTestBlock(
                () -> new EternalStarlightButton(
                        TestBlockFactory.withTestId(
                                EternalStarlightButton.createProperties(EternalStarlightButton.Variant.ECLIPSE_CORE),
                                EternalStarlightButton.Variant.ECLIPSE_CORE.blockId()
                        ),
                        EternalStarlightButton.Variant.ECLIPSE_CORE
                )
        );
        BlockEntityType<EternalStarlightBlockEntity> type = constructTestBlockEntityType(eclipseCore);
        BlockPos pos = BlockPos.ZERO;
        BlockState unpressed = eclipseCore.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 31L);

        EternalStarlightBlockEntity be = new EternalStarlightBlockEntity(type, pos, unpressed);
        for (int i = 0; i < 71990; i++) {
            EternalStarlightBlockEntity.clientTick(level, pos, unpressed, be);
        }

        Float prevSpin = null;
        for (int tick = 0; tick < 60; tick++) {
            boolean isPressed = tick >= 5 && tick < 25;
            EternalStarlightBlockEntity.clientTick(level, pos, isPressed ? pressed : unpressed, be);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                EternalStarlightAnimation.EternalStarlightPose pose = EternalStarlightAnimation.solvePose(
                        EternalStarlightButton.Variant.ECLIPSE_CORE,
                        be.getInterpolatedProgress(pt),
                        be.getInterpolatedPhaseTicks(pt),
                        be.getInterpolatedAmbientTicks(pt),
                        isPressed,
                        be.getAfterglowFactor(pt),
                        be.getInterpolatedSpinPhaseDeg(pt),
                        be.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevSpin != null) {
                    float signedDelta = shortestSignedAngleDeltaDeg(prevSpin, pose.accentSpinDeg());
                    assertTrue(signedDelta >= -1.0e-3f && signedDelta <= 1.6f,
                            "Eclipse core spin must transition smoothly without teleportation: " + signedDelta);
                }
                prevSpin = pose.accentSpinDeg();
            }
        }
    }

    private static float shortestSignedAngleDeltaDeg(float fromDeg, float toDeg) {
        float diff = (toDeg - fromDeg) % 360.0f;
        if (diff > 180.0f) {
            diff -= 360.0f;
        } else if (diff < -180.0f) {
            diff += 360.0f;
        }
        return diff;
    }
}
