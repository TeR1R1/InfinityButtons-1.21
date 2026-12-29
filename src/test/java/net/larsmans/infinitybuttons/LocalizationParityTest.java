package net.larsmans.infinitybuttons;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class LocalizationParityTest {

    private static final String BASE_LOCALE_FILE = "en_us.json";
    private static final String ITEM_TAG_KEY_PREFIX = "tag.item.infinitybuttons.";
    private static final String BLOCK_KEY_PREFIX = "block." + InfinityButtons.MOD_ID + ".";
    private static final String ITEM_KEY_PREFIX = "item." + InfinityButtons.MOD_ID + ".";
    private static final Pattern FORMAT_PLACEHOLDER_PATTERN = Pattern.compile(
            "%(?:([1-9]\\d*)\\$)?(?:[-#+ 0,(]*)?(?:\\d+)?(?:\\.\\d+)?([a-zA-Z%])"
    );
    private static final Set<String> EXPECTED_TOOLTIP_KEYS = Set.of(
            "infinitybuttons.tooltip.hold_shift",
            "infinitybuttons.tooltip.sticky_copper_button",
            "infinitybuttons.tooltip.emerald_button1",
            "infinitybuttons.tooltip.emerald_button2",
            "infinitybuttons.tooltip.arrow_button",
            "infinitybuttons.tooltip.diamond_button",
            "infinitybuttons.tooltip.prismarine_button",
            "infinitybuttons.tooltip.falling_button",
            "infinitybuttons.tooltip.safe_emergency_button",
            "infinitybuttons.tooltip.doorbell_button",
            "infinitybuttons.tooltip.letter_button",
            "infinitybuttons.tooltip.lantern_button",
            "infinitybuttons.tooltip.glowshroom_button",
            "infinitybuttons.tooltip.rose_quartz_button",
            "infinitybuttons.tooltip.flesh_button",
            "infinitybuttons.tooltip.brimstone_fumarole_button",
            "infinitybuttons.tooltip.faucet_button",
            "infinitybuttons.tooltip.crank_button",
            "infinitybuttons.tooltip.hourglass_button",
            "infinitybuttons.tooltip.waystone_runic_button",
            "infinitybuttons.tooltip.deepslate_waystone_runic_button",
            "infinitybuttons.tooltip.blackstone_waystone_runic_button",
            "infinitybuttons.tooltip.end_stone_waystone_runic_button",
            "infinitybuttons.tooltip.warp_plate_lock_button",
            "infinitybuttons.tooltip.sharestone_resonance_button",
            "infinitybuttons.tooltip.portstone_resonance_button",
            "infinitybuttons.tooltip.service_bell_button",
            "infinitybuttons.tooltip.sculk_jaw_button",
            "infinitybuttons.tooltip.sculk_transmitter_button",
            "infinitybuttons.tooltip.porous_sculk_gleam_button",
            "infinitybuttons.tooltip.ancient_vase_button",
            "infinitybuttons.tooltip.lightroom_print_button",
            "infinitybuttons.tooltip.blue_aercloud_button",
            "infinitybuttons.tooltip.aether_altar_button",
            "infinitybuttons.tooltip.chest_mimic_button",
            "infinitybuttons.tooltip.exposed_lightning_rod_button",
            "infinitybuttons.tooltip.weathered_lightning_rod_button",
            "infinitybuttons.tooltip.oxidized_lightning_rod_button"
    );
    private static final Set<String> EXPECTED_UI_KEYS = Set.of(
            "infinitybuttons.actionbar.closed_safety_button",
            "itemGroup.infinitybuttons"
    );

    @Test
    void testAllLocaleFilesHaveKeyParityNonBlankValuesAndNoDuplicateKeys() throws IOException {
        Path langDir = resolveLangDirectory();
        List<Path> localeFiles = listLocaleFiles(langDir);

        assertFalse(localeFiles.isEmpty(), "Expected locale files under " + langDir);

        Map<String, ParsedLocale> parsedLocales = new LinkedHashMap<>();
        List<String> failures = new ArrayList<>();

        for (Path localeFile : localeFiles) {
            String fileName = localeFile.getFileName().toString();
            ParsedLocale parsed = parseLocaleFile(localeFile, failures);
            parsedLocales.put(fileName, parsed);
        }

        ParsedLocale baseLocale = parsedLocales.get(BASE_LOCALE_FILE);
        assertTrue(baseLocale != null, "Missing base locale file " + BASE_LOCALE_FILE + " in " + langDir);
        assertTrue(parsedLocales.size() > 1, "Expected additional locale files alongside " + BASE_LOCALE_FILE);

        Set<String> baseKeys = baseLocale.keys();
        assertFalse(baseKeys.isEmpty(), "Expected " + BASE_LOCALE_FILE + " to contain translation keys");

        for (Map.Entry<String, ParsedLocale> entry : parsedLocales.entrySet()) {
            String fileName = entry.getKey();
            if (BASE_LOCALE_FILE.equals(fileName)) {
                continue;
            }
            Set<String> localeKeys = entry.getValue().keys();

            Set<String> missingKeys = new TreeSet<>(baseKeys);
            missingKeys.removeAll(localeKeys);
            if (!missingKeys.isEmpty()) {
                failures.add(fileName + " is missing " + missingKeys.size() + " key(s) from " + BASE_LOCALE_FILE
                        + ": " + String.join(", ", missingKeys));
            }

            Set<String> extraKeys = new TreeSet<>(localeKeys);
            extraKeys.removeAll(baseKeys);
            if (!extraKeys.isEmpty()) {
                failures.add(fileName + " has " + extraKeys.size() + " extra key(s) not in " + BASE_LOCALE_FILE
                        + ": " + String.join(", ", extraKeys));
            }

            validatePlaceholderParity(fileName, baseLocale.entries(), entry.getValue().entries(), failures);
        }

        assertTrue(failures.isEmpty(), () -> "Localization parity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testAllItemTagsHaveTranslationKeysInBaseLocale() throws IOException {
        Path langDir = resolveLangDirectory();
        Path itemTagsDir = resolveItemTagsDirectory();
        List<Path> itemTagFiles = listJsonFiles(itemTagsDir);

        assertFalse(itemTagFiles.isEmpty(), "Expected item tag files under " + itemTagsDir);

        List<String> parseFailures = new ArrayList<>();
        ParsedLocale baseLocale = parseLocaleFile(langDir.resolve(BASE_LOCALE_FILE), parseFailures);
        assertTrue(parseFailures.isEmpty(),
                () -> "Failed to parse " + BASE_LOCALE_FILE + ":\n - " + String.join("\n - ", parseFailures));

        Set<String> baseKeys = baseLocale.keys();
        List<String> missingTagKeys = new ArrayList<>();

        for (Path tagFile : itemTagFiles) {
            String fileName = tagFile.getFileName().toString();
            String tagName = fileName.substring(0, fileName.length() - ".json".length());
            String expectedKey = ITEM_TAG_KEY_PREFIX + tagName;
            if (!baseKeys.contains(expectedKey)) {
                missingTagKeys.add(expectedKey + " (from " + fileName + ")");
            }
        }

        assertTrue(missingTagKeys.isEmpty(),
                () -> BASE_LOCALE_FILE + " is missing item tag translation key(s):\n - "
                        + String.join("\n - ", missingTagKeys));
    }

    @Test
    void testBaseLocaleCoversRegisteredBlocksStandaloneItemsAndSoundSubtitles() throws IOException {
        Path langDir = resolveLangDirectory();
        List<String> parseFailures = new ArrayList<>();
        ParsedLocale baseLocale = parseLocaleFile(langDir.resolve(BASE_LOCALE_FILE), parseFailures);
        assertTrue(parseFailures.isEmpty(),
                () -> "Failed to parse " + BASE_LOCALE_FILE + ":\n - " + String.join("\n - ", parseFailures));

        Set<String> registeredBlocks = TestBlockFactory.collectAllRegisteredBlockPaths();
        Set<String> registeredItems = TestBlockFactory.collectAllRegisteredItemPaths();
        Set<String> loaderExemptIds = TestBlockFactory.collectLoaderExemptBlockAndItemPaths();
        assertFalse(registeredBlocks.isEmpty(), "Expected registered blocks");
        assertFalse(registeredItems.isEmpty(), "Expected registered items");

        Path soundsJsonPath = langDir.getParent().resolve("sounds.json");
        assertTrue(Files.isRegularFile(soundsJsonPath), "Expected sounds.json at " + soundsJsonPath);
        Set<String> soundSubtitles = collectSoundSubtitleKeys(
                JsonParser.parseString(Files.readString(soundsJsonPath, StandardCharsets.UTF_8)).getAsJsonObject()
        );
        assertFalse(soundSubtitles.isEmpty(), "Expected subtitle keys in sounds.json");

        Set<String> advancementKeys = collectAdvancementTranslationKeys(resolveAdvancementsDirectory());
        assertEquals(16, advancementKeys.size(), "Expected 16 advancement title/description translation keys");
        assertEquals(38, EXPECTED_TOOLTIP_KEYS.size(), "Expected 38 tooltip translation keys");

        Set<String> requiredUiKeys = new TreeSet<>();
        requiredUiKeys.addAll(advancementKeys);
        requiredUiKeys.addAll(EXPECTED_TOOLTIP_KEYS);
        requiredUiKeys.addAll(RecipeViewerInfoHelper.getAllTranslationKeys());
        requiredUiKeys.addAll(EXPECTED_UI_KEYS);

        List<String> failures = validateBaseLocaleCoverage(
                baseLocale.keys(),
                registeredBlocks,
                registeredItems,
                soundSubtitles,
                requiredUiKeys,
                loaderExemptIds
        );
        assertTrue(failures.isEmpty(),
                () -> BASE_LOCALE_FILE + " coverage failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testBaseLocaleCoverageValidatorDetectsMissingBlocksStandaloneItemsSubtitlesUiKeysAndOrphans() {
        Set<String> baseKeys = Set.of(
                "block.infinitybuttons.present_button",
                "block.infinitybuttons.orphan_button",
                "block.infinitybuttons.exempt_tf_button",
                "item.infinitybuttons.present_widget",
                "item.infinitybuttons.orphan_widget",
                "infinitybuttons.subtitle.present",
                "advancement.infinitybuttons.root",
                "infinitybuttons.tooltip.hold_shift",
                "infinitybuttons.info.copper_buttons",
                "infinitybuttons.actionbar.closed_safety_button",
                "itemGroup.infinitybuttons"
        );
        Set<String> cleanBaseKeys = Set.of(
                "block.infinitybuttons.present_button",
                "block.infinitybuttons.exempt_tf_button",
                "item.infinitybuttons.present_widget",
                "infinitybuttons.subtitle.present",
                "advancement.infinitybuttons.root",
                "infinitybuttons.tooltip.hold_shift",
                "infinitybuttons.info.copper_buttons",
                "infinitybuttons.actionbar.closed_safety_button",
                "itemGroup.infinitybuttons"
        );
        Set<String> requiredUiKeys = Set.of(
                "advancement.infinitybuttons.root",
                "infinitybuttons.tooltip.hold_shift",
                "infinitybuttons.info.copper_buttons",
                "infinitybuttons.actionbar.closed_safety_button",
                "itemGroup.infinitybuttons"
        );
        List<String> validFailures = validateBaseLocaleCoverage(
                cleanBaseKeys,
                Set.of("present_button"),
                Set.of("present_button", "present_widget"),
                Set.of("infinitybuttons.subtitle.present"),
                requiredUiKeys,
                Set.of("exempt_tf_button")
        );
        assertTrue(validFailures.isEmpty(), () -> "Expected no coverage errors, got: " + validFailures);

        List<String> invalidFailures = validateBaseLocaleCoverage(
                baseKeys,
                Set.of("present_button", "missing_button"),
                Set.of("present_button", "present_widget", "missing_widget"),
                Set.of("infinitybuttons.subtitle.present", "infinitybuttons.subtitle.missing"),
                Set.of(
                        "advancement.infinitybuttons.root",
                        "advancement.infinitybuttons.missing_adv",
                        "infinitybuttons.tooltip.missing_tip"
                ),
                Set.of("exempt_tf_button")
        );
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("block.infinitybuttons.missing_button")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("item.infinitybuttons.missing_widget")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("infinitybuttons.subtitle.missing")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("advancement.infinitybuttons.missing_adv")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("infinitybuttons.tooltip.missing_tip")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("block.infinitybuttons.orphan_button")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("item.infinitybuttons.orphan_widget")));
        assertFalse(invalidFailures.stream().anyMatch(msg -> msg.contains("exempt_tf_button")));
    }

    @Test
    void testPlaceholderParityValidatorDetectsMismatchesAndAllowsReorderedPositionalArgs() {
        Map<String, String> base = Map.of(
                "msg.plain", "100%% ready",
                "msg.order", "Press %s for %d ticks",
                "msg.type", "Count: %d",
                "msg.missing", "Uses %1$s and %2$d"
        );
        Map<String, String> validTranslation = Map.of(
                "msg.plain", "100%% 准备就绪",
                "msg.order", "%2$d 刻内按下 %1$s",
                "msg.type", "数量: %1$d",
                "msg.missing", "使用 %2$d 和 %1$s"
        );
        List<String> validFailures = new ArrayList<>();
        validatePlaceholderParity("zh_cn.json", base, validTranslation, validFailures);
        assertTrue(validFailures.isEmpty(), () -> "Expected valid placeholder parity, got: " + validFailures);

        Map<String, String> invalidTranslation = Map.of(
                "msg.plain", "100%s broken",
                "msg.order", "Press %s for %s ticks",
                "msg.type", "Count: %s",
                "msg.missing", "Uses %1$s only"
        );
        List<String> invalidFailures = new ArrayList<>();
        validatePlaceholderParity("de_de.json", base, invalidTranslation, invalidFailures);
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("msg.plain")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("msg.order")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("msg.type")));
        assertTrue(invalidFailures.stream().anyMatch(msg -> msg.contains("msg.missing")));
    }

    @Test
    void testLocaleParserRejectsLeadingAndTrailingWhitespace(@TempDir Path tempDir) throws IOException {
        Path fixture = tempDir.resolve("fixture.json");
        Files.writeString(fixture, """
                {
                  "block.infinitybuttons.clean": "Tuff Button",
                  "block.infinitybuttons.leading": " Tuff Button",
                  "block.infinitybuttons.trailing": "Tuff Button "
                }
                """, StandardCharsets.UTF_8);

        List<String> failures = new ArrayList<>();
        parseLocaleFile(fixture, failures);
        assertEquals(2, failures.size(), () -> "Expected 2 whitespace failures, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("block.infinitybuttons.leading")));
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("block.infinitybuttons.trailing")));
    }

    static List<String> validateBaseLocaleCoverage(
            Set<String> baseLocaleKeys,
            Set<String> registeredBlocks,
            Set<String> registeredItems,
            Set<String> soundSubtitleKeys
    ) {
        return validateBaseLocaleCoverage(
                baseLocaleKeys,
                registeredBlocks,
                registeredItems,
                soundSubtitleKeys,
                Set.of(),
                Set.of()
        );
    }

    static List<String> validateBaseLocaleCoverage(
            Set<String> baseLocaleKeys,
            Set<String> registeredBlocks,
            Set<String> registeredItems,
            Set<String> soundSubtitleKeys,
            Set<String> requiredUiKeys,
            Set<String> loaderExemptIds
    ) {
        List<String> failures = new ArrayList<>();
        for (String blockId : new TreeSet<>(registeredBlocks)) {
            String expectedKey = BLOCK_KEY_PREFIX + blockId;
            if (!baseLocaleKeys.contains(expectedKey)) {
                failures.add("Missing block translation key in " + BASE_LOCALE_FILE + ": " + expectedKey);
            }
        }
        for (String itemId : new TreeSet<>(registeredItems)) {
            if (registeredBlocks.contains(itemId)) {
                continue;
            }
            String expectedKey = ITEM_KEY_PREFIX + itemId;
            if (!baseLocaleKeys.contains(expectedKey)) {
                failures.add("Missing standalone item translation key in " + BASE_LOCALE_FILE + ": " + expectedKey);
            }
        }
        for (String subtitleKey : new TreeSet<>(soundSubtitleKeys)) {
            if (!baseLocaleKeys.contains(subtitleKey)) {
                failures.add("Missing sound subtitle translation key in " + BASE_LOCALE_FILE + ": " + subtitleKey);
            }
        }
        for (String uiKey : new TreeSet<>(requiredUiKeys)) {
            if (!baseLocaleKeys.contains(uiKey)) {
                failures.add("Missing UI/advancement translation key in " + BASE_LOCALE_FILE + ": " + uiKey);
            }
        }
        for (String key : new TreeSet<>(baseLocaleKeys)) {
            if (key.startsWith(BLOCK_KEY_PREFIX)) {
                String blockId = key.substring(BLOCK_KEY_PREFIX.length());
                if (!registeredBlocks.contains(blockId) && !loaderExemptIds.contains(blockId)) {
                    failures.add("Orphan block translation key in " + BASE_LOCALE_FILE + ": " + key);
                }
            } else if (key.startsWith(ITEM_KEY_PREFIX)) {
                String itemId = key.substring(ITEM_KEY_PREFIX.length());
                boolean isStandaloneItem = registeredItems.contains(itemId) && !registeredBlocks.contains(itemId);
                if (!isStandaloneItem && !loaderExemptIds.contains(itemId)) {
                    failures.add("Orphan item translation key in " + BASE_LOCALE_FILE + ": " + key);
                }
            }
        }
        return failures;
    }

    static void validatePlaceholderParity(
            String localeFileName,
            Map<String, String> baseEntries,
            Map<String, String> localeEntries,
            List<String> failures
    ) {
        for (Map.Entry<String, String> entry : baseEntries.entrySet()) {
            String key = entry.getKey();
            String translated = localeEntries.get(key);
            if (translated == null) {
                continue;
            }
            Map<Integer, String> baseSig = extractPlaceholderSignature(entry.getValue());
            Map<Integer, String> localeSig = extractPlaceholderSignature(translated);
            if (!baseSig.equals(localeSig)) {
                failures.add("Placeholder mismatch in " + localeFileName + " for key '" + key
                        + "': expected " + baseSig + " (from " + BASE_LOCALE_FILE + ") but found " + localeSig);
            }
        }
    }

    static Map<Integer, String> extractPlaceholderSignature(String text) {
        Map<Integer, String> signature = new TreeMap<>();
        Matcher matcher = FORMAT_PLACEHOLDER_PATTERN.matcher(text);
        int sequentialIndex = 1;
        while (matcher.find()) {
            String conversion = matcher.group(2);
            if ("%".equals(conversion)) {
                continue;
            }
            String explicitIndex = matcher.group(1);
            int argIndex = explicitIndex != null ? Integer.parseInt(explicitIndex) : sequentialIndex++;
            String normalizedType = conversion.toLowerCase(java.util.Locale.ROOT);
            String previous = signature.putIfAbsent(argIndex, normalizedType);
            if (previous != null && !previous.equals(normalizedType)) {
                signature.put(argIndex, previous + "|" + normalizedType);
            }
        }
        return signature;
    }

    private static Set<String> collectAdvancementTranslationKeys(Path advancementsDir) throws IOException {
        Set<String> keys = new TreeSet<>();
        try (Stream<Path> stream = Files.walk(advancementsDir)) {
            List<Path> jsonFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();
            for (Path file : jsonFiles) {
                JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8))
                        .getAsJsonObject();
                if (!root.has("display") || !root.get("display").isJsonObject()) {
                    continue;
                }
                JsonObject display = root.getAsJsonObject("display");
                extractTranslateKey(display.get("title"), keys);
                extractTranslateKey(display.get("description"), keys);
            }
        }
        return keys;
    }

    private static void extractTranslateKey(JsonElement element, Set<String> out) {
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonElement translate = element.getAsJsonObject().get("translate");
        if (translate != null && translate.isJsonPrimitive() && translate.getAsJsonPrimitive().isString()) {
            out.add(translate.getAsString());
        }
    }

    private static Set<String> collectSoundSubtitleKeys(JsonObject soundsJson) {
        Set<String> subtitles = new TreeSet<>();
        for (Map.Entry<String, JsonElement> entry : soundsJson.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject def = entry.getValue().getAsJsonObject();
            JsonElement subtitleElem = def.get("subtitle");
            if (subtitleElem != null && subtitleElem.isJsonPrimitive() && subtitleElem.getAsJsonPrimitive().isString()) {
                subtitles.add(subtitleElem.getAsString());
            }
        }
        return subtitles;
    }

    static Path resolveLangDirectory() {
        return resolveResourceDirectory("src/main/resources/assets/infinitybuttons/lang");
    }

    static Path resolveItemTagsDirectory() {
        return resolveResourceDirectory("src/main/resources/data/infinitybuttons/tags/item");
    }

    static Path resolveAdvancementsDirectory() {
        return resolveResourceDirectory("src/main/resources/data/infinitybuttons/advancement");
    }

    private static Path resolveResourceDirectory(String relativePath) {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve(relativePath);
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate " + relativePath + " from "
                + Path.of("").toAbsolutePath());
    }

    static List<Path> listLocaleFiles(Path langDir) throws IOException {
        return listJsonFiles(langDir);
    }

    private static List<Path> listJsonFiles(Path dir) throws IOException {
        try (Stream<Path> stream = Files.list(dir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        }
    }

    static Map<String, JsonObject> loadAllLocaleFiles(Path langDir) throws IOException {
        Map<String, JsonObject> locales = new TreeMap<>();
        for (Path localeFile : listLocaleFiles(langDir)) {
            try (Reader reader = Files.newBufferedReader(localeFile, StandardCharsets.UTF_8)) {
                locales.put(localeFile.getFileName().toString(), JsonParser.parseReader(reader).getAsJsonObject());
            }
        }
        return locales;
    }

    private static ParsedLocale parseLocaleFile(Path localeFile, List<String> failures) throws IOException {
        String fileName = localeFile.getFileName().toString();
        Set<String> keys = new TreeSet<>();
        Map<String, String> entries = new TreeMap<>();

        try (Reader fileReader = Files.newBufferedReader(localeFile, StandardCharsets.UTF_8);
             JsonReader jsonReader = new JsonReader(fileReader)) {
            if (jsonReader.peek() != JsonToken.BEGIN_OBJECT) {
                failures.add(fileName + " must have a top-level JSON object");
                return new ParsedLocale(keys, entries);
            }
            jsonReader.beginObject();
            while (jsonReader.hasNext()) {
                String key = jsonReader.nextName();
                if (!keys.add(key)) {
                    failures.add("Duplicate key in " + fileName + ": " + key);
                }
                if (jsonReader.peek() != JsonToken.STRING) {
                    failures.add("Non-string value in " + fileName + " for key " + key + " (token=" + jsonReader.peek() + ")");
                    jsonReader.skipValue();
                } else {
                    String value = jsonReader.nextString();
                    if (value.isBlank()) {
                        failures.add("Blank translation value in " + fileName + " for key " + key);
                    } else if (!value.equals(value.strip())) {
                        failures.add("Leading or trailing whitespace in " + fileName + " for key " + key);
                    }
                    entries.put(key, value);
                }
            }
            jsonReader.endObject();
            if (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                failures.add("Unexpected trailing content in " + fileName);
            }
        }

        return new ParsedLocale(keys, entries);
    }

    private record ParsedLocale(Set<String> keys, Map<String, String> entries) {
    }
}
