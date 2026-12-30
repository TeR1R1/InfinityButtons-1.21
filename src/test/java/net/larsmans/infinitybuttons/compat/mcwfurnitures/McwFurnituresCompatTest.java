package net.larsmans.infinitybuttons.compat.mcwfurnitures;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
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
class McwFurnituresCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllSixVariantsHaveExpectedPressTicksShapesRenderLayersAndZeroBlockEntity() {
        assertEquals(6, McwFurnituresSecretButton.Variant.values().length,
                "Expected exactly 6 Macaw's Furniture secret button variants");

        int translucentCount = 0;
        int cutoutCount = 0;
        int solidCount = 0;

        for (RegistryEntry<? extends Block> entry : McwFurnituresBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof McwFurnituresSecretButton,
                    () -> "Expected McwFurnituresSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Macaw's Furniture compat blocks must remain zero-BlockEntity: " + entry.getId());

            McwFurnituresSecretButton button = (McwFurnituresSecretButton) rawBlock;
            McwFurnituresSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertEquals(variant.isCutout(), button.isCutout());
            assertEquals(variant.isTranslucent(), button.isTranslucent());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "McwFurnituresSecretButton must use non-recessed pulse curve: " + variant.blockId());

            BlockState unpressed = button.defaultBlockState().setValue(McwFurnituresSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(McwFurnituresSecretButton.PRESSED, true);

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(McwFurnituresSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(McwFurnituresSecretButton.FACING, facing);
                VoxelShape expectedShape = variant.shapeFor(facing);
                assertNotNull(expectedShape);
                assertFalse(expectedShape.isEmpty(), () -> "VoxelShape must not be empty for " + variant.blockId());
                assertEquals(
                        expectedShape.bounds(),
                        button.getShape(unpressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                        () -> "Unpressed shape must match facing " + facing + " for " + variant.blockId()
                );
                assertEquals(
                        expectedShape.bounds(),
                        button.getShape(pressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                        () -> "Pressed shape must match facing " + facing + " for " + variant.blockId()
                );
            }

            if (variant.isTranslucent()) {
                translucentCount++;
                assertEquals(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, BlockRenderLayerHelper.classify(button),
                        () -> "Translucent mcwfurnitures variant must classify as TRANSLUCENT: " + variant.blockId());
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            } else if (variant.isCutout()) {
                cutoutCount++;
                assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                        () -> "Cutout mcwfurnitures variant must classify as CUTOUT: " + variant.blockId());
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));
            } else {
                solidCount++;
                assertNull(BlockRenderLayerHelper.classify(button),
                        () -> "Solid mcwfurnitures variant must classify as null render layer: " + variant.blockId());
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When mcwfurnitures is absent, resolveDustBlock must return fallback for " + variant.blockId());
        }

        assertEquals(1, translucentCount, "Expected exactly 1 translucent mcwfurnitures variant (oak_kitchen_sink)");
        assertEquals(1, cutoutCount, "Expected exactly 1 cutout mcwfurnitures variant (oak_glass_kitchen_cabinet)");
        assertEquals(4, solidCount, "Expected exactly 4 solid mcwfurnitures variants");
    }

    @Test
    void testDirectionalWallCabinetAndCounterHitboxes() {
        for (McwFurnituresSecretButton.Variant cabinet : List.of(
                McwFurnituresSecretButton.Variant.OAK_KITCHEN_CABINET,
                McwFurnituresSecretButton.Variant.OAK_GLASS_KITCHEN_CABINET
        )) {
            assertBounds(cabinet.shapeFor(Direction.NORTH), 0, 0, 8, 16, 16, 16);
            assertBounds(cabinet.shapeFor(Direction.EAST), 0, 0, 0, 8, 16, 16);
            assertBounds(cabinet.shapeFor(Direction.SOUTH), 0, 0, 0, 16, 16, 8);
            assertBounds(cabinet.shapeFor(Direction.WEST), 8, 0, 0, 16, 16, 16);
        }

        for (McwFurnituresSecretButton.Variant full : List.of(
                McwFurnituresSecretButton.Variant.OAK_KITCHEN_SINK,
                McwFurnituresSecretButton.Variant.OAK_DRAWER_COUNTER,
                McwFurnituresSecretButton.Variant.OAK_BOOKSHELF_DRAWER,
                McwFurnituresSecretButton.Variant.OAK_TRIPLE_DRAWER
        )) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                assertBounds(full.shapeFor(facing), 0, 0, 0, 16, 16, 16);
            }
        }
    }

    @Test
    void testSpecificVariantContracts() {
        assertVariantSpec(
                McwFurnituresSecretButton.Variant.OAK_KITCHEN_SINK,
                "mcwfurnitures_oak_kitchen_sink_secret_button",
                "oak_kitchen_sink",
                30,
                false,
                true,
                null,
                null
        );
        assertVariantSpec(
                McwFurnituresSecretButton.Variant.OAK_KITCHEN_CABINET,
                "mcwfurnitures_oak_kitchen_cabinet_secret_button",
                "oak_kitchen_cabinet",
                25,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_CABINET_OPEN,
                McwFurnituresSoundHelper.SOUND_CABINET_CLOSE
        );
        assertVariantSpec(
                McwFurnituresSecretButton.Variant.OAK_GLASS_KITCHEN_CABINET,
                "mcwfurnitures_oak_glass_kitchen_cabinet_secret_button",
                "oak_glass_kitchen_cabinet",
                25,
                true,
                false,
                McwFurnituresSoundHelper.SOUND_CABINET_OPEN,
                McwFurnituresSoundHelper.SOUND_CABINET_CLOSE
        );
        assertVariantSpec(
                McwFurnituresSecretButton.Variant.OAK_DRAWER_COUNTER,
                "mcwfurnitures_oak_drawer_counter_secret_button",
                "oak_drawer_counter",
                25,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE
        );
        assertVariantSpec(
                McwFurnituresSecretButton.Variant.OAK_BOOKSHELF_DRAWER,
                "mcwfurnitures_oak_bookshelf_drawer_secret_button",
                "oak_bookshelf_drawer",
                30,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE
        );
        assertVariantSpec(
                McwFurnituresSecretButton.Variant.OAK_TRIPLE_DRAWER,
                "mcwfurnitures_oak_triple_drawer_secret_button",
                "oak_triple_drawer",
                25,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE
        );
    }

    @Test
    void testSoundHelperConstantsAndCompatSoundHelperFallbacks() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("mcwfurnitures", "block.cabinet_open"),
                McwFurnituresSoundHelper.SOUND_CABINET_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("mcwfurnitures", "block.cabinet_close"),
                McwFurnituresSoundHelper.SOUND_CABINET_CLOSE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("mcwfurnitures", "block.drawer_open"),
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("mcwfurnitures", "block.drawer_close"),
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE
        );

        assertSame(
                SoundEvents.WOODEN_TRAPDOOR_OPEN,
                CompatSoundHelper.resolve(
                        McwFurnituresSoundHelper.SOUND_CABINET_OPEN,
                        SoundEvents.WOODEN_TRAPDOOR_OPEN
                ),
                "Missing mcwfurnitures:block.cabinet_open must fall back cleanly"
        );
        assertSame(
                SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                CompatSoundHelper.resolve(
                        McwFurnituresSoundHelper.SOUND_CABINET_CLOSE,
                        SoundEvents.WOODEN_TRAPDOOR_CLOSE
                ),
                "Missing mcwfurnitures:block.cabinet_close must fall back cleanly"
        );
        assertSame(
                SoundEvents.BARREL_OPEN,
                CompatSoundHelper.resolve(
                        McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                        SoundEvents.BARREL_OPEN
                ),
                "Missing mcwfurnitures:block.drawer_open must fall back cleanly"
        );
        assertSame(
                SoundEvents.BARREL_CLOSE,
                CompatSoundHelper.resolve(
                        McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE,
                        SoundEvents.BARREL_CLOSE
                ),
                "Missing mcwfurnitures:block.drawer_close must fall back cleanly"
        );

        SoundEvent vanillaResolved = CompatSoundHelper.resolve(
                ResourceLocation.withDefaultNamespace("block.barrel.open"),
                SoundEvents.WOODEN_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.BARREL_OPEN, vanillaResolved,
                "Registered vanilla sound must resolve directly from BuiltInRegistries.SOUND_EVENT");

        for (McwFurnituresSecretButton.Variant variant : McwFurnituresSecretButton.Variant.values()) {
            McwFurnituresSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new McwFurnituresSecretButton(
                            TestBlockFactory.testBlockProperties("test_sound_" + variant.blockId()),
                            variant,
                            () -> Blocks.OAK_PLANKS
                    )
            );
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "Press click sound must fall back when mcwfurnitures is absent for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "Release click sound must fall back when mcwfurnitures is absent for " + variant.blockId());
        }
    }

    @Test
    void testZeroCustomBlockModelsAndNativeBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("mcwfurnitures")),
                "mcwfurnitures compat must not create custom block models under models/block/mcwfurnitures/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyMcwFurnituresModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("mcwfurnitures"));
            assertFalse(anyMcwFurnituresModel,
                    "mcwfurnitures compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyMcwFurnituresTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("mcwfurnitures"));
            assertFalse(anyMcwFurnituresTexture,
                    "mcwfurnitures compat must not create any custom texture files under textures/");
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedItemParents = Map.of(
                "mcwfurnitures_oak_kitchen_sink_secret_button", "mcwfurnitures:block/counter/oak_kitchen_sink",
                "mcwfurnitures_oak_kitchen_cabinet_secret_button", "mcwfurnitures:block/cabinet/oak_kitchen_cabinet",
                "mcwfurnitures_oak_glass_kitchen_cabinet_secret_button", "mcwfurnitures:block/cabinet/oak_glass_kitchen_cabinet",
                "mcwfurnitures_oak_drawer_counter_secret_button", "mcwfurnitures:block/counter/oak_drawer_counter",
                "mcwfurnitures_oak_bookshelf_drawer_secret_button", "mcwfurnitures:block/drawer/oak_book_shelf_single",
                "mcwfurnitures_oak_triple_drawer_secret_button", "mcwfurnitures:block/drawer/oak_triple_shelf_single"
        );

        for (McwFurnituresSecretButton.Variant variant : McwFurnituresSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("mcwfurnitures:block/"),
                        () -> "Expected native mcwfurnitures:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }

            if (variant == McwFurnituresSecretButton.Variant.OAK_KITCHEN_SINK) {
                assertEquals("mcwfurnitures:block/counter/oak_kitchen_sink",
                        variants.getAsJsonObject("pressed=false,facing=south").get("model").getAsString());
                assertEquals("mcwfurnitures:block/counter/oak_kitchen_sink_filled",
                        variants.getAsJsonObject("pressed=true,facing=south").get("model").getAsString());
                assertEquals(180, variants.getAsJsonObject("pressed=false,facing=north").get("y").getAsInt());
                assertEquals(270, variants.getAsJsonObject("pressed=false,facing=east").get("y").getAsInt());
                assertEquals(90, variants.getAsJsonObject("pressed=false,facing=west").get("y").getAsInt());
            } else if (variant == McwFurnituresSecretButton.Variant.OAK_KITCHEN_CABINET
                    || variant == McwFurnituresSecretButton.Variant.OAK_GLASS_KITCHEN_CABINET) {
                assertFalse(variants.getAsJsonObject("pressed=false,facing=east").has("y"));
                assertEquals(90, variants.getAsJsonObject("pressed=false,facing=south").get("y").getAsInt());
                assertEquals(180, variants.getAsJsonObject("pressed=false,facing=west").get("y").getAsInt());
                assertEquals(270, variants.getAsJsonObject("pressed=false,facing=north").get("y").getAsInt());
            } else {
                assertFalse(variants.getAsJsonObject("pressed=false,facing=south").has("y"));
                assertEquals(90, variants.getAsJsonObject("pressed=false,facing=west").get("y").getAsInt());
                assertEquals(180, variants.getAsJsonObject("pressed=false,facing=north").get("y").getAsInt());
                assertEquals(270, variants.getAsJsonObject("pressed=false,facing=east").get("y").getAsInt());
            }

            Path itemModelFile = itemModelsDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(itemModelFile), () -> "Missing item model: " + itemModelFile);
            JsonObject itemModel = JsonParser.parseString(Files.readString(itemModelFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals(expectedItemParents.get(variant.blockId()), itemModel.get("parent").getAsString(),
                    () -> "Unexpected item model parent for " + variant.blockId());
        }
    }

    @Test
    void testConditionalRecipesAdvancementsLootTablesTagsAndTranslations() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path recipesDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/recipe/compat/mcwfurnitures");
        Path advDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/recipe/redstone");
        Path lootDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/loot_table/blocks");
        Path langDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/lang");

        for (McwFurnituresSecretButton.Variant variant : McwFurnituresSecretButton.Variant.values()) {
            Path recipeFile = recipesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(recipeFile), () -> "Missing recipe: " + recipeFile);
            JsonObject recipeJson = JsonParser.parseString(Files.readString(recipeFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("mcwfurnitures",
                    recipeJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("mcwfurnitures",
                    recipeJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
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
            for (McwFurnituresSecretButton.Variant variant : McwFurnituresSecretButton.Variant.values()) {
                String key = "block.infinitybuttons." + variant.blockId();
                assertTrue(langJson.has(key), () -> "Missing translation key " + key + " in " + lang + ".json");
                assertFalse(langJson.get(key).getAsString().isBlank(),
                        () -> "Blank translation for " + key + " in " + lang + ".json");
            }
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void assertVariantSpec(
            McwFurnituresSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            boolean expectedCutout,
            boolean expectedTranslucent,
            ResourceLocation expectedPressSound,
            ResourceLocation expectedReleaseSound
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertEquals(expectedCutout, variant.isCutout());
        assertEquals(expectedTranslucent, variant.isTranslucent());
        assertEquals(expectedPressSound, variant.pressSoundId());
        assertEquals(expectedReleaseSound, variant.releaseSoundId());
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
