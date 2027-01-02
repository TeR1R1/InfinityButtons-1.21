package net.larsmans.infinitybuttons.compat.galosphere;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.AfterEach;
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

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
        ButtonFeedbackHelper.resetClientParticleCountScaler();
    }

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

            BlockState unpressed = button.defaultBlockState().setValue(AbstractSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(AbstractSecretButton.PRESSED, true);
            assertTrue(variant.unpressedLightLevel() >= 0 && variant.unpressedLightLevel() <= 15,
                    () -> "Unpressed light level must be in [0, 15] for " + variant.blockId());
            assertTrue(variant.pressedLightLevel() >= 0 && variant.pressedLightLevel() <= 15,
                    () -> "Pressed light level must be in [0, 15] for " + variant.blockId());
            assertEquals(variant.unpressedLightLevel(), unpressed.getLightEmission(),
                    () -> "Unexpected unpressed light level for " + variant.blockId());
            assertEquals(variant.pressedLightLevel(), pressed.getLightEmission(),
                    () -> "Unexpected pressed light level for " + variant.blockId());
            assertEquals(variant.lightLevel(false), unpressed.getLightEmission(),
                    () -> "lightLevel(false) must match unpressed getLightEmission for " + variant.blockId());
            assertEquals(variant.lightLevel(true), pressed.getLightEmission(),
                    () -> "lightLevel(true) must match pressed getLightEmission for " + variant.blockId());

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
                0,
                0,
                false,
                GalosphereSoundHelper.SOUND_MONSTROMETER_ACTIVATE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.COMBUSTION_TABLE,
                "galosphere_combustion_table_secret_button",
                "combustion_table",
                25,
                0,
                0,
                false,
                GalosphereSoundHelper.SOUND_COMBUSTION_TABLE_HIT,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.CHANDELIER,
                "galosphere_chandelier_button",
                "chandelier",
                30,
                15,
                10,
                true,
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE,
                GalosphereSoundHelper.SOUND_ALLURITE_PLACE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.PINK_SALT_LAMP,
                "galosphere_pink_salt_lamp_button",
                "pink_salt_lamp",
                20,
                12,
                15,
                true,
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT,
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.LUMIERE_LAMP,
                "galosphere_lumiere_lamp_secret_button",
                "lumiere_lamp",
                20,
                15,
                15,
                false,
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE
        );
        assertVariantSpec(
                GalosphereSecretButton.Variant.ALLURITE_LAMP,
                "galosphere_allurite_lamp_secret_button",
                "allurite_lamp",
                20,
                12,
                15,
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

    @Test
    void testCrystalLampSecondarySoundDeduplicationAndFallbackPressSound() {
        RecordingClientLevel clientLevel = RecordingClientLevel.create();
        BlockPos pos = new BlockPos(2, 64, 4);

        for (GalosphereSecretButton.Variant variant : GalosphereSecretButton.Variant.values()) {
            GalosphereSecretButton button = TestBlockFactory.constructTestBlock(() -> new GalosphereSecretButton(
                    TestBlockFactory.testBlockProperties("test_crystal_sound_" + variant.blockId()),
                    variant,
                    () -> Blocks.STONE
            ));
            BlockState state = button.defaultBlockState();
            boolean isCrystalLamp = variant == GalosphereSecretButton.Variant.PINK_SALT_LAMP
                    || variant == GalosphereSecretButton.Variant.LUMIERE_LAMP
                    || variant == GalosphereSecretButton.Variant.ALLURITE_LAMP;

            assertEquals(!isCrystalLamp, button.shouldPlayDefaultSecondarySoundOnBlockEvent(state),
                    () -> "Unexpected shouldPlayDefaultSecondarySoundOnBlockEvent for " + variant.blockId());

            if (isCrystalLamp) {
                assertSame(SoundEvents.AMETHYST_BLOCK_PLACE, variant.fallbackPressSound(),
                        () -> "Crystal lamp fallback press sound must avoid AMETHYST_BLOCK_CHIME overlap: " + variant.blockId());
                assertSame(SoundEvents.AMETHYST_BLOCK_PLACE, button.getClickSound(true),
                        () -> "Crystal lamp press sound fallback mismatch: " + variant.blockId());

                clientLevel.clearRecorded();
                assertTrue(state.triggerEvent(clientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 0));
                long pressChimeCount = clientLevel.localSounds().stream()
                        .filter(sound -> sound.sound() == SoundEvents.AMETHYST_BLOCK_CHIME)
                        .count();
                assertEquals(1L, pressChimeCount,
                        () -> "Crystal lamp press blockEvent must play AMETHYST_BLOCK_CHIME once: " + variant.blockId());

                clientLevel.clearRecorded();
                assertTrue(state.triggerEvent(clientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, 0));
                long releaseChimeCount = clientLevel.localSounds().stream()
                        .filter(sound -> sound.sound() == SoundEvents.AMETHYST_BLOCK_CHIME)
                        .count();
                assertEquals(1L, releaseChimeCount,
                        () -> "Crystal lamp release blockEvent must play AMETHYST_BLOCK_CHIME once: " + variant.blockId());
            }
        }
    }

    @Test
    void testSecretButtonParticleAnchorsRespectFullAndNonFullShapes() {
        RecordingClientLevel clientLevel = RecordingClientLevel.create();
        BlockPos pos = new BlockPos(3, 66, -1);

        for (GalosphereSecretButton.Variant variant : GalosphereSecretButton.Variant.values()) {
            GalosphereSecretButton button = TestBlockFactory.constructTestBlock(() -> new GalosphereSecretButton(
                    TestBlockFactory.testBlockProperties("test_anchor_" + variant.blockId()),
                    variant,
                    () -> Blocks.STONE
            ));
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState state = button.defaultBlockState().setValue(AbstractSecretButton.FACING, facing);
                AABB bounds = state.getShape(EmptyBlockGetter.INSTANCE, pos).bounds();
                Vec3 anchor = button.resolveParticleAnchor(clientLevel, pos, state);
                if (variant.isCutout()) {
                    double expectedX = switch (facing) {
                        case WEST -> pos.getX() + bounds.minX - 0.02d;
                        case EAST -> pos.getX() + bounds.maxX + 0.02d;
                        default -> pos.getX() + (bounds.minX + bounds.maxX) * 0.5d;
                    };
                    double expectedY = pos.getY() + (bounds.minY + bounds.maxY) * 0.5d;
                    double expectedZ = switch (facing) {
                        case NORTH -> pos.getZ() + bounds.minZ - 0.02d;
                        case SOUTH -> pos.getZ() + bounds.maxZ + 0.02d;
                        default -> pos.getZ() + (bounds.minZ + bounds.maxZ) * 0.5d;
                    };
                    assertEquals(expectedX, anchor.x, 1e-6);
                    assertEquals(expectedY, anchor.y, 1e-6);
                    assertEquals(expectedZ, anchor.z, 1e-6);
                } else {
                    assertEquals(pos.getX() + 0.5d + 0.52d * facing.getStepX(), anchor.x, 1e-6);
                    assertEquals(pos.getY() + 0.5d, anchor.y, 1e-6);
                    assertEquals(pos.getZ() + 0.5d + 0.52d * facing.getStepZ(), anchor.z, 1e-6);
                }
            }
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void assertVariantSpec(
            GalosphereSecretButton.Variant variant,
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
        assertEquals(expectedUnpressedLight, variant.lightLevel(false));
        assertEquals(expectedPressedLight, variant.lightLevel(true));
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
