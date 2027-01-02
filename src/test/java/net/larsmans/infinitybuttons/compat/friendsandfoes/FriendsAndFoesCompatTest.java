package net.larsmans.infinitybuttons.compat.friendsandfoes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.animation.ArticulatedButtonRenderer;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.client.animation.SafeEmergencyButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class FriendsAndFoesCompatTest {

    private static final float EPSILON = 1.0e-5f;

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testCopperRodAnimationPosesAndRendererFallbackAndIdleCulling() {
        for (CopperRodButton.Variant variant : CopperRodButton.Variant.values()) {
            CopperRodAnimation.CopperRodPose rest = CopperRodAnimation.CopperRodPose.restFor(variant);
            CopperRodAnimation.CopperRodPose staticOff = CopperRodAnimation.CopperRodPose.staticFor(variant, false);
            CopperRodAnimation.CopperRodPose staticOn = CopperRodAnimation.CopperRodPose.staticFor(variant, true);

            assertEquals(rest, staticOff, "Unpressed static pose must match rest pose for " + variant);
            assertNotEquals(staticOff, staticOn, "Pressed static pose must differ from unpressed pose for " + variant);
            assertTrue(staticOn.baseHeightPx() < staticOff.baseHeightPx(), "Pressed base must depress for " + variant);
            assertTrue(staticOn.rodHeightPx() < staticOff.rodHeightPx(), "Pressed rod must depress for " + variant);

            CopperRodAnimation.CopperRodPose animated = CopperRodAnimation.solvePose(
                    variant, 0.75f, 3.0f, 18.0f, true, 0.5f
            );
            assertTrue(Float.isFinite(animated.baseHeightPx()) && animated.baseHeightPx() >= 1.0f && animated.baseHeightPx() <= 2.0f);
            assertTrue(Float.isFinite(animated.rodHeightPx()) && animated.rodHeightPx() >= 1.8f && animated.rodHeightPx() <= 4.8f);
            assertTrue(Float.isFinite(animated.tipSpinDeg()));
            assertTrue(Float.isFinite(animated.chargeGlow()) && animated.chargeGlow() >= 0.0f && animated.chargeGlow() <= 1.0f);

            // Verify native Friends&Foes texture binding
            ResourceLocation tex = CopperRodBlockEntityRenderer.textureFor(variant);
            assertEquals("friendsandfoes", tex.getNamespace());
            assertTrue(tex.getPath().endsWith("_lightning_rod"));
        }

        // Verify CopperRodBlockEntityRenderer static fallback (buttonAnimations=false) and >32-block idle culling
        CopperRodButton exposedBlock = TestBlockFactory.constructTestBlock(
                () -> new CopperRodButton(CopperRodButton.Variant.EXPOSED)
        );
        BlockEntityType<CopperRodBlockEntity> beType =
                TestBlockFactory.constructTestBlockEntityType(exposedBlock);
        CopperRodBlockEntity be = new CopperRodBlockEntity(beType, BlockPos.ZERO, exposedBlock.defaultBlockState());

        Vec3 nearCamera = new Vec3(4.0, 0.5, 0.5);
        Vec3 farCamera = new Vec3(40.0, 0.5, 0.5);

        // 1. buttonAnimations=false -> static fallback regardless of camera distance
        CopperRodAnimation.CopperRodPose disabledOff = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, false, nearCamera, false
        );
        CopperRodAnimation.CopperRodPose disabledOn = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, true, nearCamera, false
        );
        assertEquals(CopperRodAnimation.CopperRodPose.staticFor(CopperRodButton.Variant.EXPOSED, false), disabledOff);
        assertEquals(CopperRodAnimation.CopperRodPose.staticFor(CopperRodButton.Variant.EXPOSED, true), disabledOn);

        // 2. Idle beyond 32 blocks -> culled to rest pose
        CopperRodAnimation.CopperRodPose culledIdle = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, false, farCamera, true
        );
        assertEquals(CopperRodAnimation.CopperRodPose.restFor(CopperRodButton.Variant.EXPOSED), culledIdle);

        // 3. Pressed beyond 32 blocks -> still animates (not culled)
        CopperRodAnimation.CopperRodPose farPressed = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, true, farCamera, true
        );
        assertEquals(1.0f, farPressed.chargeGlow(), EPSILON);
    }

    @Test
    void testCopperRodBlockEntityClientTickOxidationRatesAfterglowAndParticles() {
        float[] expectedPressSpeeds = {0.42f, 0.34f, 0.26f};
        float[] expectedReleaseSpeeds = {0.26f, 0.20f, 0.14f};
        CopperRodButton.Variant[] variants = {
            CopperRodButton.Variant.EXPOSED,
            CopperRodButton.Variant.WEATHERED,
            CopperRodButton.Variant.OXIDIZED
        };

        float previousPressSpeed = Float.MAX_VALUE;
        float previousReleaseSpeed = Float.MAX_VALUE;

        for (int idx = 0; idx < variants.length; idx++) {
            CopperRodButton.Variant variant = variants[idx];
            float expectedPressSpeed = expectedPressSpeeds[idx];
            float expectedReleaseSpeed = expectedReleaseSpeeds[idx];

            CopperRodButton block = TestBlockFactory.constructTestBlock(() -> new CopperRodButton(variant));
            BlockEntityType<CopperRodBlockEntity> beType = TestBlockFactory.constructTestBlockEntityType(block);
            BlockState unpressedState = block.defaultBlockState().setValue(CopperRodButton.PRESSED, false);
            BlockState pressedState = block.defaultBlockState().setValue(CopperRodButton.PRESSED, true);
            CopperRodBlockEntity be = new CopperRodBlockEntity(beType, BlockPos.ZERO, unpressedState);

            RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 2026L + idx);

            // 1. Idle unpressed ticks must not advance progress, trigger afterglow, or emit particles
            for (int t = 0; t < 10; t++) {
                CopperRodBlockEntity.clientTick(level, BlockPos.ZERO, unpressedState, be);
            }
            assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON, variant + " idle progress");
            assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON, variant + " idle afterglow");
            assertTrue(level.particles().isEmpty(), variant + " must emit zero particles while idle");

            // 2. First pressed tick advances by exact oxidation-stage press speed
            CopperRodBlockEntity.clientTick(level, BlockPos.ZERO, pressedState, be);
            float firstPressStep = be.getInterpolatedProgress(1.0f);
            assertEquals(expectedPressSpeed, firstPressStep, EPSILON,
                    variant + " press speed mismatch");
            assertTrue(firstPressStep < previousPressSpeed,
                    "Press speed must strictly decrease with oxidation: " + variant);
            previousPressSpeed = firstPressStep;

            // Tick further in pressed state to reach progress=1.0 and trigger ELECTRIC_SPARK particles
            for (int t = 0; t < 39; t++) {
                CopperRodBlockEntity.clientTick(level, BlockPos.ZERO, pressedState, be);
            }
            assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON,
                    variant + " must reach full press progress");
            long sparkCount = level.countParticles(ParticleTypes.ELECTRIC_SPARK);
            assertTrue(sparkCount > 0,
                    variant + " must emit ELECTRIC_SPARK particles while pressed");
            assertEquals(sparkCount, level.particles().size(),
                    variant + " must emit only ELECTRIC_SPARK particles");

            // 3. Release transition: verify release speed, 14-tick linear afterglow decay, and zero particles
            level.clearRecorded();
            CopperRodBlockEntity.clientTick(level, BlockPos.ZERO, unpressedState, be);
            float firstReleaseStep = 1.0f - be.getInterpolatedProgress(1.0f);
            assertEquals(expectedReleaseSpeed, firstReleaseStep, EPSILON,
                    variant + " release speed mismatch");
            assertTrue(firstReleaseStep < previousReleaseSpeed,
                    "Release speed must strictly decrease with oxidation: " + variant);
            previousReleaseSpeed = firstReleaseStep;

            // After tick 1 of release, afterglowTicks was initialized to 14 then decremented to 13
            assertEquals(13.0f / 14.0f, be.getAfterglowFactor(1.0f), EPSILON,
                    variant + " afterglow after 1 release tick");

            for (int tick = 2; tick <= 14; tick++) {
                CopperRodBlockEntity.clientTick(level, BlockPos.ZERO, unpressedState, be);
                float expectedAfterglow = (14.0f - tick) / 14.0f;
                assertEquals(expectedAfterglow, be.getAfterglowFactor(1.0f), EPSILON,
                        variant + " afterglow at release tick " + tick);
                float expectedMidAfterglow = (14.5f - tick) / 14.0f;
                assertEquals(expectedMidAfterglow, be.getAfterglowFactor(0.5f), EPSILON,
                        variant + " interpolated afterglow at release tick " + tick);
            }
            assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON,
                    variant + " afterglow must decay linearly to 0 at tick 14");
            assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON,
                    variant + " progress must return to 0 after release");

            // Extra tick after decay stays at 0
            CopperRodBlockEntity.clientTick(level, BlockPos.ZERO, unpressedState, be);
            assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON,
                    variant + " afterglow must remain 0 after tick 14");
            assertTrue(level.particles().isEmpty(),
                    variant + " must emit zero ELECTRIC_SPARK particles during release and afterglow");
        }
    }

    @Test
    void testSoundHelperFallbacksWhenFriendsAndFoesAbsent() {
        assertSame(SoundEvents.COPPER_PLACE, FriendsAndFoesSoundHelper.copperGolemSpinSound());
        assertSame(SoundEvents.COPPER_HIT, FriendsAndFoesSoundHelper.copperGolemOxidationSound());
        assertSame(SoundEvents.AXE_SCRAPE, FriendsAndFoesSoundHelper.copperGolemRepairSound());
        assertSame(SoundEvents.TURTLE_EGG_CRACK, FriendsAndFoesSoundHelper.crabEggCrackSound());
        assertSame(SoundEvents.COPPER_HIT, FriendsAndFoesSoundHelper.resolvePath("", SoundEvents.COPPER_HIT));
        assertSame(SoundEvents.COPPER_HIT, FriendsAndFoesSoundHelper.resolvePath("invalid path!", SoundEvents.COPPER_HIT));

        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 20; i++) {
            float pitch = FriendsAndFoesSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Expected clamped pitch, got " + pitch);
        }
    }

    @Test
    void testBeehiveSecretButtonsDisguiseAndCrabEggSafeEmergencyButton() {
        List<RegistryEntry<Block>> beehives = List.of(
                FriendsAndFoesBlocks.ACACIA_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.BAMBOO_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.BIRCH_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.CHERRY_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.CRIMSON_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.DARK_OAK_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.JUNGLE_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.MANGROVE_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.SPRUCE_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.WARPED_BEEHIVE_SECRET_BUTTON
        );
        for (RegistryEntry<Block> entry : beehives) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertInstanceOf(PlankSecretButton.class, block, "Expected PlankSecretButton for " + entry.getId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block));
            assertNull(BlockRenderLayerHelper.classify(block), "Beehive secret button must be opaque: " + entry.getId());
        }

        Block crabEggButton = TestBlockFactory.constructCompatTestBlock(
                FriendsAndFoesBlocks.CRAB_EGG_SAFE_EMERGENCY_BUTTON
        );
        assertInstanceOf(CrabEggSafeEmergencyButton.class, crabEggButton);
        assertInstanceOf(SafeEmergencyButton.class, crabEggButton);
        assertEquals(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, BlockRenderLayerHelper.classify(crabEggButton));

        for (RegistryEntry<Block> rodEntry : List.of(
                FriendsAndFoesBlocks.EXPOSED_LIGHTNING_ROD_BUTTON,
                FriendsAndFoesBlocks.WEATHERED_LIGHTNING_ROD_BUTTON,
                FriendsAndFoesBlocks.OXIDIZED_LIGHTNING_ROD_BUTTON
        )) {
            Block rodBlock = TestBlockFactory.constructCompatTestBlock(rodEntry);
            assertInstanceOf(CopperRodButton.class, rodBlock);
            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(rodBlock));
        }
    }

    @Test
    void testCopperGolemCopperButtonsTagsAreNonReplacingAndOptional() throws IOException {
        Path dataRoot = resolveDataRoot();
        for (String kind : List.of("block", "item")) {
            Path tagPath = dataRoot.resolve("friendsandfoes/tags/" + kind + "/copper_buttons.json");
            assertTrue(Files.isRegularFile(tagPath), "Missing Copper Golem tag: " + tagPath);
            JsonObject root = JsonParser.parseString(Files.readString(tagPath, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertFalse(root.get("replace").getAsBoolean(), "Tag must set replace=false: " + tagPath);

            JsonArray values = root.getAsJsonArray("values");
            Map<String, Boolean> entries = new LinkedHashMap<>();
            for (JsonElement element : values) {
                JsonObject obj = element.getAsJsonObject();
                entries.put(obj.get("id").getAsString(), obj.get("required").getAsBoolean());
            }
            for (String expectedId : List.of(
                    "#infinitybuttons:copper_buttons",
                    "#infinitybuttons:copper_large_buttons",
                    "infinitybuttons:exposed_lightning_rod_button",
                    "infinitybuttons:weathered_lightning_rod_button",
                    "infinitybuttons:oxidized_lightning_rod_button"
            )) {
                assertTrue(entries.containsKey(expectedId), "Missing " + expectedId + " in " + tagPath);
                assertFalse(entries.get(expectedId), expectedId + " must have required=false in " + tagPath);
            }
        }
    }

    @Test
    void testCrabEggInnerTextureResolutionAndMissingSpriteFallback() {
        Block crabEggButton = TestBlockFactory.constructCompatTestBlock(
                FriendsAndFoesBlocks.CRAB_EGG_SAFE_EMERGENCY_BUTTON
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("friendsandfoes", "block/crab_egg"),
                SafeEmergencyButtonArticulatedRenderer.resolveButtonTextureId(crabEggButton),
                "CrabEggSafeEmergencyButton must resolve to friendsandfoes:block/crab_egg"
        );

        Block redSafeButton = TestBlockFactory.constructTestBlock(
                InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON::get
        );
        assertNull(((SafeEmergencyButton) redSafeButton).getInnerButtonTextureId());
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("infinitybuttons", "block/emergency_buttons/red"),
                SafeEmergencyButtonArticulatedRenderer.resolveButtonTextureId(
                        InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.getId()
                ),
                "Vanilla SafeEmergencyButton texture resolution must remain unchanged"
        );

        // MissingTextureAtlasSprite must be detected and converted to null so fallback triggers
        TextureAtlasSprite missingSprite = allocateSpriteWithName(MissingTextureAtlasSprite.getLocation());
        TextureAtlasSprite validSprite = allocateSpriteWithName(
                ResourceLocation.fromNamespaceAndPath("friendsandfoes", "block/crab_egg")
        );
        assertTrue(SafeEmergencyButtonArticulatedRenderer.isMissingSprite(null));
        assertTrue(SafeEmergencyButtonArticulatedRenderer.isMissingSprite(missingSprite));
        assertFalse(SafeEmergencyButtonArticulatedRenderer.isMissingSprite(validSprite));

        Function<ResourceLocation, PixelBoxRenderer.UvMapper> atlasLookup =
                SafeEmergencyButtonArticulatedRenderer.createAtlasUvLookup(location ->
                        CrabEggSafeEmergencyButton.INNER_BUTTON_TEXTURE.equals(location) ? missingSprite : validSprite
                );
        assertNull(
                atlasLookup.apply(CrabEggSafeEmergencyButton.INNER_BUTTON_TEXTURE),
                "Missing sprite lookup must return null"
        );
        assertNotNull(
                atlasLookup.apply(SafeEmergencyButtonArticulatedRenderer.SMOOTH_STONE_TEXTURE),
                "Valid sprite lookup must return non-null UvMapper"
        );

        SafeEmergencyButtonArticulatedRenderer renderer = new SafeEmergencyButtonArticulatedRenderer();
        BlockState crabState = crabEggButton.defaultBlockState();
        ClientButtonAnimationManager.AnimationEntry entry = ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                Level.OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED", "OPEN", 0.0f, 1.0f, 100L, 8, EasingCurves.EasingType.EASE_OUT_BACK
        );
        try {
            MultiBufferSource emptyBuffers = renderType -> createVertexCountingConsumer(new AtomicInteger());
            ArticulatedButtonRenderer.ArticulatedRenderContext context =
                    new ArticulatedButtonRenderer.ArticulatedRenderContext(
                            null, BlockPos.ZERO, crabState, entry, 0.5f, 0.5f, 0.5f,
                            new PoseStack(), emptyBuffers, 240, OverlayTexture.NO_OVERLAY, RenderType.translucent()
                    );
            AtomicInteger fallbackCalls = new AtomicInteger();
            Set<RenderType> opaqueTypes = new LinkedHashSet<>();
            renderer.renderForPass(
                    context, ClientButtonAnimationRenderer.RenderPass.OPAQUE,
                    opaqueTypes, atlasLookup, fallbackCalls::incrementAndGet
            );
            assertTrue(opaqueTypes.isEmpty(), "Missing sprite must not emit solid geometry in OPAQUE pass");
            assertEquals(0, fallbackCalls.get(), "Fallback must not run in OPAQUE pass");

            Set<RenderType> translucentTypes = new LinkedHashSet<>();
            renderer.renderForPass(
                    context, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT,
                    translucentTypes, atlasLookup, fallbackCalls::incrementAndGet
            );
            assertEquals(Set.of(Sheets.translucentItemSheet()), translucentTypes);
            assertEquals(1, fallbackCalls.get(), "Missing sprite must trigger static fallback in TRANSLUCENT pass");
        } finally {
            ClientButtonAnimationManager.INSTANCE.clearAll();
        }
    }

    @Test
    void testCrabEggSafeEmergencyButtonPressedLightLevel() {
        Block crabEggButton = TestBlockFactory.constructCompatTestBlock(
                FriendsAndFoesBlocks.CRAB_EGG_SAFE_EMERGENCY_BUTTON
        );
        BlockState closed = crabEggButton.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.CLOSED);
        BlockState open = crabEggButton.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.OPEN);
        BlockState pressed = crabEggButton.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.PRESSED);

        assertEquals(0, closed.getLightEmission(), "CLOSED crab egg button must not emit light");
        assertEquals(0, open.getLightEmission(), "OPEN crab egg button must not emit light");
        assertEquals(
                InfinityButtonsBlocks.EMERGENCY_PRESSED_LIGHT_LEVEL,
                pressed.getLightEmission(),
                "PRESSED crab egg button must emit EMERGENCY_PRESSED_LIGHT_LEVEL"
        );
    }

    @Test
    void testCrabEggSafeEmergencyButtonPrimaryAndReleaseSoundContract(@TempDir Path tempDir) throws Exception {
        Block crabEggButton = TestBlockFactory.constructCompatTestBlock(
                FriendsAndFoesBlocks.CRAB_EGG_SAFE_EMERGENCY_BUTTON
        );
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        List<RecordedSound> pressSounds = invokeSoundMethod(crabEggButton, "playPrimaryClickSound", true, true);
        assertEquals(1, pressSounds.size(), "Press must play exactly one primary sound");
        assertSame(FriendsAndFoesSoundHelper.crabEggCrackSound(), pressSounds.get(0).sound());
        assertEquals(1.0f, pressSounds.get(0).volume(), EPSILON, "Press volume must be 1.0f");
        assertEquals(1.08f, pressSounds.get(0).pitch(), EPSILON, "Press pitch must be 1.08f");

        List<RecordedSound> releaseSounds = invokeSoundMethod(crabEggButton, "playClickSound", true, false);
        assertEquals(1, releaseSounds.size(), "Release must play one primary sound when enhanced sounds disabled");
        assertSame(FriendsAndFoesSoundHelper.crabEggCrackSound(), releaseSounds.get(0).sound());
        assertEquals(1.0f, releaseSounds.get(0).volume(), EPSILON, "Release volume must be 1.0f");
        assertEquals(0.92f, releaseSounds.get(0).pitch(), EPSILON, "Release pitch must be 0.92f");
    }

    @Test
    void testCopperRodButtonVolumeOxidationPitchAndEnhancedSounds(@TempDir Path tempDir) throws Exception {
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        float previousPressPitch = Float.MAX_VALUE;
        float previousReleasePitch = Float.MAX_VALUE;
        for (CopperRodButton.Variant variant : CopperRodButton.Variant.values()) {
            CopperRodButton rodButton = TestBlockFactory.constructTestBlock(() -> new CopperRodButton(variant));
            float expectedPressPitch = variant.basePitch();
            float expectedReleasePitch = Math.max(0.55f, variant.basePitch() - 0.14f);

            List<RecordedSound> pressSounds = invokeSoundMethod(rodButton, "playPrimaryClickSound", true, true);
            assertEquals(1, pressSounds.size(), "Press must play primary sound for " + variant);
            assertSame(FriendsAndFoesSoundHelper.copperGolemSpinSound(), pressSounds.get(0).sound());
            assertEquals(
                    ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                    pressSounds.get(0).volume(),
                    EPSILON,
                    "Press volume must be DEFAULT_CLICK_VOLUME for " + variant
            );
            assertEquals(expectedPressPitch, pressSounds.get(0).pitch(), EPSILON);
            assertTrue(expectedPressPitch < previousPressPitch, "Press pitch must decrease with oxidation");
            previousPressPitch = expectedPressPitch;

            List<RecordedSound> releaseSounds = invokeSoundMethod(rodButton, "playClickSound", true, false);
            assertEquals(1, releaseSounds.size(), "Release must play primary sound when enhanced disabled for " + variant);
            assertSame(FriendsAndFoesSoundHelper.copperGolemOxidationSound(), releaseSounds.get(0).sound());
            assertEquals(
                    ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                    releaseSounds.get(0).volume(),
                    EPSILON,
                    "Release volume must be DEFAULT_CLICK_VOLUME for " + variant
            );
            assertEquals(expectedReleasePitch, releaseSounds.get(0).pitch(), EPSILON);
            assertTrue(expectedReleasePitch < previousReleasePitch, "Release pitch must decrease with oxidation");
            previousReleasePitch = expectedReleasePitch;
        }

        // Enable enhanced sounds and verify playAdditionalClientEnhancedSounds dispatches Copper Golem accents
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        for (CopperRodButton.Variant variant : CopperRodButton.Variant.values()) {
            CopperRodButton rodButton = TestBlockFactory.constructTestBlock(() -> new CopperRodButton(variant));
            SoundEvent expectedAccent = variant == CopperRodButton.Variant.EXPOSED
                    ? FriendsAndFoesSoundHelper.copperGolemRepairSound()
                    : FriendsAndFoesSoundHelper.copperGolemOxidationSound();

            List<RecordedSound> clientEnhancedPress = new ArrayList<>();
            LevelAccessor clientLevel = createSoundRecordingLevel(
                    true, RandomSource.create(2026L), rodButton.defaultBlockState(), clientEnhancedPress
            );
            rodButton.playAdditionalClientEnhancedSounds(
                    clientLevel, BlockPos.ZERO, rodButton.defaultBlockState(), true
            );
            assertEquals(1, clientEnhancedPress.size(), "Enhanced client press must play Copper Golem accent for " + variant);
            assertSame(expectedAccent, clientEnhancedPress.get(0).sound());
            assertEquals(0.35f, clientEnhancedPress.get(0).volume(), EPSILON);

            List<RecordedSound> clientEnhancedRelease = new ArrayList<>();
            LevelAccessor releaseLevel = createSoundRecordingLevel(
                    true, RandomSource.create(2026L), rodButton.defaultBlockState(), clientEnhancedRelease
            );
            rodButton.playAdditionalClientEnhancedSounds(
                    releaseLevel, BlockPos.ZERO, rodButton.defaultBlockState(), false
            );
            assertTrue(clientEnhancedRelease.isEmpty(), "Enhanced client release must not play press accent for " + variant);
        }
    }

    @Test
    void testCopperRodStemOmitsCoplanarTopAndBottomCaps() {
        PixelBoxRenderer.BoxFaceUvs stemUvs = CopperRodBlockEntityRenderer.STEM_FACE_UVS;
        assertNull(stemUvs.up(), "Copper rod stem must omit top face coplanar with tip bottom");
        assertNull(stemUvs.down(), "Copper rod stem must omit bottom face coplanar with base top");
        assertNotNull(stemUvs.north());
        assertNotNull(stemUvs.south());
        assertNotNull(stemUvs.west());
        assertNotNull(stemUvs.east());

        AtomicInteger uvCount = new AtomicInteger();
        VertexConsumer consumer = createVertexCountingConsumer(uvCount);
        PixelBoxRenderer.UvMapper linearMapper = new PixelBoxRenderer.UvMapper() {
            @Override
            public float getU(float uPx) {
                return uPx / 16.0f;
            }

            @Override
            public float getV(float vPx) {
                return vPx / 16.0f;
            }
        };
        PixelBoxRenderer.renderBox(
                new PoseStack().last(),
                consumer,
                linearMapper,
                7.0f, 2.0f, 7.0f,
                9.0f, 4.5f, 9.0f,
                stemUvs,
                255, 255, 255, 255,
                240, OverlayTexture.NO_OVERLAY,
                true
        );
        assertEquals(16, uvCount.get(), "Stem sides-only box must emit exactly 4 faces x 4 vertices = 16 vertices");
    }

    private record RecordedSound(SoundEvent sound, float volume, float pitch) {
    }

    private static List<RecordedSound> invokeSoundMethod(
            Block block,
            String methodName,
            boolean clientSide,
            boolean pressed
    ) throws Exception {
        List<RecordedSound> recorded = new ArrayList<>();
        LevelAccessor level = createSoundRecordingLevel(
                clientSide,
                RandomSource.create(2026L),
                block.defaultBlockState(),
                recorded
        );
        Method method = findSoundMethod(block.getClass(), methodName);
        method.setAccessible(true);
        method.invoke(block, null, level, BlockPos.ZERO, pressed);
        return recorded;
    }

    private static Method findSoundMethod(Class<?> type, String methodName) throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredMethod(
                        methodName,
                        Player.class,
                        LevelAccessor.class,
                        BlockPos.class,
                        boolean.class
                );
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(methodName + " not found on " + type.getName());
    }

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            RandomSource random,
            BlockState blockState,
            List<RecordedSound> recorded
    ) {
        return (LevelAccessor) Proxy.newProxyInstance(
                LevelAccessor.class.getClassLoader(),
                new Class<?>[]{LevelAccessor.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("isClientSide".equals(name)) {
                        return clientSide;
                    }
                    if ("getRandom".equals(name)) {
                        return random;
                    }
                    if ("getBlockState".equals(name)) {
                        return blockState;
                    }
                    if ("playSound".equals(name) && args != null && args.length == 6
                            && args[2] instanceof SoundEvent sound) {
                        recorded.add(new RecordedSound(sound, (Float) args[4], (Float) args[5]));
                        return null;
                    }
                    throw new UnsupportedOperationException("Unexpected LevelAccessor call: " + name);
                }
        );
    }

    private static VertexConsumer createVertexCountingConsumer(AtomicInteger uvCount) {
        return (VertexConsumer) Proxy.newProxyInstance(
                VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class},
                (proxy, method, args) -> {
                    if ("setUv".equals(method.getName()) && args != null && args.length == 2) {
                        uvCount.incrementAndGet();
                    }
                    return proxy;
                }
        );
    }

    private static TextureAtlasSprite allocateSpriteWithName(ResourceLocation spriteName) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);

            SpriteContents contents = (SpriteContents) allocateInstance.invoke(unsafe, SpriteContents.class);
            boolean setName = false;
            for (Field field : SpriteContents.class.getDeclaredFields()) {
                if (field.getType() == ResourceLocation.class) {
                    field.setAccessible(true);
                    field.set(contents, spriteName);
                    setName = true;
                    break;
                }
            }
            if (!setName) {
                throw new IllegalStateException("Could not locate ResourceLocation field on SpriteContents");
            }

            TextureAtlasSprite sprite = (TextureAtlasSprite) allocateInstance.invoke(unsafe, TextureAtlasSprite.class);
            boolean setContents = false;
            for (Field field : TextureAtlasSprite.class.getDeclaredFields()) {
                if (field.getType() == SpriteContents.class) {
                    field.setAccessible(true);
                    field.set(sprite, contents);
                    setContents = true;
                    break;
                }
            }
            if (!setContents) {
                throw new IllegalStateException("Could not locate SpriteContents field on TextureAtlasSprite");
            }
            return sprite;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate TextureAtlasSprite for test", e);
        }
    }

    private static Path resolveDataRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources/data");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources/data");
    }
}
