package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesItems;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestItems;
//?}
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.CompiledClass;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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

    //? if fabric {
    /*private static final Set<String> NEOFORGE_ONLY_TWILIGHT_FOREST_IDS = Set.of(
            "twilight_oak_plank_secret_button",
            "canopy_plank_secret_button",
            "twilight_mangrove_plank_secret_button",
            "dark_plank_secret_button",
            "time_plank_secret_button",
            "transformation_plank_secret_button",
            "mining_plank_secret_button",
            "sorting_plank_secret_button",
            "mazestone_brick_secret_button",
            "underbrick_secret_button",
            "castle_brick_secret_button"
    );
    *///?}

    @Test
    void testCompatRegistryCounts() {
        assertEquals(33, CreateBlocks.BLOCKS.getEntries().size(), "Expected 33 Create compat blocks");
        assertEquals(33, CreateItems.ITEMS.getEntries().size(), "Expected 33 Create compat items");
        assertEquals(5, MyNethersDelightBlocks.BLOCKS.getEntries().size(), "Expected 5 My Nether's Delight compat blocks");
        assertEquals(3, MyNethersDelightItems.ITEMS.getEntries().size(), "Expected 3 My Nether's Delight compat items");
        assertEquals(34, BopBlocks.BLOCKS.getEntries().size(), "Expected 34 Biomes O' Plenty compat blocks");
        assertEquals(34, BopItems.ITEMS.getEntries().size(), "Expected 34 Biomes O' Plenty compat items");
        assertEquals(7, SupplementariesBlocks.BLOCKS.getEntries().size(), "Expected 7 Supplementaries compat blocks");
        assertEquals(7, SupplementariesItems.ITEMS.getEntries().size(), "Expected 7 Supplementaries compat items");
        assertEquals(9, FarmersDelightBlocks.BLOCKS.getEntries().size(), "Expected 9 Farmer's Delight compat blocks");
        assertEquals(9, FarmersDelightItems.ITEMS.getEntries().size(), "Expected 9 Farmer's Delight compat items");
        assertEquals(7, HandcraftedBlocks.BLOCKS.getEntries().size(), "Expected 7 Handcrafted compat blocks");
        assertEquals(7, HandcraftedItems.ITEMS.getEntries().size(), "Expected 7 Handcrafted compat items");
        //? if neoforge {
        assertEquals(11, TwilightForestBlocks.BLOCKS.getEntries().size(), "Expected 11 Twilight Forest compat blocks");
        assertEquals(11, TwilightForestItems.ITEMS.getEntries().size(), "Expected 11 Twilight Forest compat items");
        Set<String> tfPaths = blockPaths(TwilightForestBlocks.BLOCKS.getEntries());
        assertTrue(tfPaths.contains("twilight_mangrove_plank_secret_button"),
                "Expected Twilight Forest mangrove secret button to use twilight_mangrove_* prefix");
        assertFalse(tfPaths.contains("mangrove_plank_secret_button"),
                "Twilight Forest compat must not collide with vanilla mangrove_plank_secret_button");
        //?}
    }

    @Test
    void testTrophyButtonHierarchyAndHoglinCompatibility() throws NoSuchMethodException {
        assertTrue(Modifier.isAbstract(TrophyButton.class.getModifiers()), "TrophyButton must be abstract");
        assertEquals(TrophyButton.class, HoglinTrophyButton.class.getSuperclass(),
                "HoglinTrophyButton must directly extend TrophyButton");
        assertEquals(TrophyButton.class, HandcraftedTrophyButton.class.getSuperclass(),
                "HandcraftedTrophyButton must directly extend TrophyButton");
        assertEquals("infinitybuttons:hoglin_trophy_button",
                MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON.getId().toString(),
                "HoglinTrophyButton block ID must remain unchanged for world-save compatibility");
        assertEquals("infinitybuttons:bear_trophy_button",
                HandcraftedBlocks.BEAR_TROPHY_BUTTON.getId().toString(),
                "Handcrafted trophy button ID must be registered");

        assertEquals(TrophyButton.class, HoglinTrophyButton.class.getMethod("getPressTicks").getDeclaringClass(),
                "HoglinTrophyButton must inherit getPressTicks() from TrophyButton");
        assertEquals(TrophyButton.class, HandcraftedTrophyButton.class.getMethod("getPressTicks").getDeclaringClass(),
                "HandcraftedTrophyButton must inherit getPressTicks() from TrophyButton");
        assertEquals("facing", TrophyButton.FACING.getName(), "TrophyButton must preserve FACING property");
        assertEquals("pressed", TrophyButton.PRESSED.getName(), "TrophyButton must preserve PRESSED property");
    }

    @Test
    void testAllCompatDatapacksHaveModLoadedConditions() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path dataRoot = repoRoot.resolve("src/main/resources/data/infinitybuttons");

        List<String> failures = new ArrayList<>();
        verifyDatapackConditions(dataRoot, itemPaths(CreateItems.ITEMS.getEntries()), CreateCompat.CREATE_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(MyNethersDelightItems.ITEMS.getEntries()), MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(BopItems.ITEMS.getEntries()), BopCompat.BOP_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(SupplementariesItems.ITEMS.getEntries()), SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(FarmersDelightItems.ITEMS.getEntries()), FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(HandcraftedItems.ITEMS.getEntries()), HandcraftedCompat.HANDCRAFTED_MOD_ID, failures);
        //? if neoforge {
        verifyDatapackConditions(dataRoot, itemPaths(TwilightForestItems.ITEMS.getEntries()), TwilightForestCompat.TWILIGHT_FOREST_MOD_ID, failures);
        //?} else {
        /*verifyDatapackConditions(dataRoot, NEOFORGE_ONLY_TWILIGHT_FOREST_IDS, "twilightforest", failures);
        *///?}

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
        allCompatBlocks.addAll(blockPaths(SupplementariesBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(FarmersDelightBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(HandcraftedBlocks.BLOCKS.getEntries()));
        //? if neoforge {
        allCompatBlocks.addAll(blockPaths(TwilightForestBlocks.BLOCKS.getEntries()));
        //?} else {
        /*allCompatBlocks.addAll(NEOFORGE_ONLY_TWILIGHT_FOREST_IDS);
        *///?}
        assertEquals(106, allCompatBlocks.size(), "Expected 106 total compat blocks");

        Set<String> allCompatItems = new TreeSet<>();
        allCompatItems.addAll(itemPaths(CreateItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(MyNethersDelightItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(BopItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(SupplementariesItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(FarmersDelightItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(HandcraftedItems.ITEMS.getEntries()));
        //? if neoforge {
        allCompatItems.addAll(itemPaths(TwilightForestItems.ITEMS.getEntries()));
        //?} else {
        /*allCompatItems.addAll(NEOFORGE_ONLY_TWILIGHT_FOREST_IDS);
        *///?}
        assertEquals(104, allCompatItems.size(), "Expected 104 total compat items");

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

    private static final Map<String, String> OPTIONAL_MOD_INTERNAL_PREFIX_TO_COMPAT_PACKAGE = createOptionalModPackageMap();

    private static final Set<String> ALWAYS_LOADED_COMPAT_ENTRY_CLASSES = Set.of(
            "net/larsmans/infinitybuttons/compat/create/CreateCompat",
            "net/larsmans/infinitybuttons/compat/create/CreateBlocks",
            "net/larsmans/infinitybuttons/compat/create/CreateItems",
            "net/larsmans/infinitybuttons/compat/create/CreateMechanicalButton",
            "net/larsmans/infinitybuttons/compat/sable/SableCompat",
            "net/larsmans/infinitybuttons/compat/top/TopCompat",
            "net/larsmans/infinitybuttons/compat/jade/JadeDisguiseHelper"
    );

    private static Map<String, String> createOptionalModPackageMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("com/simibubi/create/", "net/larsmans/infinitybuttons/compat/create/");
        map.put("com/soytutta/mynethersdelight/", "net/larsmans/infinitybuttons/compat/mynethersdelight/");
        map.put("snownee/jade/", "net/larsmans/infinitybuttons/compat/jade/");
        map.put("mezz/jei/", "net/larsmans/infinitybuttons/compat/jei/");
        map.put("dev/emi/emi/", "net/larsmans/infinitybuttons/compat/emi/");
        map.put("dev/ryanhcode/sable/", "net/larsmans/infinitybuttons/compat/sable/");
        map.put("me/shedaniel/rei/", "net/larsmans/infinitybuttons/compat/rei/");
        map.put("mcp/mobius/waila/", "net/larsmans/infinitybuttons/compat/wthit/");
        map.put("mcjty/theoneprobe/", "net/larsmans/infinitybuttons/compat/top/");
        map.put("biomesoplenty/", "net/larsmans/infinitybuttons/compat/bop/");
        map.put("net/mehvahdjukaar/supplementaries/", "net/larsmans/infinitybuttons/compat/supplementaries/");
        map.put("vectorwing/farmersdelight/", "net/larsmans/infinitybuttons/compat/farmersdelight/");
        map.put("earth/terrarium/handcrafted/", "net/larsmans/infinitybuttons/compat/handcrafted/");
        map.put("twilightforest/", "net/larsmans/infinitybuttons/compat/twilightforest/");
        return Map.copyOf(map);
    }

    @Test
    void testClassloadingIsolationForOptionalMods() throws IOException {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.simibubi.create.api.contraption.BlockMovementChecks"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.soytutta.mynethersdelight.MyNethersDelight"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("biomesoplenty.core.BiomesOPlenty"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.mehvahdjukaar.supplementaries.Supplementaries"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("vectorwing.farmersdelight.FarmersDelight"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("earth.terrarium.handcrafted.Handcrafted"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("twilightforest.TwilightForestMod"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("snownee.jade.api.IWailaPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mezz.jei.api.IModPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.emi.emi.api.EmiPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.ryanhcode.sable.companion.SableCompanion"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("me.shedaniel.rei.api.client.plugins.REIClientPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mcp.mobius.waila.api.IWailaClientPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mcjty.theoneprobe.api.ITheOneProbe"));

        List<CompiledClass> compiledClasses = BytecodeConstantPoolScanner.scanMainModClasses();
        assertTrue(compiledClasses.size() > 50,
                "Expected full-package bytecode scan to inspect > 50 compiled classes, found: " + compiledClasses.size());

        List<String> violations = findOptionalModViolations(compiledClasses);
        assertTrue(violations.isEmpty(),
                () -> "Optional mod bytecode isolation violations:\n - " + String.join("\n - ", violations));
    }

    @Test
    void testBytecodeScannerDetectsInjectedOptionalModReference() {
        CompiledClass leakingClass = new CompiledClass(
                "net/larsmans/infinitybuttons/InfinityButtons",
                new ConstantPoolSnapshot(
                        List.of("mezz/jei/api/IModPlugin"),
                        List.of("mezz/jei/api/IModPlugin")
                )
        );
        List<String> violations = findOptionalModViolations(List.of(leakingClass));
        assertFalse(violations.isEmpty(), "Expected injected JEI reference outside compat/jei to be flagged");
        assertTrue(violations.get(0).contains("net.larsmans.infinitybuttons.InfinityButtons"),
                "Expected violation message to report offending class name, got: " + violations);
    }

    @Test
    void testModLoadedConditionRejectsMissingFabricOrNeoForgeConditions() {
        Path fakeFile = Path.of("data/infinitybuttons/recipe/fixture_compat_button.json");

        JsonObject missingFabric = JsonParser.parseString("""
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "create" }
                  ]
                }
                """).getAsJsonObject();
        List<String> missingFabricFailures = new ArrayList<>();
        checkModLoadedCondition(fakeFile, missingFabric, "create", missingFabricFailures);
        assertFalse(missingFabricFailures.isEmpty(),
                "Expected missing fabric:load_conditions to be reported as a failure");
        assertTrue(missingFabricFailures.stream().anyMatch(msg -> msg.contains("fabric:load_conditions")),
                "Expected failure message to mention fabric:load_conditions, got: " + missingFabricFailures);

        JsonObject missingNeoForge = JsonParser.parseString("""
                {
                  "fabric:load_conditions": [
                    { "condition": "fabric:all_mods_loaded", "values": ["create"] }
                  ]
                }
                """).getAsJsonObject();
        List<String> missingNeoForgeFailures = new ArrayList<>();
        checkModLoadedCondition(fakeFile, missingNeoForge, "create", missingNeoForgeFailures);
        assertFalse(missingNeoForgeFailures.isEmpty(),
                "Expected missing neoforge:conditions to be reported as a failure");
        assertTrue(missingNeoForgeFailures.stream().anyMatch(msg -> msg.contains("neoforge:conditions")),
                "Expected failure message to mention neoforge:conditions, got: " + missingNeoForgeFailures);
    }

    @Test
    void testCreateMechanicalButtonsBehaviorAndSoundFallbacks() {
        Set<String> createPaths = blockPaths(CreateBlocks.BLOCKS.getEntries());
        assertTrue(createPaths.contains("brass_valve_button"), "Expected brass_valve_button in CreateBlocks");
        assertTrue(createPaths.contains("copper_pressure_valve_button"), "Expected copper_pressure_valve_button in CreateBlocks");
        assertTrue(createPaths.contains("andesite_mechanical_button"), "Expected andesite_mechanical_button in CreateBlocks");
        assertTrue(createPaths.contains("cut_andesite_brick_secret_button"), "Expected existing Create secret buttons preserved");

        assertEquals(60, CreateMechanicalButton.MechanismStyle.BRASS_VALVE.getPressTicks());
        assertEquals(40, CreateMechanicalButton.MechanismStyle.COPPER_PRESSURE_VALVE.getPressTicks());
        assertEquals(20, CreateMechanicalButton.MechanismStyle.ANDESITE_MECHANICAL.getPressTicks());
        assertFalse(CreateMechanicalButton.MechanismStyle.BRASS_VALVE.isProjectileActivatable());
        assertFalse(CreateMechanicalButton.MechanismStyle.COPPER_PRESSURE_VALVE.isProjectileActivatable());
        assertTrue(CreateMechanicalButton.MechanismStyle.ANDESITE_MECHANICAL.isProjectileActivatable());

        for (CreateMechanicalButton.MechanismStyle style : CreateMechanicalButton.MechanismStyle.values()) {
            // Without Create installed, resolveCreateSound must cleanly return the tuned vanilla fallback
            assertEquals(
                    style.getFallbackSound(true),
                    CreateMechanicalButton.resolveCreateSound(style.getCreateSoundPath(true), style.getFallbackSound(true))
            );
            assertEquals(
                    style.getFallbackSound(false),
                    CreateMechanicalButton.resolveCreateSound(style.getCreateSoundPath(false), style.getFallbackSound(false))
            );

            // Verify unpressed vs pressed shapes across all attach faces and horizontal directions
            for (AttachFace face : AttachFace.values()) {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    VoxelShape unpressedShape = CreateMechanicalButton.shapeFor(face, facing, false);
                    VoxelShape pressedShape = CreateMechanicalButton.shapeFor(face, facing, true);
                    assertFalse(unpressedShape.isEmpty(), "Expected non-empty unpressed shape for " + style + " " + face + " " + facing);
                    assertFalse(pressedShape.isEmpty(), "Expected non-empty pressed shape for " + style + " " + face + " " + facing);
                    assertFalse(
                            unpressedShape.bounds().equals(pressedShape.bounds()),
                            "Expected pressed shape to visually depress for " + style + " " + face + " " + facing
                    );
                }
            }
            assertFalse(
                    CreateMechanicalButton.particleOrigin(BlockPos.ZERO, Direction.UP)
                            .equals(CreateMechanicalButton.particleOrigin(BlockPos.ZERO, Direction.DOWN)),
                    "Expected particle origin to track attach face normal"
            );
        }
    }

    private static List<String> findOptionalModViolations(List<CompiledClass> compiledClasses) {
        List<String> violations = new ArrayList<>();
        for (CompiledClass compiledClass : compiledClasses) {
            String internalName = compiledClass.internalName();
            String outerInternalName = compiledClass.outerInternalName();
            boolean alwaysLoadedEntry = ALWAYS_LOADED_COMPAT_ENTRY_CLASSES.contains(outerInternalName);

            for (Map.Entry<String, String> entry : OPTIONAL_MOD_INTERNAL_PREFIX_TO_COMPAT_PACKAGE.entrySet()) {
                String optionalModPrefix = entry.getKey();
                String allowedCompatPackage = entry.getValue();
                boolean inAllowedPackage = internalName.startsWith(allowedCompatPackage);
                if (inAllowedPackage && !alwaysLoadedEntry) {
                    continue;
                }
                List<String> matches = compiledClass.constantPool().findPackageReferences(optionalModPrefix);
                if (!matches.isEmpty()) {
                    violations.add(compiledClass.binaryName() + " references optional mod '" + optionalModPrefix
                            + "' outside isolated compat implementation: " + matches);
                }
            }
        }
        return violations;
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
        checkModLoadedCondition(file, parseJsonObject(file), expectedModId, failures);
    }

    private static void checkModLoadedCondition(Path file, JsonObject root, String expectedModId, List<String> failures) {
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
