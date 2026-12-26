package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ModCompatIsolationTest {

    @Test
    void testCompatRegistryCounts() {
        assertEquals(30, CreateBlocks.BLOCKS.getEntries().size(), "Expected 30 Create compat blocks");
        assertEquals(30, CreateItems.ITEMS.getEntries().size(), "Expected 30 Create compat items");
        assertEquals(5, MyNethersDelightBlocks.BLOCKS.getEntries().size(), "Expected 5 My Nether's Delight compat blocks");
        assertEquals(3, MyNethersDelightItems.ITEMS.getEntries().size(), "Expected 3 My Nether's Delight compat items");
        assertEquals(34, BopBlocks.BLOCKS.getEntries().size(), "Expected 34 Biomes O' Plenty compat blocks");
        assertEquals(34, BopItems.ITEMS.getEntries().size(), "Expected 34 Biomes O' Plenty compat items");
    }

    @Test
    void testAllCompatDatapacksHaveModLoadedConditions() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path dataRoot = repoRoot.resolve("src/main/resources/data/infinitybuttons");

        List<String> failures = new ArrayList<>();
        verifyDatapackConditions(dataRoot, itemPaths(CreateItems.ITEMS.getEntries()), CreateCompat.CREATE_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(MyNethersDelightItems.ITEMS.getEntries()), MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(BopItems.ITEMS.getEntries()), BopCompat.BOP_MOD_ID, failures);

        assertTrue(failures.isEmpty(), () -> "Compat datapack condition failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testAllCompatBlocksHaveClientAssetsAndTranslations() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path assetsRoot = repoRoot.resolve("src/main/resources/assets/infinitybuttons");
        Map<String, JsonObject> locales = LocalizationParityTest.loadAllLocaleFiles(assetsRoot.resolve("lang"));
        assertTrue(locales.containsKey("en_us.json"), "Expected en_us.json to exist");
        assertTrue(locales.containsKey("zh_cn.json"), "Expected zh_cn.json to exist");

        Set<String> allCompatBlocks = new TreeSet<>();
        allCompatBlocks.addAll(blockPaths(CreateBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(MyNethersDelightBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(BopBlocks.BLOCKS.getEntries()));
        assertEquals(69, allCompatBlocks.size(), "Expected 69 total compat blocks");

        Set<String> allCompatItems = new TreeSet<>();
        allCompatItems.addAll(itemPaths(CreateItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(MyNethersDelightItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(BopItems.ITEMS.getEntries()));
        assertEquals(67, allCompatItems.size(), "Expected 67 total compat items");

        List<String> failures = new ArrayList<>();

        for (String blockId : allCompatBlocks) {
            Path blockstate = assetsRoot.resolve("blockstates/" + blockId + ".json");
            if (!Files.isRegularFile(blockstate)) {
                failures.add("Missing blockstate: " + blockstate);
            } else {
                JsonObject bsJson = parseJsonObject(blockstate);
                JsonObject variants = bsJson.getAsJsonObject("variants");
                if (variants == null || variants.isEmpty()) {
                    failures.add("Empty variants in blockstate: " + blockstate);
                } else {
                    for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                        JsonObject variant = entry.getValue().getAsJsonObject();
                        String model = variant.get("model").getAsString();
                        if (model.startsWith("infinitybuttons:")) {
                            String modelRel = model.substring("infinitybuttons:".length());
                            Path modelFile = assetsRoot.resolve("models/" + modelRel + ".json");
                            if (!Files.isRegularFile(modelFile)) {
                                failures.add("Missing referenced block model " + model + " from " + blockstate);
                            }
                        }
                    }
                }
            }

            String langKey = "block.infinitybuttons." + blockId;
            for (Map.Entry<String, JsonObject> localeEntry : locales.entrySet()) {
                String localeFile = localeEntry.getKey();
                JsonObject localeJson = localeEntry.getValue();
                if (!localeJson.has(langKey)
                        || !localeJson.get(langKey).isJsonPrimitive()
                        || !localeJson.get(langKey).getAsJsonPrimitive().isString()
                        || localeJson.get(langKey).getAsString().isBlank()) {
                    failures.add("Missing or blank " + localeFile + " translation for " + langKey);
                }
            }
        }

        for (String itemId : allCompatItems) {
            Path itemModel = assetsRoot.resolve("models/item/" + itemId + ".json");
            if (!Files.isRegularFile(itemModel)) {
                failures.add("Missing item model: " + itemModel);
            }
        }

        try (Stream<Path> walk = Files.walk(repoRoot.resolve("src/main/resources"))) {
            List<Path> jsonFiles = walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .toList();
            for (Path file : jsonFiles) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (content.contains("\"nethersdelight:") || content.contains("#nethersdelight:")) {
                    failures.add("Legacy nethersdelight: namespace found in " + repoRoot.relativize(file));
                }
            }
        }

        assertTrue(failures.isEmpty(), () -> "Compat asset/translation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testClassloadingIsolationForOptionalMods() throws IOException {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.simibubi.create.api.contraption.BlockMovementChecks"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.soytutta.mynethersdelight.MyNethersDelight"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("biomesoplenty.core.BiomesOPlenty"));

        List<Class<?>> isolatedClasses = List.of(
                InfinityButtons.class,
                CreateCompat.class,
                CreateBlocks.class,
                CreateItems.class,
                MyNethersDelightCompat.class,
                MyNethersDelightBlocks.class,
                MyNethersDelightItems.class,
                HoglinTrophyButton.class,
                BopCompat.class,
                BopBlocks.class,
                BopItems.class
        );

        for (Class<?> clazz : isolatedClasses) {
            for (Field field : clazz.getDeclaredFields()) {
                String typeName = field.getType().getName();
                assertFalse(typeName.startsWith("com.simibubi.create")
                                || typeName.startsWith("com.soytutta.mynethersdelight")
                                || typeName.startsWith("biomesoplenty."),
                        "Field must not reference optional mod types: " + clazz.getName() + "#" + field.getName());
            }
            for (Method method : clazz.getDeclaredMethods()) {
                String returnType = method.getReturnType().getName();
                assertFalse(returnType.startsWith("com.simibubi.create")
                                || returnType.startsWith("com.soytutta.mynethersdelight")
                                || returnType.startsWith("biomesoplenty."),
                        "Return type must not reference optional mod types: " + clazz.getName() + "#" + method.getName());
                for (Class<?> paramType : method.getParameterTypes()) {
                    String paramName = paramType.getName();
                    assertFalse(paramName.startsWith("com.simibubi.create")
                                    || paramName.startsWith("com.soytutta.mynethersdelight")
                                    || paramName.startsWith("biomesoplenty."),
                            "Parameter type must not reference optional mod types: " + clazz.getName() + "#" + method.getName());
                }
            }
        }

        Path repoRoot = findRepositoryRoot();
        Path mainJava = repoRoot.resolve("src/main/java");
        List<String> importViolations = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(mainJava)) {
            List<Path> javaFiles = walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .toList();
            for (Path javaFile : javaFiles) {
                String rel = mainJava.relativize(javaFile).toString().replace('\\', '/');
                String content = Files.readString(javaFile, StandardCharsets.UTF_8);
                if (!rel.startsWith("net/larsmans/infinitybuttons/compat/create/") && content.contains("com.simibubi.create.")) {
                    importViolations.add("Create reference outside compat/create: " + rel);
                }
                if (!rel.startsWith("net/larsmans/infinitybuttons/compat/mynethersdelight/") && content.contains("com.soytutta.mynethersdelight.")) {
                    importViolations.add("My Nether's Delight reference outside compat/mynethersdelight: " + rel);
                }
                if (content.contains("biomesoplenty.")) {
                    importViolations.add("Biomes O' Plenty class reference found in: " + rel);
                }
            }
        }
        assertTrue(importViolations.isEmpty(), () -> "Isolation import violations:\n - " + String.join("\n - ", importViolations));
    }

    private static void verifyDatapackConditions(Path dataRoot, Set<String> ids, String expectedModId, List<String> failures) throws IOException {
        for (String id : ids) {
            checkModLoadedCondition(dataRoot.resolve("recipe/" + id + ".json"), expectedModId, failures);
            checkModLoadedCondition(dataRoot.resolve("advancement/recipe/redstone/" + id + ".json"), expectedModId, failures);
            checkModLoadedCondition(dataRoot.resolve("loot_table/blocks/" + id + ".json"), expectedModId, failures);
        }
    }

    private static void checkModLoadedCondition(Path file, String expectedModId, List<String> failures) throws IOException {
        if (!Files.isRegularFile(file)) {
            failures.add("Missing conditional datapack file: " + file);
            return;
        }
        JsonObject root = parseJsonObject(file);
        checkNeoForgeModLoadedCondition(file, root, expectedModId, failures);
        checkFabricModLoadedCondition(file, root, expectedModId, failures);
    }

    private static void checkNeoForgeModLoadedCondition(Path file, JsonObject root, String expectedModId, List<String> failures) {
        if (!root.has("neoforge:conditions") || !root.get("neoforge:conditions").isJsonArray()) {
            failures.add("Missing neoforge:conditions array in " + file);
            return;
        }
        JsonArray conditions = root.getAsJsonArray("neoforge:conditions");
        boolean found = false;
        for (JsonElement element : conditions) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject cond = element.getAsJsonObject();
            if (cond.has("type")
                    && cond.get("type").isJsonPrimitive()
                    && "neoforge:mod_loaded".equals(cond.get("type").getAsString())
                    && cond.has("modid")
                    && cond.get("modid").isJsonPrimitive()
                    && expectedModId.equals(cond.get("modid").getAsString())) {
                found = true;
                break;
            }
        }
        if (!found) {
            failures.add("Expected neoforge:mod_loaded condition for '" + expectedModId + "' in " + file);
        }
    }

    private static void checkFabricModLoadedCondition(Path file, JsonObject root, String expectedModId, List<String> failures) {
        if (!root.has("fabric:load_conditions") || !root.get("fabric:load_conditions").isJsonArray()) {
            failures.add("Missing fabric:load_conditions array in " + file);
            return;
        }
        JsonArray conditions = root.getAsJsonArray("fabric:load_conditions");
        boolean found = false;
        for (JsonElement element : conditions) {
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
                    if (value.isJsonPrimitive() && expectedModId.equals(value.getAsString())) {
                        found = true;
                        break;
                    }
                }
            }
            if (found) {
                break;
            }
        }
        if (!found) {
            failures.add("Expected fabric:all_mods_loaded condition for '" + expectedModId + "' in " + file);
        }
    }

    private static Set<String> blockPaths(Iterable<? extends RegistryEntry<? extends Block>> holders) {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Block> holder : holders) {
            paths.add(holder.getId().getPath());
        }
        return paths;
    }

    private static Set<String> itemPaths(Iterable<? extends RegistryEntry<? extends Item>> holders) {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Item> holder : holders) {
            paths.add(holder.getId().getPath());
        }
        return paths;
    }

    private static JsonObject parseJsonObject(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Path findRepositoryRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isDirectory(current.resolve("src/main/resources/data/infinitybuttons"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root");
    }
}
