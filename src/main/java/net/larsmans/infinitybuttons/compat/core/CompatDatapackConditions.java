package net.larsmans.infinitybuttons.compat.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CompatDatapackConditions {
    public static final String NEOFORGE_CONDITIONS_KEY = "neoforge:conditions";
    public static final String NEOFORGE_MOD_LOADED_TYPE = "neoforge:mod_loaded";
    public static final String FABRIC_CONDITIONS_KEY = "fabric:load_conditions";
    public static final String FABRIC_ALL_MODS_LOADED_TYPE = "fabric:all_mods_loaded";

    private static final Gson PRETTY_GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private CompatDatapackConditions() {
    }

    public static JsonArray neoforgeModLoadedConditions(String... modIds) {
        Objects.requireNonNull(modIds, "modIds");
        return neoforgeModLoadedConditions(Arrays.asList(modIds));
    }

    public static JsonArray neoforgeModLoadedConditions(List<String> modIds) {
        List<String> normalized = normalizeModIds(modIds);
        JsonArray conditions = new JsonArray();
        for (String modId : normalized) {
            JsonObject entry = new JsonObject();
            entry.addProperty("type", NEOFORGE_MOD_LOADED_TYPE);
            entry.addProperty("modid", modId);
            conditions.add(entry);
        }
        return conditions;
    }

    public static JsonArray fabricAllModsLoadedConditions(String... modIds) {
        Objects.requireNonNull(modIds, "modIds");
        return fabricAllModsLoadedConditions(Arrays.asList(modIds));
    }

    public static JsonArray fabricAllModsLoadedConditions(List<String> modIds) {
        List<String> normalized = normalizeModIds(modIds);
        JsonArray values = new JsonArray();
        for (String modId : normalized) {
            values.add(modId);
        }
        JsonObject entry = new JsonObject();
        entry.addProperty("condition", FABRIC_ALL_MODS_LOADED_TYPE);
        entry.add("values", values);

        JsonArray conditions = new JsonArray();
        conditions.add(entry);
        return conditions;
    }

    public static JsonObject createDualLoaderConditionHeader(String... modIds) {
        Objects.requireNonNull(modIds, "modIds");
        return createDualLoaderConditionHeader(Arrays.asList(modIds));
    }

    public static JsonObject createDualLoaderConditionHeader(List<String> modIds) {
        List<String> normalized = normalizeModIds(modIds);
        JsonObject header = new JsonObject();
        header.add(NEOFORGE_CONDITIONS_KEY, neoforgeModLoadedConditions(normalized));
        header.add(FABRIC_CONDITIONS_KEY, fabricAllModsLoadedConditions(normalized));
        return header;
    }

    public static JsonObject applyDualLoaderConditions(JsonObject target, String... modIds) {
        Objects.requireNonNull(modIds, "modIds");
        return applyDualLoaderConditions(target, Arrays.asList(modIds));
    }

    public static JsonObject applyDualLoaderConditions(JsonObject target, List<String> modIds) {
        Objects.requireNonNull(target, "target");
        JsonObject result = createDualLoaderConditionHeader(modIds);
        for (Map.Entry<String, JsonElement> entry : target.entrySet()) {
            String key = entry.getKey();
            if (NEOFORGE_CONDITIONS_KEY.equals(key) || FABRIC_CONDITIONS_KEY.equals(key)) {
                continue;
            }
            result.add(key, entry.getValue().deepCopy());
        }
        return result;
    }

    public static JsonObject createShapelessRecipeTemplate(
            List<String> requiredModIds,
            String category,
            String group,
            List<String> ingredientItems,
            String resultItemId,
            int resultCount
    ) {
        Objects.requireNonNull(ingredientItems, "ingredientItems");
        if (ingredientItems.isEmpty()) {
            throw new IllegalArgumentException("ingredientItems must not be empty");
        }
        if (resultCount <= 0) {
            throw new IllegalArgumentException("resultCount must be positive");
        }

        JsonObject recipe = createDualLoaderConditionHeader(requiredModIds);
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        if (category != null && !category.isBlank()) {
            recipe.addProperty("category", category.trim());
        }
        if (group != null && !group.isBlank()) {
            recipe.addProperty("group", group.trim());
        }

        JsonArray ingredients = new JsonArray();
        for (String itemId : ingredientItems) {
            String normalizedItem = requireNonBlank(itemId, "ingredientItem");
            JsonObject ingredient = new JsonObject();
            if (normalizedItem.startsWith("#")) {
                ingredient.addProperty("tag", normalizedItem.substring(1));
            } else {
                ingredient.addProperty("item", normalizedItem);
            }
            ingredients.add(ingredient);
        }
        recipe.add("ingredients", ingredients);

        JsonObject result = new JsonObject();
        result.addProperty("id", requireNonBlank(resultItemId, "resultItemId"));
        result.addProperty("count", resultCount);
        recipe.add("result", result);

        return recipe;
    }

    public static String toPrettyJson(JsonObject json) {
        Objects.requireNonNull(json, "json");
        return PRETTY_GSON.toJson(json) + "\n";
    }

    private static List<String> normalizeModIds(List<String> modIds) {
        Objects.requireNonNull(modIds, "modIds");
        if (modIds.isEmpty()) {
            throw new IllegalArgumentException("modIds must not be empty");
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String modId : modIds) {
            unique.add(requireNonBlank(modId, "modId"));
        }
        return new ArrayList<>(unique);
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }
}
