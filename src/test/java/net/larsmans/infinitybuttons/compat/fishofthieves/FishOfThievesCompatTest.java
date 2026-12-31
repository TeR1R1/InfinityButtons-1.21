package net.larsmans.infinitybuttons.compat.fishofthieves;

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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class FishOfThievesCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllSixVariantsHaveExpectedPropertiesShapesCutoutRenderLayerAndZeroBlockEntity() {
        assertEquals(6, FishOfThievesSecretButton.Variant.values().length,
                "Expected exactly 6 Fish of Thieves secret button variants");
        assertEquals(6, FishOfThievesBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Fish of Thieves registered blocks");
        assertEquals(6, FishOfThievesItems.ITEMS.getEntries().size(),
                "Expected 6 Fish of Thieves registered items");

        for (RegistryEntry<? extends Block> entry : FishOfThievesBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof FishOfThievesSecretButton,
                    () -> "Expected FishOfThievesSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Fish of Thieves compat blocks must remain zero-BlockEntity: " + entry.getId());

            FishOfThievesSecretButton button = (FishOfThievesSecretButton) rawBlock;
            FishOfThievesSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertTrue(variant.isCutout(), () -> "Expected CUTOUT flag for " + variant.blockId());
            assertTrue(button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "FishOfThievesSecretButton must use non-recessed pulse curve: " + variant.blockId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button),
                    () -> "Fish of Thieves secret button must classify as SECRET_BUTTON: " + variant.blockId());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(button),
                    () -> "Fish of Thieves secret button must be included in recipe viewer secret info: " + variant.blockId());

            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                    () -> "Fish of Thieves variant must classify as CUTOUT render layer: " + variant.blockId());
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));

            BlockState unpressed = button.defaultBlockState().setValue(FishOfThievesSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(FishOfThievesSecretButton.PRESSED, true);
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(FishOfThievesSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(FishOfThievesSecretButton.FACING, facing);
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
                    () -> "When fishofthieves is absent, resolveDustBlock must return fallback for " + variant.blockId());
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "When fishofthieves is absent, press sound must fall back cleanly for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "When fishofthieves is absent, release sound must fall back cleanly for " + variant.blockId());
        }
    }

    @Test
    void testNativeSoundsFallbackAndShapesMatchWallPlaquePineappleAndFishBone() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("fishofthieves", "block.fish_plaque.rotate"),
                FishOfThievesSecretButton.SOUND_FISH_PLAQUE_ROTATE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("fishofthieves", "block.pineapple.shear"),
                FishOfThievesSecretButton.SOUND_PINEAPPLE_SHEAR
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("fishofthieves", "entity.fish.jump"),
                FishOfThievesSecretButton.SOUND_FISH_JUMP
        );

        SoundEvent resolvedPlaque = CompatSoundHelper.resolve(
                FishOfThievesSecretButton.SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, resolvedPlaque);
        SoundEvent resolvedPineapple = CompatSoundHelper.resolve(
                FishOfThievesSecretButton.SOUND_PINEAPPLE_SHEAR,
                SoundEvents.SHEEP_SHEAR
        );
        assertSame(SoundEvents.SHEEP_SHEAR, resolvedPineapple);
        SoundEvent resolvedFishBone = CompatSoundHelper.resolve(
                FishOfThievesSecretButton.SOUND_FISH_JUMP,
                SoundEvents.BONE_BLOCK_HIT
        );
        assertSame(SoundEvents.BONE_BLOCK_HIT, resolvedFishBone);

        assertVariantSpec(
                FishOfThievesSecretButton.Variant.OAK_FISH_PLAQUE,
                "fishofthieves_oak_fish_plaque_secret_button",
                "oak_fish_plaque",
                25,
                FishOfThievesSecretButton.SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF
        );
        assertVariantSpec(
                FishOfThievesSecretButton.Variant.IRON_FRAME_OAK_FISH_PLAQUE,
                "fishofthieves_iron_frame_oak_fish_plaque_secret_button",
                "iron_frame_oak_fish_plaque",
                25,
                FishOfThievesSecretButton.SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF
        );
        assertVariantSpec(
                FishOfThievesSecretButton.Variant.GOLDEN_FRAME_OAK_FISH_PLAQUE,
                "fishofthieves_golden_frame_oak_fish_plaque_secret_button",
                "golden_frame_oak_fish_plaque",
                25,
                FishOfThievesSecretButton.SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF
        );
        assertVariantSpec(
                FishOfThievesSecretButton.Variant.GILDED_OAK_FISH_PLAQUE,
                "fishofthieves_gilded_oak_fish_plaque_secret_button",
                "gilded_oak_fish_plaque",
                25,
                FishOfThievesSecretButton.SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF
        );
        assertVariantSpec(
                FishOfThievesSecretButton.Variant.RIPE_PINEAPPLE,
                "fishofthieves_ripe_pineapple_secret_button",
                "ripe_pineapple_block",
                25,
                FishOfThievesSecretButton.SOUND_PINEAPPLE_SHEAR,
                SoundEvents.SHEEP_SHEAR,
                SoundEvents.GRASS_HIT
        );
        assertVariantSpec(
                FishOfThievesSecretButton.Variant.FISH_BONE,
                "fishofthieves_fish_bone_secret_button",
                "fish_bone",
                20,
                FishOfThievesSecretButton.SOUND_FISH_JUMP,
                SoundEvents.BONE_BLOCK_HIT,
                SoundEvents.BONE_BLOCK_PLACE
        );

        // Wall-mounted fish plaque rotates around horizontal axes
        assertBounds(FishOfThievesSecretButton.Variant.OAK_FISH_PLAQUE.shapeFor(Direction.NORTH), 1, 3, 13, 15, 13, 16);
        assertBounds(FishOfThievesSecretButton.Variant.OAK_FISH_PLAQUE.shapeFor(Direction.EAST), 0, 3, 1, 3, 13, 15);
        assertBounds(FishOfThievesSecretButton.Variant.OAK_FISH_PLAQUE.shapeFor(Direction.SOUTH), 1, 3, 0, 15, 13, 3);
        assertBounds(FishOfThievesSecretButton.Variant.OAK_FISH_PLAQUE.shapeFor(Direction.WEST), 13, 3, 1, 16, 13, 15);

        // Standing pineapple
        assertBounds(FishOfThievesSecretButton.Variant.RIPE_PINEAPPLE.shapeFor(Direction.NORTH), 4, 0, 4, 12, 12, 12);

        // Floor fish bone
        assertBounds(FishOfThievesSecretButton.Variant.FISH_BONE.shapeFor(Direction.NORTH), 3, 0, 1, 13, 3, 15);
        assertBounds(FishOfThievesSecretButton.Variant.FISH_BONE.shapeFor(Direction.EAST), 1, 0, 3, 15, 3, 13);

        // Disguise resolution with mock target block
        FishOfThievesSecretButton disguised = TestBlockFactory.constructTestBlock(
                () -> new FishOfThievesSecretButton(
                        TestBlockFactory.testBlockProperties("test_disguise_fishofthieves"),
                        FishOfThievesSecretButton.Variant.RIPE_PINEAPPLE,
                        () -> Blocks.FURNACE
                )
        );
        BlockState disguisedState = DisguiseHelper.resolveDisguiseState(
                disguised.defaultBlockState().setValue(FishOfThievesSecretButton.FACING, Direction.EAST)
        );
        assertNotNull(disguisedState);
        assertSame(Blocks.FURNACE, disguisedState.getBlock());
        assertEquals(Direction.EAST, disguisedState.getValue(FishOfThievesSecretButton.FACING));
        assertSame(Blocks.FURNACE, disguised.resolveDustBlock());
    }

    @Test
    void testZeroCustomAssetsAndNativeDualStatePineappleBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("fishofthieves")),
                "fishofthieves compat must not create custom block models under models/block/fishofthieves/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("fishofthieves"));
            assertFalse(anyModel,
                    "fishofthieves compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("fishofthieves"));
            assertFalse(anyTexture,
                    "fishofthieves compat must not create any custom texture files under textures/");
        }

        Path staticItemsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/items");
        if (Files.isDirectory(staticItemsDir)) {
            try (Stream<Path> walk = Files.walk(staticItemsDir)) {
                boolean anyStaticItemDef = walk.filter(Files::isRegularFile)
                        .anyMatch(path -> path.getFileName().toString().contains("fishofthieves"));
                assertFalse(anyStaticItemDef,
                        "fishofthieves compat must not commit static assets/infinitybuttons/items/*.json files");
            }
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedUnpressedModels = Map.of(
                "fishofthieves_oak_fish_plaque_secret_button", "fishofthieves:block/oak_fish_plaque",
                "fishofthieves_iron_frame_oak_fish_plaque_secret_button", "fishofthieves:block/iron_frame_oak_fish_plaque",
                "fishofthieves_golden_frame_oak_fish_plaque_secret_button", "fishofthieves:block/golden_frame_oak_fish_plaque",
                "fishofthieves_gilded_oak_fish_plaque_secret_button", "fishofthieves:block/gilded_oak_fish_plaque",
                "fishofthieves_ripe_pineapple_secret_button", "fishofthieves:block/ripe_pineapple_block",
                "fishofthieves_fish_bone_secret_button", "fishofthieves:block/fish_bone"
        );
        Map<String, String> expectedPressedModels = Map.of(
                "fishofthieves_oak_fish_plaque_secret_button", "fishofthieves:block/oak_fish_plaque",
                "fishofthieves_iron_frame_oak_fish_plaque_secret_button", "fishofthieves:block/iron_frame_oak_fish_plaque",
                "fishofthieves_golden_frame_oak_fish_plaque_secret_button", "fishofthieves:block/golden_frame_oak_fish_plaque",
                "fishofthieves_gilded_oak_fish_plaque_secret_button", "fishofthieves:block/gilded_oak_fish_plaque",
                "fishofthieves_ripe_pineapple_secret_button", "fishofthieves:block/crownless_ripe_pineapple_block",
                "fishofthieves_fish_bone_secret_button", "fishofthieves:block/fish_bone"
        );

        for (FishOfThievesSecretButton.Variant variant : FishOfThievesSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);

            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("fishofthieves:block/"),
                        () -> "Expected native fishofthieves:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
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
        Path recipesDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/recipe/compat/fishofthieves");
        Path advDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/advancement/recipe/redstone");
        Path lootDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/loot_table/blocks");
        Path langDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/lang");

        for (FishOfThievesSecretButton.Variant variant : FishOfThievesSecretButton.Variant.values()) {
            Path recipeFile = recipesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(recipeFile), () -> "Missing recipe: " + recipeFile);
            JsonObject recipeJson = JsonParser.parseString(Files.readString(recipeFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("fishofthieves",
                    recipeJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("fishofthieves",
                    recipeJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
            assertEquals("fishofthieves:" + variant.disguiseTargetPath(),
                    recipeJson.getAsJsonArray("ingredients").get(0).getAsJsonObject().get("item").getAsString());
            assertEquals("infinitybuttons:" + variant.blockId(),
                    recipeJson.getAsJsonObject("result").get("id").getAsString());

            Path advFile = advDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(advFile), () -> "Missing advancement: " + advFile);
            JsonObject advJson = JsonParser.parseString(Files.readString(advFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("fishofthieves",
                    advJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("fishofthieves",
                    advJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());

            Path lootFile = lootDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(lootFile), () -> "Missing loot table: " + lootFile);
            JsonObject lootJson = JsonParser.parseString(Files.readString(lootFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("fishofthieves",
                    lootJson.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("fishofthieves",
                    lootJson.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
        }

        for (String lang : List.of("en_us", "zh_cn", "de_de", "es_es", "ja_jp", "ko_kr", "nl_nl")) {
            JsonObject langJson = JsonParser.parseString(
                    Files.readString(langDir.resolve(lang + ".json"), StandardCharsets.UTF_8)
            ).getAsJsonObject();
            for (FishOfThievesSecretButton.Variant variant : FishOfThievesSecretButton.Variant.values()) {
                String key = "block.infinitybuttons." + variant.blockId();
                assertTrue(langJson.has(key), () -> "Missing translation key " + key + " in " + lang + ".json");
                assertFalse(langJson.get(key).getAsString().isBlank(),
                        () -> "Blank translation for " + key + " in " + lang + ".json");
            }
        }
    }

    private static void assertVariantSpec(
            FishOfThievesSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            ResourceLocation expectedSoundId,
            SoundEvent expectedFallbackPress,
            SoundEvent expectedFallbackRelease
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertTrue(variant.isCutout());
        assertEquals(expectedSoundId, variant.pressSoundId());
        assertEquals(expectedSoundId, variant.releaseSoundId());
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
