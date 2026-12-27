package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.CurtainButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.GrandfatherClockButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.LampPullButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.chipped.ChippedBigLanternButton;
import net.larsmans.infinitybuttons.compat.chipped.ChippedBlocks;
import net.larsmans.infinitybuttons.compat.chipped.ChippedWorkbenchButton;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightBossTrophyButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class BlockRenderLayerTest {

    @Test
    void testCoreTorchRedstoneTorchAndLanternVariantsClassifyAsCutout() {
        List<RegistryEntry<Block>> coreDisguiseBlocks = List.of(
                InfinityButtonsBlocks.TORCH_BUTTON,
                InfinityButtonsBlocks.WALL_TORCH_BUTTON,
                InfinityButtonsBlocks.TORCH_LEVER,
                InfinityButtonsBlocks.WALL_TORCH_LEVER,
                InfinityButtonsBlocks.SOUL_TORCH_BUTTON,
                InfinityButtonsBlocks.SOUL_WALL_TORCH_BUTTON,
                InfinityButtonsBlocks.SOUL_TORCH_LEVER,
                InfinityButtonsBlocks.SOUL_WALL_TORCH_LEVER,
                InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON,
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON,
                InfinityButtonsBlocks.REDSTONE_TORCH_LEVER,
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER,
                InfinityButtonsBlocks.LANTERN_BUTTON,
                InfinityButtonsBlocks.LANTERN_LEVER,
                InfinityButtonsBlocks.SOUL_LANTERN_BUTTON,
                InfinityButtonsBlocks.SOUL_LANTERN_LEVER
        );
        assertEquals(16, coreDisguiseBlocks.size(), "Expected 16 core torch, redstone torch, and lantern variants");

        for (RegistryEntry<Block> entry : coreDisguiseBlocks) {
            Block block = entry.get();
            assertEquals(
                    BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected CUTOUT render layer for " + entry.getId()
            );
            assertTrue(
                    BlockRenderLayerHelper.isCutoutBlock(block),
                    () -> "Expected isCutoutBlock=true for " + entry.getId()
            );
        }
    }

    @Test
    void testAllRegisteredCoreCutoutAndTranslucentBlocksClassifyConsistently() {
        int translucentCount = 0;
        int cutoutCount = 0;

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            BlockRenderLayerHelper.RenderLayer layer = BlockRenderLayerHelper.classify(block);

            if (block instanceof SafeEmergencyButton) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.TRANSLUCENT,
                        layer,
                        () -> "Expected TRANSLUCENT render layer for " + entry.getId()
                );
                translucentCount++;
            } else if (block instanceof EmergencyButton
                    || block instanceof ConsoleButton
                    || block instanceof LampButton
                    || block instanceof LetterButton
                    || block instanceof LanternButton
                    || block instanceof TorchButton
                    || block instanceof RedstoneTorchButton
                    || block instanceof DoorbellButton) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        layer,
                        () -> "Expected CUTOUT render layer for " + entry.getId()
                );
                cutoutCount++;
            } else {
                assertNull(
                        layer,
                        () -> "Expected default (null) render layer for opaque block " + entry.getId()
                );
            }
        }

        assertEquals(17, translucentCount, "Expected 17 SafeEmergencyButton blocks to classify as TRANSLUCENT");
        assertTrue(cutoutCount >= 16, "Expected at least 16 cutout blocks in core registry");

        assertNull(BlockRenderLayerHelper.classify(InfinityButtonsBlocks.OAK_LARGE_BUTTON.get()));
        assertNull(BlockRenderLayerHelper.classify(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()));
        assertNull(BlockRenderLayerHelper.classify(null));
        assertNull(BlockRenderLayerHelper.classifyType(null));

        Map<Block, BlockRenderLayerHelper.RenderLayer> collected = new LinkedHashMap<>();
        BlockRenderLayerHelper.forEachRenderLayerBlock(collected::put);
        assertEquals(translucentCount + cutoutCount, collected.size());
    }

    @Test
    void testMyNethersDelightTorchVariantsClassifyAsCutout() {
        Set<String> compatBlockPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : MyNethersDelightBlocks.BLOCKS.getEntries()) {
            compatBlockPaths.add(entry.getId().getPath());
        }
        assertEquals(
                Set.of(
                        "powdery_torch_button",
                        "powdery_wall_torch_button",
                        "powdery_torch_lever",
                        "powdery_wall_torch_lever",
                        "hoglin_trophy_button",
                        "zoglin_trophy_button",
                        "skoglin_trophy_button",
                        "golden_trophy_button",
                        "blazier_button",
                        "potted_bullet_pepper_button",
                        "nether_stove_secret_button",
                        "bullet_pepper_crate_secret_button"
                ),
                compatBlockPaths
        );

        // MyNethersDelightBlocks registers powdery_torch_button / powdery_torch_lever as TorchButton,
        // powdery_wall_torch_button / powdery_wall_torch_lever as WallTorchButton, and hoglin_trophy_button as HoglinTrophyButton.
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(TorchButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(WallTorchButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(RedstoneTorchButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(RedstoneWallTorchButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(LanternButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(Doorbell.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(CreateMechanicalButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(CreateMechanicalButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, BlockRenderLayerHelper.classifyType(SafeEmergencyButton.class));
        assertNull(BlockRenderLayerHelper.classifyType(HoglinTrophyButton.class));
        assertFalse(BlockRenderLayerHelper.isCutoutBlockType(HoglinTrophyButton.class));

        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyPropRenderLayer(NetherPropButton.Style.BLAZIER.getRenderLayer())
        );
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyPropRenderLayer(NetherPropButton.Style.POTTED_BULLET_PEPPER.getRenderLayer())
        );
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.TRANSLUCENT,
                BlockRenderLayerHelper.classifyPropRenderLayer(HandcraftedPropButton.Style.BERRY_JAM_JAR.getRenderLayer())
        );
        assertNull(BlockRenderLayerHelper.classifyPropRenderLayer(HandcraftedPropButton.Style.GOLDEN_MEDIUM_POT.getRenderLayer()));

        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(SupplementariesMechanismButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(FaucetButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(CrankButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(HourglassButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(FaucetButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(CrankButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(HourglassButton.class));
    }

    @Test
    void testBopFantasyButtonsClassifyAsCutoutOrTranslucent() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(BopFantasyButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(BopFantasyButton.class));

        assertFalse(BopFantasyButton.Variant.GLOWSHROOM.translucent());
        assertTrue(BopFantasyButton.Variant.ROSE_QUARTZ.translucent());
        assertFalse(BopFantasyButton.Variant.FLESH.translucent());
        assertFalse(BopFantasyButton.Variant.BRIMSTONE_FUMAROLE.translucent());

        Set<String> bopPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : BopBlocks.BLOCKS.getEntries()) {
            bopPaths.add(entry.getId().getPath());
        }
        assertTrue(bopPaths.containsAll(Set.of(
                "glowshroom_button",
                "rose_quartz_button",
                "flesh_button",
                "brimstone_fumarole_button"
        )));

        Path bopModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("bop");
        for (String template : List.of(
                "fantasy_button_cutout.json",
                "fantasy_button_cutout_pressed.json",
                "fantasy_button_cutout_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(bopModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
        for (String template : List.of(
                "fantasy_button_translucent.json",
                "fantasy_button_translucent_pressed.json",
                "fantasy_button_translucent_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(bopModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:translucent", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:translucent render_type in " + template);
        }
    }

    @Test
    void testWaystonesRunicButtonsClassifyAsCutout() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(WaystonesRunicButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(WaystonesRunicButton.class));

        Set<String> waystonesPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : WaystonesBlocks.BLOCKS.getEntries()) {
            waystonesPaths.add(entry.getId().getPath());
        }
        assertTrue(waystonesPaths.containsAll(Set.of(
                "waystone_runic_button",
                "deepslate_waystone_runic_button",
                "blackstone_waystone_runic_button",
                "end_stone_waystone_runic_button",
                "warp_plate_lock_button",
                "sharestone_resonance_button",
                "portstone_resonance_button"
        )));

        Path wsModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("waystones");
        for (String template : List.of(
                "runic_button_cutout.json",
                "runic_button_cutout_pressed.json",
                "runic_button_cutout_inventory.json",
                "warp_plate_lock_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(wsModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
    }

    @Test
    void testChippedWorkbenchAndBigLanternButtonsClassifyAsCutout() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(ChippedWorkbenchButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(ChippedWorkbenchButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(ChippedBigLanternButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(ChippedBigLanternButton.class));

        assertEquals(9, ChippedBlocks.BLOCKS.getEntries().size());
        Path chippedModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("chipped");
        assertTrue(Files.isDirectory(chippedModelsDir), "Expected chipped block models directory");
        try (Stream<Path> stream = Files.list(chippedModelsDir)) {
            List<Path> models = stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json")).toList();
            assertEquals(22, models.size(), "Expected 22 Chipped block models (14 workbench + 8 big lantern)");
            for (Path model : models) {
                JsonObject json = JsonParser.parseString(Files.readString(model, StandardCharsets.UTF_8))
                        .getAsJsonObject();
                assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                        () -> "Expected minecraft:cutout render_type in " + model.getFileName());
            }
        }
    }

    @Test
    void testAnotherFurnitureMechanismButtonsClassifyAsCutout() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(AnotherFurnitureMechanismButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(AnotherFurnitureMechanismButton.class));
        for (Class<? extends Block> cls : List.of(
                ServiceBellButton.class,
                GrandfatherClockButton.class,
                LampPullButton.class,
                CurtainButton.class
        )) {
            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(cls),
                    () -> "Expected CUTOUT render layer for " + cls.getSimpleName());
            assertTrue(BlockRenderLayerHelper.isCutoutBlockType(cls),
                    () -> "Expected isCutoutBlockType=true for " + cls.getSimpleName());
        }

        assertEquals(4, AnotherFurnitureBlocks.BLOCKS.getEntries().size());
        Path afModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("anotherfurniture");
        assertTrue(Files.isDirectory(afModelsDir), "Expected anotherfurniture block models directory");
        try (Stream<Path> stream = Files.list(afModelsDir)) {
            List<Path> models = stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json")).toList();
            assertEquals(8, models.size(), "Expected 8 Another Furniture block models (4 base + 4 full)");
            for (Path model : models) {
                JsonObject json = JsonParser.parseString(Files.readString(model, StandardCharsets.UTF_8))
                        .getAsJsonObject();
                assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                        () -> "Expected minecraft:cutout render_type in " + model.getFileName());
            }
        }
    }

    @Test
    void testDeeperDarkerButtonsClassifyAsCutout() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(DeeperDarkerButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(DeeperDarkerButton.class));

        Set<String> ddPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : DeeperDarkerBlocks.BLOCKS.getEntries()) {
            ddPaths.add(entry.getId().getPath());
        }
        assertEquals(Set.of(
                "sculk_jaw_button",
                "sculk_transmitter_button",
                "porous_sculk_gleam_button",
                "ancient_vase_button"
        ), ddPaths);

        Path ddModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("deeperdarker");
        assertTrue(Files.isDirectory(ddModelsDir), "Expected deeperdarker block models directory");
        for (String template : List.of(
                "sculk_button_cutout.json",
                "sculk_button_cutout_pressed.json",
                "sculk_button_cutout_inventory.json",
                "ancient_vase_button_template.json",
                "ancient_vase_button_pressed_template.json",
                "ancient_vase_button_inventory_template.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(ddModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
    }

    @Test
    void testExposureOpticalButtonsClassifyAsCutout() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(ExposureOpticalButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(ExposureOpticalButton.class));

        Set<String> exposurePaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : ExposureBlocks.BLOCKS.getEntries()) {
            exposurePaths.add(entry.getId().getPath());
        }
        assertEquals(Set.of(
                "camera_shutter_button",
                "lightroom_print_button",
                "photograph_frame_secret_button"
        ), exposurePaths);

        Path exposureModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("exposure");
        for (String model : List.of(
                "camera_shutter_button.json",
                "camera_shutter_button_pressed.json",
                "camera_shutter_button_inventory.json",
                "lightroom_print_button.json",
                "lightroom_print_button_pressed.json",
                "lightroom_print_button_inventory.json",
                "photograph_frame_secret_button.json",
                "photograph_frame_secret_button_pressed.json",
                "photograph_frame_secret_button_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(exposureModelsDir.resolve(model), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + model);
        }
    }

    @Test
    void testAetherButtonsClassifyAsCutoutOrTranslucent() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(AetherCelestialButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(AetherCelestialButton.class));

        assertTrue(AetherCelestialButton.Variant.BLUE_AERCLOUD.translucent());
        assertFalse(AetherCelestialButton.Variant.AETHER_ALTAR.translucent());
        assertFalse(AetherCelestialButton.Variant.CHEST_MIMIC.translucent());

        Set<String> aetherPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : AetherBlocks.BLOCKS.getEntries()) {
            aetherPaths.add(entry.getId().getPath());
        }
        assertEquals(Set.of(
                "blue_aercloud_button",
                "aether_altar_button",
                "chest_mimic_button",
                "carved_stone_secret_button",
                "angelic_stone_secret_button",
                "hellfire_stone_secret_button",
                "ambrosium_torch_button",
                "ambrosium_wall_torch_button"
        ), aetherPaths);

        Path aetherModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("aether");
        assertTrue(Files.isDirectory(aetherModelsDir), "Expected aether block models directory");
        for (String template : List.of(
                "celestial_button_cutout.json",
                "celestial_button_cutout_pressed.json",
                "celestial_button_cutout_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(aetherModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
        for (String template : List.of(
                "celestial_button_translucent.json",
                "celestial_button_translucent_pressed.json",
                "celestial_button_translucent_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(aetherModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:translucent", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:translucent render_type in " + template);
        }
    }

    @Test
    void testAllSafeEmergencyButtonTemplatesDeclareTranslucentRenderType() throws IOException {
        Path safeDir = resolveSafeEmergencyButtonModelsDirectory();
        List<Path> templates;
        try (Stream<Path> stream = Files.list(safeDir)) {
            templates = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().startsWith("safe_emergency_button_"))
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();
        }

        Set<String> expectedTemplateNames = Set.of(
                "safe_emergency_button_closed.json",
                "safe_emergency_button_inventory.json",
                "safe_emergency_button_open.json",
                "safe_emergency_button_pressed.json",
                "safe_emergency_button_wall_open.json",
                "safe_emergency_button_wall_pressed.json"
        );
        Set<String> actualTemplateNames = new TreeSet<>();
        for (Path template : templates) {
            actualTemplateNames.add(template.getFileName().toString());
        }
        assertEquals(expectedTemplateNames, actualTemplateNames, "Expected all 6 safe_emergency_button_*.json templates");

        List<String> failures = new ArrayList<>();
        for (Path template : templates) {
            JsonObject json = JsonParser.parseString(Files.readString(template, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonElement renderType = json.get("render_type");
            if (renderType == null
                    || !renderType.isJsonPrimitive()
                    || !renderType.getAsJsonPrimitive().isString()
                    || !"minecraft:translucent".equals(renderType.getAsString())) {
                failures.add(template.getFileName() + " missing \"render_type\": \"minecraft:translucent\"");
            }
        }
        assertTrue(failures.isEmpty(), () -> "Safe emergency button template render_type failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testHandcraftedTrophiesAndCrockeryPropsClassifyAsCutoutWhileSolidTrophiesRemainSolid() {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(HandcraftedTrophyButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(HandcraftedTrophyButton.class));

        List<RegistryEntry<Block>> handcraftedTrophies = List.of(
                HandcraftedBlocks.BEAR_TROPHY_BUTTON,
                HandcraftedBlocks.BLAZE_TROPHY_BUTTON,
                HandcraftedBlocks.FOX_TROPHY_BUTTON,
                HandcraftedBlocks.GOAT_TROPHY_BUTTON,
                HandcraftedBlocks.WOLF_TROPHY_BUTTON,
                HandcraftedBlocks.WITHER_SKELETON_TROPHY_BUTTON
        );
        assertEquals(6, handcraftedTrophies.size(), "Expected 6 Handcrafted trophy buttons");
        for (RegistryEntry<Block> entry : handcraftedTrophies) {
            Block block = constructTestBlock(entry::createUnregisteredInstance);
            assertEquals(
                    BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected CUTOUT render layer for " + entry.getId()
            );
            assertTrue(
                    BlockRenderLayerHelper.isCutoutBlock(block),
                    () -> "Expected isCutoutBlock=true for " + entry.getId()
            );
        }

        assertEquals(DecorativePropButton.PropRenderLayer.CUTOUT, HandcraftedPropButton.Style.TERRACOTTA_CUP.getRenderLayer());
        assertEquals(DecorativePropButton.PropRenderLayer.CUTOUT, HandcraftedPropButton.Style.WHITE_PLATE.getRenderLayer());
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyPropRenderLayer(HandcraftedPropButton.Style.TERRACOTTA_CUP.getRenderLayer())
        );
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyPropRenderLayer(HandcraftedPropButton.Style.WHITE_PLATE.getRenderLayer())
        );
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classify(constructTestBlock(HandcraftedBlocks.TERRACOTTA_CUP_BUTTON::createUnregisteredInstance))
        );
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classify(constructTestBlock(HandcraftedBlocks.WHITE_PLATE_BUTTON::createUnregisteredInstance))
        );

        assertNull(BlockRenderLayerHelper.classifyType(HoglinTrophyButton.class));
        assertFalse(BlockRenderLayerHelper.isCutoutBlockType(HoglinTrophyButton.class));
        assertNull(BlockRenderLayerHelper.classify(constructTestBlock(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON::createUnregisteredInstance)));
        assertNull(BlockRenderLayerHelper.classifyType(NetherTrophyButton.class));
        assertFalse(BlockRenderLayerHelper.isCutoutBlockType(NetherTrophyButton.class));
        //? if neoforge {
        assertNull(BlockRenderLayerHelper.classifyType(TwilightBossTrophyButton.class));
        assertFalse(BlockRenderLayerHelper.isCutoutBlockType(TwilightBossTrophyButton.class));
        //?}
    }

    @Test
    void testAllBlockModelsUseMinecraftNamespacedRenderType() throws IOException {
        Path blockModelsDir = resolveAssetsDirectory().resolve("models/block");
        assertTrue(Files.isDirectory(blockModelsDir), "Expected block models directory");

        List<String> failures = new ArrayList<>();
        int checkedWithRenderType = 0;
        try (Stream<Path> stream = Files.walk(blockModelsDir)) {
            List<Path> modelFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();
            for (Path modelFile : modelFiles) {
                JsonObject json = JsonParser.parseString(Files.readString(modelFile, StandardCharsets.UTF_8))
                        .getAsJsonObject();
                JsonElement renderTypeElement = json.get("render_type");
                if (renderTypeElement == null) {
                    continue;
                }
                checkedWithRenderType++;
                Path relative = blockModelsDir.relativize(modelFile);
                if (!renderTypeElement.isJsonPrimitive() || !renderTypeElement.getAsJsonPrimitive().isString()) {
                    failures.add(relative + " has non-string render_type: " + renderTypeElement);
                    continue;
                }
                String renderType = renderTypeElement.getAsString();
                if (!renderType.startsWith("minecraft:") || renderType.length() <= "minecraft:".length()) {
                    failures.add(relative + " uses non-namespaced render_type \"" + renderType + "\"");
                }
            }
        }

        assertTrue(checkedWithRenderType > 0, "Expected at least one block model with render_type");
        assertTrue(
                failures.isEmpty(),
                () -> "Block models with invalid/non-namespaced render_type:\n - " + String.join("\n - ", failures)
        );
    }

    @Test
    void testAllRegisteredBlocksMatchModelRenderType() throws IOException {
        Path assetsDir = resolveAssetsDirectory();
        Path blockstatesDir = assetsDir.resolve("blockstates");
        Path modelsDir = assetsDir.resolve("models");
        assertTrue(Files.isDirectory(blockstatesDir), "Expected blockstates directory");
        assertTrue(Files.isDirectory(modelsDir), "Expected models directory");

        List<IBRegistry<Block>> compatRegistries = new ArrayList<>();
        compatRegistries.add(MyNethersDelightBlocks.BLOCKS);
        compatRegistries.add(HandcraftedBlocks.BLOCKS);
        compatRegistries.add(CreateBlocks.BLOCKS);
        compatRegistries.add(BopBlocks.BLOCKS);
        compatRegistries.add(SupplementariesBlocks.BLOCKS);
        compatRegistries.add(FarmersDelightBlocks.BLOCKS);
        compatRegistries.add(WaystonesBlocks.BLOCKS);
        compatRegistries.add(ChippedBlocks.BLOCKS);
        compatRegistries.add(AnotherFurnitureBlocks.BLOCKS);
        compatRegistries.add(DeeperDarkerBlocks.BLOCKS);
        compatRegistries.add(ExposureBlocks.BLOCKS);
        compatRegistries.add(AetherBlocks.BLOCKS);
        //? if neoforge {
        compatRegistries.add(TwilightForestBlocks.BLOCKS);
        //?}

        List<String> failures = new ArrayList<>();
        int checkedRenderLayerBlocks = 0;

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            checkedRenderLayerBlocks += verifyBlockMatchesModelRenderType(
                    entry,
                    entry.get(),
                    blockstatesDir,
                    modelsDir,
                    failures
            );
        }
        for (IBRegistry<Block> registry : compatRegistries) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                checkedRenderLayerBlocks += verifyBlockMatchesModelRenderType(
                        entry,
                        constructCompatTestBlock(entry),
                        blockstatesDir,
                        modelsDir,
                        failures
                );
            }
        }

        assertTrue(
                checkedRenderLayerBlocks >= 100,
                "Expected at least 100 blocks declaring cutout/translucent models, found " + checkedRenderLayerBlocks
        );
        assertTrue(
                failures.isEmpty(),
                () -> "Render layer mismatches between block models and BlockRenderLayerHelper:\n - "
                        + String.join("\n - ", failures)
        );
    }

    private static int verifyBlockMatchesModelRenderType(
            RegistryEntry<? extends Block> entry,
            Block block,
            Path blockstatesDir,
            Path modelsDir,
            List<String> failures
    ) throws IOException {
        String blockPath = entry.getId().getPath();
        Path blockstateFile = blockstatesDir.resolve(blockPath + ".json");
        if (!Files.isRegularFile(blockstateFile)) {
            failures.add(entry.getId() + " is missing blockstate file " + blockstateFile.getFileName());
            return 0;
        }

        JsonObject blockstateJson = JsonParser.parseString(Files.readString(blockstateFile, StandardCharsets.UTF_8))
                .getAsJsonObject();
        Set<String> referencedModels = new LinkedHashSet<>();
        collectModelReferences(blockstateJson, referencedModels);

        Set<String> declaredRenderTypes = new LinkedHashSet<>();
        for (String modelRef : referencedModels) {
            collectLocalModelRenderTypes(modelRef, modelsDir, new HashSet<>(), declaredRenderTypes);
        }

        BlockRenderLayerHelper.RenderLayer expectedLayer = null;
        if (declaredRenderTypes.contains("minecraft:translucent")) {
            expectedLayer = BlockRenderLayerHelper.RenderLayer.TRANSLUCENT;
        } else if (declaredRenderTypes.contains("minecraft:cutout")
                || declaredRenderTypes.contains("minecraft:cutout_mipped")) {
            expectedLayer = BlockRenderLayerHelper.RenderLayer.CUTOUT;
        }
        if (expectedLayer == null) {
            return 0;
        }

        BlockRenderLayerHelper.RenderLayer actualLayer = BlockRenderLayerHelper.classify(block);
        if (actualLayer != expectedLayer) {
            failures.add(entry.getId() + " declares " + declaredRenderTypes
                    + " in models " + referencedModels
                    + " but BlockRenderLayerHelper.classify returned " + actualLayer
                    + " (expected " + expectedLayer + ")");
        }
        return 1;
    }

    private static void collectModelReferences(JsonElement element, Set<String> out) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            JsonElement modelElement = obj.get("model");
            if (modelElement != null && modelElement.isJsonPrimitive() && modelElement.getAsJsonPrimitive().isString()) {
                out.add(modelElement.getAsString());
            }
            for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                collectModelReferences(entry.getValue(), out);
            }
        } else if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (JsonElement item : array) {
                collectModelReferences(item, out);
            }
        }
    }

    private static void collectLocalModelRenderTypes(
            String modelRef,
            Path modelsDir,
            Set<String> visited,
            Set<String> outRenderTypes
    ) throws IOException {
        if (modelRef == null || !modelRef.startsWith(InfinityButtons.MOD_ID + ":") || !visited.add(modelRef)) {
            return;
        }
        String relativePath = modelRef.substring((InfinityButtons.MOD_ID + ":").length());
        Path modelFile = modelsDir.resolve(relativePath + ".json");
        if (!Files.isRegularFile(modelFile)) {
            return;
        }
        JsonObject modelJson = JsonParser.parseString(Files.readString(modelFile, StandardCharsets.UTF_8))
                .getAsJsonObject();
        JsonElement renderTypeElement = modelJson.get("render_type");
        if (renderTypeElement != null && renderTypeElement.isJsonPrimitive() && renderTypeElement.getAsJsonPrimitive().isString()) {
            outRenderTypes.add(renderTypeElement.getAsString());
        }
        JsonElement parentElement = modelJson.get("parent");
        if (parentElement != null && parentElement.isJsonPrimitive() && parentElement.getAsJsonPrimitive().isString()) {
            collectLocalModelRenderTypes(parentElement.getAsString(), modelsDir, visited, outRenderTypes);
        }
    }

    private static Block constructCompatTestBlock(RegistryEntry<? extends Block> entry) {
        if (entry == MyNethersDelightBlocks.POWDERY_WALL_TORCH_BUTTON
                || entry == MyNethersDelightBlocks.POWDERY_WALL_TORCH_LEVER
                || entry == AetherBlocks.AMBROSIUM_WALL_TORCH_BUTTON) {
            boolean isLever = entry == MyNethersDelightBlocks.POWDERY_WALL_TORCH_LEVER;
            return constructTestBlock(() -> new WallTorchButton(
                    testBlockProperties(entry.getId().getPath()),
                    ParticleTypes.FLAME,
                    isLever,
                    () -> Blocks.TORCH
            ));
        }
        return constructTestBlock(entry::createUnregisteredInstance);
    }

    private static BlockBehaviour.Properties testBlockProperties(String name) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }

    private static <T extends Block> T constructTestBlock(Supplier<T> factory) {
        if (!(BuiltInRegistries.BLOCK instanceof MappedRegistry<?> mappedRegistry)) {
            return factory.get();
        }
        try {
            Field frozenField = MappedRegistry.class.getDeclaredField("frozen");
            frozenField.setAccessible(true);
            boolean wasFrozen = frozenField.getBoolean(mappedRegistry);
            if (!wasFrozen) {
                return factory.get();
            }
            Field intrusiveField = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            intrusiveField.setAccessible(true);
            frozenField.setBoolean(mappedRegistry, false);
            try {
                T block = factory.get();
                Object holders = intrusiveField.get(mappedRegistry);
                if (holders instanceof Map<?, ?> holderMap) {
                    holderMap.remove(block);
                }
                return block;
            } finally {
                frozenField.setBoolean(mappedRegistry, true);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to construct test block on frozen registry", e);
        }
    }

    private static Path resolveAssetsDirectory() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources/assets/infinitybuttons");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate infinitybuttons assets directory from "
                + Path.of("").toAbsolutePath());
    }

    private static Path resolveSafeEmergencyButtonModelsDirectory() {
        return resolveAssetsDirectory().resolve("models/block/emergency_buttons/safe");
    }
}
