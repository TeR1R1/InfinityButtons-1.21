package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTestRegistrationParityTest {

    private static final int DEFAULT_TIMEOUT_TICKS = 100;
    private static final String FABRIC_ENTRYPOINT_CLASS =
            "net.larsmans.infinitybuttons.gametest.FabricInfinityButtonsGameTests";
    private static final String FABRIC_WRAPPER_FILE = "FabricInfinityButtonsGameTests.java";
    private static final String REGISTRAR_SUPPORT_FILE = "GameTestRegistrarSupport.java";

    private static final Pattern STONECUTTER_DIRECTIVE = Pattern.compile(
            "^(\\s*)(?:(?:/\\*|/\\^|\\*/|\\^/)\\s*)?//\\?(?:\\s*(if)\\s+(.+?)\\s*\\{|\\}\\s*(elif)\\s+(.+?)\\s*\\{|\\}\\s*(else)\\s*\\{|\\})\\s*$"
    );
    private static final Pattern PUBLIC_STATIC_GAMETEST_METHOD = Pattern.compile(
            "public\\s+static\\s+void\\s+(\\w+)\\s*\\(\\s*GameTestHelper\\s+\\w+\\s*\\)"
    );
    private static final Pattern GAMETEST_ANNOTATION_AND_STATIC_METHOD = Pattern.compile(
            "@GameTest(?:\\(([^)]*)\\))?\\s*public\\s+static\\s+void\\s+(\\w+)\\s*\\(\\s*GameTestHelper\\s+\\w+\\s*\\)",
            Pattern.DOTALL
    );
    private static final Pattern FABRIC_WRAPPER_METHOD = Pattern.compile(
            "@GameTest(?:\\(([^)]*)\\))?\\s*public\\s+void\\s+(\\w+)\\s*\\(\\s*GameTestHelper\\s+(\\w+)\\s*\\)\\s*\\{\\s*(\\w+)\\.(\\w+)\\(\\3\\)\\s*;\\s*\\}",
            Pattern.DOTALL
    );
    private static final Pattern TIMEOUT_TICKS_ARG = Pattern.compile("\\btimeoutTicks\\s*=\\s*(\\d+)");
    private static final Pattern MAX_TICKS_ARG = Pattern.compile("\\bmaxTicks\\s*=\\s*(\\d+)");
    private static final Pattern NEOFORGE_GAMETEST_HOLDER = Pattern.compile(
            "@GameTestHolder\\s*\\(\\s*InfinityButtons\\.MOD_ID\\s*\\)"
    );
    private static final Pattern NEOFORGE_PREFIX_TEMPLATE_FALSE = Pattern.compile(
            "@PrefixGameTestTemplate\\s*\\(\\s*false\\s*\\)"
    );
    private static final Pattern NEOFORGE_EMPTY_TEMPLATE_ARG = Pattern.compile(
            "\\btemplate\\s*=\\s*\"empty\""
    );
    private static final Pattern FABRIC_EMPTY_TEMPLATE_ARG = Pattern.compile(
            "\\btemplate\\s*=\\s*FabricGameTest\\.EMPTY_STRUCTURE\\b"
    );
    private static final Pattern TEMPLATE_ARG_ANY = Pattern.compile(
            "\\btemplate\\s*="
    );
    private static final Pattern FABRIC_GE_1215_STRUCTURE_ARG = Pattern.compile(
            "\\bstructure\\s*=\\s*(\"[^\"]+\"|[^,)\\s]+)"
    );
    private static final Set<String> ALLOWED_FABRIC_GE_1215_EMPTY_STRUCTURES = Set.of(
            "\"fabric-gametest-api-v1:empty\"",
            "\"infinitybuttons:empty\""
    );
    private static final Pattern REGISTER_TEST_FUNCTIONS_BINDING = Pattern.compile(
            "@SubscribeEvent\\s+public\\s+static\\s+void\\s+registerTestFunctions\\s*\\(\\s*RegisterEvent\\s+(\\w+)\\s*\\)"
                    + "\\s*\\{[^}]*GameTestRegistrarSupport\\.registerTestFunctions\\s*\\(\\s*\\1\\s*,\\s*\\w+\\s*\\)\\s*;[^}]*\\}",
            Pattern.DOTALL
    );
    private static final Pattern REGISTER_GAME_TESTS_BINDING = Pattern.compile(
            "@SubscribeEvent\\s+public\\s+static\\s+void\\s+registerGameTests\\s*\\(\\s*RegisterGameTestsEvent\\s+(\\w+)\\s*\\)"
                    + "\\s*\\{[^}]*GameTestRegistrarSupport\\.registerGameTests\\s*\\(\\s*\\1\\s*,",
            Pattern.DOTALL
    );
    private static final Pattern INT_CONSTANT = Pattern.compile(
            "\\bstatic\\s+final\\s+int\\s+(\\w+)\\s*=\\s*(\\d+)\\s*;"
    );
    private static final Pattern REGISTRAR_TEST_CALL = Pattern.compile(
            "GameTestRegistrarSupport\\.test\\(\\s*\"([^\"]+)\"\\s*,\\s*(\\w+)\\s*::\\s*(\\w+)\\s*\\)",
            Pattern.DOTALL
    );
    private static final Pattern REGISTER_GAME_TESTS_CALL = Pattern.compile(
            "GameTestRegistrarSupport\\.registerGameTests\\(\\s*[^,]+,\\s*\"[^\"]+\"\\s*,\\s*([^,]+?)\\s*,\\s*\\w+\\s*\\)",
            Pattern.DOTALL
    );
    private static final Pattern BUILD_GRADLE_NEOFORGE_COUNT = Pattern.compile(
            "\\bdef\\s+expectedNeoForgeModGameTestCount\\s*=\\s*(\\d+)"
    );
    private static final Pattern BUILD_GRADLE_FABRIC_COUNT = Pattern.compile(
            "\\bdef\\s+expectedFabricModGameTestCount\\s*=\\s*(\\d+)"
    );

    @Test
    void testAllFourRegistrationSurfacesHaveExactMethodAndTimeoutParity() throws IOException {
        Path repoRoot = resolveRepoRoot();
        Path gametestDir = repoRoot.resolve("src/gametest/java/net/larsmans/infinitybuttons/gametest");
        Map<String, String> rawSources = loadJavaSources(gametestDir);
        assertFalse(rawSources.isEmpty(), "Expected GameTest sources under " + gametestDir);

        Path emptyStructure = repoRoot.resolve("src/gametest/resources/data/infinitybuttons/structure/empty.nbt");
        assertTrue(Files.isRegularFile(emptyStructure), "Missing GameTest empty structure file: " + emptyStructure);

        ExpectedCounts expectedCounts = parseExpectedCounts(repoRoot.resolve("build.gradle"));
        List<String> failures = verifyRegistrationParity(rawSources, expectedCounts);
        assertTrue(failures.isEmpty(),
                () -> "GameTest registration parity failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testFabricGametestEntrypointIsDeclaredAndPresent() throws IOException {
        Path repoRoot = resolveRepoRoot();
        Path fabricModJson = repoRoot.resolve("src/gametest/resources/fabric.mod.json");
        assertTrue(Files.isRegularFile(fabricModJson), "Missing " + fabricModJson);

        JsonObject root;
        try (Reader reader = Files.newBufferedReader(fabricModJson, StandardCharsets.UTF_8)) {
            root = JsonParser.parseReader(reader).getAsJsonObject();
        }

        assertTrue(root.has("entrypoints") && root.get("entrypoints").isJsonObject(),
                "fabric.mod.json must declare an entrypoints object");
        JsonObject entrypoints = root.getAsJsonObject("entrypoints");
        assertTrue(entrypoints.has("fabric-gametest") && entrypoints.get("fabric-gametest").isJsonArray(),
                "fabric.mod.json must declare entrypoints.fabric-gametest array");

        JsonArray gametestEntrypoints = entrypoints.getAsJsonArray("fabric-gametest");
        List<String> declaredClasses = new ArrayList<>();
        for (JsonElement element : gametestEntrypoints) {
            declaredClasses.add(element.getAsString());
        }
        assertTrue(declaredClasses.contains(FABRIC_ENTRYPOINT_CLASS),
                "Expected fabric-gametest entrypoint " + FABRIC_ENTRYPOINT_CLASS + ", found " + declaredClasses);

        Path expectedSource = repoRoot.resolve("src/gametest/java")
                .resolve(FABRIC_ENTRYPOINT_CLASS.replace('.', '/') + ".java");
        assertTrue(Files.isRegularFile(expectedSource),
                "Declared fabric-gametest entrypoint source does not exist: " + expectedSource);
    }

    @Test
    void testStonecutterPreprocessorHandlesNestedBlockCommentsInBothOrientations() {
        String neoforgeActiveSource = """
                //? if fabric {
                /*//? if >=1.21.5 {
                /^@GameTest(maxTicks = 200)
                ^///?} else {
                @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
                //?}
                public void sample(GameTestHelper helper) {
                    SampleGameTests.sample(helper);
                }
                *///?} else {
                public final class Stub {}
                //?}
                """;

        String fabric1211 = evaluateStonecutter(neoforgeActiveSource, Target.FABRIC_LT_1215);
        assertTrue(fabric1211.contains("timeoutTicks = 200"), fabric1211);
        assertFalse(fabric1211.contains("maxTicks = 200"), fabric1211);
        assertFalse(fabric1211.contains("class Stub"), fabric1211);

        String fabric1215 = evaluateStonecutter(neoforgeActiveSource, Target.FABRIC_GE_1215);
        assertTrue(fabric1215.contains("maxTicks = 200"), fabric1215);
        assertFalse(fabric1215.contains("timeoutTicks = 200"), fabric1215);
        assertFalse(fabric1215.contains("class Stub"), fabric1215);

        String neoforge1211 = evaluateStonecutter(neoforgeActiveSource, Target.NEOFORGE_LT_1215);
        assertTrue(neoforge1211.contains("class Stub"), neoforge1211);
        assertFalse(neoforge1211.contains("SampleGameTests.sample"), neoforge1211);

        String fabric1215ActiveSource = """
                //? if fabric {
                //? if >=1.21.5 {
                @GameTest(maxTicks = 200)
                //?} else {
                /*@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
                *///?}
                public void sample(GameTestHelper helper) {
                    SampleGameTests.sample(helper);
                }
                //?} else {
                /*public final class Stub {}
                *///?}
                """;

        assertTrue(evaluateStonecutter(fabric1215ActiveSource, Target.FABRIC_LT_1215).contains("timeoutTicks = 200"));
        assertTrue(evaluateStonecutter(fabric1215ActiveSource, Target.FABRIC_GE_1215).contains("maxTicks = 200"));
        assertTrue(evaluateStonecutter(fabric1215ActiveSource, Target.NEOFORGE_GE_1215).contains("class Stub"));
    }

    @Test
    void testNegativeParserDetectsMissingRegistration() {
        Map<String, String> sources = createMinimalValidSources();
        assertTrue(verifyRegistrationParity(sources, new ExpectedCounts(2, 2)).isEmpty(),
                "Minimal valid fixture should have zero parity failures");

        String originalFabric = sources.get(FABRIC_WRAPPER_FILE);
        String mutatedFabric = originalFabric.replace(
                "    public void beta(GameTestHelper helper) {\n        SampleGameTests.beta(helper);\n    }\n",
                ""
        );
        assertFalse(originalFabric.equals(mutatedFabric), "Test fixture mutation must modify Fabric wrapper");
        sources.put(FABRIC_WRAPPER_FILE, mutatedFabric);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when Fabric omits a registration");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTests.beta")),
                "Expected failure message to name missing method SampleGameTests.beta, got: " + failures);
    }

    @Test
    void testNegativeParserDetectsTimeoutDrift() {
        Map<String, String> sources = createMinimalValidSources();
        sources.put(FABRIC_WRAPPER_FILE, sources.get(FABRIC_WRAPPER_FILE).replace(
                "@GameTest(maxTicks = 200)",
                "@GameTest(maxTicks = 150)"
        ));

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when timeout budgets diverge");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTests.beta") && msg.contains("150")),
                "Expected failure message to report timeout mismatch for SampleGameTests.beta, got: " + failures);
    }

    @Test
    void testNegativeParserDetectsDuplicateRegistrationAndExpectedCountMismatch() {
        Map<String, String> sources = createMinimalValidSources();
        sources.put("SampleGameTestsRegistrar.java", sources.get("SampleGameTestsRegistrar.java").replace(
                "SampleGameTests::beta",
                "SampleGameTests::alpha"
        ));

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(3, 2));
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("Duplicate")),
                "Expected duplicate registration error, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("expectedNeoForgeModGameTestCount")),
                "Expected expectedNeoForgeModGameTestCount mismatch error, got: " + failures);
    }

    @Test
    void testNegativeParserRejectsMissingExpectedCountsInBuildGradle() {
        assertThrows(IllegalStateException.class, () -> parseExpectedCountsFromText("plugins { id 'java' }\n"));
    }

    @Test
    void testNegativeParserDetectsMissingNeoForgeGameTestHolder() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get("SampleGameTests.java");
        String mutated = original.replace("@GameTestHolder(InfinityButtons.MOD_ID)\n", "");
        assertFalse(original.equals(mutated), "Test fixture mutation must remove @GameTestHolder");
        sources.put("SampleGameTests.java", mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when @GameTestHolder is missing");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTests")
                        && msg.contains("@GameTestHolder(InfinityButtons.MOD_ID)")),
                "Expected failure message to report missing @GameTestHolder(InfinityButtons.MOD_ID), got: " + failures);
    }

    @Test
    void testNegativeParserDetectsMissingNeoForgePrefixGameTestTemplate() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get("SampleGameTests.java");
        String mutated = original.replace("@PrefixGameTestTemplate(false)\n", "");
        assertFalse(original.equals(mutated), "Test fixture mutation must remove @PrefixGameTestTemplate");
        sources.put("SampleGameTests.java", mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when @PrefixGameTestTemplate(false) is missing");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTests")
                        && msg.contains("@PrefixGameTestTemplate(false)")),
                "Expected failure message to report missing @PrefixGameTestTemplate(false), got: " + failures);
    }

    @Test
    void testNegativeParserDetectsMissingNeoForgeEmptyTemplate() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get("SampleGameTests.java");
        String mutated = original.replace(
                "@GameTest(template = \"empty\", timeoutTicks = 200)",
                "@GameTest(timeoutTicks = 200)"
        );
        assertFalse(original.equals(mutated), "Test fixture mutation must remove NeoForge template = \"empty\"");
        sources.put("SampleGameTests.java", mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when NeoForge template = \"empty\" is missing");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTests.beta")
                        && msg.contains("template = \"empty\"")),
                "Expected failure message to report missing NeoForge template = \"empty\", got: " + failures);
    }

    @Test
    void testNegativeParserDetectsMissingFabricEmptyStructureTemplate() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get(FABRIC_WRAPPER_FILE);
        String mutated = original.replace(
                "@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)",
                "@GameTest(timeoutTicks = 200)"
        );
        assertFalse(original.equals(mutated),
                "Test fixture mutation must remove Fabric template = FabricGameTest.EMPTY_STRUCTURE");
        sources.put(FABRIC_WRAPPER_FILE, mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(),
                "Expected parity failure when Fabric template = FabricGameTest.EMPTY_STRUCTURE is missing");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTests.beta")
                        && msg.contains("FabricGameTest.EMPTY_STRUCTURE")),
                "Expected failure message to report missing Fabric EMPTY_STRUCTURE template, got: " + failures);
    }

    @Test
    void testNegativeParserDetectsGe1215OnlyMethodDrift() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get("SampleGameTests.java");
        String mutated = original.replace(
                "    //? if neoforge && <1.21.5 {\n    @GameTest(template = \"empty\", timeoutTicks = 200)\n    //?}\n    public static void beta(GameTestHelper helper) {\n    }\n}",
                "    //? if neoforge && <1.21.5 {\n    @GameTest(template = \"empty\", timeoutTicks = 200)\n    //?}\n    public static void beta(GameTestHelper helper) {\n    }\n\n"
                        + "    //? if >=1.21.5 {\n    /*public static void gammaGeOnly(GameTestHelper helper) {\n    }\n    *///?}\n}"
        );
        assertFalse(original.equals(mutated), "Test fixture mutation must add >=1.21.5-only method");
        sources.put("SampleGameTests.java", mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("NeoForge >=1.21.5")
                        && msg.contains("SampleGameTests.gammaGeOnly")),
                "Expected NeoForge >=1.21.5 missing registration for SampleGameTests.gammaGeOnly, got: " + failures);
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("Fabric >=1.21.5")
                        && msg.contains("SampleGameTests.gammaGeOnly")),
                "Expected Fabric >=1.21.5 missing registration for SampleGameTests.gammaGeOnly, got: " + failures);
    }

    @Test
    void testNegativeParserDetectsMissingRegisterTestFunctionsBinding() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get("SampleGameTestsRegistrar.java");
        String mutated = original.replace(
                "    @SubscribeEvent\n    public static void registerTestFunctions(RegisterEvent event) {\n        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);\n    }\n",
                ""
        );
        assertFalse(original.equals(mutated), "Test fixture mutation must remove registerTestFunctions binding");
        sources.put("SampleGameTestsRegistrar.java", mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when registerTestFunctions binding is missing");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTestsRegistrar.java")
                        && msg.contains("registerTestFunctions")),
                "Expected failure message to report missing registerTestFunctions binding, got: " + failures);
    }

    @Test
    void testNegativeParserDetectsMissingSubscribeEventOnRegisterGameTests() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get("SampleGameTestsRegistrar.java");
        String mutated = original.replace(
                "    @SubscribeEvent\n    public static void registerGameTests(RegisterGameTestsEvent event)",
                "    public static void registerGameTests(RegisterGameTestsEvent event)"
        );
        assertFalse(original.equals(mutated), "Test fixture mutation must remove @SubscribeEvent from registerGameTests");
        sources.put("SampleGameTestsRegistrar.java", mutated);

        List<String> failures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertFalse(failures.isEmpty(), "Expected parity failure when @SubscribeEvent is missing on registerGameTests");
        assertTrue(failures.stream().anyMatch(msg -> msg.contains("SampleGameTestsRegistrar.java")
                        && msg.contains("@SubscribeEvent")
                        && msg.contains("registerGameTests")),
                "Expected failure message to report missing @SubscribeEvent on registerGameTests, got: " + failures);
    }

    @Test
    void testNegativeParserDetectsInvalidFabricGe1215StructureConfig() {
        Map<String, String> sources = createMinimalValidSources();
        String original = sources.get(FABRIC_WRAPPER_FILE);
        String mutatedCustomStructure = original.replace(
                "@GameTest(maxTicks = 200)",
                "@GameTest(structure = \"infinitybuttons:nonexistent\", maxTicks = 200)"
        );
        assertFalse(original.equals(mutatedCustomStructure), "Test fixture mutation must set invalid structure");
        sources.put(FABRIC_WRAPPER_FILE, mutatedCustomStructure);

        List<String> customStructureFailures = verifyRegistrationParity(sources, new ExpectedCounts(2, 2));
        assertTrue(customStructureFailures.stream().anyMatch(msg -> msg.contains("SampleGameTests.beta")
                        && msg.contains("structure")),
                "Expected failure message for invalid Fabric >=1.21.5 structure, got: " + customStructureFailures);

        Map<String, String> legacyTemplateSources = createMinimalValidSources();
        legacyTemplateSources.put(FABRIC_WRAPPER_FILE, original.replace(
                "@GameTest(maxTicks = 200)",
                "@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, maxTicks = 200)"
        ));

        List<String> legacyTemplateFailures = verifyRegistrationParity(legacyTemplateSources, new ExpectedCounts(2, 2));
        assertTrue(legacyTemplateFailures.stream().anyMatch(msg -> msg.contains("SampleGameTests.beta")
                        && msg.contains("template")),
                "Expected failure message for legacy template arg on Fabric >=1.21.5, got: " + legacyTemplateFailures);
    }

    static List<String> verifyRegistrationParity(Map<String, String> rawSources, ExpectedCounts expectedCounts) {
        List<String> failures = new ArrayList<>();

        int defaultMaxTicks = parseDefaultMaxTicks(rawSources.get(REGISTRAR_SUPPORT_FILE));
        ParsedSurface neoForgeLt = extractNeoForgeLt1215(rawSources, failures);
        ParsedSurface neoForgeGe = extractNeoForgeGe1215(rawSources, defaultMaxTicks, failures);
        ParsedSurface fabricLt = extractFabricSurface(rawSources, Target.FABRIC_LT_1215, false, failures);
        ParsedSurface fabricGe = extractFabricSurface(rawSources, Target.FABRIC_GE_1215, true, failures);

        Set<String> neoForgeLtAvailable = extractAvailableTestMethods(rawSources, Target.NEOFORGE_LT_1215);
        Set<String> neoForgeGeAvailable = extractAvailableTestMethods(rawSources, Target.NEOFORGE_GE_1215);
        Set<String> fabricLtAvailable = extractAvailableTestMethods(rawSources, Target.FABRIC_LT_1215);
        Set<String> fabricGeAvailable = extractAvailableTestMethods(rawSources, Target.FABRIC_GE_1215);

        compareExactSurface("NeoForge <1.21.5", neoForgeLt, "NeoForge >=1.21.5", neoForgeGe, failures);
        compareExactSurface("Fabric <1.21.5", fabricLt, "Fabric >=1.21.5", fabricGe, failures);

        compareAgainstAvailable("NeoForge <1.21.5", neoForgeLt.timeoutsByMethod().keySet(), neoForgeLtAvailable, failures);
        compareAgainstAvailable("NeoForge >=1.21.5", neoForgeGe.timeoutsByMethod().keySet(), neoForgeGeAvailable, failures);
        compareAgainstAvailable("Fabric <1.21.5", fabricLt.timeoutsByMethod().keySet(), fabricLtAvailable, failures);
        compareAgainstAvailable("Fabric >=1.21.5", fabricGe.timeoutsByMethod().keySet(), fabricGeAvailable, failures);

        Set<String> sharedMethods = new TreeSet<>(neoForgeLtAvailable);
        sharedMethods.retainAll(neoForgeGeAvailable);
        sharedMethods.retainAll(fabricLtAvailable);
        sharedMethods.retainAll(fabricGeAvailable);
        for (String method : sharedMethods) {
            Integer nfLtTicks = neoForgeLt.timeoutsByMethod().get(method);
            Integer nfGeTicks = neoForgeGe.timeoutsByMethod().get(method);
            Integer fabLtTicks = fabricLt.timeoutsByMethod().get(method);
            Integer fabGeTicks = fabricGe.timeoutsByMethod().get(method);
            if (nfLtTicks != null && nfGeTicks != null && fabLtTicks != null && fabGeTicks != null) {
                if (!nfLtTicks.equals(nfGeTicks) || !nfLtTicks.equals(fabLtTicks) || !nfLtTicks.equals(fabGeTicks)) {
                    failures.add("Timeout mismatch across 4 surfaces for " + method
                            + ": NeoForge <1.21.5=" + nfLtTicks
                            + ", NeoForge >=1.21.5=" + nfGeTicks
                            + ", Fabric <1.21.5=" + fabLtTicks
                            + ", Fabric >=1.21.5=" + fabGeTicks);
                }
            }
        }

        if (neoForgeLt.timeoutsByMethod().size() != expectedCounts.neoforge()) {
            failures.add("NeoForge <1.21.5 GameTest count (" + neoForgeLt.timeoutsByMethod().size()
                    + ") does not match build.gradle expectedNeoForgeModGameTestCount ("
                    + expectedCounts.neoforge() + ")");
        }
        if (neoForgeGe.timeoutsByMethod().size() != expectedCounts.neoforge()) {
            failures.add("NeoForge >=1.21.5 GameTest count (" + neoForgeGe.timeoutsByMethod().size()
                    + ") does not match build.gradle expectedNeoForgeModGameTestCount ("
                    + expectedCounts.neoforge() + ")");
        }
        if (fabricLt.timeoutsByMethod().size() != expectedCounts.fabric()) {
            failures.add("Fabric <1.21.5 GameTest count (" + fabricLt.timeoutsByMethod().size()
                    + ") does not match build.gradle expectedFabricModGameTestCount ("
                    + expectedCounts.fabric() + ")");
        }
        if (fabricGe.timeoutsByMethod().size() != expectedCounts.fabric()) {
            failures.add("Fabric >=1.21.5 GameTest count (" + fabricGe.timeoutsByMethod().size()
                    + ") does not match build.gradle expectedFabricModGameTestCount ("
                    + expectedCounts.fabric() + ")");
        }

        return failures;
    }

    private static void compareExactSurface(
            String leftLabel,
            ParsedSurface left,
            String rightLabel,
            ParsedSurface right,
            List<String> failures
    ) {
        Set<String> missingInRight = new TreeSet<>(left.timeoutsByMethod().keySet());
        missingInRight.removeAll(right.timeoutsByMethod().keySet());
        if (!missingInRight.isEmpty()) {
            failures.add(rightLabel + " is missing " + missingInRight.size() + " test(s) registered in "
                    + leftLabel + ": " + String.join(", ", missingInRight));
        }

        Set<String> extraInRight = new TreeSet<>(right.timeoutsByMethod().keySet());
        extraInRight.removeAll(left.timeoutsByMethod().keySet());
        if (!extraInRight.isEmpty()) {
            failures.add(rightLabel + " has " + extraInRight.size() + " extra test(s) not registered in "
                    + leftLabel + ": " + String.join(", ", extraInRight));
        }

        Set<String> common = new TreeSet<>(left.timeoutsByMethod().keySet());
        common.retainAll(right.timeoutsByMethod().keySet());
        for (String method : common) {
            int leftTimeout = left.timeoutsByMethod().get(method);
            int rightTimeout = right.timeoutsByMethod().get(method);
            if (leftTimeout != rightTimeout) {
                failures.add("Timeout mismatch for " + method + ": "
                        + leftLabel + "=" + leftTimeout + ", " + rightLabel + "=" + rightTimeout);
            }
        }
    }

    private static void compareAgainstAvailable(
            String surfaceLabel,
            Set<String> registered,
            Set<String> available,
            List<String> failures
    ) {
        Set<String> unregistered = new TreeSet<>(available);
        unregistered.removeAll(registered);
        if (!unregistered.isEmpty()) {
            failures.add(surfaceLabel + " is missing registration for " + unregistered.size()
                    + " GameTest method(s): " + String.join(", ", unregistered));
        }

        Set<String> unknown = new TreeSet<>(registered);
        unknown.removeAll(available);
        if (!unknown.isEmpty()) {
            failures.add(surfaceLabel + " registers " + unknown.size()
                    + " method(s) not available on this loader: " + String.join(", ", unknown));
        }
    }

    private static Set<String> extractAvailableTestMethods(Map<String, String> rawSources, Target target) {
        Set<String> methods = new TreeSet<>();
        for (Map.Entry<String, String> entry : rawSources.entrySet()) {
            String fileName = entry.getKey();
            if (FABRIC_WRAPPER_FILE.equals(fileName) || REGISTRAR_SUPPORT_FILE.equals(fileName)) {
                continue;
            }
            String className = stripJavaExtension(fileName);
            String evaluated = evaluateStonecutter(entry.getValue(), target);
            Matcher matcher = PUBLIC_STATIC_GAMETEST_METHOD.matcher(evaluated);
            while (matcher.find()) {
                methods.add(className + "." + matcher.group(1));
            }
        }
        return methods;
    }

    private static ParsedSurface extractNeoForgeLt1215(Map<String, String> rawSources, List<String> failures) {
        Map<String, Integer> timeouts = new TreeMap<>();
        for (Map.Entry<String, String> entry : rawSources.entrySet()) {
            String fileName = entry.getKey();
            if (FABRIC_WRAPPER_FILE.equals(fileName) || REGISTRAR_SUPPORT_FILE.equals(fileName)) {
                continue;
            }
            String className = stripJavaExtension(fileName);
            String evaluated = evaluateStonecutter(entry.getValue(), Target.NEOFORGE_LT_1215);
            Matcher matcher = GAMETEST_ANNOTATION_AND_STATIC_METHOD.matcher(evaluated);
            boolean hasGameTestMethod = false;
            while (matcher.find()) {
                hasGameTestMethod = true;
                String annotationArgs = matcher.group(1) == null ? "" : matcher.group(1);
                String methodName = matcher.group(2);
                int timeoutTicks = parseNamedIntArg(annotationArgs, TIMEOUT_TICKS_ARG, DEFAULT_TIMEOUT_TICKS);
                String key = className + "." + methodName;
                if (!NEOFORGE_EMPTY_TEMPLATE_ARG.matcher(annotationArgs).find()) {
                    failures.add("NeoForge <1.21.5 @GameTest on " + key + " in " + fileName
                            + " must specify template = \"empty\"");
                }
                if (timeouts.putIfAbsent(key, timeoutTicks) != null) {
                    failures.add("Duplicate NeoForge <1.21.5 @GameTest registration for " + key
                            + " in " + fileName);
                }
            }
            if (hasGameTestMethod) {
                if (!NEOFORGE_GAMETEST_HOLDER.matcher(evaluated).find()) {
                    failures.add("NeoForge <1.21.5 GameTest class " + className + " in " + fileName
                            + " is missing @GameTestHolder(InfinityButtons.MOD_ID)");
                }
                if (!NEOFORGE_PREFIX_TEMPLATE_FALSE.matcher(evaluated).find()) {
                    failures.add("NeoForge <1.21.5 GameTest class " + className + " in " + fileName
                            + " is missing @PrefixGameTestTemplate(false)");
                }
            }
        }
        return new ParsedSurface(timeouts);
    }

    private static ParsedSurface extractNeoForgeGe1215(
            Map<String, String> rawSources,
            int defaultMaxTicks,
            List<String> failures
    ) {
        Map<String, Integer> timeouts = new TreeMap<>();
        Set<String> seenTestNames = new LinkedHashSet<>();

        for (Map.Entry<String, String> entry : rawSources.entrySet()) {
            String fileName = entry.getKey();
            if (FABRIC_WRAPPER_FILE.equals(fileName) || REGISTRAR_SUPPORT_FILE.equals(fileName)) {
                continue;
            }
            String evaluated = evaluateStonecutter(entry.getValue(), Target.NEOFORGE_GE_1215);
            if (!evaluated.contains("@EventBusSubscriber")) {
                continue;
            }
            if (!REGISTER_TEST_FUNCTIONS_BINDING.matcher(evaluated).find()) {
                failures.add("NeoForge >=1.21.5 registrar " + fileName
                        + " must declare @SubscribeEvent public static void registerTestFunctions(RegisterEvent event)"
                        + " calling GameTestRegistrarSupport.registerTestFunctions(event, ...)");
            }
            if (!REGISTER_GAME_TESTS_BINDING.matcher(evaluated).find()) {
                failures.add("NeoForge >=1.21.5 registrar " + fileName
                        + " must declare @SubscribeEvent public static void registerGameTests(RegisterGameTestsEvent event)"
                        + " calling GameTestRegistrarSupport.registerGameTests(event, ...)");
            }

            Map<String, Integer> constants = parseIntConstants(evaluated);
            int registrarMaxTicks = resolveRegistrarMaxTicks(fileName, evaluated, constants, defaultMaxTicks, failures);

            Matcher matcher = REGISTRAR_TEST_CALL.matcher(evaluated);
            while (matcher.find()) {
                String registeredName = matcher.group(1);
                String targetClass = matcher.group(2);
                String targetMethod = matcher.group(3);
                String key = targetClass + "." + targetMethod;

                if (!seenTestNames.add(registeredName)) {
                    failures.add("Duplicate NeoForge >=1.21.5 registered test name '" + registeredName
                            + "' in " + fileName);
                }
                if (timeouts.putIfAbsent(key, registrarMaxTicks) != null) {
                    failures.add("Duplicate NeoForge >=1.21.5 registration for " + key + " in " + fileName);
                }
            }
        }
        return new ParsedSurface(timeouts);
    }

    private static ParsedSurface extractFabricSurface(
            Map<String, String> rawSources,
            Target target,
            boolean is1215OrNewer,
            List<String> failures
    ) {
        Map<String, Integer> timeouts = new TreeMap<>();
        String rawFabricSource = rawSources.get(FABRIC_WRAPPER_FILE);
        if (rawFabricSource == null) {
            failures.add("Missing " + FABRIC_WRAPPER_FILE);
            return new ParsedSurface(timeouts);
        }

        String evaluated = evaluateStonecutter(rawFabricSource, target);
        String surfaceLabel = is1215OrNewer ? "Fabric >=1.21.5" : "Fabric <1.21.5";
        Set<String> seenWrapperNames = new LinkedHashSet<>();

        Matcher matcher = FABRIC_WRAPPER_METHOD.matcher(evaluated);
        while (matcher.find()) {
            String annotationArgs = matcher.group(1) == null ? "" : matcher.group(1);
            String wrapperMethod = matcher.group(2);
            String targetClass = matcher.group(4);
            String targetMethod = matcher.group(5);
            String key = targetClass + "." + targetMethod;

            if (!seenWrapperNames.add(wrapperMethod)) {
                failures.add("Duplicate " + surfaceLabel + " wrapper method '" + wrapperMethod
                        + "' in " + FABRIC_WRAPPER_FILE);
            }
            if (!is1215OrNewer && !FABRIC_EMPTY_TEMPLATE_ARG.matcher(annotationArgs).find()) {
                failures.add(surfaceLabel + " @GameTest on wrapper '" + wrapperMethod + "' (" + key
                        + ") in " + FABRIC_WRAPPER_FILE
                        + " must specify template = FabricGameTest.EMPTY_STRUCTURE");
            }
            if (is1215OrNewer) {
                if (TEMPLATE_ARG_ANY.matcher(annotationArgs).find()) {
                    failures.add(surfaceLabel + " @GameTest on wrapper '" + wrapperMethod + "' (" + key
                            + ") in " + FABRIC_WRAPPER_FILE
                            + " must not use legacy template = ... parameter on >=1.21.5");
                }
                Matcher structureMatcher = FABRIC_GE_1215_STRUCTURE_ARG.matcher(annotationArgs);
                if (structureMatcher.find()) {
                    String structureExpr = structureMatcher.group(1).trim();
                    if (!ALLOWED_FABRIC_GE_1215_EMPTY_STRUCTURES.contains(structureExpr)) {
                        failures.add(surfaceLabel + " @GameTest on wrapper '" + wrapperMethod + "' (" + key
                                + ") in " + FABRIC_WRAPPER_FILE
                                + " specifies non-empty structure = " + structureExpr);
                    }
                }
            }
            Pattern argPattern = is1215OrNewer ? MAX_TICKS_ARG : TIMEOUT_TICKS_ARG;
            int timeoutTicks = parseNamedIntArg(annotationArgs, argPattern, DEFAULT_TIMEOUT_TICKS);
            if (timeouts.putIfAbsent(key, timeoutTicks) != null) {
                failures.add("Duplicate " + surfaceLabel + " delegation to " + key
                        + " in " + FABRIC_WRAPPER_FILE);
            }
        }
        return new ParsedSurface(timeouts);
    }

    private static int parseDefaultMaxTicks(String registrarSupportSource) {
        if (registrarSupportSource == null) {
            return DEFAULT_TIMEOUT_TICKS;
        }
        String evaluated = evaluateStonecutter(registrarSupportSource, Target.NEOFORGE_GE_1215);
        Map<String, Integer> constants = parseIntConstants(evaluated);
        return constants.getOrDefault("DEFAULT_MAX_TICKS", DEFAULT_TIMEOUT_TICKS);
    }

    private static int resolveRegistrarMaxTicks(
            String fileName,
            String evaluatedSource,
            Map<String, Integer> localConstants,
            int defaultMaxTicks,
            List<String> failures
    ) {
        Matcher matcher = REGISTER_GAME_TESTS_CALL.matcher(evaluatedSource);
        if (!matcher.find()) {
            failures.add("Could not locate GameTestRegistrarSupport.registerGameTests(...) in " + fileName);
            return defaultMaxTicks;
        }
        String expr = matcher.group(1).trim();
        if (expr.matches("\\d+")) {
            return Integer.parseInt(expr);
        }
        if ("GameTestRegistrarSupport.DEFAULT_MAX_TICKS".equals(expr) || "DEFAULT_MAX_TICKS".equals(expr)) {
            return defaultMaxTicks;
        }
        if (localConstants.containsKey(expr)) {
            return localConstants.get(expr);
        }
        failures.add("Unrecognized maxTicks expression '" + expr + "' in " + fileName);
        return defaultMaxTicks;
    }

    private static Map<String, Integer> parseIntConstants(String source) {
        Map<String, Integer> constants = new LinkedHashMap<>();
        Matcher matcher = INT_CONSTANT.matcher(source);
        while (matcher.find()) {
            constants.put(matcher.group(1), Integer.parseInt(matcher.group(2)));
        }
        return constants;
    }

    private static int parseNamedIntArg(String args, Pattern pattern, int defaultValue) {
        Matcher matcher = pattern.matcher(args);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return defaultValue;
    }

    static String evaluateStonecutter(String source, Target target) {
        String[] lines = source.split("\\r?\\n", -1);
        StringBuilder out = new StringBuilder(source.length());
        Deque<BranchFrame> stack = new ArrayDeque<>();
        boolean stripLeadingCommentOnNextLine = false;

        for (String line : lines) {
            String working = line;
            if (stripLeadingCommentOnNextLine) {
                working = stripLeadingStonecutterComment(working);
                stripLeadingCommentOnNextLine = false;
            }

            Matcher directiveMatcher = STONECUTTER_DIRECTIVE.matcher(working);
            if (directiveMatcher.matches()) {
                if (directiveMatcher.group(2) != null) {
                    // //? if <expr> {
                    boolean parentActive = isAllActive(stack);
                    boolean cond = evaluateCondition(directiveMatcher.group(3), target);
                    boolean active = parentActive && cond;
                    stack.push(new BranchFrame(parentActive, active, cond));
                    stripLeadingCommentOnNextLine = true;
                } else if (directiveMatcher.group(4) != null) {
                    // //?} elif <expr> {
                    BranchFrame previous = stack.pop();
                    boolean cond = !previous.anyBranchMatched() && evaluateCondition(directiveMatcher.group(5), target);
                    boolean active = previous.parentActive() && cond;
                    stack.push(new BranchFrame(previous.parentActive(), active, previous.anyBranchMatched() || cond));
                    stripLeadingCommentOnNextLine = true;
                } else if (directiveMatcher.group(6) != null) {
                    // //?} else {
                    BranchFrame previous = stack.pop();
                    boolean active = previous.parentActive() && !previous.anyBranchMatched();
                    stack.push(new BranchFrame(previous.parentActive(), active, true));
                    stripLeadingCommentOnNextLine = true;
                } else {
                    // //?}
                    if (!stack.isEmpty()) {
                        stack.pop();
                    }
                }
                continue;
            }

            if (isAllActive(stack)) {
                out.append(working).append('\n');
            }
        }
        return out.toString();
    }

    private static String stripLeadingStonecutterComment(String line) {
        int index = 0;
        while (index < line.length() && (line.charAt(index) == ' ' || line.charAt(index) == '\t')) {
            index++;
        }
        if (line.startsWith("/*", index) || line.startsWith("/^", index)) {
            return line.substring(0, index) + line.substring(index + 2);
        }
        return line;
    }

    private static boolean isAllActive(Deque<BranchFrame> stack) {
        return stack.isEmpty() || stack.peek().active();
    }

    private static boolean evaluateCondition(String expression, Target target) {
        String trimmed = expression.trim();
        String[] orParts = trimmed.split("\\|\\|");
        for (String orPart : orParts) {
            String[] andParts = orPart.trim().split("&&");
            boolean andResult = true;
            for (String atom : andParts) {
                if (!evaluateAtom(atom.trim(), target)) {
                    andResult = false;
                    break;
                }
            }
            if (andResult) {
                return true;
            }
        }
        return false;
    }

    private static boolean evaluateAtom(String atom, Target target) {
        if (atom.startsWith("!")) {
            return !evaluateAtom(atom.substring(1).trim(), target);
        }
        if ("neoforge".equals(atom)) {
            return target.neoforge();
        }
        if ("fabric".equals(atom)) {
            return !target.neoforge();
        }
        if (atom.startsWith(">=")) {
            return compareVersion(target.mcVersion(), atom.substring(2).trim()) >= 0;
        }
        if (atom.startsWith("<=")) {
            return compareVersion(target.mcVersion(), atom.substring(2).trim()) <= 0;
        }
        if (atom.startsWith(">")) {
            return compareVersion(target.mcVersion(), atom.substring(1).trim()) > 0;
        }
        if (atom.startsWith("<")) {
            return compareVersion(target.mcVersion(), atom.substring(1).trim()) < 0;
        }
        if (atom.startsWith("==")) {
            return compareVersion(target.mcVersion(), atom.substring(2).trim()) == 0;
        }
        if (atom.matches("\\d+(?:\\.\\d+)+")) {
            return compareVersion(target.mcVersion(), atom) == 0;
        }
        throw new IllegalArgumentException("Unsupported Stonecutter condition atom: '" + atom + "'");
    }

    private static int compareVersion(String left, String right) {
        String[] leftParts = left.split("\\.");
        String[] rightParts = right.split("\\.");
        int len = Math.max(leftParts.length, rightParts.length);
        for (int i = 0; i < len; i++) {
            int l = i < leftParts.length ? Integer.parseInt(leftParts[i]) : 0;
            int r = i < rightParts.length ? Integer.parseInt(rightParts[i]) : 0;
            if (l != r) {
                return Integer.compare(l, r);
            }
        }
        return 0;
    }

    static ExpectedCounts parseExpectedCounts(Path buildGradlePath) throws IOException {
        assertTrue(Files.isRegularFile(buildGradlePath), "Missing build.gradle at " + buildGradlePath);
        return parseExpectedCountsFromText(Files.readString(buildGradlePath, StandardCharsets.UTF_8));
    }

    static ExpectedCounts parseExpectedCountsFromText(String buildGradleContent) {
        Matcher neoForgeMatcher = BUILD_GRADLE_NEOFORGE_COUNT.matcher(buildGradleContent);
        Matcher fabricMatcher = BUILD_GRADLE_FABRIC_COUNT.matcher(buildGradleContent);
        if (!neoForgeMatcher.find() || !fabricMatcher.find()) {
            throw new IllegalStateException(
                    "build.gradle must declare expectedNeoForgeModGameTestCount and expectedFabricModGameTestCount"
            );
        }
        return new ExpectedCounts(
                Integer.parseInt(neoForgeMatcher.group(1)),
                Integer.parseInt(fabricMatcher.group(1))
        );
    }

    private static Map<String, String> loadJavaSources(Path dir) throws IOException {
        Map<String, String> sources = new TreeMap<>();
        try (Stream<Path> stream = Files.list(dir)) {
            List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
            for (Path file : files) {
                sources.put(file.getFileName().toString(), Files.readString(file, StandardCharsets.UTF_8));
            }
        }
        return sources;
    }

    private static Path resolveRepoRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/gametest/java/net/larsmans/infinitybuttons/gametest");
            if (Files.isDirectory(candidate)) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }

    private static String stripJavaExtension(String fileName) {
        return fileName.substring(0, fileName.length() - ".java".length());
    }

    private static Map<String, String> createMinimalValidSources() {
        Map<String, String> sources = new LinkedHashMap<>();
        sources.put(REGISTRAR_SUPPORT_FILE, """
                //? if neoforge && >=1.21.5 {
                /*final class GameTestRegistrarSupport {
                    static final int DEFAULT_MAX_TICKS = 100;
                }
                *///?}
                """);
        sources.put("SampleGameTests.java", """
                //? if neoforge && <1.21.5 {
                @GameTestHolder(InfinityButtons.MOD_ID)
                @PrefixGameTestTemplate(false)
                //?}
                public final class SampleGameTests {
                    //? if neoforge && <1.21.5 {
                    @GameTest(template = "empty")
                    //?}
                    public static void alpha(GameTestHelper helper) {
                    }

                    //? if neoforge && <1.21.5 {
                    @GameTest(template = "empty", timeoutTicks = 200)
                    //?}
                    public static void beta(GameTestHelper helper) {
                    }
                }
                """);
        sources.put("SampleDefaultRegistrar.java", """
                //? if neoforge && >=1.21.5 {
                /*@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
                public final class SampleDefaultRegistrar {
                    private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
                            GameTestRegistrarSupport.test("alpha_test", SampleGameTests::alpha)
                    );
                    @SubscribeEvent
                    public static void registerTestFunctions(RegisterEvent event) {
                        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
                    }
                    @SubscribeEvent
                    public static void registerGameTests(RegisterGameTestsEvent event) {
                        GameTestRegistrarSupport.registerGameTests(
                                event,
                                "default",
                                GameTestRegistrarSupport.DEFAULT_MAX_TICKS,
                                TESTS
                        );
                    }
                }
                *///?}
                """);
        sources.put("SampleGameTestsRegistrar.java", """
                //? if neoforge && >=1.21.5 {
                /*@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
                public final class SampleGameTestsRegistrar {
                    private static final int MAX_TICKS = 200;
                    private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
                            GameTestRegistrarSupport.test("beta_test", SampleGameTests::beta)
                    );
                    @SubscribeEvent
                    public static void registerTestFunctions(RegisterEvent event) {
                        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
                    }
                    @SubscribeEvent
                    public static void registerGameTests(RegisterGameTestsEvent event) {
                        GameTestRegistrarSupport.registerGameTests(event, "extended", MAX_TICKS, TESTS);
                    }
                }
                *///?}
                """);
        sources.put(FABRIC_WRAPPER_FILE, """
                //? if fabric {
                /*public final class FabricInfinityButtonsGameTests {
                    //? if >=1.21.5 {
                    /^@GameTest(maxTicks = 100)
                    ^///?} else {
                    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
                    //?}
                    public void alpha(GameTestHelper helper) {
                        SampleGameTests.alpha(helper);
                    }

                    //? if >=1.21.5 {
                    /^@GameTest(maxTicks = 200)
                    ^///?} else {
                    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
                    //?}
                    public void beta(GameTestHelper helper) {
                        SampleGameTests.beta(helper);
                    }
                }
                *///?}
                """);
        return sources;
    }

    enum Target {
        NEOFORGE_LT_1215(true, "1.21.1"),
        NEOFORGE_GE_1215(true, "1.21.5"),
        FABRIC_LT_1215(false, "1.21.1"),
        FABRIC_GE_1215(false, "1.21.5");

        private final boolean neoforge;
        private final String mcVersion;

        Target(boolean neoforge, String mcVersion) {
            this.neoforge = neoforge;
            this.mcVersion = mcVersion;
        }

        boolean neoforge() {
            return neoforge;
        }

        String mcVersion() {
            return mcVersion;
        }
    }

    record ExpectedCounts(int neoforge, int fabric) {
    }

    private record ParsedSurface(Map<String, Integer> timeoutsByMethod) {
    }

    private record BranchFrame(boolean parentActive, boolean active, boolean anyBranchMatched) {
    }
}
