package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
//? if >=1.21.4 {
/*import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
*///?}
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
//? if >=1.21.4 {
/*import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModels;
*///?}
//? if >=1.21.5 {
/*import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.BlockStateModel;
*///?}
import net.minecraft.core.particles.ParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
//? if >=1.21.4 {
/*import java.io.InputStream;
*///?}
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AssetIntegrityTest {

    private static final String MOD_PREFIX = InfinityButtons.MOD_ID + ":";
    private static final String MINECRAFT_PREFIX = "minecraft:";
    private static final Set<String> CODE_REFERENCED_TEXTURES = Set.of(
            "block/letter_button/characters"
    );
    private static final Set<Integer> VALID_QUADRANTS = Set.of(0, 90, 180, 270);
    private static final double MIN_ELEMENT_COORD = -16.0;
    private static final double MAX_ELEMENT_COORD = 32.0;
    private static final byte[] PNG_SIGNATURE = new byte[]{
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final Pattern RESOURCE_LOCATION_PATTERN = Pattern.compile("^([a-z0-9_.-]+:)?[a-z0-9/._-]+$");
    private static final Map<String, Set<String>> VANILLA_PARENT_TEXTURE_REQUIREMENTS = Map.ofEntries(
            Map.entry("minecraft:block/button", Set.of("texture")),
            Map.entry("minecraft:block/button_pressed", Set.of("texture")),
            Map.entry("minecraft:block/button_inventory", Set.of("texture")),
            Map.entry("minecraft:block/cube_all", Set.of("all")),
            Map.entry("minecraft:block/orientable", Set.of("top", "front", "side")),
            Map.entry("block/orientable", Set.of("top", "front", "side")),
            Map.entry("minecraft:block/orientable_with_bottom", Set.of("top", "bottom", "front", "side")),
            Map.entry("block/orientable_with_bottom", Set.of("top", "bottom", "front", "side")),
            Map.entry("minecraft:block/cube_bottom_top", Set.of("top", "bottom", "side")),
            Map.entry("block/cube_bottom_top", Set.of("top", "bottom", "side")),
            Map.entry("minecraft:block/cube_column", Set.of("end", "side")),
            Map.entry("block/cube_column", Set.of("end", "side")),
            Map.entry("minecraft:block/cube", Set.of("down", "up", "north", "south", "west", "east")),
            Map.entry("block/cube", Set.of("down", "up", "north", "south", "west", "east")),
            Map.entry("minecraft:block/cube_directional", Set.of("down", "up", "north", "south", "west", "east")),
            Map.entry("block/cube_directional", Set.of("down", "up", "north", "south", "west", "east")),
            Map.entry("minecraft:block/template_torch", Set.of("torch")),
            Map.entry("block/template_torch", Set.of("torch")),
            Map.entry("minecraft:block/template_wall_torch", Set.of("torch")),
            Map.entry("block/template_wall_torch", Set.of("torch")),
            Map.entry("minecraft:block/template_lantern", Set.of("lantern")),
            Map.entry("block/template_lantern", Set.of("lantern")),
            Map.entry("minecraft:block/template_hanging_lantern", Set.of("lantern")),
            Map.entry("block/template_hanging_lantern", Set.of("lantern")),
            Map.entry("minecraft:item/generated", Set.of("layer0")),
            Map.entry("minecraft:block/block", Set.of()),
            Map.entry("block/block", Set.of()),
            Map.entry("minecraft:item/lantern", Set.of()),
            Map.entry("minecraft:item/soul_lantern", Set.of())
    );
    private static final Set<String> KNOWN_INVALID_EXTERNAL_MODELS = Set.of(
            "supplementaries:block/brittlestone_bricks",
            "farmersdelight:block/tatami",
            "handcrafted:block/stackable_book",
            "handcrafted:block/bear_trophy",
            "handcrafted:block/blaze_trophy",
            "handcrafted:block/fox_trophy",
            "handcrafted:block/goat_trophy",
            "handcrafted:block/wolf_trophy",
            "handcrafted:block/wither_skeleton_trophy",
            "twilightforest:block/twilight_oak_planks",
            "twilightforest:block/canopy_planks",
            "twilightforest:block/mangrove_planks",
            "twilightforest:block/dark_planks",
            "twilightforest:block/time_planks",
            "twilightforest:block/transformation_planks",
            "twilightforest:block/mining_planks",
            "twilightforest:block/sorting_planks"
    );
    private static final String SINGLE_SLOT_PLANK_SECRET_BUTTON_PARENT =
            MOD_PREFIX + "block/secret_buttons/plank_secret_button";
    private static final String BOOKSHELF_OVERLAY_SECRET_BUTTON_PARENT =
            MOD_PREFIX + "block/secret_buttons/bookshelf_secret_button";
    private static final Set<String> MULTIFACE_VANILLA_PARENTS = Set.of(
            "minecraft:block/orientable",
            "block/orientable",
            "minecraft:block/orientable_with_bottom",
            "block/orientable_with_bottom",
            "minecraft:block/cube_bottom_top",
            "block/cube_bottom_top",
            "minecraft:block/cube_column",
            "block/cube_column",
            "minecraft:block/cube",
            "block/cube",
            "minecraft:block/cube_directional",
            "block/cube_directional"
    );
    private static final Set<String> KNOWN_MULTIFACE_EXTERNAL_MODELS = Set.of(
            "farmersdelight:block/beetroot_crate",
            "farmersdelight:block/cabbage_crate",
            "farmersdelight:block/carrot_crate",
            "farmersdelight:block/onion_crate",
            "farmersdelight:block/potato_crate",
            "farmersdelight:block/tomato_crate",
            "mynethersdelight:block/bullet_pepper_crate"
    );

    @Test
    void testRegisteredBlocksAndItemsHaveMatchingAssetFiles() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path blockstatesDir = assetsRoot.resolve("blockstates");
        Path itemModelsDir = assetsRoot.resolve("models/item");

        Set<String> registeredBlocks = collectRegisteredBlockPaths();
        Set<String> registeredItems = collectRegisteredItemPaths();
        Set<String> loaderExemptIds = TestBlockFactory.collectLoaderExemptBlockAndItemPaths();
        assertFalse(registeredBlocks.isEmpty(), "Expected registered blocks");
        assertFalse(registeredItems.isEmpty(), "Expected registered items");

        List<String> failures = new ArrayList<>();
        for (String blockId : registeredBlocks) {
            Path blockstate = blockstatesDir.resolve(blockId + ".json");
            if (!Files.isRegularFile(blockstate)) {
                failures.add("Missing blockstate for registered block '" + blockId + "': " + blockstate);
            }
        }
        for (String itemId : registeredItems) {
            Path itemModel = itemModelsDir.resolve(itemId + ".json");
            if (!Files.isRegularFile(itemModel)) {
                failures.add("Missing item model for registered item '" + itemId + "': " + itemModel);
            }
        }

        Set<String> blockstateIds = listJsonFileStems(blockstatesDir);
        for (String orphanBlockstate : findOrphanIds(blockstateIds, registeredBlocks, loaderExemptIds)) {
            failures.add("Orphan blockstate not backed by any registered block: " + orphanBlockstate + ".json");
        }
        Set<String> itemModelIds = listJsonFileStems(itemModelsDir);
        for (String orphanItemModel : findOrphanIds(itemModelIds, registeredItems, loaderExemptIds)) {
            failures.add("Orphan item model not backed by any registered item: " + orphanItemModel + ".json");
        }

        // Static assets/infinitybuttons/items/*.json must not be committed; build.gradle generates them for >=1.21.4.
        Path staticItemsDir = assetsRoot.resolve("items");
        if (Files.exists(staticItemsDir)) {
            failures.add("Static assets/infinitybuttons/items directory should not exist; generated at build time for >=1.21.4");
        }

        //? if >=1.21.4 {
        /*ClassLoader classLoader = AssetIntegrityTest.class.getClassLoader();
        for (String itemId : registeredItems) {
            String resourcePath = "assets/" + InfinityButtons.MOD_ID + "/items/" + itemId + ".json";
            try (InputStream stream = classLoader.getResourceAsStream(resourcePath)) {
                if (stream == null) {
                    failures.add("Missing generated 1.21.4+ client item definition on classpath: " + resourcePath);
                    continue;
                }
                JsonObject json = JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
                        .getAsJsonObject();
                validateClientItemDefinition(resourcePath, json, MOD_PREFIX + "item/" + itemId, failures);
            }
        }
        Path processedItemsDir = resolveProcessedModAssetsRoot().resolve("items");
        if (!Files.isDirectory(processedItemsDir)) {
            failures.add("Missing generated 1.21.4+ client item definitions directory: " + processedItemsDir);
        } else {
            Set<String> generatedItemDefIds = listJsonFileStems(processedItemsDir);
            for (String orphanItemDef : findOrphanIds(generatedItemDefIds, registeredItems, loaderExemptIds)) {
                failures.add("Orphan generated 1.21.4+ client item definition not backed by any registered item: "
                        + orphanItemDef + ".json");
            }
        }
        *///?}

        assertTrue(failures.isEmpty(), () -> "Registration/asset coverage failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testClientItemDefinitionValidatorDetectsMalformedJsonAndOrphans() {
        List<String> orphanDefs = findOrphanIds(
                Set.of("oak_large_button", "stale_client_item_def", "firefly_jar_button"),
                Set.of("oak_large_button"),
                Set.of("firefly_jar_button")
        );
        assertTrue(orphanDefs.contains("stale_client_item_def"),
                "Expected orphan client item definition to be detected, got: " + orphanDefs);
        assertFalse(orphanDefs.contains("oak_large_button"));
        assertFalse(orphanDefs.contains("firefly_jar_button"));

        //? if >=1.21.4 {
        /*JsonObject validDef = JsonParser.parseString(
                """
                {
                  "model": {
                    "type": "minecraft:model",
                    "model": "infinitybuttons:item/oak_large_button"
                  }
                }
                """
        ).getAsJsonObject();
        List<String> validFailures = new ArrayList<>();
        validateClientItemDefinition(
                "assets/infinitybuttons/items/oak_large_button.json",
                validDef,
                "infinitybuttons:item/oak_large_button",
                validFailures
        );
        assertTrue(validFailures.isEmpty(), () -> "Expected valid client item definition to pass, got: " + validFailures);

        JsonObject missingModelField = JsonParser.parseString("{}").getAsJsonObject();
        List<String> missingModelFailures = new ArrayList<>();
        validateClientItemDefinition(
                "assets/infinitybuttons/items/missing_model.json",
                missingModelField,
                "infinitybuttons:item/missing_model",
                missingModelFailures
        );
        assertTrue(missingModelFailures.stream().anyMatch(msg -> msg.contains("ClientItem.CODEC")),
                "Expected ClientItem.CODEC failure for missing model field, got: " + missingModelFailures);

        JsonObject invalidTypeDef = JsonParser.parseString(
                """
                {
                  "model": {
                    "type": "minecraft:nonexistent_item_model_type",
                    "model": "infinitybuttons:item/bad_type"
                  }
                }
                """
        ).getAsJsonObject();
        List<String> invalidTypeFailures = new ArrayList<>();
        validateClientItemDefinition(
                "assets/infinitybuttons/items/bad_type.json",
                invalidTypeDef,
                "infinitybuttons:item/bad_type",
                invalidTypeFailures
        );
        assertTrue(invalidTypeFailures.stream().anyMatch(msg -> msg.contains("ClientItem.CODEC")),
                "Expected ClientItem.CODEC failure for unknown model type, got: " + invalidTypeFailures);

        JsonObject missingModelRef = JsonParser.parseString(
                """
                {
                  "model": {
                    "type": "minecraft:model"
                  }
                }
                """
        ).getAsJsonObject();
        List<String> missingRefFailures = new ArrayList<>();
        validateClientItemDefinition(
                "assets/infinitybuttons/items/missing_ref.json",
                missingModelRef,
                "infinitybuttons:item/missing_ref",
                missingRefFailures
        );
        assertTrue(missingRefFailures.stream().anyMatch(msg -> msg.contains("ClientItem.CODEC")),
                "Expected ClientItem.CODEC failure for missing model reference, got: " + missingRefFailures);
        *///?}
    }

    @Test
    void testBlockstateDefinitionsAreValidAndReferenceExistingModels() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Map<String, JsonObject> allModels = loadAllModels(assetsRoot.resolve("models"));
        List<Path> blockstateFiles = listJsonFiles(assetsRoot.resolve("blockstates"));
        assertFalse(blockstateFiles.isEmpty(), "Expected blockstate JSON files");

        Map<String, Block> registeredBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(registeredBlocks.isEmpty(), "Expected registered block instances");
        assertVanillaClientAssetsAvailable(AssetIntegrityTest::hasClasspathResource);

        List<String> failures = new ArrayList<>();
        for (Path file : blockstateFiles) {
            String fileName = file.getFileName().toString();
            String blockId = fileName.substring(0, fileName.length() - ".json".length());
            JsonObject json = parseJsonObject(file);

            if (json.has("variants")) {
                JsonObject variants = json.getAsJsonObject("variants");
                for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                    validateApplyElement(
                            fileName,
                            "variants[" + entry.getKey() + "]",
                            entry.getValue(),
                            allModels,
                            AssetIntegrityTest::hasClasspathResource,
                            failures
                    );
                }
            }
            if (json.has("multipart")) {
                JsonArray parts = json.getAsJsonArray("multipart");
                for (int i = 0; i < parts.size(); i++) {
                    JsonObject part = parts.get(i).getAsJsonObject();
                    if (part.has("when")) {
                        validateMultipartWhen(fileName, "multipart[" + i + "].when", part.get("when"), failures);
                    }
                    if (part.has("apply")) {
                        validateApplyElement(
                                fileName,
                                "multipart[" + i + "].apply",
                                part.get("apply"),
                                allModels,
                                AssetIntegrityTest::hasClasspathResource,
                                failures
                        );
                    }
                }
            }

            Block registeredBlock = registeredBlocks.get(blockId);
            if (registeredBlock != null) {
                validateBlockstateAgainstStateDefinition(fileName, json, registeredBlock.getStateDefinition(), failures);
            }

            //? if >=1.21.5 {
            /*DataResult<BlockModelDefinition> parsed = BlockModelDefinition.CODEC.parse(JsonOps.INSTANCE, json);
            if (parsed.error().isPresent()) {
                failures.add(fileName + " failed Minecraft 1.21.5 BlockModelDefinition.CODEC: "
                        + parsed.error().get().message());
            } else if (registeredBlock != null && parsed.result().isPresent()) {
                StateDefinition<Block, BlockState> stateDefinition = registeredBlock.getStateDefinition();
                try {
                    Map<BlockState, BlockStateModel.UnbakedRoot> instantiated = parsed.result().get()
                            .instantiate(stateDefinition, () -> fileName);
                    if (!instantiated.keySet().containsAll(stateDefinition.getPossibleStates())) {
                        failures.add(fileName + " BlockModelDefinition.instantiate did not cover all possible states for '"
                                + blockId + "' (covered " + instantiated.size() + " of "
                                + stateDefinition.getPossibleStates().size() + ")");
                    }
                } catch (RuntimeException e) {
                    failures.add(fileName + " failed Minecraft 1.21.5 BlockModelDefinition.instantiate: " + e.getMessage());
                }
            }
            *///?}
        }

        assertTrue(failures.isEmpty(), () -> "Blockstate integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testBlockstateStateDefinitionValidatorDetectsInvalidPropertiesValuesAndIncompleteCoverage() {
        StateDefinition<Block, BlockState> oakButtonDef = Blocks.OAK_BUTTON.getStateDefinition();

        JsonObject invalidVariantProp = JsonParser.parseString(
                """
                {
                  "variants": {
                    "face=floor,facing=north,powered=false,bogus=true": { "model": "minecraft:block/oak_button" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> propFailures = new ArrayList<>();
        validateBlockstateAgainstStateDefinition("test_prop.json", invalidVariantProp, oakButtonDef, propFailures);
        assertTrue(propFailures.stream().anyMatch(msg -> msg.contains("unknown property 'bogus'")));
        assertTrue(propFailures.stream().anyMatch(msg -> msg.contains("uncovered state(s)")));

        JsonObject invalidVariantValue = JsonParser.parseString(
                """
                {
                  "variants": {
                    "face=floor,facing=up,powered=false": { "model": "minecraft:block/oak_button" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> valueFailures = new ArrayList<>();
        validateBlockstateAgainstStateDefinition("test_val.json", invalidVariantValue, oakButtonDef, valueFailures);
        assertTrue(valueFailures.stream().anyMatch(msg -> msg.contains("invalid value 'up' for property 'facing'")));

        JsonObject invalidMultipart = JsonParser.parseString(
                """
                {
                  "multipart": [
                    {
                      "when": { "OR": [ { "face": "floor|invalid_face" }, { "nonexistent": "true" } ] },
                      "apply": { "model": "minecraft:block/oak_button" }
                    }
                  ]
                }
                """
        ).getAsJsonObject();
        List<String> multipartFailures = new ArrayList<>();
        validateBlockstateAgainstStateDefinition("test_mp.json", invalidMultipart, oakButtonDef, multipartFailures);
        assertTrue(multipartFailures.stream().anyMatch(msg -> msg.contains("invalid value 'invalid_face' for property 'face'")));
        assertTrue(multipartFailures.stream().anyMatch(msg -> msg.contains("unknown property 'nonexistent'")));
        assertTrue(multipartFailures.stream().anyMatch(msg -> msg.contains("uncovered state(s)")));
    }

    @Test
    void testModelsHaveValidParentsTexturesAndCompleteVariableBindings() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path resourcesAssetsRoot = assetsRoot.getParent();
        Path modelsRoot = assetsRoot.resolve("models");
        Path texturesRoot = assetsRoot.resolve("textures");
        Map<String, JsonObject> allModels = loadAllModels(modelsRoot);
        Set<String> allTextures = listPngFiles(texturesRoot);
        assertFalse(allModels.isEmpty(), "Expected model JSON files");
        assertFalse(allTextures.isEmpty(), "Expected texture PNG files");

        List<String> failures = new ArrayList<>();
        Predicate<String> vanillaResourceExists = AssetIntegrityTest::hasClasspathResource;
        assertVanillaClientAssetsAvailable(vanillaResourceExists);

        for (Map.Entry<String, JsonObject> entry : allModels.entrySet()) {
            validateModelDefinition(
                    entry.getKey(),
                    entry.getValue(),
                    allModels,
                    allTextures,
                    vanillaResourceExists,
                    failures
            );
        }

        // Validate full parent chains and #var texture bindings for every concrete model (referenced by blockstates or under item/)
        Set<String> concreteModels = new TreeSet<>();
        for (Path bsFile : listJsonFiles(assetsRoot.resolve("blockstates"))) {
            collectModModelReferences(parseJsonObject(bsFile), concreteModels);
        }
        for (String modelKey : allModels.keySet()) {
            if (modelKey.startsWith("item/")) {
                concreteModels.add(modelKey);
            }
        }

        for (String modelKey : concreteModels) {
            validateModelChainBindings(modelKey, allModels, failures);
        }

        // Reachability check: every block/* model must be reachable from blockstates, item models, 1.21.4+ items/*.json, or EMI models
        Set<String> reachableRoots = new TreeSet<>(concreteModels);
        //? if >=1.21.4 {
        /*ClassLoader classLoader = AssetIntegrityTest.class.getClassLoader();
        for (String itemId : collectRegisteredItemPaths()) {
            String resourcePath = "assets/" + InfinityButtons.MOD_ID + "/items/" + itemId + ".json";
            try (InputStream stream = classLoader.getResourceAsStream(resourcePath)) {
                if (stream != null) {
                    JsonObject itemDef = JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
                            .getAsJsonObject();
                    collectModModelReferences(itemDef, reachableRoots);
                }
            }
        }
        *///?}
        Path emiModelsDir = resourcesAssetsRoot.resolve("emi/models");
        if (Files.isDirectory(emiModelsDir)) {
            for (Path emiModel : listJsonFilesRecursive(emiModelsDir)) {
                JsonObject emiJson = parseJsonObject(emiModel);
                collectModModelReferences(emiJson, reachableRoots);
                if (emiJson.has("parent") && emiJson.get("parent").isJsonPrimitive()
                        && emiJson.get("parent").getAsJsonPrimitive().isString()) {
                    String parent = emiJson.get("parent").getAsString();
                    if (parent.startsWith(MOD_PREFIX)) {
                        reachableRoots.add(parent.substring(MOD_PREFIX.length()));
                    }
                }
            }
        }
        for (String orphan : findOrphanBlockModels(allModels, reachableRoots)) {
            failures.add("Orphan block model not referenced by any blockstate, item, or EMI model: " + orphan);
        }

        Set<String> referencedTextures = collectReferencedModTextures(allModels, assetsRoot.resolve("particles"));
        for (String orphanTexture : findOrphanTextures(allTextures, referencedTextures, CODE_REFERENCED_TEXTURES)) {
            failures.add("Orphan texture not referenced by any model, particle, or UI code: " + orphanTexture + ".png");
        }

        assertTrue(failures.isEmpty(), () -> "Model/texture integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testAllBlockModelsHaveValidThreeDimensionalGeometryAndUvRanges() throws IOException {
        Path modelsRoot = resolveModAssetsRoot().resolve("models");
        Path blockModelsRoot = modelsRoot.resolve("block");
        Path itemModelsRoot = modelsRoot.resolve("item");
        assertTrue(Files.isDirectory(blockModelsRoot), "Expected block models directory at " + blockModelsRoot);
        assertTrue(Files.isDirectory(itemModelsRoot), "Expected item models directory at " + itemModelsRoot);

        List<String> failures = new ArrayList<>();
        int checkedBlockModels = 0;
        int checkedItemModels = 0;

        for (Path modelFile : listJsonFilesRecursive(blockModelsRoot)) {
            checkedBlockModels++;
            String rel = blockModelsRoot.relativize(modelFile).toString().replace('\\', '/');
            JsonObject json = parseJsonObject(modelFile);
            validateBlockModelGeometryAndUv(rel, json, AssetIntegrityTest::isAllowedFlatSpritePlaneModel, failures);
        }

        for (Path modelFile : listJsonFilesRecursive(itemModelsRoot)) {
            checkedItemModels++;
            String rel = "item/" + itemModelsRoot.relativize(modelFile).toString().replace('\\', '/');
            JsonObject json = parseJsonObject(modelFile);
            validateBlockModelGeometryAndUv(rel, json, AssetIntegrityTest::isAllowedFlatSpritePlaneModel, failures);
        }

        assertTrue(checkedBlockModels > 0, "Expected block models to be validated");
        assertTrue(checkedItemModels > 0, "Expected item models to be validated");
        assertTrue(failures.isEmpty(), () -> "Model geometry/UV failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testItemModelGeometryAndUvValidatorDetectsInvalidGeometryAndOutOfRangeUv() {
        JsonObject badItemModel = JsonParser.parseString(
                """
                {
                  "elements": [
                    {
                      "from": [-20, 2, 2],
                      "to": [14, 2, 35],
                      "faces": {
                        "up": { "uv": [-2, 0, 18, 16], "texture": "#0" },
                        "down": { "uv": [0, 0, 16], "texture": "#0" }
                      }
                    },
                    {
                      "from": [6, 6, 6],
                      "to": [6, 6, 10]
                    }
                  ]
                }
                """
        ).getAsJsonObject();
        List<String> failures = new ArrayList<>();
        validateBlockModelGeometryAndUv(
                "item/custom_bad_item.json",
                badItemModel,
                AssetIntegrityTest::isAllowedFlatSpritePlaneModel,
                failures
        );
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("from[0]=-20.0 is out of range [-16, 32]")),
                "Expected out-of-range item 'from' coordinate error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("to[2]=35.0 is out of range [-16, 32]")),
                "Expected out-of-range item 'to' coordinate error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("unexpected 0-thickness flat plane")),
                "Expected flat plane item model error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("degenerate line/point element")),
                "Expected degenerate line/point item model error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("UV coordinate out of [0, 16] range (-2.0)")),
                "Expected negative item UV error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("UV coordinate out of [0, 16] range (18.0)")),
                "Expected >16 item UV error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("UV must have 4 entries")),
                "Expected item UV array length error, got: " + failures);
    }

    @Test
    void testBlockstateVanillaModelRefAndVanillaParentTextureRequirements() {
        Map<String, JsonObject> syntheticModels = new LinkedHashMap<>();
        syntheticModels.put("block/valid_orientable", JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/orientable",
                  "textures": {
                    "top": "minecraft:block/oak_planks",
                    "front": "minecraft:block/beehive_front",
                    "side": "minecraft:block/beehive_side"
                  }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/missing_front_orientable", JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/orientable",
                  "textures": {
                    "top": "minecraft:block/oak_planks",
                    "side": "minecraft:block/beehive_side"
                  }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/missing_bottom_crate", JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/cube_bottom_top",
                  "textures": {
                    "top": "minecraft:block/oak_planks",
                    "side": "minecraft:block/oak_planks"
                  }
                }
                """
        ).getAsJsonObject());

        List<String> validOrientableFailures = new ArrayList<>();
        validateModelChainBindings("block/valid_orientable", syntheticModels, validOrientableFailures);
        assertTrue(validOrientableFailures.isEmpty(),
                () -> "Expected valid orientable model to pass, got: " + validOrientableFailures);

        List<String> missingFrontFailures = new ArrayList<>();
        validateModelChainBindings("block/missing_front_orientable", syntheticModels, missingFrontFailures);
        assertTrue(missingFrontFailures.stream().anyMatch(msg -> msg.contains("#front")),
                "Expected missing #front texture slot failure for orientable parent, got: " + missingFrontFailures);

        List<String> missingBottomFailures = new ArrayList<>();
        validateModelChainBindings("block/missing_bottom_crate", syntheticModels, missingBottomFailures);
        assertTrue(missingBottomFailures.stream().anyMatch(msg -> msg.contains("#bottom")),
                "Expected missing #bottom texture slot failure for cube_bottom_top parent, got: " + missingBottomFailures);

        Predicate<String> stubVanilla = path -> "assets/minecraft/models/block/stone_bricks.json".equals(path);
        JsonObject validVanillaApply = JsonParser.parseString(
                """
                { "model": "minecraft:block/stone_bricks" }
                """
        ).getAsJsonObject();
        List<String> validApplyFailures = new ArrayList<>();
        validateApplyObject("valid.json", "variants[pressed=false]", validVanillaApply, syntheticModels, stubVanilla, validApplyFailures);
        assertTrue(validApplyFailures.isEmpty(),
                () -> "Expected existing vanilla blockstate model to pass, got: " + validApplyFailures);

        JsonObject missingVanillaApply = JsonParser.parseString(
                """
                { "model": "minecraft:block/does_not_exist" }
                """
        ).getAsJsonObject();
        List<String> missingApplyFailures = new ArrayList<>();
        validateApplyObject("missing.json", "variants[pressed=false]", missingVanillaApply, syntheticModels, stubVanilla, missingApplyFailures);
        assertTrue(missingApplyFailures.stream().anyMatch(msg -> msg.contains("missing vanilla model 'minecraft:block/does_not_exist'")),
                "Expected missing vanilla blockstate model to be rejected, got: " + missingApplyFailures);
    }

    @Test
    void testBlockModelGeometryValidatorDetectsDegenerateCoreModelsAndOutOfRangeUv() {
        JsonObject flatCoreModel = JsonParser.parseString(
                """
                {
                  "elements": [
                    {
                      "from": [2, 2, 2],
                      "to": [14, 2, 14],
                      "faces": {
                        "up": { "uv": [0, 0, 16, 16], "texture": "#0" }
                      }
                    }
                  ]
                }
                """
        ).getAsJsonObject();
        List<String> flatFailures = new ArrayList<>();
        validateBlockModelGeometryAndUv(
                "core_flat_button.json",
                flatCoreModel,
                AssetIntegrityTest::isAllowedFlatSpritePlaneModel,
                flatFailures
        );
        assertTrue(flatFailures.stream().anyMatch(msg -> msg.contains("unexpected 0-thickness flat plane")),
                "Expected flat core model to be rejected, got: " + flatFailures);

        JsonObject degenerateAndBadUv = JsonParser.parseString(
                """
                {
                  "elements": [
                    {
                      "from": [4, 4, 4],
                      "to": [4, 4, 12],
                      "faces": {
                        "north": { "uv": [-1, 0, 17, 16], "texture": "#0" },
                        "south": { "uv": [0, 0, 16], "texture": "#0" }
                      }
                    },
                    {
                      "from": [10, 0, 0],
                      "to": [2, 4, 4]
                    }
                  ]
                }
                """
        ).getAsJsonObject();
        List<String> badFailures = new ArrayList<>();
        validateBlockModelGeometryAndUv(
                "core_bad_geometry.json",
                degenerateAndBadUv,
                AssetIntegrityTest::isAllowedFlatSpritePlaneModel,
                badFailures
        );
        assertTrue(badFailures.stream().anyMatch(msg -> msg.contains("degenerate line/point element")),
                "Expected degenerate line/point element error, got: " + badFailures);
        assertTrue(badFailures.stream().anyMatch(msg -> msg.contains("UV coordinate out of [0, 16] range (-1.0)")),
                "Expected negative UV error, got: " + badFailures);
        assertTrue(badFailures.stream().anyMatch(msg -> msg.contains("UV coordinate out of [0, 16] range (17.0)")),
                "Expected >16 UV error, got: " + badFailures);
        assertTrue(badFailures.stream().anyMatch(msg -> msg.contains("UV must have 4 entries")),
                "Expected UV array length error, got: " + badFailures);
        assertTrue(badFailures.stream().anyMatch(msg -> msg.contains("inverted axis 0")),
                "Expected inverted axis error, got: " + badFailures);
    }

    private static boolean isAllowedFlatSpritePlaneModel(String rel) {
        // Intentional 0-thickness cutout sprite/decal planes verified against vanilla & upstream Blockbench models:
        // - lantern_button_pressed.json / soul_lantern_button_pressed.json: crossed 45-degree lantern chain links (matches vanilla template_lantern)
        // - console_buttons/*.json: flat cutout front-flap/tab plane on console button models
        // - letter_buttons/*.json: flat cutout glyph overlay decal hovering 0.01 above the button face
        // - compat Blockbench cutout sprite planes: crossed plant planes, cloth flaps, cup handle, trophy sprites
        if (rel.startsWith("letter_buttons/") || rel.startsWith("console_buttons/")) {
            return true;
        }
        return Set.of(
                "lantern_button_pressed.json",
                "soul_lantern_button_pressed.json",
                "handcrafted/props/berry_jam_jar_pressed.json",
                "handcrafted/props/terracotta_cup_pressed.json",
                "handcrafted/trophies/blaze_trophy_pressed.json",
                "handcrafted/trophies/goat_trophy_pressed.json",
                "mynethersdelight/potted_bullet_pepper_pressed.json"
        ).contains(rel);
    }

    private static void validateBlockModelGeometryAndUv(
            String rel,
            JsonObject json,
            Predicate<String> allowFlatSpritePlane,
            List<String> failures
    ) {
        if (!json.has("elements") || !json.get("elements").isJsonArray()) {
            return;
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
            int zeroAxes = 0;
            for (int axis = 0; axis < 3; axis++) {
                double fromCoord = from.get(axis).getAsDouble();
                double toCoord = to.get(axis).getAsDouble();
                if (fromCoord < MIN_ELEMENT_COORD || fromCoord > MAX_ELEMENT_COORD) {
                    failures.add(rel + " elem[" + i + "]: from[" + axis + "]=" + fromCoord
                            + " is out of range [-16, 32]");
                }
                if (toCoord < MIN_ELEMENT_COORD || toCoord > MAX_ELEMENT_COORD) {
                    failures.add(rel + " elem[" + i + "]: to[" + axis + "]=" + toCoord
                            + " is out of range [-16, 32]");
                }
                float delta = (float) (toCoord - fromCoord);
                if (delta < 0.0f) {
                    failures.add(rel + " elem[" + i + "]: inverted axis " + axis + " (delta=" + delta + ")");
                } else if (delta == 0.0f) {
                    zeroAxes++;
                }
            }
            if (zeroAxes > 1) {
                failures.add(rel + " elem[" + i + "]: degenerate line/point element (zeroAxes=" + zeroAxes + ")");
            } else if (zeroAxes == 1 && !allowFlatSpritePlane.test(rel)) {
                failures.add(rel + " elem[" + i + "]: unexpected 0-thickness flat plane element");
            }

            if (elem.has("faces") && elem.get("faces").isJsonObject()) {
                for (Map.Entry<String, JsonElement> faceEntry : elem.getAsJsonObject("faces").entrySet()) {
                    JsonObject faceObj = faceEntry.getValue().getAsJsonObject();
                    if (!faceObj.has("uv")) {
                        continue;
                    }
                    JsonArray uv = faceObj.getAsJsonArray("uv");
                    if (uv.size() != 4) {
                        failures.add(rel + " elem[" + i + "]." + faceEntry.getKey() + ": UV must have 4 entries");
                        continue;
                    }
                    for (int u = 0; u < 4; u++) {
                        float val = uv.get(u).getAsFloat();
                        if (val < 0.0f || val > 16.0f) {
                            failures.add(rel + " elem[" + i + "]." + faceEntry.getKey()
                                    + ": UV coordinate out of [0, 16] range (" + val + ")");
                        }
                    }
                }
            }
        }
    }

    //? if >=1.21.4 {
    /*private static boolean clientItemModelsBootstrapped;

    private static synchronized void ensureClientItemModelsBootstrapped() {
        if (!clientItemModelsBootstrapped) {
            ItemModels.bootstrap();
            clientItemModelsBootstrapped = true;
        }
    }

    private static void validateClientItemDefinition(
            String resourcePath,
            JsonObject json,
            String expectedModelRef,
            List<String> failures
    ) {
        ensureClientItemModelsBootstrapped();
        DataResult<ClientItem> parsed = ClientItem.CODEC.parse(JsonOps.INSTANCE, json);
        if (parsed.error().isPresent()) {
            failures.add(resourcePath + " failed Minecraft 1.21.4+ ClientItem.CODEC: "
                    + parsed.error().get().message());
            return;
        }
        JsonObject modelObj = json.has("model") && json.get("model").isJsonObject()
                ? json.getAsJsonObject("model")
                : null;
        if (modelObj == null
                || !modelObj.has("type")
                || !"minecraft:model".equals(modelObj.get("type").getAsString())
                || !modelObj.has("model")
                || !expectedModelRef.equals(modelObj.get("model").getAsString())) {
            failures.add("Invalid generated client item definition in " + resourcePath
                    + " (expected model '" + expectedModelRef + "'): " + json);
        }
    }

    private static Path resolveProcessedModAssetsRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("build/resources/main/assets/" + InfinityButtons.MOD_ID);
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate build/resources/main/assets/" + InfinityButtons.MOD_ID
                + " from " + Path.of("").toAbsolutePath());
    }
    *///?}

    @Test
    void testModelValidatorDetectsBlacklistedParentNonNamespacedRenderTypeOutOfBoundsGeometryAndOrphans() {
        Map<String, JsonObject> syntheticModels = new LinkedHashMap<>();
        syntheticModels.put("block/bad_parent", JsonParser.parseString(
                """
                {
                  "parent": "handcrafted:block/bear_trophy",
                  "render_type": "cutout",
                  "elements": [
                    { "from": [-17, 0, 0], "to": [16, 33, 16] }
                  ]
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/template_parent", JsonParser.parseString(
                """
                {
                  "render_type": "minecraft:cutout",
                  "elements": [
                    { "from": [-16, 0, 0], "to": [32, 16, 16] }
                  ]
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/used_child", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/template_parent"
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/orphan_model", JsonParser.parseString("{}").getAsJsonObject());

        List<String> failures = new ArrayList<>();
        Predicate<String> vanillaResourceExists = AssetIntegrityTest::hasClasspathResource;
        validateModelDefinition(
                "block/bad_parent",
                syntheticModels.get("block/bad_parent"),
                syntheticModels,
                Set.of(),
                vanillaResourceExists,
                failures
        );
        validateModelDefinition(
                "block/template_parent",
                syntheticModels.get("block/template_parent"),
                syntheticModels,
                Set.of(),
                vanillaResourceExists,
                failures
        );

        assertTrue(failures.stream().anyMatch(msg -> msg.contains("known-invalid external parent")));
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("non-namespaced render_type")));
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("out of range [-16, 32]")));
        assertFalse(failures.stream().anyMatch(msg -> msg.startsWith("block/template_parent:")));

        List<String> orphans = findOrphanBlockModels(syntheticModels, Set.of("block/used_child"));
        assertTrue(orphans.contains("block/orphan_model"));
        assertFalse(orphans.contains("block/used_child"));
        assertFalse(orphans.contains("block/template_parent"));
    }

    @Test
    void testVanillaClasspathValidatorDetectsMissingMinecraftParentsAndTextures() {
        Predicate<String> vanillaResourceExists = AssetIntegrityTest::hasClasspathResource;
        assertVanillaClientAssetsAvailable(vanillaResourceExists);

        JsonObject validVanillaModel = JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/button",
                  "textures": {
                    "texture": "minecraft:block/stone"
                  }
                }
                """
        ).getAsJsonObject();
        List<String> validFailures = new ArrayList<>();
        validateModelDefinition(
                "block/valid_vanilla",
                validVanillaModel,
                Map.of(),
                Set.of(),
                vanillaResourceExists,
                validFailures
        );
        assertTrue(validFailures.isEmpty(), () -> "Expected valid vanilla references to pass, got: " + validFailures);

        JsonObject invalidVanillaModel = JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/nonexistent_parent_model",
                  "textures": {
                    "texture": "minecraft:block/nonexistent_vanilla_texture"
                  }
                }
                """
        ).getAsJsonObject();
        List<String> invalidFailures = new ArrayList<>();
        validateModelDefinition(
                "block/invalid_vanilla",
                invalidVanillaModel,
                Map.of(),
                Set.of(),
                vanillaResourceExists,
                invalidFailures
        );
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("missing vanilla parent model 'minecraft:block/nonexistent_parent_model'")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("missing vanilla texture 'minecraft:block/nonexistent_vanilla_texture'")));
    }

    @Test
    void testOrphanAssetAndEmiParityValidatorsDetectOrphansAndMismatches() {
        List<String> orphanBlockstates = findOrphanIds(
                Set.of("oak_large_button", "stale_button", "firefly_jar_button"),
                Set.of("oak_large_button"),
                Set.of("firefly_jar_button")
        );
        assertTrue(orphanBlockstates.contains("stale_button"));
        assertFalse(orphanBlockstates.contains("oak_large_button"));
        assertFalse(orphanBlockstates.contains("firefly_jar_button"));

        List<String> orphanTextures = findOrphanTextures(
                Set.of("block/used_tex", "block/gui_tex", "block/unused_tex"),
                Set.of("block/used_tex"),
                Set.of("block/gui_tex")
        );
        assertTrue(orphanTextures.contains("block/unused_tex"));
        assertFalse(orphanTextures.contains("block/used_tex"));
        assertFalse(orphanTextures.contains("block/gui_tex"));

        List<String> emiParityFailures = new ArrayList<>();
        validateEmiTagModelParity(
                Set.of("copper_buttons", "missing_emi_tag"),
                Set.of("copper_buttons", "extra_emi_tag"),
                emiParityFailures
        );
        assertTrue(emiParityFailures.stream().anyMatch(msg -> msg.contains("missing_emi_tag")));
        assertTrue(emiParityFailures.stream().anyMatch(msg -> msg.contains("extra_emi_tag")));

        List<String> validEmiParityFailures = new ArrayList<>();
        validateEmiTagModelParity(
                Set.of("copper_buttons", "secret_buttons"),
                Set.of("copper_buttons", "secret_buttons"),
                validEmiParityFailures
        );
        assertTrue(validEmiParityFailures.isEmpty(), () -> "Expected exact EMI tag parity to pass, got: " + validEmiParityFailures);
    }

    @Test
    void testTexturesAndAnimationMcmetaAreValid() throws IOException {
        Path texturesRoot = resolveModAssetsRoot().resolve("textures");
        assertTrue(Files.isDirectory(texturesRoot), "Expected textures directory at " + texturesRoot);

        List<String> failures = new ArrayList<>();
        Map<String, int[]> pngDimensions = new TreeMap<>();

        try (Stream<Path> stream = Files.walk(texturesRoot)) {
            List<Path> pngFiles = stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".png"))
                    .sorted()
                    .toList();
            assertFalse(pngFiles.isEmpty(), "Expected PNG texture files");
            for (Path pngFile : pngFiles) {
                String rel = texturesRoot.relativize(pngFile).toString().replace('\\', '/');
                int[] dims = validatePngBytes(rel, Files.readAllBytes(pngFile), failures);
                if (dims != null) {
                    pngDimensions.put(rel, dims);
                }
            }
        }

        try (Stream<Path> stream = Files.walk(texturesRoot)) {
            List<Path> mcmetaFiles = stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".png.mcmeta"))
                    .sorted()
                    .toList();
            for (Path mcmetaFile : mcmetaFiles) {
                String relMcmeta = texturesRoot.relativize(mcmetaFile).toString().replace('\\', '/');
                String relPng = relMcmeta.substring(0, relMcmeta.length() - ".mcmeta".length());
                int[] dims = pngDimensions.get(relPng);
                if (dims == null) {
                    failures.add(relMcmeta + ": missing or invalid corresponding PNG '" + relPng + "'");
                    continue;
                }
                JsonElement parsed = JsonParser.parseString(Files.readString(mcmetaFile, StandardCharsets.UTF_8));
                validateAnimationMcmeta(relMcmeta, parsed, dims[0], dims[1], failures);
            }
        }

        assertTrue(failures.isEmpty(), () -> "Texture/mcmeta integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testTextureAndMcmetaValidatorDetectsCorruptPngAndInvalidAnimationFrames() {
        List<String> pngFailures = new ArrayList<>();
        validatePngBytes("bad.png", new byte[]{0, 1, 2, 3}, pngFailures);
        assertTrue(pngFailures.stream().anyMatch(msg -> msg.contains("invalid PNG header")));

        byte[] zeroDimPng = new byte[24];
        System.arraycopy(PNG_SIGNATURE, 0, zeroDimPng, 0, PNG_SIGNATURE.length);
        zeroDimPng[12] = 'I';
        zeroDimPng[13] = 'H';
        zeroDimPng[14] = 'D';
        zeroDimPng[15] = 'R';
        List<String> dimFailures = new ArrayList<>();
        validatePngBytes("zero.png", zeroDimPng, dimFailures);
        assertTrue(dimFailures.stream().anyMatch(msg -> msg.contains("non-positive dimensions")));

        List<String> mcmetaFailures = new ArrayList<>();
        JsonElement badDivisibility = JsonParser.parseString(
                """
                { "animation": { "width": 12, "height": 12 } }
                """
        );
        validateAnimationMcmeta("bad_div.png.mcmeta", badDivisibility, 16, 64, mcmetaFailures);
        assertTrue(mcmetaFailures.stream().anyMatch(msg -> msg.contains("not divisible")));

        List<String> frameFailures = new ArrayList<>();
        JsonElement outOfBoundsFrames = JsonParser.parseString(
                """
                { "animation": { "frametime": 2, "frames": [0, 1, 4, { "index": -1, "time": 0 }] } }
                """
        );
        validateAnimationMcmeta("bad_frames.png.mcmeta", outOfBoundsFrames, 16, 64, frameFailures);
        assertTrue(frameFailures.stream().anyMatch(msg -> msg.contains("frame index 4 out of bounds")));
        assertTrue(frameFailures.stream().anyMatch(msg -> msg.contains("frame index -1 out of bounds")));
        assertTrue(frameFailures.stream().anyMatch(msg -> msg.contains("frame time must be >= 1")));
    }

    @Test
    void testParticlesAndEmiAssetsReferenceExistingResources() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path resourcesAssetsRoot = assetsRoot.getParent();
        Map<String, JsonObject> allModels = loadAllModels(assetsRoot.resolve("models"));
        Set<String> allTextures = listPngFiles(assetsRoot.resolve("textures"));

        List<String> failures = new ArrayList<>();

        Path particlesDir = assetsRoot.resolve("particles");
        Set<String> registeredParticles = collectRegisteredParticlePaths();
        assertFalse(registeredParticles.isEmpty(), "Expected registered particle types");
        for (String particleId : registeredParticles) {
            Path particleFile = particlesDir.resolve(particleId + ".json");
            if (!Files.isRegularFile(particleFile)) {
                failures.add("Missing particle definition for registered particle '" + particleId + "': " + particleFile);
                continue;
            }
            JsonObject json = parseJsonObject(particleFile);
            if (!json.has("textures") || !json.get("textures").isJsonArray() || json.getAsJsonArray("textures").isEmpty()) {
                failures.add(particleFile.getFileName() + ": registered particle '" + particleId + "' must declare a non-empty 'textures' array");
                continue;
            }
            validateParticleTextures(particleFile, json.getAsJsonArray("textures"), allTextures, failures);
        }

        if (Files.isDirectory(particlesDir)) {
            Set<String> particleFileIds = listJsonFileStems(particlesDir);
            for (String orphanParticle : findOrphanIds(particleFileIds, registeredParticles, Set.of())) {
                failures.add("Orphan particle definition not registered in InfinityButtonsParticleTypes: "
                        + orphanParticle + ".json");
            }
            for (Path particleFile : listJsonFiles(particlesDir)) {
                JsonObject json = parseJsonObject(particleFile);
                if (json.has("textures") && json.get("textures").isJsonArray()) {
                    validateParticleTextures(particleFile, json.getAsJsonArray("textures"), allTextures, failures);
                }
            }
        }

        Path emiModelsDir = resourcesAssetsRoot.resolve("emi/models");
        if (Files.isDirectory(emiModelsDir)) {
            for (Path emiModel : listJsonFilesRecursive(emiModelsDir)) {
                JsonObject json = parseJsonObject(emiModel);
                if (json.has("parent")) {
                    String parent = json.get("parent").getAsString();
                    if (parent.startsWith(MOD_PREFIX)) {
                        String parentPath = parent.substring(MOD_PREFIX.length());
                        if (!allModels.containsKey(parentPath)) {
                            failures.add("EMI model " + emiModel.getFileName() + ": missing parent '" + parent + "'");
                        }
                    }
                }
            }
        }

        Path itemTagsDir = resolveModDataRoot().resolve("tags/item");
        Path emiTagModelsDir = resourcesAssetsRoot.resolve("emi/models/item/tags/" + InfinityButtons.MOD_ID);
        assertTrue(Files.isDirectory(itemTagsDir), "Expected item tags directory at " + itemTagsDir);
        assertTrue(Files.isDirectory(emiTagModelsDir), "Expected EMI tag models directory at " + emiTagModelsDir);
        Set<String> itemTagNames = listJsonFileStems(itemTagsDir);
        Set<String> emiTagModelNames = listJsonFileStems(emiTagModelsDir);
        assertFalse(itemTagNames.isEmpty(), "Expected item tag files under " + itemTagsDir);
        validateEmiTagModelParity(itemTagNames, emiTagModelNames, failures);

        assertTrue(failures.isEmpty(), () -> "Particle/EMI asset failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testRegisteredSoundsAndSoundDefinitionsReferenceExistingOggFiles() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path soundsJsonPath = assetsRoot.resolve("sounds.json");
        assertTrue(Files.isRegularFile(soundsJsonPath), "Expected sounds.json at " + soundsJsonPath);

        JsonObject soundsJson = parseJsonObject(soundsJsonPath);
        Set<String> registeredSounds = collectRegisteredSoundPaths();
        assertFalse(registeredSounds.isEmpty(), "Expected registered sound events");

        Set<String> allOggFiles = listOggFiles(assetsRoot.resolve("sounds"));
        assertFalse(allOggFiles.isEmpty(), "Expected .ogg sound files under assets/infinitybuttons/sounds");

        Path baseLocalePath = assetsRoot.resolve("lang/en_us.json");
        assertTrue(Files.isRegularFile(baseLocalePath), "Expected en_us.json at " + baseLocalePath);
        Set<String> baseLocaleKeys = parseJsonObject(baseLocalePath).keySet();

        List<String> failures = validateSoundDefinitions(soundsJson, registeredSounds, allOggFiles, baseLocaleKeys);
        assertTrue(failures.isEmpty(), () -> "Sound asset integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testSoundDefinitionValidatorHandlesObjectEntriesEventRefsAndExternalNamespaces() {
        JsonObject validJson = JsonParser.parseString(
                """
                {
                  "custom_click": {
                    "subtitle": "infinitybuttons.subtitle.custom_click",
                    "sounds": [
                      "infinitybuttons:click_a",
                      { "name": "infinitybuttons:sub/click_b", "volume": 0.8, "pitch": 1.1, "stream": false },
                      { "name": "infinitybuttons:indirect_event", "type": "event" },
                      { "name": "minecraft:block.stone_button.click_on", "type": "event" },
                      "minecraft:block/stone_button/click",
                      { "name": "minecraft:random/click", "pitch": 0.9 }
                    ]
                  },
                  "indirect_event": {
                    "sounds": [
                      "infinitybuttons:click_a"
                    ]
                  }
                }
                """
        ).getAsJsonObject();

        List<String> validFailures = validateSoundDefinitions(
                validJson,
                Set.of("custom_click"),
                Set.of("click_a", "sub/click_b"),
                Set.of("infinitybuttons.subtitle.custom_click")
        );
        assertTrue(validFailures.isEmpty(), () -> "Expected no validation errors, got: " + validFailures);

        JsonObject invalidJson = JsonParser.parseString(
                """
                {
                  "missing_ogg": {
                    "subtitle": "infinitybuttons.subtitle.missing_key",
                    "sounds": [
                      "infinitybuttons:does_not_exist",
                      { "name": "infinitybuttons:also_missing", "volume": 0.5 },
                      { "name": "infinitybuttons:missing_event_target", "type": "event" },
                      { "name": "BAD EVENT!", "type": "event" }
                    ]
                  },
                  "empty_sounds": {
                    "sounds": []
                  }
                }
                """
        ).getAsJsonObject();

        List<String> invalidFailures = validateSoundDefinitions(
                invalidJson,
                Set.of("missing_ogg", "empty_sounds", "unlisted_sound"),
                Set.of(),
                Set.of()
        );
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("unlisted_sound")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("empty_sounds")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("does_not_exist")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("also_missing")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("missing_event_target")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("invalid event name")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("infinitybuttons.subtitle.missing_key")));

        JsonObject orphanSoundJson = JsonParser.parseString(
                """
                {
                  "registered_sound": {
                    "sounds": [
                      "infinitybuttons:used_sound"
                    ]
                  },
                  "orphan_event_entry": {
                    "sounds": [
                      "infinitybuttons:used_sound"
                    ]
                  }
                }
                """
        ).getAsJsonObject();
        List<String> orphanSoundFailures = validateSoundDefinitions(
                orphanSoundJson,
                Set.of("registered_sound"),
                Set.of("used_sound", "unused_sound"),
                Set.of()
        );
        assertTrue(orphanSoundFailures.stream().anyMatch(msg -> msg.contains("unused_sound")));
        assertTrue(orphanSoundFailures.stream().anyMatch(msg -> msg.contains("orphan_event_entry")));
    }

    private static void validateParticleTextures(
            Path particleFile,
            JsonArray textures,
            Set<String> allTextures,
            List<String> failures
    ) {
        for (JsonElement elem : textures) {
            if (!elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isString()) {
                failures.add(particleFile.getFileName() + ": non-string particle texture entry " + elem);
                continue;
            }
            String tex = elem.getAsString();
            if (tex.startsWith(MOD_PREFIX)) {
                String particlePath = "particle/" + tex.substring(MOD_PREFIX.length());
                if (!allTextures.contains(particlePath)) {
                    failures.add(particleFile.getFileName() + ": missing particle texture '" + tex + "'");
                }
            }
        }
    }

    private static List<String> validateSoundDefinitions(
            JsonObject soundsJson,
            Set<String> registeredSounds,
            Set<String> allOggFiles,
            Set<String> baseLocaleKeys
    ) {
        List<String> failures = new ArrayList<>();
        for (String soundId : registeredSounds) {
            if (!soundsJson.has(soundId) || !soundsJson.get(soundId).isJsonObject()) {
                failures.add("Missing sounds.json entry for registered sound '" + soundId + "'");
                continue;
            }
            JsonObject def = soundsJson.getAsJsonObject(soundId);
            if (!def.has("sounds") || !def.get("sounds").isJsonArray() || def.getAsJsonArray("sounds").isEmpty()) {
                failures.add("sounds.json entry '" + soundId + "' must declare a non-empty 'sounds' array");
            }
        }

        Set<String> referencedOggFiles = new HashSet<>();
        Set<String> referencedInternalEvents = new HashSet<>();

        for (Map.Entry<String, JsonElement> entry : soundsJson.entrySet()) {
            String soundKey = entry.getKey();
            if (!entry.getValue().isJsonObject()) {
                failures.add("sounds.json entry '" + soundKey + "' is not a JSON object");
                continue;
            }
            JsonObject def = entry.getValue().getAsJsonObject();
            if (def.has("subtitle")) {
                JsonElement subtitleElem = def.get("subtitle");
                if (!subtitleElem.isJsonPrimitive() || !subtitleElem.getAsJsonPrimitive().isString()
                        || subtitleElem.getAsString().isBlank()) {
                    failures.add("sounds.json entry '" + soundKey + "' has invalid non-string or blank 'subtitle'");
                } else {
                    String subtitleKey = subtitleElem.getAsString();
                    if (!baseLocaleKeys.contains(subtitleKey)) {
                        failures.add("sounds.json entry '" + soundKey + "' references missing en_us.json subtitle key '"
                                + subtitleKey + "'");
                    }
                }
            }
            if (!def.has("sounds") || !def.get("sounds").isJsonArray()) {
                failures.add("sounds.json entry '" + soundKey + "' is missing 'sounds' array");
                continue;
            }
            JsonArray soundsArray = def.getAsJsonArray("sounds");
            for (int i = 0; i < soundsArray.size(); i++) {
                JsonElement elem = soundsArray.get(i);
                String soundRef;
                boolean isEvent = false;
                if (elem.isJsonPrimitive() && elem.getAsJsonPrimitive().isString()) {
                    soundRef = elem.getAsString();
                } else if (elem.isJsonObject()) {
                    JsonObject obj = elem.getAsJsonObject();
                    if (obj.has("type") && obj.get("type").isJsonPrimitive()
                            && "event".equals(obj.get("type").getAsString())) {
                        isEvent = true;
                    }
                    if (!obj.has("name") || !obj.get("name").isJsonPrimitive()
                            || !obj.get("name").getAsJsonPrimitive().isString()
                            || obj.get("name").getAsString().isBlank()) {
                        failures.add("sounds.json '" + soundKey + "'[" + i + "]: sound object missing non-blank string 'name'");
                        continue;
                    }
                    soundRef = obj.get("name").getAsString();
                } else {
                    failures.add("sounds.json '" + soundKey + "'[" + i + "]: expected string or object entry");
                    continue;
                }

                if (isEvent) {
                    if (!RESOURCE_LOCATION_PATTERN.matcher(soundRef).matches()) {
                        failures.add("sounds.json '" + soundKey + "'[" + i + "]: invalid event name '" + soundRef + "'");
                        continue;
                    }
                    if (soundRef.startsWith(MOD_PREFIX)) {
                        String targetEvent = soundRef.substring(MOD_PREFIX.length());
                        referencedInternalEvents.add(targetEvent);
                        if (!soundsJson.has(targetEvent) && !registeredSounds.contains(targetEvent)) {
                            failures.add("sounds.json '" + soundKey + "'[" + i + "]: event references missing internal sound event '"
                                    + soundRef + "'");
                        }
                    }
                    continue;
                }

                if (soundRef.startsWith(MOD_PREFIX)) {
                    String oggPath = soundRef.substring(MOD_PREFIX.length());
                    referencedOggFiles.add(oggPath);
                    if (!allOggFiles.contains(oggPath)) {
                        failures.add("sounds.json '" + soundKey + "'[" + i + "]: missing sound file 'assets/"
                                + InfinityButtons.MOD_ID + "/sounds/" + oggPath + ".ogg'");
                    }
                }
            }
        }

        for (String oggPath : new TreeSet<>(allOggFiles)) {
            if (!referencedOggFiles.contains(oggPath)) {
                failures.add("Orphan sound file not referenced in sounds.json: 'assets/"
                        + InfinityButtons.MOD_ID + "/sounds/" + oggPath + ".ogg'");
            }
        }
        for (String soundKey : new TreeSet<>(soundsJson.keySet())) {
            if (!registeredSounds.contains(soundKey) && !referencedInternalEvents.contains(soundKey)) {
                failures.add("Orphan sounds.json entry not registered in InfinityButtonsSounds or referenced as event: '"
                        + soundKey + "'");
            }
        }
        return failures;
    }

    private static void validateModelDefinition(
            String modelKey,
            JsonObject model,
            Map<String, JsonObject> allModels,
            Set<String> allTextures,
            Predicate<String> vanillaResourceExists,
            List<String> failures
    ) {
        if (model.has("parent")) {
            JsonElement parentElem = model.get("parent");
            if (!parentElem.isJsonPrimitive() || !parentElem.getAsJsonPrimitive().isString()
                    || parentElem.getAsString().isBlank()) {
                failures.add(modelKey + ": 'parent' must be a non-blank string");
            } else {
                String parent = parentElem.getAsString();
                if (parent.startsWith(MOD_PREFIX)) {
                    String parentPath = parent.substring(MOD_PREFIX.length());
                    if (!allModels.containsKey(parentPath)) {
                        failures.add(modelKey + ": missing parent model '" + parent + "'");
                    }
                } else if (KNOWN_INVALID_EXTERNAL_MODELS.contains(parent)) {
                    failures.add(modelKey + ": uses known-invalid external parent '" + parent + "'");
                } else if (parent.startsWith(MINECRAFT_PREFIX) || !parent.contains(":")) {
                    String vanillaPath = parent.startsWith(MINECRAFT_PREFIX)
                            ? parent.substring(MINECRAFT_PREFIX.length())
                            : parent;
                    String classpathPath = "assets/minecraft/models/" + vanillaPath + ".json";
                    if (!vanillaResourceExists.test(classpathPath)) {
                        failures.add(modelKey + ": missing vanilla parent model '" + parent
                                + "' (expected on classpath: " + classpathPath + ")");
                    }
                }
            }
        }

        if (model.has("render_type")) {
            JsonElement renderTypeElem = model.get("render_type");
            if (!renderTypeElem.isJsonPrimitive() || !renderTypeElem.getAsJsonPrimitive().isString()) {
                failures.add(modelKey + ": 'render_type' must be a string");
            } else {
                String renderType = renderTypeElem.getAsString();
                int colon = renderType.indexOf(':');
                if (colon <= 0 || colon >= renderType.length() - 1 || !RESOURCE_LOCATION_PATTERN.matcher(renderType).matches()) {
                    failures.add(modelKey + ": non-namespaced render_type '" + renderType + "' (expected e.g. 'minecraft:cutout')");
                }
            }
        }

        if (model.has("elements")) {
            JsonElement elementsElem = model.get("elements");
            if (!elementsElem.isJsonArray()) {
                failures.add(modelKey + ": 'elements' must be a JSON array");
            } else {
                JsonArray elements = elementsElem.getAsJsonArray();
                for (int i = 0; i < elements.size(); i++) {
                    JsonElement elem = elements.get(i);
                    if (!elem.isJsonObject()) {
                        failures.add(modelKey + ": elements[" + i + "] must be a JSON object");
                        continue;
                    }
                    JsonObject elemObj = elem.getAsJsonObject();
                    validateElementCoords(modelKey, i, "from", elemObj.get("from"), failures);
                    validateElementCoords(modelKey, i, "to", elemObj.get("to"), failures);
                }
            }
        }

        if (model.has("textures")) {
            JsonObject textures = model.getAsJsonObject("textures");
            for (Map.Entry<String, JsonElement> texEntry : textures.entrySet()) {
                String texKey = texEntry.getKey();
                if (!texEntry.getValue().isJsonPrimitive() || !texEntry.getValue().getAsJsonPrimitive().isString()) {
                    failures.add(modelKey + ": texture '" + texKey + "' is not a string");
                    continue;
                }
                String texVal = texEntry.getValue().getAsString();
                if (texVal.startsWith("#")) {
                    continue;
                }
                if (texVal.endsWith(".png")) {
                    failures.add(modelKey + ": texture '" + texKey + "' must not end with .png (" + texVal + ")");
                }
                int colon = texVal.indexOf(':');
                if (colon <= 0) {
                    failures.add(modelKey + ": texture '" + texKey + "' is missing explicit namespace (" + texVal + ")");
                    continue;
                }
                String namespace = texVal.substring(0, colon);
                String path = texVal.substring(colon + 1);
                if (path.startsWith("blocks/") || path.startsWith("items/")) {
                    failures.add(modelKey + ": texture '" + texKey + "' uses legacy plural prefix (" + texVal + ")");
                }
                if (CompatTestIds.KNOWN_INVALID_EXTERNAL_TEXTURES.contains(texVal)) {
                    failures.add(modelKey + ": texture '" + texKey + "' uses known-invalid external path (" + texVal + ")");
                }
                if (InfinityButtons.MOD_ID.equals(namespace) && !allTextures.contains(path)) {
                    failures.add(modelKey + ": missing mod texture '" + texVal + "' (key '" + texKey + "')");
                } else if ("minecraft".equals(namespace)) {
                    String classpathPath = "assets/minecraft/textures/" + path + ".png";
                    if (!vanillaResourceExists.test(classpathPath)) {
                        failures.add(modelKey + ": missing vanilla texture '" + texVal
                                + "' (key '" + texKey + "', expected on classpath: " + classpathPath + ")");
                    }
                }
            }
        }
    }

    private static void validateElementCoords(
            String modelKey,
            int elementIndex,
            String fieldName,
            JsonElement coordsElem,
            List<String> failures
    ) {
        if (coordsElem == null) {
            return;
        }
        if (!coordsElem.isJsonArray() || coordsElem.getAsJsonArray().size() != 3) {
            failures.add(modelKey + ": elements[" + elementIndex + "]." + fieldName + " must be a 3-element array");
            return;
        }
        JsonArray coords = coordsElem.getAsJsonArray();
        for (int axis = 0; axis < 3; axis++) {
            JsonElement c = coords.get(axis);
            if (!c.isJsonPrimitive() || !c.getAsJsonPrimitive().isNumber()) {
                failures.add(modelKey + ": elements[" + elementIndex + "]." + fieldName + "[" + axis + "] must be a number");
                continue;
            }
            double val = c.getAsDouble();
            if (val < MIN_ELEMENT_COORD || val > MAX_ELEMENT_COORD) {
                failures.add(modelKey + ": elements[" + elementIndex + "]." + fieldName + "[" + axis + "]=" + val
                        + " is out of range [-16, 32]");
            }
        }
    }

    private static List<String> findOrphanBlockModels(Map<String, JsonObject> allModels, Set<String> rootModelKeys) {
        Set<String> reachable = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>(rootModelKeys);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (!reachable.add(current)) {
                continue;
            }
            JsonObject model = allModels.get(current);
            if (model != null && model.has("parent")
                    && model.get("parent").isJsonPrimitive()
                    && model.get("parent").getAsJsonPrimitive().isString()) {
                String parent = model.get("parent").getAsString();
                if (parent.startsWith(MOD_PREFIX)) {
                    queue.add(parent.substring(MOD_PREFIX.length()));
                }
            }
        }

        List<String> orphans = new ArrayList<>();
        for (String modelKey : allModels.keySet()) {
            if (modelKey.startsWith("block/") && !reachable.contains(modelKey)) {
                orphans.add(modelKey);
            }
        }
        return orphans;
    }

    private static List<String> findOrphanIds(
            Set<String> assetIds,
            Set<String> registeredIds,
            Set<String> exemptIds
    ) {
        List<String> orphans = new ArrayList<>();
        for (String id : new TreeSet<>(assetIds)) {
            if (!registeredIds.contains(id) && !exemptIds.contains(id)) {
                orphans.add(id);
            }
        }
        return orphans;
    }

    private static Set<String> collectReferencedModTextures(
            Map<String, JsonObject> allModels,
            Path particlesDir
    ) throws IOException {
        Set<String> referenced = new HashSet<>();
        for (JsonObject model : allModels.values()) {
            if (!model.has("textures") || !model.get("textures").isJsonObject()) {
                continue;
            }
            for (Map.Entry<String, JsonElement> texEntry : model.getAsJsonObject("textures").entrySet()) {
                JsonElement val = texEntry.getValue();
                if (val.isJsonPrimitive() && val.getAsJsonPrimitive().isString()) {
                    String texVal = val.getAsString();
                    if (texVal.startsWith(MOD_PREFIX)) {
                        referenced.add(texVal.substring(MOD_PREFIX.length()));
                    }
                }
            }
        }
        if (Files.isDirectory(particlesDir)) {
            for (Path particleFile : listJsonFiles(particlesDir)) {
                JsonObject json = parseJsonObject(particleFile);
                if (!json.has("textures") || !json.get("textures").isJsonArray()) {
                    continue;
                }
                for (JsonElement elem : json.getAsJsonArray("textures")) {
                    if (elem.isJsonPrimitive() && elem.getAsJsonPrimitive().isString()) {
                        String texVal = elem.getAsString();
                        if (texVal.startsWith(MOD_PREFIX)) {
                            referenced.add("particle/" + texVal.substring(MOD_PREFIX.length()));
                        }
                    }
                }
            }
        }
        return referenced;
    }

    private static List<String> findOrphanTextures(
            Set<String> allTextures,
            Set<String> referencedTextures,
            Set<String> codeReferencedTextures
    ) {
        List<String> orphans = new ArrayList<>();
        for (String texture : new TreeSet<>(allTextures)) {
            if (!referencedTextures.contains(texture) && !codeReferencedTextures.contains(texture)) {
                orphans.add(texture);
            }
        }
        return orphans;
    }

    private static void validateEmiTagModelParity(
            Set<String> itemTagNames,
            Set<String> emiTagModelNames,
            List<String> failures
    ) {
        for (String tagName : new TreeSet<>(itemTagNames)) {
            if (!emiTagModelNames.contains(tagName)) {
                failures.add("Missing EMI tag model for item tag '" + tagName
                        + "' (expected assets/emi/models/item/tags/" + InfinityButtons.MOD_ID + "/" + tagName + ".json)");
            }
        }
        for (String emiTagName : new TreeSet<>(emiTagModelNames)) {
            if (!itemTagNames.contains(emiTagName)) {
                failures.add("Orphan EMI tag model without matching item tag: '" + emiTagName + ".json'");
            }
        }
    }

    private static void assertVanillaClientAssetsAvailable(Predicate<String> vanillaResourceExists) {
        String sentinelModel = "assets/minecraft/models/block/block.json";
        String sentinelTexture = "assets/minecraft/textures/block/stone.png";
        assertTrue(
                vanillaResourceExists.test(sentinelModel) && vanillaResourceExists.test(sentinelTexture),
                "Vanilla Minecraft client assets are missing from the test classpath (expected "
                        + sentinelModel + " and " + sentinelTexture + ")"
        );
    }

    private static boolean hasClasspathResource(String resourcePath) {
        return AssetIntegrityTest.class.getClassLoader().getResource(resourcePath) != null;
    }

    private static Set<String> listJsonFileStems(Path dir) throws IOException {
        Set<String> stems = new TreeSet<>();
        for (Path file : listJsonFiles(dir)) {
            String fileName = file.getFileName().toString();
            stems.add(fileName.substring(0, fileName.length() - ".json".length()));
        }
        return stems;
    }

    private static void validateBlockstateAgainstStateDefinition(
            String fileName,
            JsonObject json,
            StateDefinition<Block, BlockState> stateDefinition,
            List<String> failures
    ) {
        boolean hasVariants = json.has("variants");
        boolean hasMultipart = json.has("multipart");
        if (!hasVariants && !hasMultipart) {
            failures.add(fileName + ": blockstate must define 'variants' or 'multipart'");
            return;
        }

        List<BlockState> allStates = stateDefinition.getPossibleStates();
        Set<BlockState> coveredStates = new HashSet<>();

        if (hasVariants && json.get("variants").isJsonObject()) {
            JsonObject variants = json.getAsJsonObject("variants");
            for (String variantKey : variants.keySet()) {
                Predicate<BlockState> predicate = parseVariantKeyPredicate(fileName, variantKey, stateDefinition, failures);
                if (predicate != null) {
                    for (BlockState state : allStates) {
                        if (predicate.test(state)) {
                            coveredStates.add(state);
                        }
                    }
                }
            }
        }

        if (hasMultipart && json.get("multipart").isJsonArray()) {
            JsonArray parts = json.getAsJsonArray("multipart");
            for (int i = 0; i < parts.size(); i++) {
                JsonElement partElem = parts.get(i);
                if (!partElem.isJsonObject()) {
                    continue;
                }
                JsonObject part = partElem.getAsJsonObject();
                Predicate<BlockState> predicate;
                if (part.has("when")) {
                    predicate = parseMultipartWhenPredicate(
                            fileName,
                            "multipart[" + i + "].when",
                            part.get("when"),
                            stateDefinition,
                            failures
                    );
                } else {
                    predicate = state -> true;
                }
                if (predicate != null) {
                    for (BlockState state : allStates) {
                        if (predicate.test(state)) {
                            coveredStates.add(state);
                        }
                    }
                }
            }
        }

        if (coveredStates.size() < allStates.size()) {
            List<String> uncovered = new ArrayList<>();
            for (BlockState state : allStates) {
                if (!coveredStates.contains(state)) {
                    uncovered.add(state.toString());
                    if (uncovered.size() >= 3) {
                        break;
                    }
                }
            }
            int missingCount = allStates.size() - coveredStates.size();
            failures.add(fileName + ": " + missingCount + " uncovered state(s) in StateDefinition (e.g. "
                    + String.join(", ", uncovered) + ")");
        }
    }

    private static Predicate<BlockState> parseVariantKeyPredicate(
            String fileName,
            String variantKey,
            StateDefinition<Block, BlockState> stateDefinition,
            List<String> failures
    ) {
        if (variantKey.isEmpty()) {
            return state -> true;
        }
        String[] clauses = variantKey.split(",", -1);
        List<Predicate<BlockState>> predicates = new ArrayList<>();
        Set<String> seenProps = new HashSet<>();
        boolean valid = true;

        for (String clause : clauses) {
            int eq = clause.indexOf('=');
            if (eq <= 0 || eq >= clause.length() - 1 || clause.indexOf('=', eq + 1) != -1) {
                failures.add(fileName + " variants[" + variantKey + "]: malformed property clause '" + clause + "'");
                valid = false;
                continue;
            }
            String propName = clause.substring(0, eq);
            String valueStr = clause.substring(eq + 1);
            if (!seenProps.add(propName)) {
                failures.add(fileName + " variants[" + variantKey + "]: duplicate property '" + propName + "'");
                valid = false;
                continue;
            }
            Property<?> property = stateDefinition.getProperty(propName);
            if (property == null) {
                failures.add(fileName + " variants[" + variantKey + "]: unknown property '" + propName + "'");
                valid = false;
                continue;
            }
            Optional<?> parsedVal = property.getValue(valueStr);
            if (parsedVal.isEmpty()) {
                failures.add(fileName + " variants[" + variantKey + "]: invalid value '" + valueStr
                        + "' for property '" + propName + "'");
                valid = false;
                continue;
            }
            Object expected = parsedVal.get();
            predicates.add(state -> state.getValue(property).equals(expected));
        }

        if (!valid) {
            return null;
        }
        return state -> {
            for (Predicate<BlockState> p : predicates) {
                if (!p.test(state)) {
                    return false;
                }
            }
            return true;
        };
    }

    private static Predicate<BlockState> parseMultipartWhenPredicate(
            String fileName,
            String context,
            JsonElement whenElem,
            StateDefinition<Block, BlockState> stateDefinition,
            List<String> failures
    ) {
        if (!whenElem.isJsonObject()) {
            return null;
        }
        JsonObject when = whenElem.getAsJsonObject();
        List<Predicate<BlockState>> clauses = new ArrayList<>();
        boolean valid = true;

        for (Map.Entry<String, JsonElement> entry : when.entrySet()) {
            String key = entry.getKey();
            JsonElement val = entry.getValue();
            if ("AND".equals(key) || "OR".equals(key)) {
                if (!val.isJsonArray()) {
                    valid = false;
                    continue;
                }
                JsonArray arr = val.getAsJsonArray();
                List<Predicate<BlockState>> subPredicates = new ArrayList<>();
                for (int i = 0; i < arr.size(); i++) {
                    Predicate<BlockState> sub = parseMultipartWhenPredicate(
                            fileName,
                            context + "." + key + "[" + i + "]",
                            arr.get(i),
                            stateDefinition,
                            failures
                    );
                    if (sub == null) {
                        valid = false;
                    } else {
                        subPredicates.add(sub);
                    }
                }
                if ("AND".equals(key)) {
                    clauses.add(state -> {
                        for (Predicate<BlockState> sub : subPredicates) {
                            if (!sub.test(state)) {
                                return false;
                            }
                        }
                        return true;
                    });
                } else {
                    clauses.add(state -> {
                        for (Predicate<BlockState> sub : subPredicates) {
                            if (sub.test(state)) {
                                return true;
                            }
                        }
                        return false;
                    });
                }
            } else {
                Property<?> property = stateDefinition.getProperty(key);
                if (property == null) {
                    failures.add(fileName + " " + context + "." + key + ": unknown property '" + key + "'");
                    valid = false;
                    continue;
                }
                if (!val.isJsonPrimitive() || !val.getAsJsonPrimitive().isString()) {
                    valid = false;
                    continue;
                }
                String rawValue = val.getAsString();
                String[] tokens = rawValue.split("\\|", -1);
                Set<Object> allowedValues = new LinkedHashSet<>();
                for (String token : tokens) {
                    Optional<?> parsedVal = property.getValue(token);
                    if (parsedVal.isEmpty()) {
                        failures.add(fileName + " " + context + "." + key + ": invalid value '" + token
                                + "' for property '" + key + "'");
                        valid = false;
                    } else {
                        allowedValues.add(parsedVal.get());
                    }
                }
                clauses.add(state -> allowedValues.contains(state.getValue(property)));
            }
        }

        if (!valid) {
            return null;
        }
        return state -> {
            for (Predicate<BlockState> clause : clauses) {
                if (!clause.test(state)) {
                    return false;
                }
            }
            return true;
        };
    }

    private static int[] validatePngBytes(String fileLabel, byte[] bytes, List<String> failures) {
        if (bytes.length < 24 || !Arrays.equals(bytes, 0, 8, PNG_SIGNATURE, 0, 8)) {
            failures.add(fileLabel + ": invalid PNG header signature");
            return null;
        }
        if (bytes[12] != 'I' || bytes[13] != 'H' || bytes[14] != 'D' || bytes[15] != 'R') {
            failures.add(fileLabel + ": missing IHDR chunk at byte offset 12");
            return null;
        }
        int width = ByteBuffer.wrap(bytes, 16, 4).getInt();
        int height = ByteBuffer.wrap(bytes, 20, 4).getInt();
        if (width <= 0 || height <= 0) {
            failures.add(fileLabel + ": non-positive dimensions (" + width + "x" + height + ")");
            return null;
        }
        return new int[]{width, height};
    }

    private static void validateAnimationMcmeta(
            String fileLabel,
            JsonElement rootElem,
            int imgWidth,
            int imgHeight,
            List<String> failures
    ) {
        if (!rootElem.isJsonObject()) {
            failures.add(fileLabel + ": top-level mcmeta must be a JSON object");
            return;
        }
        JsonObject root = rootElem.getAsJsonObject();
        if (!root.has("animation")) {
            return;
        }
        if (!root.get("animation").isJsonObject()) {
            failures.add(fileLabel + ": 'animation' must be a JSON object");
            return;
        }
        JsonObject anim = root.getAsJsonObject("animation");
        if (anim.has("frametime")) {
            Integer frametime = parsePositiveInt(anim.get("frametime"));
            if (frametime == null) {
                failures.add(fileLabel + ": animation.frametime must be an integer >= 1");
            }
        }

        Integer declaredWidth = null;
        Integer declaredHeight = null;
        if (anim.has("width")) {
            declaredWidth = parsePositiveInt(anim.get("width"));
            if (declaredWidth == null) {
                failures.add(fileLabel + ": animation.width must be an integer >= 1");
                return;
            }
        }
        if (anim.has("height")) {
            declaredHeight = parsePositiveInt(anim.get("height"));
            if (declaredHeight == null) {
                failures.add(fileLabel + ": animation.height must be an integer >= 1");
                return;
            }
        }

        int frameWidth;
        int frameHeight;
        if (declaredWidth != null && declaredHeight != null) {
            frameWidth = declaredWidth;
            frameHeight = declaredHeight;
        } else if (declaredWidth != null) {
            frameWidth = declaredWidth;
            frameHeight = imgHeight;
        } else if (declaredHeight != null) {
            frameWidth = imgWidth;
            frameHeight = declaredHeight;
        } else {
            int square = Math.min(imgWidth, imgHeight);
            frameWidth = square;
            frameHeight = square;
        }

        if (imgWidth % frameWidth != 0 || imgHeight % frameHeight != 0) {
            failures.add(fileLabel + ": texture size " + imgWidth + "x" + imgHeight
                    + " is not divisible by frame size " + frameWidth + "x" + frameHeight);
            return;
        }

        int frameCount = (imgWidth / frameWidth) * (imgHeight / frameHeight);
        if (!anim.has("frames")) {
            return;
        }
        if (!anim.get("frames").isJsonArray()) {
            failures.add(fileLabel + ": animation.frames must be a JSON array");
            return;
        }
        JsonArray frames = anim.getAsJsonArray("frames");
        for (int i = 0; i < frames.size(); i++) {
            JsonElement frameElem = frames.get(i);
            if (frameElem.isJsonPrimitive() && frameElem.getAsJsonPrimitive().isNumber()) {
                Integer idx = parseIntExact(frameElem);
                if (idx == null || idx < 0 || idx >= frameCount) {
                    failures.add(fileLabel + ": frames[" + i + "] frame index " + frameElem
                            + " out of bounds [0, " + frameCount + ")");
                }
            } else if (frameElem.isJsonObject()) {
                JsonObject frameObj = frameElem.getAsJsonObject();
                Integer idx = frameObj.has("index") ? parseIntExact(frameObj.get("index")) : null;
                if (idx == null || idx < 0 || idx >= frameCount) {
                    failures.add(fileLabel + ": frames[" + i + "] frame index " + frameObj.get("index")
                            + " out of bounds [0, " + frameCount + ")");
                }
                if (frameObj.has("time") && parsePositiveInt(frameObj.get("time")) == null) {
                    failures.add(fileLabel + ": frames[" + i + "] frame time must be >= 1");
                }
            } else {
                failures.add(fileLabel + ": frames[" + i + "] must be an integer or object");
            }
        }
    }

    private static Integer parsePositiveInt(JsonElement elem) {
        Integer value = parseIntExact(elem);
        return (value != null && value >= 1) ? value : null;
    }

    private static Integer parseIntExact(JsonElement elem) {
        if (elem == null || !elem.isJsonPrimitive() || !elem.getAsJsonPrimitive().isNumber()) {
            return null;
        }
        double d = elem.getAsDouble();
        int i = elem.getAsInt();
        return d == i ? i : null;
    }

    private static void validateApplyElement(
            String fileName,
            String context,
            JsonElement element,
            Map<String, JsonObject> allModels,
            Predicate<String> vanillaResourceExists,
            List<String> failures
    ) {
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                validateApplyObject(
                        fileName,
                        context + "[" + i + "]",
                        array.get(i).getAsJsonObject(),
                        allModels,
                        vanillaResourceExists,
                        failures
                );
            }
        } else if (element.isJsonObject()) {
            validateApplyObject(fileName, context, element.getAsJsonObject(), allModels, vanillaResourceExists, failures);
        } else {
            failures.add(fileName + " " + context + ": expected object or array");
        }
    }

    private static void validateApplyObject(
            String fileName,
            String context,
            JsonObject apply,
            Map<String, JsonObject> allModels,
            Predicate<String> vanillaResourceExists,
            List<String> failures
    ) {
        if (!apply.has("model") || !apply.get("model").isJsonPrimitive()) {
            failures.add(fileName + " " + context + ": missing 'model'");
        } else {
            String modelRef = apply.get("model").getAsString();
            if (!modelRef.contains(":")) {
                failures.add(fileName + " " + context + ": model reference missing explicit namespace (" + modelRef + ")");
            } else if (modelRef.startsWith(MOD_PREFIX)) {
                String path = modelRef.substring(MOD_PREFIX.length());
                if (!allModels.containsKey(path)) {
                    failures.add(fileName + " " + context + ": missing mod model '" + modelRef + "'");
                }
            } else if (modelRef.startsWith(MINECRAFT_PREFIX)) {
                String vanillaPath = modelRef.substring(MINECRAFT_PREFIX.length());
                String classpathPath = "assets/minecraft/models/" + vanillaPath + ".json";
                if (!vanillaResourceExists.test(classpathPath)) {
                    failures.add(fileName + " " + context + ": missing vanilla model '" + modelRef
                            + "' (expected on classpath: " + classpathPath + ")");
                }
            } else if (KNOWN_INVALID_EXTERNAL_MODELS.contains(modelRef)) {
                failures.add(fileName + " " + context + ": known-invalid external model '" + modelRef + "'");
            }
        }

        for (String axis : List.of("x", "y")) {
            if (apply.has(axis)) {
                int angle = apply.get(axis).getAsInt();
                if (!VALID_QUADRANTS.contains(angle)) {
                    failures.add(fileName + " " + context + ": invalid rotation " + axis + "=" + angle
                            + " (must be 0, 90, 180, or 270 for 1.21.5 Quadrant.CODEC)");
                }
            }
        }
    }

    private static void validateMultipartWhen(
            String fileName,
            String context,
            JsonElement whenElem,
            List<String> failures
    ) {
        if (!whenElem.isJsonObject()) {
            failures.add(fileName + " " + context + ": expected JSON object");
            return;
        }
        JsonObject when = whenElem.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : when.entrySet()) {
            String key = entry.getKey();
            JsonElement val = entry.getValue();
            if ("AND".equals(key) || "OR".equals(key)) {
                if (!val.isJsonArray()) {
                    failures.add(fileName + " " + context + "." + key + ": expected array");
                    continue;
                }
                JsonArray arr = val.getAsJsonArray();
                for (int i = 0; i < arr.size(); i++) {
                    validateMultipartWhen(fileName, context + "." + key + "[" + i + "]", arr.get(i), failures);
                }
            } else if (!val.isJsonPrimitive() || !val.getAsJsonPrimitive().isString()) {
                failures.add(fileName + " " + context + "." + key + ": multipart condition value must be a JSON string (got " + val + ")");
            }
        }
    }

    private static void validateModelChainBindings(
            String modelKey,
            Map<String, JsonObject> allModels,
            List<String> failures
    ) {
        List<Map.Entry<String, JsonObject>> chain = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        String current = modelKey;
        while (current != null) {
            if (!visited.add(current)) {
                failures.add(modelKey + ": cyclic parent chain at '" + current + "'");
                return;
            }
            JsonObject data = allModels.get(current);
            if (data == null) {
                failures.add(modelKey + ": missing parent model '" + current + "'");
                return;
            }
            chain.add(Map.entry(current, data));
            if (!data.has("parent")) {
                break;
            }
            String parent = data.get("parent").getAsString();
            if (parent.startsWith(MOD_PREFIX)) {
                current = parent.substring(MOD_PREFIX.length());
            } else {
                chain.add(Map.entry(parent, new JsonObject()));
                break;
            }
        }

        Collections.reverse(chain);
        Map<String, String> mergedTextures = new HashMap<>();
        Set<String> requiredVars = new TreeSet<>();

        for (Map.Entry<String, JsonObject> node : chain) {
            String name = node.getKey();
            JsonObject data = node.getValue();
            if (VANILLA_PARENT_TEXTURE_REQUIREMENTS.containsKey(name)) {
                requiredVars.addAll(VANILLA_PARENT_TEXTURE_REQUIREMENTS.get(name));
                continue;
            }
            if (data.has("textures")) {
                for (Map.Entry<String, JsonElement> tex : data.getAsJsonObject("textures").entrySet()) {
                    if (tex.getValue().isJsonPrimitive() && tex.getValue().getAsJsonPrimitive().isString()) {
                        mergedTextures.put(tex.getKey(), tex.getValue().getAsString());
                    }
                }
            }
            if (data.has("elements")) {
                for (JsonElement elem : data.getAsJsonArray("elements")) {
                    JsonObject elemObj = elem.getAsJsonObject();
                    if (!elemObj.has("faces")) {
                        continue;
                    }
                    for (Map.Entry<String, JsonElement> faceEntry : elemObj.getAsJsonObject("faces").entrySet()) {
                        JsonObject face = faceEntry.getValue().getAsJsonObject();
                        if (face.has("texture")) {
                            String faceTex = face.get("texture").getAsString();
                            if (faceTex.startsWith("#")) {
                                requiredVars.add(faceTex.substring(1));
                            }
                        }
                    }
                }
            }
        }

        for (String reqVar : requiredVars) {
            String err = resolveTextureVar(reqVar, mergedTextures);
            if (err != null) {
                failures.add(modelKey + ": " + err);
            }
        }
        if (mergedTextures.containsKey("particle")) {
            String err = resolveTextureVar("particle", mergedTextures);
            if (err != null) {
                failures.add(modelKey + ": " + err);
            }
        } else if (modelKey.startsWith("block/") && !modelKey.startsWith("block/letter_buttons/")
                && !VANILLA_PARENT_TEXTURE_REQUIREMENTS.containsKey(chain.get(0).getKey())) {
            failures.add(modelKey + ": concrete block model has no 'particle' texture binding");
        }
    }

    private static String resolveTextureVar(String varName, Map<String, String> textures) {
        Set<String> seen = new HashSet<>();
        String current = varName;
        while (true) {
            if (!seen.add(current)) {
                return "cyclic texture reference '#" + current + "'";
            }
            String value = textures.get(current);
            if (value == null) {
                return "unbound texture variable '#" + current + "'";
            }
            if (!value.startsWith("#")) {
                return null;
            }
            current = value.substring(1);
        }
    }

    private static void collectModModelReferences(JsonElement element, Set<String> out) {
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("model") && obj.get("model").isJsonPrimitive()) {
                String model = obj.get("model").getAsString();
                if (model.startsWith(MOD_PREFIX)) {
                    out.add(model.substring(MOD_PREFIX.length()));
                }
            }
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                collectModModelReferences(entry.getValue(), out);
            }
        } else if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                collectModModelReferences(item, out);
            }
        }
    }

    private static Set<String> collectRegisteredBlockPaths() {
        return TestBlockFactory.collectAllRegisteredBlockPaths();
    }

    private static Set<String> collectRegisteredItemPaths() {
        return TestBlockFactory.collectAllRegisteredItemPaths();
    }

    private static Map<String, JsonObject> loadAllModels(Path modelsRoot) throws IOException {
        Map<String, JsonObject> result = new TreeMap<>();
        for (Path file : listJsonFilesRecursive(modelsRoot)) {
            String rel = modelsRoot.relativize(file).toString().replace('\\', '/');
            String key = rel.substring(0, rel.length() - ".json".length());
            result.put(key, parseJsonObject(file));
        }
        return result;
    }

    private static Set<String> collectRegisteredSoundPaths() {
        Set<String> ids = new TreeSet<>();
        for (RegistryEntry<? extends SoundEvent> entry : InfinityButtonsSounds.SOUNDS.getEntries()) {
            ids.add(entry.getId().getPath());
        }
        return ids;
    }

    private static Set<String> collectRegisteredParticlePaths() {
        Set<String> ids = new TreeSet<>();
        for (RegistryEntry<? extends ParticleType<?>> entry : InfinityButtonsParticleTypes.PARTICLES.getEntries()) {
            ids.add(entry.getId().getPath());
        }
        return ids;
    }

    private static Set<String> listOggFiles(Path soundsRoot) throws IOException {
        Set<String> result = new TreeSet<>();
        if (!Files.isDirectory(soundsRoot)) {
            return result;
        }
        try (Stream<Path> stream = Files.walk(soundsRoot)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".ogg"))
                    .forEach(p -> {
                        String rel = soundsRoot.relativize(p).toString().replace('\\', '/');
                        result.add(rel.substring(0, rel.length() - ".ogg".length()));
                    });
        }
        return result;
    }

    private static Set<String> listPngFiles(Path texturesRoot) throws IOException {
        Set<String> result = new TreeSet<>();
        try (Stream<Path> stream = Files.walk(texturesRoot)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".png"))
                    .forEach(p -> {
                        String rel = texturesRoot.relativize(p).toString().replace('\\', '/');
                        result.add(rel.substring(0, rel.length() - ".png".length()));
                    });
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

    @Test
    void testAllFaceAttachedCeilingBlockstatesMatchVanillaRotation() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        List<Path> blockstateFiles = listJsonFiles(assetsRoot.resolve("blockstates"));
        Map<String, Integer> expectedCeilingY = Map.of(
                "north", 180,
                "east", 270,
                "south", 0,
                "west", 90
        );

        List<String> failures = new ArrayList<>();
        int checkedEntries = 0;

        for (Path file : blockstateFiles) {
            String fileName = file.getFileName().toString();
            JsonObject json = parseJsonObject(file);

            if (json.has("variants")) {
                JsonObject variants = json.getAsJsonObject("variants");
                for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                    Map<String, String> props = parseVariantKeyProperties(entry.getKey());
                    if (!"ceiling".equals(props.get("face")) || !props.containsKey("facing")) {
                        continue;
                    }
                    String facing = props.get("facing");
                    Integer expectedY = expectedCeilingY.get(facing);
                    if (expectedY == null) {
                        continue;
                    }
                    checkedEntries++;
                    validateCeilingApplyRotation(fileName, "variants[" + entry.getKey() + "]",
                            entry.getValue(), expectedY, failures);
                }
            }

            if (json.has("multipart")) {
                JsonArray parts = json.getAsJsonArray("multipart");
                for (int i = 0; i < parts.size(); i++) {
                    JsonObject part = parts.get(i).getAsJsonObject();
                    if (!part.has("when") || !part.get("when").isJsonObject() || !part.has("apply")) {
                        continue;
                    }
                    JsonObject when = part.getAsJsonObject("when");
                    if (!when.has("face") || !"ceiling".equals(when.get("face").getAsString())
                            || !when.has("facing") || !when.get("facing").isJsonPrimitive()) {
                        continue;
                    }
                    String facing = when.get("facing").getAsString();
                    Integer expectedY = expectedCeilingY.get(facing);
                    if (expectedY == null) {
                        continue;
                    }
                    checkedEntries++;
                    validateCeilingApplyRotation(fileName, "multipart[" + i + "].apply",
                            part.get("apply"), expectedY, failures);
                }
            }
        }

        assertTrue(checkedEntries > 0, "Expected ceiling-mounted button blockstate entries to validate");
        assertTrue(failures.isEmpty(),
                () -> "Ceiling blockstate rotation mismatches:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testLargeButtonInventoryTopFaceUvIsNotInverted() throws IOException {
        Path modelFile = resolveModAssetsRoot().resolve("models/block/large_button_inventory.json");
        JsonObject json = parseJsonObject(modelFile);
        JsonArray elements = json.getAsJsonArray("elements");
        assertFalse(elements == null || elements.isEmpty(), "Expected elements in large_button_inventory.json");
        JsonArray upUv = elements.get(0).getAsJsonObject()
                .getAsJsonObject("faces")
                .getAsJsonObject("up")
                .getAsJsonArray("uv");
        assertTrue(upUv != null && upUv.size() == 4, "Expected 4-element UV array for up face");
        double u1 = upUv.get(0).getAsDouble();
        double v1 = upUv.get(1).getAsDouble();
        double u2 = upUv.get(2).getAsDouble();
        double v2 = upUv.get(3).getAsDouble();
        assertTrue(u1 < u2 && v1 < v2,
                () -> "Expected non-inverted top-face UV in large_button_inventory.json, got " + upUv);
    }

    @Test
    void testMultiFaceSecretButtonsDoNotUseSingleSlotPlankTemplate() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Map<String, JsonObject> allModels = loadAllModels(assetsRoot.resolve("models"));
        List<Path> blockstateFiles = listJsonFiles(assetsRoot.resolve("blockstates"));
        assertFalse(blockstateFiles.isEmpty(), "Expected blockstate JSON files");

        List<String> failures = new ArrayList<>();
        int checkedMultiFaceSecretButtons = 0;

        for (Path file : blockstateFiles) {
            String fileName = file.getFileName().toString();
            JsonObject json = parseJsonObject(file);
            if (validateMultiFaceSecretButtonBlockstate(fileName, json, allModels, failures)) {
                checkedMultiFaceSecretButtons++;
            }
        }

        assertTrue(checkedMultiFaceSecretButtons >= 17,
                "Expected at least 17 multi-face secret button blockstates to be validated, found "
                        + checkedMultiFaceSecretButtons);
        assertTrue(failures.isEmpty(),
                () -> "Multi-face secret button single-slot pressed template regressions:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testMultiFaceSecretButtonValidatorDetectsSingleSlotPressedRegression() {
        Map<String, JsonObject> syntheticModels = new LinkedHashMap<>();
        syntheticModels.put("block/secret_buttons/plank_secret_button", JsonParser.parseString(
                """
                { "parent": "minecraft:block/block" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/orientable_secret_button", JsonParser.parseString(
                """
                { "parent": "minecraft:block/block" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/cube_bottom_top_secret_button", JsonParser.parseString(
                """
                { "parent": "minecraft:block/block" }
                """
        ).getAsJsonObject());

        syntheticModels.put("block/secret_buttons/test_orientable_off", JsonParser.parseString(
                """
                { "parent": "minecraft:block/orientable" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_orientable_ok", JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/orientable_secret_button" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_orientable_bad", JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/plank_secret_button" }
                """
        ).getAsJsonObject());

        syntheticModels.put("block/secret_buttons/test_crate_off", JsonParser.parseString(
                """
                { "parent": "minecraft:block/cube_bottom_top" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_crate_ok", JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/cube_bottom_top_secret_button" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_crate_bad", JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/plank_secret_button" }
                """
        ).getAsJsonObject());

        syntheticModels.put("block/secret_buttons/test_plank_off", JsonParser.parseString(
                """
                { "parent": "minecraft:block/cube_all" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_plank_ok", JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/plank_secret_button" }
                """
        ).getAsJsonObject());

        JsonObject validOrientableBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_orientable_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_orientable_ok" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> validOrientableFailures = new ArrayList<>();
        assertTrue(validateMultiFaceSecretButtonBlockstate(
                "valid_orientable.json", validOrientableBs, syntheticModels, validOrientableFailures));
        assertTrue(validOrientableFailures.isEmpty(),
                () -> "Expected valid orientable secret button to pass, got: " + validOrientableFailures);

        JsonObject validCrateBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_crate_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_crate_ok" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> validCrateFailures = new ArrayList<>();
        assertTrue(validateMultiFaceSecretButtonBlockstate(
                "valid_crate.json", validCrateBs, syntheticModels, validCrateFailures));
        assertTrue(validCrateFailures.isEmpty(),
                () -> "Expected valid cube_bottom_top secret button to pass, got: " + validCrateFailures);

        JsonObject validPlankBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_plank_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_plank_ok" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> validPlankFailures = new ArrayList<>();
        assertFalse(validateMultiFaceSecretButtonBlockstate(
                "valid_plank.json", validPlankBs, syntheticModels, validPlankFailures));
        assertTrue(validPlankFailures.isEmpty(),
                () -> "Expected single-face plank secret button to pass, got: " + validPlankFailures);

        JsonObject badOrientableBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_orientable_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_orientable_bad" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> badOrientableFailures = new ArrayList<>();
        assertTrue(validateMultiFaceSecretButtonBlockstate(
                "bad_orientable.json", badOrientableBs, syntheticModels, badOrientableFailures));
        assertTrue(badOrientableFailures.stream().anyMatch(msg -> msg.contains("plank_secret_button")),
                "Expected bad orientable pressed model to be flagged, got: " + badOrientableFailures);

        JsonObject badCrateBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_crate_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_crate_bad" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> badCrateFailures = new ArrayList<>();
        assertTrue(validateMultiFaceSecretButtonBlockstate(
                "bad_crate.json", badCrateBs, syntheticModels, badCrateFailures));
        assertTrue(badCrateFailures.stream().anyMatch(msg -> msg.contains("plank_secret_button")),
                "Expected bad cube_bottom_top pressed model to be flagged, got: " + badCrateFailures);

        JsonObject badExternalCrateBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "farmersdelight:block/carrot_crate" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_crate_bad" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> badExternalFailures = new ArrayList<>();
        assertTrue(validateMultiFaceSecretButtonBlockstate(
                "bad_external_crate.json", badExternalCrateBs, syntheticModels, badExternalFailures));
        assertTrue(badExternalFailures.stream().anyMatch(msg -> msg.contains("plank_secret_button")),
                "Expected bad external multi-face crate pressed model to be flagged, got: " + badExternalFailures);
    }

    @Test
    void testPressedStateAndItemModelStructuralConsistency() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Map<String, JsonObject> allModels = loadAllModels(assetsRoot.resolve("models"));
        List<Path> blockstateFiles = listJsonFiles(assetsRoot.resolve("blockstates"));
        assertFalse(blockstateFiles.isEmpty(), "Expected blockstate JSON files");

        List<String> failures = new ArrayList<>();
        int checkedPressedBlocks = 0;

        for (Path file : blockstateFiles) {
            String fileName = file.getFileName().toString();
            String blockId = fileName.substring(0, fileName.length() - ".json".length());
            JsonObject blockstateJson = parseJsonObject(file);
            JsonObject itemModelJson = allModels.get("item/" + blockId);
            if (validatePressedStateStructuralConsistency(fileName, blockId, blockstateJson, itemModelJson, allModels, failures)) {
                checkedPressedBlocks++;
            }
        }

        assertTrue(checkedPressedBlocks >= 100,
                "Expected at least 100 pressed-state blockstates to be validated, found " + checkedPressedBlocks);
        assertTrue(failures.isEmpty(),
                () -> "Pressed-state / item-model structural consistency failures:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testPressedStateStructuralConsistencyValidatorDetectsSlotDegradationAndMissingBaseElements() {
        Map<String, JsonObject> syntheticModels = new LinkedHashMap<>();
        syntheticModels.put("block/compat/composite_base", JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/block",
                  "elements": [
                    { "from": [5, 0, 6], "to": [11, 2, 10] },
                    { "from": [5, 2, 6], "to": [11, 3, 10] }
                  ]
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/compat/composite_pressed_ok", JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/block",
                  "elements": [
                    { "from": [5, 0, 6], "to": [11, 1, 10] },
                    { "from": [5, 1, 6], "to": [11, 2, 10] },
                    { "from": [6, 2, 7], "to": [10, 2.5, 9] }
                  ]
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/compat/composite_pressed_missing_base", JsonParser.parseString(
                """
                {
                  "parent": "minecraft:block/block",
                  "elements": [
                    { "from": [6, 0, 7], "to": [10, 1, 9] }
                  ]
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/test_button_off", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/compat/composite_base",
                  "textures": { "side": "minecraft:block/stone", "top": "minecraft:block/polished_andesite" }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/test_button_pressed_ok", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/compat/composite_pressed_ok",
                  "textures": { "side": "minecraft:block/stone", "top": "minecraft:block/polished_andesite" }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/test_button_pressed_degraded_slots", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/compat/composite_pressed_ok",
                  "textures": { "texture": "minecraft:block/stone" }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/test_button_pressed_missing_base", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/compat/composite_pressed_missing_base",
                  "textures": { "side": "minecraft:block/stone", "top": "minecraft:block/polished_andesite" }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/test_button_inventory_ok", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/compat/composite_base",
                  "textures": { "side": "minecraft:block/stone", "top": "minecraft:block/polished_andesite" }
                }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/test_button_inventory_missing_base", JsonParser.parseString(
                """
                {
                  "parent": "infinitybuttons:block/compat/composite_pressed_missing_base",
                  "textures": { "side": "minecraft:block/stone", "top": "minecraft:block/polished_andesite" }
                }
                """
        ).getAsJsonObject());

        JsonObject okItem = JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/test_button_inventory_ok" }
                """
        ).getAsJsonObject();
        JsonObject missingBaseItem = JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/test_button_inventory_missing_base" }
                """
        ).getAsJsonObject();

        JsonObject okBlockstate = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/test_button_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/test_button_pressed_ok" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> okFailures = new ArrayList<>();
        assertTrue(validatePressedStateStructuralConsistency(
                "test_button.json", "test_button", okBlockstate, okItem, syntheticModels, okFailures));
        assertTrue(okFailures.isEmpty(), () -> "Expected valid composite button to pass, got: " + okFailures);

        JsonObject degradedSlotBlockstate = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/test_button_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/test_button_pressed_degraded_slots" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> degradedSlotFailures = new ArrayList<>();
        assertTrue(validatePressedStateStructuralConsistency(
                "test_button.json", "test_button", degradedSlotBlockstate, okItem, syntheticModels, degradedSlotFailures));
        assertTrue(degradedSlotFailures.stream().anyMatch(msg -> msg.contains("texture slot")),
                "Expected multi-slot degradation in pressed=true to be flagged, got: " + degradedSlotFailures);

        JsonObject missingBasePressedBlockstate = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "infinitybuttons:block/test_button_off" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/test_button_pressed_missing_base" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> missingBasePressedFailures = new ArrayList<>();
        assertTrue(validatePressedStateStructuralConsistency(
                "test_button.json", "test_button", missingBasePressedBlockstate, okItem, syntheticModels, missingBasePressedFailures));
        assertTrue(missingBasePressedFailures.stream().anyMatch(msg -> msg.contains("fewer geometry elements")),
                "Expected missing base element in pressed=true to be flagged, got: " + missingBasePressedFailures);

        List<String> missingBaseItemFailures = new ArrayList<>();
        assertTrue(validatePressedStateStructuralConsistency(
                "test_button.json", "test_button", okBlockstate, missingBaseItem, syntheticModels, missingBaseItemFailures));
        assertTrue(missingBaseItemFailures.stream().anyMatch(msg -> msg.contains("models/item/test_button.json")
                        && msg.contains("fewer geometry elements")),
                "Expected missing base element in item model to be flagged, got: " + missingBaseItemFailures);
    }

    @Test
    void testBaselessBookshelfOverlayModelsAreNotMisused() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Map<String, JsonObject> allModels = loadAllModels(assetsRoot.resolve("models"));
        List<Path> blockstateFiles = listJsonFiles(assetsRoot.resolve("blockstates"));
        List<Path> itemModelFiles = listJsonFiles(assetsRoot.resolve("models/item"));
        assertFalse(blockstateFiles.isEmpty(), "Expected blockstate JSON files");
        assertFalse(itemModelFiles.isEmpty(), "Expected item model JSON files");

        List<String> failures = new ArrayList<>();
        int checkedOverlayBlockstates = 0;

        for (Path file : blockstateFiles) {
            String fileName = file.getFileName().toString();
            JsonObject json = parseJsonObject(file);
            if (validateNoBaselessOverlayModelMisuseInBlockstate(fileName, json, allModels, failures)) {
                checkedOverlayBlockstates++;
            }
        }

        for (Path file : itemModelFiles) {
            String fileName = file.getFileName().toString();
            JsonObject json = parseJsonObject(file);
            validateNoBaselessOverlayModelMisuseInItemModel(fileName, json, allModels, failures);
        }

        assertTrue(checkedOverlayBlockstates >= 3,
                "Expected at least 3 bookshelf overlay secret button blockstates to be validated, found "
                        + checkedOverlayBlockstates);
        assertTrue(failures.isEmpty(),
                () -> "Baseless bookshelf overlay model misuse regressions:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testBaselessBookshelfOverlayValidatorDetectsRegressions() {
        Map<String, JsonObject> syntheticModels = new LinkedHashMap<>();
        syntheticModels.put("block/secret_buttons/bookshelf_secret_button", JsonParser.parseString(
                """
                { "elements": [] }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_book_overlay", JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/bookshelf_secret_button" }
                """
        ).getAsJsonObject());
        syntheticModels.put("block/secret_buttons/test_book_base", JsonParser.parseString(
                """
                { "parent": "minecraft:block/cube_all" }
                """
        ).getAsJsonObject());

        JsonObject validMultipartBs = JsonParser.parseString(
                """
                {
                  "multipart": [
                    { "apply": { "model": "handcrafted:block/stackable_book_quadruple_1" } },
                    {
                      "when": { "AND": [ { "facing": "north" }, { "pressed": "true" } ] },
                      "apply": { "model": "infinitybuttons:block/secret_buttons/test_book_overlay" }
                    }
                  ]
                }
                """
        ).getAsJsonObject();
        List<String> validMultipartFailures = new ArrayList<>();
        assertTrue(validateNoBaselessOverlayModelMisuseInBlockstate(
                "valid_multipart.json", validMultipartBs, syntheticModels, validMultipartFailures));
        assertTrue(validMultipartFailures.isEmpty(),
                () -> "Expected valid multipart with base + overlay to pass, got: " + validMultipartFailures);

        JsonObject badMultipartBs = JsonParser.parseString(
                """
                {
                  "multipart": [
                    {
                      "when": { "AND": [ { "facing": "north" }, { "pressed": "true" } ] },
                      "apply": { "model": "infinitybuttons:block/secret_buttons/test_book_overlay" }
                    }
                  ]
                }
                """
        ).getAsJsonObject();
        List<String> badMultipartFailures = new ArrayList<>();
        assertTrue(validateNoBaselessOverlayModelMisuseInBlockstate(
                "bad_multipart.json", badMultipartBs, syntheticModels, badMultipartFailures));
        assertTrue(badMultipartFailures.stream().anyMatch(msg -> msg.contains("non-overlay base part")),
                "Expected overlay-only multipart blockstate to be flagged, got: " + badMultipartFailures);

        JsonObject badVariantsBs = JsonParser.parseString(
                """
                {
                  "variants": {
                    "pressed=false,facing=north": { "model": "handcrafted:block/stackable_book_quadruple_1" },
                    "pressed=true,facing=north": { "model": "infinitybuttons:block/secret_buttons/test_book_overlay" }
                  }
                }
                """
        ).getAsJsonObject();
        List<String> badVariantsFailures = new ArrayList<>();
        assertTrue(validateNoBaselessOverlayModelMisuseInBlockstate(
                "bad_variants.json", badVariantsBs, syntheticModels, badVariantsFailures));
        assertTrue(badVariantsFailures.stream().anyMatch(msg -> msg.contains("variants")),
                "Expected variants blockstate referencing overlay model to be flagged, got: " + badVariantsFailures);

        JsonObject validItemModel = JsonParser.parseString(
                """
                { "parent": "handcrafted:block/stackable_book_quadruple_1" }
                """
        ).getAsJsonObject();
        List<String> validItemFailures = new ArrayList<>();
        validateNoBaselessOverlayModelMisuseInItemModel(
                "valid_item.json", validItemModel, syntheticModels, validItemFailures);
        assertTrue(validItemFailures.isEmpty(),
                () -> "Expected item model pointing to base block to pass, got: " + validItemFailures);

        JsonObject badItemModel = JsonParser.parseString(
                """
                { "parent": "infinitybuttons:block/secret_buttons/test_book_overlay" }
                """
        ).getAsJsonObject();
        List<String> badItemFailures = new ArrayList<>();
        validateNoBaselessOverlayModelMisuseInItemModel(
                "bad_item.json", badItemModel, syntheticModels, badItemFailures);
        assertTrue(badItemFailures.stream().anyMatch(msg -> msg.contains("bookshelf_secret_button")),
                "Expected item model inheriting overlay model to be flagged, got: " + badItemFailures);
    }

    private static boolean validateNoBaselessOverlayModelMisuseInBlockstate(
            String fileName,
            JsonObject blockstateJson,
            Map<String, JsonObject> allModels,
            List<String> failures
    ) {
        boolean usesOverlayModel = false;

        if (blockstateJson.has("variants") && blockstateJson.get("variants").isJsonObject()) {
            JsonObject variants = blockstateJson.getAsJsonObject("variants");
            Set<String> variantModels = new TreeSet<>();
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                collectApplyModelRefs(entry.getValue(), variantModels);
            }
            for (String modelRef : variantModels) {
                if (inheritsParentModel(modelRef, BOOKSHELF_OVERLAY_SECRET_BUTTON_PARENT, allModels)) {
                    usesOverlayModel = true;
                    failures.add(fileName + ": variants blockstate must not directly reference baseless overlay model '"
                            + modelRef + "' inheriting '" + BOOKSHELF_OVERLAY_SECRET_BUTTON_PARENT + "'");
                }
            }
        }

        if (blockstateJson.has("multipart") && blockstateJson.get("multipart").isJsonArray()) {
            JsonArray multipart = blockstateJson.getAsJsonArray("multipart");
            boolean hasNonOverlayBasePart = false;
            Set<String> overlayModels = new TreeSet<>();

            for (JsonElement elem : multipart) {
                if (!elem.isJsonObject()) {
                    continue;
                }
                JsonObject part = elem.getAsJsonObject();
                if (!part.has("apply")) {
                    continue;
                }
                Set<String> partModels = new TreeSet<>();
                collectApplyModelRefs(part.get("apply"), partModels);
                for (String modelRef : partModels) {
                    if (inheritsParentModel(modelRef, BOOKSHELF_OVERLAY_SECRET_BUTTON_PARENT, allModels)) {
                        usesOverlayModel = true;
                        overlayModels.add(modelRef);
                    } else {
                        hasNonOverlayBasePart = true;
                    }
                }
            }

            if (!overlayModels.isEmpty() && !hasNonOverlayBasePart) {
                failures.add(fileName + ": multipart blockstate using baseless overlay model(s) " + overlayModels
                        + " must also include a non-overlay base part");
            }
        }

        return usesOverlayModel;
    }

    private static void validateNoBaselessOverlayModelMisuseInItemModel(
            String fileName,
            JsonObject itemModelJson,
            Map<String, JsonObject> allModels,
            List<String> failures
    ) {
        if (!itemModelJson.has("parent") || !itemModelJson.get("parent").isJsonPrimitive()
                || !itemModelJson.get("parent").getAsJsonPrimitive().isString()) {
            return;
        }
        String parent = itemModelJson.get("parent").getAsString();
        if (inheritsParentModel(parent, BOOKSHELF_OVERLAY_SECRET_BUTTON_PARENT, allModels)) {
            failures.add("models/item/" + fileName + ": item model must not inherit baseless overlay model '"
                    + parent + "' (inherits '" + BOOKSHELF_OVERLAY_SECRET_BUTTON_PARENT + "')");
        }
    }

    private static boolean validatePressedStateStructuralConsistency(
            String fileName,
            String blockId,
            JsonObject blockstateJson,
            JsonObject itemModelJson,
            Map<String, JsonObject> allModels,
            List<String> failures
    ) {
        if (!blockstateJson.has("variants") || !blockstateJson.get("variants").isJsonObject()) {
            return false;
        }
        JsonObject variants = blockstateJson.getAsJsonObject("variants");
        Set<String> unpressedModels = new TreeSet<>();
        Set<String> pressedModels = new TreeSet<>();

        for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
            Map<String, String> props = parseVariantKeyProperties(entry.getKey());
            String pressed = props.get("pressed");
            if ("false".equals(pressed)) {
                collectApplyModelRefs(entry.getValue(), unpressedModels);
            } else if ("true".equals(pressed)) {
                collectApplyModelRefs(entry.getValue(), pressedModels);
            }
        }
        if (unpressedModels.isEmpty() || pressedModels.isEmpty()) {
            return false;
        }

        String itemParentRef = null;
        if (itemModelJson != null && itemModelJson.has("parent")
                && itemModelJson.get("parent").isJsonPrimitive()
                && itemModelJson.get("parent").getAsJsonPrimitive().isString()) {
            itemParentRef = itemModelJson.get("parent").getAsString();
        }
        Set<String> itemTextureSlots = itemParentRef != null
                ? resolveMergedNonParticleTextureSlots(itemParentRef, allModels)
                : Set.of();
        Optional<Integer> itemElementCount = itemParentRef != null
                ? resolveModelElementsCount(itemParentRef, allModels)
                : Optional.empty();

        for (String unpressedModel : unpressedModels) {
            if (!unpressedModel.startsWith(MOD_PREFIX)) {
                continue;
            }
            Set<String> unpressedSlots = resolveMergedNonParticleTextureSlots(unpressedModel, allModels);
            Optional<Integer> unpressedElementCount = resolveModelElementsCount(unpressedModel, allModels);

            for (String pressedModel : pressedModels) {
                if (!pressedModel.startsWith(MOD_PREFIX)) {
                    continue;
                }
                if (unpressedSlots.size() > 1) {
                    Set<String> pressedSlots = resolveMergedNonParticleTextureSlots(pressedModel, allModels);
                    if (!pressedSlots.containsAll(unpressedSlots)) {
                        failures.add(fileName + ": pressed=true model '" + pressedModel
                                + "' lost multi-face/multi-slot texture slot(s) from pressed=false model '"
                                + unpressedModel + "' (expected superset of " + unpressedSlots
                                + ", found " + pressedSlots + ")");
                    }
                }
                if (unpressedElementCount.isPresent() && unpressedElementCount.get() > 0) {
                    Optional<Integer> pressedElementCount = resolveModelElementsCount(pressedModel, allModels);
                    if (pressedElementCount.isPresent() && pressedElementCount.get() < unpressedElementCount.get()) {
                        failures.add(fileName + ": pressed=true model '" + pressedModel
                                + "' has fewer geometry elements (" + pressedElementCount.get()
                                + ") than pressed=false model '" + unpressedModel
                                + "' (" + unpressedElementCount.get() + ")");
                    }
                }
            }

            if (itemParentRef != null && itemParentRef.startsWith(MOD_PREFIX)) {
                if (unpressedSlots.size() > 1 && !itemTextureSlots.containsAll(unpressedSlots)) {
                    failures.add("models/item/" + blockId + ".json: item model '" + itemParentRef
                            + "' lost multi-face/multi-slot texture slot(s) from pressed=false model '"
                            + unpressedModel + "' (expected superset of " + unpressedSlots
                            + ", found " + itemTextureSlots + ")");
                }
                if (unpressedElementCount.isPresent() && unpressedElementCount.get() > 0
                        && itemElementCount.isPresent() && itemElementCount.get() < unpressedElementCount.get()) {
                    failures.add("models/item/" + blockId + ".json: item model '" + itemParentRef
                            + "' has fewer geometry elements (" + itemElementCount.get()
                            + ") than pressed=false model '" + unpressedModel
                            + "' (" + unpressedElementCount.get() + ")");
                }
            }
        }

        return true;
    }

    private static Set<String> resolveMergedNonParticleTextureSlots(
            String modelRef,
            Map<String, JsonObject> allModels
    ) {
        if (!modelRef.startsWith(MOD_PREFIX)) {
            return Set.of();
        }
        List<JsonObject> chain = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        String current = modelRef.substring(MOD_PREFIX.length());
        while (current != null && visited.add(current)) {
            JsonObject data = allModels.get(current);
            if (data == null) {
                break;
            }
            chain.add(data);
            if (!data.has("parent") || !data.get("parent").isJsonPrimitive()
                    || !data.get("parent").getAsJsonPrimitive().isString()) {
                break;
            }
            String parent = data.get("parent").getAsString();
            if (parent.startsWith(MOD_PREFIX)) {
                current = parent.substring(MOD_PREFIX.length());
            } else {
                break;
            }
        }
        Set<String> slots = new TreeSet<>();
        for (int i = chain.size() - 1; i >= 0; i--) {
            JsonObject data = chain.get(i);
            if (data.has("textures") && data.get("textures").isJsonObject()) {
                for (String key : data.getAsJsonObject("textures").keySet()) {
                    if (!"particle".equals(key)) {
                        slots.add(key);
                    }
                }
            }
        }
        return slots;
    }

    private static Optional<Integer> resolveModelElementsCount(
            String modelRef,
            Map<String, JsonObject> allModels
    ) {
        if (!modelRef.startsWith(MOD_PREFIX)) {
            return Optional.empty();
        }
        Set<String> visited = new HashSet<>();
        String current = modelRef.substring(MOD_PREFIX.length());
        while (current != null && visited.add(current)) {
            JsonObject data = allModels.get(current);
            if (data == null) {
                return Optional.empty();
            }
            if (data.has("elements") && data.get("elements").isJsonArray()) {
                return Optional.of(data.getAsJsonArray("elements").size());
            }
            if (!data.has("parent") || !data.get("parent").isJsonPrimitive()
                    || !data.get("parent").getAsJsonPrimitive().isString()) {
                return Optional.empty();
            }
            String parent = data.get("parent").getAsString();
            if (parent.startsWith(MOD_PREFIX)) {
                current = parent.substring(MOD_PREFIX.length());
            } else {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private static boolean validateMultiFaceSecretButtonBlockstate(
            String fileName,
            JsonObject blockstateJson,
            Map<String, JsonObject> allModels,
            List<String> failures
    ) {
        if (!blockstateJson.has("variants") || !blockstateJson.get("variants").isJsonObject()) {
            return false;
        }
        JsonObject variants = blockstateJson.getAsJsonObject("variants");
        Set<String> unpressedModels = new TreeSet<>();
        Set<String> pressedModels = new TreeSet<>();

        for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
            Map<String, String> props = parseVariantKeyProperties(entry.getKey());
            String pressed = props.get("pressed");
            if ("false".equals(pressed)) {
                collectApplyModelRefs(entry.getValue(), unpressedModels);
            } else if ("true".equals(pressed)) {
                collectApplyModelRefs(entry.getValue(), pressedModels);
            }
        }
        if (unpressedModels.isEmpty() || pressedModels.isEmpty()) {
            return false;
        }

        boolean isMultiFace = false;
        for (String unpressedModel : unpressedModels) {
            if (isMultiFaceUnpressedModel(unpressedModel, allModels)) {
                isMultiFace = true;
                break;
            }
        }
        if (!isMultiFace) {
            return false;
        }

        for (String pressedModel : pressedModels) {
            if (inheritsParentModel(pressedModel, SINGLE_SLOT_PLANK_SECRET_BUTTON_PARENT, allModels)) {
                failures.add(fileName + ": multi-face secret button pressed=true model '" + pressedModel
                        + "' must not inherit single-slot '" + SINGLE_SLOT_PLANK_SECRET_BUTTON_PARENT + "'");
            }
        }
        return true;
    }

    private static void collectApplyModelRefs(JsonElement applyElement, Set<String> out) {
        if (applyElement.isJsonArray()) {
            for (JsonElement elem : applyElement.getAsJsonArray()) {
                collectApplyModelRefs(elem, out);
            }
        } else if (applyElement.isJsonObject()) {
            JsonObject obj = applyElement.getAsJsonObject();
            if (obj.has("model") && obj.get("model").isJsonPrimitive()
                    && obj.get("model").getAsJsonPrimitive().isString()) {
                out.add(obj.get("model").getAsString());
            }
        }
    }

    private static boolean isMultiFaceUnpressedModel(String modelRef, Map<String, JsonObject> allModels) {
        if (KNOWN_MULTIFACE_EXTERNAL_MODELS.contains(modelRef)) {
            return true;
        }
        if (!modelRef.startsWith(MOD_PREFIX)) {
            return false;
        }
        Set<String> visited = new HashSet<>();
        String current = modelRef.substring(MOD_PREFIX.length());
        while (current != null && visited.add(current)) {
            JsonObject data = allModels.get(current);
            if (data == null || !data.has("parent") || !data.get("parent").isJsonPrimitive()
                    || !data.get("parent").getAsJsonPrimitive().isString()) {
                return false;
            }
            String parent = data.get("parent").getAsString();
            if (MULTIFACE_VANILLA_PARENTS.contains(parent)) {
                return true;
            }
            if (parent.startsWith(MOD_PREFIX)) {
                current = parent.substring(MOD_PREFIX.length());
            } else {
                return false;
            }
        }
        return false;
    }

    private static boolean inheritsParentModel(
            String modelRef,
            String targetParentRef,
            Map<String, JsonObject> allModels
    ) {
        if (targetParentRef.equals(modelRef)) {
            return true;
        }
        if (!modelRef.startsWith(MOD_PREFIX)) {
            return false;
        }
        Set<String> visited = new HashSet<>();
        String current = modelRef.substring(MOD_PREFIX.length());
        while (current != null && visited.add(current)) {
            JsonObject data = allModels.get(current);
            if (data == null || !data.has("parent") || !data.get("parent").isJsonPrimitive()
                    || !data.get("parent").getAsJsonPrimitive().isString()) {
                return false;
            }
            String parent = data.get("parent").getAsString();
            if (targetParentRef.equals(parent)) {
                return true;
            }
            if (parent.startsWith(MOD_PREFIX)) {
                current = parent.substring(MOD_PREFIX.length());
            } else {
                return false;
            }
        }
        return false;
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

    private static void validateCeilingApplyRotation(
            String fileName,
            String context,
            JsonElement applyElement,
            int expectedY,
            List<String> failures
    ) {
        if (applyElement.isJsonArray()) {
            JsonArray array = applyElement.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                validateCeilingApplyRotation(fileName, context + "[" + i + "]", array.get(i), expectedY, failures);
            }
            return;
        }
        if (!applyElement.isJsonObject()) {
            return;
        }
        JsonObject obj = applyElement.getAsJsonObject();
        int actualX = obj.has("x") ? obj.get("x").getAsInt() : 0;
        int actualY = obj.has("y") ? obj.get("y").getAsInt() : 0;
        if (actualX != 180 || actualY != expectedY) {
            failures.add(fileName + " " + context + " has (x=" + actualX + ", y=" + actualY
                    + ") but vanilla ceiling rotation requires (x=180, y=" + expectedY + ")");
        }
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

    private static Path resolveModDataRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources/data/" + InfinityButtons.MOD_ID);
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources/data/" + InfinityButtons.MOD_ID
                + " from " + Path.of("").toAbsolutePath());
    }
}
