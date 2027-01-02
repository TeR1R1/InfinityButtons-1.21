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
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonSecretButton;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsSecretButton;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresSecretButton;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersSecretButton;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesSecretButton;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmSecretButton;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsSecretButton;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchCompat;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchSecretButton;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterBlocks;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterCompat;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterSecretButton;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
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

        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            BopFantasyButton instance = TestBlockFactory.constructTestBlock(
                    () -> new BopFantasyButton(BopFantasyButton.createProperties(variant), variant)
            );
            BlockRenderLayerHelper.RenderLayer expectedLayer = variant == BopFantasyButton.Variant.ROSE_QUARTZ
                    ? BlockRenderLayerHelper.RenderLayer.TRANSLUCENT
                    : BlockRenderLayerHelper.RenderLayer.CUTOUT;
            assertEquals(
                    expectedLayer,
                    BlockRenderLayerHelper.classify(instance),
                    () -> "Expected " + expectedLayer + " render layer for BopFantasyButton." + variant.name()
            );
            assertEquals(
                    expectedLayer == BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.isCutoutBlock(instance),
                    () -> "Unexpected isCutoutBlock result for BopFantasyButton." + variant.name()
            );
        }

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

        Path compatModelsDir = resolveAssetsDirectory().resolve("models/block/compat");
        Path bopModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("bop");
        for (String template : List.of(
                "compat_overlay_button_cutout.json",
                "compat_overlay_button_cutout_pressed.json",
                "compat_overlay_button_cutout_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(compatModelsDir.resolve(template), StandardCharsets.UTF_8))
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

        Path compatModelsDir = resolveAssetsDirectory().resolve("models/block/compat");
        Path wsModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("waystones");
        for (String template : List.of(
                "compat_overlay_button_cutout.json",
                "compat_overlay_button_cutout_pressed.json",
                "compat_overlay_button_cutout_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(compatModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
        JsonObject warpPlateJson = JsonParser.parseString(
                Files.readString(wsModelsDir.resolve("warp_plate_lock_inventory.json"), StandardCharsets.UTF_8)
        ).getAsJsonObject();
        assertEquals("minecraft:cutout", warpPlateJson.get("render_type").getAsString(),
                () -> "Expected minecraft:cutout render_type in warp_plate_lock_inventory.json");
    }

    @Test
    void testAnotherFurnitureMechanismButtonsClassifyAsCutout() throws IOException {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(AnotherFurnitureMechanismButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(AnotherFurnitureMechanismButton.class));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classifyType(ServiceBellButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(ServiceBellButton.class));

        assertEquals(1, AnotherFurnitureBlocks.BLOCKS.getEntries().size());
        Path afModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("anotherfurniture");
        assertTrue(Files.isDirectory(afModelsDir), "Expected anotherfurniture block models directory");
        try (Stream<Path> stream = Files.list(afModelsDir)) {
            List<Path> models = stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".json")).toList();
            assertEquals(2, models.size(), "Expected 2 Another Furniture block models (1 base + 1 full)");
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

        Path compatModelsDir = resolveAssetsDirectory().resolve("models/block/compat");
        Path ddModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("deeperdarker");
        assertTrue(Files.isDirectory(ddModelsDir), "Expected deeperdarker block models directory");
        for (String template : List.of(
                "compat_button_cutout.json",
                "compat_button_cutout_pressed.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(compatModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
        for (String template : List.of(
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
                "lightroom_print_button"
        ), exposurePaths);

        Path exposureModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("exposure");
        for (String model : List.of(
                "lightroom_print_button.json",
                "lightroom_print_button_pressed.json",
                "lightroom_print_button_inventory.json"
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

        Path compatModelsDir = resolveAssetsDirectory().resolve("models/block/compat");
        Path aetherModelsDir = resolveSafeEmergencyButtonModelsDirectory().getParent().getParent().resolve("aether");
        assertTrue(Files.isDirectory(aetherModelsDir), "Expected aether block models directory");
        for (String template : List.of(
                "compat_button_cutout.json",
                "compat_button_cutout_pressed.json",
                "compat_button_cutout_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(compatModelsDir.resolve(template), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals("minecraft:cutout", json.get("render_type").getAsString(),
                    () -> "Expected minecraft:cutout render_type in " + template);
        }
        for (String template : List.of(
                "compat_button_translucent.json",
                "compat_button_translucent_pressed.json",
                "compat_button_translucent_inventory.json"
        )) {
            JsonObject json = JsonParser.parseString(Files.readString(compatModelsDir.resolve(template), StandardCharsets.UTF_8))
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
            Block block = TestBlockFactory.constructTestBlock(entry::createUnregisteredInstance);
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
                BlockRenderLayerHelper.classify(TestBlockFactory.constructTestBlock(HandcraftedBlocks.TERRACOTTA_CUP_BUTTON::createUnregisteredInstance))
        );
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classify(TestBlockFactory.constructTestBlock(HandcraftedBlocks.WHITE_PLATE_BUTTON::createUnregisteredInstance))
        );

        assertNull(BlockRenderLayerHelper.classifyType(HoglinTrophyButton.class));
        assertFalse(BlockRenderLayerHelper.isCutoutBlockType(HoglinTrophyButton.class));
        assertNull(BlockRenderLayerHelper.classify(TestBlockFactory.constructTestBlock(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON::createUnregisteredInstance)));
        assertNull(BlockRenderLayerHelper.classifyType(NetherTrophyButton.class));
        assertFalse(BlockRenderLayerHelper.isCutoutBlockType(NetherTrophyButton.class));
    }

    @Test
    void testLootrTrophyButtonClassifiesAsCutoutWhileBarrelsRemainOpaque() {
        Block trophy = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON);
        Block barrel = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_BARREL_SECRET_BUTTON);
        Block openedBarrel = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_OPENED_BARREL_SECRET_BUTTON);

        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(trophy));
        assertTrue(BlockRenderLayerHelper.isCutoutBlock(trophy));
        assertNull(BlockRenderLayerHelper.classify(barrel));
        assertFalse(BlockRenderLayerHelper.isCutoutBlock(barrel));
        assertNull(BlockRenderLayerHelper.classify(openedBarrel));
        assertFalse(BlockRenderLayerHelper.isCutoutBlock(openedBarrel));
    }

    @Test
    void testTomsStorageSecretButtonsClassifyAsOpaque() {
        assertEquals(5, TomsStorageBlocks.BLOCKS.getEntries().size(),
                "Expected 5 Tom's Storage secret buttons");
        for (RegistryEntry<? extends Block> entry : TomsStorageBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertNull(
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected opaque (null) render layer for Tom's Storage block " + entry.getId()
            );
            assertFalse(
                    BlockRenderLayerHelper.isCutoutBlock(block),
                    () -> "Expected isCutoutBlock=false for Tom's Storage block " + entry.getId()
            );
        }
    }

    @Test
    void testMcwLightsSecretButtonsClassifyAsCutout() {
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(McwLightsSecretButton.class));
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(McwLightsSecretButton.class));
        assertEquals(7, McwLightsBlocks.BLOCKS.getEntries().size(),
                "Expected 7 Macaw's Lights and Lamps secret buttons");

        for (RegistryEntry<? extends Block> entry : McwLightsBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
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
    void testGalosphereSecretButtonsClassifyByVariantCutoutFlag() {
        assertEquals(6, GalosphereBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Galosphere secret buttons");

        for (RegistryEntry<? extends Block> entry : GalosphereBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof GalosphereSecretButton,
                    () -> "Expected GalosphereSecretButton for " + entry.getId());
            GalosphereSecretButton galosphereButton = (GalosphereSecretButton) block;
            if (galosphereButton.isCutout()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for " + entry.getId()
                );
                assertTrue(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=true for " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque Galosphere block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque Galosphere block " + entry.getId()
                );
            }
        }
    }

    @Test
    void testCobblemonSecretButtonsClassifyAsCutout() {
        assertEquals(5, CobblemonBlocks.BLOCKS.getEntries().size(),
                "Expected 5 Cobblemon secret buttons");
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(CobblemonSecretButton.class),
                "Expected CobblemonSecretButton class to classify as CUTOUT"
        );

        for (RegistryEntry<? extends Block> entry : CobblemonBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof CobblemonSecretButton,
                    () -> "Expected CobblemonSecretButton for " + entry.getId());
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
    void testVinerySecretButtonsClassifyByVariantCutoutFlag() {
        assertEquals(6, VineryBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Vinery secret buttons");

        for (RegistryEntry<? extends Block> entry : VineryBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof VinerySecretButton,
                    () -> "Expected VinerySecretButton for " + entry.getId());
            VinerySecretButton vineryButton = (VinerySecretButton) block;
            if (vineryButton.isCutout()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for " + entry.getId()
                );
                assertTrue(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=true for " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque Vinery block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque Vinery block " + entry.getId()
                );
            }
        }
    }

    @Test
    void testCookingForBlockheadsSecretButtonsClassifyByVariantCutoutFlag() {
        assertEquals(6, CookingForBlockheadsBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Cooking for Blockheads secret buttons");

        for (RegistryEntry<? extends Block> entry : CookingForBlockheadsBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof CookingForBlockheadsSecretButton,
                    () -> "Expected CookingForBlockheadsSecretButton for " + entry.getId());
            CookingForBlockheadsSecretButton cfbButton = (CookingForBlockheadsSecretButton) block;
            if (cfbButton.isCutout()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for " + entry.getId()
                );
                assertTrue(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=true for " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque CFB block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque CFB block " + entry.getId()
                );
            }
        }
    }

    @Test
    void testMcwFurnituresSecretButtonsClassifyByVariantRenderLayer() {
        assertEquals(6, McwFurnituresBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Macaw's Furniture secret buttons");

        for (RegistryEntry<? extends Block> entry : McwFurnituresBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof McwFurnituresSecretButton,
                    () -> "Expected McwFurnituresSecretButton for " + entry.getId());
            McwFurnituresSecretButton mcwButton = (McwFurnituresSecretButton) block;
            if (mcwButton.isTranslucent()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.TRANSLUCENT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected TRANSLUCENT render layer for " + entry.getId()
                );
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(block));
            } else if (mcwButton.isCutout()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for " + entry.getId()
                );
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(block));
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for solid mcwfurnitures block " + entry.getId()
                );
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(block));
            }
        }
    }

    @Test
    void testStorageDrawersSecretButtonsClassifyAsSolid() {
        assertEquals(6, StorageDrawersBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Storage Drawers secret buttons");

        for (RegistryEntry<? extends Block> entry : StorageDrawersBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof StorageDrawersSecretButton,
                    () -> "Expected StorageDrawersSecretButton for " + entry.getId());
            assertNull(
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected null render layer for solid storagedrawers block " + entry.getId()
            );
            assertFalse(BlockRenderLayerHelper.isCutoutBlock(block));
        }
    }

    @Test
    void testFishOfThievesSecretButtonsClassifyAsCutout() {
        assertEquals(6, FishOfThievesBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Fish of Thieves secret buttons");

        for (RegistryEntry<? extends Block> entry : FishOfThievesBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof FishOfThievesSecretButton,
                    () -> "Expected FishOfThievesSecretButton for " + entry.getId());
            assertEquals(
                    BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected CUTOUT render layer for fishofthieves block " + entry.getId()
            );
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(block));
        }
    }

    @Test
    void testPfmSecretButtonsClassifyAsCutout() {
        assertEquals(6, PfmCompatBlocks.BLOCKS.getEntries().size(),
                "Expected 6 PFM secret buttons");

        for (RegistryEntry<? extends Block> entry : PfmCompatBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof PfmSecretButton,
                    () -> "Expected PfmSecretButton for " + entry.getId());
            assertEquals(
                    BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected CUTOUT render layer for pfm block " + entry.getId()
            );
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(block));
        }
    }

    @Test
    void testMagnumTorchSecretButtonsClassifyAsCutout() {
        assertEquals(3, MagnumTorchBlocks.BLOCKS.getEntries().size(),
                "Expected 3 Magnum Torch secret buttons");

        for (RegistryEntry<? extends Block> entry : MagnumTorchBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof MagnumTorchSecretButton,
                    () -> "Expected MagnumTorchSecretButton for " + entry.getId());
            assertEquals(
                    BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected CUTOUT render layer for Magnum Torch block " + entry.getId()
            );
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(block));
        }
    }

    @Test
    void testTorchMasterSecretButtonsClassifyAsCutout() {
        assertEquals(3, TorchMasterBlocks.BLOCKS.getEntries().size(),
                "Expected 3 TorchMaster secret buttons");

        for (RegistryEntry<? extends Block> entry : TorchMasterBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof TorchMasterSecretButton,
                    () -> "Expected TorchMasterSecretButton for " + entry.getId());
            assertEquals(
                    BlockRenderLayerHelper.RenderLayer.CUTOUT,
                    BlockRenderLayerHelper.classify(block),
                    () -> "Expected CUTOUT render layer for TorchMaster block " + entry.getId()
            );
            assertTrue(BlockRenderLayerHelper.isCutoutBlock(block));
        }
    }

    @Test
    void testToughAsNailsSecretButtonsClassifyByVariantRenderLayer() {
        assertEquals(4, ToughAsNailsCompatBlocks.BLOCKS.getEntries().size(),
                "Expected 4 Tough As Nails secret buttons");

        for (RegistryEntry<? extends Block> entry : ToughAsNailsCompatBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof ToughAsNailsSecretButton,
                    () -> "Expected ToughAsNailsSecretButton for " + entry.getId());
            ToughAsNailsSecretButton tanButton = (ToughAsNailsSecretButton) block;
            if (tanButton.isTranslucent()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.TRANSLUCENT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected TRANSLUCENT render layer for " + entry.getId()
                );
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(block));
            } else if (tanButton.isCutout()) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for " + entry.getId()
                );
                assertTrue(BlockRenderLayerHelper.isCutoutBlock(block));
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for solid toughasnails block " + entry.getId()
                );
                assertFalse(BlockRenderLayerHelper.isCutoutBlock(block));
            }
        }
    }

    @Test
    void testAdAstraButtonsClassifyAsCutoutAndSecretsAsOpaque() {
        assertEquals(11, AdAstraBlocks.BLOCKS.getEntries().size(),
                "Expected 11 Ad Astra compat blocks");
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(AdAstraButton.class)
        );
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(AdAstraButton.class));

        for (RegistryEntry<? extends Block> entry : AdAstraBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (block instanceof AdAstraButton) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for Ad Astra animated button " + entry.getId()
                );
                assertTrue(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=true for Ad Astra animated button " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque Ad Astra secret block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque Ad Astra secret block " + entry.getId()
                );
            }
        }
    }

    @Test
    void testEternalStarlightButtonsAndTorchesClassifyAsCutoutAndSecretsAsOpaque() {
        assertEquals(11, EternalStarlightBlocks.BLOCKS.getEntries().size(),
                "Expected 11 Eternal Starlight compat blocks");
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(EternalStarlightButton.class)
        );
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(EternalStarlightButton.class));

        for (RegistryEntry<? extends Block> entry : EternalStarlightBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (block instanceof EternalStarlightButton
                    || block instanceof TorchButton
                    || block instanceof RedstoneTorchButton) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for Eternal Starlight block " + entry.getId()
                );
                assertTrue(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=true for Eternal Starlight block " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque Eternal Starlight secret block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque Eternal Starlight secret block " + entry.getId()
                );
            }
        }
    }

    @Test
    void testRegionsUnexploredBiomeButtonsClassifyAsCutoutAndWoodSecretsAsOpaque() {
        assertEquals(11, RegionsUnexploredBlocks.BLOCKS.getEntries().size(),
                "Expected 11 Regions Unexplored compat blocks");
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(RegionsUnexploredBiomeButton.class)
        );
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(RegionsUnexploredBiomeButton.class));

        for (RegistryEntry<? extends Block> entry : RegionsUnexploredBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (block instanceof RegionsUnexploredBiomeButton) {
                assertEquals(
                        BlockRenderLayerHelper.RenderLayer.CUTOUT,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected CUTOUT render layer for Regions Unexplored biome button " + entry.getId()
                );
                assertTrue(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=true for Regions Unexplored biome button " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque Regions Unexplored block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque Regions Unexplored block " + entry.getId()
                );
            }
        }
    }

    @Test
    void testBumblezoneAnimatedButtonsClassifyAsTranslucentAndCutoutAndSecretsAsOpaque() {
        assertEquals(6, BumblezoneBlocks.BLOCKS.getEntries().size(),
                "Expected 6 The Bumblezone compat blocks");
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(BumblezoneAnimatedButton.class)
        );
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(BumblezoneAnimatedButton.class));

        for (RegistryEntry<? extends Block> entry : BumblezoneBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (block instanceof BumblezoneAnimatedButton bumblezoneButton) {
                BlockRenderLayerHelper.RenderLayer expected = bumblezoneButton.isTranslucent()
                        ? BlockRenderLayerHelper.RenderLayer.TRANSLUCENT
                        : BlockRenderLayerHelper.RenderLayer.CUTOUT;
                assertEquals(
                        expected,
                        BlockRenderLayerHelper.classify(block),
                        "Expected " + expected + " render layer for " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        "Expected opaque (null) render layer for " + entry.getId()
                );
            }
        }
    }

    @Test
    void testBwgArcaneButtonsClassifyAsTranslucentAndCutoutAndOthersAsOpaque() {
        assertEquals(9, BwgBlocks.BLOCKS.getEntries().size(),
                "Expected 9 Oh The Biomes We've Gone compat blocks");
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(BwgArcaneButton.class)
        );
        assertTrue(BlockRenderLayerHelper.isCutoutBlockType(BwgArcaneButton.class));

        for (RegistryEntry<? extends Block> entry : BwgBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (block instanceof BwgArcaneButton arcaneButton) {
                BlockRenderLayerHelper.RenderLayer expected = arcaneButton.isTranslucent()
                        ? BlockRenderLayerHelper.RenderLayer.TRANSLUCENT
                        : BlockRenderLayerHelper.RenderLayer.CUTOUT;
                assertEquals(
                        expected,
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected " + expected + " render layer for BWG arcane button " + entry.getId()
                );
            } else {
                assertNull(
                        BlockRenderLayerHelper.classify(block),
                        () -> "Expected null render layer for opaque BWG block " + entry.getId()
                );
                assertFalse(
                        BlockRenderLayerHelper.isCutoutBlock(block),
                        () -> "Expected isCutoutBlock=false for opaque BWG block " + entry.getId()
                );
            }
        }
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

    private static Map<String, BlockRenderLayerHelper.RenderLayer> buildPureExternalModelRenderLayers() {
        Map<String, BlockRenderLayerHelper.RenderLayer> expected = new LinkedHashMap<>();
        // Core redstone torch buttons/levers referencing vanilla minecraft:block/redstone_torch*
        expected.put("redstone_torch_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("redstone_torch_lever", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("redstone_wall_torch_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("redstone_wall_torch_lever", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // My Nether's Delight pure-external-model blocks
        expected.put("blazier_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("golden_trophy_button", null);
        expected.put("hoglin_trophy_button", null);
        expected.put("skoglin_trophy_button", null);
        expected.put("zoglin_trophy_button", null);
        expected.put("nether_stove_secret_button", null);

        // Handcrafted pure-external-model block
        expected.put("oven_secret_button", null);

        // Tom's Storage pure-external-model terminal blocks
        expected.put("toms_crafting_terminal_button", null);
        expected.put("toms_storage_terminal_button", null);

        // Lootr pure-external-model trophy block
        expected.put("lootr_trophy_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Macaw's Lights and Lamps pure-external-model blocks
        expected.put("mcwlights_bell_lantern_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwlights_ceiling_light_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwlights_festive_lantern_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwlights_framed_torch_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwlights_golden_candle_holder_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwlights_lava_lamp_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwlights_white_lamp_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Galosphere pure-external-model blocks
        expected.put("galosphere_allurite_lamp_secret_button", null);
        expected.put("galosphere_burrow_anchor_secret_button", null);
        expected.put("galosphere_chandelier_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("galosphere_combustion_table_secret_button", null);
        expected.put("galosphere_lumiere_lamp_secret_button", null);
        expected.put("galosphere_pink_salt_lamp_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Cobblemon pure-external-model blocks
        expected.put("cobblemon_display_case_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cobblemon_fossil_analyzer_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cobblemon_gilded_chest_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cobblemon_healing_machine_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cobblemon_monitor_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Vinery pure-external-model blocks
        expected.put("vinery_dark_cherry_drawer_secret_button", null);
        expected.put("vinery_fermentation_barrel_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("vinery_grapevine_pot_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("vinery_oak_wine_rack_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("vinery_storage_pot_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("vinery_wine_box_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Cooking for Blockheads pure-external-model blocks
        expected.put("cfb_toaster_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cfb_white_oven_secret_button", null);
        expected.put("cfb_cow_jar_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cfb_spice_rack_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cfb_tool_rack_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("cfb_cutting_board_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Macaw's Furniture pure-external-model blocks
        expected.put("mcwfurnitures_oak_kitchen_sink_secret_button", BlockRenderLayerHelper.RenderLayer.TRANSLUCENT);
        expected.put("mcwfurnitures_oak_kitchen_cabinet_secret_button", null);
        expected.put("mcwfurnitures_oak_glass_kitchen_cabinet_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("mcwfurnitures_oak_drawer_counter_secret_button", null);
        expected.put("mcwfurnitures_oak_bookshelf_drawer_secret_button", null);
        expected.put("mcwfurnitures_oak_triple_drawer_secret_button", null);

        // Storage Drawers pure-external-model blocks
        expected.put("storagedrawers_controller_secret_button", null);
        expected.put("storagedrawers_controller_io_secret_button", null);
        expected.put("storagedrawers_compacting_drawer_secret_button", null);
        expected.put("storagedrawers_oak_full_drawers_1_secret_button", null);
        expected.put("storagedrawers_oak_full_drawers_2_secret_button", null);
        expected.put("storagedrawers_oak_full_drawers_4_secret_button", null);

        // Fish of Thieves pure-external-model cutout blocks
        expected.put("fishofthieves_oak_fish_plaque_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("fishofthieves_iron_frame_oak_fish_plaque_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("fishofthieves_golden_frame_oak_fish_plaque_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("fishofthieves_gilded_oak_fish_plaque_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("fishofthieves_ripe_pineapple_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("fishofthieves_fish_bone_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Paladin's Furniture Mod pure-external-model cutout blocks
        expected.put("pfm_iron_microwave_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("pfm_iron_toaster_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("pfm_light_switch_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("pfm_trashcan_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("pfm_shower_handle_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("pfm_iron_stove_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Tough As Nails pure-external-model blocks
        expected.put("tan_temperature_gauge_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("tan_thermoregulator_secret_button", null);
        expected.put("tan_water_purifier_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("tan_rain_collector_secret_button", BlockRenderLayerHelper.RenderLayer.TRANSLUCENT);

        // Magnum Torch pure-external-model cutout blocks
        expected.put("magnumtorch_diamond_magnum_torch_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("magnumtorch_emerald_magnum_torch_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("magnumtorch_amethyst_magnum_torch_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // TorchMaster pure-external-model cutout blocks
        expected.put("torchmaster_megatorch_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("torchmaster_dreadlamp_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("torchmaster_feral_flare_lantern_secret_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);

        // Eternal Starlight pure-external-model redstone torch blocks
        expected.put("doomed_redstone_torch_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        expected.put("doomed_redstone_wall_torch_button", BlockRenderLayerHelper.RenderLayer.CUTOUT);
        return expected;
    }

    @Test
    void testAllRegisteredBlocksMatchModelRenderType() throws IOException {
        Path assetsDir = resolveAssetsDirectory();
        Path blockstatesDir = assetsDir.resolve("blockstates");
        Path modelsDir = assetsDir.resolve("models");
        assertTrue(Files.isDirectory(blockstatesDir), "Expected blockstates directory");
        assertTrue(Files.isDirectory(modelsDir), "Expected models directory");

        List<IBRegistry<Block>> compatRegistries = TestBlockFactory.allCompatBlockRegistries();
        Map<String, BlockRenderLayerHelper.RenderLayer> expectedExternalModelLayers = buildPureExternalModelRenderLayers();
        Set<String> visitedExternalModelBlocks = new TreeSet<>();

        List<String> failures = new ArrayList<>();
        int checkedRenderLayerBlocks = 0;

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            checkedRenderLayerBlocks += verifyBlockMatchesModelRenderType(
                    entry,
                    entry.get(),
                    blockstatesDir,
                    modelsDir,
                    expectedExternalModelLayers,
                    visitedExternalModelBlocks,
                    failures
            );
        }
        for (IBRegistry<Block> registry : compatRegistries) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                checkedRenderLayerBlocks += verifyBlockMatchesModelRenderType(
                        entry,
                        TestBlockFactory.constructCompatTestBlock(entry),
                        blockstatesDir,
                        modelsDir,
                        expectedExternalModelLayers,
                        visitedExternalModelBlocks,
                        failures
                );
            }
        }

        assertEquals(
                new TreeSet<>(expectedExternalModelLayers.keySet()),
                visitedExternalModelBlocks,
                "Pure-external-model expected render layer table must match all pure-external-model blocks without stale entries"
        );
        assertTrue(
                checkedRenderLayerBlocks >= 90,
                "Expected at least 90 blocks declaring cutout/translucent models, found " + checkedRenderLayerBlocks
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
            Map<String, BlockRenderLayerHelper.RenderLayer> expectedExternalModelLayers,
            Set<String> visitedExternalModelBlocks,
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

        boolean hasLocalModel = referencedModels.stream()
                .anyMatch(ref -> ref.startsWith(InfinityButtons.MOD_ID + ":"));
        if (!hasLocalModel) {
            return verifyPureExternalModelRenderLayer(
                    entry.getId().toString(),
                    blockPath,
                    block,
                    referencedModels,
                    expectedExternalModelLayers,
                    visitedExternalModelBlocks,
                    failures
            );
        }

        Set<String> declaredRenderTypes = new LinkedHashSet<>();
        for (String modelRef : referencedModels) {
            collectLocalModelRenderTypes(modelRef, modelsDir, new HashSet<>(), declaredRenderTypes);
        }

        BlockRenderLayerHelper.RenderLayer expectedLayer = resolveExpectedRenderLayer(declaredRenderTypes);
        return verifyBlockRenderLayerConsistency(
                entry.getId().toString(),
                block,
                expectedLayer,
                declaredRenderTypes,
                referencedModels,
                failures
        );
    }

    private static int verifyPureExternalModelRenderLayer(
            String blockId,
            String blockPath,
            Block block,
            Set<String> referencedModels,
            Map<String, BlockRenderLayerHelper.RenderLayer> expectedExternalModelLayers,
            Set<String> visitedExternalModelBlocks,
            List<String> failures
    ) {
        if (!expectedExternalModelLayers.containsKey(blockPath)) {
            failures.add(blockId + " references only external models " + referencedModels
                    + " and is not registered in buildPureExternalModelRenderLayers()");
            return 0;
        }
        visitedExternalModelBlocks.add(blockPath);
        BlockRenderLayerHelper.RenderLayer expectedLayer = expectedExternalModelLayers.get(blockPath);
        return verifyBlockRenderLayerConsistency(
                blockId,
                block,
                expectedLayer,
                Set.of("<pure-external-model-declaration>"),
                referencedModels,
                failures
        );
    }

    @Test
    void testUnregisteredPureExternalModelBlockTriggersFailure() {
        List<String> failures = new ArrayList<>();
        Set<String> visited = new TreeSet<>();
        int counted = verifyPureExternalModelRenderLayer(
                "infinitybuttons:unregistered_external_test_block",
                "unregistered_external_test_block",
                TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON),
                Set.of("lootr:block/trophy"),
                Map.of(),
                visited,
                failures
        );
        assertEquals(0, counted);
        assertTrue(visited.isEmpty());
        assertEquals(1, failures.size(),
                "Expected failure when a pure-external-model block is omitted from the explicit declaration table");
    }

    @Test
    void testBidirectionalRenderLayerCheckDetectsMissingAndUnexpectedRenderTypes() {
        List<String> missingRenderTypeFailures = new ArrayList<>();
        verifyBlockRenderLayerConsistency(
                "infinitybuttons:doorbell",
                InfinityButtonsBlocks.DOORBELL.get(),
                null,
                Set.of(),
                Set.of("infinitybuttons:block/doorbell"),
                missingRenderTypeFailures
        );
        assertFalse(missingRenderTypeFailures.isEmpty(),
                "Expected failure when CUTOUT block model omits render_type");

        List<String> matchingCutoutFailures = new ArrayList<>();
        verifyBlockRenderLayerConsistency(
                "infinitybuttons:doorbell",
                InfinityButtonsBlocks.DOORBELL.get(),
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                Set.of("minecraft:cutout"),
                Set.of("infinitybuttons:block/doorbell"),
                matchingCutoutFailures
        );
        assertTrue(matchingCutoutFailures.isEmpty(),
                () -> "Expected matching CUTOUT model to pass, got: " + matchingCutoutFailures);

        List<String> unexpectedRenderTypeFailures = new ArrayList<>();
        verifyBlockRenderLayerConsistency(
                "infinitybuttons:oak_large_button",
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get(),
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                Set.of("minecraft:cutout"),
                Set.of("infinitybuttons:block/oak_large_button"),
                unexpectedRenderTypeFailures
        );
        assertFalse(unexpectedRenderTypeFailures.isEmpty(),
                "Expected failure when opaque block model unexpectedly declares cutout render_type");

        List<String> matchingOpaqueFailures = new ArrayList<>();
        verifyBlockRenderLayerConsistency(
                "infinitybuttons:oak_large_button",
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get(),
                null,
                Set.of(),
                Set.of("infinitybuttons:block/oak_large_button"),
                matchingOpaqueFailures
        );
        assertTrue(matchingOpaqueFailures.isEmpty(),
                () -> "Expected matching opaque block to pass, got: " + matchingOpaqueFailures);
    }

    @Test
    void testForEachRenderLayerBlockCoversAllCompatModBranches() {
        Map<String, IBRegistry<Block>> compatBranches = new LinkedHashMap<>();
        compatBranches.put(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, MyNethersDelightBlocks.BLOCKS);
        compatBranches.put(HandcraftedCompat.HANDCRAFTED_MOD_ID, HandcraftedBlocks.BLOCKS);
        compatBranches.put(CreateCompat.CREATE_MOD_ID, CreateBlocks.BLOCKS);
        compatBranches.put(BopCompat.BOP_MOD_ID, BopBlocks.BLOCKS);
        compatBranches.put(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, SupplementariesBlocks.BLOCKS);
        compatBranches.put(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID, FarmersDelightBlocks.BLOCKS);
        compatBranches.put(WaystonesCompat.WAYSTONES_MOD_ID, WaystonesBlocks.BLOCKS);
        compatBranches.put(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, AnotherFurnitureBlocks.BLOCKS);
        compatBranches.put(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, DeeperDarkerBlocks.BLOCKS);
        compatBranches.put(ExposureCompat.EXPOSURE_MOD_ID, ExposureBlocks.BLOCKS);
        compatBranches.put(AetherCompat.AETHER_MOD_ID, AetherBlocks.BLOCKS);
        compatBranches.put(TomsStorageCompat.TOMS_STORAGE_MOD_ID, TomsStorageBlocks.BLOCKS);
        compatBranches.put(LootrCompat.LOOTR_MOD_ID, LootrBlocks.BLOCKS);
        compatBranches.put(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, FriendsAndFoesBlocks.BLOCKS);
        compatBranches.put(McwLightsCompat.MCW_LIGHTS_MOD_ID, McwLightsBlocks.BLOCKS);
        compatBranches.put(GalosphereCompat.GALOSPHERE_MOD_ID, GalosphereBlocks.BLOCKS);
        compatBranches.put(CobblemonCompat.COBBLEMON_MOD_ID, CobblemonBlocks.BLOCKS);
        compatBranches.put(VineryCompat.VINERY_MOD_ID, VineryBlocks.BLOCKS);
        compatBranches.put(AdAstraCompat.AD_ASTRA_MOD_ID, AdAstraBlocks.BLOCKS);
        compatBranches.put(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, EternalStarlightBlocks.BLOCKS);
        compatBranches.put(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID, RegionsUnexploredBlocks.BLOCKS);
        compatBranches.put(BwgCompat.BWG_MOD_ID, BwgBlocks.BLOCKS);
        compatBranches.put(BumblezoneCompat.BUMBLEZONE_MOD_ID, BumblezoneBlocks.BLOCKS);
        compatBranches.put(
                CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID,
                CookingForBlockheadsBlocks.BLOCKS
        );
        compatBranches.put(
                McwFurnituresCompat.MCW_FURNITURES_MOD_ID,
                McwFurnituresBlocks.BLOCKS
        );
        compatBranches.put(
                StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID,
                StorageDrawersBlocks.BLOCKS
        );
        compatBranches.put(
                FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
                FishOfThievesBlocks.BLOCKS
        );
        compatBranches.put(
                PfmCompat.PFM_MOD_ID,
                PfmCompatBlocks.BLOCKS
        );
        compatBranches.put(
                ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID,
                ToughAsNailsCompatBlocks.BLOCKS
        );
        compatBranches.put(
                MagnumTorchCompat.MAGNUM_TORCH_MOD_ID,
                MagnumTorchBlocks.BLOCKS
        );
        compatBranches.put(
                TorchMasterCompat.TORCHMASTER_MOD_ID,
                TorchMasterBlocks.BLOCKS
        );
        //? if neoforge {
        compatBranches.put(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID, TwilightForestBlocks.BLOCKS);
        //?}

        //? if neoforge {
        assertEquals(32, compatBranches.size(), "Expected all 32 compat branches on NeoForge");
        //?} else {
        /*assertEquals(31, compatBranches.size(), "Expected all 31 compat branches on Fabric");
        *///?}

        Set<String> coreEntryPaths = new HashSet<>();
        Map<String, Block> resolvedBlocks = new LinkedHashMap<>();
        Map<Block, String> blockToPath = new LinkedHashMap<>();
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            String path = entry.getId().getPath();
            coreEntryPaths.add(path);
            Block block = entry.get();
            resolvedBlocks.put(path, block);
            blockToPath.put(block, path);
        }
        for (IBRegistry<Block> registry : compatBranches.values()) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                String path = entry.getId().getPath();
                Block block = TestBlockFactory.constructCompatTestBlock(entry);
                resolvedBlocks.put(path, block);
                blockToPath.put(block, path);
            }
        }

        // Verify the Predicate<String> 2-arg overload registers only core blocks when no compat mods are loaded.
        Map<Block, BlockRenderLayerHelper.RenderLayer> coreOnly = new LinkedHashMap<>();
        BlockRenderLayerHelper.forEachRenderLayerBlock(modId -> false, coreOnly::put);
        assertFalse(coreOnly.isEmpty(), "Expected core render-layer blocks to be registered");

        // Verify unloaded state visits only core entries and no compat entries.
        Set<String> unloadedVisited = new HashSet<>();
        Map<Block, BlockRenderLayerHelper.RenderLayer> unloadedCollected = new LinkedHashMap<>();
        BlockRenderLayerHelper.forEachRenderLayerBlock(
                modId -> false,
                entry -> {
                    String path = entry.getId().getPath();
                    unloadedVisited.add(path);
                    return resolvedBlocks.get(path);
                },
                unloadedCollected::put
        );
        assertEquals(coreEntryPaths, unloadedVisited, "Expected only core entries to be visited when all compat mods are unloaded");
        assertEquals(coreOnly.size(), unloadedCollected.size(), "Expected only core render-layer blocks when unloaded");

        // Simulate each compat mod loaded individually and verify exact branch registration.
        for (Map.Entry<String, IBRegistry<Block>> branch : compatBranches.entrySet()) {
            String targetModId = branch.getKey();
            IBRegistry<Block> targetRegistry = branch.getValue();

            Set<String> expectedCompatPaths = new TreeSet<>();
            Map<String, BlockRenderLayerHelper.RenderLayer> expectedCompatLayers = new LinkedHashMap<>();
            for (RegistryEntry<? extends Block> entry : targetRegistry.getEntries()) {
                String path = entry.getId().getPath();
                expectedCompatPaths.add(path);
                Block block = resolvedBlocks.get(path);
                BlockRenderLayerHelper.RenderLayer layer = BlockRenderLayerHelper.classify(block);
                if (layer != null) {
                    expectedCompatLayers.put(path, layer);
                }
            }

            Set<String> visitedPaths = new HashSet<>();
            Map<Block, BlockRenderLayerHelper.RenderLayer> collected = new LinkedHashMap<>();
            BlockRenderLayerHelper.forEachRenderLayerBlock(
                    targetModId::equals,
                    entry -> {
                        String path = entry.getId().getPath();
                        visitedPaths.add(path);
                        return resolvedBlocks.get(path);
                    },
                    collected::put
            );

            Set<String> expectedVisited = new HashSet<>(coreEntryPaths);
            expectedVisited.addAll(expectedCompatPaths);
            assertEquals(
                    expectedVisited,
                    visitedPaths,
                    () -> "Expected exact core + " + targetModId + " entries visited"
            );

            Map<String, BlockRenderLayerHelper.RenderLayer> actualCompatLayers = new LinkedHashMap<>();
            for (Map.Entry<Block, BlockRenderLayerHelper.RenderLayer> registered : collected.entrySet()) {
                String path = blockToPath.get(registered.getKey());
                if (expectedCompatPaths.contains(path)) {
                    actualCompatLayers.put(path, registered.getValue());
                }
            }
            assertEquals(
                    expectedCompatLayers,
                    actualCompatLayers,
                    () -> "Render-layer registration mismatch for compat mod '" + targetModId + "'"
            );
            assertEquals(
                    coreOnly.size() + expectedCompatLayers.size(),
                    collected.size(),
                    () -> "Unexpected total render-layer block count when compat mod '" + targetModId + "' is loaded"
            );
        }
    }

    private static BlockRenderLayerHelper.RenderLayer resolveExpectedRenderLayer(Set<String> declaredRenderTypes) {
        if (declaredRenderTypes.contains("minecraft:translucent")) {
            return BlockRenderLayerHelper.RenderLayer.TRANSLUCENT;
        }
        if (declaredRenderTypes.contains("minecraft:cutout")
                || declaredRenderTypes.contains("minecraft:cutout_mipped")) {
            return BlockRenderLayerHelper.RenderLayer.CUTOUT;
        }
        return null;
    }

    private static int verifyBlockRenderLayerConsistency(
            String blockId,
            Block block,
            BlockRenderLayerHelper.RenderLayer expectedLayer,
            Set<String> declaredRenderTypes,
            Set<String> referencedModels,
            List<String> failures
    ) {
        BlockRenderLayerHelper.RenderLayer actualLayer = BlockRenderLayerHelper.classify(block);
        if (actualLayer != expectedLayer) {
            failures.add(blockId + " declares " + declaredRenderTypes
                    + " in models " + referencedModels
                    + " but BlockRenderLayerHelper.classify returned " + actualLayer
                    + " (expected " + expectedLayer + ")");
        }
        return (expectedLayer != null || actualLayer != null) ? 1 : 0;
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
