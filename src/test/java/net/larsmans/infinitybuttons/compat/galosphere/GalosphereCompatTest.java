package net.larsmans.infinitybuttons.compat.galosphere;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.shapes.Shapes;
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
class GalosphereCompatTest {

    @Test
    void testAllSixVariantsHaveExpectedPressTicksShapesCutoutAndZeroBlockEntity() {
        assertEquals(6, GalosphereSecretButton.Variant.values().length,
                "Expected exactly 6 Galosphere secret button variants");

        for (RegistryEntry<? extends Block> entry : GalosphereBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof GalosphereSecretButton,
                    () -> "Expected GalosphereSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Galosphere compat blocks must remain zero-BlockEntity: " + entry.getId());

            GalosphereSecretButton button = (GalosphereSecretButton) rawBlock;
            GalosphereSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertEquals(variant.isCutout(), button.isCutout());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "GalosphereSecretButton must use non-recessed pulse curve: " + variant.blockId());

            VoxelShape shape = variant.shape();
            assertNotNull(shape);
            assertFalse(shape.isEmpty(), () -> "VoxelShape must not be empty for " + variant.blockId());
            if (variant.isCutout()) {
                assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button),
                        () -> "Cutout variant must classify as CUTOUT: " + variant.blockId());
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(button));
            } else {
                assertSame(Shapes.block(), shape,
                        () -> "Opaque variant must use full block shape: " + variant.blockId());
                assertNull(BlockRenderLayerHelper.classify(button),
                        () -> "Opaque variant must classify as null render layer: " + variant.blockId());
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            }

            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When galosphere is absent, resolveDustBlock must return fallback for " + variant.blockId());
        }
    }

    @Test
    void testSpecificVariantContracts() {
        assertVariantSpec(
                GalosphereSecretButton.Variant.BURROW_ANCHOR,
                "galosphere_burrow_anchor_secret_button",
                "burrow_anchor",
                30,
                false,
                GalosphereSoundHelper.SOUND_MONSTROMETER_ACTIVATE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.COMBUSTION_TABLE,
                "galosphere_combustion_table_secret_button",
                "combustion_table",
                25,
                false,
                GalosphereSoundHelper.SOUND_COMBUSTION_TABLE_HIT,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.CHANDELIER,
                "galosphere_chandelier_button",
                "chandelier",
                30,
                true,
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE,
                GalosphereSoundHelper.SOUND_ALLURITE_PLACE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.PINK_SALT_LAMP,
                "galosphere_pink_salt_lamp_button",
                "pink_salt_lamp",
                20,
                true,
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT,
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.LUMIERE_LAMP,
                "galosphere_lumiere_lamp_secret_button",
                "lumiere_lamp",
                20,
                false,
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.ALLURITE_LAMP,
                "galosphere_allurite_lamp_secret_button",
                "allurite_lamp",
                20,
                false,
                GalosphereSoundHelper.SOUND_ALLURITE_PLACE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
    }

    @Test
    void testSoundHelperResolvesExistingVanillaAndFallsBackForMissingModSounds() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("galosphere", "block.monstrometer.activate"),
                GalosphereSoundHelper.SOUND_MONSTROMETER_ACTIVATE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("galosphere", "block.monstrometer.deactivate"),
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("galosphere", "block.combustion_table.hit"),
                GalosphereSoundHelper.SOUND_COMBUSTION_TABLE_HIT
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("galosphere", "block.lumiere.place"),
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("galosphere", "block.allurite.place"),
                GalosphereSoundHelper.SOUND_ALLURITE_PLACE
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("galosphere", "block.pink_salt_lamp.hit"),
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT
        );

        assertSame(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                GalosphereSoundHelper.resolve(
                        GalosphereSoundHelper.SOUND_MONSTROMETER_ACTIVATE,
                        SoundEvents.STONE_BUTTON_CLICK_ON
                ),
                "Missing galosphere:block.monstrometer.activate must fall back cleanly"
        );
        assertSame(
                SoundEvents.AMETHYST_BLOCK_CHIME,
                GalosphereSoundHelper.resolvePath("block.lumiere.place", SoundEvents.AMETHYST_BLOCK_CHIME),
                "Missing galosphere:block.lumiere.place must fall back cleanly"
        );
        assertSame(SoundEvents.LEVER_CLICK, GalosphereSoundHelper.resolvePath(null, SoundEvents.LEVER_CLICK));
        assertSame(SoundEvents.LEVER_CLICK, GalosphereSoundHelper.resolvePath("   ", SoundEvents.LEVER_CLICK));
        assertSame(SoundEvents.LEVER_CLICK, GalosphereSoundHelper.resolvePath("INVALID PATH!", SoundEvents.LEVER_CLICK));

        SoundEvent vanillaResolved = GalosphereSoundHelper.resolve(
                ResourceLocation.withDefaultNamespace("block.amethyst_block.chime"),
                SoundEvents.STONE_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, vanillaResolved,
                "Registered vanilla sound must resolve directly from BuiltInRegistries.SOUND_EVENT");

        for (GalosphereSecretButton.Variant variant : GalosphereSecretButton.Variant.values()) {
            GalosphereSecretButton button = TestBlockFactory.constructTestBlock(() -> new GalosphereSecretButton(
                    TestBlockFactory.testBlockProperties("test_sound_" + variant.blockId()),
                    variant,
                    () -> Blocks.STONE
            ));
            assertSame(variant.fallbackPressSound(), button.getClickSound(true),
                    () -> "Press click sound must fall back when galosphere is absent for " + variant.blockId());
            assertSame(variant.fallbackReleaseSound(), button.getClickSound(false),
                    () -> "Release click sound must fall back when galosphere is absent for " + variant.blockId());
        }
    }

    @Test
    void testZeroCustomBlockModelsAndNativeBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("galosphere")),
                "galosphere compat must not create custom block models under models/block/galosphere/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyGalosphereModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("galosphere"));
            assertFalse(anyGalosphereModel,
                    "galosphere compat must not create any custom block model JSON files under models/block/");
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path itemModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/item");
        for (GalosphereSecretButton.Variant variant : GalosphereSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("galosphere:block/"),
                        () -> "Expected native galosphere:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }

            Path itemModelFile = itemModelsDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(itemModelFile), () -> "Missing item model: " + itemModelFile);
            String parent = JsonParser.parseString(Files.readString(itemModelFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .get("parent")
                    .getAsString();
            assertEquals("galosphere:block/" + variant.disguiseTargetPath(), parent,
                    () -> "Item model parent must reference native galosphere block model for " + variant.blockId());
        }

        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("galosphere_burrow_anchor_secret_button.json"),
                "galosphere:block/burrow_anchor",
                "galosphere:block/powered_burrow_anchor"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("galosphere_chandelier_button.json"),
                "galosphere:block/chandelier",
                "galosphere:block/soul_chandelier"
        );
    }

    private static void assertVariantSpec(
            GalosphereSecretButton.Variant variant,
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
