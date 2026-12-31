package net.larsmans.infinitybuttons.compat.storagedrawers;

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
class StorageDrawersCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllSixVariantsHaveExpectedPropertiesShapesRenderLayersAndZeroBlockEntity() {
        assertEquals(6, StorageDrawersSecretButton.Variant.values().length,
                "Expected exactly 6 Storage Drawers secret button variants");
        assertEquals(6, StorageDrawersBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Storage Drawers registered blocks");
        assertEquals(6, StorageDrawersItems.ITEMS.getEntries().size(),
                "Expected 6 Storage Drawers registered items");

        int mechanicalCount = 0;
        int woodCount = 0;

        for (RegistryEntry<? extends Block> entry : StorageDrawersBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof StorageDrawersSecretButton,
                    () -> "Expected StorageDrawersSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Storage Drawers compat blocks must remain zero-BlockEntity: " + entry.getId());

            StorageDrawersSecretButton button = (StorageDrawersSecretButton) rawBlock;
            StorageDrawersSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertEquals(variant.isCutout(), button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "StorageDrawersSecretButton must use non-recessed pulse curve: " + variant.blockId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button),
                    () -> "Storage Drawers secret button must classify as SECRET_BUTTON: " + variant.blockId());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(button),
                    () -> "Storage Drawers secret button must be included in recipe viewer secret info: " + variant.blockId());

            BlockState unpressed = button.defaultBlockState().setValue(StorageDrawersSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(StorageDrawersSecretButton.PRESSED, true);

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(StorageDrawersSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(StorageDrawersSecretButton.FACING, facing);
                VoxelShape expectedShape = variant.shapeFor(facing);
                assertNotNull(expectedShape);
                assertBounds(expectedShape, 0, 0, 0, 16, 16, 16);
                assertEquals(
                        expectedShape.bounds(),
                        button.getShape(unpressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                        () -> "Unpressed shape must match full block for " + variant.blockId()
                );
                assertEquals(
                        expectedShape.bounds(),
                        button.getShape(pressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                        () -> "Pressed shape must match full block for " + variant.blockId()
                );
            }

            assertNull(BlockRenderLayerHelper.classify(button),
                    () -> "Solid Storage Drawers variant must classify as null render layer: " + variant.blockId());
            assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When storagedrawers is absent, resolveDustBlock must return fallback for " + variant.blockId());

            if (variant.isMechanical()) {
                mechanicalCount++;
                assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, button.getClickSound(true));
                assertSame(SoundEvents.IRON_TRAPDOOR_CLOSE, button.getClickSound(false));
                assertSame(Blocks.STONE_BRICKS, variant.fallbackDustBlock());
            } else {
                woodCount++;
                assertSame(SoundEvents.BARREL_OPEN, button.getClickSound(true));
                assertSame(SoundEvents.BARREL_CLOSE, button.getClickSound(false));
                assertSame(Blocks.OAK_PLANKS, variant.fallbackDustBlock());
            }
        }

        assertEquals(3, mechanicalCount, "Expected 3 stone/mechanical Storage Drawers variants");
        assertEquals(3, woodCount, "Expected 3 oak drawer Storage Drawers variants");
    }

    @Test
    void testSpecificVariantContractsAndDisguiseResolution() {
        assertVariantSpec(
                StorageDrawersSecretButton.Variant.CONTROLLER,
                "storagedrawers_controller_secret_button",
                "controller",
                30,
                true
        );
        assertVariantSpec(
                StorageDrawersSecretButton.Variant.CONTROLLER_IO,
                "storagedrawers_controller_io_secret_button",
                "controller_io",
                30,
                true
        );
        assertVariantSpec(
                StorageDrawersSecretButton.Variant.COMPACTING_DRAWER,
                "storagedrawers_compacting_drawer_secret_button",
                "compacting_drawers_3",
                30,
                true
        );
        assertVariantSpec(
                StorageDrawersSecretButton.Variant.OAK_FULL_DRAWERS_1,
                "storagedrawers_oak_full_drawers_1_secret_button",
                "oak_full_drawers_1",
                25,
                false
        );
        assertVariantSpec(
                StorageDrawersSecretButton.Variant.OAK_FULL_DRAWERS_2,
                "storagedrawers_oak_full_drawers_2_secret_button",
                "oak_full_drawers_2",
                25,
                false
        );
        assertVariantSpec(
                StorageDrawersSecretButton.Variant.OAK_FULL_DRAWERS_4,
                "storagedrawers_oak_full_drawers_4_secret_button",
                "oak_full_drawers_4",
                25,
                false
        );

        StorageDrawersSecretButton disguised = TestBlockFactory.constructTestBlock(
                () -> new StorageDrawersSecretButton(
                        TestBlockFactory.testBlockProperties("test_disguise_storagedrawers"),
                        StorageDrawersSecretButton.Variant.COMPACTING_DRAWER,
                        () -> Blocks.FURNACE
                )
        );
        BlockState disguisedState = DisguiseHelper.resolveDisguiseState(
                disguised.defaultBlockState().setValue(StorageDrawersSecretButton.FACING, Direction.EAST)
        );
        assertNotNull(disguisedState);
        assertSame(Blocks.FURNACE, disguisedState.getBlock());
        assertEquals(Direction.EAST, disguisedState.getValue(StorageDrawersSecretButton.FACING));
        assertSame(Blocks.FURNACE, disguised.resolveDustBlock());
    }

    @Test
    void testZeroCustomBlockModelsAndNativeDualStateBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("storagedrawers")),
                "storagedrawers compat must not create custom block models under models/block/storagedrawers/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyStorageDrawersModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("storagedrawers"));
            assertFalse(anyStorageDrawersModel,
                    "storagedrawers compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyStorageDrawersTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("storagedrawers"));
            assertFalse(anyStorageDrawersTexture,
                    "storagedrawers compat must not create any custom texture files under textures/");
        }

        Path staticItemsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/items");
        if (Files.isDirectory(staticItemsDir)) {
            try (Stream<Path> walk = Files.walk(staticItemsDir)) {
                boolean anyStaticItemDef = walk.filter(Files::isRegularFile)
                        .anyMatch(path -> path.getFileName().toString().contains("storagedrawers"));
                assertFalse(anyStaticItemDef,
                        "storagedrawers compat must not commit static assets/infinitybuttons/items/*.json files");
            }
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedUnpressedModels = Map.of(
                "storagedrawers_controller_secret_button", "storagedrawers:block/controller",
                "storagedrawers_controller_io_secret_button", "storagedrawers:block/controller_io",
                "storagedrawers_compacting_drawer_secret_button", "storagedrawers:block/full_compdrawers_3_open1",
                "storagedrawers_oak_full_drawers_1_secret_button", "storagedrawers:block/oak_full_drawers_1",
                "storagedrawers_oak_full_drawers_2_secret_button", "storagedrawers:block/oak_full_drawers_2",
                "storagedrawers_oak_full_drawers_4_secret_button", "storagedrawers:block/oak_full_drawers_4"
        );
        Map<String, String> expectedPressedModels = Map.of(
                "storagedrawers_controller_secret_button", "storagedrawers:block/controller",
                "storagedrawers_controller_io_secret_button", "storagedrawers:block/controller_io",
                "storagedrawers_compacting_drawer_secret_button", "storagedrawers:block/full_compdrawers_3_open3",
                "storagedrawers_oak_full_drawers_1_secret_button", "storagedrawers:block/oak_full_drawers_1",
                "storagedrawers_oak_full_drawers_2_secret_button", "storagedrawers:block/oak_full_drawers_2",
                "storagedrawers_oak_full_drawers_4_secret_button", "storagedrawers:block/oak_full_drawers_4"
        );

        for (StorageDrawersSecretButton.Variant variant : StorageDrawersSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);

            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("storagedrawers:block/"),
                        () -> "Expected native storagedrawers:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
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
    void testConditionalRecipesAdvancementsLootTablesTagsAndTranslations() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path recipesDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/recipe/compat/storagedrawers");
        Path advDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/recipe/redstone");
        Path lootDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/loot_table/blocks");
        Path langDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/lang");

        for (StorageDrawersSecretButton.Variant variant : StorageDrawersSecretButton.Variant.values()) {
            Path recipeFile = recipesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(recipeFile), () -> "Missing recipe: " + recipeFile);
            JsonObject recipeJson = JsonParser.parseString(Files.readString(recipeFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("storagedrawers",
                    recipeJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("storagedrawers",
                    recipeJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
            assertEquals("storagedrawers:" + variant.disguiseTargetPath(),
                    recipeJson.getAsJsonArray("ingredients").get(0).getAsJsonObject().get("item").getAsString());
            assertEquals("infinitybuttons:" + variant.blockId(),
                    recipeJson.getAsJsonObject("result").get("id").getAsString());

            Path advFile = advDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(advFile), () -> "Missing advancement: " + advFile);

            Path lootFile = lootDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(lootFile), () -> "Missing loot table: " + lootFile);
        }

        for (String lang : List.of("en_us", "zh_cn", "de_de", "es_es", "ja_jp", "ko_kr", "nl_nl")) {
            JsonObject langJson = JsonParser.parseString(
                    Files.readString(langDir.resolve(lang + ".json"), StandardCharsets.UTF_8)
            ).getAsJsonObject();
            for (StorageDrawersSecretButton.Variant variant : StorageDrawersSecretButton.Variant.values()) {
                String key = "block.infinitybuttons." + variant.blockId();
                assertTrue(langJson.has(key), () -> "Missing translation key " + key + " in " + lang + ".json");
                assertFalse(langJson.get(key).getAsString().isBlank(),
                        () -> "Blank translation for " + key + " in " + lang + ".json");
            }
        }
    }

    private static void assertVariantSpec(
            StorageDrawersSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            boolean expectedMechanical
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertEquals(expectedMechanical, variant.isMechanical());
        assertFalse(variant.isCutout());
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
