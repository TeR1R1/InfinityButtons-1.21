package net.larsmans.infinitybuttons.compat.magnumtorch;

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
import net.minecraft.core.particles.ParticleTypes;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class MagnumTorchCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllThreeVariantsHaveExpectedPropertiesShapesRenderLayersLightAndZeroBlockEntity() {
        assertEquals(3, MagnumTorchSecretButton.Variant.values().length,
                "Expected exactly 3 Magnum Torch secret button variants");
        assertEquals(3, MagnumTorchBlocks.BLOCKS.getEntries().size(),
                "Expected 3 Magnum Torch registered blocks");
        assertEquals(3, MagnumTorchItems.ITEMS.getEntries().size(),
                "Expected 3 Magnum Torch registered items");

        for (RegistryEntry<? extends Block> entry : MagnumTorchBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof MagnumTorchSecretButton,
                    () -> "Expected MagnumTorchSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Magnum Torch compat blocks must remain zero-BlockEntity: " + entry.getId());

            MagnumTorchSecretButton button = (MagnumTorchSecretButton) rawBlock;
            MagnumTorchSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "MagnumTorchSecretButton must use non-recessed pulse curve: " + variant.blockId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button),
                    () -> "Magnum Torch secret button must classify as SECRET_BUTTON: " + variant.blockId());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(button),
                    () -> "Magnum Torch secret button must be included in recipe viewer secret info: " + variant.blockId());
            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                    () -> "Magnum Torch secret button must classify as CUTOUT: " + variant.blockId());
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));

            BlockState unpressed = button.defaultBlockState().setValue(MagnumTorchSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(MagnumTorchSecretButton.PRESSED, true);
            assertEquals(14, unpressed.getLightEmission(),
                    () -> "Unpressed light emission must be 14 for " + variant.blockId());
            assertEquals(15, pressed.getLightEmission(),
                    () -> "Pressed light emission must be 15 for " + variant.blockId());

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(MagnumTorchSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(MagnumTorchSecretButton.FACING, facing);
                VoxelShape expectedShape = variant.shape();
                assertNotNull(expectedShape);
                AABB unpressedBounds = button.getShape(
                        unpressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()
                ).bounds();
                AABB pressedBounds = button.getShape(
                        pressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()
                ).bounds();
                assertBoundsMatch(6.0 / 16.0, 0.0, 6.0 / 16.0, 10.0 / 16.0, 1.0, 10.0 / 16.0, unpressedBounds);
                assertBoundsMatch(6.0 / 16.0, 0.0, 6.0 / 16.0, 10.0 / 16.0, 1.0, 10.0 / 16.0, pressedBounds);

                for (Direction hitFace : Direction.values()) {
                    assertTrue(button.isClickableFace(unpressedFacing, hitFace),
                            () -> "Expected all faces clickable for " + variant.blockId() + " hit=" + hitFace);
                }
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When magnumtorch is absent, resolveDustBlock must return fallback for " + variant.blockId());
            assertSame(variant.pressSound(), button.getClickSound(true),
                    () -> "Unexpected press sound for " + variant.blockId());
            assertSame(variant.releaseSound(), button.getClickSound(false),
                    () -> "Unexpected release sound for " + variant.blockId());
            assertNotNull(variant.accentDust());
            assertNotNull(variant.pressAccentParticle());
        }
    }

    @Test
    void testVariantMetadataParticlesSoundsAndDisguiseResolution() {
        assertVariantSpec(
                MagnumTorchSecretButton.Variant.DIAMOND,
                "magnumtorch_diamond_magnum_torch_secret_button",
                "diamond_magnum_torch",
                MagnumTorchSecretButton.DIAMOND_DUST,
                ParticleTypes.ENCHANT,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                Blocks.DIAMOND_BLOCK
        );
        assertVariantSpec(
                MagnumTorchSecretButton.Variant.EMERALD,
                "magnumtorch_emerald_magnum_torch_secret_button",
                "emerald_magnum_torch",
                MagnumTorchSecretButton.EMERALD_DUST,
                ParticleTypes.HAPPY_VILLAGER,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                Blocks.EMERALD_BLOCK
        );
        assertVariantSpec(
                MagnumTorchSecretButton.Variant.AMETHYST,
                "magnumtorch_amethyst_magnum_torch_secret_button",
                "amethyst_magnum_torch",
                MagnumTorchSecretButton.AMETHYST_DUST,
                ParticleTypes.END_ROD,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundEvents.AMETHYST_BLOCK_STEP,
                Blocks.AMETHYST_BLOCK
        );

        MagnumTorchSecretButton disguised = TestBlockFactory.constructTestBlock(() -> new MagnumTorchSecretButton(
                TestBlockFactory.testBlockProperties("magnumtorch_disguise_probe"),
                MagnumTorchSecretButton.Variant.DIAMOND,
                () -> Blocks.TORCH
        ));
        BlockState resolved = DisguiseHelper.resolveDisguiseState(disguised.defaultBlockState());
        assertNotNull(resolved);
        assertSame(Blocks.TORCH, resolved.getBlock());
        assertSame(Blocks.TORCH, disguised.resolveDustBlock());

        MagnumTorchSecretButton missing = TestBlockFactory.constructTestBlock(() -> new MagnumTorchSecretButton(
                TestBlockFactory.testBlockProperties("magnumtorch_missing_probe"),
                MagnumTorchSecretButton.Variant.AMETHYST,
                () -> Blocks.AIR
        ));
        assertNull(DisguiseHelper.resolveDisguiseState(missing.defaultBlockState()));
        assertSame(Blocks.AMETHYST_BLOCK, missing.resolveDustBlock());
    }

    @Test
    void testNativeModelReuseAndDualLoaderConditionalDatapackContracts() throws IOException {
        Path resourcesRoot = resolveMainResourcesRoot();
        List<Map.Entry<String, String>> variants = List.of(
                Map.entry("magnumtorch_diamond_magnum_torch_secret_button", "diamond_magnum_torch"),
                Map.entry("magnumtorch_emerald_magnum_torch_secret_button", "emerald_magnum_torch"),
                Map.entry("magnumtorch_amethyst_magnum_torch_secret_button", "amethyst_magnum_torch")
        );

        for (Map.Entry<String, String> entry : variants) {
            String blockId = entry.getKey();
            String nativeId = entry.getValue();
            String expectedModel = "magnumtorch:block/" + nativeId;

            Path blockstatePath = resourcesRoot.resolve("assets/infinitybuttons/blockstates/" + blockId + ".json");
            assertTrue(Files.isRegularFile(blockstatePath), "Missing blockstate: " + blockstatePath);
            JsonObject blockstate = parseJson(blockstatePath);
            JsonObject states = blockstate.getAsJsonObject("variants");
            assertEquals(8, states.size(), "Expected 8 pressed x facing variants in " + blockId);
            for (Map.Entry<String, JsonElement> stateEntry : states.entrySet()) {
                assertEquals(expectedModel, stateEntry.getValue().getAsJsonObject().get("model").getAsString(),
                        "Blockstate model must directly reuse native Magnum Torch model for " + blockId);
            }

            Path itemModelPath = resourcesRoot.resolve("assets/infinitybuttons/models/item/" + blockId + ".json");
            assertTrue(Files.isRegularFile(itemModelPath), "Missing item model: " + itemModelPath);
            assertEquals(expectedModel, parseJson(itemModelPath).get("parent").getAsString(),
                    "Item model must directly parent native Magnum Torch block model for " + blockId);

            Path staticClientItemDef = resourcesRoot.resolve("assets/infinitybuttons/items/" + blockId + ".json");
            assertFalse(Files.exists(staticClientItemDef),
                    "Static client item definition must not be committed; Gradle generates >=1.21.4 defs: " + blockId);

            Path recipePath = resourcesRoot.resolve("data/infinitybuttons/recipe/compat/magnumtorch/" + blockId + ".json");
            assertTrue(Files.isRegularFile(recipePath), "Missing recipe: " + recipePath);
            JsonObject recipe = parseJson(recipePath);
            assertDualConditions(recipe, "recipe " + blockId);
            assertEquals("redstone", recipe.get("category").getAsString());
            assertEquals("infinitybuttons:" + blockId, recipe.getAsJsonObject("result").get("id").getAsString());

            Path lootPath = resourcesRoot.resolve("data/infinitybuttons/loot_table/blocks/" + blockId + ".json");
            assertTrue(Files.isRegularFile(lootPath), "Missing loot table: " + lootPath);
            JsonObject loot = parseJson(lootPath);
            assertDualConditions(loot, "loot table " + blockId);
            assertEquals("minecraft:block", loot.get("type").getAsString());

            Path advPath = resourcesRoot.resolve("data/infinitybuttons/advancement/recipe/redstone/" + blockId + ".json");
            assertTrue(Files.isRegularFile(advPath), "Missing recipe advancement: " + advPath);
            assertDualConditions(parseJson(advPath), "advancement " + blockId);
        }
    }

    private static void assertVariantSpec(
            MagnumTorchSecretButton.Variant variant,
            String expectedBlockId,
            String expectedTargetPath,
            Object expectedDust,
            Object expectedAccentParticle,
            SoundEvent expectedPressSound,
            SoundEvent expectedReleaseSound,
            Block expectedFallbackDust
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedTargetPath, variant.disguiseTargetPath());
        assertEquals(14, variant.unpressedLightLevel());
        assertEquals(15, variant.pressedLightLevel());
        assertEquals(14, variant.lightLevel(false));
        assertEquals(15, variant.lightLevel(true));
        assertSame(expectedDust, variant.accentDust());
        assertSame(expectedAccentParticle, variant.pressAccentParticle());
        assertSame(expectedPressSound, variant.pressSound());
        assertSame(expectedReleaseSound, variant.releaseSound());
        assertSame(expectedFallbackDust, variant.fallbackDustBlock());
    }

    private static void assertBoundsMatch(
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            AABB actual
    ) {
        assertEquals(minX, actual.minX, EPSILON);
        assertEquals(minY, actual.minY, EPSILON);
        assertEquals(minZ, actual.minZ, EPSILON);
        assertEquals(maxX, actual.maxX, EPSILON);
        assertEquals(maxY, actual.maxY, EPSILON);
        assertEquals(maxZ, actual.maxZ, EPSILON);
    }

    private static void assertDualConditions(JsonObject json, String label) {
        assertTrue(json.has("neoforge:conditions"), "Missing neoforge:conditions in " + label);
        assertTrue(json.has("fabric:load_conditions"), "Missing fabric:load_conditions in " + label);
        JsonObject neoCond = json.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject();
        assertEquals("neoforge:mod_loaded", neoCond.get("type").getAsString());
        assertEquals(MagnumTorchCompat.MAGNUM_TORCH_MOD_ID, neoCond.get("modid").getAsString());
        JsonObject fabricCond = json.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject();
        assertEquals("fabric:all_mods_loaded", fabricCond.get("condition").getAsString());
        assertEquals(MagnumTorchCompat.MAGNUM_TORCH_MOD_ID, fabricCond.getAsJsonArray("values").get(0).getAsString());
    }

    private static JsonObject parseJson(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Path resolveMainResourcesRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            Path candidate = dir.resolve("src/main/resources");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Unable to locate src/main/resources");
    }
}
