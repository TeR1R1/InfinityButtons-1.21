package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
//? if >=1.21.5 {
/*import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
*///?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherItems;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureItems;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureItems;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedItems;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesItems;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestItems;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesItems;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
//? if >=1.21.5 {
/*import net.minecraft.client.renderer.block.model.BlockModelDefinition;
*///?}
import net.minecraft.core.particles.ParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
//? if >=1.21.4 {
/*import java.io.InputStream;
*///?}
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AssetIntegrityTest {

    private static final String MOD_PREFIX = InfinityButtons.MOD_ID + ":";
    private static final Set<Integer> VALID_QUADRANTS = Set.of(0, 90, 180, 270);
    private static final Map<String, Set<String>> VANILLA_PARENT_TEXTURE_REQUIREMENTS = Map.of(
            "minecraft:block/button", Set.of("texture"),
            "minecraft:block/button_pressed", Set.of("texture"),
            "minecraft:block/button_inventory", Set.of("texture"),
            "minecraft:block/cube_all", Set.of("all"),
            "minecraft:item/generated", Set.of("layer0"),
            "minecraft:block/block", Set.of(),
            "block/block", Set.of(),
            "minecraft:item/lantern", Set.of(),
            "minecraft:item/soul_lantern", Set.of()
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
    private static final Set<String> KNOWN_INVALID_EXTERNAL_TEXTURES = Set.of(
            "supplementaries:block/stone_tile",
            "supplementaries:block/blackstone_tile",
            "supplementaries:block/checker_block",
            "supplementaries:block/brittlestone_bricks",
            "supplementaries:block/hourglass_redstone",
            "handcrafted:block/stackable_book",
            "handcrafted:item/bear_trophy",
            "handcrafted:item/blaze_trophy",
            "handcrafted:item/fox_trophy",
            "handcrafted:item/goat_trophy",
            "handcrafted:item/wolf_trophy",
            "handcrafted:item/wither_skeleton_trophy",
            "twilightforest:block/twilight_oak_planks",
            "twilightforest:block/canopy_planks",
            "twilightforest:block/mangrove_planks",
            "twilightforest:block/dark_planks",
            "twilightforest:block/time_planks",
            "twilightforest:block/transformation_planks",
            "twilightforest:block/mining_planks",
            "twilightforest:block/sorting_planks"
    );

    @Test
    void testRegisteredBlocksAndItemsHaveMatchingAssetFiles() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path blockstatesDir = assetsRoot.resolve("blockstates");
        Path itemModelsDir = assetsRoot.resolve("models/item");

        Set<String> registeredBlocks = collectRegisteredBlockPaths();
        Set<String> registeredItems = collectRegisteredItemPaths();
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
                JsonObject modelObj = json.getAsJsonObject("model");
                if (modelObj == null
                        || !modelObj.has("type")
                        || !"minecraft:model".equals(modelObj.get("type").getAsString())
                        || !modelObj.has("model")
                        || !(MOD_PREFIX + "item/" + itemId).equals(modelObj.get("model").getAsString())) {
                    failures.add("Invalid generated client item definition in " + resourcePath + ": " + json);
                }
            }
        }
        *///?}

        assertTrue(failures.isEmpty(), () -> "Registration/asset coverage failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testBlockstateDefinitionsAreValidAndReferenceExistingModels() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Map<String, JsonObject> allModels = loadAllModels(assetsRoot.resolve("models"));
        List<Path> blockstateFiles = listJsonFiles(assetsRoot.resolve("blockstates"));
        assertFalse(blockstateFiles.isEmpty(), "Expected blockstate JSON files");

        List<String> failures = new ArrayList<>();
        for (Path file : blockstateFiles) {
            String fileName = file.getFileName().toString();
            JsonObject json = parseJsonObject(file);

            if (json.has("variants")) {
                JsonObject variants = json.getAsJsonObject("variants");
                for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                    validateApplyElement(fileName, "variants[" + entry.getKey() + "]", entry.getValue(), allModels, failures);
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
                        validateApplyElement(fileName, "multipart[" + i + "].apply", part.get("apply"), allModels, failures);
                    }
                }
            }

            //? if >=1.21.5 {
            /*DataResult<BlockModelDefinition> parsed = BlockModelDefinition.CODEC.parse(JsonOps.INSTANCE, json);
            if (parsed.error().isPresent()) {
                failures.add(fileName + " failed Minecraft 1.21.5 BlockModelDefinition.CODEC: "
                        + parsed.error().get().message());
            }
            *///?}
        }

        assertTrue(failures.isEmpty(), () -> "Blockstate integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testModelsHaveValidParentsTexturesAndCompleteVariableBindings() throws IOException {
        Path assetsRoot = resolveModAssetsRoot();
        Path modelsRoot = assetsRoot.resolve("models");
        Path texturesRoot = assetsRoot.resolve("textures");
        Map<String, JsonObject> allModels = loadAllModels(modelsRoot);
        Set<String> allTextures = listPngFiles(texturesRoot);
        assertFalse(allModels.isEmpty(), "Expected model JSON files");
        assertFalse(allTextures.isEmpty(), "Expected texture PNG files");

        List<String> failures = new ArrayList<>();

        for (Map.Entry<String, JsonObject> entry : allModels.entrySet()) {
            String modelKey = entry.getKey();
            JsonObject model = entry.getValue();

            if (model.has("parent")) {
                String parent = model.get("parent").getAsString();
                if (parent.startsWith(MOD_PREFIX)) {
                    String parentPath = parent.substring(MOD_PREFIX.length());
                    if (!allModels.containsKey(parentPath)) {
                        failures.add(modelKey + ": missing parent model '" + parent + "'");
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
                    if (KNOWN_INVALID_EXTERNAL_TEXTURES.contains(texVal)) {
                        failures.add(modelKey + ": texture '" + texKey + "' uses known-invalid external path (" + texVal + ")");
                    }
                    if (InfinityButtons.MOD_ID.equals(namespace) && !allTextures.contains(path)) {
                        failures.add(modelKey + ": missing mod texture '" + texVal + "' (key '" + texKey + "')");
                    }
                }
            }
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

        assertTrue(failures.isEmpty(), () -> "Model/texture integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testCompatBlockModelsHaveValidThreeDimensionalGeometryAndUvRanges() throws IOException {
        Path blockModelsRoot = resolveModAssetsRoot().resolve("models/block");
        List<String> compatSubdirs = List.of(
                "aether",
                "anotherfurniture",
                "bop",
                "deeperdarker",
                "exposure",
                "farmersdelight",
                "handcrafted",
                "mynethersdelight",
                "supplementaries",
                "twilightforest",
                "waystones"
        );
        // Upstream Blockbench cutout/translucent sprite planes (crossed plant planes, cloth flaps, cup handle, trophy sprites)
        Set<String> allowedSpritePlaneModels = Set.of(
                "handcrafted/props/berry_jam_jar_pressed.json",
                "handcrafted/props/terracotta_cup_pressed.json",
                "handcrafted/trophies/blaze_trophy_pressed.json",
                "handcrafted/trophies/goat_trophy_pressed.json",
                "mynethersdelight/potted_bullet_pepper_pressed.json"
        );

        List<String> failures = new ArrayList<>();
        int checkedModels = 0;

        for (String subdir : compatSubdirs) {
            Path dir = blockModelsRoot.resolve(subdir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            for (Path modelFile : listJsonFilesRecursive(dir)) {
                checkedModels++;
                String rel = blockModelsRoot.relativize(modelFile).toString().replace('\\', '/');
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
                    int zeroAxes = 0;
                    for (int axis = 0; axis < 3; axis++) {
                        float delta = to.get(axis).getAsFloat() - from.get(axis).getAsFloat();
                        if (delta < 0.0f) {
                            failures.add(rel + " elem[" + i + "]: inverted axis " + axis + " (delta=" + delta + ")");
                        } else if (delta == 0.0f) {
                            zeroAxes++;
                        }
                    }
                    if (zeroAxes > 1) {
                        failures.add(rel + " elem[" + i + "]: degenerate line/point element (zeroAxes=" + zeroAxes + ")");
                    } else if (zeroAxes == 1 && !allowedSpritePlaneModels.contains(rel)) {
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
        }

        assertTrue(checkedModels > 0, "Expected compat block models to be validated");
        assertTrue(failures.isEmpty(), () -> "Compat model geometry/UV failures:\n - " + String.join("\n - ", failures));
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

        List<String> failures = validateSoundDefinitions(soundsJson, registeredSounds, allOggFiles);
        assertTrue(failures.isEmpty(), () -> "Sound asset integrity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testSoundDefinitionValidatorHandlesObjectEntriesEventRefsAndExternalNamespaces() {
        JsonObject validJson = JsonParser.parseString(
                """
                {
                  "custom_click": {
                    "sounds": [
                      "infinitybuttons:click_a",
                      { "name": "infinitybuttons:sub/click_b", "volume": 0.8, "pitch": 1.1, "stream": false },
                      { "name": "infinitybuttons:indirect_event", "type": "event" },
                      "minecraft:block/stone_button/click",
                      { "name": "minecraft:random/click", "pitch": 0.9 }
                    ]
                  }
                }
                """
        ).getAsJsonObject();

        List<String> validFailures = validateSoundDefinitions(
                validJson,
                Set.of("custom_click"),
                Set.of("click_a", "sub/click_b")
        );
        assertTrue(validFailures.isEmpty(), () -> "Expected no validation errors, got: " + validFailures);

        JsonObject invalidJson = JsonParser.parseString(
                """
                {
                  "missing_ogg": {
                    "sounds": [
                      "infinitybuttons:does_not_exist",
                      { "name": "infinitybuttons:also_missing", "volume": 0.5 }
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
                Set.of()
        );
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("unlisted_sound")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("empty_sounds")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("does_not_exist")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("also_missing")));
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
            Set<String> allOggFiles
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

        for (Map.Entry<String, JsonElement> entry : soundsJson.entrySet()) {
            String soundKey = entry.getKey();
            if (!entry.getValue().isJsonObject()) {
                failures.add("sounds.json entry '" + soundKey + "' is not a JSON object");
                continue;
            }
            JsonObject def = entry.getValue().getAsJsonObject();
            if (!def.has("sounds") || !def.get("sounds").isJsonArray()) {
                failures.add("sounds.json entry '" + soundKey + "' is missing 'sounds' array");
                continue;
            }
            JsonArray soundsArray = def.getAsJsonArray("sounds");
            for (int i = 0; i < soundsArray.size(); i++) {
                JsonElement elem = soundsArray.get(i);
                String soundRef;
                if (elem.isJsonPrimitive() && elem.getAsJsonPrimitive().isString()) {
                    soundRef = elem.getAsString();
                } else if (elem.isJsonObject()) {
                    JsonObject obj = elem.getAsJsonObject();
                    if (obj.has("type") && obj.get("type").isJsonPrimitive()
                            && "event".equals(obj.get("type").getAsString())) {
                        continue;
                    }
                    if (!obj.has("name") || !obj.get("name").isJsonPrimitive()
                            || !obj.get("name").getAsJsonPrimitive().isString()) {
                        failures.add("sounds.json '" + soundKey + "'[" + i + "]: sound object missing string 'name'");
                        continue;
                    }
                    soundRef = obj.get("name").getAsString();
                } else {
                    failures.add("sounds.json '" + soundKey + "'[" + i + "]: expected string or object entry");
                    continue;
                }

                if (soundRef.startsWith(MOD_PREFIX)) {
                    String oggPath = soundRef.substring(MOD_PREFIX.length());
                    if (!allOggFiles.contains(oggPath)) {
                        failures.add("sounds.json '" + soundKey + "'[" + i + "]: missing sound file 'assets/"
                                + InfinityButtons.MOD_ID + "/sounds/" + oggPath + ".ogg'");
                    }
                }
            }
        }
        return failures;
    }

    private static void validateApplyElement(
            String fileName,
            String context,
            JsonElement element,
            Map<String, JsonObject> allModels,
            List<String> failures
    ) {
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                validateApplyObject(fileName, context + "[" + i + "]", array.get(i).getAsJsonObject(), allModels, failures);
            }
        } else if (element.isJsonObject()) {
            validateApplyObject(fileName, context, element.getAsJsonObject(), allModels, failures);
        } else {
            failures.add(fileName + " " + context + ": expected object or array");
        }
    }

    private static void validateApplyObject(
            String fileName,
            String context,
            JsonObject apply,
            Map<String, JsonObject> allModels,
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
        Set<String> ids = new TreeSet<>();
        addRegistryEntries(ids, InfinityButtonsBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, AetherBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, AnotherFurnitureBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, BopBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, CreateBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, DeeperDarkerBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, ExposureBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, FarmersDelightBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, HandcraftedBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, MyNethersDelightBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, SupplementariesBlocks.BLOCKS.getEntries());
        addRegistryEntries(ids, WaystonesBlocks.BLOCKS.getEntries());
        //? if neoforge {
        addRegistryEntries(ids, TwilightForestBlocks.BLOCKS.getEntries());
        //?}
        return ids;
    }

    private static Set<String> collectRegisteredItemPaths() {
        Set<String> ids = new TreeSet<>();
        addItemEntries(ids, InfinityButtonsItems.ITEMS.getEntries());
        addItemEntries(ids, AetherItems.ITEMS.getEntries());
        addItemEntries(ids, AnotherFurnitureItems.ITEMS.getEntries());
        addItemEntries(ids, BopItems.ITEMS.getEntries());
        addItemEntries(ids, CreateItems.ITEMS.getEntries());
        addItemEntries(ids, DeeperDarkerItems.ITEMS.getEntries());
        addItemEntries(ids, ExposureItems.ITEMS.getEntries());
        addItemEntries(ids, FarmersDelightItems.ITEMS.getEntries());
        addItemEntries(ids, HandcraftedItems.ITEMS.getEntries());
        addItemEntries(ids, MyNethersDelightItems.ITEMS.getEntries());
        addItemEntries(ids, SupplementariesItems.ITEMS.getEntries());
        addItemEntries(ids, WaystonesItems.ITEMS.getEntries());
        //? if neoforge {
        addItemEntries(ids, TwilightForestItems.ITEMS.getEntries());
        //?}
        return ids;
    }

    private static void addRegistryEntries(Set<String> out, Iterable<? extends RegistryEntry<? extends Block>> entries) {
        for (RegistryEntry<? extends Block> entry : entries) {
            out.add(entry.getId().getPath());
        }
    }

    private static void addItemEntries(Set<String> out, Iterable<? extends RegistryEntry<? extends Item>> entries) {
        for (RegistryEntry<? extends Item> entry : entries) {
            out.add(entry.getId().getPath());
        }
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
