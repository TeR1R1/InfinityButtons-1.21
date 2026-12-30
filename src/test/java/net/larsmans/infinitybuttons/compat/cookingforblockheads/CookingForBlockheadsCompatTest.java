package net.larsmans.infinitybuttons.compat.cookingforblockheads;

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
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class CookingForBlockheadsCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllSixVariantsHaveExpectedPressTicksShapesCutoutLightingAndZeroBlockEntity() {
        assertEquals(6, CookingForBlockheadsSecretButton.Variant.values().length,
                "Expected exactly 6 Cooking for Blockheads secret button variants");

        int cutoutCount = 0;
        int solidCount = 0;

        for (RegistryEntry<? extends Block> entry : CookingForBlockheadsBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof CookingForBlockheadsSecretButton,
                    () -> "Expected CookingForBlockheadsSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Cooking for Blockheads compat blocks must remain zero-BlockEntity: " + entry.getId());

            CookingForBlockheadsSecretButton button = (CookingForBlockheadsSecretButton) rawBlock;
            CookingForBlockheadsSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertEquals(variant.isCutout(), button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "CookingForBlockheadsSecretButton must use non-recessed pulse curve: " + variant.blockId());

            BlockState unpressed = button.defaultBlockState().setValue(CookingForBlockheadsSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(CookingForBlockheadsSecretButton.PRESSED, true);
            assertEquals(variant.unpressedLightLevel(), unpressed.getLightEmission(),
                    () -> "Unexpected unpressed light level for " + variant.blockId());
            assertEquals(variant.pressedLightLevel(), pressed.getLightEmission(),
                    () -> "Unexpected pressed light level for " + variant.blockId());

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(CookingForBlockheadsSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(CookingForBlockheadsSecretButton.FACING, facing);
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

            if (variant.isCutout()) {
                cutoutCount++;
                assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                        () -> "Cutout CFB variant must classify as CUTOUT: " + variant.blockId());
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));
            } else {
                solidCount++;
                assertNull(BlockRenderLayerHelper.classify(button),
                        () -> "Solid CFB variant must classify as null render layer: " + variant.blockId());
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When cookingforblockheads is absent, resolveDustBlock must return fallback for " + variant.blockId());
        }

        assertEquals(5, cutoutCount, "Expected exactly 5 cutout CFB variants");
        assertEquals(1, solidCount, "Expected exactly 1 solid CFB variant (white_oven)");
    }

    @Test
    void testDirectionalWallMountedAndApplianceHitboxes() {
        assertBounds(CookingForBlockheadsSecretButton.Variant.TOASTER.shapeFor(Direction.NORTH),
                4, 0, 5, 12, 5, 11);
        assertBounds(CookingForBlockheadsSecretButton.Variant.TOASTER.shapeFor(Direction.EAST),
                5, 0, 4, 11, 5, 12);

        assertBounds(CookingForBlockheadsSecretButton.Variant.WHITE_OVEN.shapeFor(Direction.NORTH),
                0, 0, 0, 16, 16, 16);

        assertBounds(CookingForBlockheadsSecretButton.Variant.COW_JAR.shapeFor(Direction.NORTH),
                5, 0, 5, 11, 9, 11);

        assertBounds(CookingForBlockheadsSecretButton.Variant.SPICE_RACK.shapeFor(Direction.NORTH),
                0, 6, 11, 16, 9, 16);
        assertBounds(CookingForBlockheadsSecretButton.Variant.SPICE_RACK.shapeFor(Direction.EAST),
                0, 6, 0, 5, 9, 16);
        assertBounds(CookingForBlockheadsSecretButton.Variant.SPICE_RACK.shapeFor(Direction.SOUTH),
                0, 6, 0, 16, 9, 5);
        assertBounds(CookingForBlockheadsSecretButton.Variant.SPICE_RACK.shapeFor(Direction.WEST),
                11, 6, 0, 16, 9, 16);

        assertBounds(CookingForBlockheadsSecretButton.Variant.TOOL_RACK.shapeFor(Direction.NORTH),
                0, 11, 14, 16, 14, 16);
        assertBounds(CookingForBlockheadsSecretButton.Variant.TOOL_RACK.shapeFor(Direction.EAST),
                0, 11, 0, 2, 14, 16);
        assertBounds(CookingForBlockheadsSecretButton.Variant.TOOL_RACK.shapeFor(Direction.SOUTH),
                0, 11, 0, 16, 14, 2);
        assertBounds(CookingForBlockheadsSecretButton.Variant.TOOL_RACK.shapeFor(Direction.WEST),
                14, 11, 0, 16, 14, 16);

        assertBounds(CookingForBlockheadsSecretButton.Variant.CUTTING_BOARD.shapeFor(Direction.NORTH),
                2, 0, 2, 14, 1, 14);
    }

    @Test
    void testSpecificVariantContracts() {
        assertVariantSpec(
                CookingForBlockheadsSecretButton.Variant.TOASTER,
                "cfb_toaster_secret_button",
                "toaster",
                30,
                0,
                0,
                true,
                CookingForBlockheadsSoundHelper.SOUND_TOASTER_START,
                CookingForBlockheadsSoundHelper.SOUND_TOASTER_STOP
        );
        assertVariantSpec(
                CookingForBlockheadsSecretButton.Variant.WHITE_OVEN,
                "cfb_white_oven_secret_button",
                "white_oven",
                30,
                0,
                13,
                false,
                CookingForBlockheadsSoundHelper.SOUND_OVEN_OPEN,
                CookingForBlockheadsSoundHelper.SOUND_OVEN_CLOSE
        );
        assertVariantSpec(
                CookingForBlockheadsSecretButton.Variant.COW_JAR,
                "cfb_cow_jar_secret_button",
                "cow_jar",
                25,
                0,
                0,
                true,
                null,
                null
        );
        assertVariantSpec(
                CookingForBlockheadsSecretButton.Variant.SPICE_RACK,
                "cfb_spice_rack_secret_button",
                "spice_rack",
                25,
                0,
                0,
                true,
                CookingForBlockheadsSoundHelper.SOUND_FRIDGE_OPEN,
                CookingForBlockheadsSoundHelper.SOUND_FRIDGE_CLOSE
        );
        assertVariantSpec(
                CookingForBlockheadsSecretButton.Variant.TOOL_RACK,
                "cfb_tool_rack_secret_button",
                "tool_rack",
                25,
                0,
                0,
                true,
                null,
                null
        );
        assertVariantSpec(
                CookingForBlockheadsSecretButton.Variant.CUTTING_BOARD,
                "cfb_cutting_board_secret_button",
                "cutting_board",
                20,
                0,
                0,
                true,
                null,
                null
        );
    }

    @Test
    void testSoundHelperConstantsAndCompatSoundHelperFallbacks() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cookingforblockheads", "toaster_start"),
                CookingForBlockheadsSoundHelper.SOUND_TOASTER_START
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cookingforblockheads", "toaster_stop"),
                CookingForBlockheadsSoundHelper.SOUND_TOASTER_STOP
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cookingforblockheads", "oven_open"),
                CookingForBlockheadsSoundHelper.SOUND_OVEN_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cookingforblockheads", "oven_close"),
                CookingForBlockheadsSoundHelper.SOUND_OVEN_CLOSE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cookingforblockheads", "fridge_open"),
                CookingForBlockheadsSoundHelper.SOUND_FRIDGE_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cookingforblockheads", "fridge_close"),
                CookingForBlockheadsSoundHelper.SOUND_FRIDGE_CLOSE
        );

        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolve(
                        CookingForBlockheadsSoundHelper.SOUND_TOASTER_START,
                        SoundEvents.LEVER_CLICK
                ),
                "Missing cookingforblockheads:toaster_start must fall back cleanly"
        );
        assertSame(
                SoundEvents.IRON_TRAPDOOR_OPEN,
                CompatSoundHelper.resolve(
                        CookingForBlockheadsSoundHelper.SOUND_OVEN_OPEN,
                        SoundEvents.IRON_TRAPDOOR_OPEN
                ),
                "Missing cookingforblockheads:oven_open must fall back cleanly"
        );
        assertSame(
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(
                        CookingForBlockheadsSoundHelper.SOUND_FRIDGE_OPEN,
                        SoundEvents.WOODEN_BUTTON_CLICK_ON
                ),
                "Missing cookingforblockheads:fridge_open must fall back cleanly"
        );

        SoundEvent vanillaResolved = CompatSoundHelper.resolve(
                ResourceLocation.withDefaultNamespace("block.iron_trapdoor.open"),
                SoundEvents.WOODEN_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, vanillaResolved,
                "Registered vanilla sound must resolve directly from BuiltInRegistries.SOUND_EVENT");

        for (CookingForBlockheadsSecretButton.Variant variant : CookingForBlockheadsSecretButton.Variant.values()) {
            CookingForBlockheadsSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new CookingForBlockheadsSecretButton(
                            TestBlockFactory.testBlockProperties("test_sound_" + variant.blockId()),
                            variant,
                            () -> Blocks.IRON_BLOCK
                    )
            );
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "Press click sound must fall back when cookingforblockheads is absent for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "Release click sound must fall back when cookingforblockheads is absent for " + variant.blockId());
        }
    }

    @Test
    void testZeroCustomBlockModelsAndNativeBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("cookingforblockheads")),
                "cookingforblockheads compat must not create custom block models under models/block/cookingforblockheads/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyCfbModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> {
                        String name = path.getFileName().toString();
                        return name.startsWith("cfb_") || name.contains("cookingforblockheads");
                    });
            assertFalse(anyCfbModel,
                    "cookingforblockheads compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyCfbTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> {
                        String str = path.toString();
                        return str.contains("cfb_") || str.contains("cookingforblockheads");
                    });
            assertFalse(anyCfbTexture,
                    "cookingforblockheads compat must not create any custom texture files under textures/");
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedItemParents = Map.of(
                "cfb_toaster_secret_button", "cookingforblockheads:block/toaster",
                "cfb_white_oven_secret_button", "cookingforblockheads:block/white_oven",
                "cfb_cow_jar_secret_button", "cookingforblockheads:item/cow_jar",
                "cfb_spice_rack_secret_button", "cookingforblockheads:block/spice_rack",
                "cfb_tool_rack_secret_button", "cookingforblockheads:block/tool_rack",
                "cfb_cutting_board_secret_button", "cookingforblockheads:block/cutting_board"
        );

        for (CookingForBlockheadsSecretButton.Variant variant : CookingForBlockheadsSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("cookingforblockheads:block/"),
                        () -> "Expected native cookingforblockheads:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }

            if (variant == CookingForBlockheadsSecretButton.Variant.TOASTER) {
                assertEquals("cookingforblockheads:block/toaster",
                        variants.getAsJsonObject("pressed=false,facing=north").get("model").getAsString());
                assertEquals("cookingforblockheads:block/toaster_active",
                        variants.getAsJsonObject("pressed=true,facing=north").get("model").getAsString());
            } else if (variant == CookingForBlockheadsSecretButton.Variant.WHITE_OVEN) {
                assertEquals("cookingforblockheads:block/white_oven",
                        variants.getAsJsonObject("pressed=false,facing=north").get("model").getAsString());
                assertEquals("cookingforblockheads:block/white_oven_active",
                        variants.getAsJsonObject("pressed=true,facing=north").get("model").getAsString());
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
    void testConditionalRecipesHaveDualLoaderConditions() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path recipesDir = repoRoot.resolve("src/main/resources/data/infinitybuttons/recipe/compat/cookingforblockheads");
        for (CookingForBlockheadsSecretButton.Variant variant : CookingForBlockheadsSecretButton.Variant.values()) {
            Path recipeFile = recipesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(recipeFile), () -> "Missing recipe: " + recipeFile);
            JsonObject json = JsonParser.parseString(Files.readString(recipeFile, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("cookingforblockheads",
                    json.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString());
            assertEquals("cookingforblockheads",
                    json.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject()
                            .getAsJsonArray("values").get(0).getAsString());
            assertEquals("infinitybuttons:" + variant.blockId(),
                    json.getAsJsonObject("result").get("id").getAsString());
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void assertVariantSpec(
            CookingForBlockheadsSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            int expectedUnpressedLight,
            int expectedPressedLight,
            boolean expectedCutout,
            ResourceLocation expectedPressSound,
            ResourceLocation expectedReleaseSound
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertEquals(expectedUnpressedLight, variant.unpressedLightLevel());
        assertEquals(expectedPressedLight, variant.pressedLightLevel());
        assertEquals(expectedCutout, variant.isCutout());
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
