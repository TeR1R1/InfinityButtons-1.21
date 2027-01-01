package net.larsmans.infinitybuttons.compat.toughasnails;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
class ToughAsNailsCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllFourVariantsHaveExpectedPropertiesShapesRenderLayersLightAndZeroBlockEntity() {
        assertEquals(4, ToughAsNailsSecretButton.Variant.values().length,
                "Expected exactly 4 Tough As Nails secret button variants");
        assertEquals(4, ToughAsNailsCompatBlocks.BLOCKS.getEntries().size(),
                "Expected 4 Tough As Nails registered blocks");
        assertEquals(4, ToughAsNailsCompatItems.ITEMS.getEntries().size(),
                "Expected 4 Tough As Nails registered items");

        for (RegistryEntry<? extends Block> entry : ToughAsNailsCompatBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof ToughAsNailsSecretButton,
                    () -> "Expected ToughAsNailsSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Tough As Nails compat blocks must remain zero-BlockEntity: " + entry.getId());

            ToughAsNailsSecretButton button = (ToughAsNailsSecretButton) rawBlock;
            ToughAsNailsSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertEquals(variant.isCutout(), button.isCutout());
            assertEquals(variant.isTranslucent(), button.isTranslucent());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "ToughAsNailsSecretButton must use non-recessed pulse curve: " + variant.blockId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button),
                    () -> "Tough As Nails secret button must classify as SECRET_BUTTON: " + variant.blockId());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(button),
                    () -> "Tough As Nails secret button must be included in recipe viewer secret info: " + variant.blockId());

            if (variant.isTranslucent()) {
                assertEquals(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, BlockRenderLayerHelper.classify(button));
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            } else if (variant.isCutout()) {
                assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button));
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));
            } else {
                assertNull(BlockRenderLayerHelper.classify(button));
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            }

            BlockState unpressed = button.defaultBlockState().setValue(ToughAsNailsSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(ToughAsNailsSecretButton.PRESSED, true);
            assertEquals(variant.unpressedLightLevel(), unpressed.getLightEmission(),
                    () -> "Unpressed light emission mismatch for " + variant.blockId());
            assertEquals(variant.pressedLightLevel(), pressed.getLightEmission(),
                    () -> "Pressed light emission mismatch for " + variant.blockId());

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(ToughAsNailsSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(ToughAsNailsSecretButton.FACING, facing);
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
                    () -> "When toughasnails is absent, resolveDustBlock must return fallback for " + variant.blockId());
            assertSame(variant.pressSound(), button.getClickSound(true),
                    () -> "Unexpected press sound for " + variant.blockId());
            assertSame(variant.releaseSound(), button.getClickSound(false),
                    () -> "Unexpected release sound for " + variant.blockId());
        }
    }

    @Test
    void testVariantSpecsShapesLightLevelsAndDisguiseResolution() {
        assertVariantSpec(
                ToughAsNailsSecretButton.Variant.TEMPERATURE_GAUGE,
                "tan_temperature_gauge_secret_button",
                "temperature_gauge",
                20,
                true,
                false,
                0,
                0,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF
        );
        assertVariantSpec(
                ToughAsNailsSecretButton.Variant.THERMOREGULATOR,
                "tan_thermoregulator_secret_button",
                "thermoregulator",
                30,
                false,
                false,
                0,
                7,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE
        );
        assertVariantSpec(
                ToughAsNailsSecretButton.Variant.WATER_PURIFIER,
                "tan_water_purifier_secret_button",
                "water_purifier",
                30,
                true,
                false,
                0,
                0,
                SoundEvents.WATER_AMBIENT,
                SoundEvents.BUCKET_FILL
        );
        assertVariantSpec(
                ToughAsNailsSecretButton.Variant.RAIN_COLLECTOR,
                "tan_rain_collector_secret_button",
                "rain_collector",
                25,
                false,
                true,
                0,
                0,
                SoundEvents.BUCKET_FILL,
                SoundEvents.BUCKET_EMPTY
        );

        // Temperature gauge matches template_daylight_detector 6/16 slab height
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            assertBounds(ToughAsNailsSecretButton.Variant.TEMPERATURE_GAUGE.shapeFor(facing), 0, 0, 0, 16, 6, 16);
            assertBounds(ToughAsNailsSecretButton.Variant.THERMOREGULATOR.shapeFor(facing), 0, 0, 0, 16, 16, 16);
            assertBounds(ToughAsNailsSecretButton.Variant.WATER_PURIFIER.shapeFor(facing), 0, 0, 0, 16, 16, 16);
            assertBounds(ToughAsNailsSecretButton.Variant.RAIN_COLLECTOR.shapeFor(facing), 0, 0, 0, 16, 16, 16);
        }

        // Disguise resolution with mock target block
        ToughAsNailsSecretButton disguised = TestBlockFactory.constructTestBlock(
                () -> new ToughAsNailsSecretButton(
                        TestBlockFactory.testBlockProperties("test_disguise_tan"),
                        ToughAsNailsSecretButton.Variant.THERMOREGULATOR,
                        () -> Blocks.FURNACE
                )
        );
        BlockState disguisedState = DisguiseHelper.resolveDisguiseState(
                disguised.defaultBlockState().setValue(ToughAsNailsSecretButton.FACING, Direction.EAST)
        );
        assertNotNull(disguisedState);
        assertSame(Blocks.FURNACE, disguisedState.getBlock());
        assertEquals(Direction.EAST, disguisedState.getValue(ToughAsNailsSecretButton.FACING));
        assertSame(Blocks.FURNACE, disguised.resolveDustBlock());
    }

    @Test
    void testZeroCustomAssetsSafeCrossVersionModelsAndNoRenamedLegacyPaths() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("toughasnails")),
                "toughasnails compat must not create custom block models under models/block/toughasnails/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().startsWith("tan_"));
            assertFalse(anyModel,
                    "toughasnails compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("tan_") || path.toString().contains("toughasnails"));
            assertFalse(anyTexture,
                    "toughasnails compat must not create any custom texture files under textures/");
        }

        Path staticItemsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/items");
        if (Files.isDirectory(staticItemsDir)) {
            try (Stream<Path> walk = Files.walk(staticItemsDir)) {
                boolean anyStaticItemDef = walk.filter(Files::isRegularFile)
                        .anyMatch(path -> path.getFileName().toString().startsWith("tan_"));
                assertFalse(anyStaticItemDef,
                        "toughasnails compat must not commit static assets/infinitybuttons/items/*.json files");
            }
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedUnpressedModels = Map.of(
                "tan_temperature_gauge_secret_button", "toughasnails:block/temperature_gauge",
                "tan_thermoregulator_secret_button", "toughasnails:block/thermoregulator_cooling_active",
                "tan_water_purifier_secret_button", "toughasnails:block/water_purifier",
                "tan_rain_collector_secret_button", "toughasnails:block/rain_collector_level1"
        );
        Map<String, String> expectedPressedModels = Map.of(
                "tan_temperature_gauge_secret_button", "toughasnails:block/temperature_gauge_inverted",
                "tan_thermoregulator_secret_button", "toughasnails:block/thermoregulator_heating_active",
                "tan_water_purifier_secret_button", "toughasnails:block/water_purifier_filtering",
                "tan_rain_collector_secret_button", "toughasnails:block/rain_collector_level3"
        );

        for (ToughAsNailsSecretButton.Variant variant : ToughAsNailsSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            String bsRaw = Files.readString(bsFile, StandardCharsets.UTF_8);
            assertFalse(bsRaw.contains("thermoregulator_inactive"),
                    () -> "Must never reference 1.21.4+-renamed thermoregulator_inactive in " + bsFile);
            assertFalse(bsRaw.contains("rain_collector_empty"),
                    () -> "Must never reference 1.21.4+-renamed rain_collector_empty in " + bsFile);

            JsonObject variants = JsonParser.parseString(bsRaw)
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);

            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("toughasnails:block/"),
                        () -> "Expected native toughasnails:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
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
            String itemRaw = Files.readString(itemModelFile, StandardCharsets.UTF_8);
            assertFalse(itemRaw.contains("thermoregulator_inactive"));
            assertFalse(itemRaw.contains("rain_collector_empty"));
            JsonObject itemModel = JsonParser.parseString(itemRaw).getAsJsonObject();
            assertEquals(unpressedModel, itemModel.get("parent").getAsString(),
                    () -> "Unexpected item model parent for " + variant.blockId());
        }
    }

    @Test
    void testConditionalRecipesAdvancementsLootTablesTagsAndSevenLanguageTranslations() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path recipesDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/recipe/compat/toughasnails");
        Path advDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/recipe/redstone");
        Path lootDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/loot_table/blocks");
        Path langDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/lang");

        for (ToughAsNailsSecretButton.Variant variant : ToughAsNailsSecretButton.Variant.values()) {
            Path recipeFile = recipesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(recipeFile), () -> "Missing recipe: " + recipeFile);
            JsonObject recipeJson = JsonParser.parseString(Files.readString(recipeFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("toughasnails",
                    recipeJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("toughasnails",
                    recipeJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
            assertEquals("toughasnails:" + variant.disguiseTargetPath(),
                    recipeJson.getAsJsonArray("ingredients").get(0).getAsJsonObject().get("item").getAsString());
            assertEquals("infinitybuttons:" + variant.blockId(),
                    recipeJson.getAsJsonObject("result").get("id").getAsString());

            Path advFile = advDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(advFile), () -> "Missing advancement: " + advFile);
            JsonObject advJson = JsonParser.parseString(Files.readString(advFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("toughasnails",
                    advJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("toughasnails",
                    advJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());

            Path lootFile = lootDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(lootFile), () -> "Missing loot table: " + lootFile);
            JsonObject lootJson = JsonParser.parseString(Files.readString(lootFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("toughasnails",
                    lootJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("toughasnails",
                    lootJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
        }

        for (String lang : List.of("en_us", "zh_cn", "de_de", "es_es", "ja_jp", "ko_kr", "nl_nl")) {
            JsonObject langJson = JsonParser.parseString(
                    Files.readString(langDir.resolve(lang + ".json"), StandardCharsets.UTF_8)
            ).getAsJsonObject();
            for (ToughAsNailsSecretButton.Variant variant : ToughAsNailsSecretButton.Variant.values()) {
                String key = "block.infinitybuttons." + variant.blockId();
                assertTrue(langJson.has(key), () -> "Missing translation key " + key + " in " + lang + ".json");
                assertFalse(langJson.get(key).getAsString().isBlank(),
                        () -> "Blank translation for " + key + " in " + lang + ".json");
            }
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void assertVariantSpec(
            ToughAsNailsSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            boolean expectedCutout,
            boolean expectedTranslucent,
            int expectedUnpressedLight,
            int expectedPressedLight,
            SoundEvent expectedPressSound,
            SoundEvent expectedReleaseSound
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertEquals(expectedCutout, variant.isCutout());
        assertEquals(expectedTranslucent, variant.isTranslucent());
        assertEquals(expectedUnpressedLight, variant.unpressedLightLevel());
        assertEquals(expectedPressedLight, variant.pressedLightLevel());
        assertEquals(expectedUnpressedLight, variant.lightLevel(false));
        assertEquals(expectedPressedLight, variant.lightLevel(true));
        assertSame(expectedPressSound, variant.pressSound());
        assertSame(expectedReleaseSound, variant.releaseSound());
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
