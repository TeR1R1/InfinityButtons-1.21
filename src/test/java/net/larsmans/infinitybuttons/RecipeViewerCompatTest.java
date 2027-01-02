package net.larsmans.infinitybuttons;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class RecipeViewerCompatTest {

    private static Path resolveResourcesRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources from " + Path.of("").toAbsolutePath());
    }

    @Test
    void testAllItemTagsHaveMatchingEmiTagIconModels() throws IOException {
        Path resourcesRoot = resolveResourcesRoot();
        Path itemTagsDir = resourcesRoot.resolve("data/infinitybuttons/tags/item");
        Path emiModelsDir = resourcesRoot.resolve("assets/emi/models/item/tags/infinitybuttons");

        Set<String> itemTagFiles;
        try (Stream<Path> stream = Files.list(itemTagsDir)) {
            itemTagFiles = stream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .collect(Collectors.toSet());
        }

        Set<String> emiModelFiles;
        try (Stream<Path> stream = Files.list(emiModelsDir)) {
            emiModelFiles = stream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .collect(Collectors.toSet());
        }

        assertFalse(itemTagFiles.isEmpty(), "Expected item tags in data/infinitybuttons/tags/item/");
        assertEquals(itemTagFiles, emiModelFiles, "Every item tag must have a 1:1 matching EMI tag icon model");

        Path stoneLargeButtonsModel = emiModelsDir.resolve("stone_large_buttons.json");
        JsonObject stoneLargeJson = readJsonObject(stoneLargeButtonsModel);
        assertEquals("infinitybuttons:item/stone_large_button", stoneLargeJson.get("parent").getAsString());

        for (String fileName : emiModelFiles) {
            JsonObject modelJson = readJsonObject(emiModelsDir.resolve(fileName));
            JsonElement parent = modelJson.get("parent");
            assertNotNull(parent, "EMI tag icon model must define a parent: " + fileName);
            assertFalse(parent.getAsString().isBlank(), "EMI tag icon model parent must not be blank: " + fileName);
        }
    }

    @Test
    void testEmiInfoRecipeDeduplicationWhenJeiLoaded() {
        assertTrue(RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes(false),
                "EMI should register info recipes when JEI is not loaded");
        assertFalse(RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes(true),
                "EMI must skip info recipes when JEI is loaded to prevent duplicates");
        assertTrue(RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes(),
                "In test runtime without JEI, EMI info recipes should be enabled");
    }

    @Test
    void testAllInfoTranslationKeysExistInAllLocales() throws IOException {
        Path resourcesRoot = resolveResourcesRoot();
        Map<String, JsonObject> locales = LocalizationParityTest.loadAllLocaleFiles(
                resourcesRoot.resolve("assets/infinitybuttons/lang"));
        assertTrue(locales.containsKey("en_us.json"), "Expected en_us.json to exist");
        assertTrue(locales.containsKey("zh_cn.json"), "Expected zh_cn.json to exist");

        List<String> keys = RecipeViewerInfoHelper.getAllTranslationKeys();
        assertFalse(keys.isEmpty(), "Expected info translation keys to be defined");

        for (Map.Entry<String, JsonObject> localeEntry : locales.entrySet()) {
            String localeFile = localeEntry.getKey();
            JsonObject localeJson = localeEntry.getValue();
            for (String key : keys) {
                assertTrue(localeJson.has(key), "Missing key in " + localeFile + ": " + key);
                assertTrue(localeJson.get(key).isJsonPrimitive() && localeJson.get(key).getAsJsonPrimitive().isString(),
                        "Non-string translation in " + localeFile + ": " + key);
                assertFalse(localeJson.get(key).getAsString().isBlank(),
                        "Blank translation in " + localeFile + ": " + key);
            }
        }
    }

    @Test
    void testCollectBlocksMatchingFiltersNamespaceAndDeduplicatesItems() {
        List<IBRegistry<Block>> compatRegistries = TestBlockFactory.allCompatBlockRegistries();
        assertTrue(compatRegistries.contains(AetherBlocks.BLOCKS),
                "Expected TestBlockFactory.allCompatBlockRegistries() to include AetherBlocks");
        assertTrue(compatRegistries.contains(FriendsAndFoesBlocks.BLOCKS),
                "Expected TestBlockFactory.allCompatBlockRegistries() to include FriendsAndFoesBlocks");
        assertTrue(compatRegistries.contains(EternalStarlightBlocks.BLOCKS),
                "Expected TestBlockFactory.allCompatBlockRegistries() to include EternalStarlightBlocks");

        Iterator<Item> itemPool = BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR && item != Items.STONE && item != Items.OAK_PLANKS)
                .iterator();

        Map<Block, ResourceLocation> ids = new LinkedHashMap<>();
        Map<Block, Item> items = new LinkedHashMap<>();
        Set<Item> expectedSecretItems = new LinkedHashSet<>();
        Map<String, Item> secretItemByPath = new LinkedHashMap<>();

        ids.put(Blocks.STONE, ResourceLocation.withDefaultNamespace("stone"));
        items.put(Blocks.STONE, Items.STONE);

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = constructTestBlock(entry::get);
            assertTrue(itemPool.hasNext(), "Expected enough distinct items in BuiltInRegistries.ITEM");
            Item assignedItem = itemPool.next();
            ids.put(block, entry.getId());
            items.put(block, assignedItem);
            if (RecipeViewerInfoHelper.isSecretButtonInfoBlock(block)) {
                expectedSecretItems.add(assignedItem);
                secretItemByPath.put(entry.getId().getPath(), assignedItem);
            }
        }

        for (IBRegistry<Block> registry : compatRegistries) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                Block block = TestBlockFactory.constructCompatTestBlock(entry);
                assertTrue(itemPool.hasNext(), "Expected enough distinct items in BuiltInRegistries.ITEM");
                Item assignedItem = itemPool.next();
                ids.put(block, entry.getId());
                items.put(block, assignedItem);
                if (RecipeViewerInfoHelper.isSecretButtonInfoBlock(block)) {
                    expectedSecretItems.add(assignedItem);
                    secretItemByPath.put(entry.getId().getPath(), assignedItem);
                }
            }
        }

        assertFalse(expectedSecretItems.isEmpty(), "Expected secret button blocks across core and compat registries");

        Item duplicatedItem = expectedSecretItems.iterator().next();
        Block duplicateSecret = constructTestBlock(InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON::createUnregisteredInstance);
        ids.put(duplicateSecret, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "duplicate_secret_button"));
        items.put(duplicateSecret, duplicatedItem);

        Block foreignSecret = constructTestBlock(InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON::createUnregisteredInstance);
        ids.put(foreignSecret, ResourceLocation.fromNamespaceAndPath("other_mod", "oak_plank_secret_button"));
        items.put(foreignSecret, Items.OAK_PLANKS);

        Block airItemSecret = constructTestBlock(InfinityButtonsBlocks.BRICK_SECRET_BUTTON::createUnregisteredInstance);
        ids.put(airItemSecret, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "air_item_secret_button"));
        items.put(airItemSecret, Items.AIR);

        List<ItemStack> secretStacks = RecipeViewerInfoHelper.collectBlocksMatching(
                ids.keySet(),
                ids::get,
                items::get,
                RecipeViewerInfoHelper::isSecretButtonInfoBlock
        );

        assertEquals(expectedSecretItems.size(), secretStacks.size(),
                "Expected all core + compat secret/kitchen/mechanism buttons deduplicated by item, excluding foreign namespace and AIR items");

        List<Item> collectedItems = secretStacks.stream().map(ItemStack::getItem).toList();
        assertEquals(expectedSecretItems, new LinkedHashSet<>(collectedItems),
                "Collected secret button items must match all dynamically discovered secret button blocks");
        assertTrue(secretItemByPath.containsKey("chiseled_grimstone_secret_button"),
                "Expected Eternal Starlight secret button to be discovered dynamically");
        assertFalse(collectedItems.contains(Items.STONE), "Non-secret block must be excluded");
        assertFalse(collectedItems.contains(Items.OAK_PLANKS), "Foreign namespace block must be excluded");
        assertFalse(collectedItems.contains(Items.AIR), "Items.AIR must be excluded");
    }

    @Test
    void testSecretButtonInfoBlockMatchesDisguiseHelperCategory() {
        Map<String, Block> allBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(allBlocks.isEmpty(), "Expected registered blocks from TestBlockFactory");

        int secretCount = 0;
        int nonSecretCount = 0;
        for (Map.Entry<String, Block> entry : allBlocks.entrySet()) {
            Block block = entry.getValue();
            boolean expectedSecret = DisguiseHelper.getCategory(block) == DisguiseHelper.Category.SECRET_BUTTON;
            assertEquals(
                    expectedSecret,
                    RecipeViewerInfoHelper.isSecretButtonInfoBlock(block),
                    "isSecretButtonInfoBlock must agree with DisguiseHelper.getCategory for " + entry.getKey()
            );
            if (expectedSecret) {
                secretCount++;
            } else {
                nonSecretCount++;
            }
        }
        assertTrue(secretCount > 0, "Expected at least one SECRET_BUTTON block");
        assertTrue(nonSecretCount > 0, "Expected at least one non-secret block");
        assertFalse(RecipeViewerInfoHelper.isSecretButtonInfoBlock(Blocks.STONE));
        assertFalse(RecipeViewerInfoHelper.isSecretButtonInfoBlock(null));
    }

    @Test
    void testTorchButtonsAutoDiscoveryAndDeduplicationIncludesPowderyTorches() {
        Iterator<Item> itemPool = BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .iterator();

        Map<Block, ResourceLocation> ids = new LinkedHashMap<>();
        Map<Block, Item> items = new LinkedHashMap<>();
        Map<String, Item> sharedTorchItemByStandingPath = new LinkedHashMap<>();
        Set<String> torchPaths = new LinkedHashSet<>();

        List<IBRegistry<Block>> allRegistries = new ArrayList<>();
        allRegistries.add(InfinityButtonsBlocks.BLOCKS);
        allRegistries.addAll(TestBlockFactory.allCompatBlockRegistries());

        for (IBRegistry<Block> registry : allRegistries) {
            boolean isCore = registry == InfinityButtonsBlocks.BLOCKS;
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                Block block = isCore
                        ? constructTestBlock(entry::get)
                        : TestBlockFactory.constructCompatTestBlock(entry);
                if (!RecipeViewerInfoHelper.isTorchButtonInfoBlock(block)) {
                    continue;
                }
                String path = entry.getId().getPath();
                String standingPath = path.replace("wall_", "");
                Item sharedItem = sharedTorchItemByStandingPath.computeIfAbsent(standingPath, ignored -> {
                    assertTrue(itemPool.hasNext(), "Expected enough items for torch pairs");
                    return itemPool.next();
                });
                ids.put(block, entry.getId());
                items.put(block, sharedItem);
                torchPaths.add(path);
            }
        }

        assertFalse(sharedTorchItemByStandingPath.isEmpty(), "Expected standing/wall torch blocks");
        assertTrue(torchPaths.contains("powdery_torch_button"), "Expected powdery_torch_button to be discovered");
        assertTrue(torchPaths.contains("powdery_wall_torch_button"), "Expected powdery_wall_torch_button to be discovered");
        assertTrue(torchPaths.contains("ambrosium_torch_button"), "Expected Aether ambrosium_torch_button to be discovered");
        assertTrue(torchPaths.contains("ambrosium_wall_torch_button"), "Expected Aether ambrosium_wall_torch_button to be discovered");
        assertTrue(torchPaths.contains("doomed_torch_button"), "Expected Eternal Starlight doomed_torch_button to be discovered");
        assertTrue(torchPaths.contains("doomed_wall_torch_button"), "Expected Eternal Starlight doomed_wall_torch_button to be discovered");

        List<ItemStack> torchStacks = RecipeViewerInfoHelper.collectBlocksMatching(
                ids.keySet(),
                ids::get,
                items::get,
                RecipeViewerInfoHelper::isTorchButtonInfoBlock
        );

        assertEquals(sharedTorchItemByStandingPath.size(), torchStacks.size(),
                "Standing and wall torch blocks must deduplicate to one item per standing torch variant");
        Set<Item> uniqueItems = new LinkedHashSet<>();
        for (ItemStack stack : torchStacks) {
            assertTrue(uniqueItems.add(stack.getItem()), "Duplicate torch item found: " + stack.getItem());
        }
        assertEquals(new LinkedHashSet<>(sharedTorchItemByStandingPath.values()), uniqueItems,
                "Collected torch items must match all core + compat standing torch variants");

        //? if neoforge {
        long expectedCoreStandingTorches = InfinityButtonsBlocks.BLOCKS.getEntries().stream()
                .filter(entry -> RecipeViewerInfoHelper.isTorchButtonInfoBlock(constructTestBlock(entry::get)))
                .map(entry -> entry.getId().getPath().replace("wall_", ""))
                .distinct()
                .count();
        RecipeViewerInfoHelper.InfoEntry torchEntry = RecipeViewerInfoHelper.getInfoEntries().stream()
                .filter(entry -> "torch_buttons".equals(entry.id()))
                .findFirst()
                .orElseThrow();
        assertEquals(expectedCoreStandingTorches, torchEntry.stacks().size(),
                "In NeoForge unit tests without compat mods, BuiltInRegistries scan must yield all unique core torch items");
        //?}
    }

    @Test
    void testClassloadingIsolationWithoutEmiOrJeiOnRuntimeClasspath() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.emi.emi.api.EmiPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mezz.jei.api.IModPlugin"));

        assertNoRecipeViewerReferences(RecipeViewerInfoHelper.class);
        assertNoRecipeViewerReferences(InfinityButtons.class);
        assertNoRecipeViewerReferences(InfinityButtonsUtil.class);
    }

    private static void assertNoRecipeViewerReferences(Class<?> clazz) {
        for (Field field : clazz.getDeclaredFields()) {
            String typeName = field.getType().getName();
            assertFalse(typeName.startsWith("dev.emi.") || typeName.startsWith("mezz.jei."),
                    clazz.getSimpleName() + " field must not reference EMI/JEI types: " + field);
        }
        for (Method method : clazz.getDeclaredMethods()) {
            String returnType = method.getReturnType().getName();
            assertFalse(returnType.startsWith("dev.emi.") || returnType.startsWith("mezz.jei."),
                    clazz.getSimpleName() + " return type must not reference EMI/JEI types: " + method);
            for (Class<?> paramType : method.getParameterTypes()) {
                String paramName = paramType.getName();
                assertFalse(paramName.startsWith("dev.emi.") || paramName.startsWith("mezz.jei."),
                        clazz.getSimpleName() + " parameter type must not reference EMI/JEI types: " + method);
            }
        }
    }

    private static JsonObject readJsonObject(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
