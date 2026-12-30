package net.larsmans.infinitybuttons.compat.mcwlights;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
class McwLightsCompatTest {

    @Test
    void testAllSevenVariantsHaveExpectedLightLevelsPressTicksAndShapes() {
        assertEquals(7, McwLightsSecretButton.Variant.values().length,
                "Expected exactly 7 Macaw's Lights and Lamps secret button variants");

        for (RegistryEntry<? extends Block> entry : McwLightsBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof McwLightsSecretButton,
                    () -> "Expected McwLightsSecretButton for " + entry.getId());
            McwLightsSecretButton button = (McwLightsSecretButton) rawBlock;
            McwLightsSecretButton.Variant variant = button.getVariant();

            assertEquals(variant.blockId(), entry.getId().getPath());
            assertEquals(variant.pressTicks(), button.getPressTicks());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "McwLightsSecretButton must use non-recessed pulse curve: " + variant.blockId());

            BlockState unpressed = button.defaultBlockState().setValue(McwLightsSecretButton.PRESSED, false);
            BlockState pressed = button.defaultBlockState().setValue(McwLightsSecretButton.PRESSED, true);

            assertEquals(variant.unpressedLightLevel(), unpressed.getLightEmission(),
                    () -> "Unexpected unpressed light level for " + variant.blockId());
            assertEquals(variant.pressedLightLevel(), pressed.getLightEmission(),
                    () -> "Unexpected pressed light level for " + variant.blockId());
            assertTrue(pressed.getLightEmission() > unpressed.getLightEmission(),
                    () -> "Pressed light level must exceed unpressed light level for " + variant.blockId());

            VoxelShape shape = variant.shape();
            assertNotNull(shape);
            assertFalse(shape.isEmpty(), () -> "VoxelShape must not be empty for " + variant.blockId());
            assertSame(variant.fallbackDustBlock(), button.resolveDustBlock(),
                    () -> "When mcwlights is absent, resolveDustBlock must return fallback for " + variant.blockId());
        }
    }

    @Test
    void testSpecificVariantContracts() {
        assertVariantSpec(McwLightsSecretButton.Variant.WHITE_LAMP, "mcwlights_white_lamp_secret_button", "white_lamp", 30, 0, 15, false);
        assertVariantSpec(McwLightsSecretButton.Variant.CEILING_LIGHT, "mcwlights_ceiling_light_secret_button", "white_ceiling_light", 30, 0, 15, false);
        assertVariantSpec(McwLightsSecretButton.Variant.LAVA_LAMP, "mcwlights_lava_lamp_button", "lava_lamp", 30, 7, 14, false);
        assertVariantSpec(McwLightsSecretButton.Variant.BELL_LANTERN, "mcwlights_bell_lantern_button", "bell_lantern", 25, 8, 15, false);
        assertVariantSpec(McwLightsSecretButton.Variant.FESTIVE_LANTERN, "mcwlights_festive_lantern_button", "festive_lantern", 25, 8, 15, false);
        assertVariantSpec(McwLightsSecretButton.Variant.FRAMED_TORCH, "mcwlights_framed_torch_button", "framed_torch", 30, 10, 15, true);
        assertVariantSpec(McwLightsSecretButton.Variant.GOLDEN_CANDLE_HOLDER, "mcwlights_golden_candle_holder_button", "golden_candle_holder", 25, 8, 14, true);
    }

    @Test
    void testSoundHelperResolvesExistingVanillaAndFallsBackForMissingModSounds() {
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("mcwlights", "block.light_switch"),
                McwLightsSoundHelper.SOUND_LIGHT_SWITCH
        );
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("mcwlights", "block.torch_on"),
                McwLightsSoundHelper.SOUND_TORCH_ON
        );

        SoundEvent switchFallback = McwLightsSoundHelper.resolve(
                McwLightsSoundHelper.SOUND_LIGHT_SWITCH,
                SoundEvents.COPPER_BULB_TURN_ON
        );
        assertSame(SoundEvents.COPPER_BULB_TURN_ON, switchFallback,
                "Missing mcwlights:block.light_switch must fall back cleanly when mcwlights is absent");

        SoundEvent torchFallback = McwLightsSoundHelper.resolvePath(
                "block.torch_on",
                SoundEvents.FLINTANDSTEEL_USE
        );
        assertSame(SoundEvents.FLINTANDSTEEL_USE, torchFallback,
                "Missing mcwlights:block.torch_on must fall back cleanly when mcwlights is absent");

        assertSame(SoundEvents.LEVER_CLICK, McwLightsSoundHelper.resolvePath(null, SoundEvents.LEVER_CLICK));
        assertSame(SoundEvents.LEVER_CLICK, McwLightsSoundHelper.resolvePath("   ", SoundEvents.LEVER_CLICK));
        assertSame(SoundEvents.LEVER_CLICK, McwLightsSoundHelper.resolvePath("INVALID PATH!", SoundEvents.LEVER_CLICK));

        SoundEvent vanillaResolved = McwLightsSoundHelper.resolve(
                ResourceLocation.withDefaultNamespace("block.lever.click"),
                SoundEvents.STONE_BUTTON_CLICK_ON
        );
        assertSame(SoundEvents.LEVER_CLICK, vanillaResolved,
                "Registered vanilla sound must resolve directly from BuiltInRegistries.SOUND_EVENT");

        McwLightsSecretButton whiteLamp = TestBlockFactory.constructTestBlock(() -> new McwLightsSecretButton(
                TestBlockFactory.testBlockProperties("test_white_lamp_sound"),
                McwLightsSecretButton.Variant.WHITE_LAMP,
                () -> Blocks.REDSTONE_LAMP
        ));
        assertSame(SoundEvents.COPPER_BULB_TURN_ON, whiteLamp.getClickSound(true));
        assertSame(SoundEvents.COPPER_BULB_TURN_OFF, whiteLamp.getClickSound(false));

        McwLightsSecretButton framedTorch = TestBlockFactory.constructTestBlock(() -> new McwLightsSecretButton(
                TestBlockFactory.testBlockProperties("test_framed_torch_sound"),
                McwLightsSecretButton.Variant.FRAMED_TORCH,
                () -> Blocks.TORCH
        ));
        assertSame(SoundEvents.FLINTANDSTEEL_USE, framedTorch.getClickSound(true));
        assertSame(SoundEvents.COPPER_BULB_TURN_OFF, framedTorch.getClickSound(false));
    }

    private static void assertVariantSpec(
            McwLightsSecretButton.Variant variant,
            String expectedBlockId,
            String expectedDisguiseTarget,
            int expectedPressTicks,
            int expectedUnpressedLight,
            int expectedPressedLight,
            boolean expectedTorchSound
    ) {
        assertEquals(expectedBlockId, variant.blockId());
        assertEquals(expectedDisguiseTarget, variant.disguiseTargetPath());
        assertEquals(expectedPressTicks, variant.pressTicks());
        assertEquals(expectedUnpressedLight, variant.unpressedLightLevel());
        assertEquals(expectedPressedLight, variant.pressedLightLevel());
        assertEquals(expectedTorchSound, variant.usesTorchIgnitePressSound());
    }

    @Test
    void testZeroCustomBlockModelsAndNativeBlockstateMappings() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path blockModelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block");
        assertFalse(Files.exists(blockModelsDir.resolve("mcwlights")),
                "mcwlights compat must not create custom block models under models/block/mcwlights/");
        try (Stream<Path> walk = Files.walk(blockModelsDir)) {
            boolean anyMcwLightsModel = walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().contains("mcwlights"));
            assertFalse(anyMcwLightsModel,
                    "mcwlights compat must not create any custom block model JSON files under models/block/");
        }

        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        for (McwLightsSecretButton.Variant variant : McwLightsSecretButton.Variant.values()) {
            Path bsFile = blockstatesDir.resolve(variant.blockId() + ".json");
            assertTrue(Files.isRegularFile(bsFile), () -> "Missing blockstate: " + bsFile);
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            assertNotNull(variants);
            for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                assertTrue(model.startsWith("mcwlights:block/"),
                        () -> "Expected native mcwlights:block/ model in " + bsFile + " [" + entry.getKey() + "], got: " + model);
            }
        }

        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("mcwlights_white_lamp_secret_button.json"),
                "mcwlights:block/off/white_lamp_base",
                "mcwlights:block/white_lamp_base"
        );
        assertSwitchableBlockstateModels(
                blockstatesDir.resolve("mcwlights_ceiling_light_secret_button.json"),
                "mcwlights:block/off/white_ceiling_light_base",
                "mcwlights:block/white_ceiling_light_base"
        );
    }

    @Test
    void testNonFullLampSecretButtonsAnchorParticlesFlushToShapeBounds() {
        RecordingClientLevel clientLevel = RecordingClientLevel.create();
        BlockPos pos = new BlockPos(-4, 72, 9);

        for (McwLightsSecretButton.Variant variant : McwLightsSecretButton.Variant.values()) {
            McwLightsSecretButton button = TestBlockFactory.constructTestBlock(() -> new McwLightsSecretButton(
                    TestBlockFactory.testBlockProperties("test_anchor_" + variant.blockId()),
                    variant,
                    () -> Blocks.REDSTONE_LAMP
            ));
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState state = button.defaultBlockState().setValue(AbstractSecretButton.FACING, facing);
                AABB bounds = state.getShape(EmptyBlockGetter.INSTANCE, pos).bounds();
                Vec3 anchor = button.resolveParticleAnchor(clientLevel, pos, state);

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

                assertEquals(expectedX, anchor.x, 1e-6,
                        () -> "Unexpected anchor X for " + variant.blockId() + " facing " + facing);
                assertEquals(expectedY, anchor.y, 1e-6,
                        () -> "Unexpected anchor Y for " + variant.blockId() + " facing " + facing);
                assertEquals(expectedZ, anchor.z, 1e-6,
                        () -> "Unexpected anchor Z for " + variant.blockId() + " facing " + facing);
            }
        }
    }

    private static void assertSwitchableBlockstateModels(
            Path blockstateFile,
            String expectedOffModel,
            String expectedOnModel
    ) throws IOException {
        JsonObject variants = JsonParser.parseString(Files.readString(blockstateFile, StandardCharsets.UTF_8))
                .getAsJsonObject()
                .getAsJsonObject("variants");
        for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
            String key = entry.getKey();
            String model = entry.getValue().getAsJsonObject().get("model").getAsString();
            if (key.contains("pressed=false")) {
                assertEquals(expectedOffModel, model,
                        () -> "Expected off model for " + key + " in " + blockstateFile.getFileName());
            } else if (key.contains("pressed=true")) {
                assertEquals(expectedOnModel, model,
                        () -> "Expected lit model for " + key + " in " + blockstateFile.getFileName());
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
