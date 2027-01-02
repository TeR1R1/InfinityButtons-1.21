package net.larsmans.infinitybuttons.datapack;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class DatapackSemanticsTest {

    private static final String MOD_NAMESPACE = InfinityButtons.MOD_ID + ":";
    private static final String MOD_TAG_PREFIX = "#" + MOD_NAMESPACE;
    private static final String CONVENTION_TAG_PREFIX = "#c:";
    private static final String CHIPPED_INTEROP_RECIPE_PREFIX = MOD_NAMESPACE + "chipped/";
    private static final Set<String> BUILTIN_DATAPACK_NAMESPACES = Set.of("minecraft", InfinityButtons.MOD_ID, "c");
    // Explicit alias table for third-party mods whose resource namespace differs from their declared modid.
    private static final Map<String, String> EXTERNAL_NAMESPACE_TO_MOD_ID = Map.of();
    private static final List<String> MINEABLE_BLOCK_TAGS = List.of(
            "minecraft:mineable/pickaxe",
            "minecraft:mineable/axe",
            "minecraft:mineable/shovel",
            "minecraft:mineable/hoe"
    );
    private static final Set<String> NON_CRAFTABLE_ITEMS = Set.of();
    private static final Pattern DELEGATED_LOOT_BLOCK_PATTERN = Pattern.compile(
            "registerBlock\\(\\s*\"([a-z0-9_]+)\"\\s*,[^;]*(?:wallTorchSettings|lootFrom|overrideLootTable|dropsLike)"
    );
    private static final Pattern DELEGATED_LOOT_TARGET_PATTERN = Pattern.compile(
            "registerBlock\\(\\s*\"([a-z0-9_]+)\"\\s*,[^;]*(?:"
                    + "wallTorchSettings\\((?:[^()]+|\\([^()]*\\))*\\b([A-Z][A-Z0-9_]*)\\s*\\)"
                    + "|(?:lootFrom|overrideLootTable|dropsLike)\\((?:[^()]+|\\([^()]*\\))*\\b([A-Z][A-Z0-9_]*)\\b[^)]*\\)"
                    + ")"
    );
    private static final Pattern BLOCK_FIELD_REGISTRATION_PATTERN = Pattern.compile(
            "([A-Z][A-Z0-9_]*)\\s*=\\s*(?:[A-Za-z0-9_]+\\.)?registerBlock\\(\\s*\"([a-z0-9_]+)\""
    );
    private static final Set<String> EXPECTED_VANILLA_BUTTON_OVERRIDES = Set.of(
            "oak_button",
            "spruce_button",
            "birch_button",
            "jungle_button",
            "acacia_button",
            "dark_oak_button",
            "mangrove_button",
            "cherry_button",
            "bamboo_button",
            "crimson_button",
            "warped_button",
            "stone_button",
            "polished_blackstone_button"
    );
    private static final Set<String> CRAFTING_RECIPE_TYPES = Set.of(
            "minecraft:crafting_shapeless",
            "minecraft:crafting_shaped"
    );
    private static final Set<String> VALID_CRAFTING_RECIPE_CATEGORIES = Set.of(
            "building",
            "redstone",
            "equipment",
            "misc"
    );
    private static final Set<String> NON_WOODEN_AXE_MINEABLE_SECRET_BUTTONS = Set.of(
            "fishofthieves_ripe_pineapple_secret_button",
            "vinery_grapevine_pot_secret_button",
            "mcwlights_framed_torch_button"
    );

    @Test
    void testBlockLootTablesAreCompleteAndReferenceValidItems() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Set<String> registeredBlocks = registeredBlockPaths();
        Set<String> registeredItems = registeredItemPaths();
        Map<String, String> delegatedLootTargets = findDelegatedLootTargets(repoRoot);
        Set<String> delegatedLootBlocks = delegatedLootTargets.keySet();

        assertFalse(registeredBlocks.isEmpty(), "Expected registered blocks in InfinityButtonsBlocks");
        assertFalse(delegatedLootBlocks.isEmpty(), "Expected wall torch blocks with delegated loot tables");

        List<Path> lootTableFiles = collectJsonFiles(
                dataDirectories(repoRoot),
                "infinitybuttons/loot_table/blocks"
        );
        assertFalse(lootTableFiles.isEmpty(), "Expected block loot table JSON files");

        Set<String> lootTableIds = new TreeSet<>();
        List<String> failures = new ArrayList<>();

        for (Path file : lootTableFiles) {
            String blockId = stripJsonExtension(file.getFileName().toString());
            lootTableIds.add(blockId);

            if (!registeredBlocks.contains(blockId)) {
                failures.add("Orphaned block loot table (block not registered): " + relativePath(repoRoot, file));
            }

            JsonObject root = parseJsonObject(file);
            validateBlockLootTableObject(blockId, relativePath(repoRoot, file), root, registeredItems, failures);
        }

        for (String blockId : registeredBlocks) {
            if (!lootTableIds.contains(blockId) && !delegatedLootBlocks.contains(blockId)) {
                failures.add("Missing block loot table for registered block: " + MOD_NAMESPACE + blockId);
            }
        }

        for (Map.Entry<String, String> entry : delegatedLootTargets.entrySet()) {
            String delegatedBlockId = entry.getKey();
            String targetBlockId = entry.getValue();
            if (targetBlockId == null || targetBlockId.isBlank()) {
                failures.add("Delegated loot block has unresolved target standing torch: "
                        + MOD_NAMESPACE + delegatedBlockId);
                continue;
            }
            if (!registeredBlocks.contains(targetBlockId)) {
                failures.add("Delegated loot block " + MOD_NAMESPACE + delegatedBlockId
                        + " targets unregistered block: " + MOD_NAMESPACE + targetBlockId);
            }
            if (!lootTableIds.contains(targetBlockId)) {
                failures.add("Delegated loot block " + MOD_NAMESPACE + delegatedBlockId
                        + " targets missing loot table: infinitybuttons/loot_table/blocks/"
                        + targetBlockId + ".json");
            }
        }

        assertTrue(failures.isEmpty(), () -> "Block loot table validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testRecipesUseModernResultIdSchemaAndValidReferences() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredItems = registeredItemPaths();
        Set<String> definedItemTags = collectTagIds(dataDirs, "item");

        List<Path> recipeFiles = new ArrayList<>();
        recipeFiles.addAll(collectJsonFiles(dataDirs, "infinitybuttons/recipe"));
        recipeFiles.addAll(collectJsonFiles(dataDirs, "minecraft/recipe"));
        assertFalse(recipeFiles.isEmpty(), "Expected recipe JSON files");

        List<String> failures = new ArrayList<>();
        for (Path file : recipeFiles) {
            String rel = relativePath(repoRoot, file);
            JsonObject root = parseJsonObject(file);
            validateRecipeObject(root, registeredItems, definedItemTags, rel, failures);
        }

        assertTrue(failures.isEmpty(), () -> "Recipe validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testProcessedClasspathRecipesMatchTargetVersionSchema() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredItems = registeredItemPaths();
        Set<String> definedItemTags = collectTagIds(dataDirs, "item");

        List<Path> recipeFiles = new ArrayList<>();
        recipeFiles.addAll(collectJsonFiles(dataDirs, "infinitybuttons/recipe"));
        recipeFiles.addAll(collectJsonFiles(dataDirs, "minecraft/recipe"));
        assertFalse(recipeFiles.isEmpty(), "Expected recipe JSON files");

        //? if >=1.21.4 {
        /*boolean expectModern1214Format = true;
        *///?} else {
        boolean expectModern1214Format = false;
        //?}

        List<String> failures = new ArrayList<>();
        int verifiedCount = 0;
        for (Path file : recipeFiles) {
            Path dataRoot = findDataDirectoryRoot(dataDirs, file);
            String resourcePath = "data/" + dataRoot.relativize(file).toString().replace('\\', '/');
            String content;
            try (InputStream stream = DatapackSemanticsTest.class.getClassLoader().getResourceAsStream(resourcePath)) {
                if (stream == null) {
                    failures.add("Missing processed recipe resource on classpath: " + resourcePath);
                    continue;
                }
                content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
            JsonObject root = JsonParser.parseString(content).getAsJsonObject();
            validateProcessedRecipeObject(
                    root,
                    expectModern1214Format,
                    registeredItems,
                    definedItemTags,
                    resourcePath,
                    failures
            );
            verifiedCount++;
        }

        assertEquals(recipeFiles.size(), verifiedCount,
                "Expected all source recipe files to be present on the processed classpath");
        assertTrue(failures.isEmpty(),
                () -> "Processed classpath recipe validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testVanillaButtonOverrideRecipesCoverAllWoodAndStoneButtons() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> vanillaRecipes = collectJsonFiles(dataDirectories(repoRoot), "minecraft/recipe");

        Set<String> foundOverrides = new TreeSet<>();
        List<String> failures = new ArrayList<>();

        for (Path file : vanillaRecipes) {
            String id = stripJsonExtension(file.getFileName().toString());
            foundOverrides.add(id);

            JsonObject root = parseJsonObject(file);
            JsonObject result = root.getAsJsonObject("result");
            String expectedResultId = "minecraft:" + id;
            if (result == null || !result.has("id") || !expectedResultId.equals(result.get("id").getAsString())) {
                failures.add("Vanilla override recipe " + id + " does not produce " + expectedResultId);
            }
            if (result == null || !result.has("count") || result.get("count").getAsInt() != 4) {
                failures.add("Vanilla override recipe " + id + " does not produce count 4");
            }
        }

        for (String expected : EXPECTED_VANILLA_BUTTON_OVERRIDES) {
            if (!foundOverrides.contains(expected)) {
                failures.add("Missing vanilla button override recipe: data/minecraft/recipe/" + expected + ".json");
            }
        }

        assertTrue(failures.isEmpty(), () -> "Vanilla button override failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testPaleOakButtonOverrideRecipeIsGatedTo1214AndNewer() throws IOException {
        String resourcePath = "data/minecraft/recipe/pale_oak_button.json";
        Path processedResourcesDir = findProcessedMainResourcesDir();
        Path recipeFile = processedResourcesDir.resolve(resourcePath);

        //? if >=1.21.4 {
        /*boolean expectPaleOakRecipe = true;
        *///?} else {
        boolean expectPaleOakRecipe = false;
        //?}

        if (!expectPaleOakRecipe) {
            assertFalse(Files.exists(recipeFile),
                    "Expected " + resourcePath + " to be absent on pre-1.21.4 targets");
            return;
        }

        assertTrue(Files.isRegularFile(recipeFile),
                "Expected processed recipe resource for >=1.21.4: " + resourcePath);
        JsonObject root = parseJsonObject(recipeFile);

        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredItems = registeredItemPaths();
        Set<String> definedItemTags = collectTagIds(dataDirs, "item");
        List<String> failures = new ArrayList<>();
        validateProcessedRecipeObject(root, true, registeredItems, definedItemTags, resourcePath, failures);
        assertTrue(failures.isEmpty(),
                () -> "Processed pale_oak_button recipe validation failures:\n - " + String.join("\n - ", failures));

        assertEquals("minecraft:crafting_shapeless", root.get("type").getAsString(),
                "Expected shapeless crafting recipe type in " + resourcePath);
        assertTrue(root.has("category") && root.get("category").isJsonPrimitive(),
                "Expected category field in " + resourcePath);
        assertEquals("redstone", root.get("category").getAsString(),
                "Expected redstone category in " + resourcePath);
        assertEquals("wooden_button", root.get("group").getAsString(),
                "Expected wooden_button group in " + resourcePath);

        JsonArray ingredients = root.getAsJsonArray("ingredients");
        assertNotNull(ingredients, "Expected ingredients array in " + resourcePath);
        assertEquals(1, ingredients.size(), "Expected single ingredient in " + resourcePath);
        JsonElement ingredient = ingredients.get(0);
        assertTrue(ingredient.isJsonPrimitive() && ingredient.getAsJsonPrimitive().isString(),
                "Expected 1.21.4+ string ingredient in " + resourcePath);
        assertEquals("minecraft:pale_oak_planks", ingredient.getAsString(),
                "Expected minecraft:pale_oak_planks ingredient in " + resourcePath);

        JsonObject result = root.getAsJsonObject("result");
        assertNotNull(result, "Expected result object in " + resourcePath);
        assertEquals("minecraft:pale_oak_button", result.get("id").getAsString(),
                "Expected minecraft:pale_oak_button result id in " + resourcePath);
        assertEquals(4, result.get("count").getAsInt(),
                "Expected count 4 in " + resourcePath);
    }

    @Test
    void testCraftingRecipesExplicitlyDeclareRedstoneCategory() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);

        List<Path> recipeFiles = new ArrayList<>();
        recipeFiles.addAll(collectJsonFiles(dataDirs, "infinitybuttons/recipe"));
        recipeFiles.addAll(collectJsonFiles(dataDirs, "minecraft/recipe"));
        assertFalse(recipeFiles.isEmpty(), "Expected recipe JSON files");

        List<String> failures = new ArrayList<>();
        int craftingRecipesChecked = 0;
        for (Path file : recipeFiles) {
            String rel = relativePath(repoRoot, file);
            JsonObject root = parseJsonObject(file);
            if (!root.has("type") || !root.get("type").isJsonPrimitive()) {
                continue;
            }
            String type = root.get("type").getAsString();
            if (!CRAFTING_RECIPE_TYPES.contains(type)) {
                continue;
            }
            craftingRecipesChecked++;
            if (!root.has("category")
                    || !root.get("category").isJsonPrimitive()
                    || !"redstone".equals(root.get("category").getAsString())) {
                failures.add("Crafting recipe must declare \"category\": \"redstone\": " + rel);
            }
        }

        assertTrue(craftingRecipesChecked > 0, "Expected crafting recipes to be checked for redstone category");
        assertTrue(failures.isEmpty(),
                () -> "Crafting recipe category validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testRecipeAdvancementsReferenceExistingRecipes() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> allRecipes = collectAllRecipeIds(dataDirs);
        Set<String> registeredItems = registeredItemPaths();
        Set<String> definedItemTags = collectTagIds(dataDirs, "item");

        List<Path> recipeAdvancements = collectJsonFiles(dataDirs, "infinitybuttons/advancement/recipe");
        assertFalse(recipeAdvancements.isEmpty(), "Expected recipe advancement JSON files");

        List<String> failures = new ArrayList<>();
        for (Path file : recipeAdvancements) {
            String rel = relativePath(repoRoot, file);
            JsonObject root = parseJsonObject(file);

            if (!root.has("rewards") || !root.getAsJsonObject("rewards").has("recipes")) {
                failures.add("Recipe advancement missing rewards.recipes: " + rel);
            } else {
                JsonArray rewardRecipes = root.getAsJsonObject("rewards").getAsJsonArray("recipes");
                if (rewardRecipes.isEmpty()) {
                    failures.add("Recipe advancement has empty rewards.recipes: " + rel);
                }
                for (JsonElement element : rewardRecipes) {
                    String recipeId = element.getAsString();
                    if (!allRecipes.contains(recipeId)) {
                        failures.add("Unknown recipe '" + recipeId + "' in rewards.recipes of " + rel);
                    }
                }
            }

            validateAdvancementRequirementsAndCriteria(root, rel, failures);

            if (root.has("criteria") && root.get("criteria").isJsonObject()) {
                JsonObject criteria = root.getAsJsonObject("criteria");
                if (criteria.has("has_the_recipe") && criteria.get("has_the_recipe").isJsonObject()) {
                    JsonObject hasTheRecipe = criteria.getAsJsonObject("has_the_recipe");
                    JsonObject conditions = hasTheRecipe.getAsJsonObject("conditions");
                    if (conditions == null || !conditions.has("recipe")) {
                        failures.add("Recipe advancement missing criteria.has_the_recipe.conditions.recipe: " + rel);
                    } else {
                        String recipeId = conditions.get("recipe").getAsString();
                        if (!allRecipes.contains(recipeId)) {
                            failures.add("Unknown recipe '" + recipeId
                                    + "' in criteria.has_the_recipe.conditions.recipe of " + rel);
                        }
                    }
                }
                validateAdvancementItemPredicates(criteria, registeredItems, definedItemTags, rel, failures);
            }
        }

        assertTrue(failures.isEmpty(), () -> "Recipe advancement validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testGameplayAdvancementsAndCustomTriggersAreValid() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredBlocks = registeredBlockPaths();
        Set<String> registeredItems = registeredItemPaths();
        Set<String> registeredTriggers = registeredTriggerPaths();
        Set<String> definedBlockTags = collectTagIds(dataDirs, "block");
        Set<String> definedItemTags = collectTagIds(dataDirs, "item");

        assertEquals(
                Set.of("safety_button_head", "emergency_button_press", "wax_off"),
                registeredTriggers,
                "Unexpected set of registered custom triggers in InfinityButtonsTriggers"
        );

        List<Path> gameplayAdvancements = collectDirectJsonFiles(dataDirs, "infinitybuttons/advancement");
        assertFalse(gameplayAdvancements.isEmpty(), "Expected gameplay advancement JSON files");

        Set<String> gameplayAdvancementIds = new TreeSet<>();
        for (Path file : gameplayAdvancements) {
            gameplayAdvancementIds.add(MOD_NAMESPACE + stripJsonExtension(file.getFileName().toString()));
        }

        Set<String> referencedModTriggers = new TreeSet<>();
        List<String> failures = new ArrayList<>();

        for (Path file : gameplayAdvancements) {
            String rel = relativePath(repoRoot, file);
            JsonObject root = parseJsonObject(file);

            if (root.has("parent") && root.get("parent").isJsonPrimitive()) {
                String parent = root.get("parent").getAsString();
                if (parent.startsWith(MOD_NAMESPACE) && !gameplayAdvancementIds.contains(parent)) {
                    failures.add("Unknown parent advancement '" + parent + "' in " + rel);
                }
            }

            if (root.has("display") && root.get("display").isJsonObject()) {
                JsonObject display = root.getAsJsonObject("display");
                if (display.has("icon") && display.get("icon").isJsonObject()) {
                    JsonObject icon = display.getAsJsonObject("icon");
                    if (icon.has("id") && icon.get("id").isJsonPrimitive()) {
                        validateModItemRef(icon.get("id").getAsString(), registeredItems, "display.icon.id", rel, failures);
                    }
                }
            }

            validateAdvancementRequirementsAndCriteria(root, rel, failures);

            if (root.has("criteria") && root.get("criteria").isJsonObject()) {
                JsonObject criteria = root.getAsJsonObject("criteria");
                for (Map.Entry<String, JsonElement> entry : criteria.entrySet()) {
                    if (!entry.getValue().isJsonObject()) {
                        continue;
                    }
                    JsonObject criterion = entry.getValue().getAsJsonObject();
                    if (criterion.has("trigger") && criterion.get("trigger").isJsonPrimitive()) {
                        String trigger = criterion.get("trigger").getAsString();
                        if (trigger.startsWith(MOD_NAMESPACE)) {
                            String triggerPath = trigger.substring(MOD_NAMESPACE.length());
                            referencedModTriggers.add(triggerPath);
                            if (!registeredTriggers.contains(triggerPath)) {
                                failures.add("Unknown custom trigger '" + trigger + "' in " + rel);
                            }
                        }
                    }
                    if (criterion.has("conditions") && criterion.get("conditions").isJsonObject()) {
                        validateAdvancementConditions(
                                criterion.getAsJsonObject("conditions"),
                                registeredBlocks,
                                registeredItems,
                                definedBlockTags,
                                definedItemTags,
                                rel,
                                failures
                        );
                    }
                }
            }
        }

        assertTrue(failures.isEmpty(), () -> "Gameplay advancement validation failures:\n - " + String.join("\n - ", failures));
        assertTrue(referencedModTriggers.contains("safety_button_head"),
                "Expected safety_button_head trigger to be referenced by a gameplay advancement");
        assertTrue(referencedModTriggers.contains("emergency_button_press"),
                "Expected emergency_button_press trigger to be referenced by a gameplay advancement");

        // WaxedCopperButton triggers WAX_OFF_TRIGGER and directly awards vanilla minecraft:husbandry/wax_off.
        // Assert the currently unreferenced trigger set explicitly so any change is deliberate.
        Set<String> unreferencedTriggers = new TreeSet<>(registeredTriggers);
        unreferencedTriggers.removeAll(referencedModTriggers);
        assertEquals(Set.of("wax_off"), unreferencedTriggers,
                "Unexpected unreferenced custom triggers in InfinityButtonsTriggers");
    }

    @Test
    void testDingDongAdvancementUsesDefaultBlockUseTrigger() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path dingDongFile = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/ding_dong.json");
        JsonObject root = parseJsonObject(dingDongFile);
        JsonObject criteria = root.getAsJsonObject("criteria");
        assertNotNull(criteria, "Expected criteria object in ding_dong.json");

        for (String criterionName : List.of("doorbell", "doorbell_button")) {
            JsonObject criterion = criteria.getAsJsonObject(criterionName);
            assertNotNull(criterion, "Expected criterion '" + criterionName + "' in ding_dong.json");
            assertEquals(
                    "minecraft:default_block_use",
                    criterion.get("trigger").getAsString(),
                    "Expected criterion '" + criterionName + "' in ding_dong.json to use minecraft:default_block_use"
            );
        }
    }

    @Test
    void testFirstButtonAdvancementCoversAllRegisteredItemsAndDoorbells() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Path firstButtonFile = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/first_button.json");
        JsonObject root = parseJsonObject(firstButtonFile);

        JsonObject criteria = root.getAsJsonObject("criteria");
        assertNotNull(criteria, "Expected criteria object in first_button.json");
        for (String expectedCriterion : List.of(
                "buttons",
                "large_buttons",
                "secret_buttons",
                "emergency_buttons",
                "safe_emergency_buttons",
                "torch_buttons",
                "lantern_buttons",
                "console_buttons",
                "other_buttons",
                "common_buttons"
        )) {
            assertTrue(criteria.has(expectedCriterion),
                    "Expected backwards-compatible criterion '" + expectedCriterion + "' in first_button.json");
        }

        Map<String, JsonObject> itemTags = loadAllTagObjects(dataDirs, "item");
        Set<String> coveredItems = expandAdvancementInventoryChangedModItems(root, itemTags);
        Set<String> registeredItems = registeredItemPaths();
        assertFalse(registeredItems.isEmpty(), "Expected registered mod items");

        List<String> missingItems = new ArrayList<>();
        for (String itemId : registeredItems) {
            if (!coveredItems.contains(itemId)) {
                missingItems.add(MOD_NAMESPACE + itemId);
            }
        }
        assertTrue(missingItems.isEmpty(),
                () -> "first_button.json does not cover all registered mod items:\n - "
                        + String.join("\n - ", missingItems));
        assertTrue(coveredItems.contains("doorbell"),
                "Expected first_button.json to cover infinitybuttons:doorbell (parent of ding_dong)");
        assertTrue(coveredItems.contains("doorbell_button"),
                "Expected first_button.json to cover infinitybuttons:doorbell_button (parent of ding_dong)");
    }

    @Test
    void testRootAdvancementBackgroundMatchesTargetVersionAndTextureExists() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path processedResourcesDir = findProcessedMainResourcesDir();
        Path sourceAdvRoot = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement");
        Path processedAdvRoot = processedResourcesDir.resolve("data/infinitybuttons/advancement");

        //? if >=1.21.5 {
        /*boolean is1215OrNewer = true;
        String expectedRootBackground = "infinitybuttons:block/copper_button";
        *///?} else {
        boolean is1215OrNewer = false;
        String expectedRootBackground = "infinitybuttons:textures/block/copper_button.png";
        //?}

        String rootResourcePath = "data/infinitybuttons/advancement/root.json";
        String rootContent;
        try (InputStream stream = DatapackSemanticsTest.class.getClassLoader().getResourceAsStream(rootResourcePath)) {
            assertNotNull(stream, "Expected processed advancement resource on classpath: " + rootResourcePath);
            rootContent = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        JsonObject rootAdv = JsonParser.parseString(rootContent).getAsJsonObject();
        JsonObject rootDisplay = rootAdv.getAsJsonObject("display");
        assertNotNull(rootDisplay, "Expected display object in " + rootResourcePath);
        assertTrue(rootDisplay.has("background") && rootDisplay.get("background").isJsonPrimitive(),
                "Expected string display.background in " + rootResourcePath);
        assertEquals(expectedRootBackground, rootDisplay.get("background").getAsString(),
                "Unexpected display.background format in processed " + rootResourcePath);

        assertTrue(Files.isDirectory(processedAdvRoot),
                "Expected processed advancements directory: " + processedAdvRoot);

        Set<String> sourceAdvPaths = collectRelativeJsonPaths(sourceAdvRoot);
        Set<String> processedAdvPaths = collectRelativeJsonPaths(processedAdvRoot);
        assertFalse(sourceAdvPaths.isEmpty(), "Expected source advancement JSON files");
        assertEquals(sourceAdvPaths, processedAdvPaths,
                "Processed advancements on target classpath must match source advancement set");

        List<String> failures = new ArrayList<>();
        int gameplayCount = 0;
        int recipeCount = 0;
        ClassLoader classLoader = DatapackSemanticsTest.class.getClassLoader();
        for (String relAdv : processedAdvPaths) {
            String cpPath = "data/infinitybuttons/advancement/" + relAdv;
            boolean isRecipeAdv = relAdv.startsWith("recipe/");
            if (isRecipeAdv) {
                recipeCount++;
            } else {
                gameplayCount++;
            }
            try (InputStream stream = classLoader.getResourceAsStream(cpPath)) {
                if (stream == null) {
                    failures.add("Processed advancement missing from classpath: " + cpPath);
                    continue;
                }
                JsonObject advJson = JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
                        .getAsJsonObject();
                validateProcessedAdvancementObject(cpPath, advJson, is1215OrNewer, isRecipeAdv, repoRoot, failures);
            }
        }

        assertTrue(gameplayCount > 0, "Expected processed gameplay advancements to be validated");
        assertTrue(recipeCount > 0, "Expected processed recipe advancements to be validated");
        assertTrue(failures.isEmpty(),
                () -> "Processed advancement validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testProcessedAdvancementValidatorDetectsLegacyBackgroundMissingTextureAndInvalidStructure() {
        Path repoRoot = findRepositoryRoot();

        JsonObject legacyBgOn1215 = JsonParser.parseString("""
                {
                  "display": {
                    "background": "infinitybuttons:textures/block/copper_button.png"
                  },
                  "criteria": {
                    "tick": { "trigger": "minecraft:tick" }
                  }
                }
                """).getAsJsonObject();
        List<String> legacyBgFailures = new ArrayList<>();
        validateProcessedAdvancementObject(
                "data/infinitybuttons/advancement/root.json",
                legacyBgOn1215,
                true,
                false,
                repoRoot,
                legacyBgFailures
        );
        assertTrue(legacyBgFailures.stream().anyMatch(msg -> msg.contains("1.21.5+ ClientAsset")),
                "Expected 1.21.5+ ClientAsset background format error, got: " + legacyBgFailures);

        JsonObject missingTextureAndCriteria = JsonParser.parseString("""
                {
                  "display": {
                    "background": "infinitybuttons:block/does_not_exist_texture"
                  }
                }
                """).getAsJsonObject();
        List<String> missingFailures = new ArrayList<>();
        validateProcessedAdvancementObject(
                "data/infinitybuttons/advancement/recipe/redstone/broken.json",
                missingTextureAndCriteria,
                true,
                true,
                repoRoot,
                missingFailures
        );
        assertTrue(missingFailures.stream().anyMatch(msg -> msg.contains("missing non-empty 'criteria'")),
                "Expected missing criteria error, got: " + missingFailures);
        assertTrue(missingFailures.stream().anyMatch(msg -> msg.contains("missing 'rewards.recipes'")),
                "Expected missing rewards.recipes error, got: " + missingFailures);
        assertTrue(missingFailures.stream().anyMatch(msg -> msg.contains("background texture does not exist")),
                "Expected missing background texture error, got: " + missingFailures);
    }

    private static void validateProcessedAdvancementObject(
            String rel,
            JsonObject root,
            boolean is1215OrNewer,
            boolean isRecipeAdvancement,
            Path repoRoot,
            List<String> failures
    ) {
        if (!root.has("criteria") || !root.get("criteria").isJsonObject()
                || root.getAsJsonObject("criteria").isEmpty()) {
            failures.add("Processed advancement missing non-empty 'criteria' object: " + rel);
        }
        if (isRecipeAdvancement) {
            boolean hasRecipes = root.has("rewards")
                    && root.get("rewards").isJsonObject()
                    && root.getAsJsonObject("rewards").has("recipes")
                    && root.getAsJsonObject("rewards").get("recipes").isJsonArray()
                    && !root.getAsJsonObject("rewards").getAsJsonArray("recipes").isEmpty();
            if (!hasRecipes) {
                failures.add("Processed recipe advancement missing 'rewards.recipes' array: " + rel);
            }
        }
        if (root.has("display") && root.get("display").isJsonObject()) {
            JsonObject display = root.getAsJsonObject("display");
            if (display.has("background")) {
                if (!display.get("background").isJsonPrimitive()
                        || !display.get("background").getAsJsonPrimitive().isString()) {
                    failures.add("Processed advancement has non-string display.background: " + rel);
                    return;
                }
                String background = display.get("background").getAsString();
                int colonIndex = background.indexOf(':');
                String namespace = colonIndex >= 0 ? background.substring(0, colonIndex) : "minecraft";
                String rawPath = colonIndex >= 0 ? background.substring(colonIndex + 1) : background;
                boolean hasLegacyPrefixOrSuffix = rawPath.startsWith("textures/") || rawPath.endsWith(".png");
                if (is1215OrNewer && hasLegacyPrefixOrSuffix) {
                    failures.add("Processed advancement display.background '" + background
                            + "' violates 1.21.5+ ClientAsset format (must strip 'textures/' and '.png'): " + rel);
                } else if (!is1215OrNewer && (!rawPath.startsWith("textures/") || !rawPath.endsWith(".png"))) {
                    failures.add("Processed advancement display.background '" + background
                            + "' violates pre-1.21.5 texture path format: " + rel);
                }
                String normalizedPath = rawPath;
                if (normalizedPath.startsWith("textures/")) {
                    normalizedPath = normalizedPath.substring("textures/".length());
                }
                if (normalizedPath.endsWith(".png")) {
                    normalizedPath = normalizedPath.substring(0, normalizedPath.length() - ".png".length());
                }
                if (InfinityButtons.MOD_ID.equals(namespace)) {
                    Path textureFile = repoRoot.resolve(
                            "src/main/resources/assets/" + namespace + "/textures/" + normalizedPath + ".png");
                    if (!Files.isRegularFile(textureFile)) {
                        failures.add("Processed advancement background texture does not exist (" + background
                                + " -> " + relativePath(repoRoot, textureFile) + "): " + rel);
                    }
                } else if ("minecraft".equals(namespace)) {
                    String vanillaTexture = "assets/minecraft/textures/" + normalizedPath + ".png";
                    if (DatapackSemanticsTest.class.getClassLoader().getResource(vanillaTexture) == null) {
                        failures.add("Processed advancement vanilla background texture does not exist ("
                                + background + "): " + rel);
                    }
                }
            }
        }
    }

    private static Set<String> collectRelativeJsonPaths(Path rootDir) throws IOException {
        Set<String> relPaths = new TreeSet<>();
        try (Stream<Path> walk = Files.walk(rootDir)) {
            walk.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .forEach(path -> relPaths.add(rootDir.relativize(path).toString().replace('\\', '/')));
        }
        return relPaths;
    }

    @Test
    void testNegativeRecipeStructureValidatorDetectsMalformedRecipes() {
        Set<String> items = Set.of("copper_button");
        Set<String> tags = Set.of("infinitybuttons:stone_buttons");

        JsonObject badShaped = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shaped",
                  "pattern": ["AB", "A"],
                  "key": {
                    "A": {"item": "minecraft:stone"},
                    "C": {"item": "minecraft:cobblestone"}
                  },
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> shapedFailures = new ArrayList<>();
        validateRecipeObject(badShaped, items, tags, "bad_shaped.json", shapedFailures);
        assertTrue(shapedFailures.stream().anyMatch(msg -> msg.contains("inconsistent row width")),
                "Expected inconsistent row width error, got: " + shapedFailures);
        assertTrue(shapedFailures.stream().anyMatch(msg -> msg.contains("undeclared key 'B'")),
                "Expected undeclared key 'B' error, got: " + shapedFailures);
        assertTrue(shapedFailures.stream().anyMatch(msg -> msg.contains("orphan key 'C'")),
                "Expected orphan key 'C' error, got: " + shapedFailures);

        JsonObject tooManyShapeless = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shapeless",
                  "ingredients": [
                    {"item": "minecraft:stone"}, {"item": "minecraft:stone"}, {"item": "minecraft:stone"},
                    {"item": "minecraft:stone"}, {"item": "minecraft:stone"}, {"item": "minecraft:stone"},
                    {"item": "minecraft:stone"}, {"item": "minecraft:stone"}, {"item": "minecraft:stone"},
                    {"item": "minecraft:stone"}
                  ],
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> shapelessFailures = new ArrayList<>();
        validateRecipeObject(tooManyShapeless, items, tags, "bad_shapeless.json", shapelessFailures);
        assertTrue(shapelessFailures.stream().anyMatch(msg -> msg.contains("1..9")),
                "Expected shapeless ingredients range error, got: " + shapelessFailures);

        JsonObject badStonecutting = JsonParser.parseString("""
                {
                  "type": "minecraft:stonecutting",
                  "result": {"id": "infinitybuttons:copper_button", "count": 0}
                }
                """).getAsJsonObject();
        List<String> stonecuttingFailures = new ArrayList<>();
        validateRecipeObject(badStonecutting, items, tags, "bad_stonecutting.json", stonecuttingFailures);
        assertTrue(stonecuttingFailures.stream().anyMatch(msg -> msg.contains("missing 'ingredient'")),
                "Expected missing ingredient error, got: " + stonecuttingFailures);
        assertTrue(stonecuttingFailures.stream().anyMatch(msg -> msg.contains("positive integer result.count")),
                "Expected positive result.count error, got: " + stonecuttingFailures);

        JsonObject unknownRecipeType = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shapd",
                  "ingredients": [{"item": "minecraft:stone"}],
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> unknownTypeFailures = new ArrayList<>();
        validateRecipeObject(unknownRecipeType, items, tags, "unknown_type.json", unknownTypeFailures);
        assertTrue(unknownTypeFailures.stream().anyMatch(msg -> msg.contains("Unsupported or unknown recipe type")
                        && msg.contains("minecraft:crafting_shapd")),
                "Expected unknown recipe type error, got: " + unknownTypeFailures);
    }

    @Test
    void testNegativeIngredientValidatorRejectsArrayTagsAndVersionMismatches() {
        Set<String> items = Set.of("copper_button");
        Set<String> tags = Set.of("infinitybuttons:stone_buttons");

        JsonElement arrayWithHashTag = JsonParser.parseString("[\"#infinitybuttons:stone_buttons\"]");
        List<String> hashTagFailures = new ArrayList<>();
        validateIngredientNode(arrayWithHashTag, items, tags, "array_hash_tag.json", hashTagFailures);
        assertTrue(hashTagFailures.stream().anyMatch(msg -> msg.contains("#tag")),
                "Expected #tag in ingredient array error, got: " + hashTagFailures);

        JsonElement arrayWithTagObject = JsonParser.parseString("[{\"tag\": \"infinitybuttons:stone_buttons\"}]");
        List<String> tagObjectFailures = new ArrayList<>();
        validateIngredientNode(arrayWithTagObject, items, tags, "array_tag_obj.json", tagObjectFailures);
        assertTrue(tagObjectFailures.stream().anyMatch(msg -> msg.contains("tag object")),
                "Expected tag object in ingredient array error, got: " + tagObjectFailures);

        JsonObject legacyRecipe = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shapeless",
                  "ingredients": [{"item": "minecraft:stone"}],
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> modernFailures = new ArrayList<>();
        validateProcessedRecipeObject(legacyRecipe, true, items, tags, "legacy_on_1214.json", modernFailures);
        assertTrue(modernFailures.stream().anyMatch(msg -> msg.contains("legacy ingredient object")),
                "Expected legacy ingredient object error on 1.21.4+, got: " + modernFailures);

        JsonObject modernRecipe = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shapeless",
                  "ingredients": ["minecraft:stone"],
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> legacyFormatFailures = new ArrayList<>();
        validateProcessedRecipeObject(modernRecipe, false, items, tags, "modern_on_1211.json", legacyFormatFailures);
        assertTrue(legacyFormatFailures.stream().anyMatch(msg -> msg.contains("1.21.1 ingredient must be")),
                "Expected 1.21.1 format error for bare string ingredient, got: " + legacyFormatFailures);
    }

    @Test
    void testNegativeRecipeCategoryValidatorDetectsMissingAndInvalidCategory() {
        Set<String> items = Set.of("copper_button");
        Set<String> tags = Set.of();

        JsonObject missingCategory = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shapeless",
                  "ingredients": [{"item": "minecraft:stone"}],
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> missingFailures = new ArrayList<>();
        validateRecipeObject(missingCategory, items, tags, "missing_category.json", missingFailures);
        assertTrue(missingFailures.stream().anyMatch(msg -> msg.contains("missing string 'category'")),
                "Expected missing category error, got: " + missingFailures);

        JsonObject invalidCategory = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shaped",
                  "category": "invalid_tab",
                  "pattern": ["#"],
                  "key": {"#": {"item": "minecraft:stone"}},
                  "result": {"id": "infinitybuttons:copper_button", "count": 1}
                }
                """).getAsJsonObject();
        List<String> invalidFailures = new ArrayList<>();
        validateRecipeObject(invalidCategory, items, tags, "invalid_category.json", invalidFailures);
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("invalid crafting category 'invalid_tab'")),
                "Expected invalid category error, got: " + invalidFailures);
    }

    @Test
    void testNegativeBlockLootTableValidatorDetectsMissingSelfDrop() {
        Set<String> items = Set.of("copper_button", "iron_button");
        JsonObject wrongDrop = JsonParser.parseString("""
                {
                  "type": "minecraft:block",
                  "pools": [
                    {
                      "rolls": 1,
                      "entries": [
                        {"type": "minecraft:item", "name": "infinitybuttons:iron_button"}
                      ],
                      "conditions": [
                        {"condition": "minecraft:survives_explosion"}
                      ]
                    }
                  ]
                }
                """).getAsJsonObject();
        List<String> failures = new ArrayList<>();
        validateBlockLootTableObject("copper_button", "copper_button.json", wrongDrop, items, failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("does not drop self 'infinitybuttons:copper_button'")),
                "Expected missing self-drop error, got: " + failures);
    }

    @Test
    void testNegativeBlockLootTableValidatorDetectsInvalidTypeRollsAndSurvivesExplosion() {
        Set<String> items = Set.of("copper_button");
        JsonObject invalidLoot = JsonParser.parseString("""
                {
                  "type": "minecraft:chest",
                  "pools": [
                    {
                      "rolls": 2,
                      "entries": [
                        {"type": "minecraft:item", "name": "infinitybuttons:copper_button"}
                      ]
                    }
                  ]
                }
                """).getAsJsonObject();
        List<String> failures = new ArrayList<>();
        validateBlockLootTableObject("copper_button", "copper_button.json", invalidLoot, items, failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("must declare type 'minecraft:block'")),
                "Expected invalid loot table type error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("must declare rolls == 1")),
                "Expected invalid rolls error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("minecraft:survives_explosion")),
                "Expected missing survives_explosion error, got: " + failures);
    }

    @Test
    void testNegativeAdvancementRequirementsValidatorDetectsOrphanAndUnknownCriteria() {
        JsonObject badAdvancement = JsonParser.parseString("""
                {
                  "criteria": {
                    "used": {"trigger": "minecraft:inventory_changed"},
                    "orphan": {"trigger": "minecraft:inventory_changed"}
                  },
                  "requirements": [
                    ["used", "missing_criterion"]
                  ]
                }
                """).getAsJsonObject();
        List<String> failures = new ArrayList<>();
        validateAdvancementRequirementsAndCriteria(badAdvancement, "bad_adv.json", failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("unknown criterion 'missing_criterion'")),
                "Expected unknown criterion error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("orphan criterion 'orphan'")),
                "Expected orphan criterion error, got: " + failures);
    }

    @Test
    void testTagReferencesPointToDefinedResources() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredBlocks = registeredBlockPaths();
        Set<String> registeredItems = registeredItemPaths();
        Set<String> definedBlockTags = collectTagIds(dataDirs, "block");
        Set<String> definedItemTags = collectTagIds(dataDirs, "item");

        Set<String> blockTagNamespaces = discoverTagNamespaces(dataDirs, "block");
        Set<String> itemTagNamespaces = discoverTagNamespaces(dataDirs, "item");
        assertTrue(blockTagNamespaces.contains("friendsandfoes"),
                "Expected dynamic tag namespace discovery to include friendsandfoes block tags");
        assertTrue(itemTagNamespaces.contains("friendsandfoes"),
                "Expected dynamic tag namespace discovery to include friendsandfoes item tags");

        List<String> failures = new ArrayList<>();
        for (String namespace : blockTagNamespaces) {
            validateTagDirectory(
                    repoRoot,
                    dataDirs,
                    namespace + "/tags/block",
                    registeredBlocks,
                    definedBlockTags,
                    "block",
                    failures
            );
        }
        for (String namespace : itemTagNamespaces) {
            validateTagDirectory(
                    repoRoot,
                    dataDirs,
                    namespace + "/tags/item",
                    registeredItems,
                    definedItemTags,
                    "item",
                    failures
            );
        }

        assertTrue(failures.isEmpty(), () -> "Tag reference validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testConventionButtonsTagsCoverAllRegisteredBlocksAndItemsWithParityAndCompatOptional() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredBlocks = registeredBlockPaths();
        Set<String> registeredItems = registeredItemPaths();
        Set<String> compatBlocks = registeredCompatBlockPaths();
        Set<String> compatItems = registeredCompatItemPaths();

        Map<String, JsonObject> blockTags = loadAllTagObjects(dataDirs, "block");
        Map<String, JsonObject> itemTags = loadAllTagObjects(dataDirs, "item");

        Set<String> expandedBlockButtons = expandTagModResources("c:buttons", blockTags, new LinkedHashSet<>());
        Set<String> expandedItemButtons = expandTagModResources("c:buttons", itemTags, new LinkedHashSet<>());

        Set<String> wallTorchBlocksWithoutItem = new TreeSet<>(registeredBlocks);
        wallTorchBlocksWithoutItem.removeAll(registeredItems);
        assertFalse(wallTorchBlocksWithoutItem.isEmpty(),
                "Expected wall-torch block variants without independent items");

        List<String> failures = new ArrayList<>();
        validateConventionButtonsCoverageAndParity(
                registeredBlocks,
                registeredItems,
                wallTorchBlocksWithoutItem,
                expandedBlockButtons,
                expandedItemButtons,
                failures
        );

        for (Map.Entry<String, JsonObject> entry : blockTags.entrySet()) {
            validateCompatTagEntriesAreOptional("block tag " + entry.getKey(), entry.getValue(), compatBlocks, failures);
        }
        for (Map.Entry<String, JsonObject> entry : itemTags.entrySet()) {
            validateCompatTagEntriesAreOptional("item tag " + entry.getKey(), entry.getValue(), compatItems, failures);
        }

        assertTrue(failures.isEmpty(),
                () -> "Convention #c:buttons coverage, parity, and compat optionality failures:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testMineableTagsCoverRequiresCorrectToolAndNonInstantCompatBlocks() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Map<String, JsonObject> blockTags = loadAllTagObjects(dataDirs, "block");

        List<String> failures = new ArrayList<>();
        for (String mineableTag : MINEABLE_BLOCK_TAGS) {
            JsonObject tagJson = blockTags.get(mineableTag);
            assertNotNull(tagJson, "Expected mineable block tag file to exist: " + mineableTag);
            if (!tagJson.has("replace")
                    || !tagJson.get("replace").isJsonPrimitive()
                    || tagJson.get("replace").getAsBoolean()) {
                failures.add("Mineable block tag '" + mineableTag + "' must explicitly set \"replace\": false");
            }
        }

        Set<String> mineableBlocks = expandAllMineableModBlocks(blockTags);
        Set<String> instantBreakTorchBlocks = expandTagModResources(
                "infinitybuttons:torch_buttons",
                blockTags,
                new LinkedHashSet<>()
        );
        assertFalse(instantBreakTorchBlocks.isEmpty(), "Expected torch button blocks in #infinitybuttons:torch_buttons");

        Map<String, Block> constructedBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(constructedBlocks.isEmpty(), "Expected constructed registered blocks");

        long requiresCorrectToolCount = constructedBlocks.values().stream()
                .filter(block -> block.defaultBlockState().requiresCorrectToolForDrops())
                .count();
        assertTrue(requiresCorrectToolCount > 0, "Expected blocks with requiresCorrectToolForDrops()");

        Set<String> compatBlocks = registeredCompatBlockPaths();
        validateMineableTagCoverage(
                constructedBlocks,
                compatBlocks,
                instantBreakTorchBlocks,
                mineableBlocks,
                failures
        );

        assertTrue(failures.isEmpty(),
                () -> "Minecraft mineable tag coverage failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testMineableAxeIncludesDoorbellsAndWallPostOverrideCoversStandingTorches() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Map<String, JsonObject> blockTags = loadAllTagObjects(dataDirs, "block");
        Set<String> compatBlocks = registeredCompatBlockPaths();

        Set<String> axeMineableBlocks = expandTagModResources("minecraft:mineable/axe", blockTags, new LinkedHashSet<>());
        assertTrue(axeMineableBlocks.contains("doorbell"),
                "Expected minecraft:mineable/axe to include infinitybuttons:doorbell");
        assertTrue(axeMineableBlocks.contains("doorbell_button"),
                "Expected minecraft:mineable/axe to include infinitybuttons:doorbell_button");

        JsonObject wallPostOverrideTag = blockTags.get("minecraft:wall_post_override");
        assertNotNull(wallPostOverrideTag, "Expected minecraft:wall_post_override block tag file to exist");
        assertTrue(wallPostOverrideTag.has("replace")
                        && wallPostOverrideTag.get("replace").isJsonPrimitive()
                        && !wallPostOverrideTag.get("replace").getAsBoolean(),
                "minecraft:wall_post_override must explicitly set \"replace\": false");

        Set<String> wallPostOverrideBlocks = expandTagModResources(
                "minecraft:wall_post_override",
                blockTags,
                new LinkedHashSet<>()
        );
        Map<String, Block> constructedBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        Set<String> standingTorchBlocks = new TreeSet<>();
        Set<String> wallTorchBlocks = new TreeSet<>();
        for (Map.Entry<String, Block> entry : constructedBlocks.entrySet()) {
            Block block = entry.getValue();
            if (block instanceof WallTorchButton || block instanceof RedstoneWallTorchButton) {
                wallTorchBlocks.add(entry.getKey());
            } else if (block instanceof TorchButton || block instanceof RedstoneTorchButton) {
                standingTorchBlocks.add(entry.getKey());
            }
        }
        assertFalse(standingTorchBlocks.isEmpty(), "Expected registered standing torch button blocks");

        List<String> failures = new ArrayList<>();
        for (String standingTorch : standingTorchBlocks) {
            if (!wallPostOverrideBlocks.contains(standingTorch)) {
                failures.add("Standing torch block missing from minecraft:wall_post_override: "
                        + MOD_NAMESPACE + standingTorch);
            }
        }
        for (String wallTorch : wallTorchBlocks) {
            if (wallPostOverrideBlocks.contains(wallTorch)) {
                failures.add("Wall torch block must not be in minecraft:wall_post_override: "
                        + MOD_NAMESPACE + wallTorch);
            }
        }
        validateCompatTagEntriesAreOptional(
                "block tag minecraft:wall_post_override",
                wallPostOverrideTag,
                compatBlocks,
                failures
        );

        assertTrue(failures.isEmpty(),
                () -> "minecraft:wall_post_override validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testWoodenSecretButtonsTagParityOptionalityAndAxeCoverage() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Map<String, JsonObject> blockTags = loadAllTagObjects(dataDirs, "block");
        Map<String, JsonObject> itemTags = loadAllTagObjects(dataDirs, "item");
        Set<String> compatBlocks = registeredCompatBlockPaths();
        Set<String> compatItems = registeredCompatItemPaths();

        JsonObject blockWoodenTag = blockTags.get("infinitybuttons:wooden_secret_buttons");
        JsonObject itemWoodenTag = itemTags.get("infinitybuttons:wooden_secret_buttons");
        assertNotNull(blockWoodenTag, "Expected block tag infinitybuttons:wooden_secret_buttons");
        assertNotNull(itemWoodenTag, "Expected item tag infinitybuttons:wooden_secret_buttons");
        assertEquals(blockWoodenTag, itemWoodenTag,
                "Block and item tags for infinitybuttons:wooden_secret_buttons must match exactly");

        List<String> failures = new ArrayList<>();
        validateCompatTagEntriesAreOptional(
                "block tag infinitybuttons:wooden_secret_buttons",
                blockWoodenTag,
                compatBlocks,
                failures
        );
        validateCompatTagEntriesAreOptional(
                "item tag infinitybuttons:wooden_secret_buttons",
                itemWoodenTag,
                compatItems,
                failures
        );

        Set<String> secretButtons = expandTagModResources(
                "infinitybuttons:secret_buttons",
                blockTags,
                new LinkedHashSet<>()
        );
        Set<String> axeMineable = expandTagModResources(
                "minecraft:mineable/axe",
                blockTags,
                new LinkedHashSet<>()
        );
        Set<String> woodenSecretButtons = expandTagModResources(
                "infinitybuttons:wooden_secret_buttons",
                blockTags,
                new LinkedHashSet<>()
        );

        Set<String> nonWoodenAxeSecretButtons = new TreeSet<>(secretButtons);
        nonWoodenAxeSecretButtons.retainAll(axeMineable);
        nonWoodenAxeSecretButtons.removeAll(woodenSecretButtons);

        Set<String> unexpectedNonWooden = new TreeSet<>(nonWoodenAxeSecretButtons);
        unexpectedNonWooden.removeAll(NON_WOODEN_AXE_MINEABLE_SECRET_BUTTONS);
        for (String id : unexpectedNonWooden) {
            failures.add("Axe-mineable secret button missing from infinitybuttons:wooden_secret_buttons: "
                    + MOD_NAMESPACE + id);
        }

        Set<String> staleExemptions = new TreeSet<>(NON_WOODEN_AXE_MINEABLE_SECRET_BUTTONS);
        staleExemptions.removeAll(nonWoodenAxeSecretButtons);
        for (String id : staleExemptions) {
            failures.add("Stale non-wooden axe-mineable secret button exemption: " + MOD_NAMESPACE + id);
        }

        assertTrue(failures.isEmpty(),
                () -> "infinitybuttons:wooden_secret_buttons validation failures:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testSecretButtonsTagMatchesDisguiseHelperSecretButtonCategory() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Map<String, JsonObject> blockTags = loadAllTagObjects(dataDirs, "block");
        Map<String, JsonObject> itemTags = loadAllTagObjects(dataDirs, "item");

        Set<String> secretButtonBlockTag = expandTagModResources(
                "infinitybuttons:secret_buttons",
                blockTags,
                new LinkedHashSet<>()
        );
        Set<String> secretButtonItemTag = expandTagModResources(
                "infinitybuttons:secret_buttons",
                itemTags,
                new LinkedHashSet<>()
        );

        Map<String, Block> constructedBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(constructedBlocks.isEmpty(), "Expected constructed registered blocks");

        List<String> failures = new ArrayList<>();
        int secretCategoryBlocks = 0;
        for (Map.Entry<String, Block> entry : constructedBlocks.entrySet()) {
            String blockId = entry.getKey();
            boolean isSecretCategory = DisguiseHelper.getCategory(entry.getValue()) == DisguiseHelper.Category.SECRET_BUTTON;
            if (isSecretCategory) {
                secretCategoryBlocks++;
                if (!secretButtonBlockTag.contains(blockId)) {
                    failures.add("DisguiseHelper.Category.SECRET_BUTTON block missing from #infinitybuttons:secret_buttons block tag: "
                            + MOD_NAMESPACE + blockId);
                }
                if (!secretButtonItemTag.contains(blockId)) {
                    failures.add("DisguiseHelper.Category.SECRET_BUTTON block missing from #infinitybuttons:secret_buttons item tag: "
                            + MOD_NAMESPACE + blockId);
                }
            } else {
                if (secretButtonBlockTag.contains(blockId)) {
                    failures.add("Non-SECRET_BUTTON block unexpectedly included in #infinitybuttons:secret_buttons block tag: "
                            + MOD_NAMESPACE + blockId);
                }
                if (secretButtonItemTag.contains(blockId)) {
                    failures.add("Non-SECRET_BUTTON block unexpectedly included in #infinitybuttons:secret_buttons item tag: "
                            + MOD_NAMESPACE + blockId);
                }
            }
        }

        assertTrue(secretCategoryBlocks > 0, "Expected blocks with DisguiseHelper.Category.SECRET_BUTTON");
        assertTrue(failures.isEmpty(),
                () -> "infinitybuttons:secret_buttons category coverage failures:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testMinecraftButtonsTagCoversAllStandardAndLargeWoodenAndStoneButtons() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Map<String, JsonObject> blockTags = loadAllTagObjects(dataDirs, "block");
        Map<String, JsonObject> itemTags = loadAllTagObjects(dataDirs, "item");

        Set<String> minecraftBlockButtons = expandTagModResources(
                "minecraft:buttons",
                blockTags,
                new LinkedHashSet<>()
        );
        Set<String> minecraftItemButtons = expandTagModResources(
                "minecraft:buttons",
                itemTags,
                new LinkedHashSet<>()
        );

        Map<String, Block> constructedBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(constructedBlocks.isEmpty(), "Expected constructed registered blocks");

        List<String> failures = new ArrayList<>();
        int woodenOrStoneButtonCount = 0;
        for (Map.Entry<String, Block> entry : constructedBlocks.entrySet()) {
            String blockId = entry.getKey();
            Block block = entry.getValue();
            if (block instanceof WoodenButton || block instanceof StoneButton) {
                woodenOrStoneButtonCount++;
                if (!minecraftBlockButtons.contains(blockId)) {
                    failures.add("Wooden/Stone button block missing from #minecraft:buttons block tag: "
                            + MOD_NAMESPACE + blockId);
                }
                if (!minecraftItemButtons.contains(blockId)) {
                    failures.add("Wooden/Stone button item missing from #minecraft:buttons item tag: "
                            + MOD_NAMESPACE + blockId);
                }
            }
        }

        assertTrue(woodenOrStoneButtonCount > 0, "Expected WoodenButton or StoneButton blocks");
        assertTrue(failures.isEmpty(),
                () -> "minecraft:buttons wooden/stone button coverage failures:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testNegativeFixturesForMineableTagCoverage() {
        Block requiresToolBlock = TestBlockFactory.constructTestBlock(
                () -> new Block(TestBlockFactory.testBlockProperties("fixture_requires_tool").requiresCorrectToolForDrops())
        );
        Block regularCompatBlock = TestBlockFactory.constructTestBlock(
                () -> new Block(TestBlockFactory.testBlockProperties("fixture_compat_block").strength(1.0f))
        );
        Block torchCompatBlock = TestBlockFactory.constructTestBlock(
                () -> new Block(TestBlockFactory.testBlockProperties("fixture_torch_button").instabreak())
        );

        Map<String, Block> constructedBlocks = new LinkedHashMap<>();
        constructedBlocks.put("fixture_requires_tool", requiresToolBlock);
        constructedBlocks.put("fixture_compat_block", regularCompatBlock);
        constructedBlocks.put("fixture_torch_button", torchCompatBlock);

        List<String> failures = new ArrayList<>();
        validateMineableTagCoverage(
                constructedBlocks,
                Set.of("fixture_requires_tool", "fixture_compat_block", "fixture_torch_button"),
                Set.of("fixture_torch_button"),
                Set.of("fixture_torch_button"),
                failures
        );

        assertTrue(failures.stream().anyMatch(msg -> msg.contains("fixture_requires_tool")
                        && msg.contains("requiresCorrectToolForDrops")),
                "Expected missing requiresCorrectToolForDrops block to fail, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("fixture_compat_block")
                        && msg.contains("Non-instant-break compat block")),
                "Expected missing non-instant-break compat block to fail, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("fixture_torch_button")
                        && msg.contains("Instant-break torch compat block")),
                "Expected instant-break torch compat block in mineable tags to fail, got: " + failures);
    }

    @Test
    void testConditionalDatapacksHaveConsistentDualLoaderConditions() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> compatResources = new TreeSet<>(registeredCompatBlockPaths());
        compatResources.addAll(registeredCompatItemPaths());

        List<Path> datapackFiles = new ArrayList<>();
        datapackFiles.addAll(collectJsonFiles(dataDirs, "infinitybuttons/recipe"));
        datapackFiles.addAll(collectJsonFiles(dataDirs, "infinitybuttons/advancement"));
        datapackFiles.addAll(collectJsonFiles(dataDirs, "infinitybuttons/loot_table"));

        int conditionalFilesChecked = 0;
        List<String> failures = new ArrayList<>();
        for (Path file : datapackFiles) {
            String rel = relativePath(repoRoot, file);
            JsonObject root = parseJsonObject(file);
            boolean requiresConditions = requiresDualLoaderConditions(rel, root, compatResources);
            boolean declaresConditions = root.has("neoforge:conditions") || root.has("fabric:load_conditions");
            if (!requiresConditions && !declaresConditions) {
                continue;
            }
            conditionalFilesChecked++;
            validateDualLoaderConditionConsistency(rel, root, failures);
        }

        assertTrue(conditionalFilesChecked > 0, "Expected conditional datapack files to be validated");
        assertTrue(failures.isEmpty(),
                () -> "Dual-loader datapack condition consistency failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testCraftableItemsHaveRecipesAndRecipesAlignWithRecipeAdvancements() throws IOException {
        Path repoRoot = findRepositoryRoot();
        List<Path> dataDirs = dataDirectories(repoRoot);
        Set<String> registeredItems = registeredItemPaths();

        Map<String, JsonObject> modRecipes = new TreeMap<>();
        for (Path file : collectJsonFiles(dataDirs, "infinitybuttons/recipe")) {
            Path recipeRoot = findSubdirectoryRoot(dataDirs, file, "infinitybuttons/recipe");
            String rel = recipeRoot.relativize(file).toString().replace('\\', '/');
            modRecipes.put(MOD_NAMESPACE + stripJsonExtension(rel), parseJsonObject(file));
        }
        assertFalse(modRecipes.isEmpty(), "Expected mod recipe JSON files");

        Map<String, JsonObject> recipeAdvancements = new TreeMap<>();
        for (Path file : collectJsonFiles(dataDirs, "infinitybuttons/advancement/recipe")) {
            Path advRoot = findSubdirectoryRoot(dataDirs, file, "infinitybuttons/advancement/recipe");
            String rel = advRoot.relativize(file).toString().replace('\\', '/');
            recipeAdvancements.put(stripJsonExtension(rel), parseJsonObject(file));
        }
        assertFalse(recipeAdvancements.isEmpty(), "Expected recipe advancement JSON files");

        List<String> failures = new ArrayList<>();
        validateRecipeCoverageAndAdvancementAlignment(
                registeredItems,
                NON_CRAFTABLE_ITEMS,
                modRecipes,
                recipeAdvancements,
                failures
        );

        assertTrue(failures.isEmpty(),
                () -> "Recipe coverage and recipe advancement alignment failures:\n - "
                        + String.join("\n - ", failures));
    }

    @Test
    void testFixturesRejectInvalidConventionTagAndInconsistentLoaderConditions() {
        JsonObject badTag = JsonParser.parseString("""
                {
                  "replace": false,
                  "values": [
                    { "id": "#c:nonexistent_buttons", "required": false }
                  ]
                }
                """).getAsJsonObject();
        List<String> tagFailures = new ArrayList<>();
        validateTagJsonObject(
                "data/c/tags/block/fixture.json",
                badTag,
                Set.of("oak_large_button"),
                Set.of("c:buttons", "c:wooden_buttons"),
                "block",
                tagFailures
        );
        assertFalse(tagFailures.isEmpty(), "Expected invalid #c: tag reference to fail validation");
        assertTrue(tagFailures.get(0).contains("#c:nonexistent_buttons"),
                "Expected failure message to report invalid tag reference, got: " + tagFailures);

        JsonObject missingFabricCondition = JsonParser.parseString("""
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "create" }
                  ]
                }
                """).getAsJsonObject();
        List<String> conditionFailures = new ArrayList<>();
        validateDualLoaderConditionConsistency(
                "data/infinitybuttons/recipe/fixture.json",
                missingFabricCondition,
                conditionFailures
        );
        assertFalse(conditionFailures.isEmpty(), "Expected missing fabric:load_conditions to fail validation");
        assertTrue(conditionFailures.stream().anyMatch(msg -> msg.contains("fabric:load_conditions")),
                "Expected failure message to mention fabric:load_conditions, got: " + conditionFailures);

        JsonObject mismatchedMods = JsonParser.parseString("""
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "create" }
                  ],
                  "fabric:load_conditions": [
                    { "condition": "fabric:all_mods_loaded", "values": ["biomesoplenty"] }
                  ]
                }
                """).getAsJsonObject();
        List<String> mismatchFailures = new ArrayList<>();
        validateDualLoaderConditionConsistency(
                "data/infinitybuttons/recipe/fixture_mismatch.json",
                mismatchedMods,
                mismatchFailures
        );
        assertFalse(mismatchFailures.isEmpty(), "Expected mismatched dual-loader mod IDs to fail validation");

        JsonObject uncoveredExternalNamespace = JsonParser.parseString("""
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "create" }
                  ],
                  "fabric:load_conditions": [
                    { "condition": "fabric:all_mods_loaded", "values": ["create"] }
                  ],
                  "ingredients": [
                    { "item": "biomesoplenty:rose_quartz_block" }
                  ]
                }
                """).getAsJsonObject();
        List<String> uncoveredFailures = new ArrayList<>();
        validateDualLoaderConditionConsistency(
                "data/infinitybuttons/recipe/fixture_uncovered_ns.json",
                uncoveredExternalNamespace,
                uncoveredFailures
        );
        assertTrue(uncoveredFailures.stream().anyMatch(msg -> msg.contains("biomesoplenty")),
                "Expected uncovered external namespace 'biomesoplenty' to fail validation, got: " + uncoveredFailures);

        JsonObject aliasedExternalNamespace = JsonParser.parseString("""
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "example_mod_id" }
                  ],
                  "fabric:load_conditions": [
                    { "condition": "fabric:all_mods_loaded", "values": ["example_mod_id"] }
                  ],
                  "ingredients": [
                    { "item": "example_ns:custom_block" }
                  ]
                }
                """).getAsJsonObject();
        List<String> aliasValidFailures = new ArrayList<>();
        validateDualLoaderConditionConsistency(
                "data/infinitybuttons/recipe/fixture_alias_valid.json",
                aliasedExternalNamespace,
                Map.of("example_ns", "example_mod_id"),
                aliasValidFailures
        );
        assertTrue(aliasValidFailures.isEmpty(),
                () -> "Expected aliased external namespace to pass validation, got: " + aliasValidFailures);
    }

    @Test
    void testNegativeFixturesForCoverageOptionalityCompatConditionsAndRecipeAlignment() {
        // 1. #c:buttons missing registered block, missing item, and parity mismatch
        List<String> coverageFailures = new ArrayList<>();
        validateConventionButtonsCoverageAndParity(
                Set.of("oak_large_button", "crank_button", "wall_torch_button"),
                Set.of("oak_large_button", "crank_button"),
                Set.of("wall_torch_button"),
                Set.of("oak_large_button", "wall_torch_button"),
                Set.of("oak_large_button", "extra_item_button"),
                coverageFailures
        );
        assertTrue(coverageFailures.stream().anyMatch(msg -> msg.contains("crank_button") && msg.contains("block tag")),
                "Expected missing block in #c:buttons to fail, got: " + coverageFailures);
        assertTrue(coverageFailures.stream().anyMatch(msg -> msg.contains("crank_button") && msg.contains("item tag")),
                "Expected missing item in #c:buttons to fail, got: " + coverageFailures);
        assertTrue(coverageFailures.stream().anyMatch(msg -> msg.contains("extra_item_button")),
                "Expected block/item parity mismatch to fail, got: " + coverageFailures);

        // 2. Compat tag entry missing required: false (both bare string and required: true)
        JsonObject nonOptionalCompatTag = JsonParser.parseString("""
                {
                  "replace": false,
                  "values": [
                    "infinitybuttons:crank_button",
                    { "id": "infinitybuttons:faucet_button", "required": true }
                  ]
                }
                """).getAsJsonObject();
        List<String> optionalFailures = new ArrayList<>();
        validateCompatTagEntriesAreOptional(
                "block tag c:buttons",
                nonOptionalCompatTag,
                Set.of("crank_button", "faucet_button"),
                optionalFailures
        );
        assertEquals(2, optionalFailures.size(),
                "Expected both bare-string and required:true compat tag entries to fail, got: " + optionalFailures);

        // 3. Compat datapack files completely omitting both loader condition arrays
        JsonObject unconditionalCompatRecipe = JsonParser.parseString("""
                {
                  "type": "minecraft:crafting_shapeless",
                  "ingredients": [{ "item": "supplementaries:crank" }],
                  "result": { "id": "infinitybuttons:crank_button", "count": 1 }
                }
                """).getAsJsonObject();
        assertTrue(requiresDualLoaderConditions(
                        "src/main/resources/data/infinitybuttons/recipe/crank_button.json",
                        unconditionalCompatRecipe,
                        Set.of("crank_button")),
                "Expected compat recipe without condition arrays to require dual-loader conditions");
        List<String> missingBothConds = new ArrayList<>();
        validateDualLoaderConditionConsistency(
                "src/main/resources/data/infinitybuttons/recipe/crank_button.json",
                unconditionalCompatRecipe,
                missingBothConds
        );
        assertTrue(missingBothConds.stream().anyMatch(msg -> msg.contains("neoforge:conditions"))
                        && missingBothConds.stream().anyMatch(msg -> msg.contains("fabric:load_conditions")),
                "Expected missing both condition arrays to fail validation, got: " + missingBothConds);

        JsonObject unconditionalExternalLoot = JsonParser.parseString("""
                {
                  "pools": [
                    {
                      "entries": [
                        { "type": "minecraft:item", "name": "supplementaries:crank" }
                      ]
                    }
                  ]
                }
                """).getAsJsonObject();
        assertTrue(requiresDualLoaderConditions(
                        "src/main/resources/data/infinitybuttons/loot_table/blocks/other.json",
                        unconditionalExternalLoot,
                        Set.of()),
                "Expected datapack file referencing external mod namespace to require dual-loader conditions");

        // 4. Missing recipe for craftable item, missing recipe advancement, and recipe/advancement condition mismatch
        JsonObject compatRecipe = JsonParser.parseString("""
                {
                  "neoforge:conditions": [{ "type": "neoforge:mod_loaded", "modid": "create" }],
                  "fabric:load_conditions": [{ "condition": "fabric:all_mods_loaded", "values": ["create"] }],
                  "result": { "id": "infinitybuttons:andesite_button", "count": 1 }
                }
                """).getAsJsonObject();
        JsonObject unadvRecipe = JsonParser.parseString("""
                {
                  "result": { "id": "infinitybuttons:oak_large_button", "count": 1 }
                }
                """).getAsJsonObject();
        JsonObject mismatchedAdv = JsonParser.parseString("""
                {
                  "neoforge:conditions": [{ "type": "neoforge:mod_loaded", "modid": "supplementaries" }],
                  "fabric:load_conditions": [{ "condition": "fabric:all_mods_loaded", "values": ["supplementaries"] }],
                  "rewards": { "recipes": ["infinitybuttons:andesite_button"] }
                }
                """).getAsJsonObject();
        List<String> alignmentFailures = new ArrayList<>();
        validateRecipeCoverageAndAdvancementAlignment(
                Set.of("andesite_button", "oak_large_button", "missing_recipe_button"),
                Set.of(),
                Map.of(
                        "infinitybuttons:andesite_button", compatRecipe,
                        "infinitybuttons:oak_large_button", unadvRecipe
                ),
                Map.of("redstone/andesite_button", mismatchedAdv),
                alignmentFailures
        );
        assertTrue(alignmentFailures.stream().anyMatch(msg -> msg.contains("missing_recipe_button")),
                "Expected craftable item without recipe to fail, got: " + alignmentFailures);
        assertTrue(alignmentFailures.stream().anyMatch(msg -> msg.contains("infinitybuttons:oak_large_button")),
                "Expected mod recipe without recipe advancement to fail, got: " + alignmentFailures);
        assertTrue(alignmentFailures.stream().anyMatch(msg -> msg.contains("infinitybuttons:andesite_button")
                        && msg.contains("condition")),
                "Expected recipe/advancement dual-loader condition mismatch to fail, got: " + alignmentFailures);
    }

    private static void validateDualLoaderConditionConsistency(String rel, JsonObject root, List<String> failures) {
        validateDualLoaderConditionConsistency(rel, root, EXTERNAL_NAMESPACE_TO_MOD_ID, failures);
    }

    private static void validateDualLoaderConditionConsistency(
            String rel,
            JsonObject root,
            Map<String, String> namespaceToModIdAliases,
            List<String> failures
    ) {
        Set<String> neoForgeMods = extractNeoForgeModConditions(root);
        if (!root.has("neoforge:conditions") || !root.get("neoforge:conditions").isJsonArray()) {
            failures.add("Missing neoforge:conditions array in " + rel);
        } else if (neoForgeMods.isEmpty()) {
            failures.add("No neoforge:mod_loaded entries found in neoforge:conditions of " + rel);
        }

        Set<String> fabricMods = extractFabricModConditions(root);
        if (!root.has("fabric:load_conditions") || !root.get("fabric:load_conditions").isJsonArray()) {
            failures.add("Missing fabric:load_conditions array in " + rel);
        } else if (fabricMods.isEmpty()) {
            failures.add("No fabric:all_mods_loaded entries found in fabric:load_conditions of " + rel);
        }

        if (!neoForgeMods.isEmpty() && !fabricMods.isEmpty() && !neoForgeMods.equals(fabricMods)) {
            failures.add("Mismatched dual-loader mod conditions in " + rel
                    + ": neoforge=" + neoForgeMods + ", fabric=" + fabricMods);
        }

        Set<String> referencedExternalNamespaces = new TreeSet<>();
        extractReferencedExternalNamespaces(root, referencedExternalNamespaces);
        for (String namespace : referencedExternalNamespaces) {
            String requiredModId = namespaceToModIdAliases.getOrDefault(namespace, namespace);
            if (!neoForgeMods.contains(requiredModId)) {
                failures.add("External namespace '" + namespace + "' (modid '" + requiredModId
                        + "') is not covered by neoforge:conditions " + neoForgeMods + " in " + rel);
            }
            if (!fabricMods.contains(requiredModId)) {
                failures.add("External namespace '" + namespace + "' (modid '" + requiredModId
                        + "') is not covered by fabric:load_conditions " + fabricMods + " in " + rel);
            }
        }
    }

    private static void extractReferencedExternalNamespaces(JsonElement node, Set<String> out) {
        if (node.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : node.getAsJsonObject().entrySet()) {
                String key = entry.getKey();
                if ("neoforge:conditions".equals(key) || "fabric:load_conditions".equals(key)) {
                    continue;
                }
                extractReferencedExternalNamespaces(entry.getValue(), out);
            }
            return;
        }
        if (node.isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray()) {
                extractReferencedExternalNamespaces(child, out);
            }
            return;
        }
        if (node.isJsonPrimitive() && node.getAsJsonPrimitive().isString()) {
            String raw = node.getAsString();
            String normalized = raw.startsWith("#") ? raw.substring(1) : raw;
            int colon = normalized.indexOf(':');
            if (colon > 0 && colon < normalized.length() - 1) {
                String namespace = normalized.substring(0, colon);
                if (!BUILTIN_DATAPACK_NAMESPACES.contains(namespace)) {
                    out.add(namespace);
                }
            }
        }
    }

    private static Set<String> extractNeoForgeModConditions(JsonObject root) {
        Set<String> neoForgeMods = new TreeSet<>();
        if (!root.has("neoforge:conditions") || !root.get("neoforge:conditions").isJsonArray()) {
            return neoForgeMods;
        }
        for (JsonElement element : root.getAsJsonArray("neoforge:conditions")) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject cond = element.getAsJsonObject();
            if (cond.has("type")
                    && cond.get("type").isJsonPrimitive()
                    && "neoforge:mod_loaded".equals(cond.get("type").getAsString())
                    && cond.has("modid")
                    && cond.get("modid").isJsonPrimitive()) {
                neoForgeMods.add(cond.get("modid").getAsString());
            }
        }
        return neoForgeMods;
    }

    private static Set<String> extractFabricModConditions(JsonObject root) {
        Set<String> fabricMods = new TreeSet<>();
        if (!root.has("fabric:load_conditions") || !root.get("fabric:load_conditions").isJsonArray()) {
            return fabricMods;
        }
        for (JsonElement element : root.getAsJsonArray("fabric:load_conditions")) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject cond = element.getAsJsonObject();
            if (cond.has("condition")
                    && cond.get("condition").isJsonPrimitive()
                    && "fabric:all_mods_loaded".equals(cond.get("condition").getAsString())
                    && cond.has("values")
                    && cond.get("values").isJsonArray()) {
                for (JsonElement value : cond.getAsJsonArray("values")) {
                    if (value.isJsonPrimitive()) {
                        fabricMods.add(value.getAsString());
                    }
                }
            }
        }
        return fabricMods;
    }

    private static boolean requiresDualLoaderConditions(String rel, JsonObject root, Set<String> compatResources) {
        String fileName = Path.of(rel).getFileName().toString();
        String stem = stripJsonExtension(fileName);
        if (compatResources.contains(stem)) {
            return true;
        }
        return containsCompatResourceOrExternalNamespace(root, compatResources);
    }

    private static boolean containsCompatResourceOrExternalNamespace(JsonElement node, Set<String> compatResources) {
        if (node.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : node.getAsJsonObject().entrySet()) {
                String key = entry.getKey();
                if ("neoforge:conditions".equals(key) || "fabric:load_conditions".equals(key)) {
                    continue;
                }
                if (containsCompatResourceOrExternalNamespace(entry.getValue(), compatResources)) {
                    return true;
                }
            }
            return false;
        }
        if (node.isJsonArray()) {
            for (JsonElement child : node.getAsJsonArray()) {
                if (containsCompatResourceOrExternalNamespace(child, compatResources)) {
                    return true;
                }
            }
            return false;
        }
        if (node.isJsonPrimitive() && node.getAsJsonPrimitive().isString()) {
            String raw = node.getAsString();
            String normalized = raw.startsWith("#") ? raw.substring(1) : raw;
            int colon = normalized.indexOf(':');
            if (colon > 0 && colon < normalized.length() - 1) {
                String namespace = normalized.substring(0, colon);
                String path = normalized.substring(colon + 1);
                if (!BUILTIN_DATAPACK_NAMESPACES.contains(namespace)) {
                    return true;
                }
                if (InfinityButtons.MOD_ID.equals(namespace) && compatResources.contains(path)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void validateConventionButtonsCoverageAndParity(
            Set<String> registeredBlocks,
            Set<String> registeredItems,
            Set<String> wallTorchBlocksWithoutItem,
            Set<String> expandedBlockButtons,
            Set<String> expandedItemButtons,
            List<String> failures
    ) {
        for (String blockId : registeredBlocks) {
            if (!expandedBlockButtons.contains(blockId)) {
                failures.add("Registered block missing from #c:buttons block tag: " + MOD_NAMESPACE + blockId);
            }
        }
        for (String itemId : registeredItems) {
            if (!expandedItemButtons.contains(itemId)) {
                failures.add("Registered item missing from #c:buttons item tag: " + MOD_NAMESPACE + itemId);
            }
        }

        Set<String> nonWallBlockButtons = new TreeSet<>(expandedBlockButtons);
        nonWallBlockButtons.removeAll(wallTorchBlocksWithoutItem);

        Set<String> blockOnly = new TreeSet<>(nonWallBlockButtons);
        blockOnly.removeAll(expandedItemButtons);
        for (String id : blockOnly) {
            failures.add("Parity mismatch: " + MOD_NAMESPACE + id
                    + " is in #c:buttons block tag but missing from #c:buttons item tag");
        }

        Set<String> itemOnly = new TreeSet<>(expandedItemButtons);
        itemOnly.removeAll(nonWallBlockButtons);
        for (String id : itemOnly) {
            failures.add("Parity mismatch: " + MOD_NAMESPACE + id
                    + " is in #c:buttons item tag but missing from #c:buttons block tag");
        }
    }

    private static void validateCompatTagEntriesAreOptional(
            String context,
            JsonObject root,
            Set<String> compatResources,
            List<String> failures
    ) {
        if (!root.has("values") || !root.get("values").isJsonArray()) {
            return;
        }
        for (JsonElement element : root.getAsJsonArray("values")) {
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                String value = element.getAsString();
                if (value.startsWith(MOD_NAMESPACE)) {
                    String path = value.substring(MOD_NAMESPACE.length());
                    if (compatResources.contains(path)) {
                        failures.add("Compat entry '" + value + "' in " + context
                                + " must be an object with \"required\": false");
                    }
                }
            } else if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                if (!obj.has("id") || !obj.get("id").isJsonPrimitive()) {
                    continue;
                }
                String value = obj.get("id").getAsString();
                if (value.startsWith(MOD_NAMESPACE)) {
                    String path = value.substring(MOD_NAMESPACE.length());
                    boolean isOptional = obj.has("required")
                            && obj.get("required").isJsonPrimitive()
                            && !obj.get("required").getAsBoolean();
                    if (compatResources.contains(path) && !isOptional) {
                        failures.add("Compat entry '" + value + "' in " + context
                                + " must explicitly declare \"required\": false");
                    }
                }
            }
        }
    }

    private static Map<String, JsonObject> loadAllTagObjects(List<Path> dataDirs, String kind) throws IOException {
        Map<String, JsonObject> tags = new LinkedHashMap<>();
        for (String namespace : discoverTagNamespaces(dataDirs, kind)) {
            String subDir = namespace + "/tags/" + kind;
            for (Path file : collectJsonFiles(dataDirs, subDir)) {
                Path tagRoot = findSubdirectoryRoot(dataDirs, file, subDir);
                String rel = tagRoot.relativize(file).toString().replace('\\', '/');
                tags.put(namespace + ":" + stripJsonExtension(rel), parseJsonObject(file));
            }
        }
        return tags;
    }

    private static Set<String> expandAllMineableModBlocks(Map<String, JsonObject> blockTags) {
        Set<String> covered = new TreeSet<>();
        for (String mineableTag : MINEABLE_BLOCK_TAGS) {
            covered.addAll(expandTagModResources(mineableTag, blockTags, new LinkedHashSet<>()));
        }
        return covered;
    }

    private static void validateMineableTagCoverage(
            Map<String, Block> constructedBlocks,
            Set<String> compatBlocks,
            Set<String> instantBreakTorchBlocks,
            Set<String> mineableBlocks,
            List<String> failures
    ) {
        for (Map.Entry<String, Block> entry : constructedBlocks.entrySet()) {
            String blockId = entry.getKey();
            Block block = entry.getValue();
            if (block.defaultBlockState().requiresCorrectToolForDrops() && !mineableBlocks.contains(blockId)) {
                failures.add("Block with requiresCorrectToolForDrops() is missing from minecraft:mineable/* tags: "
                        + MOD_NAMESPACE + blockId);
            }
        }

        for (String compatBlockId : compatBlocks) {
            if (instantBreakTorchBlocks.contains(compatBlockId)) {
                if (mineableBlocks.contains(compatBlockId)) {
                    failures.add("Instant-break torch compat block must not be in minecraft:mineable/* tags: "
                            + MOD_NAMESPACE + compatBlockId);
                }
            } else if (!mineableBlocks.contains(compatBlockId)) {
                failures.add("Non-instant-break compat block is missing from minecraft:mineable/* tags: "
                        + MOD_NAMESPACE + compatBlockId);
            }
        }
    }

    private static Set<String> expandAdvancementInventoryChangedModItems(
            JsonObject advancementRoot,
            Map<String, JsonObject> itemTags
    ) {
        Set<String> covered = new TreeSet<>();
        if (!advancementRoot.has("criteria") || !advancementRoot.get("criteria").isJsonObject()) {
            return covered;
        }
        JsonObject criteria = advancementRoot.getAsJsonObject("criteria");
        Set<String> candidateCriteria = new LinkedHashSet<>();
        if (advancementRoot.has("requirements") && advancementRoot.get("requirements").isJsonArray()) {
            JsonArray requirements = advancementRoot.getAsJsonArray("requirements");
            if (requirements.size() == 1 && requirements.get(0).isJsonArray()) {
                for (JsonElement element : requirements.get(0).getAsJsonArray()) {
                    if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                        candidateCriteria.add(element.getAsString());
                    }
                }
            }
        }
        if (candidateCriteria.isEmpty()) {
            candidateCriteria.addAll(criteria.keySet());
        }

        for (String criterionName : candidateCriteria) {
            JsonElement criterionElement = criteria.get(criterionName);
            if (criterionElement == null || !criterionElement.isJsonObject()) {
                continue;
            }
            JsonObject criterion = criterionElement.getAsJsonObject();
            if (!criterion.has("trigger")
                    || !criterion.get("trigger").isJsonPrimitive()
                    || !"minecraft:inventory_changed".equals(criterion.get("trigger").getAsString())) {
                continue;
            }
            if (!criterion.has("conditions") || !criterion.get("conditions").isJsonObject()) {
                continue;
            }
            JsonObject conditions = criterion.getAsJsonObject("conditions");
            if (!conditions.has("items") || !conditions.get("items").isJsonArray()) {
                continue;
            }
            for (JsonElement itemPredicate : conditions.getAsJsonArray("items")) {
                if (itemPredicate.isJsonObject() && itemPredicate.getAsJsonObject().has("items")) {
                    collectModItemsFromPredicateField(itemPredicate.getAsJsonObject().get("items"), itemTags, covered);
                }
            }
        }
        return covered;
    }

    private static void collectModItemsFromPredicateField(
            JsonElement field,
            Map<String, JsonObject> itemTags,
            Set<String> out
    ) {
        if (field.isJsonPrimitive() && field.getAsJsonPrimitive().isString()) {
            String value = field.getAsString();
            if (value.startsWith("#")) {
                out.addAll(expandTagModResources(value.substring(1), itemTags, new LinkedHashSet<>()));
            } else if (value.startsWith(MOD_NAMESPACE)) {
                out.add(value.substring(MOD_NAMESPACE.length()));
            }
        } else if (field.isJsonArray()) {
            for (JsonElement element : field.getAsJsonArray()) {
                collectModItemsFromPredicateField(element, itemTags, out);
            }
        }
    }

    private static Set<String> expandTagModResources(
            String tagId,
            Map<String, JsonObject> allTags,
            Set<String> visited
    ) {
        Set<String> resolved = new TreeSet<>();
        if (!visited.add(tagId)) {
            return resolved;
        }
        JsonObject tag = allTags.get(tagId);
        if (tag == null || !tag.has("values") || !tag.get("values").isJsonArray()) {
            return resolved;
        }
        for (JsonElement element : tag.getAsJsonArray("values")) {
            String value;
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                value = element.getAsString();
            } else if (element.isJsonObject()
                    && element.getAsJsonObject().has("id")
                    && element.getAsJsonObject().get("id").isJsonPrimitive()) {
                value = element.getAsJsonObject().get("id").getAsString();
            } else {
                continue;
            }
            if (value.startsWith("#")) {
                resolved.addAll(expandTagModResources(value.substring(1), allTags, visited));
            } else if (value.startsWith(MOD_NAMESPACE)) {
                resolved.add(value.substring(MOD_NAMESPACE.length()));
            }
        }
        return resolved;
    }

    private static void validateRecipeCoverageAndAdvancementAlignment(
            Set<String> registeredItems,
            Set<String> nonCraftableWhitelist,
            Map<String, JsonObject> modRecipes,
            Map<String, JsonObject> recipeAdvancements,
            List<String> failures
    ) {
        Set<String> producedItems = new TreeSet<>();
        for (Map.Entry<String, JsonObject> entry : modRecipes.entrySet()) {
            JsonObject recipe = entry.getValue();
            if (recipe.has("result") && recipe.get("result").isJsonObject()) {
                JsonObject result = recipe.getAsJsonObject("result");
                if (result.has("id") && result.get("id").isJsonPrimitive()) {
                    String resultId = result.get("id").getAsString();
                    if (resultId.startsWith(MOD_NAMESPACE)) {
                        producedItems.add(resultId.substring(MOD_NAMESPACE.length()));
                    }
                }
            }
        }

        for (String itemId : registeredItems) {
            if (!nonCraftableWhitelist.contains(itemId) && !producedItems.contains(itemId)) {
                failures.add("Craftable mod item missing a mod recipe: " + MOD_NAMESPACE + itemId);
            }
        }

        Map<String, List<Map.Entry<String, JsonObject>>> advancementsByRecipe = new TreeMap<>();
        for (Map.Entry<String, JsonObject> entry : recipeAdvancements.entrySet()) {
            JsonObject adv = entry.getValue();
            if (!adv.has("rewards") || !adv.get("rewards").isJsonObject()) {
                continue;
            }
            JsonObject rewards = adv.getAsJsonObject("rewards");
            if (!rewards.has("recipes") || !rewards.get("recipes").isJsonArray()) {
                continue;
            }
            for (JsonElement element : rewards.getAsJsonArray("recipes")) {
                if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                    advancementsByRecipe
                            .computeIfAbsent(element.getAsString(), ignored -> new ArrayList<>())
                            .add(entry);
                }
            }
        }

        for (Map.Entry<String, JsonObject> entry : modRecipes.entrySet()) {
            String recipeId = entry.getKey();
            JsonObject recipeJson = entry.getValue();
            List<Map.Entry<String, JsonObject>> matchedAdvs = advancementsByRecipe.getOrDefault(recipeId, List.of());

            if (recipeId.startsWith(CHIPPED_INTEROP_RECIPE_PREFIX)) {
                // Chipped tag-interop alternate recipes craft vanilla/core buttons using #infinitybuttons:chipped/*
                // tags and reuse the existing vanilla/core recipe unlocks.
                if (matchedAdvs.size() > 1) {
                    failures.add("Chipped interop recipe " + recipeId + " mapped to multiple recipe advancements");
                }
            } else if (matchedAdvs.size() != 1) {
                failures.add("Mod recipe " + recipeId + " expected exactly 1 recipe advancement, found "
                        + matchedAdvs.size());
                continue;
            }

            if (matchedAdvs.size() == 1) {
                Map.Entry<String, JsonObject> advEntry = matchedAdvs.get(0);
                Set<String> recipeNeoForge = extractNeoForgeModConditions(recipeJson);
                Set<String> recipeFabric = extractFabricModConditions(recipeJson);
                Set<String> advNeoForge = extractNeoForgeModConditions(advEntry.getValue());
                Set<String> advFabric = extractFabricModConditions(advEntry.getValue());
                if (!recipeNeoForge.equals(advNeoForge) || !recipeFabric.equals(advFabric)) {
                    failures.add("Dual-loader condition mismatch between recipe " + recipeId
                            + " (neoforge=" + recipeNeoForge + ", fabric=" + recipeFabric + ") and advancement "
                            + advEntry.getKey() + " (neoforge=" + advNeoForge + ", fabric=" + advFabric + ")");
                }
            }
        }
    }

    private static void validateTagDirectory(
            Path repoRoot,
            List<Path> dataDirs,
            String subDir,
            Set<String> registeredResources,
            Set<String> definedTags,
            String kind,
            List<String> failures
    ) throws IOException {
        List<Path> tagFiles = collectJsonFiles(dataDirs, subDir);
        for (Path file : tagFiles) {
            String rel = relativePath(repoRoot, file);
            JsonObject root = parseJsonObject(file);
            validateTagJsonObject(rel, root, registeredResources, definedTags, kind, failures);
        }
    }

    private static void validateTagJsonObject(
            String rel,
            JsonObject root,
            Set<String> registeredResources,
            Set<String> definedTags,
            String kind,
            List<String> failures
    ) {
        if (!root.has("values") || !root.get("values").isJsonArray()) {
            failures.add("Tag file missing 'values' array: " + rel);
            return;
        }
        for (JsonElement element : root.getAsJsonArray("values")) {
            String value;
            if (element.isJsonPrimitive()) {
                value = element.getAsString();
            } else if (element.isJsonObject() && element.getAsJsonObject().has("id")) {
                value = element.getAsJsonObject().get("id").getAsString();
            } else {
                failures.add("Invalid tag entry '" + element + "' in " + rel);
                continue;
            }

            if (value.startsWith(MOD_TAG_PREFIX) || value.startsWith(CONVENTION_TAG_PREFIX)) {
                String tagId = value.substring(1);
                if (!definedTags.contains(tagId)) {
                    failures.add("Unknown nested " + kind + " tag '" + value + "' in " + rel);
                }
            } else if (value.startsWith(MOD_NAMESPACE)) {
                String path = value.substring(MOD_NAMESPACE.length());
                if (!registeredResources.contains(path)) {
                    failures.add("Unknown mod " + kind + " '" + value + "' in tag " + rel);
                }
            }
        }
    }

    private static void validateBlockLootTableObject(
            String blockId,
            String rel,
            JsonObject root,
            Set<String> registeredItems,
            List<String> failures
    ) {
        if (!root.has("type")
                || !root.get("type").isJsonPrimitive()
                || !"minecraft:block".equals(root.get("type").getAsString())) {
            failures.add("Block loot table must declare type 'minecraft:block': " + rel);
        }

        if (!root.has("pools") || !root.get("pools").isJsonArray() || root.getAsJsonArray("pools").isEmpty()) {
            failures.add("Block loot table has no pools: " + rel);
            return;
        }

        JsonArray pools = root.getAsJsonArray("pools");
        for (int i = 0; i < pools.size(); i++) {
            JsonElement poolElement = pools.get(i);
            if (!poolElement.isJsonObject()) {
                failures.add("Block loot table pool[" + i + "] is not a JSON object: " + rel);
                continue;
            }
            JsonObject pool = poolElement.getAsJsonObject();
            if (!pool.has("rolls")
                    || !pool.get("rolls").isJsonPrimitive()
                    || !pool.get("rolls").getAsJsonPrimitive().isNumber()
                    || Double.compare(pool.get("rolls").getAsDouble(), 1.0) != 0) {
                failures.add("Block loot table pool[" + i + "] must declare rolls == 1: " + rel);
            }
            boolean hasSurvivesExplosion = false;
            if (pool.has("conditions") && pool.get("conditions").isJsonArray()) {
                for (JsonElement condElement : pool.getAsJsonArray("conditions")) {
                    if (condElement.isJsonObject()) {
                        JsonObject condObj = condElement.getAsJsonObject();
                        if (condObj.has("condition")
                                && condObj.get("condition").isJsonPrimitive()
                                && "minecraft:survives_explosion".equals(condObj.get("condition").getAsString())) {
                            hasSurvivesExplosion = true;
                            break;
                        }
                    }
                }
            }
            if (!hasSurvivesExplosion) {
                failures.add("Block loot table pool[" + i + "] missing condition 'minecraft:survives_explosion': " + rel);
            }
        }

        List<String> itemNames = new ArrayList<>();
        collectLootEntryItems(pools, itemNames);
        if (itemNames.isEmpty()) {
            failures.add("Block loot table has no item entries: " + rel);
        }
        String expectedSelfDrop = MOD_NAMESPACE + blockId;
        if (!itemNames.contains(expectedSelfDrop)) {
            failures.add("Block loot table does not drop self '" + expectedSelfDrop + "': " + rel);
        }
        for (String itemName : itemNames) {
            if (itemName.startsWith(MOD_NAMESPACE)) {
                String itemPath = itemName.substring(MOD_NAMESPACE.length());
                if (!registeredItems.contains(itemPath)) {
                    failures.add("Unknown mod item '" + itemName + "' in loot table " + rel);
                }
            }
        }
    }

    private static void validateRecipeObject(
            JsonObject root,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        validateRecipeStructureAndResult(root, registeredItems, rel, failures);

        if (root.has("ingredient")) {
            validateIngredientNode(root.get("ingredient"), registeredItems, definedItemTags, rel, failures);
        }
        if (root.has("ingredients") && root.get("ingredients").isJsonArray()) {
            for (JsonElement element : root.getAsJsonArray("ingredients")) {
                validateIngredientNode(element, registeredItems, definedItemTags, rel, failures);
            }
        }
        if (root.has("key") && root.get("key").isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("key").entrySet()) {
                validateIngredientNode(entry.getValue(), registeredItems, definedItemTags, rel, failures);
            }
        }
    }

    private static void validateProcessedRecipeObject(
            JsonObject root,
            boolean expectModern1214Format,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        validateRecipeStructureAndResult(root, registeredItems, rel, failures);

        if (root.has("ingredient")) {
            validateProcessedIngredientNode(
                    root.get("ingredient"),
                    expectModern1214Format,
                    false,
                    registeredItems,
                    definedItemTags,
                    rel,
                    failures
            );
        }
        if (root.has("ingredients") && root.get("ingredients").isJsonArray()) {
            for (JsonElement element : root.getAsJsonArray("ingredients")) {
                validateProcessedIngredientNode(
                        element,
                        expectModern1214Format,
                        false,
                        registeredItems,
                        definedItemTags,
                        rel,
                        failures
                );
            }
        }
        if (root.has("key") && root.get("key").isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("key").entrySet()) {
                validateProcessedIngredientNode(
                        entry.getValue(),
                        expectModern1214Format,
                        false,
                        registeredItems,
                        definedItemTags,
                        rel,
                        failures
                );
            }
        }
    }

    private static void validateRecipeStructureAndResult(
            JsonObject root,
            Set<String> registeredItems,
            String rel,
            List<String> failures
    ) {
        if (!root.has("result") || !root.get("result").isJsonObject()) {
            failures.add("Recipe missing object 'result': " + rel);
        } else {
            JsonObject result = root.getAsJsonObject("result");
            if (result.has("item")) {
                failures.add("Recipe uses legacy 'result.item' instead of 'result.id': " + rel);
            }
            if (!result.has("id") || !result.get("id").isJsonPrimitive()) {
                failures.add("Recipe missing string 'result.id': " + rel);
            } else {
                String resultId = result.get("id").getAsString();
                validateModItemRef(resultId, registeredItems, "result.id", rel, failures);
            }
            if (result.has("count") && result.get("count").getAsInt() <= 0) {
                failures.add("Recipe has non-positive result.count: " + rel);
            }
        }

        if (!root.has("type") || !root.get("type").isJsonPrimitive() || !root.get("type").getAsJsonPrimitive().isString()) {
            failures.add("Recipe missing string 'type': " + rel);
            return;
        }
        String type = root.get("type").getAsString();
        if (CRAFTING_RECIPE_TYPES.contains(type)) {
            if (!root.has("category")
                    || !root.get("category").isJsonPrimitive()
                    || !root.get("category").getAsJsonPrimitive().isString()) {
                failures.add("Crafting recipe missing string 'category': " + rel);
            } else {
                String category = root.get("category").getAsString();
                if (!VALID_CRAFTING_RECIPE_CATEGORIES.contains(category)) {
                    failures.add("Crafting recipe has invalid crafting category '" + category + "': " + rel);
                }
            }
        }
        if ("minecraft:crafting_shaped".equals(type)) {
            validateShapedRecipeStructure(root, rel, failures);
        } else if ("minecraft:crafting_shapeless".equals(type)) {
            validateShapelessRecipeStructure(root, rel, failures);
        } else if ("minecraft:stonecutting".equals(type)) {
            validateStonecuttingRecipeStructure(root, rel, failures);
        } else {
            failures.add("Unsupported or unknown recipe type '" + type + "': " + rel);
        }
    }

    private static void validateShapedRecipeStructure(JsonObject root, String rel, List<String> failures) {
        if (!root.has("pattern") || !root.get("pattern").isJsonArray()) {
            failures.add("Shaped recipe missing 'pattern' array: " + rel);
            return;
        }
        JsonArray pattern = root.getAsJsonArray("pattern");
        if (pattern.isEmpty() || pattern.size() > 3) {
            failures.add("Shaped recipe pattern must have 1..3 rows (got " + pattern.size() + "): " + rel);
            return;
        }
        Set<Character> patternChars = new TreeSet<>();
        int expectedWidth = -1;
        for (JsonElement rowEl : pattern) {
            if (!rowEl.isJsonPrimitive() || !rowEl.getAsJsonPrimitive().isString()) {
                failures.add("Shaped recipe pattern row must be a string: " + rel);
                return;
            }
            String row = rowEl.getAsString();
            if (row.isEmpty() || row.length() > 3) {
                failures.add("Shaped recipe pattern row width must be 1..3 (got " + row.length() + "): " + rel);
            }
            if (expectedWidth < 0) {
                expectedWidth = row.length();
            } else if (row.length() != expectedWidth) {
                failures.add("Shaped recipe pattern has inconsistent row width (expected "
                        + expectedWidth + ", got " + row.length() + "): " + rel);
            }
            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                if (c != ' ') {
                    patternChars.add(c);
                }
            }
        }
        if (patternChars.isEmpty()) {
            failures.add("Shaped recipe pattern contains no non-space symbols: " + rel);
        }

        if (!root.has("key") || !root.get("key").isJsonObject()) {
            failures.add("Shaped recipe missing 'key' object: " + rel);
            return;
        }
        JsonObject key = root.getAsJsonObject("key");
        Set<Character> declaredKeys = new TreeSet<>();
        for (String keyName : key.keySet()) {
            if (keyName.length() != 1 || keyName.charAt(0) == ' ') {
                failures.add("Shaped recipe key '" + keyName + "' must be a single non-space character: " + rel);
            } else {
                declaredKeys.add(keyName.charAt(0));
            }
        }
        for (char c : patternChars) {
            if (!declaredKeys.contains(c)) {
                failures.add("Shaped recipe pattern uses undeclared key '" + c + "': " + rel);
            }
        }
        for (char c : declaredKeys) {
            if (!patternChars.contains(c)) {
                failures.add("Shaped recipe declares orphan key '" + c + "' not used in pattern: " + rel);
            }
        }
    }

    private static void validateShapelessRecipeStructure(JsonObject root, String rel, List<String> failures) {
        if (!root.has("ingredients") || !root.get("ingredients").isJsonArray()) {
            failures.add("Shapeless recipe missing 'ingredients' array: " + rel);
            return;
        }
        int count = root.getAsJsonArray("ingredients").size();
        if (count < 1 || count > 9) {
            failures.add("Shapeless recipe ingredients length must be 1..9 (got " + count + "): " + rel);
        }
    }

    private static void validateStonecuttingRecipeStructure(JsonObject root, String rel, List<String> failures) {
        if (!root.has("ingredient") || root.get("ingredient").isJsonNull()) {
            failures.add("Stonecutting recipe missing 'ingredient': " + rel);
        }
        if (root.has("result") && root.get("result").isJsonObject()) {
            JsonObject result = root.getAsJsonObject("result");
            if (!result.has("count")
                    || !result.get("count").isJsonPrimitive()
                    || !result.get("count").getAsJsonPrimitive().isNumber()
                    || result.get("count").getAsInt() <= 0) {
                failures.add("Stonecutting recipe must declare a positive integer result.count: " + rel);
            }
        }
    }

    private static void validateAdvancementRequirementsAndCriteria(
            JsonObject root,
            String rel,
            List<String> failures
    ) {
        if (!root.has("criteria") || !root.get("criteria").isJsonObject() || root.getAsJsonObject("criteria").isEmpty()) {
            failures.add("Advancement must declare a non-empty 'criteria' object: " + rel);
            return;
        }
        Set<String> declaredCriteria = root.getAsJsonObject("criteria").keySet();
        if (!root.has("requirements")) {
            return;
        }
        if (!root.get("requirements").isJsonArray() || root.getAsJsonArray("requirements").isEmpty()) {
            failures.add("Advancement 'requirements' must be a non-empty 2D array: " + rel);
            return;
        }
        Set<String> referencedCriteria = new TreeSet<>();
        for (JsonElement groupEl : root.getAsJsonArray("requirements")) {
            if (!groupEl.isJsonArray() || groupEl.getAsJsonArray().isEmpty()) {
                failures.add("Advancement 'requirements' contains empty or non-array group: " + rel);
                continue;
            }
            for (JsonElement nameEl : groupEl.getAsJsonArray()) {
                if (!nameEl.isJsonPrimitive() || !nameEl.getAsJsonPrimitive().isString()) {
                    failures.add("Advancement 'requirements' contains non-string criterion name: " + rel);
                    continue;
                }
                String criterionName = nameEl.getAsString();
                if (!declaredCriteria.contains(criterionName)) {
                    failures.add("Advancement 'requirements' references unknown criterion '" + criterionName + "': " + rel);
                } else {
                    referencedCriteria.add(criterionName);
                }
            }
        }
        for (String criterionName : declaredCriteria) {
            if (!referencedCriteria.contains(criterionName)) {
                failures.add("Advancement declares orphan criterion '" + criterionName + "' not in requirements: " + rel);
            }
        }
    }

    private static void validateIngredientNode(
            JsonElement node,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        validateIngredientNode(node, false, registeredItems, definedItemTags, rel, failures);
    }

    private static void validateIngredientNode(
            JsonElement node,
            boolean insideArray,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        if (node.isJsonPrimitive() && node.getAsJsonPrimitive().isString()) {
            String ref = node.getAsString();
            if (insideArray && ref.startsWith("#")) {
                failures.add("Ingredient array must not contain '#tag' entry '" + ref + "' in " + rel);
                return;
            }
            if (ref.startsWith(MOD_TAG_PREFIX)) {
                validateModTagRef(ref.substring(1), definedItemTags, "item", rel, failures);
            } else {
                validateModItemRef(ref, registeredItems, "ingredient", rel, failures);
            }
        } else if (node.isJsonArray()) {
            if (insideArray) {
                failures.add("Ingredient array must not contain nested arrays in " + rel);
                return;
            }
            JsonArray array = node.getAsJsonArray();
            if (array.isEmpty()) {
                failures.add("Ingredient array must not be empty in " + rel);
                return;
            }
            for (JsonElement child : array) {
                validateIngredientNode(child, true, registeredItems, definedItemTags, rel, failures);
            }
        } else if (node.isJsonObject()) {
            JsonObject obj = node.getAsJsonObject();
            if (obj.has("item") && obj.get("item").isJsonPrimitive()) {
                validateModItemRef(obj.get("item").getAsString(), registeredItems, "ingredient.item", rel, failures);
            }
            if (obj.has("tag") && obj.get("tag").isJsonPrimitive()) {
                if (insideArray) {
                    failures.add("Ingredient array must not contain tag object " + obj + " in " + rel);
                    return;
                }
                String tag = obj.get("tag").getAsString();
                String normalized = tag.startsWith("#") ? tag.substring(1) : tag;
                if (normalized.startsWith(MOD_NAMESPACE)) {
                    validateModTagRef(normalized, definedItemTags, "item", rel, failures);
                }
            }
        }
    }

    private static void validateProcessedIngredientNode(
            JsonElement node,
            boolean expectModern1214Format,
            boolean insideArray,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        if (expectModern1214Format) {
            if (node.isJsonPrimitive() && node.getAsJsonPrimitive().isString()) {
                String ref = node.getAsString();
                if (ref.isBlank()) {
                    failures.add("1.21.4+ ingredient string must not be blank in " + rel);
                    return;
                }
                if (insideArray && ref.startsWith("#")) {
                    failures.add("1.21.4+ ingredient array must not contain '#tag' entry '" + ref + "' in " + rel);
                    return;
                }
                if (ref.startsWith(MOD_TAG_PREFIX)) {
                    validateModTagRef(ref.substring(1), definedItemTags, "item", rel, failures);
                } else {
                    validateModItemRef(ref, registeredItems, "ingredient", rel, failures);
                }
            } else if (node.isJsonArray()) {
                if (insideArray) {
                    failures.add("1.21.4+ ingredient array must not contain nested arrays in " + rel);
                    return;
                }
                JsonArray array = node.getAsJsonArray();
                if (array.isEmpty()) {
                    failures.add("1.21.4+ ingredient array must not be empty in " + rel);
                    return;
                }
                for (JsonElement child : array) {
                    validateProcessedIngredientNode(
                            child,
                            true,
                            true,
                            registeredItems,
                            definedItemTags,
                            rel,
                            failures
                    );
                }
            } else if (node.isJsonObject()) {
                failures.add("1.21.4+ processed recipe still contains legacy ingredient object " + node + " in " + rel);
            } else {
                failures.add("1.21.4+ processed recipe has invalid ingredient node " + node + " in " + rel);
            }
            return;
        }

        if (node.isJsonObject()) {
            JsonObject obj = node.getAsJsonObject();
            boolean hasItem = obj.has("item") && obj.get("item").isJsonPrimitive()
                    && obj.get("item").getAsJsonPrimitive().isString();
            boolean hasTag = obj.has("tag") && obj.get("tag").isJsonPrimitive()
                    && obj.get("tag").getAsJsonPrimitive().isString();
            if (hasItem == hasTag) {
                failures.add("1.21.1 ingredient object must specify exactly one of 'item' or 'tag': "
                        + obj + " in " + rel);
                return;
            }
            if (hasItem) {
                validateModItemRef(obj.get("item").getAsString(), registeredItems, "ingredient.item", rel, failures);
            }
            if (hasTag) {
                if (insideArray) {
                    failures.add("1.21.1 ingredient array must not contain tag object " + obj + " in " + rel);
                    return;
                }
                String tag = obj.get("tag").getAsString();
                String normalized = tag.startsWith("#") ? tag.substring(1) : tag;
                if (normalized.startsWith(MOD_NAMESPACE)) {
                    validateModTagRef(normalized, definedItemTags, "item", rel, failures);
                }
            }
        } else if (node.isJsonArray()) {
            if (insideArray) {
                failures.add("1.21.1 ingredient array must not contain nested arrays in " + rel);
                return;
            }
            JsonArray array = node.getAsJsonArray();
            if (array.isEmpty()) {
                failures.add("1.21.1 ingredient array must not be empty in " + rel);
                return;
            }
            for (JsonElement child : array) {
                validateProcessedIngredientNode(
                        child,
                        false,
                        true,
                        registeredItems,
                        definedItemTags,
                        rel,
                        failures
                );
            }
        } else {
            failures.add("1.21.1 ingredient must be an object or array of objects, got " + node + " in " + rel);
        }
    }

    private static void validateAdvancementItemPredicates(
            JsonObject criteria,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        for (Map.Entry<String, JsonElement> entry : criteria.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject criterion = entry.getValue().getAsJsonObject();
            if (criterion.has("conditions") && criterion.get("conditions").isJsonObject()) {
                JsonObject conditions = criterion.getAsJsonObject("conditions");
                if (conditions.has("items") && conditions.get("items").isJsonArray()) {
                    for (JsonElement itemPred : conditions.getAsJsonArray("items")) {
                        if (itemPred.isJsonObject() && itemPred.getAsJsonObject().has("items")) {
                            validateItemOrTagField(
                                    itemPred.getAsJsonObject().get("items"),
                                    registeredItems,
                                    definedItemTags,
                                    rel,
                                    failures
                            );
                        }
                    }
                }
            }
        }
    }

    private static void validateAdvancementConditions(
            JsonObject conditions,
            Set<String> registeredBlocks,
            Set<String> registeredItems,
            Set<String> definedBlockTags,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        if (conditions.has("items") && conditions.get("items").isJsonArray()) {
            for (JsonElement itemPred : conditions.getAsJsonArray("items")) {
                if (itemPred.isJsonObject() && itemPred.getAsJsonObject().has("items")) {
                    validateItemOrTagField(
                            itemPred.getAsJsonObject().get("items"),
                            registeredItems,
                            definedItemTags,
                            rel,
                            failures
                    );
                }
            }
        }
        if (conditions.has("location") && conditions.get("location").isJsonArray()) {
            for (JsonElement loc : conditions.getAsJsonArray("location")) {
                if (!loc.isJsonObject()) {
                    continue;
                }
                JsonObject locObj = loc.getAsJsonObject();
                if (!locObj.has("predicate") || !locObj.get("predicate").isJsonObject()) {
                    continue;
                }
                JsonObject predicate = locObj.getAsJsonObject("predicate");
                if (predicate.has("block") && predicate.get("block").isJsonObject()) {
                    JsonObject blockPred = predicate.getAsJsonObject("block");
                    if (blockPred.has("blocks")) {
                        validateBlockOrTagField(blockPred.get("blocks"), registeredBlocks, definedBlockTags, rel, failures);
                    }
                }
                if (predicate.has("items")) {
                    validateItemOrTagField(predicate.get("items"), registeredItems, definedItemTags, rel, failures);
                }
            }
        }
    }

    private static void validateItemOrTagField(
            JsonElement field,
            Set<String> registeredItems,
            Set<String> definedItemTags,
            String rel,
            List<String> failures
    ) {
        if (field.isJsonPrimitive() && field.getAsJsonPrimitive().isString()) {
            String value = field.getAsString();
            if (value.startsWith(MOD_TAG_PREFIX)) {
                validateModTagRef(value.substring(1), definedItemTags, "item", rel, failures);
            } else {
                validateModItemRef(value, registeredItems, "conditions.items", rel, failures);
            }
        } else if (field.isJsonArray()) {
            for (JsonElement element : field.getAsJsonArray()) {
                validateItemOrTagField(element, registeredItems, definedItemTags, rel, failures);
            }
        }
    }

    private static void validateBlockOrTagField(
            JsonElement field,
            Set<String> registeredBlocks,
            Set<String> definedBlockTags,
            String rel,
            List<String> failures
    ) {
        if (field.isJsonPrimitive() && field.getAsJsonPrimitive().isString()) {
            String value = field.getAsString();
            if (value.startsWith(MOD_TAG_PREFIX)) {
                validateModTagRef(value.substring(1), definedBlockTags, "block", rel, failures);
            } else if (value.startsWith(MOD_NAMESPACE)) {
                String blockPath = value.substring(MOD_NAMESPACE.length());
                if (!registeredBlocks.contains(blockPath)) {
                    failures.add("Unknown mod block '" + value + "' in " + rel);
                }
            }
        } else if (field.isJsonArray()) {
            for (JsonElement element : field.getAsJsonArray()) {
                validateBlockOrTagField(element, registeredBlocks, definedBlockTags, rel, failures);
            }
        }
    }

    private static void validateModItemRef(
            String ref,
            Set<String> registeredItems,
            String context,
            String rel,
            List<String> failures
    ) {
        if (ref.startsWith(MOD_NAMESPACE)) {
            String itemPath = ref.substring(MOD_NAMESPACE.length());
            if (!registeredItems.contains(itemPath)) {
                failures.add("Unknown mod item '" + ref + "' in " + context + " of " + rel);
            }
        }
    }

    private static void validateModTagRef(
            String tagId,
            Set<String> definedTags,
            String kind,
            String rel,
            List<String> failures
    ) {
        if (!definedTags.contains(tagId)) {
            failures.add("Unknown mod " + kind + " tag '#" + tagId + "' in " + rel);
        }
    }

    private static void collectLootEntryItems(JsonArray array, List<String> out) {
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("entries") && obj.get("entries").isJsonArray()) {
                collectLootEntryItems(obj.getAsJsonArray("entries"), out);
            }
            if (obj.has("children") && obj.get("children").isJsonArray()) {
                collectLootEntryItems(obj.getAsJsonArray("children"), out);
            }
            if (obj.has("type")
                    && "minecraft:item".equals(obj.get("type").getAsString())
                    && obj.has("name")
                    && obj.get("name").isJsonPrimitive()) {
                out.add(obj.get("name").getAsString());
            }
        }
    }

    private static Set<String> registeredBlockPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Block> holder : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        paths.addAll(registeredCompatBlockPaths());
        return paths;
    }

    private static Set<String> registeredCompatBlockPaths() {
        Set<String> paths = new TreeSet<>();
        for (IBRegistry<Block> registry : TestBlockFactory.allCompatBlockRegistries()) {
            for (RegistryEntry<? extends Block> holder : registry.getEntries()) {
                paths.add(holder.getId().getPath());
            }
        }
        paths.addAll(TestBlockFactory.collectLoaderExemptBlockAndItemPaths());
        return paths;
    }

    private static Set<String> registeredItemPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Item> holder : InfinityButtonsItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        paths.addAll(registeredCompatItemPaths());
        return paths;
    }

    private static Set<String> registeredCompatItemPaths() {
        Set<String> paths = new TreeSet<>();
        for (IBRegistry<Item> registry : TestBlockFactory.allCompatItemRegistries()) {
            for (RegistryEntry<? extends Item> holder : registry.getEntries()) {
                paths.add(holder.getId().getPath());
            }
        }
        paths.addAll(TestBlockFactory.collectLoaderExemptBlockAndItemPaths());
        return paths;
    }

    private static Set<String> registeredTriggerPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends CriterionTrigger<?>> holder : InfinityButtonsTriggers.TRIGGERS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        return paths;
    }

    @Test
    void testFindDelegatedLootBlocksDiscoversAllBlocksSourcesDynamically(@TempDir Path tempDir) throws IOException {
        Path nestedCompatBlocks = tempDir.resolve(
                "src/main/java/net/larsmans/infinitybuttons/compat/synthetic/SyntheticBlocks.java");
        Files.createDirectories(nestedCompatBlocks.getParent());
        Files.writeString(nestedCompatBlocks, """
                package net.larsmans.infinitybuttons.compat.synthetic;
                class SyntheticBlocks {
                    static final Object BASE_BLOCK = registerBlock("synthetic_torch_button", () -> null);
                    void reg() {
                        registerBlock("synthetic_wall_torch_button",
                                () -> new Block(wallTorchSettings(BASE_BLOCK)));
                    }
                }
                """, StandardCharsets.UTF_8);

        Map<String, String> discoveredTargets = findDelegatedLootTargets(tempDir);
        assertEquals(Map.of("synthetic_wall_torch_button", "synthetic_torch_button"), discoveredTargets,
                "Expected dynamic discovery of delegated loot block and target standing torch in nested *Blocks.java");
        Set<String> discovered = findDelegatedLootBlocks(tempDir);
        assertEquals(Set.of("synthetic_wall_torch_button"), discovered,
                "Expected dynamic discovery of delegated loot block in nested *Blocks.java");
    }

    private static Set<String> findDelegatedLootBlocks(Path repoRoot) throws IOException {
        return findDelegatedLootTargets(repoRoot).keySet();
    }

    private static Map<String, String> findDelegatedLootTargets(Path repoRoot) throws IOException {
        Map<String, String> delegatedTargets = new TreeMap<>();
        Path javaSourceRoot = repoRoot.resolve("src/main/java");
        if (!Files.isDirectory(javaSourceRoot)) {
            return delegatedTargets;
        }
        List<Path> blockSources;
        try (Stream<Path> walk = Files.walk(javaSourceRoot)) {
            blockSources = walk
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith("Blocks.java"))
                    .sorted()
                    .toList();
        }
        for (Path blocksSource : blockSources) {
            String source = Files.readString(blocksSource, StandardCharsets.UTF_8);
            Map<String, String> fieldToBlockId = new LinkedHashMap<>();
            Matcher fieldMatcher = BLOCK_FIELD_REGISTRATION_PATTERN.matcher(source);
            while (fieldMatcher.find()) {
                fieldToBlockId.put(fieldMatcher.group(1), fieldMatcher.group(2));
            }
            Matcher targetMatcher = DELEGATED_LOOT_TARGET_PATTERN.matcher(source);
            while (targetMatcher.find()) {
                String delegatedBlockId = targetMatcher.group(1);
                String targetField = targetMatcher.group(2) != null ? targetMatcher.group(2) : targetMatcher.group(3);
                String targetBlockId = fieldToBlockId.getOrDefault(
                        targetField,
                        targetField.toLowerCase(Locale.ROOT)
                );
                delegatedTargets.put(delegatedBlockId, targetBlockId);
            }
            Matcher fallbackMatcher = DELEGATED_LOOT_BLOCK_PATTERN.matcher(source);
            while (fallbackMatcher.find()) {
                delegatedTargets.putIfAbsent(fallbackMatcher.group(1), "");
            }
        }
        return delegatedTargets;
    }

    private static Set<String> collectAllRecipeIds(List<Path> dataDirs) throws IOException {
        Set<String> recipeIds = new TreeSet<>();
        for (String namespace : List.of("infinitybuttons", "minecraft")) {
            for (Path file : collectJsonFiles(dataDirs, namespace + "/recipe")) {
                Path recipeRoot = findSubdirectoryRoot(dataDirs, file, namespace + "/recipe");
                String rel = recipeRoot.relativize(file).toString().replace('\\', '/');
                recipeIds.add(namespace + ":" + stripJsonExtension(rel));
            }
        }
        return recipeIds;
    }

    private static Set<String> collectTagIds(List<Path> dataDirs, String kind) throws IOException {
        Set<String> tagIds = new TreeSet<>();
        for (String namespace : discoverTagNamespaces(dataDirs, kind)) {
            String subDir = namespace + "/tags/" + kind;
            for (Path file : collectJsonFiles(dataDirs, subDir)) {
                Path tagRoot = findSubdirectoryRoot(dataDirs, file, subDir);
                String rel = tagRoot.relativize(file).toString().replace('\\', '/');
                tagIds.add(namespace + ":" + stripJsonExtension(rel));
            }
        }
        return tagIds;
    }

    private static Set<String> discoverTagNamespaces(List<Path> dataDirs, String kind) throws IOException {
        Set<String> namespaces = new TreeSet<>();
        for (Path dataDir : dataDirs) {
            if (!Files.isDirectory(dataDir)) {
                continue;
            }
            try (Stream<Path> children = Files.list(dataDir)) {
                children.filter(Files::isDirectory)
                        .filter(dir -> Files.isDirectory(dir.resolve("tags").resolve(kind)))
                        .map(dir -> dir.getFileName().toString())
                        .forEach(namespaces::add);
            }
        }
        return namespaces;
    }

    private static Path findDataDirectoryRoot(List<Path> dataDirs, Path file) {
        for (Path dataDir : dataDirs) {
            if (file.startsWith(dataDir)) {
                return dataDir;
            }
        }
        throw new IllegalStateException("File " + file + " is not under any data directory");
    }

    private static Path findSubdirectoryRoot(List<Path> dataDirs, Path file, String subDir) {
        for (Path dataDir : dataDirs) {
            Path candidate = dataDir.resolve(subDir);
            if (file.startsWith(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("File " + file + " is not under any data directory for " + subDir);
    }

    private static List<Path> collectJsonFiles(List<Path> dataDirs, String subDir) throws IOException {
        Set<Path> result = new LinkedHashSet<>();
        for (Path dataDir : dataDirs) {
            Path dir = dataDir.resolve(subDir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".json"))
                        .sorted()
                        .forEach(result::add);
            }
        }
        return new ArrayList<>(result);
    }

    private static List<Path> collectDirectJsonFiles(List<Path> dataDirs, String subDir) throws IOException {
        Set<Path> result = new LinkedHashSet<>();
        for (Path dataDir : dataDirs) {
            Path dir = dataDir.resolve(subDir);
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> list = Files.list(dir)) {
                list.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".json"))
                        .sorted()
                        .forEach(result::add);
            }
        }
        return new ArrayList<>(result);
    }

    private static List<Path> dataDirectories(Path repoRoot) {
        List<Path> dirs = new ArrayList<>();
        Path mainData = repoRoot.resolve("src/main/resources/data");
        if (Files.isDirectory(mainData)) {
            dirs.add(mainData);
        }
        Path generatedData = repoRoot.resolve("src/generated/resources/data");
        if (Files.isDirectory(generatedData)) {
            dirs.add(generatedData);
        }
        assertFalse(dirs.isEmpty(), "Could not find datapack directories under " + repoRoot);
        return dirs;
    }

    private static Path findProcessedMainResourcesDir() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path processedMain = current.resolve("build/resources/main");
            if (Files.isDirectory(processedMain.resolve("data/infinitybuttons"))) {
                return processedMain;
            }
            current = current.getParent();
        }
        throw new IllegalStateException(
                "Could not locate processed main resources directory containing data/infinitybuttons");
    }

    private static Path findRepositoryRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isDirectory(current.resolve("src/main/resources/data/infinitybuttons"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root containing src/main/resources/data/infinitybuttons");
    }

    private static JsonObject parseJsonObject(Path file) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        return JsonParser.parseString(content).getAsJsonObject();
    }

    private static String stripJsonExtension(String name) {
        return name.endsWith(".json") ? name.substring(0, name.length() - 5) : name;
    }

    private static String relativePath(Path repoRoot, Path file) {
        return repoRoot.relativize(file).toString().replace('\\', '/');
    }
}
