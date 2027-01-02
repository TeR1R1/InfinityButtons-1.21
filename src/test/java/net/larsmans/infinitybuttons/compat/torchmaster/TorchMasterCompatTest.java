package net.larsmans.infinitybuttons.compat.torchmaster;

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
class TorchMasterCompatTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testAllThreeVariantsHaveExpectedPropertiesShapesRenderLayersLightAndZeroBlockEntity() {
        assertEquals(3, TorchMasterSecretButton.Variant.values().length,
                "Expected exactly 3 TorchMaster secret button variants");
        assertEquals(3, TorchMasterBlocks.BLOCKS.getEntries().size(),
                "Expected 3 TorchMaster registered blocks");
        assertEquals(3, TorchMasterItems.ITEMS.getEntries().size(),
                "Expected 3 TorchMaster registered items");

        for (RegistryEntry<? extends Block> entry : TorchMasterBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof TorchMasterSecretButton,
                    () -> "Expected TorchMasterSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "TorchMaster compat blocks must remain zero-BlockEntity: " + entry.getId());

            TorchMasterSecretButton button = (TorchMasterSecretButton) rawBlock;
            TorchMasterSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "TorchMasterSecretButton must use non-recessed pulse curve: " + variant.blockId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button),
                    () -> "TorchMaster secret button must classify as SECRET_BUTTON: " + variant.blockId());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(button),
                    () -> "TorchMaster secret button must be included in recipe viewer secret info: "
                            + variant.blockId());
            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                    () -> "TorchMaster secret button must classify as CUTOUT: " + variant.blockId());
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));

            BlockState unpressed = button.defaultBlockState().setValue(TorchMasterSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(TorchMasterSecretButton.PRESSED, true);
            assertEquals(variant.unpressedLightLevel(), unpressed.getLightEmission(),
                    () -> "Unexpected unpressed light emission for " + variant.blockId());
            assertEquals(variant.pressedLightLevel(), pressed.getLightEmission(),
                    () -> "Unexpected pressed light emission for " + variant.blockId());

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedFacing = unpressed.setValue(TorchMasterSecretButton.FACING, facing);
                BlockState pressedFacing = pressed.setValue(TorchMasterSecretButton.FACING, facing);
                VoxelShape expectedShape = variant.shape();
                assertNotNull(expectedShape);
                AABB expectedBounds = expectedShape.bounds();
                AABB unpressedBounds = button.getShape(
                        unpressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()
                ).bounds();
                AABB pressedBounds = button.getShape(
                        pressedFacing, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()
                ).bounds();
                assertBoundsMatch(expectedBounds, unpressedBounds);
                assertBoundsMatch(expectedBounds, pressedBounds);

                for (Direction hitFace : Direction.values()) {
                    assertTrue(button.isClickableFace(unpressedFacing, hitFace),
                            () -> "Expected all faces clickable for " + variant.blockId() + " hit=" + hitFace);
                }
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When torchmaster is absent, resolveDustBlock must return fallback for "
                            + variant.blockId());
            assertSame(variant.pressSound(), button.getClickSound(true),
                    () -> "Unexpected press sound for " + variant.blockId());
            assertSame(variant.releaseSound(), button.getClickSound(false),
                    () -> "Unexpected release sound for " + variant.blockId());
            assertNotNull(variant.accentDust());
            assertNotNull(variant.primaryPressParticle());
            assertNotNull(variant.secondaryPressParticle());
        }
    }

    @Test
    void testVariantMetadataShapesLightParticlesSoundsAndDisguiseResolution() {
        assertVariantSpec(
                TorchMasterSecretButton.Variant.MEGA_TORCH,
                "torchmaster_megatorch_secret_button",
                "megatorch",
                14,
                15,
                6.0 / 16.0, 0.0, 6.0 / 16.0, 10.0 / 16.0, 1.0, 10.0 / 16.0,
                TorchMasterSecretButton.MEGA_TORCH_DUST,
                ParticleTypes.FLAME,
                ParticleTypes.LAVA,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                Blocks.OAK_PLANKS
        );
        assertVariantSpec(
                TorchMasterSecretButton.Variant.DREAD_LAMP,
                "torchmaster_dreadlamp_secret_button",
                "dreadlamp",
                12,
                15,
                0.0, 0.0, 0.0, 1.0, 1.0, 1.0,
                TorchMasterSecretButton.DREAD_LAMP_DUST,
                ParticleTypes.SOUL_FIRE_FLAME,
                ParticleTypes.WITCH,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                Blocks.OBSIDIAN
        );
        assertVariantSpec(
                TorchMasterSecretButton.Variant.FERAL_FLARE_LANTERN,
                "torchmaster_feral_flare_lantern_secret_button",
                "feral_flare_lantern",
                13,
                15,
                4.0 / 16.0, 2.0 / 16.0, 4.0 / 16.0, 12.0 / 16.0, 14.0 / 16.0, 12.0 / 16.0,
                TorchMasterSecretButton.FERAL_FLARE_DUST,
                ParticleTypes.END_ROD,
                ParticleTypes.GLOW,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.LANTERN_PLACE,
                Blocks.LANTERN
        );

        TorchMasterSecretButton disguised = TestBlockFactory.constructTestBlock(() -> new TorchMasterSecretButton(
                TestBlockFactory.testBlockProperties("torchmaster_disguise_probe"),
                TorchMasterSecretButton.Variant.MEGA_TORCH,
                () -> Blocks.TORCH
        ));
        BlockState resolved = DisguiseHelper.resolveDisguiseState(disguised.defaultBlockState());
        assertNotNull(resolved);
        assertSame(Blocks.TORCH, resolved.getBlock());
        assertSame(Blocks.TORCH, disguised.resolveDustBlock());

        TorchMasterSecretButton missing = TestBlockFactory.constructTestBlock(() -> new TorchMasterSecretButton(
                TestBlockFactory.testBlockProperties("torchmaster_missing_probe"),
                TorchMasterSecretButton.Variant.DREAD_LAMP,
                () -> Blocks.AIR
        ));
        assertNull(DisguiseHelper.resolveDisguiseState(missing.defaultBlockState()));
        assertSame(Blocks.OBSIDIAN, missing.resolveDustBlock());
    }

    @Test
    void testNativeModelReuseAndDualLoaderConditionalDatapackContracts() throws IOException {
        Path resourcesRoot = resolveMainResourcesRoot();
        List<Map.Entry<String, String>> variants = List.of(
                Map.entry("torchmaster_megatorch_secret_button", "megatorch"),
                Map.entry("torchmaster_dreadlamp_secret_button", "dreadlamp"),
                Map.entry("torchmaster_feral_flare_lantern_secret_button", "feral_flare_lantern")
        );

        for (Map.Entry<String, String> entry : variants) {
            String blockId = entry.getKey();
            String nativeId = entry.getValue();
            String expectedModel = "torchmaster:block/" + nativeId;

            Path blockstatePath = resourcesRoot.resolve("assets/infinitybuttons/blockstates/" + blockId + ".json");
            assertTrue(Files.isRegularFile(blockstatePath), "Missing blockstate: " + blockstatePath);
            JsonObject blockstate = parseJson(blockstatePath);
            JsonObject states = blockstate.getAsJsonObject("variants");
            assertEquals(8, states.size(), "Expected 8 pressed x facing variants in " + blockId);
            for (Map.Entry<String, JsonElement> stateEntry : states.entrySet()) {
                assertEquals(expectedModel, stateEntry.getValue().getAsJsonObject().get("model").getAsString(),
                        "Blockstate model must directly reuse native TorchMaster model for " + blockId);
            }

            Path itemModelPath = resourcesRoot.resolve("assets/infinitybuttons/models/item/" + blockId + ".json");
            assertTrue(Files.isRegularFile(itemModelPath), "Missing item model: " + itemModelPath);
            assertEquals(expectedModel, parseJson(itemModelPath).get("parent").getAsString(),
                    "Item model must directly parent native TorchMaster block model for " + blockId);

            Path staticClientItemDef = resourcesRoot.resolve("assets/infinitybuttons/items/" + blockId + ".json");
            assertFalse(Files.exists(staticClientItemDef),
                    "Static client item definition must not be committed; Gradle generates >=1.21.4 defs: " + blockId);

            Path recipePath = resourcesRoot.resolve("data/infinitybuttons/recipe/compat/torchmaster/" + blockId + ".json");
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

        // Explicitly confirm torchmaster:invisible_light is excluded
        for (TorchMasterSecretButton.Variant variant : TorchMasterSecretButton.Variant.values()) {
            assertFalse("invisible_light".equals(variant.disguiseTargetPath()),
                    "torchmaster:invisible_light must be explicitly excluded");
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void assertVariantSpec(
            TorchMasterSecretButton.Variant variant,
            String expectedBlockId,
            String expectedTargetPath,
            int expectedUnpressedLight,
            int expectedPressedLight,
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            Object expectedDust,
            Object expectedPrimaryParticle,
            Object expectedSecondaryParticle,
            SoundEvent expectedPressSound,
            SoundEvent expectedReleaseSound,
            Block expectedFallbackDust
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedTargetPath, variant.disguiseTargetPath());
        assertEquals(expectedUnpressedLight, variant.unpressedLightLevel());
        assertEquals(expectedPressedLight, variant.pressedLightLevel());
        assertEquals(expectedUnpressedLight, variant.lightLevel(false));
        assertEquals(expectedPressedLight, variant.lightLevel(true));
        AABB bounds = variant.shape().bounds();
        assertEquals(minX, bounds.minX, EPSILON);
        assertEquals(minY, bounds.minY, EPSILON);
        assertEquals(minZ, bounds.minZ, EPSILON);
        assertEquals(maxX, bounds.maxX, EPSILON);
        assertEquals(maxY, bounds.maxY, EPSILON);
        assertEquals(maxZ, bounds.maxZ, EPSILON);
        assertSame(expectedDust, variant.accentDust());
        assertSame(expectedPrimaryParticle, variant.primaryPressParticle());
        assertSame(expectedSecondaryParticle, variant.secondaryPressParticle());
        assertSame(expectedPressSound, variant.pressSound());
        assertSame(expectedReleaseSound, variant.releaseSound());
        assertSame(expectedFallbackDust, variant.fallbackDustBlock());
    }

    private static void assertBoundsMatch(AABB expected, AABB actual) {
        assertEquals(expected.minX, actual.minX, EPSILON);
        assertEquals(expected.minY, actual.minY, EPSILON);
        assertEquals(expected.minZ, actual.minZ, EPSILON);
        assertEquals(expected.maxX, actual.maxX, EPSILON);
        assertEquals(expected.maxY, actual.maxY, EPSILON);
        assertEquals(expected.maxZ, actual.maxZ, EPSILON);
    }

    private static void assertDualConditions(JsonObject json, String label) {
        assertTrue(json.has("neoforge:conditions"), "Missing neoforge:conditions in " + label);
        assertTrue(json.has("fabric:load_conditions"), "Missing fabric:load_conditions in " + label);
        JsonObject neoCond = json.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject();
        assertEquals("neoforge:mod_loaded", neoCond.get("type").getAsString());
        assertEquals(TorchMasterCompat.TORCHMASTER_MOD_ID, neoCond.get("modid").getAsString());
        JsonObject fabricCond = json.getAsJsonArray("fabric:load_conditions").get(0).getAsJsonObject();
        assertEquals("fabric:all_mods_loaded", fabricCond.get("condition").getAsString());
        assertEquals(TorchMasterCompat.TORCHMASTER_MOD_ID, fabricCond.getAsJsonArray("values").get(0).getAsString());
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
