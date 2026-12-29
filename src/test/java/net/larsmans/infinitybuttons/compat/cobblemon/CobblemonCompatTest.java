package net.larsmans.infinitybuttons.compat.cobblemon;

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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class CobblemonCompatTest {

    @Test
    void testAllFiveVariantsHaveExpectedPressTicksShapesCutoutAndZeroBlockEntity() {
        assertEquals(5, CobblemonSecretButton.Variant.values().length,
                "Expected exactly 5 Cobblemon secret button variants");

        for (RegistryEntry<? extends Block> entry : CobblemonBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof CobblemonSecretButton,
                    () -> "Expected CobblemonSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Cobblemon compat blocks must remain zero-BlockEntity: " + entry.getId());

            CobblemonSecretButton button = (CobblemonSecretButton) rawBlock;
            CobblemonSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertTrue(variant.isCutout(), () -> "All Cobblemon variants must be cutout: " + variant.blockId());
            assertTrue(button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "CobblemonSecretButton must use non-recessed pulse curve: " + variant.blockId());

            VoxelShape shape = variant.shape();
            assertNotNull(shape);
            assertFalse(shape.isEmpty(), () -> "VoxelShape must not be empty for " + variant.blockId());
            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                    () -> "Cobblemon variant must classify as CUTOUT: " + variant.blockId());
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When cobblemon is absent, resolveDustBlock must return fallback for " + variant.blockId());
        }
    }

    @Test
    void testSpecificVariantContracts() {
        assertVariantSpec(
                CobblemonSecretButton.Variant.HEALING_MACHINE,
                "cobblemon_healing_machine_secret_button",
                "healing_machine",
                30,
                CobblemonSoundHelper.SOUND_HEALING_MACHINE_ACTIVE,
                CobblemonSoundHelper.SOUND_PC_OFF
        );
        assertVariantSpec(
                CobblemonSecretButton.Variant.FOSSIL_ANALYZER,
                "cobblemon_fossil_analyzer_secret_button",
                "fossil_analyzer",
                30,
                CobblemonSoundHelper.SOUND_FOSSIL_MACHINE_ACTIVATE,
                CobblemonSoundHelper.SOUND_PC_OFF
        );
        assertVariantSpec(
                CobblemonSecretButton.Variant.MONITOR,
                "cobblemon_monitor_secret_button",
                "monitor",
                20,
                CobblemonSoundHelper.SOUND_PC_ON,
                CobblemonSoundHelper.SOUND_PC_OFF
        );
        assertVariantSpec(
                CobblemonSecretButton.Variant.DISPLAY_CASE,
                "cobblemon_display_case_secret_button",
                "display_case",
                20,
                CobblemonSoundHelper.SOUND_DISPLAY_CASE_ADD_ITEM,
                CobblemonSoundHelper.SOUND_DISPLAY_CASE_REMOVE_ITEM
        );
        assertVariantSpec(
                CobblemonSecretButton.Variant.GILDED_CHEST,
                "cobblemon_gilded_chest_secret_button",
                "gilded_chest",
                25,
                CobblemonSoundHelper.SOUND_GILDED_CHEST_OPEN,
                CobblemonSoundHelper.SOUND_GILDED_CHEST_CLOSE
        );
    }

    @Test
    void testSoundHelperConstantsAndCompatSoundHelperFallbacks() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "block.healing_machine.active"),
                CobblemonSoundHelper.SOUND_HEALING_MACHINE_ACTIVE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "block.fossil_machine.activate"),
                CobblemonSoundHelper.SOUND_FOSSIL_MACHINE_ACTIVATE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "pc.on"),
                CobblemonSoundHelper.SOUND_PC_ON
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "pc.off"),
                CobblemonSoundHelper.SOUND_PC_OFF
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "block.display_case.add_item"),
                CobblemonSoundHelper.SOUND_DISPLAY_CASE_ADD_ITEM
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "block.display_case.remove_item"),
                CobblemonSoundHelper.SOUND_DISPLAY_CASE_REMOVE_ITEM
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "block.gilded_chest.open"),
                CobblemonSoundHelper.SOUND_GILDED_CHEST_OPEN
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("cobblemon", "block.gilded_chest.close"),
                CobblemonSoundHelper.SOUND_GILDED_CHEST_CLOSE
        );

        assertSame(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(
                        CobblemonSoundHelper.SOUND_HEALING_MACHINE_ACTIVE,
                        SoundEvents.STONE_BUTTON_CLICK_ON
                ),
                "Missing cobblemon:block.healing_machine.active must fall back cleanly"
        );
        assertSame(
                SoundEvents.CHEST_OPEN,
                CompatSoundHelper.resolve(
                        CobblemonSoundHelper.SOUND_GILDED_CHEST_OPEN,
                        SoundEvents.CHEST_OPEN
                ),
                "Missing cobblemon:block.gilded_chest.open must fall back cleanly"
        );

        SoundEvent vanillaResolved = CompatSoundHelper.resolve(
                ResourceLocation.withDefaultNamespace("block.chest.open"),
                SoundEvents.STONE_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.CHEST_OPEN, vanillaResolved,
                "Registered vanilla sound must resolve directly from BuiltInRegistries.SOUND_EVENT");

        for (CobblemonSecretButton.Variant variant : CobblemonSecretButton.Variant.values()) {
            CobblemonSecretButton button = TestBlockFactory.constructTestBlock(() -> new CobblemonSecretButton(
                    TestBlockFactory.testBlockProperties("test_sound_" + variant.blockId()),
                    variant,
                    () -> Blocks.STONE
            ));
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "Press click sound must fall back when cobblemon is absent for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "Release click sound must fall back when cobblemon is absent for " + variant.blockId());
        }
    }

    @Test
    void testZeroCustomBlockModelsAndNativeBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("cobblemon")),
                "cobblemon compat must not create custom block models under models/block/cobblemon/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyCobblemonModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("cobblemon"));
            assertFalse(anyCobblemonModel,
                    "cobblemon compat must not create any custom block model JSON files under models/block/");
        }

        Path texturesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/textures");
        try (Stream<Path> walk = Files.walk(texturesDir)) {
            boolean anyCobblemonTexture = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.toString().contains("cobblemon"));
            assertFalse(anyCobblemonTexture,
                    "cobblemon compat must not create any custom texture files under textures/");
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        Map<String, String> expectedItemParents = Map.of(
                "cobblemon_healing_machine_secret_button", "cobblemon:block/healing_machine_0",
                "cobblemon_fossil_analyzer_secret_button", "cobblemon:block/fossil_analyzer",
                "cobblemon_monitor_secret_button", "cobblemon:block/monitor",
                "cobblemon_display_case_secret_button", "cobblemon:block/display_case",
                "cobblemon_gilded_chest_secret_button", "cobblemon:block/gilded_chest"
        );

        for (CobblemonSecretButton.Variant variant : CobblemonSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("cobblemon:block/"),
                        () -> "Expected native cobblemon:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }

            Path itemModelFile = itemModelsDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(itemModelFile), () -> "Missing item model: " + itemModelFile);
            String parent = JsonParser.parseString(Files.readString(itemModelFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .get("parent")
                    .getAsString();
            assertEquals(expectedItemParents.get(variant.blockId()), parent,
                    () -> "Item model parent must reference native cobblemon block model for " + variant.blockId());
        }

        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("cobblemon_healing_machine_secret_button.json"),
                "cobblemon:block/healing_machine_0",
                "cobblemon:block/healing_machine_active"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("cobblemon_fossil_analyzer_secret_button.json"),
                "cobblemon:block/fossil_analyzer",
                "cobblemon:block/fossil_analyzer_scanning"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("cobblemon_monitor_secret_button.json"),
                "cobblemon:block/monitor",
                "cobblemon:block/monitor_scanning_0"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("cobblemon_display_case_secret_button.json"),
                "cobblemon:block/display_case",
                "cobblemon:block/display_case"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("cobblemon_gilded_chest_secret_button.json"),
                "cobblemon:block/gilded_chest",
                "cobblemon:block/gilded_chest"
        );
    }

    private static void assertVariantSpec(
            CobblemonSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            ResourceLocation expectedPressSound,
            ResourceLocation expectedReleaseSound
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertTrue(variant.isCutout());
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
