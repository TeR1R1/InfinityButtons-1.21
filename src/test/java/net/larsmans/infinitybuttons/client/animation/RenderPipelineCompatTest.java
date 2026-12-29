package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Sodium/Embeddium/Iris render pipeline compatibility:
 * 1. Hardened {@code SectionCompilerAnimationMixin} ({@code require = 0}, no fragile {@code @Local(ordinal = 2)},
 *    {@link SectionPos} bounds validation).
 * 2. {@link ClientRenderPipelineCompat} mod detection, {@link StaticBlockHidingBackend} SPI, and runtime fallback.
 * 3. Degraded mode skipping zero-{@code BlockEntity} animation registration and {@code setBlocksDirty}
 *    while preserving {@link ClientAlarmPulseManager} emergency alarm pulses.
 * 4. Dual-stage {@link ClientButtonAnimationRenderer.RenderPass} filtering, zero-allocation idle frames,
 *    and NeoForge/Fabric stage & batch-flushing contracts.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class RenderPipelineCompatTest {

    @BeforeEach
    void setUp() {
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientAlarmPulseManager.INSTANCE.clearAll();
        ClientRenderPipelineCompat.resetForTesting();
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientAlarmPulseManager.INSTANCE.clearAll();
        ClientRenderPipelineCompat.resetForTesting();
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testSectionCompilerMixinUsesRequireZeroAndNoFragileLocalOrdinal() throws IOException {
        Path repoRoot = resolveRepoRoot();
        String mixinSource = Files.readString(
                repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/mixin/client/SectionCompilerAnimationMixin.java"),
                StandardCharsets.UTF_8
        );

        assertTrue(mixinSource.contains("require = 0"),
                "SectionCompilerAnimationMixin must declare require = 0 to override defaultRequire = 1");
        assertFalse(mixinSource.contains("@Local(ordinal = 2)"),
                "SectionCompilerAnimationMixin must not rely on fragile @Local(ordinal = 2) BlockPos index");
        assertTrue(mixinSource.contains("isPosWithinSection"),
                "SectionCompilerAnimationMixin must validate captured coordinates against SectionPos");
        assertTrue(mixinSource.contains("onVanillaSectionCompilerHookObserved"),
                "SectionCompilerAnimationMixin must record runtime observation status");

        ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                "net.larsmans.infinitybuttons.mixin.client.SectionCompilerAnimationMixin"
        );
        assertFalse(pool.findReferencesContaining("isPosWithinSection").isEmpty(),
                "Compiled SectionCompilerAnimationMixin must reference isPosWithinSection");
        assertFalse(pool.findReferencesContaining("onVanillaSectionCompilerHookObserved").isEmpty(),
                "Compiled SectionCompilerAnimationMixin must reference onVanillaSectionCompilerHookObserved");
    }

    @Test
    void testSectionPosBoundsValidationHandlesPositiveNegativeAndOutOfBoundsCoordinates() {
        SectionPos positiveSection = SectionPos.of(1, 4, 2); // [16..31, 64..79, 32..47]
        assertTrue(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, new BlockPos(16, 64, 32)));
        assertTrue(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, new BlockPos(31, 79, 47)));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, new BlockPos(15, 64, 32)));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, new BlockPos(32, 64, 32)));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, new BlockPos(16, 80, 32)));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, new BlockPos(16, 64, 48)));

        SectionPos negativeSection = SectionPos.of(-1, -1, -2); // [-16..-1, -16..-1, -32..-17]
        assertTrue(ClientButtonAnimationRenderer.isPosWithinSection(negativeSection, new BlockPos(-16, -16, -32)));
        assertTrue(ClientButtonAnimationRenderer.isPosWithinSection(negativeSection, new BlockPos(-1, -1, -17)));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(negativeSection, new BlockPos(0, -1, -17)));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(negativeSection, new BlockPos(-17, -1, -17)));

        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(null, BlockPos.ZERO));
        assertFalse(ClientButtonAnimationRenderer.isPosWithinSection(positiveSection, null));
    }

    @Test
    void testShouldHideStaticBlockModelEnforcesSectionBoundsAndBackendCapability() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 11L);
        BlockPos pos = new BlockPos(20, 68, 36);
        SectionPos matchingSection = SectionPos.of(pos);
        SectionPos wrongSection = SectionPos.of(matchingSection.x() + 1, matchingSection.y(), matchingSection.z());
        BlockState state = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().defaultBlockState();

        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                Level.OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 100L, 5, EasingCurves.EasingType.EASE_OUT_CUBIC
        );

        // Wrong SectionPos must never hide the block
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(level, wrongSection, pos, state));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE,
                ClientButtonAnimationManager.INSTANCE.getChunkSyncState(Level.OVERWORLD, pos));

        // Degraded backend must never hide the block
        ClientRenderPipelineCompat.registerStaticBlockHidingBackend(
                new ClientRenderPipelineCompat.DegradedStaticBlockHidingBackend("sodium")
        );
        assertFalse(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(level, matchingSection, pos, state));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE,
                ClientButtonAnimationManager.INSTANCE.getChunkSyncState(Level.OVERWORLD, pos));

        // Vanilla backend with matching SectionPos hides the block and advances to HIDDEN_IN_CHUNK
        ClientRenderPipelineCompat.clearRegisteredCustomBackend();
        assertTrue(ClientButtonAnimationRenderer.shouldHideStaticBlockModel(level, matchingSection, pos, state));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                ClientButtonAnimationManager.INSTANCE.getChunkSyncState(Level.OVERWORLD, pos));
    }

    @Test
    void testRenderPipelineCompatDetectsSodiumEmbeddiumRubidiumIrisAndSupportsCustomSpi() {
        assertEquals("sodium", ClientRenderPipelineCompat.detectCustomSectionCompilerModId("sodium"::equals));
        assertEquals("embeddium", ClientRenderPipelineCompat.detectCustomSectionCompilerModId("embeddium"::equals));
        assertEquals("rubidium", ClientRenderPipelineCompat.detectCustomSectionCompilerModId("rubidium"::equals));
        assertNull(ClientRenderPipelineCompat.detectCustomSectionCompilerModId("iris"::equals));

        assertTrue(ClientRenderPipelineCompat.hasCustomSectionCompilerMod("sodium"::equals));
        assertTrue(ClientRenderPipelineCompat.hasCustomSectionCompilerMod("embeddium"::equals));
        assertFalse(ClientRenderPipelineCompat.hasCustomSectionCompilerMod(ignored -> false));

        assertTrue(ClientRenderPipelineCompat.isShaderModLoaded("iris"::equals));
        assertTrue(ClientRenderPipelineCompat.isShaderModLoaded("oculus"::equals));
        assertFalse(ClientRenderPipelineCompat.isShaderModLoaded("sodium"::equals));

        StaticBlockHidingBackend sodiumBackend = ClientRenderPipelineCompat.createDefaultBackend("sodium"::equals);
        assertFalse(sodiumBackend.supportsStaticBlockHiding());
        assertTrue(sodiumBackend.id().contains("sodium"));

        AtomicInteger dirtyDispatches = new AtomicInteger(0);
        StaticBlockHidingBackend vanillaBackend = ClientRenderPipelineCompat.createDefaultBackend(
                ignored -> false,
                (dim, pos) -> {
                    dirtyDispatches.incrementAndGet();
                    return true;
                }
        );
        assertTrue(vanillaBackend.supportsStaticBlockHiding());
        assertEquals(ClientRenderPipelineCompat.VANILLA_BACKEND_ID, vanillaBackend.id());
        assertTrue(vanillaBackend.requestBlockVisibilityUpdate("minecraft:overworld", BlockPos.ZERO, true));
        assertEquals(1, dirtyDispatches.get());

        // Custom SPI registration overrides default backend
        StaticBlockHidingBackend customSpi = new StaticBlockHidingBackend() {
            @Override
            public String id() {
                return "custom-sodium-plugin";
            }

            @Override
            public boolean supportsStaticBlockHiding() {
                return true;
            }

            @Override
            public boolean requestBlockVisibilityUpdate(String dimensionId, BlockPos pos, boolean hidden) {
                return true;
            }
        };
        ClientRenderPipelineCompat.setDefaultBackendForTesting(sodiumBackend);
        assertFalse(ClientRenderPipelineCompat.isStaticBlockHidingSupported());
        ClientRenderPipelineCompat.registerStaticBlockHidingBackend(customSpi);
        assertSame(customSpi, ClientRenderPipelineCompat.getActiveBackend());
        assertTrue(ClientRenderPipelineCompat.isStaticBlockHidingSupported());
        ClientRenderPipelineCompat.clearRegisteredCustomBackend();
        assertSame(sodiumBackend, ClientRenderPipelineCompat.getActiveBackend());
    }

    @Test
    void testVanillaBackendAutomaticallyFallsBackWhenMixinNeverObserved() {
        AtomicInteger dirtyCalls = new AtomicInteger(0);
        ClientRenderPipelineCompat.VanillaSectionCompilerBackend backend =
                new ClientRenderPipelineCompat.VanillaSectionCompilerBackend((dim, pos) -> {
                    dirtyCalls.incrementAndGet();
                    return true;
                });

        assertTrue(backend.supportsStaticBlockHiding());
        assertFalse(backend.isMixinHookObserved());
        assertFalse(backend.isRuntimeFallbackActive());

        // Pending hide expires without ever seeing SectionCompilerAnimationMixin -> fallback activates
        backend.onPendingHideExpiredWithoutConfirmation();
        assertTrue(backend.isRuntimeFallbackActive());
        assertFalse(backend.supportsStaticBlockHiding());
        assertFalse(backend.requestBlockVisibilityUpdate("minecraft:overworld", BlockPos.ZERO, true));
        assertEquals(0, dirtyCalls.get(), "Fallback must short-circuit setBlocksDirty");

        // If mixin is observed later, full support is restored
        backend.onVanillaSectionCompilerHookObserved();
        assertTrue(backend.isMixinHookObserved());
        assertFalse(backend.isRuntimeFallbackActive());
        assertTrue(backend.supportsStaticBlockHiding());
        assertTrue(backend.requestBlockVisibilityUpdate("minecraft:overworld", BlockPos.ZERO, true));
        assertEquals(1, dirtyCalls.get());
    }

    @Test
    void testDegradedBackendSkipsAnimationRegistrationAndDirtyingWhileKeepingEmergencyAlarmPulses() {
        AtomicInteger dirtyCalls = new AtomicInteger(0);
        StaticBlockHidingBackend degradedBackend = ClientRenderPipelineCompat.createDefaultBackend(
                "sodium"::equals,
                (dim, pos) -> {
                    dirtyCalls.incrementAndGet();
                    return true;
                }
        );
        assertFalse(degradedBackend.supportsStaticBlockHiding(),
                "Sodium default backend must disable static block hiding");
        ClientRenderPipelineCompat.setDefaultBackendForTesting(degradedBackend);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        // 1. Standard wooden button: no animation entry, no alarm pulse
        BlockPos oakPos = new BlockPos(1, 64, 1);
        Block oak = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get();
        BlockState oakIdle = oak.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState oakPressed = oakIdle.setValue(AbstractButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, oakPos, oakIdle, oakPressed);
        assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());

        // 2. EmergencyButton: no animation entry, but alarm pulse MUST fire on press (not on release)
        BlockPos emPos = new BlockPos(2, 64, 1);
        Block emBlock = InfinityButtonsBlocks.WHITE_EMERGENCY_BUTTON.get();
        BlockState emIdle = emBlock.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState emPressed = emIdle.setValue(AbstractButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, emPos, emIdle, emPressed);
        assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount(),
                "Degraded backend must not register zero-BlockEntity animations");
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, emPos),
                "EmergencyButton alarm pulse must still trigger under degraded backend");

        ClientAlarmPulseManager.INSTANCE.clearAll();
        ClientButtonAnimationObserver.onBlockStateChanged(level, emPos, emPressed, emIdle);
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount(),
                "EmergencyButton release must not trigger a new alarm pulse");

        // 3. SafeEmergencyButton: cover open/close -> no pulse; OPEN -> PRESSED -> pulse fires; no animation entry
        BlockPos safePos = new BlockPos(3, 64, 1);
        Block safeBlock = InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get();
        BlockState closed = safeBlock.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.CLOSED);
        BlockState open = safeBlock.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.OPEN);
        BlockState pressed = safeBlock.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.PRESSED);

        ClientButtonAnimationObserver.onBlockStateChanged(level, safePos, closed, open);
        assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());

        ClientButtonAnimationObserver.onBlockStateChanged(level, safePos, open, pressed);
        assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, safePos),
                "SafeEmergencyButton alarm pulse must still trigger under degraded backend");

        // 4. markSectionDirtyForAnimation must short-circuit without dispatching setBlocksDirty
        assertFalse(ClientButtonAnimationRenderer.markSectionDirtyForAnimation("minecraft:overworld", oakPos, true));
        assertEquals(0, dirtyCalls.get());
    }

    @Test
    void testRenderPassClassificationAndDualStageFilteringWithAlarmPulses() {
        // RenderLayer classification
        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                (BlockRenderLayerHelper.RenderLayer) null, ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertFalse(ClientButtonAnimationRenderer.matchesRenderPass(
                (BlockRenderLayerHelper.RenderLayer) null, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT));

        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                BlockRenderLayerHelper.RenderLayer.CUTOUT, ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertFalse(ClientButtonAnimationRenderer.matchesRenderPass(
                BlockRenderLayerHelper.RenderLayer.CUTOUT, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT));

        assertFalse(ClientButtonAnimationRenderer.matchesRenderPass(
                BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT));

        // RenderType classification
        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                RenderType.solid(), ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                RenderType.cutout(), ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                RenderType.cutoutMipped(), ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertFalse(ClientButtonAnimationRenderer.matchesRenderPass(
                RenderType.translucent(), ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertTrue(ClientButtonAnimationRenderer.matchesRenderPass(
                RenderType.translucent(), ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT));

        // Idle frames return empty set without requesting any buffer
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 7L);
        PoseStack poseStack = new PoseStack();
        Camera camera = new Camera();
        RecordingBufferSource buffers = new RecordingBufferSource();

        Set<RenderType> idleOpaque = ClientButtonAnimationRenderer.renderOpaque(level, poseStack, buffers, camera, 0.5f);
        Set<RenderType> idleTranslucent = ClientButtonAnimationRenderer.renderTranslucent(
                level, poseStack, buffers, camera, 0.5f);
        assertTrue(idleOpaque.isEmpty(), "Idle opaque pass must return empty RenderType set");
        assertTrue(idleTranslucent.isEmpty(), "Idle translucent pass must return empty RenderType set");
        assertTrue(buffers.requestedTypes().isEmpty(), "Idle passes must not touch MultiBufferSource");

        // SafeEmergencyButton participates in BOTH OPAQUE (base + inner button -> solidBlockSheet)
        // and TRANSLUCENT (hinged glass cover -> translucentItemSheet)
        BlockPos safePos = new BlockPos(0, 0, 2);
        BlockState safeState = InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get().defaultBlockState();
        level.setBlockState(safePos, safeState);
        ClientButtonAnimationManager.AnimationEntry safeEntry = ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                Level.OVERWORLD, safePos, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED", "OPEN", 0.0f, 1.0f, 100L, 8, EasingCurves.EasingType.EASE_OUT_BACK
        );
        assertTrue(ClientButtonAnimationManager.INSTANCE.onSectionCompilerCheck(Level.OVERWORLD, safePos));

        SafeEmergencyButtonArticulatedRenderer safeRenderer =
                (SafeEmergencyButtonArticulatedRenderer) ClientButtonAnimationRenderer.findArticulatedRenderer(safeState);
        assertNotNull(safeRenderer);
        assertTrue(safeRenderer.supportsRenderPass(safeState, ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertTrue(safeRenderer.supportsRenderPass(safeState, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT));

        PixelBoxRenderer.UvMapper unitUv = new PixelBoxRenderer.UvMapper() {
            @Override
            public float getU(float uPx) {
                return uPx / 16.0f;
            }

            @Override
            public float getV(float vPx) {
                return vPx / 16.0f;
            }
        };
        ArticulatedButtonRenderer.ArticulatedRenderContext safeContext =
                new ArticulatedButtonRenderer.ArticulatedRenderContext(
                        level, safePos, safeState, safeEntry, 0.5f, 0.5f, 0.5f,
                        poseStack, buffers, 240, OverlayTexture.NO_OVERLAY, RenderType.translucent()
                );

        AtomicInteger fallbackCount = new AtomicInteger();
        Set<RenderType> safeOpaqueTypes = new LinkedHashSet<>();
        safeRenderer.renderForPass(
                safeContext, ClientButtonAnimationRenderer.RenderPass.OPAQUE,
                safeOpaqueTypes, ignored -> unitUv, fallbackCount::incrementAndGet
        );
        assertEquals(Set.of(Sheets.solidBlockSheet()), safeOpaqueTypes,
                "SafeEmergencyButton OPAQUE pass must report only solidBlockSheet");
        assertEquals(List.of(Sheets.solidBlockSheet()), buffers.requestedTypes(),
                "SafeEmergencyButton OPAQUE pass must write only to solidBlockSheet");
        assertEquals(0, fallbackCount.get());

        buffers.requestedTypes().clear();
        Set<RenderType> safeTranslucentTypes = new LinkedHashSet<>();
        safeRenderer.renderForPass(
                safeContext, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT,
                safeTranslucentTypes, ignored -> unitUv, fallbackCount::incrementAndGet
        );
        assertEquals(Set.of(Sheets.translucentItemSheet()), safeTranslucentTypes,
                "SafeEmergencyButton TRANSLUCENT pass must report only translucentItemSheet");
        assertEquals(List.of(Sheets.translucentItemSheet()), buffers.requestedTypes(),
                "SafeEmergencyButton TRANSLUCENT pass must write only to translucentItemSheet");
        assertEquals(0, fallbackCount.get());

        // Missing sprites must trigger static fallback strictly once (in TRANSLUCENT only, never in OPAQUE)
        buffers.requestedTypes().clear();
        Set<RenderType> missingOpaqueTypes = new LinkedHashSet<>();
        safeRenderer.renderForPass(
                safeContext, ClientButtonAnimationRenderer.RenderPass.OPAQUE,
                missingOpaqueTypes, ignored -> null, fallbackCount::incrementAndGet
        );
        assertTrue(missingOpaqueTypes.isEmpty(), "Missing-sprite OPAQUE pass must not emit or report any RenderType");
        assertEquals(0, fallbackCount.get(), "Missing-sprite OPAQUE pass must not invoke static fallback");

        Set<RenderType> missingTranslucentTypes = new LinkedHashSet<>();
        safeRenderer.renderForPass(
                safeContext, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT,
                missingTranslucentTypes, ignored -> null, fallbackCount::incrementAndGet
        );
        assertEquals(Set.of(Sheets.translucentItemSheet()), missingTranslucentTypes,
                "Missing-sprite TRANSLUCENT pass must report resolved fallback sheet");
        assertEquals(1, fallbackCount.get(), "Missing-sprite fallback must execute strictly once in TRANSLUCENT");
        buffers.requestedTypes().clear();

        // Active opaque button (OakLargeButton) must be skipped during TRANSLUCENT pass
        ClientButtonAnimationManager.INSTANCE.clearAll();
        BlockPos oakPos = new BlockPos(0, 0, 3);
        level.setBlockState(oakPos, InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().defaultBlockState());
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                Level.OVERWORLD, oakPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 100L, 5, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertTrue(ClientButtonAnimationManager.INSTANCE.onSectionCompilerCheck(Level.OVERWORLD, oakPos));

        Set<RenderType> translucentWithOnlyOpaqueButton =
                ClientButtonAnimationRenderer.renderTranslucent(level, poseStack, buffers, camera, 0.5f);
        assertTrue(translucentWithOnlyOpaqueButton.isEmpty(),
                "TRANSLUCENT pass must skip SOLID OakLargeButton");
        assertTrue(buffers.requestedTypes().isEmpty());

        // Alarm pulse renders ONLY in TRANSLUCENT pass and reports RenderType.debugQuads()
        ClientButtonAnimationManager.INSTANCE.clearAll();
        BlockPos pulsePos = new BlockPos(0, 0, 4);
        level.setBlockState(pulsePos, InfinityButtonsBlocks.WHITE_EMERGENCY_BUTTON.get().defaultBlockState());
        ClientAlarmPulseManager.INSTANCE.triggerPulse(Level.OVERWORLD, pulsePos, 100L);

        Set<RenderType> opaqueWithPulse =
                ClientButtonAnimationRenderer.renderOpaque(level, poseStack, buffers, camera, 0.5f);
        assertTrue(opaqueWithPulse.isEmpty(), "OPAQUE pass must not render alarm pulses");
        assertTrue(buffers.requestedTypes().isEmpty());

        Set<RenderType> translucentWithPulse =
                ClientButtonAnimationRenderer.renderTranslucent(level, poseStack, buffers, camera, 0.5f);
        assertEquals(Set.of(RenderType.debugQuads()), translucentWithPulse,
                "TRANSLUCENT pass must render alarm pulses and report RenderType.debugQuads()");
        assertEquals(List.of(RenderType.debugQuads()), buffers.requestedTypes());
    }

    @Test
    void testSafeEmergencyButtonCollectsSolidBeforeTranslucentAndFlushOrderIsPreserved() {
        BlockState safeState = InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get().defaultBlockState();
        ArticulatedButtonRenderer safeRenderer = ClientButtonAnimationRenderer.findArticulatedRenderer(safeState);
        assertNotNull(safeRenderer, "Expected SafeEmergencyButtonArticulatedRenderer");

        // 1. SafeEmergencyButton splits OPAQUE (solidBlockSheet) and TRANSLUCENT (translucentItemSheet)
        assertTrue(safeRenderer.supportsRenderPass(safeState, ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertTrue(safeRenderer.supportsRenderPass(safeState, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT));

        List<RenderType> safeOpaqueCollected = new ArrayList<>();
        safeRenderer.collectUsedRenderTypesForPass(
                safeState, RenderType.translucent(), ClientButtonAnimationRenderer.RenderPass.OPAQUE, safeOpaqueCollected
        );
        assertEquals(List.of(Sheets.solidBlockSheet()), safeOpaqueCollected,
                "SafeEmergencyButton OPAQUE pass must collect only solidBlockSheet");

        List<RenderType> safeTranslucentCollected = new ArrayList<>();
        safeRenderer.collectUsedRenderTypesForPass(
                safeState, RenderType.translucent(),
                ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT, safeTranslucentCollected
        );
        assertEquals(List.of(Sheets.translucentItemSheet()), safeTranslucentCollected,
                "SafeEmergencyButton TRANSLUCENT pass must collect only translucentItemSheet");

        // Legacy collectUsedRenderTypes still collects solidBlockSheet strictly before translucentItemSheet
        List<RenderType> safeCollected = new ArrayList<>();
        safeRenderer.collectUsedRenderTypes(safeState, RenderType.translucent(), safeCollected);
        assertEquals(
                List.of(Sheets.solidBlockSheet(), Sheets.translucentItemSheet()),
                safeCollected,
                "SafeEmergencyButton must collect solidBlockSheet before translucentItemSheet"
        );

        // 2. Default ArticulatedButtonRenderer participates only in its declared pass and collects its resolved sheet
        BlockState lanternState = InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState();
        ArticulatedButtonRenderer lanternRenderer = ClientButtonAnimationRenderer.findArticulatedRenderer(lanternState);
        assertNotNull(lanternRenderer, "Expected LanternButtonArticulatedRenderer");
        assertTrue(lanternRenderer.supportsRenderPass(lanternState, ClientButtonAnimationRenderer.RenderPass.OPAQUE));
        assertFalse(lanternRenderer.supportsRenderPass(
                lanternState, ClientButtonAnimationRenderer.RenderPass.TRANSLUCENT
        ));
        List<RenderType> lanternCollected = new ArrayList<>();
        lanternRenderer.collectUsedRenderTypesForPass(
                lanternState, RenderType.cutout(), ClientButtonAnimationRenderer.RenderPass.OPAQUE, lanternCollected
        );
        assertEquals(
                List.of(Sheets.cutoutBlockSheet()),
                lanternCollected,
                "Default ArticulatedButtonRenderer should collect only its resolved sheet"
        );

        // 3. Multi-material frame ordering always places translucentItemSheet after non-translucent sheets,
        //    even when another translucent button registered translucentItemSheet earlier in the same frame
        Set<RenderType> mixedFrame = new LinkedHashSet<>();
        mixedFrame.add(Sheets.translucentItemSheet());
        safeRenderer.collectUsedRenderTypes(safeState, RenderType.translucent(), mixedFrame);
        Set<RenderType> ordered = ClientButtonAnimationRenderer.orderUsedRenderTypesForFlush(mixedFrame);
        assertEquals(
                List.of(Sheets.solidBlockSheet(), Sheets.translucentItemSheet()),
                new ArrayList<>(ordered),
                "Multi-material frame must order solidBlockSheet before translucentItemSheet"
        );

        List<RenderType> flushedTypes = new ArrayList<>();
        MultiBufferSource.BufferSource recordingBufferSource = createRecordingBufferSource(flushedTypes);
        ClientButtonAnimationRenderer.flushUsedRenderTypes(recordingBufferSource, ordered);
        assertEquals(
                List.of(Sheets.solidBlockSheet(), Sheets.translucentItemSheet()),
                flushedTypes,
                "Shared flushUsedRenderTypes must flush solidBlockSheet before translucentItemSheet"
        );
        //? if neoforge {
        flushedTypes.clear();
        net.larsmans.infinitybuttons.InfinityButtonsClient.flushUsedRenderTypes(recordingBufferSource, ordered);
        assertEquals(
                List.of(Sheets.solidBlockSheet(), Sheets.translucentItemSheet()),
                flushedTypes,
                "NeoForge flushUsedRenderTypes must flush solidBlockSheet before translucentItemSheet"
        );
        //?}
    }

    @Test
    void testLoaderClientEntrypointsUseDualStageRenderingAndNoUnconditionalGlobalEndBatch() throws IOException {
        Path repoRoot = resolveRepoRoot();

        // Check shared renderer source for targeted endBatch(renderType) and no global endBatch()
        String sharedRendererSource = Files.readString(
                repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/client/animation/"
                        + "ClientButtonAnimationRenderer.java"),
                StandardCharsets.UTF_8
        );
        assertTrue(sharedRendererSource.contains("batchBufferSource.endBatch(renderType)"),
                "Shared renderer must flush only used RenderTypes via endBatch(renderType)");
        assertFalse(sharedRendererSource.contains("endBatch();"),
                "Shared renderer must never call unconditional global endBatch()");

        // Check NeoForge client source for dual-stage hooks and targeted flushUsedRenderTypes
        String neoforgeClientSource = Files.readString(
                repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/InfinityButtonsClient.java"),
                StandardCharsets.UTF_8
        );
        assertTrue(neoforgeClientSource.contains("RenderLevelStageEvent.Stage.AFTER_ENTITIES"),
                "NeoForge client must listen to AFTER_ENTITIES for opaque button animations");
        assertTrue(neoforgeClientSource.contains("RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS"),
                "NeoForge client must listen to AFTER_TRANSLUCENT_BLOCKS for translucent animations & pulses");
        assertTrue(neoforgeClientSource.contains("ClientButtonAnimationRenderer.renderOpaque"),
                "NeoForge client must invoke renderOpaque");
        assertTrue(neoforgeClientSource.contains("ClientButtonAnimationRenderer.renderTranslucent"),
                "NeoForge client must invoke renderTranslucent");
        assertTrue(neoforgeClientSource.contains("ClientButtonAnimationRenderer.flushUsedRenderTypes"),
                "NeoForge client must delegate targeted flushing to ClientButtonAnimationRenderer.flushUsedRenderTypes");
        assertFalse(neoforgeClientSource.contains("bufferSource.endBatch();"),
                "NeoForge client must never call unconditional global bufferSource.endBatch()");

        // Check Fabric client source for symmetric dual-stage hooks and targeted flushUsedRenderTypes
        String fabricClientSource = Files.readString(
                repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/InfinityButtonsFabricClient.java"),
                StandardCharsets.UTF_8
        );
        assertTrue(fabricClientSource.contains("WorldRenderEvents.AFTER_ENTITIES"),
                "Fabric client must listen to WorldRenderEvents.AFTER_ENTITIES");
        assertTrue(fabricClientSource.contains("WorldRenderEvents.AFTER_TRANSLUCENT"),
                "Fabric client must listen to WorldRenderEvents.AFTER_TRANSLUCENT");
        assertTrue(fabricClientSource.contains("ClientButtonAnimationRenderer.renderOpaque"),
                "Fabric client must invoke renderOpaque");
        assertTrue(fabricClientSource.contains("ClientButtonAnimationRenderer.renderTranslucent"),
                "Fabric client must invoke renderTranslucent");
        assertTrue(fabricClientSource.contains("ClientButtonAnimationRenderer.flushUsedRenderTypes"),
                "Fabric client must flush used RenderTypes via ClientButtonAnimationRenderer.flushUsedRenderTypes");
        assertFalse(fabricClientSource.contains("endBatch();"),
                "Fabric client must never call unconditional global endBatch()");

        // Bytecode verification of shared renderer targeted endBatch(RenderType)
        ConstantPoolSnapshot sharedPool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                ClientButtonAnimationRenderer.class.getName()
        );
        assertFalse(sharedPool.findReferencesContaining("endBatch").isEmpty(),
                "Compiled ClientButtonAnimationRenderer must reference endBatch");
        assertFalse(sharedPool.findReferencesContaining("(Lnet/minecraft/client/renderer/RenderType;)V").isEmpty(),
                "Compiled ClientButtonAnimationRenderer must call endBatch(RenderType)");

        // Behavioral verification of shared per-RenderType batch flushing across both loaders
        List<RenderType> flushedTypes = new ArrayList<>();
        MultiBufferSource.BufferSource recordingBufferSource = createRecordingBufferSource(flushedTypes);
        ClientButtonAnimationRenderer.flushUsedRenderTypes(recordingBufferSource, Set.of());
        ClientButtonAnimationRenderer.flushUsedRenderTypes(recordingBufferSource, null);
        ClientButtonAnimationRenderer.flushUsedRenderTypes(new RecordingBufferSource(), Set.of(RenderType.debugQuads()));
        assertTrue(flushedTypes.isEmpty(), "Idle or non-BufferSource flushUsedRenderTypes must not flush any batch");

        ClientButtonAnimationRenderer.flushUsedRenderTypes(
                recordingBufferSource,
                Set.of(RenderType.debugQuads())
        );
        assertEquals(List.of(RenderType.debugQuads()), flushedTypes,
                "Active flushUsedRenderTypes must flush only the actually used RenderType");

        // Bytecode verification on the active loader target
        //? if neoforge {
        ConstantPoolSnapshot neoforgePool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                "net.larsmans.infinitybuttons.InfinityButtonsClient"
        );
        assertFalse(neoforgePool.findReferencesContaining("renderOpaque").isEmpty());
        assertFalse(neoforgePool.findReferencesContaining("renderTranslucent").isEmpty());
        assertFalse(neoforgePool.findReferencesContaining("flushUsedRenderTypes").isEmpty(),
                "Compiled InfinityButtonsClient must call flushUsedRenderTypes");

        flushedTypes.clear();
        net.larsmans.infinitybuttons.InfinityButtonsClient.flushUsedRenderTypes(recordingBufferSource, Set.of());
        assertTrue(flushedTypes.isEmpty(), "Idle NeoForge flushUsedRenderTypes must not flush any batch");
        net.larsmans.infinitybuttons.InfinityButtonsClient.flushUsedRenderTypes(
                recordingBufferSource,
                Set.of(RenderType.debugQuads())
        );
        assertEquals(List.of(RenderType.debugQuads()), flushedTypes,
                "Active NeoForge flushUsedRenderTypes must flush only the actually used RenderType");
        //?} else {
        /*ConstantPoolSnapshot fabricPool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                "net.larsmans.infinitybuttons.InfinityButtonsFabricClient"
        );
        assertFalse(fabricPool.findReferencesContaining("AFTER_ENTITIES").isEmpty());
        assertFalse(fabricPool.findReferencesContaining("AFTER_TRANSLUCENT").isEmpty());
        assertFalse(fabricPool.findReferencesContaining("renderOpaque").isEmpty());
        assertFalse(fabricPool.findReferencesContaining("renderTranslucent").isEmpty());
        assertFalse(fabricPool.findReferencesContaining("flushUsedRenderTypes").isEmpty(),
                "Compiled InfinityButtonsFabricClient must call flushUsedRenderTypes");
        *///?}
    }

    private static MultiBufferSource.BufferSource createRecordingBufferSource(List<RenderType> flushedTypes) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            java.lang.reflect.Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            java.lang.reflect.Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            RecordingFlushBufferSource instance =
                    (RecordingFlushBufferSource) allocateInstance.invoke(unsafe, RecordingFlushBufferSource.class);
            instance.flushedTypes = flushedTypes;
            return instance;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate RecordingFlushBufferSource", e);
        }
    }

    private static final class RecordingFlushBufferSource extends MultiBufferSource.BufferSource {

        private List<RenderType> flushedTypes;

        private RecordingFlushBufferSource() {
            super(null, null);
            throw new AssertionError("Allocated via Unsafe");
        }

        @Override
        public void endBatch() {
            throw new AssertionError("Unconditional global endBatch() must never be called");
        }

        @Override
        public void endBatch(RenderType renderType) {
            this.flushedTypes.add(renderType);
        }
    }

    private static Path resolveRepoRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("stonecutter.gradle"))
                    && Files.isDirectory(current.resolve("versions"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }

    private static final class RecordingBufferSource implements MultiBufferSource {

        private final List<RenderType> requested = new ArrayList<>();
        private final VertexConsumer noOpConsumer = new NoOpVertexConsumer();

        List<RenderType> requestedTypes() {
            return this.requested;
        }

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            this.requested.add(renderType);
            return this.noOpConsumer;
        }
    }

    private static final class NoOpVertexConsumer implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }
    }
}
