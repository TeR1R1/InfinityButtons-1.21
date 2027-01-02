package net.larsmans.infinitybuttons.compat.ad_astra;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.animation.ButtonAnimationCategory;
import net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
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
import java.util.function.Function;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AdAstraCompatTest {

    @AfterEach
    void resetClientConfig() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testRegistryCountsAndSoundFallbacks() {
        assertEquals("ad_astra", AdAstraCompat.AD_ASTRA_MOD_ID);
        assertEquals(11, AdAstraBlocks.BLOCKS.getEntries().size());
        assertEquals(11, AdAstraItems.ITEMS.getEntries().size());
        assertEquals(1, AdAstraBlockEntities.BLOCK_ENTITIES.getEntries().size());

        assertEquals("ad_astra:sliding_door_open", AdAstraSoundHelper.SOUND_SLIDING_DOOR_OPEN.toString());
        assertEquals("ad_astra:sliding_door_close", AdAstraSoundHelper.SOUND_SLIDING_DOOR_CLOSE.toString());
        assertEquals("ad_astra:oxygen_intake", AdAstraSoundHelper.SOUND_OXYGEN_INTAKE.toString());
        assertEquals("ad_astra:oxygen_outtake", AdAstraSoundHelper.SOUND_OXYGEN_OUTTAKE.toString());

        assertEquals(SoundEvents.IRON_DOOR_OPEN, AdAstraSoundHelper.resolveSlidingDoorSound(true));
        assertEquals(SoundEvents.IRON_DOOR_CLOSE, AdAstraSoundHelper.resolveSlidingDoorSound(false));
        assertEquals(SoundEvents.PISTON_EXTEND, AdAstraSoundHelper.resolveOxygenSound(true));
        assertEquals(SoundEvents.PISTON_CONTRACT, AdAstraSoundHelper.resolveOxygenSound(false));

        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 20; i++) {
            float pitch = AdAstraSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Pitch out of range: " + pitch);
        }
    }

    @Test
    void testTooltipKeysUseBareSuffixWithoutPrefix() {
        for (AdAstraButton.Variant variant : AdAstraButton.Variant.values()) {
            AdAstraButton button = constructTestBlock(
                    () -> new AdAstraButton(
                            TestBlockFactory.withTestId(AdAstraButton.createProperties(variant), variant.blockId()),
                            variant
                    )
            );
            String key = button.getTooltipKey();
            assertEquals(variant.blockId(), key);
            assertFalse(key.startsWith("infinitybuttons.tooltip."),
                    "Tooltip key must be bare suffix without prefix: " + key);
        }
    }

    @Test
    void testAnimationCategoriesAndDisguiseAndRecipeViewerIntegration() {
        for (RegistryEntry<? extends Block> entry : AdAstraBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (entry.getId().getPath().endsWith("_secret_button")) {
                assertTrue(block instanceof ChiseledStoneBrickSecretButton,
                        "Expected ChiseledStoneBrickSecretButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(block),
                        "Expected SECRET_SLIDE category for " + entry.getId());
                assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block),
                        "Expected SECRET_BUTTON disguise category for " + entry.getId());
                assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block),
                        "Expected RecipeViewerInfoHelper secret info inclusion for " + entry.getId());
                // When ad_astra is not installed, lazyModBlock resolves to null disguise target safely.
                assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                        "Disguise state should resolve to null when ad_astra is absent");
            } else {
                assertTrue(block instanceof AdAstraButton,
                        "Expected AdAstraButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classify(block),
                        "Expected ARTICULATED_MECHANISM category for " + entry.getId());
            }
        }

        // Verify ChiseledStoneBrickSecretButton disguise resolves cleanly when target block exists
        ChiseledStoneBrickSecretButton withTarget = constructTestBlock(
                () -> new ChiseledStoneBrickSecretButton(
                        TestBlockFactory.withTestId(
                                CompatBlockFactory.secretProperties(
                                        net.minecraft.world.level.material.MapColor.STONE,
                                        net.minecraft.world.level.block.SoundType.STONE,
                                        true,
                                        1.5f,
                                        6.0f
                                ),
                                "test_ad_astra_secret_button"
                        ),
                        () -> Blocks.CHISELED_STONE_BRICKS,
                        AdAstraBlocks.AD_ASTRA_SECRET_PROFILE
                )
        );
        BlockState resolved = DisguiseHelper.resolveDisguiseState(withTarget.defaultBlockState());
        assertNotNull(resolved);
        assertEquals(Blocks.CHISELED_STONE_BRICKS, resolved.getBlock());
    }

    @Test
    void testAll24OrientationsAndLightLevels() {
        for (AdAstraButton.Variant variant : AdAstraButton.Variant.values()) {
            AdAstraButton button = constructTestBlock(
                    () -> new AdAstraButton(
                            TestBlockFactory.withTestId(AdAstraButton.createProperties(variant), variant.blockId()),
                            variant
                    )
            );
            int combinations = 0;
            for (AttachFace face : AttachFace.values()) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    for (boolean pressed : new boolean[]{false, true}) {
                        BlockState state = button.defaultBlockState()
                                .setValue(AdAstraButton.FACE, face)
                                .setValue(AdAstraButton.FACING, dir)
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
        for (AdAstraButton.Variant variant : AdAstraButton.Variant.values()) {
            AdAstraButtonAnimation.AdAstraButtonPose rest = AdAstraButtonAnimation.AdAstraButtonPose.restFor(variant);
            AdAstraButtonAnimation.AdAstraButtonPose staticPressed =
                    AdAstraButtonAnimation.AdAstraButtonPose.staticFor(variant, true);

            assertEquals(0.0f, rest.tiltXDeg());
            assertEquals(0.0f, rest.tiltZDeg());
            assertTrue(staticPressed.buttonHeightPx() < rest.buttonHeightPx(),
                    "Pressed static pose should depress button height for " + variant);
            assertTrue(staticPressed.indicatorAlpha() > rest.indicatorAlpha(),
                    "Pressed static pose should brighten indicator for " + variant);

            for (float p : new float[]{0.0f, 0.35f, 0.7f, 1.0f}) {
                for (float phase : new float[]{0.0f, 2.0f, 8.0f, 25.0f}) {
                    AdAstraButtonAnimation.AdAstraButtonPose pose = AdAstraButtonAnimation.solvePose(
                            variant, p, phase, 12.0f, p > 0.5f, 0.4f
                    );
                    assertTrue(pose.buttonHeightPx() >= 0.85f, "Button height must remain non-degenerate");
                    assertTrue(pose.indicatorAlpha() >= 0.0f && pose.indicatorAlpha() <= 1.0f);
                    float lift = AdAstraButtonAnimation.computeBaseLiftBlocks(pose);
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

        // Invoke real AdAstraButtonBlockEntityRenderer in static fallback (buttonAnimations=false) and far-culled idle paths
        TextureAtlasSprite stubSprite = allocateStubSprite();
        TestableAdAstraRenderer renderer = new TestableAdAstraRenderer(stubSprite);
        AdAstraButton button = constructTestBlock(
                () -> new AdAstraButton(
                        TestBlockFactory.withTestId(
                                AdAstraButton.createProperties(AdAstraButton.Variant.DESH_AIRLOCK_CONSOLE),
                                AdAstraButton.Variant.DESH_AIRLOCK_CONSOLE.blockId()
                        ),
                        AdAstraButton.Variant.DESH_AIRLOCK_CONSOLE
                )
        );
        BlockEntityType<AdAstraButtonBlockEntity> type = constructTestBlockEntityType(button);
        BlockState unpressedState = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressedState = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        AdAstraButtonBlockEntity unpressedBe = new AdAstraButtonBlockEntity(type, origin, unpressedState);
        AdAstraButtonBlockEntity pressedBe = new AdAstraButtonBlockEntity(type, origin, pressedState);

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
            TestableAdAstraRenderer renderer,
            AdAstraButtonBlockEntity blockEntity,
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

    private static final class TestableAdAstraRenderer extends AdAstraButtonBlockEntityRenderer {
        private final TextureAtlasSprite sprite;

        private TestableAdAstraRenderer(TextureAtlasSprite sprite) {
            super(null);
            this.sprite = sprite;
        }

        @Override
        protected Function<ResourceLocation, TextureAtlasSprite> resolveBlockAtlas() {
            return loc -> this.sprite;
        }

        private void renderForTest(
                AdAstraButtonBlockEntity blockEntity,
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
        for (AdAstraButton.Variant variant : AdAstraButton.Variant.values()) {
            AdAstraButton button = constructTestBlock(
                    () -> new AdAstraButton(
                            TestBlockFactory.withTestId(AdAstraButton.createProperties(variant), variant.blockId()),
                            variant
                    )
            );
            BlockEntityType<AdAstraButtonBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(2, 64, -3);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 1337L);
            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 1337L);

            AdAstraButtonBlockEntity be = new AdAstraButtonBlockEntity(type, pos, unpressed);
            assertFalse(be.isPressedState());
            assertEquals(0.0f, be.getInterpolatedProgress(1.0f));

            // Pressing advances animation progress toward 1.0 and emits client particles
            for (int i = 0; i < 12; i++) {
                AdAstraButtonBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            assertTrue(be.isPressedState());
            assertEquals(1.0f, be.getInterpolatedProgress(1.0f), 0.001f);

            // Releasing triggers afterglow decay and returns progress toward 0.0
            AdAstraButtonBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            assertTrue(be.getAfterglowFactor(1.0f) > 0.0f, "Expected active afterglow right after release");
            for (int i = 0; i < 20; i++) {
                AdAstraButtonBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertEquals(0.0f, be.getInterpolatedProgress(1.0f), 0.001f);
            assertEquals(0.0f, be.getAfterglowFactor(1.0f), 0.001f);

            // Verify expected particle types observed on client
            assertFalse(clientLevel.particles().isEmpty(), "Expected client-side particles for " + variant);
            Set<ParticleOptions> expectedActive = variant.isAirlockConsole()
                    ? Set.of(ParticleTypes.CLOUD, AdAstraButton.accentDustFor(variant))
                    : Set.of(ParticleTypes.ELECTRIC_SPARK, AdAstraButton.accentDustFor(variant));
            assertTrue(clientLevel.particles().stream().map(RecordingClientLevel.RecordedParticle::particle)
                            .anyMatch(expectedActive::contains),
                    "Expected sci-fi particles for " + variant + ", observed: " + clientLevel.particles());

            // Server level must never emit particles
            AdAstraButtonBlockEntity serverBe = new AdAstraButtonBlockEntity(type, pos, unpressed);
            for (int i = 0; i < 10; i++) {
                AdAstraButtonBlockEntity.clientTick(serverLevel, pos, pressed, serverBe);
            }
            assertTrue(serverLevel.particles().isEmpty(), "Server level must never emit particles");
        }
    }
}
