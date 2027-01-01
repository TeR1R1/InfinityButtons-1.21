package net.larsmans.infinitybuttons.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
//? if fabric {
/*import net.larsmans.infinitybuttons.CompatTestIds;
*///?}
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraItems;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherItems;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureItems;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneItems;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsItems;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresItems;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersItems;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesItems;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatItems;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatItems;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgItems;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatDatapackConditions;
import net.larsmans.infinitybuttons.compat.core.CompatMaterialKind;
import net.larsmans.infinitybuttons.compat.core.CompatMaterialSet;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerItems;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightItems;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureItems;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightItems;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesItems;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereItems;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonItems;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedItems;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrItems;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsItems;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesItems;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageItems;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestItems;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesItems;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.platform.IBPlatform;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class CommonTagsAndCompatBaseTest {

    private static final String MOD_NAMESPACE = InfinityButtons.MOD_ID + ":";

    @Test
    void testCommonConventionTagsAreValidAndHaveNoBrokenReferences() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path dataRoot = repoRoot.resolve("src/main/resources/data");

        Set<String> allBlocks = registeredBlockPaths();
        Set<String> allItems = registeredItemPaths();
        Set<String> optionalCompatBlocks = optionalCompatBlockPaths();
        Set<String> optionalCompatItems = optionalCompatItemPaths();
        Set<String> definedBlockTags = collectTagIds(dataRoot, "block");
        Set<String> definedItemTags = collectTagIds(dataRoot, "item");

        List<String> failures = new ArrayList<>();
        for (String tagName : List.of("buttons", "wooden_buttons", "stone_buttons")) {
            validateConventionTagFile(
                    repoRoot,
                    dataRoot.resolve("c/tags/block/" + tagName + ".json"),
                    allBlocks,
                    optionalCompatBlocks,
                    definedBlockTags,
                    "block",
                    failures
            );
            validateConventionTagFile(
                    repoRoot,
                    dataRoot.resolve("c/tags/item/" + tagName + ".json"),
                    allItems,
                    optionalCompatItems,
                    definedItemTags,
                    "item",
                    failures
            );
            validateConventionTagFile(
                    repoRoot,
                    dataRoot.resolve("minecraft/tags/block/" + tagName + ".json"),
                    allBlocks,
                    optionalCompatBlocks,
                    definedBlockTags,
                    "block",
                    failures
            );
            validateConventionTagFile(
                    repoRoot,
                    dataRoot.resolve("minecraft/tags/item/" + tagName + ".json"),
                    allItems,
                    optionalCompatItems,
                    definedItemTags,
                    "item",
                    failures
            );
        }

        assertTrue(failures.isEmpty(), () -> "Convention tag validation failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testConventionTagsCoverWoodenStoneLargeAndMiscButtons() throws IOException {
        Path dataRoot = findRepositoryRoot().resolve("src/main/resources/data");

        for (String kind : List.of("block", "item")) {
            Set<String> cWooden = readTagEntryIds(dataRoot.resolve("c/tags/" + kind + "/wooden_buttons.json"));
            assertTrue(cWooden.contains("#minecraft:wooden_buttons"), "c:wooden_buttons (" + kind + ") missing #minecraft:wooden_buttons");
            assertTrue(cWooden.contains("#infinitybuttons:wooden_large_buttons"), "c:wooden_buttons (" + kind + ") missing #infinitybuttons:wooden_large_buttons");

            Set<String> cStone = readTagEntryIds(dataRoot.resolve("c/tags/" + kind + "/stone_buttons.json"));
            assertTrue(cStone.contains("#minecraft:stone_buttons"), "c:stone_buttons (" + kind + ") missing #minecraft:stone_buttons");
            assertTrue(cStone.contains("#infinitybuttons:stone_large_buttons"), "c:stone_buttons (" + kind + ") missing #infinitybuttons:stone_large_buttons");

            Set<String> cButtons = readTagEntryIds(dataRoot.resolve("c/tags/" + kind + "/buttons.json"));
            for (String expected : List.of(
                    "#minecraft:buttons",
                    "#c:wooden_buttons",
                    "#c:stone_buttons",
                    "#infinitybuttons:large_buttons",
                    "#infinitybuttons:emergency_buttons",
                    "#infinitybuttons:safe_emergency_buttons",
                    "#infinitybuttons:console_buttons",
                    "#infinitybuttons:secret_buttons",
                    "#infinitybuttons:torch_buttons",
                    "#infinitybuttons:lantern_buttons",
                    "infinitybuttons:doorbell",
                    "infinitybuttons:doorbell_button",
                    "infinitybuttons:lamp_button",
                    "infinitybuttons:lamp_lever",
                    "infinitybuttons:letter_button",
                    "infinitybuttons:letter_lever",
                    "infinitybuttons:hoglin_trophy_button",
                    "infinitybuttons:bear_trophy_button",
                    "infinitybuttons:blaze_trophy_button",
                    "infinitybuttons:fox_trophy_button",
                    "infinitybuttons:goat_trophy_button",
                    "infinitybuttons:wolf_trophy_button",
                    "infinitybuttons:wither_skeleton_trophy_button",
                    "infinitybuttons:cutting_board_button",
                    "infinitybuttons:skillet_button",
                    "infinitybuttons:cooking_pot_button",
                    "infinitybuttons:zoglin_trophy_button",
                    "infinitybuttons:skoglin_trophy_button",
                    "infinitybuttons:golden_trophy_button",
                    "infinitybuttons:blazier_button",
                    "infinitybuttons:potted_bullet_pepper_button",
                    "infinitybuttons:berry_jam_jar_button",
                    "infinitybuttons:terracotta_medium_pot_button",
                    "infinitybuttons:golden_medium_pot_button",
                    "infinitybuttons:blue_glazed_medium_pot_button",
                    "infinitybuttons:terracotta_cup_button",
                    "infinitybuttons:white_plate_button",
                    "infinitybuttons:service_bell_button"
            )) {
                assertTrue(cButtons.contains(expected), "c:buttons (" + kind + ") missing " + expected);
            }

            Set<String> mcWooden = readTagEntryIds(dataRoot.resolve("minecraft/tags/" + kind + "/wooden_buttons.json"));
            assertTrue(mcWooden.contains("#infinitybuttons:wooden_large_buttons"), "minecraft:wooden_buttons (" + kind + ") missing #infinitybuttons:wooden_large_buttons");

            Set<String> mcStone = readTagEntryIds(dataRoot.resolve("minecraft/tags/" + kind + "/stone_buttons.json"));
            assertTrue(mcStone.contains("#infinitybuttons:stone_large_buttons"), "minecraft:stone_buttons (" + kind + ") missing #infinitybuttons:stone_large_buttons");

            Set<String> mcButtons = readTagEntryIds(dataRoot.resolve("minecraft/tags/" + kind + "/buttons.json"));
            assertTrue(mcButtons.contains("#minecraft:wooden_buttons"), "minecraft:buttons (" + kind + ") missing #minecraft:wooden_buttons");
            assertTrue(mcButtons.contains("#infinitybuttons:large_buttons"), "minecraft:buttons (" + kind + ") missing #infinitybuttons:large_buttons");
        }
    }

    @Test
    void testDualLoaderConditionHeaderSingleAndMultipleMods() {
        JsonObject single = CompatDatapackConditions.createDualLoaderConditionHeader("biomesoplenty");

        JsonArray neoSingle = single.getAsJsonArray(CompatDatapackConditions.NEOFORGE_CONDITIONS_KEY);
        assertEquals(1, neoSingle.size());
        assertEquals(CompatDatapackConditions.NEOFORGE_MOD_LOADED_TYPE, neoSingle.get(0).getAsJsonObject().get("type").getAsString());
        assertEquals("biomesoplenty", neoSingle.get(0).getAsJsonObject().get("modid").getAsString());

        JsonArray fabricSingle = single.getAsJsonArray(CompatDatapackConditions.FABRIC_CONDITIONS_KEY);
        assertEquals(1, fabricSingle.size());
        JsonObject fabricObj = fabricSingle.get(0).getAsJsonObject();
        assertEquals(CompatDatapackConditions.FABRIC_ALL_MODS_LOADED_TYPE, fabricObj.get("condition").getAsString());
        assertEquals(1, fabricObj.getAsJsonArray("values").size());
        assertEquals("biomesoplenty", fabricObj.getAsJsonArray("values").get(0).getAsString());

        JsonObject multi = CompatDatapackConditions.createDualLoaderConditionHeader("biomesoplenty", "quark", "biomesoplenty");
        JsonArray neoMulti = multi.getAsJsonArray(CompatDatapackConditions.NEOFORGE_CONDITIONS_KEY);
        assertEquals(2, neoMulti.size());
        assertEquals("biomesoplenty", neoMulti.get(0).getAsJsonObject().get("modid").getAsString());
        assertEquals("quark", neoMulti.get(1).getAsJsonObject().get("modid").getAsString());

        JsonArray fabricValues = multi.getAsJsonArray(CompatDatapackConditions.FABRIC_CONDITIONS_KEY)
                .get(0).getAsJsonObject().getAsJsonArray("values");
        assertEquals(2, fabricValues.size());
        assertEquals("biomesoplenty", fabricValues.get(0).getAsString());
        assertEquals("quark", fabricValues.get(1).getAsString());
    }

    @Test
    void testApplyDualLoaderConditionsAndRecipeTemplate() {
        JsonObject original = new JsonObject();
        original.addProperty("type", "minecraft:crafting_shapeless");
        original.addProperty("category", "redstone");

        JsonObject wrapped = CompatDatapackConditions.applyDualLoaderConditions(original, "supplementaries");
        List<String> keys = new ArrayList<>(wrapped.keySet());
        assertEquals(CompatDatapackConditions.NEOFORGE_CONDITIONS_KEY, keys.get(0));
        assertEquals(CompatDatapackConditions.FABRIC_CONDITIONS_KEY, keys.get(1));
        assertEquals("type", keys.get(2));
        assertEquals("category", keys.get(3));
        assertFalse(original.has(CompatDatapackConditions.NEOFORGE_CONDITIONS_KEY), "Original JsonObject must not be mutated");

        JsonObject recipe = CompatDatapackConditions.createShapelessRecipeTemplate(
                List.of("regions_unexplored"),
                "redstone",
                "large_buttons",
                List.of("regions_unexplored:redwood_button", "#c:buttons"),
                "infinitybuttons:redwood_large_button",
                1
        );
        assertTrue(recipe.has(CompatDatapackConditions.NEOFORGE_CONDITIONS_KEY));
        assertTrue(recipe.has(CompatDatapackConditions.FABRIC_CONDITIONS_KEY));
        assertEquals("minecraft:crafting_shapeless", recipe.get("type").getAsString());
        assertEquals("regions_unexplored:redwood_button", recipe.getAsJsonArray("ingredients").get(0).getAsJsonObject().get("item").getAsString());
        assertEquals("c:buttons", recipe.getAsJsonArray("ingredients").get(1).getAsJsonObject().get("tag").getAsString());
        assertEquals("infinitybuttons:redwood_large_button", recipe.getAsJsonObject("result").get("id").getAsString());
        assertEquals(1, recipe.getAsJsonObject("result").get("count").getAsInt());

        String pretty = CompatDatapackConditions.toPrettyJson(recipe);
        assertTrue(pretty.endsWith("\n"), "Pretty JSON should end with LF newline");
        assertEquals(recipe, JsonParser.parseString(pretty).getAsJsonObject());

        assertThrows(IllegalArgumentException.class, () -> CompatDatapackConditions.createDualLoaderConditionHeader());
        assertThrows(IllegalArgumentException.class, () -> CompatDatapackConditions.createDualLoaderConditionHeader("  "));
        assertThrows(IllegalArgumentException.class, () -> CompatDatapackConditions.createShapelessRecipeTemplate(
                List.of("quark"), "redstone", null, List.of("quark:jasper"), "infinitybuttons:jasper_button", 0
        ));
    }

    @Test
    void testCompatBlockFactoryRegistrationAndModLoadedGating() {
        CompatBlockFactory factory = CompatBlockFactory.create("biomesoplenty");

        CompatMaterialSet fullWood = factory.registerWoodFamily("fir", MapColor.WOOD);
        assertEquals("biomesoplenty", fullWood.sourceModId());
        assertEquals("fir", fullWood.materialName());
        assertEquals(CompatMaterialKind.WOOD, fullWood.kind());
        assertFalse(fullWood.isEmpty());
        assertEquals(3, fullWood.blockEntries().size());
        assertEquals(3, fullWood.itemEntries().size());
        assertEquals("infinitybuttons:fir_button", fullWood.button().orElseThrow().getId().toString());
        assertEquals("infinitybuttons:fir_large_button", fullWood.largeButton().orElseThrow().getId().toString());
        assertEquals("infinitybuttons:fir_plank_secret_button", fullWood.secretButton().orElseThrow().getId().toString());

        CompatMaterialSet partialWood = factory.registerWoodFamily("redwood", MapColor.COLOR_RED, false, true, true);
        assertTrue(partialWood.button().isEmpty());
        assertEquals(2, partialWood.blockEntries().size());
        assertEquals(2, partialWood.itemEntries().size());

        CompatMaterialSet stone = factory.registerStoneFamily(
                "black_sandstone",
                MapColor.COLOR_BLACK,
                SoundType.STONE,
                1.5f,
                6.0f,
                "black_sandstone_tiles",
                CompatSecretButtonStyle.TILE,
                true,
                true,
                true
        );
        assertEquals(CompatMaterialKind.STONE, stone.kind());
        assertEquals("infinitybuttons:black_sandstone_tile_secret_button", stone.secretButton().orElseThrow().getId().toString());

        CompatMaterialSet metal = factory.registerMetalFamily("rose_gold", MapColor.COLOR_PINK, true, true);
        assertEquals(CompatMaterialKind.METAL, metal.kind());
        assertTrue(metal.secretButton().isEmpty());
        assertEquals(2, metal.blockEntries().size());

        assertEquals(10, factory.blockRegistry().getEntries().size());
        assertEquals(10, factory.itemRegistry().getEntries().size());

        IBPlatform unloadedPlatform = stubPlatform(Set.of("create"));
        IBPlatform loadedPlatform = stubPlatform(Set.of("biomesoplenty"));

        assertFalse(factory.isSourceModLoaded(unloadedPlatform));
        assertTrue(factory.isSourceModLoaded(loadedPlatform));

        AtomicInteger calls = new AtomicInteger();
        assertFalse(factory.runIfModLoaded(unloadedPlatform, calls::incrementAndGet));
        assertEquals(0, calls.get());
        assertTrue(factory.runIfModLoaded(loadedPlatform, calls::incrementAndGet));
        assertEquals(1, calls.get());
    }

    @Test
    void testCompatBlockFactoryFeedbackProfileHooksAndMetalFamilyFix() throws Exception {
        for (CompatSecretButtonStyle style : CompatSecretButtonStyle.values()) {
            assertNotNull(style.defaultFeedbackProfile(), () -> "Missing defaultFeedbackProfile for " + style);
            Block defaultBlock = constructTestBlock(() -> style.create(
                    testSecretProperties("test_default_" + style.name().toLowerCase(), MapColor.STONE, SoundType.STONE),
                    () -> Blocks.STONE
            ));
            assertSame(style.defaultFeedbackProfile(), ((MaterialFeedbackProvider) defaultBlock).getFeedbackProfile());

            Block overriddenBlock = constructTestBlock(() -> style.create(
                    testSecretProperties("test_override_" + style.name().toLowerCase(), MapColor.COLOR_YELLOW, SoundType.GRASS),
                    () -> Blocks.HAY_BLOCK,
                    ButtonFeedbackProfiles.SECRET_HAY
            ));
            assertSame(ButtonFeedbackProfiles.SECRET_HAY, ((MaterialFeedbackProvider) overriddenBlock).getFeedbackProfile());
        }

        // Verify metal family uses COMPAT_METAL (crisp metal click, NOT stone click)
        CompatBlockFactory factory = CompatBlockFactory.create("testmod");
        CompatMaterialSet metal = factory.registerMetalFamily("brass", MapColor.GOLD, true, true);
        Block metalButton = constructTestBlock(metal.button().orElseThrow()::createUnregisteredInstance);
        Block metalLargeButton = constructTestBlock(metal.largeButton().orElseThrow()::createUnregisteredInstance);
        assertSame(ButtonFeedbackProfiles.COMPAT_METAL, ((MaterialFeedbackProvider) metalButton).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.COMPAT_METAL, ((MaterialFeedbackProvider) metalLargeButton).getFeedbackProfile());

        Method getClickSound = metalButton.getClass().getDeclaredMethod("getClickSound", boolean.class);
        getClickSound.setAccessible(true);
        assertNotEquals(SoundEvents.STONE_BUTTON_CLICK_ON, getClickSound.invoke(metalButton, true),
                "Compat metal button must not use stone button click ON sound");
        assertNotEquals(SoundEvents.STONE_BUTTON_CLICK_OFF, getClickSound.invoke(metalButton, false),
                "Compat metal button must not use stone button click OFF sound");

        // Verify explicit feedback profile overrides on wood/stone/metal family helpers
        CompatMaterialSet customWood = factory.registerWoodFamily(
                "bamboo_mat",
                MapColor.SAND,
                SoundType.WOOL,
                "bamboo_mat_planks",
                true,
                false,
                true,
                ButtonFeedbackProfiles.SECRET_WOOL,
                ButtonFeedbackProfiles.SECRET_WOOL
        );
        ButtonFeedbackProfile woodBtnProfile = ((MaterialFeedbackProvider) constructTestBlock(customWood.button().orElseThrow()::createUnregisteredInstance)).getFeedbackProfile();
        ButtonFeedbackProfile woodSecretProfile = ((MaterialFeedbackProvider) constructTestBlock(customWood.secretButton().orElseThrow()::createUnregisteredInstance)).getFeedbackProfile();
        assertSame(ButtonFeedbackProfiles.SECRET_WOOL, woodBtnProfile);
        assertSame(ButtonFeedbackProfiles.SECRET_WOOL, woodSecretProfile);

        CompatMaterialSet customStone = factory.registerStoneFamily(
                "rose_quartz",
                MapColor.COLOR_PINK,
                SoundType.AMETHYST,
                1.5f,
                6.0f,
                "rose_quartz_tiles",
                CompatSecretButtonStyle.TILE,
                true,
                false,
                true,
                ButtonFeedbackProfiles.EMERALD,
                ButtonFeedbackProfiles.SECRET_CRYSTAL
        );
        assertSame(ButtonFeedbackProfiles.EMERALD, ((MaterialFeedbackProvider) constructTestBlock(customStone.button().orElseThrow()::createUnregisteredInstance)).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_CRYSTAL, ((MaterialFeedbackProvider) constructTestBlock(customStone.secretButton().orElseThrow()::createUnregisteredInstance)).getFeedbackProfile());
    }

    private static BlockBehaviour.Properties testSecretProperties(String name, MapColor mapColor, SoundType soundType) {
        return TestBlockFactory.withTestId(
                CompatBlockFactory.secretProperties(mapColor, soundType, false, 1.0f, 1.0f),
                name
        );
    }

    private static void validateConventionTagFile(
            Path repoRoot,
            Path file,
            Set<String> registeredResources,
            Set<String> optionalCompatResources,
            Set<String> definedTags,
            String kind,
            List<String> failures
    ) throws IOException {
        String rel = repoRoot.relativize(file).toString().replace('\\', '/');
        if (!Files.isRegularFile(file)) {
            failures.add("Missing expected convention tag file: " + rel);
            return;
        }
        JsonObject root = parseJsonObject(file);
        if (!root.has("replace") || root.get("replace").getAsBoolean()) {
            failures.add("Convention tag must declare \"replace\": false: " + rel);
        }
        if (!root.has("values") || !root.get("values").isJsonArray() || root.getAsJsonArray("values").isEmpty()) {
            failures.add("Convention tag must have non-empty 'values' array: " + rel);
            return;
        }

        for (JsonElement element : root.getAsJsonArray("values")) {
            String value;
            boolean isOptional = false;
            if (element.isJsonPrimitive()) {
                value = element.getAsString();
            } else if (element.isJsonObject() && element.getAsJsonObject().has("id")) {
                JsonObject obj = element.getAsJsonObject();
                value = obj.get("id").getAsString();
                isOptional = obj.has("required") && !obj.get("required").getAsBoolean();
            } else {
                failures.add("Invalid tag entry '" + element + "' in " + rel);
                continue;
            }

            if (value.startsWith("#" + MOD_NAMESPACE) || value.startsWith("#c:")) {
                String tagId = value.substring(1);
                if (!definedTags.contains(tagId)) {
                    failures.add("Unknown nested " + kind + " tag '" + value + "' in " + rel);
                }
            } else if (value.startsWith(MOD_NAMESPACE)) {
                String path = value.substring(MOD_NAMESPACE.length());
                if (!registeredResources.contains(path)) {
                    failures.add("Unknown mod " + kind + " '" + value + "' in " + rel);
                } else if (optionalCompatResources.contains(path) && !isOptional) {
                    failures.add("Optional compat " + kind + " '" + value + "' must set required=false in " + rel);
                }
            }
        }
    }

    private static Set<String> readTagEntryIds(Path file) throws IOException {
        JsonObject root = parseJsonObject(file);
        Set<String> ids = new LinkedHashSet<>();
        for (JsonElement element : root.getAsJsonArray("values")) {
            if (element.isJsonPrimitive()) {
                ids.add(element.getAsString());
            } else if (element.isJsonObject() && element.getAsJsonObject().has("id")) {
                ids.add(element.getAsJsonObject().get("id").getAsString());
            }
        }
        return ids;
    }

    private static Set<String> registeredBlockPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Block> holder : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        paths.addAll(optionalCompatBlockPaths());
        return paths;
    }

    private static Set<String> optionalCompatBlockPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Block> holder : CreateBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : MyNethersDelightBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : BopBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : SupplementariesBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : FarmersDelightBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : HandcraftedBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : WaystonesBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : AnotherFurnitureBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : DeeperDarkerBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : ExposureBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : AetherBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : TomsStorageBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : LootrBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : FriendsAndFoesBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : McwLightsBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : GalosphereBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : CobblemonBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : VineryBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : AdAstraBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : EternalStarlightBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : RegionsUnexploredBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : BwgBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : BumblezoneBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : CookingForBlockheadsBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : McwFurnituresBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : StorageDrawersBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : FishOfThievesBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : PfmCompatBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Block> holder : ToughAsNailsCompatBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        //? if neoforge {
        for (RegistryEntry<? extends Block> holder : TwilightForestBlocks.BLOCKS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        //?} else {
        /*paths.addAll(CompatTestIds.NEOFORGE_ONLY_TWILIGHT_FOREST_IDS);
        *///?}
        return paths;
    }

    private static Set<String> registeredItemPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Item> holder : InfinityButtonsItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        paths.addAll(optionalCompatItemPaths());
        return paths;
    }

    private static Set<String> optionalCompatItemPaths() {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Item> holder : CreateItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : MyNethersDelightItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : BopItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : SupplementariesItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : FarmersDelightItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : HandcraftedItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : WaystonesItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : AnotherFurnitureItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : DeeperDarkerItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : ExposureItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : AetherItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : TomsStorageItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : LootrItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : FriendsAndFoesItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : McwLightsItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : GalosphereItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : CobblemonItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : VineryItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : AdAstraItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : EternalStarlightItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : RegionsUnexploredItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : BwgItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : BumblezoneItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : CookingForBlockheadsItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : McwFurnituresItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : StorageDrawersItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : FishOfThievesItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : PfmCompatItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        for (RegistryEntry<? extends Item> holder : ToughAsNailsCompatItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        //? if neoforge {
        for (RegistryEntry<? extends Item> holder : TwilightForestItems.ITEMS.getEntries()) {
            paths.add(holder.getId().getPath());
        }
        //?} else {
        /*paths.addAll(CompatTestIds.NEOFORGE_ONLY_TWILIGHT_FOREST_IDS);
        *///?}
        return paths;
    }

    private static Set<String> collectTagIds(Path dataRoot, String kind) throws IOException {
        Set<String> tagIds = new TreeSet<>();
        Map<String, Path> roots = new LinkedHashMap<>();
        roots.put("infinitybuttons", dataRoot.resolve("infinitybuttons/tags/" + kind));
        roots.put("minecraft", dataRoot.resolve("minecraft/tags/" + kind));
        roots.put("c", dataRoot.resolve("c/tags/" + kind));

        for (Map.Entry<String, Path> entry : roots.entrySet()) {
            Path dir = entry.getValue();
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".json"))
                        .forEach(file -> {
                            String rel = dir.relativize(file).toString().replace('\\', '/');
                            String id = rel.substring(0, rel.length() - 5);
                            tagIds.add(entry.getKey() + ":" + id);
                        });
            }
        }
        return tagIds;
    }

    private static JsonObject parseJsonObject(Path file) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        return JsonParser.parseString(content).getAsJsonObject();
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

    private static IBPlatform stubPlatform(Set<String> loadedMods) {
        return new IBPlatform() {
            @Override
            public boolean isClient() {
                return false;
            }

            @Override
            public Path getConfigDir() {
                return Path.of(".");
            }

            @Override
            public boolean isModLoaded(String modId) {
                return loadedMods.contains(modId);
            }

            @Override
            public boolean canAxeWaxOff(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canAxeScrape(ItemStack stack) {
                return false;
            }

            @Override
            public void sendToServer(CustomPacketPayload payload) {
            }

            @Override
            public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
            }
        };
    }
}
