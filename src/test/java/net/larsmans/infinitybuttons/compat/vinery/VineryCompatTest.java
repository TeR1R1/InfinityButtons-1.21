package net.larsmans.infinitybuttons.compat.vinery;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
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
class VineryCompatTest {

    @Test
    void testAllSixVariantsHaveExpectedPressTicksShapesCutoutAndZeroBlockEntity() {
        assertEquals(6, VinerySecretButton.Variant.values().length,
                "Expected exactly 6 Vinery secret button variants");

        int cutoutCount = 0;
        int solidCount = 0;

        for (RegistryEntry<? extends Block> entry : VineryBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof VinerySecretButton,
                    () -> "Expected VinerySecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Vinery compat blocks must remain zero-BlockEntity: " + entry.getId());

            VinerySecretButton button = (VinerySecretButton) rawBlock;
            VinerySecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertEquals(variant.isCutout(), button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "VinerySecretButton must use non-recessed pulse curve: " + variant.blockId());

            VoxelShape shape = variant.shape();
            assertNotNull(shape);
            assertFalse(shape.isEmpty(), () -> "VoxelShape must not be empty for " + variant.blockId());

            if (variant.isCutout()) {
                cutoutCount++;
                assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                        () -> "Cutout Vinery variant must classify as CUTOUT: " + variant.blockId());
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));
            } else {
                solidCount++;
                assertNull(BlockRenderLayerHelper.classify(button),
                        () -> "Solid Vinery variant must classify as null render layer: " + variant.blockId());
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When vinery is absent, resolveDustBlock must return fallback for " + variant.blockId());
        }

        assertEquals(5, cutoutCount, "Expected exactly 5 cutout Vinery variants");
        assertEquals(1, solidCount, "Expected exactly 1 solid Vinery variant (dark_cherry_drawer)");
    }

    @Test
    void testSpecificVariantContracts() {
        assertVariantSpec(
                VinerySecretButton.Variant.WINE_BOX,
                "vinery_wine_box_secret_button",
                "wine_box",
                30,
                true,
                VinerySoundHelper.SOUND_CABINET_OPEN,
                VinerySoundHelper.SOUND_CABINET_CLOSE
        );
        assertVariantSpec(
                VinerySecretButton.Variant.DARK_CHERRY_DRAWER,
                "vinery_dark_cherry_drawer_secret_button",
                "dark_cherry_drawer",
                30,
                false,
                VinerySoundHelper.SOUND_DRAWER_OPEN,
                VinerySoundHelper.SOUND_DRAWER_CLOSE
        );
        assertVariantSpec(
                VinerySecretButton.Variant.OAK_WINE_RACK,
                "vinery_oak_wine_rack_secret_button",
                "oak_wine_rack_mid",
                30,
                true,
                VinerySoundHelper.SOUND_CABINET_OPEN,
                VinerySoundHelper.SOUND_CABINET_CLOSE
        );
        assertVariantSpec(
                VinerySecretButton.Variant.FERMENTATION_BARREL,
                "vinery_fermentation_barrel_secret_button",
                "fermentation_barrel",
                30,
                true,
                VinerySoundHelper.SOUND_CABINET_OPEN,
                VinerySoundHelper.SOUND_CABINET_CLOSE
        );
        assertVariantSpec(
                VinerySecretButton.Variant.GRAPEVINE_POT,
                "vinery_grapevine_pot_secret_button",
                "grapevine_pot",
                25,
                true,
                VinerySoundHelper.SOUND_GRAPEVINE_POT_SQUEEZE,
                VinerySoundHelper.SOUND_GRAPEVINE_POT_SQUEEZE
        );
        assertVariantSpec(
                VinerySecretButton.Variant.STORAGE_POT,
                "vinery_storage_pot_secret_button",
                "storage_pot",
                25,
                true,
                VinerySoundHelper.SOUND_DRAWER_OPEN,
                VinerySoundHelper.SOUND_DRAWER_CLOSE
        );
    }

    @Test
    void testSoundHelperConstantsAndCompatSoundHelperFallbacks() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("vinery", "cabinet_open"),
                VinerySoundHelper.SOUND_CABINET_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("vinery", "cabinet_close"),
                VinerySoundHelper.SOUND_CABINET_CLOSE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("vinery", "drawer_open"),
                VinerySoundHelper.SOUND_DRAWER_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("vinery", "drawer_close"),
                VinerySoundHelper.SOUND_DRAWER_CLOSE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("vinery", "block.grapevine_pot.squeeze"),
                VinerySoundHelper.SOUND_GRAPEVINE_POT_SQUEEZE
        );

        assertSame(
                SoundEvents.BARREL_OPEN,
                CompatSoundHelper.resolve(
                        VinerySoundHelper.SOUND_CABINET_OPEN,
                        SoundEvents.BARREL_OPEN
                ),
                "Missing vinery:cabinet_open must fall back cleanly"
        );
        assertSame(
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(
                        VinerySoundHelper.SOUND_GRAPEVINE_POT_SQUEEZE,
                        SoundEvents.WOODEN_BUTTON_CLICK_ON
                ),
                "Missing vinery:block.grapevine_pot.squeeze must fall back cleanly"
        );

        SoundEvent vanillaResolved = CompatSoundHelper.resolve(
                ResourceLocation.withDefaultNamespace("block.barrel.open"),
                SoundEvents.WOODEN_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.BARREL_OPEN, vanillaResolved,
                "Registered vanilla sound must resolve directly from BuiltInRegistries.SOUND_EVENT");

        for (VinerySecretButton.Variant variant : VinerySecretButton.Variant.values()) {
            VinerySecretButton button = TestBlockFactory.constructTestBlock(() -> new VinerySecretButton(
                    TestBlockFactory.testBlockProperties("test_sound_" + variant.blockId()),
                    variant,
                    () -> Blocks.OAK_PLANKS
            ));
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "Press click sound must fall back when vinery is absent for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "Release click sound must fall back when vinery is absent for " + variant.blockId());
        }
    }

    @Test
    void testZeroCustomBlockModelsAndNativeBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("vinery")),
                "vinery compat must not create custom block models under models/block/vinery/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyVineryModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("vinery"));
            assertFalse(anyVineryModel,
                    "vinery compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyVineryTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("vinery"));
            assertFalse(anyVineryTexture,
                    "vinery compat must not create any custom texture files under textures/");
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedItemParents = Map.of(
                "vinery_wine_box_secret_button", "vinery:block/wine_box_closed",
                "vinery_dark_cherry_drawer_secret_button", "vinery:block/dark_cherry_drawer_closed",
                "vinery_oak_wine_rack_secret_button", "vinery:block/oak_wine_rack_3_closed",
                "vinery_fermentation_barrel_secret_button", "vinery:block/fermentation_barrel",
                "vinery_grapevine_pot_secret_button", "vinery:block/grapevine_pot",
                "vinery_storage_pot_secret_button", "vinery:block/storage_pot"
        );

        for (VinerySecretButton.Variant variant : VinerySecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            assertEquals(8, variants.size(), () -> "Expected 8 facing x pressed states in " + bsFile);
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("vinery:block/"),
                        () -> "Expected native vinery:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }

            Path itemModelFile = itemModelsDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(itemModelFile), () -> "Missing item model: " + itemModelFile);
            String parent = JsonParser.parseString(Files.readString(itemModelFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .get("parent")
                    .getAsString();
            assertEquals(expectedItemParents.get(variant.blockId()), parent,
                    () -> "Item model parent must reference native vinery block model for " + variant.blockId());
        }

        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("vinery_wine_box_secret_button.json"),
                "vinery:block/wine_box_closed",
                "vinery:block/wine_box_open"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("vinery_dark_cherry_drawer_secret_button.json"),
                "vinery:block/dark_cherry_drawer_closed",
                "vinery:block/dark_cherry_drawer_open"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("vinery_oak_wine_rack_secret_button.json"),
                "vinery:block/oak_wine_rack_3_closed",
                "vinery:block/oak_wine_rack_3_open"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("vinery_fermentation_barrel_secret_button.json"),
                "vinery:block/fermentation_barrel",
                "vinery:block/fermentation_barrel"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("vinery_grapevine_pot_secret_button.json"),
                "vinery:block/grapevine_pot",
                "vinery:block/grapevine_pot"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("vinery_storage_pot_secret_button.json"),
                "vinery:block/storage_pot",
                "vinery:block/storage_pot"
        );
    }

    private static void assertVariantSpec(
            VinerySecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            boolean expectedCutout,
            ResourceLocation expectedPressSound,
            ResourceLocation expectedReleaseSound
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertEquals(expectedCutout, variant.isCutout());
        assertEquals(expectedPressSound, variant.pressSoundId());
        assertEquals(expectedReleaseSound, variant.releaseSoundId());
    }

    private static void assertSwitchableBlockstateModels(
            Path blockstateFile,
            String expectedUnpressedModel,
            String expectedPressedModel
    ) throws IOException {
        JsonObject variants = JsonParser.parseString(Files.readString(blockstateFile, StandardCharsets.UTF_8))
                .getAsJsonObject()
                .getAsJsonObject("variants");
        for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
            String key = entry.getKey();
            String model = entry.getValue().getAsJsonObject().get("model").getAsString();
            if (key.contains("pressed=false")) {
                assertEquals(expectedUnpressedModel, model,
                        () -> "Expected unpressed model for " + key + " in " + blockstateFile.getFileName());
            } else if (key.contains("pressed=true")) {
                assertEquals(expectedPressedModel, model,
                        () -> "Expected pressed model for " + key + " in " + blockstateFile.getFileName());
            }
        }
    }

    private static Path findRepositoryRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.exists(dir.resolve("settings.gradle")) && Files.isDirectory(dir.resolve("src/main/resources"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }
}
