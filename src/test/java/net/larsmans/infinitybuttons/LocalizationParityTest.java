package net.larsmans.infinitybuttons;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import org.junit.jupiter.api.Test;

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
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalizationParityTest {

    private static final String BASE_LOCALE_FILE = "en_us.json";
    private static final String ITEM_TAG_KEY_PREFIX = "tag.item.infinitybuttons.";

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

    static Path resolveLangDirectory() {
        return resolveResourceDirectory("src/main/resources/assets/infinitybuttons/lang");
    }

    static Path resolveItemTagsDirectory() {
        return resolveResourceDirectory("src/main/resources/data/infinitybuttons/tags/item");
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

        try (Reader fileReader = Files.newBufferedReader(localeFile, StandardCharsets.UTF_8);
             JsonReader jsonReader = new JsonReader(fileReader)) {
            if (jsonReader.peek() != JsonToken.BEGIN_OBJECT) {
                failures.add(fileName + " must have a top-level JSON object");
                return new ParsedLocale(keys);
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
                    }
                }
            }
            jsonReader.endObject();
            if (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                failures.add("Unexpected trailing content in " + fileName);
            }
        }

        return new ParsedLocale(keys);
    }

    private record ParsedLocale(Set<String> keys) {
    }
}
