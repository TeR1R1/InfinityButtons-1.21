package net.larsmans.infinitybuttons.client.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Six-target anti-ghosting contract suite guaranteeing:
 * 1. All 6 Stonecutter targets (1.21.1 / 1.21.4 / 1.21.5 x NeoForge / Fabric) register the client
 *    animation & static-hiding mixins with loader-accurate signatures and {@code @At("HEAD")} observation.
 * 2. Strict mutual exclusion between static chunk-mesh baking and dynamic animation rendering across
 *    every {@link ClientButtonAnimationManager.ChunkSyncState} transition, re-trigger, timeout, and cleanup.
 * 3. Complete anti-ghosting coverage across every registered core and compat button block.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class AnimationAntiGhostingContractTest {

    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";
    private static final String NEOFORGE_COMPILE_SIGNATURE =
            "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;"
                    + "Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;"
                    + "Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;";
    private static final String FABRIC_COMPILE_SIGNATURE =
            "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;"
                    + "Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;)"
                    + "Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;";
    private static final List<String> EXPECTED_SIX_TARGETS = List.of(
            "1.21.1-neoforge",
            "1.21.1-fabric",
            "1.21.4-neoforge",
            "1.21.4-fabric",
            "1.21.5-neoforge",
            "1.21.5-fabric"
    );

    @Test
    void testMixinConfigurationsAndStonecutterBranchesCoverAllSixTargets() throws IOException {
        Path repoRoot = resolveRepoRoot();

        // 1. All 6 Stonecutter targets must exist
        for (String target : EXPECTED_SIX_TARGETS) {
            Path props = repoRoot.resolve("versions").resolve(target).resolve("gradle.properties");
            assertTrue(Files.isRegularFile(props), "Expected Stonecutter target properties: " + props);
        }

        // 2. Shared infinitybuttons.mixins.json must register all three client anti-ghosting mixins
        Path sharedMixinsPath = repoRoot.resolve("src/main/resources/infinitybuttons.mixins.json");
        JsonObject sharedMixins = JsonParser.parseString(Files.readString(sharedMixinsPath, StandardCharsets.UTF_8))
                .getAsJsonObject();
        assertTrue(sharedMixins.get("required").getAsBoolean(), "infinitybuttons.mixins.json must be required");
        assertEquals("net.larsmans.infinitybuttons.mixin", sharedMixins.get("package").getAsString());

        Set<String> clientMixins = new HashSet<>();
        JsonArray clientArray = sharedMixins.getAsJsonArray("client");
        assertNotNull(clientArray, "Expected 'client' mixin array in infinitybuttons.mixins.json");
        for (JsonElement elem : clientArray) {
            clientMixins.add(elem.getAsString());
        }
        assertTrue(clientMixins.contains("client.ClientLevelAnimationMixin"),
                "Missing client.ClientLevelAnimationMixin in infinitybuttons.mixins.json");
        assertTrue(clientMixins.contains("client.SectionCompilerAnimationMixin"),
                "Missing client.SectionCompilerAnimationMixin in infinitybuttons.mixins.json");
        assertTrue(clientMixins.contains("client.RenderChunkRegionAccessor"),
                "Missing client.RenderChunkRegionAccessor in infinitybuttons.mixins.json");

        // 3. Both Fabric and NeoForge mod descriptors must load infinitybuttons.mixins.json
        String fabricModJson = Files.readString(
                repoRoot.resolve("src/main/templates/fabric.mod.json"), StandardCharsets.UTF_8);
        assertTrue(fabricModJson.contains("\"infinitybuttons.mixins.json\""),
                "fabric.mod.json must declare infinitybuttons.mixins.json");

        String neoforgeModsToml = Files.readString(
                repoRoot.resolve("src/main/templates/META-INF/neoforge.mods.toml"), StandardCharsets.UTF_8);
        assertTrue(neoforgeModsToml.contains("config=\"infinitybuttons.mixins.json\""),
                "neoforge.mods.toml must declare infinitybuttons.mixins.json");

        // 4. build.gradle must not exclude the shared infinitybuttons.mixins.json
        String buildGradle = Files.readString(repoRoot.resolve("build.gradle"), StandardCharsets.UTF_8);
        assertFalse(buildGradle.contains("exclude('infinitybuttons.mixins.json')"),
                "build.gradle must never exclude shared infinitybuttons.mixins.json");

        // 5. SectionCompilerAnimationMixin source must cover both NeoForge (5-arg) and Fabric (4-arg) compile signatures
        String sectionCompilerSource = Files.readString(
                repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/mixin/client/SectionCompilerAnimationMixin.java"),
                StandardCharsets.UTF_8
        );
        assertTrue(sectionCompilerSource.contains("//? if neoforge {"),
                "SectionCompilerAnimationMixin must branch on neoforge via Stonecutter");
        assertTrue(sectionCompilerSource.contains(NEOFORGE_COMPILE_SIGNATURE),
                "SectionCompilerAnimationMixin missing NeoForge 5-arg compile signature");
        assertTrue(sectionCompilerSource.contains(FABRIC_COMPILE_SIGNATURE),
                "SectionCompilerAnimationMixin missing Fabric 4-arg compile signature");
        assertTrue(sectionCompilerSource.contains("RenderShape.INVISIBLE"),
                "SectionCompilerAnimationMixin must suppress static block mesh via RenderShape.INVISIBLE");

        // 6. Inspect compiled mixin class constant pools directly (avoids Mixin IllegalClassLoadError)
        ConstantPoolSnapshot sectionCompilerPool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                "net.larsmans.infinitybuttons.mixin.client.SectionCompilerAnimationMixin"
        );
        //? if neoforge {
        assertFalse(sectionCompilerPool.findReferencesContaining(NEOFORGE_COMPILE_SIGNATURE).isEmpty(),
                "Compiled NeoForge target must embed 5-arg SectionCompiler.compile signature");
        //?} else {
        /*assertFalse(sectionCompilerPool.findReferencesContaining(FABRIC_COMPILE_SIGNATURE).isEmpty(),
                "Compiled Fabric target must embed 4-arg SectionCompiler.compile signature");
        *///?}
        assertFalse(sectionCompilerPool.findReferencesContaining("shouldHideStaticBlockModel").isEmpty(),
                "Compiled SectionCompilerAnimationMixin must invoke shouldHideStaticBlockModel");

        // 7. ClientLevelAnimationMixin must inject strictly at @At("HEAD") on sendBlockUpdated
        String clientLevelMixinSource = Files.readString(
                repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/mixin/client/ClientLevelAnimationMixin.java"),
                StandardCharsets.UTF_8
        );
        assertTrue(clientLevelMixinSource.contains("@Inject(method = \"sendBlockUpdated\", at = @At(\"HEAD\"))"),
                "ClientLevelAnimationMixin must inject at @At(\"HEAD\") on sendBlockUpdated");
        ConstantPoolSnapshot clientLevelPool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                "net.larsmans.infinitybuttons.mixin.client.ClientLevelAnimationMixin"
        );
        assertFalse(clientLevelPool.findReferencesContaining("sendBlockUpdated").isEmpty(),
                "Compiled ClientLevelAnimationMixin must target sendBlockUpdated");
        assertFalse(clientLevelPool.findReferencesContaining("HEAD").isEmpty(),
                "Compiled ClientLevelAnimationMixin must retain @At(\"HEAD\")");

        // 8. RenderChunkRegionAccessor must expose level accessor
        ConstantPoolSnapshot accessorPool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                "net.larsmans.infinitybuttons.mixin.client.RenderChunkRegionAccessor"
        );
        assertFalse(accessorPool.findReferencesContaining("infinitybuttons$getLevel").isEmpty(),
                "Compiled RenderChunkRegionAccessor must declare infinitybuttons$getLevel");
        assertFalse(accessorPool.findReferencesContaining("level").isEmpty(),
                "Compiled RenderChunkRegionAccessor must target 'level' field");
    }

    @Test
    void testChunkSyncMutualExclusionInvariantAcrossAllTransitionsAndEdgeCases() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos pos = new BlockPos(16, 68, -24);

        // Track whether static chunk mesh currently holds RenderShape.MODEL for pos
        boolean staticVisibleInChunk = true;
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "initial idle");

        // 1. Start animation -> PENDING_HIDE; static is still visible so dynamic MUST remain false
        manager.startOrUpdate(
                OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 100L, 6, EasingCurves.EasingType.TWO_STAGE_DETENT
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE, manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.isPendingRestore(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "after start (PENDING_HIDE)");

        // 2. Retrigger while still in PENDING_HIDE -> stays PENDING_HIDE, dynamic stays false
        manager.startOrUpdate(
                OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "UNPRESSED", 1.0f, 0.0f, 101L, 6, EasingCurves.EasingType.METAL_DETENT_RELEASE
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE, manager.getChunkSyncState(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "retrigger during PENDING_HIDE");

        // 3. SectionCompiler bakes chunk -> returns true (skips static MODEL -> staticVisibleInChunk = false)
        boolean skippedStatic = manager.onSectionCompilerCheck(OVERWORLD, pos);
        assertTrue(skippedStatic, "SectionCompiler must skip static baking in PENDING_HIDE");
        staticVisibleInChunk = !skippedStatic;
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK, manager.getChunkSyncState(OVERWORLD, pos));
        assertTrue(manager.shouldRenderDynamicModel(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "after hide (HIDDEN_IN_CHUNK)");

        // 4. Retrigger while HIDDEN_IN_CHUNK -> stays HIDDEN_IN_CHUNK, static stays hidden
        manager.startOrUpdate(
                OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 103L, 5, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK, manager.getChunkSyncState(OVERWORLD, pos));
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "retrigger during HIDDEN_IN_CHUNK");

        // 5. Animation completes at tick 108 -> PENDING_RESTORE, static still hidden, dynamic holds rest pose
        manager.tick(OVERWORLD, 108L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, manager.getChunkSyncState(OVERWORLD, pos));
        assertTrue(manager.isPendingRestore(OVERWORLD, pos));
        assertTrue(manager.shouldRenderDynamicModel(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "entered PENDING_RESTORE");

        // 6. Retrigger during PENDING_RESTORE -> promotes back to HIDDEN_IN_CHUNK seamlessly
        manager.startOrUpdate(
                OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "UNPRESSED", 1.0f, 0.0f, 109L, 4, EasingCurves.EasingType.WOOD_SPRING_REBOUND
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK, manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.isPendingRestore(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "retrigger during PENDING_RESTORE");

        // 7. Complete again -> PENDING_RESTORE -> SectionCompiler restores static MODEL (returns false)
        manager.tick(OVERWORLD, 113L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, manager.getChunkSyncState(OVERWORLD, pos));
        boolean stillSkipped = manager.onSectionCompilerCheck(OVERWORLD, pos);
        assertFalse(stillSkipped, "SectionCompiler must re-bake static block when in PENDING_RESTORE");
        staticVisibleInChunk = !stillSkipped;
        assertNull(manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, pos));
        assertMutualExclusionInvariant(manager, OVERWORLD, pos, staticVisibleInChunk, "restored to static");

        // 8. Fallback cleanup paths: timeout, block removal, chunk unload, dimension switch, clearAll
        BlockPos posTimeout = new BlockPos(1, 64, 1);
        manager.startOrUpdate(OVERWORLD, posTimeout, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 200L, 4, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, posTimeout));
        manager.tick(OVERWORLD, 204L);
        assertTrue(manager.isPendingRestore(OVERWORLD, posTimeout));
        manager.tick(OVERWORLD, 204L + ClientButtonAnimationManager.DEFAULT_RESTORE_TIMEOUT_TICKS);
        assertNull(manager.getChunkSyncState(OVERWORLD, posTimeout));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, posTimeout));

        BlockPos posRemoved = new BlockPos(2, 64, 2);
        manager.startOrUpdate(OVERWORLD, posRemoved, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 300L, 10, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, posRemoved));
        manager.onBlockRemoved(OVERWORLD, posRemoved);
        assertNull(manager.getChunkSyncState(OVERWORLD, posRemoved));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, posRemoved));

        BlockPos posUnload = new BlockPos(3, 64, 3);
        manager.startOrUpdate(OVERWORLD, posUnload, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 310L, 10, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, posUnload));
        manager.onChunkUnload(OVERWORLD, posUnload.getX() >> 4, posUnload.getZ() >> 4);
        assertNull(manager.getChunkSyncState(OVERWORLD, posUnload));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, posUnload));

        BlockPos posSwitch = new BlockPos(4, 64, 4);
        manager.startOrUpdate(OVERWORLD, posSwitch, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 320L, 10, EasingCurves.EasingType.LINEAR);
        manager.tickActiveDimension(OVERWORLD, 321L);
        manager.tickActiveDimension(NETHER, 322L);
        assertNull(manager.getChunkSyncState(OVERWORLD, posSwitch));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, posSwitch));
    }

    @Test
    void testResourceKeyChunkUnloadClearsSyncStateAndPreventsPostReloadGhosting() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        List<String> events = new ArrayList<>();
        ClientButtonAnimationManager.AnimationLifecycleListener listener =
                (dim, pos, active) -> events.add(dim + "@" + pos.toShortString() + ":" + active);
        manager.addLifecycleListener(listener);

        BlockPos hiddenPos = new BlockPos(3, 64, 5);
        BlockPos pendingRestorePos = new BlockPos(6, 64, 9);
        BlockPos otherChunkPos = new BlockPos(20, 64, 5);
        BlockPos netherSameChunkPos = new BlockPos(3, 64, 5);

        // 1. HIDDEN_IN_CHUNK in chunk (0, 0) of OVERWORLD
        manager.startOrUpdate(Level.OVERWORLD, hiddenPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 10, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, hiddenPos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.OVERWORLD, hiddenPos));

        // 2. PENDING_RESTORE in same chunk (0, 0) of OVERWORLD (populates restoreNotifiedKeys)
        manager.startOrUpdate(Level.OVERWORLD, pendingRestorePos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 4, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, pendingRestorePos));
        manager.tick(Level.OVERWORLD, 14L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE,
                manager.getChunkSyncState(Level.OVERWORLD, pendingRestorePos));

        // 3. Unaffected controls: adjacent chunk in OVERWORLD and same chunk coords in NETHER
        manager.startOrUpdate(Level.OVERWORLD, otherChunkPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 10, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, otherChunkPos));
        manager.startOrUpdate(Level.NETHER, netherSameChunkPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 10, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.NETHER, netherSameChunkPos));

        // Unload chunk (0, 0) via ResourceKey<Level> overload used by NeoForge & Fabric clients
        manager.onChunkUnload(Level.OVERWORLD, hiddenPos.getX() >> 4, hiddenPos.getZ() >> 4);

        assertNull(manager.get(Level.OVERWORLD, hiddenPos));
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, hiddenPos));
        assertFalse(manager.shouldRenderDynamicModel(Level.OVERWORLD, hiddenPos));

        assertNull(manager.get(Level.OVERWORLD, pendingRestorePos));
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, pendingRestorePos));
        assertFalse(manager.shouldRenderDynamicModel(Level.OVERWORLD, pendingRestorePos));

        // Adjacent chunk and other dimension remain completely unaffected
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.OVERWORLD, otherChunkPos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.NETHER, netherSameChunkPos));

        // After chunk reloads (static mesh re-baked -> staticVisibleInChunk = true), re-triggering
        // must enter PENDING_HIDE (never skip to HIDDEN_IN_CHUNK) so dual-model ghosting cannot occur
        for (BlockPos reloadedPos : List.of(hiddenPos, pendingRestorePos)) {
            manager.startOrUpdate(Level.OVERWORLD, reloadedPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                    "OFF", "ON", 0f, 1f, 30L, 6, EasingCurves.EasingType.LINEAR);
            assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE,
                    manager.getChunkSyncState(Level.OVERWORLD, reloadedPos),
                    "Post-unload startOrUpdate must enter PENDING_HIDE, not reuse stale sync state");
            assertMutualExclusionInvariant(manager, OVERWORLD, reloadedPos, true,
                    "re-trigger after ResourceKey chunk unload");
        }

        // Verify restoreNotifiedKeys was cleared for pendingRestorePos so subsequent deactivation notifies cleanly
        events.clear();
        manager.onBlockRemoved(Level.OVERWORLD, pendingRestorePos);
        assertEquals(List.of(OVERWORLD + "@" + pendingRestorePos.toShortString() + ":false"), events);
        manager.removeLifecycleListener(listener);
    }

    @Test
    void testAllRegisteredAnimatedButtonsAreCoveredByStaticHidingOrInvisibleRenderShape() throws IOException {
        Path blockstatesDir = resolveRepoRoot()
                .resolve("src/main/resources/assets/" + InfinityButtons.MOD_ID + "/blockstates");
        Map<String, Block> allBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(allBlocks.isEmpty(), "Expected registered blocks");

        List<String> failures = new ArrayList<>();
        int fullBerInvisibleCount = 0;
        int splitBaseBerCount = 0;
        int trackedStaticHiddenCount = 0;

        for (Map.Entry<String, Block> entry : allBlocks.entrySet()) {
            String blockId = entry.getKey();
            Block block = entry.getValue();
            BlockState defaultState = block.defaultBlockState();
            RenderShape shape = defaultState.getRenderShape();

            if (block instanceof EntityBlock) {
                // EntityBlocks must never also be driven by the non-BE client animation overlay
                if (ClientButtonAnimationObserver.isTrackedAnimatedBlock(block)) {
                    failures.add(blockId + ": EntityBlock must not be tracked by ClientButtonAnimationObserver");
                }
                if (shape == RenderShape.INVISIBLE) {
                    fullBerInvisibleCount++;
                } else if (shape == RenderShape.MODEL) {
                    // Split static-base + BER-moving-parts blocks must ONLY reference *_base static models
                    Set<String> models = collectBlockstateModels(blockstatesDir.resolve(blockId + ".json"));
                    boolean allBaseOnly = !models.isEmpty() && models.stream().allMatch(m -> m.endsWith("_base"));
                    if (allBaseOnly) {
                        splitBaseBerCount++;
                    } else {
                        failures.add(blockId + " (" + block.getClass().getSimpleName()
                                + "): EntityBlock returns RenderShape.MODEL with non-base models " + models
                                + " (risk of static+BER dual-model ghosting)");
                    }
                } else {
                    failures.add(blockId + ": unexpected RenderShape " + shape);
                }
            } else {
                if (!ClientButtonAnimationObserver.isTrackedAnimatedBlock(block)) {
                    failures.add(blockId + " (" + block.getClass().getSimpleName()
                            + "): non-EntityBlock button is NOT covered by ClientButtonAnimationObserver.isTrackedAnimatedBlock"
                            + " (would bypass static hiding or skip client animation)");
                } else {
                    trackedStaticHiddenCount++;
                }
            }
        }

        assertTrue(fullBerInvisibleCount > 0, "Expected full-BER compat EntityBlocks with RenderShape.INVISIBLE");
        assertTrue(splitBaseBerCount > 0, "Expected split static-base + BER-moving-parts compat EntityBlocks");
        assertTrue(trackedStaticHiddenCount > 250,
                "Expected >250 non-EntityBlock buttons covered by static-hiding animation tracker");
        assertTrue(failures.isEmpty(),
                () -> "Anti-ghosting coverage gaps:\n - " + String.join("\n - ", failures));
    }

    private static Set<String> collectBlockstateModels(Path blockstateFile) throws IOException {
        Set<String> models = new TreeSet<>();
        if (!Files.isRegularFile(blockstateFile)) {
            return models;
        }
        JsonObject bs = JsonParser.parseString(Files.readString(blockstateFile, StandardCharsets.UTF_8))
                .getAsJsonObject();
        if (bs.has("variants") && bs.get("variants").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : bs.getAsJsonObject("variants").entrySet()) {
                collectApplyModels(e.getValue(), models);
            }
        }
        if (bs.has("multipart") && bs.get("multipart").isJsonArray()) {
            for (JsonElement part : bs.getAsJsonArray("multipart")) {
                if (part.isJsonObject() && part.getAsJsonObject().has("apply")) {
                    collectApplyModels(part.getAsJsonObject().get("apply"), models);
                }
            }
        }
        return models;
    }

    private static void collectApplyModels(JsonElement apply, Set<String> out) {
        if (apply.isJsonArray()) {
            for (JsonElement elem : apply.getAsJsonArray()) {
                collectApplyModels(elem, out);
            }
        } else if (apply.isJsonObject()) {
            JsonObject obj = apply.getAsJsonObject();
            if (obj.has("model") && obj.get("model").isJsonPrimitive()
                    && obj.get("model").getAsJsonPrimitive().isString()) {
                out.add(obj.get("model").getAsString());
            }
        }
    }

    private static void assertMutualExclusionInvariant(
            ClientButtonAnimationManager manager,
            String dim,
            BlockPos pos,
            boolean staticVisibleInChunk,
            String phase
    ) {
        boolean dynamicRendering = manager.shouldRenderDynamicModel(dim, pos);
        assertFalse(staticVisibleInChunk && dynamicRendering,
                "Dual-model ghosting violated at phase '" + phase
                        + "': static chunk MODEL is visible while dynamic renderer is also active");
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
}
