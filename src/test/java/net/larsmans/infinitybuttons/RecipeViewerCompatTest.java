package net.larsmans.infinitybuttons;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

        assertEquals(15, itemTagFiles.size(), "Expected 15 item tags in data/infinitybuttons/tags/item/");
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
