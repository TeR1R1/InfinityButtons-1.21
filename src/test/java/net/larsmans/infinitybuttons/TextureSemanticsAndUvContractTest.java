package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.client.animation.ArticulatedButtonRenderer;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.DecorativePropArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.LanternButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.SafeEmergencyButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.SecretButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.TorchButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.TrophyButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.render.PixelBoxRenderer;
import net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightMechanismArticulatedRenderer;
//?}
import net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression contract suite guarding button texture semantic mapping, model & BER UV bounds,
 * PR #115 ceiling rotation / inventory top-face UV alignment, and unified dynamic rendering via
 * {@link ClientButtonAnimationRenderer#renderAnimatedBlockState} and {@link Sheets} render types.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class TextureSemanticsAndUvContractTest {

    private static final String MOD_PREFIX = InfinityButtons.MOD_ID + ":";
    private static final double MIN_ELEMENT_COORD = -16.0d;
    private static final double MAX_ELEMENT_COORD = 32.0d;
    private static final float EPSILON = 1.0e-4f;

    private static final List<String> DYE_COLORS = List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    );

    private static final List<String> VANILLA_WOODS = List.of(
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped"
    );

    private static final List<String> BLOCK_ID_SUFFIXES = List.of(
            "_safe_emergency_button",
            "_emergency_button",
            "_plank_secret_button",
            "_secret_button",
            "_large_button",
            "_wall_torch_button",
            "_wall_torch_lever",
            "_torch_button",
            "_torch_lever",
            "_runic_button",
            "_resonance_button",
            "_print_button",
            "_lock_button",
            "_button",
            "_lever"
    );

    private static final Set<String> IGNORED_SEMANTIC_TOKENS = Set.of(
            "big", "small", "large", "fancy", "aether", "waystone", "letter", "doorbell"
    );

    private static final Map<String, String> SEMANTIC_STEM_ALIASES = Map.of(
            "blazier", "blazefire"
    );

    // Occluded interior faces in mud_brick_secret_button.json intentionally carry [0, 0, 0, 0] UVs.
    private static final Set<String> ALLOWED_OCCLUDED_ZERO_UV_MODELS = Set.of(
            "block/secret_buttons/mud_brick_secret_button.json"
    );

    private static final Set<String> KNOWN_INVALID_EXTERNAL_TEXTURES = Set.of(
            "supplementaries:block/stone_tile",
            "supplementaries:block/blackstone_tile",
            "supplementaries:block/checker_block",
            "supplementaries:block/brittlestone_bricks",
            "supplementaries:block/hourglass_redstone"
    );

    @Test
    void testAllRegisteredButtonsHaveSemanticallyMatchingTextures() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path blockstatesDir = assetsRoot.resolve("blockstates");
        Path modelsRoot = assetsRoot.resolve("models");
        Map<String, JsonObject> allModels = loadAllModels(modelsRoot);
        Map<String, Block> registeredBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(registeredBlocks.isEmpty(), "Expected registered blocks");

        List<String> failures = new ArrayList<>();
        int verifiedBlocks = 0;

        for (String blockId : registeredBlocks.keySet()) {
            Path bsFile = blockstatesDir.resolve(blockId + ".json");
            if (!Files.isRegularFile(bsFile)) {
                failures.add("Missing blockstate JSON for registered block '" + blockId + "'");
                continue;
            }
            verifiedBlocks++;
            JsonObject bsJson = parseJsonObject(bsFile);
            Set<String> referencedModels = collectAllReferencedModels(bsJson);
            if (referencedModels.isEmpty()) {
                failures.add(blockId + ": blockstate references zero models");
                continue;
            }

            Set<String> allRefsAndTextures = new LinkedHashSet<>(referencedModels);
            Map<String, Map<String, String>> perModModelTextures = new LinkedHashMap<>();

            for (String modelRef : referencedModels) {
                if (!modelRef.startsWith(MOD_PREFIX)) {
                    continue;
                }
                String modelKey = modelRef.substring(MOD_PREFIX.length());
                Map<String, String> resolved = resolveModelTextures(modelKey, allModels, 0);
                perModModelTextures.put(modelKey, resolved);
                for (Map.Entry<String, String> texEntry : resolved.entrySet()) {
                    String val = texEntry.getValue();
                    if (val.startsWith("#")) {
                        failures.add(blockId + " (" + modelKey + "): unresolved texture variable '"
                                + texEntry.getKey() + "' -> '" + val + "'");
                    } else {
                        allRefsAndTextures.add(val);
                    }
                }
            }

            validateExactFamilySemantics(blockId, allRefsAndTextures, failures);
            validateGeneralStemSemantics(blockId, allRefsAndTextures, failures);
            if (!bsJson.has("multipart")) {
                validateIntraBlockStateTextureConsistency(blockId, perModModelTextures, failures);
            }

            // Cross-check item model semantic correspondence when present
            String itemModelKey = "item/" + blockId;
            if (allModels.containsKey(itemModelKey)) {
                Set<String> itemRefs = collectItemModelSemanticRefs(itemModelKey, allModels);
                validateGeneralStemSemantics(blockId + " [item]", itemRefs, failures);
            }
        }

        assertTrue(verifiedBlocks >= 300,
                "Expected full catalog of core + compat registered blocks, only checked " + verifiedBlocks);
        assertTrue(failures.isEmpty(),
                () -> "Button texture semantic mismatches (" + failures.size() + "):\n - " + String.join("\n - ", failures));
    }

    @Test
    void testAllBlockModelsHaveValidUvBoundsAndPr115Contracts() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path modelsRoot = assetsRoot.resolve("models");
        Path blockModelsRoot = modelsRoot.resolve("block");
        List<Path> modelFiles = listJsonFilesRecursive(blockModelsRoot);
        assertFalse(modelFiles.isEmpty(), "Expected block model JSON files");

        List<String> failures = new ArrayList<>();
        int checkedModels = 0;

        for (Path modelFile : modelFiles) {
            checkedModels++;
            String rel = modelsRoot.relativize(modelFile).toString().replace('\\', '/');
            JsonObject json = parseJsonObject(modelFile);
            if (!json.has("elements") || !json.get("elements").isJsonArray()) {
                continue;
            }
            JsonArray elements = json.getAsJsonArray("elements");
            for (int i = 0; i < elements.size(); i++) {
                JsonObject elem = elements.get(i).getAsJsonObject();
                JsonArray from = elem.getAsJsonArray("from");
                JsonArray to = elem.getAsJsonArray("to");
                if (from == null || to == null || from.size() != 3 || to.size() != 3) {
                    failures.add(rel + " elem[" + i + "]: missing 3D from/to bounds");
                    continue;
                }
                double[] dims = new double[3];
                for (int axis = 0; axis < 3; axis++) {
                    double f = from.get(axis).getAsDouble();
                    double t = to.get(axis).getAsDouble();
                    if (!Double.isFinite(f) || !Double.isFinite(t)
                            || f < MIN_ELEMENT_COORD || f > MAX_ELEMENT_COORD
                            || t < MIN_ELEMENT_COORD || t > MAX_ELEMENT_COORD) {
                        failures.add(rel + " elem[" + i + "]: coordinate out of [-16, 32] on axis " + axis);
                    }
                    if (t < f) {
                        failures.add(rel + " elem[" + i + "]: inverted bounds on axis " + axis + " (" + f + " > " + t + ")");
                    }
                    dims[axis] = t - f;
                }

                if (!elem.has("faces") || !elem.get("faces").isJsonObject()) {
                    continue;
                }
                for (Map.Entry<String, JsonElement> faceEntry : elem.getAsJsonObject("faces").entrySet()) {
                    String face = faceEntry.getKey();
                    JsonObject faceObj = faceEntry.getValue().getAsJsonObject();
                    if (!faceObj.has("uv")) {
                        continue;
                    }
                    JsonArray uv = faceObj.getAsJsonArray("uv");
                    if (uv.size() != 4) {
                        failures.add(rel + " elem[" + i + "]." + face + ": UV array must have 4 entries");
                        continue;
                    }
                    double u1 = uv.get(0).getAsDouble();
                    double v1 = uv.get(1).getAsDouble();
                    double u2 = uv.get(2).getAsDouble();
                    double v2 = uv.get(3).getAsDouble();
                    if (u1 < 0.0d || u1 > 16.0d || v1 < 0.0d || v1 > 16.0d
                            || u2 < 0.0d || u2 > 16.0d || v2 < 0.0d || v2 > 16.0d) {
                        failures.add(rel + " elem[" + i + "]." + face + ": UV out of [0, 16]: " + uv);
                    }
                    if (!ALLOWED_OCCLUDED_ZERO_UV_MODELS.contains(rel)
                            && faceHasPositiveGeometryArea(face, dims)
                            && (u1 == u2 || v1 == v2)) {
                        failures.add(rel + " elem[" + i + "]." + face
                                + ": zero-area UV stretch on visible non-degenerate face: " + uv);
                    }
                }
            }
        }

        // PR #115 contract 1: large_button_inventory.json top-face UV must be [4, 4, 12, 12] (non-inverted 8x8 proportion)
        JsonObject largeButtonInv = parseJsonObject(blockModelsRoot.resolve("large_button_inventory.json"));
        JsonObject invElem = largeButtonInv.getAsJsonArray("elements").get(0).getAsJsonObject();
        JsonArray invFrom = invElem.getAsJsonArray("from");
        JsonArray invTo = invElem.getAsJsonArray("to");
        double topWidth = invTo.get(0).getAsDouble() - invFrom.get(0).getAsDouble();
        double topDepth = invTo.get(2).getAsDouble() - invFrom.get(2).getAsDouble();
        JsonArray upUv = invElem.getAsJsonObject("faces").getAsJsonObject("up").getAsJsonArray("uv");
        assertEquals(4.0d, upUv.get(0).getAsDouble(), EPSILON);
        assertEquals(4.0d, upUv.get(1).getAsDouble(), EPSILON);
        assertEquals(12.0d, upUv.get(2).getAsDouble(), EPSILON);
        assertEquals(12.0d, upUv.get(3).getAsDouble(), EPSILON);
        assertEquals(topWidth, upUv.get(2).getAsDouble() - upUv.get(0).getAsDouble(), EPSILON,
                "large_button_inventory top-face UV width must match 3D element width");
        assertEquals(topDepth, upUv.get(3).getAsDouble() - upUv.get(1).getAsDouble(), EPSILON,
                "large_button_inventory top-face UV height must match 3D element depth");

        // PR #115 contract 2: every face=ceiling blockstate entry must align with vanilla (x=180, y=N:180/E:270/S:0/W:90)
        Map<String, Integer> expectedCeilingY = Map.of("north", 180, "east", 270, "south", 0, "west", 90);
        int checkedCeilingEntries = 0;
        for (Path bsFile : listJsonFiles(assetsRoot.resolve("blockstates"))) {
            String fileName = bsFile.getFileName().toString();
            JsonObject bs = parseJsonObject(bsFile);
            if (bs.has("variants")) {
                for (Map.Entry<String, JsonElement> entry : bs.getAsJsonObject("variants").entrySet()) {
                    Map<String, String> props = parseVariantKeyProperties(entry.getKey());
                    if ("ceiling".equals(props.get("face")) && expectedCeilingY.containsKey(props.get("facing"))) {
                        checkedCeilingEntries++;
                        validateCeilingRotation(fileName, entry.getKey(), entry.getValue(),
                                expectedCeilingY.get(props.get("facing")), failures);
                    }
                }
            }
        }

        assertTrue(checkedModels > 500, "Expected full block model catalog to be scanned");
        assertTrue(checkedCeilingEntries > 100, "Expected ceiling-mounted blockstate variants to be checked");
        assertTrue(failures.isEmpty(),
                () -> "Model geometry/UV/ceiling contract failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testCompatBlockEntityRenderersHaveValidTextureBindingsAndPixelBoxUvBounds() throws IllegalAccessException {
        List<Class<?>> compatRenderers = List.of(
                AetherCelestialBlockEntityRenderer.class,
                AnotherFurnitureMechanismBlockEntityRenderer.class,
                BopFantasyBlockEntityRenderer.class,
                DeeperDarkerBlockEntityRenderer.class,
                ExposureOpticalBlockEntityRenderer.class,
                FarmersDelightKitchenBlockEntityRenderer.class,
                CopperRodBlockEntityRenderer.class,
                SupplementariesMechanismBlockEntityRenderer.class,
                WaystonesRunicBlockEntityRenderer.class
        );

        List<String> failures = new ArrayList<>();
        int checkedTextures = 0;
        int checkedFaceUvs = 0;

        for (Class<?> rendererClass : compatRenderers) {
            for (Field field : rendererClass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                Object value = field.get(null);
                String ownerField = rendererClass.getSimpleName() + "." + field.getName();

                if (value instanceof ResourceLocation tex) {
                    checkedTextures++;
                    String fullId = tex.toString();
                    if (KNOWN_INVALID_EXTERNAL_TEXTURES.contains(fullId)) {
                        failures.add(ownerField + ": references known-invalid external texture '" + fullId + "'");
                    }
                    if (!tex.getPath().startsWith("block/") && !tex.getPath().startsWith("textures/")) {
                        failures.add(ownerField + ": unexpected texture path '" + fullId + "'");
                    }
                } else if (value instanceof PixelBoxRenderer.FaceUv faceUv) {
                    checkedFaceUvs++;
                    validateFaceUv(ownerField, faceUv, failures);
                } else if (value instanceof PixelBoxRenderer.BoxFaceUvs boxFaceUvs) {
                    checkedFaceUvs += validateBoxFaceUvs(ownerField, boxFaceUvs, failures);
                }
            }
        }

        assertTrue(checkedTextures >= 20, "Expected >=20 compat BER texture bindings, found " + checkedTextures);
        assertTrue(checkedFaceUvs >= 20, "Expected >=20 compat BER FaceUv entries, found " + checkedFaceUvs);
        assertTrue(failures.isEmpty(),
                () -> "Compat BER texture/UV contract failures:\n - " + String.join("\n - ", failures));

        // Verify PixelBoxRenderer emits normalized [0, 1] UVs for valid FaceUv boxes
        List<float[]> emittedUvs = new ArrayList<>();
        VertexConsumer consumer = (VertexConsumer) Proxy.newProxyInstance(
                VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class},
                (proxy, method, args) -> {
                    if ("setUv".equals(method.getName()) && args != null && args.length == 2) {
                        emittedUvs.add(new float[]{((Number) args[0]).floatValue(), ((Number) args[1]).floatValue()});
                    }
                    return proxy;
                }
        );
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
                4.0f, 0.0f, 4.0f, 12.0f, 4.0f, 12.0f,
                PixelBoxRenderer.BoxFaceUvs.all(new PixelBoxRenderer.FaceUv(2.0f, 3.0f, 14.0f, 15.0f)),
                255, 255, 255, 255, 240, 0, true
        );
        assertEquals(24, emittedUvs.size(), "Expected 6 faces x 4 vertices = 24 UV emissions");
        for (float[] uv : emittedUvs) {
            assertTrue(uv[0] >= 0.0f && uv[0] <= 1.0f && uv[1] >= 0.0f && uv[1] <= 1.0f,
                    "Normalized UV out of [0, 1]: (" + uv[0] + ", " + uv[1] + ")");
        }
    }

    @Test
    void testDynamicRenderersUseRenderAnimatedBlockStateAndBlockSheetRenderType() throws IOException {
        List<Class<? extends ArticulatedButtonRenderer>> articulatedRenderers = new ArrayList<>();
        articulatedRenderers.add(SafeEmergencyButtonArticulatedRenderer.class);
        articulatedRenderers.add(LanternButtonArticulatedRenderer.class);
        articulatedRenderers.add(TorchButtonArticulatedRenderer.class);
        articulatedRenderers.add(SecretButtonArticulatedRenderer.class);
        articulatedRenderers.add(TrophyButtonArticulatedRenderer.class);
        articulatedRenderers.add(DecorativePropArticulatedRenderer.class);
        //? if neoforge {
        articulatedRenderers.add(TwilightMechanismArticulatedRenderer.class);
        //?}

        ConstantPoolSnapshot mainRendererPool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                ClientButtonAnimationRenderer.class.getName()
        );
        assertTrue(mainRendererPool.findReferencesContaining("renderSingleBlock").isEmpty(),
                "ClientButtonAnimationRenderer must never call renderSingleBlock");
        assertFalse(mainRendererPool.findReferencesContaining("resolveBlockSheetRenderType").isEmpty(),
                "ClientButtonAnimationRenderer must route block rendering through resolveBlockSheetRenderType");

        for (Class<?> rendererClass : articulatedRenderers) {
            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(rendererClass.getName());
            assertTrue(pool.findReferencesContaining("renderSingleBlock").isEmpty(),
                    rendererClass.getSimpleName() + " must never call renderSingleBlock");
            assertFalse(pool.findReferencesContaining("renderAnimatedBlockState").isEmpty(),
                    rendererClass.getSimpleName() + " must delegate block rendering to renderAnimatedBlockState");
        }

        // Verify resolveBlockSheetRenderType maps every chunk render layer to the proper block-atlas Sheets RenderType
        assertEquals(Sheets.solidBlockSheet(),
                ClientButtonAnimationRenderer.resolveBlockSheetRenderType(RenderType.solid()));
        assertEquals(Sheets.cutoutBlockSheet(),
                ClientButtonAnimationRenderer.resolveBlockSheetRenderType(RenderType.cutout()));
        assertEquals(Sheets.cutoutBlockSheet(),
                ClientButtonAnimationRenderer.resolveBlockSheetRenderType(RenderType.cutoutMipped()));
        assertEquals(Sheets.translucentItemSheet(),
                ClientButtonAnimationRenderer.resolveBlockSheetRenderType(RenderType.translucent()));
        assertEquals(Sheets.solidBlockSheet(),
                ClientButtonAnimationRenderer.resolveBlockSheetRenderType(null));
    }

    private static void validateExactFamilySemantics(
            String blockId,
            Set<String> allRefsAndTextures,
            List<String> failures
    ) {
        // 1. Colored emergency & safe emergency buttons
        if (blockId.endsWith("_emergency_button") || blockId.endsWith("_safe_emergency_button")) {
            if ("crab_egg_safe_emergency_button".equals(blockId)) {
                String expectedTex = "friendsandfoes:block/crab_egg";
                if (!allRefsAndTextures.contains(expectedTex)) {
                    failures.add(blockId + ": expected crab egg texture '" + expectedTex
                            + "', got " + allRefsAndTextures);
                }
                return;
            }
            String color = blockId.endsWith("_safe_emergency_button")
                    ? blockId.substring(0, blockId.length() - "_safe_emergency_button".length())
                    : blockId.substring(0, blockId.length() - "_emergency_button".length());
            String expectedTex = MOD_PREFIX + "block/emergency_buttons/" + color;
            if (!allRefsAndTextures.contains(expectedTex)) {
                failures.add(blockId + ": expected emergency texture '" + expectedTex
                        + "', got " + allRefsAndTextures);
            }
            for (String otherColor : DYE_COLORS) {
                if (!otherColor.equals(color)
                        && allRefsAndTextures.contains(MOD_PREFIX + "block/emergency_buttons/" + otherColor)) {
                    failures.add(blockId + ": cross-referenced wrong emergency color '" + otherColor + "'");
                }
            }
            return;
        }

        // 2. Colored concrete powder buttons (regular + large)
        if (blockId.endsWith("_concrete_powder_button") || blockId.endsWith("_concrete_powder_large_button")) {
            String color = blockId.endsWith("_concrete_powder_large_button")
                    ? blockId.substring(0, blockId.length() - "_concrete_powder_large_button".length())
                    : blockId.substring(0, blockId.length() - "_concrete_powder_button".length());
            String expectedTex = "minecraft:block/" + color + "_concrete_powder";
            if (!allRefsAndTextures.contains(expectedTex)) {
                failures.add(blockId + ": expected concrete powder texture '" + expectedTex
                        + "', got " + allRefsAndTextures);
            }
            return;
        }

        // 3. Copper oxidation stages (regular / large / waxed / sticky)
        if (blockId.contains("copper_button") || blockId.contains("copper_large_button")) {
            Set<String> expectedStageTextures;
            Set<String> forbiddenOtherStages;
            if (blockId.contains("oxidized_copper")) {
                expectedStageTextures = Set.of("minecraft:block/oxidized_copper", MOD_PREFIX + "block/oxidized_copper_button");
                forbiddenOtherStages = Set.of("minecraft:block/copper_block", MOD_PREFIX + "block/copper_button",
                        "minecraft:block/exposed_copper", MOD_PREFIX + "block/exposed_copper_button",
                        "minecraft:block/weathered_copper", MOD_PREFIX + "block/weathered_copper_button");
            } else if (blockId.contains("weathered_copper")) {
                expectedStageTextures = Set.of("minecraft:block/weathered_copper", MOD_PREFIX + "block/weathered_copper_button");
                forbiddenOtherStages = Set.of("minecraft:block/copper_block", MOD_PREFIX + "block/copper_button",
                        "minecraft:block/exposed_copper", MOD_PREFIX + "block/exposed_copper_button",
                        "minecraft:block/oxidized_copper", MOD_PREFIX + "block/oxidized_copper_button");
            } else if (blockId.contains("exposed_copper")) {
                expectedStageTextures = Set.of("minecraft:block/exposed_copper", MOD_PREFIX + "block/exposed_copper_button");
                forbiddenOtherStages = Set.of("minecraft:block/copper_block", MOD_PREFIX + "block/copper_button",
                        "minecraft:block/weathered_copper", MOD_PREFIX + "block/weathered_copper_button",
                        "minecraft:block/oxidized_copper", MOD_PREFIX + "block/oxidized_copper_button");
            } else {
                expectedStageTextures = Set.of("minecraft:block/copper_block", MOD_PREFIX + "block/copper_button");
                forbiddenOtherStages = Set.of("minecraft:block/exposed_copper", MOD_PREFIX + "block/exposed_copper_button",
                        "minecraft:block/weathered_copper", MOD_PREFIX + "block/weathered_copper_button",
                        "minecraft:block/oxidized_copper", MOD_PREFIX + "block/oxidized_copper_button");
            }
            boolean hasExpected = false;
            for (String expected : expectedStageTextures) {
                if (allRefsAndTextures.contains(expected)) {
                    hasExpected = true;
                    break;
                }
            }
            if (!hasExpected) {
                failures.add(blockId + ": expected one of copper stage textures " + expectedStageTextures
                        + ", got " + allRefsAndTextures);
            }
            for (String forbidden : forbiddenOtherStages) {
                if (allRefsAndTextures.contains(forbidden)) {
                    failures.add(blockId + ": cross-referenced wrong copper oxidation stage texture '" + forbidden + "'");
                }
            }
            return;
        }

        // 4. Vanilla wood large buttons & plank secret buttons
        for (String wood : VANILLA_WOODS) {
            if (blockId.equals(wood + "_large_button") || blockId.equals(wood + "_plank_secret_button")) {
                String expectedTex = "minecraft:block/" + wood + "_planks";
                if (!allRefsAndTextures.contains(expectedTex)) {
                    failures.add(blockId + ": expected wood texture '" + expectedTex
                            + "', got " + allRefsAndTextures);
                }
                for (String otherWood : VANILLA_WOODS) {
                    if (!otherWood.equals(wood)
                            && allRefsAndTextures.contains("minecraft:block/" + otherWood + "_planks")) {
                        failures.add(blockId + ": cross-referenced wrong wood species '" + otherWood + "'");
                    }
                }
                return;
            }
        }
    }

    private static void validateGeneralStemSemantics(
            String label,
            Set<String> refsAndTextures,
            List<String> failures
    ) {
        String rawId = label.contains(" ") ? label.substring(0, label.indexOf(' ')) : label;
        String core = rawId;
        for (String suffix : BLOCK_ID_SUFFIXES) {
            if (core.endsWith(suffix)) {
                core = core.substring(0, core.length() - suffix.length());
                break;
            }
        }
        if (core.startsWith("waxed_")) {
            core = core.substring("waxed_".length());
        } else if (core.startsWith("sticky_")) {
            core = core.substring("sticky_".length());
        }
        if (SEMANTIC_STEM_ALIASES.containsKey(core)) {
            core = SEMANTIC_STEM_ALIASES.get(core);
        }

        List<String> tokens = new ArrayList<>();
        for (String token : core.split("_")) {
            if (!token.isEmpty() && !IGNORED_SEMANTIC_TOKENS.contains(token)) {
                tokens.add(token);
            }
        }
        if (tokens.isEmpty()) {
            return;
        }
        String joined = String.join(" ", refsAndTextures);
        boolean matched = false;
        for (String token : tokens) {
            if (joined.contains(token)) {
                matched = true;
                break;
            }
        }
        if (!matched) {
            failures.add(label + ": none of semantic tokens " + tokens
                    + " appeared in referenced models/textures " + refsAndTextures);
        }
    }

    private static void validateIntraBlockStateTextureConsistency(
            String blockId,
            Map<String, Map<String, String>> perModModelTextures,
            List<String> failures
    ) {
        if (perModModelTextures.size() < 2) {
            return;
        }
        List<Set<String>> nonEmptySets = new ArrayList<>();
        for (Map<String, String> texMap : perModModelTextures.values()) {
            Set<String> concrete = new HashSet<>();
            for (String v : texMap.values()) {
                if (!v.startsWith("#")) {
                    concrete.add(v);
                }
            }
            if (!concrete.isEmpty()) {
                nonEmptySets.add(concrete);
            }
        }
        if (nonEmptySets.size() < 2) {
            return;
        }
        Set<String> baseline = nonEmptySets.get(0);
        for (int i = 1; i < nonEmptySets.size(); i++) {
            Set<String> other = nonEmptySets.get(i);
            boolean sharesTexture = false;
            for (String tex : baseline) {
                if (other.contains(tex)) {
                    sharesTexture = true;
                    break;
                }
                String baseStem = stripTrailingDigits(tex);
                for (String otherTex : other) {
                    if (baseStem.equals(stripTrailingDigits(otherTex))) {
                        sharesTexture = true;
                        break;
                    }
                }
                if (sharesTexture) {
                    break;
                }
            }
            if (!sharesTexture) {
                failures.add(blockId + ": variant models share no common texture (" + baseline + " vs " + other + ")");
            }
        }
    }

    private static String stripTrailingDigits(String textureId) {
        int end = textureId.length();
        while (end > 0 && Character.isDigit(textureId.charAt(end - 1))) {
            end--;
        }
        return textureId.substring(0, end);
    }

    private static Set<String> collectItemModelSemanticRefs(String itemModelKey, Map<String, JsonObject> allModels) {
        Set<String> refs = new LinkedHashSet<>();
        String current = itemModelKey;
        Set<String> visited = new HashSet<>();
        while (current != null && visited.add(current)) {
            JsonObject model = allModels.get(current);
            if (model == null) {
                break;
            }
            if (model.has("textures") && model.get("textures").isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : model.getAsJsonObject("textures").entrySet()) {
                    if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isString()) {
                        String val = e.getValue().getAsString();
                        if (!val.startsWith("#")) {
                            refs.add(val);
                        }
                    }
                }
            }
            if (model.has("parent") && model.get("parent").isJsonPrimitive()
                    && model.get("parent").getAsJsonPrimitive().isString()) {
                String parent = model.get("parent").getAsString();
                refs.add(parent);
                if (parent.startsWith(MOD_PREFIX)) {
                    current = parent.substring(MOD_PREFIX.length());
                } else {
                    break;
                }
            } else {
                break;
            }
        }
        return refs;
    }

    private static boolean faceHasPositiveGeometryArea(String face, double[] dims) {
        return switch (face) {
            case "up", "down" -> dims[0] > 0.0d && dims[2] > 0.0d;
            case "north", "south" -> dims[0] > 0.0d && dims[1] > 0.0d;
            case "east", "west" -> dims[2] > 0.0d && dims[1] > 0.0d;
            default -> false;
        };
    }

    private static void validateFaceUv(String owner, PixelBoxRenderer.FaceUv uv, List<String> failures) {
        if (uv.u1Px() < 0.0f || uv.u1Px() > 16.0f || uv.u2Px() < 0.0f || uv.u2Px() > 16.0f
                || uv.v1Px() < 0.0f || uv.v1Px() > 16.0f || uv.v2Px() < 0.0f || uv.v2Px() > 16.0f) {
            failures.add(owner + ": FaceUv out of [0, 16] bounds: " + uv);
        }
        if (uv.u1Px() >= uv.u2Px() || uv.v1Px() >= uv.v2Px()) {
            failures.add(owner + ": FaceUv is inverted or zero-area: " + uv);
        }
    }

    private static int validateBoxFaceUvs(String owner, PixelBoxRenderer.BoxFaceUvs box, List<String> failures) {
        int count = 0;
        Map<String, PixelBoxRenderer.FaceUv> faces = new LinkedHashMap<>();
        faces.put("up", box.up());
        faces.put("down", box.down());
        faces.put("north", box.north());
        faces.put("south", box.south());
        faces.put("west", box.west());
        faces.put("east", box.east());
        for (Map.Entry<String, PixelBoxRenderer.FaceUv> entry : faces.entrySet()) {
            if (entry.getValue() != null) {
                count++;
                validateFaceUv(owner + "." + entry.getKey(), entry.getValue(), failures);
            }
        }
        assertNotNull(box);
        return count;
    }

    private static Map<String, String> resolveModelTextures(
            String modelKey,
            Map<String, JsonObject> allModels,
            int depth
    ) {
        Map<String, String> result = new LinkedHashMap<>();
        if (depth > 12 || !allModels.containsKey(modelKey)) {
            return result;
        }
        JsonObject model = allModels.get(modelKey);
        if (model.has("parent") && model.get("parent").isJsonPrimitive()
                && model.get("parent").getAsJsonPrimitive().isString()) {
            String parent = model.get("parent").getAsString();
            if (parent.startsWith(MOD_PREFIX)) {
                result.putAll(resolveModelTextures(parent.substring(MOD_PREFIX.length()), allModels, depth + 1));
            }
        }
        if (model.has("textures") && model.get("textures").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : model.getAsJsonObject("textures").entrySet()) {
                if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isString()) {
                    result.put(e.getKey(), e.getValue().getAsString());
                }
            }
        }
        for (String key : new ArrayList<>(result.keySet())) {
            String val = result.get(key);
            Set<String> seen = new HashSet<>();
            while (val != null && val.startsWith("#") && result.containsKey(val.substring(1)) && seen.add(val)) {
                val = result.get(val.substring(1));
            }
            if (val != null) {
                result.put(key, val);
            }
        }
        return result;
    }

    private static Set<String> collectAllReferencedModels(JsonObject blockstate) {
        Set<String> models = new TreeSet<>();
        if (blockstate.has("variants") && blockstate.get("variants").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : blockstate.getAsJsonObject("variants").entrySet()) {
                collectApplyModelRefs(e.getValue(), models);
            }
        }
        if (blockstate.has("multipart") && blockstate.get("multipart").isJsonArray()) {
            for (JsonElement part : blockstate.getAsJsonArray("multipart")) {
                if (part.isJsonObject() && part.getAsJsonObject().has("apply")) {
                    collectApplyModelRefs(part.getAsJsonObject().get("apply"), models);
                }
            }
        }
        return models;
    }

    private static void collectApplyModelRefs(JsonElement apply, Set<String> out) {
        if (apply.isJsonArray()) {
            for (JsonElement elem : apply.getAsJsonArray()) {
                collectApplyModelRefs(elem, out);
            }
        } else if (apply.isJsonObject()) {
            JsonObject obj = apply.getAsJsonObject();
            if (obj.has("model") && obj.get("model").isJsonPrimitive()
                    && obj.get("model").getAsJsonPrimitive().isString()) {
                out.add(obj.get("model").getAsString());
            }
        }
    }

    private static void validateCeilingRotation(
            String fileName,
            String variantKey,
            JsonElement apply,
            int expectedY,
            List<String> failures
    ) {
        if (apply.isJsonArray()) {
            for (JsonElement elem : apply.getAsJsonArray()) {
                validateCeilingRotation(fileName, variantKey, elem, expectedY, failures);
            }
            return;
        }
        if (!apply.isJsonObject()) {
            return;
        }
        JsonObject obj = apply.getAsJsonObject();
        int x = obj.has("x") ? obj.get("x").getAsInt() : 0;
        int y = obj.has("y") ? obj.get("y").getAsInt() : 0;
        if (x != 180 || y != expectedY) {
            failures.add(fileName + " [" + variantKey + "] ceiling rotation (x=" + x + ", y=" + y
                    + ") != vanilla (x=180, y=" + expectedY + ")");
        }
    }

    private static Map<String, String> parseVariantKeyProperties(String variantKey) {
        Map<String, String> props = new HashMap<>();
        if (variantKey == null || variantKey.isEmpty()) {
            return props;
        }
        for (String pair : variantKey.split(",")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && eq < pair.length() - 1) {
                props.put(pair.substring(0, eq), pair.substring(eq + 1));
            }
        }
        return props;
    }

    private static Map<String, JsonObject> loadAllModels(Path modelsRoot) throws IOException {
        Map<String, JsonObject> result = new TreeMap<>();
        for (Path file : listJsonFilesRecursive(modelsRoot)) {
            String rel = modelsRoot.relativize(file).toString().replace('\\', '/');
            result.put(rel.substring(0, rel.length() - ".json".length()), parseJsonObject(file));
        }
        return result;
    }

    private static List<Path> listJsonFiles(Path dir) throws IOException {
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();
        }
    }

    private static List<Path> listJsonFilesRecursive(Path dir) throws IOException {
        try (Stream<Path> stream = Files.walk(dir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();
        }
    }

    private static JsonObject parseJsonObject(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Path resolveModAssetsRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources/assets/" + InfinityButtons.MOD_ID);
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources/assets/" + InfinityButtons.MOD_ID
                + " from " + Path.of("").toAbsolutePath());
    }
}
