package net.larsmans.infinitybuttons.compat.pfm;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class PfmCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllSixVariantsHaveExpectedPropertiesShapesCutoutRenderLayerAndZeroBlockEntity() {
        assertEquals(6, PfmSecretButton.Variant.values().length,
                "Expected exactly 6 PFM secret button variants");
        assertEquals(6, PfmCompatBlocks.BLOCKS.getEntries().size(),
                "Expected 6 PFM registered blocks");
        assertEquals(6, PfmCompatItems.ITEMS.getEntries().size(),
                "Expected 6 PFM registered items");

        for (RegistryEntry<? extends Block> entry : PfmCompatBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof PfmSecretButton,
                    () -> "Expected PfmSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "PFM compat blocks must remain zero-BlockEntity: " + entry.getId());

            PfmSecretButton button = (PfmSecretButton) rawBlock;
            PfmSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertTrue(variant.isCutout(), () -> "Expected CUTOUT flag for " + variant.blockId());
            assertTrue(button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "PfmSecretButton must use non-recessed pulse curve: " + variant.blockId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button),
                    () -> "PFM secret button must classify as SECRET_BUTTON: " + variant.blockId());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(button),
                    () -> "PFM secret button must be included in recipe viewer secret info: " + variant.blockId());

            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                    () -> "PFM variant must classify as CUTOUT render layer: " + variant.blockId());
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));

            BlockState unpressed = button.defaultBlockState().setValue(PfmSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(PfmSecretButton.PRESSED, true);
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(PfmSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(PfmSecretButton.FACING, facing);
                VoxelShape expectedShape = variant.shapeFor(facing);
                assertNotNull(expectedShape);
                assertEquals(
                        expectedShape.bounds(),
                        button.getShape(unpressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                        () -> "Unpressed shape mismatch for " + variant.blockId() + " facing " + facing
                );
                assertEquals(
                        expectedShape.bounds(),
                        button.getShape(pressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                        () -> "Pressed shape mismatch for " + variant.blockId() + " facing " + facing
                );
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When pfm is absent, resolveDustBlock must return fallback for " + variant.blockId());
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "When pfm is absent, press sound must fall back cleanly for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "When pfm is absent, release sound must fall back cleanly for " + variant.blockId());
        }
    }

    @Test
    void testNativeSoundsFallbackShapesAndDisguiseResolution() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("pfm", "microwave_beep"),
                PfmSecretButton.SOUND_MICROWAVE_BEEP
        );

        SoundEvent resolvedMicrowave = CompatSoundHelper.resolve(
                PfmSecretButton.SOUND_MICROWAVE_BEEP,
                SoundEvents.NOTE_BLOCK_BELL.value()
        );
        assertSame(SoundEvents.NOTE_BLOCK_BELL.value(), resolvedMicrowave);

        assertVariantSpec(
                PfmSecretButton.Variant.IRON_MICROWAVE,
                "pfm_iron_microwave_secret_button",
                "iron_microwave",
                30,
                PfmSecretButton.SOUND_MICROWAVE_BEEP,
                SoundEvents.NOTE_BLOCK_BELL.value(),
                SoundEvents.IRON_TRAPDOOR_CLOSE
        );
        assertVariantSpec(
                PfmSecretButton.Variant.IRON_TOASTER,
                "pfm_iron_toaster_secret_button",
                "iron_toaster",
                25,
                null,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE
        );
        assertVariantSpec(
                PfmSecretButton.Variant.LIGHT_SWITCH,
                "pfm_light_switch_secret_button",
                "light_switch",
                20,
                null,
                SoundEvents.LEVER_CLICK,
                SoundEvents.LEVER_CLICK
        );
        assertVariantSpec(
                PfmSecretButton.Variant.TRASHCAN,
                "pfm_trashcan_secret_button",
                "trashcan",
                25,
                null,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE
        );
        assertVariantSpec(
                PfmSecretButton.Variant.SHOWER_HANDLE,
                "pfm_shower_handle_secret_button",
                "basic_shower_handle",
                25,
                null,
                SoundEvents.WATER_AMBIENT,
                SoundEvents.STONE_BUTTON_CLICK_OFF
        );
        assertVariantSpec(
                PfmSecretButton.Variant.IRON_STOVE,
                "pfm_iron_stove_secret_button",
                "iron_stove",
                30,
                null,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE
        );

        // Microwave rotates across all four horizontal facings
        assertBounds(PfmSecretButton.Variant.IRON_MICROWAVE.shapeFor(Direction.NORTH), 1, 0, 3, 15, 10, 15);
        assertBounds(PfmSecretButton.Variant.IRON_MICROWAVE.shapeFor(Direction.EAST), 1, 0, 1, 13, 10, 15);
        assertBounds(PfmSecretButton.Variant.IRON_MICROWAVE.shapeFor(Direction.SOUTH), 1, 0, 1, 15, 10, 13);
        assertBounds(PfmSecretButton.Variant.IRON_MICROWAVE.shapeFor(Direction.WEST), 3, 0, 1, 15, 10, 15);

        // Countertop toaster
        assertBounds(PfmSecretButton.Variant.IRON_TOASTER.shapeFor(Direction.NORTH), 4, 0, 5, 12, 6, 11);
        assertBounds(PfmSecretButton.Variant.IRON_TOASTER.shapeFor(Direction.EAST), 5, 0, 4, 11, 6, 12);

        // Wall-mounted light switch
        assertBounds(PfmSecretButton.Variant.LIGHT_SWITCH.shapeFor(Direction.NORTH), 5, 5, 14, 11, 11, 16);
        assertBounds(PfmSecretButton.Variant.LIGHT_SWITCH.shapeFor(Direction.EAST), 0, 5, 5, 2, 11, 11);
        assertBounds(PfmSecretButton.Variant.LIGHT_SWITCH.shapeFor(Direction.SOUTH), 5, 5, 0, 11, 11, 2);
        assertBounds(PfmSecretButton.Variant.LIGHT_SWITCH.shapeFor(Direction.WEST), 14, 5, 5, 16, 11, 11);

        // Standing trashcan
        assertBounds(PfmSecretButton.Variant.TRASHCAN.shapeFor(Direction.NORTH), 3, 0, 3, 13, 13, 13);

        // Wall-mounted shower handle
        assertBounds(PfmSecretButton.Variant.SHOWER_HANDLE.shapeFor(Direction.NORTH), 5, 5, 12, 11, 11, 16);
        assertBounds(PfmSecretButton.Variant.SHOWER_HANDLE.shapeFor(Direction.EAST), 0, 5, 5, 4, 11, 11);
        assertBounds(PfmSecretButton.Variant.SHOWER_HANDLE.shapeFor(Direction.SOUTH), 5, 5, 0, 11, 11, 4);
        assertBounds(PfmSecretButton.Variant.SHOWER_HANDLE.shapeFor(Direction.WEST), 12, 5, 5, 16, 11, 11);

        // Full-block iron stove
        assertBounds(PfmSecretButton.Variant.IRON_STOVE.shapeFor(Direction.NORTH), 0, 0, 0, 16, 16, 16);

        // Disguise resolution with mock target block
        PfmSecretButton disguised = TestBlockFactory.constructTestBlock(
                () -> new PfmSecretButton(
                        TestBlockFactory.testBlockProperties("test_disguise_pfm"),
                        PfmSecretButton.Variant.IRON_MICROWAVE,
                        () -> Blocks.FURNACE
                )
        );
        BlockState disguisedState = DisguiseHelper.resolveDisguiseState(
                disguised.defaultBlockState().setValue(PfmSecretButton.FACING, Direction.EAST)
        );
        assertNotNull(disguisedState);
        assertSame(Blocks.FURNACE, disguisedState.getBlock());
        assertEquals(Direction.EAST, disguisedState.getValue(PfmSecretButton.FACING));
        assertSame(Blocks.FURNACE, disguised.resolveDustBlock());
    }

    @Test
    void testZeroCustomAssetsAndNativeDualStateBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("pfm")),
                "pfm compat must not create custom block models under models/block/pfm/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("pfm_"));
            assertFalse(anyModel,
                    "pfm compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("pfm_"));
            assertFalse(anyTexture,
                    "pfm compat must not create any custom texture files under textures/");
        }

        Path staticItemsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/items");
        if (Files.isDirectory(staticItemsDir)) {
            try (Stream<Path> walk = Files.walk(staticItemsDir)) {
                boolean anyStaticItemDef = walk.filter(Files::isRegularFile)
                        .anyMatch(path -> path.getFileName().toString().startsWith("pfm_"));
                assertFalse(anyStaticItemDef,
                        "pfm compat must not commit static assets/infinitybuttons/items/*.json files");
            }
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedUnpressedModels = Map.of(
                "pfm_iron_microwave_secret_button", "pfm:block/iron_microwave/iron_microwave",
                "pfm_iron_toaster_secret_button", "pfm:block/iron_toaster/iron_toaster_off",
                "pfm_light_switch_secret_button", "pfm:block/light_switch/light_switch",
                "pfm_trashcan_secret_button", "pfm:block/trashcan/trashcan",
                "pfm_shower_handle_secret_button", "pfm:block/shower/shower_handle",
                "pfm_iron_stove_secret_button", "pfm:block/iron_stove"
        );
        Map<String, String> expectedPressedModels = Map.of(
                "pfm_iron_microwave_secret_button", "pfm:block/iron_microwave/iron_microwave_open",
                "pfm_iron_toaster_secret_button", "pfm:block/iron_toaster/iron_toaster_on",
                "pfm_light_switch_secret_button", "pfm:block/light_switch/light_switch_on",
                "pfm_trashcan_secret_button", "pfm:block/trashcan/trashcan_open",
                "pfm_shower_handle_secret_button", "pfm:block/shower/shower_handle_open",
                "pfm_iron_stove_secret_button", "pfm:block/iron_stove_open"
        );

        for (PfmSecretButton.Variant variant : PfmSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);

            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("pfm:block/"),
                        () -> "Expected native pfm:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }

            String unpressedModel = expectedUnpressedModels.get(variant.blockId());
            String pressedModel = expectedPressedModels.get(variant.blockId());
            assertEquals(unpressedModel, variants.getAsJsonObject("pressed=false,facing=north").get("model").getAsString());
            assertEquals(pressedModel, variants.getAsJsonObject("pressed=true,facing=north").get("model").getAsString());
            assertFalse(variants.getAsJsonObject("pressed=false,facing=north").has("y"));
            assertEquals(90, variants.getAsJsonObject("pressed=false,facing=east").get("y").getAsInt());
            assertEquals(180, variants.getAsJsonObject("pressed=false,facing=south").get("y").getAsInt());
            assertEquals(270, variants.getAsJsonObject("pressed=false,facing=west").get("y").getAsInt());

            Path itemModelFile = itemModelsDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(itemModelFile), () -> "Missing item model: " + itemModelFile);
            JsonObject itemModel = JsonParser.parseString(Files.readString(itemModelFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals(unpressedModel, itemModel.get("parent").getAsString(),
                    () -> "Unexpected item model parent for " + variant.blockId());
        }
    }

    @Test
    void testConditionalRecipesAdvancementsLootTablesTagsAndSevenLanguageTranslations() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path recipesDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/recipe/compat/pfm");
        Path advDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/recipe/redstone");
        Path lootDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/loot_table/blocks");
        Path langDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/lang");

        for (PfmSecretButton.Variant variant : PfmSecretButton.Variant.values()) {
            Path recipeFile = recipesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(recipeFile), () -> "Missing recipe: " + recipeFile);
            JsonObject recipeJson = JsonParser.parseString(Files.readString(recipeFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("pfm",
                    recipeJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("pfm",
                    recipeJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
            assertEquals("pfm:" + variant.disguiseTargetPath(),
                    recipeJson.getAsJsonArray("ingredients").get(0).getAsJsonObject().get("item").getAsString());
            assertEquals("infinitybuttons:" + variant.blockId(),
                    recipeJson.getAsJsonObject("result").get("id").getAsString());

            Path advFile = advDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(advFile), () -> "Missing advancement: " + advFile);
            JsonObject advJson = JsonParser.parseString(Files.readString(advFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("pfm",
                    advJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("pfm",
                    advJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());

            Path lootFile = lootDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(lootFile), () -> "Missing loot table: " + lootFile);
            JsonObject lootJson = JsonParser.parseString(Files.readString(lootFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("pfm",
                    lootJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("pfm",
                    lootJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
        }

        for (String lang : List.of("en_us", "zh_cn", "de_de", "es_es", "ja_jp", "ko_kr", "nl_nl")) {
            JsonObject langJson = JsonParser.parseString(
                    Files.readString(langDir.resolve(lang + ".json"), StandardCharsets.UTF_8)
            ).getAsJsonObject();
            for (PfmSecretButton.Variant variant : PfmSecretButton.Variant.values()) {
                String key = "block.infinitybuttons." + variant.blockId();
                assertTrue(langJson.has(key), () -> "Missing translation key " + key + " in " + lang + ".json");
                assertFalse(langJson.get(key).getAsString().isBlank(),
                        () -> "Blank translation for " + key + " in " + lang + ".json");
            }
        }
    }

    private static void assertVariantSpec(
            PfmSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            ResourceLocation expectedPressSoundId,
            SoundEvent expectedFallbackPress,
            SoundEvent expectedFallbackRelease
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertTrue(variant.isCutout());
        assertEquals(expectedPressSoundId, variant.pressSoundId());
        assertNull(variant.releaseSoundId());
        assertSame(expectedFallbackPress, variant.fallbackPressSound());
        assertSame(expectedFallbackRelease, variant.fallbackReleaseSound());
    }

    private static void assertBounds(
            VoxelShape shape,
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ
    ) {
        AABB bounds = shape.bounds();
        assertEquals(minX / 16.0, bounds.minX, EPSILON);
        assertEquals(minY / 16.0, bounds.minY, EPSILON);
        assertEquals(minZ / 16.0, bounds.minZ, EPSILON);
        assertEquals(maxX / 16.0, bounds.maxX, EPSILON);
        assertEquals(maxY / 16.0, bounds.maxY, EPSILON);
        assertEquals(maxZ / 16.0, bounds.maxZ, EPSILON);
    }

    private static Path findRepositoryRoot() {
        Path current = Path.of("").toAbsolutePath();
        for (int depth = 0; depth < 6 && current != null; depth++) {
            if (Files.isDirectory(current.resolve("src/main/resources"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }
}
