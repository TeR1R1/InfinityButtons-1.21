package net.larsmans.infinitybuttons;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlockEntities;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraItems;
import net.larsmans.infinitybuttons.compat.aether.AetherBlockEntities;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialAnimation;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherItems;
import net.larsmans.infinitybuttons.compat.aether.AetherSoundHelper;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureAnimationCurves;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlockEntities;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureItems;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonItems;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonSecretButton;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsItems;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsSecretButton;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresItems;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresSecretButton;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersItems;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersSecretButton;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesItems;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesSecretButton;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatItems;
import net.larsmans.infinitybuttons.compat.pfm.PfmSecretButton;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatItems;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsSecretButton;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchCompat;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchItems;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchSecretButton;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterBlocks;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterCompat;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterItems;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterSecretButton;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.vinery.VineryItems;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerAnimation;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntities;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerItems;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerSoundHelper;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntities;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightItems;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlockEntities;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredItems;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlockEntities;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgItems;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlockEntities;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlockEntities;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalAnimation;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.exposure.ExposureSoundHelper;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightItems;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlockEntities;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedOvenSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherStoveSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.MechanismAnimationCurves;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlockEntities;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesItems;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageItems;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageSecretButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrCompat;
import net.larsmans.infinitybuttons.compat.lootr.LootrItems;
import net.larsmans.infinitybuttons.compat.lootr.LootrSecretButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrTrophyButton;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsItems;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereItems;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestItems;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlockEntities;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesItems;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicAnimation;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.CompiledClass;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ModCompatIsolationTest {

    @Test
    void testCompatRegistryCounts() {
        assertEquals(30, CreateBlocks.BLOCKS.getEntries().size(), "Expected 30 Create compat blocks");
        assertEquals(30, CreateItems.ITEMS.getEntries().size(), "Expected 30 Create compat items");
        assertEquals(12, MyNethersDelightBlocks.BLOCKS.getEntries().size(), "Expected 12 My Nether's Delight compat blocks");
        assertEquals(10, MyNethersDelightItems.ITEMS.getEntries().size(), "Expected 10 My Nether's Delight compat items");
        assertEquals(38, BopBlocks.BLOCKS.getEntries().size(), "Expected 38 Biomes O' Plenty compat blocks");
        assertEquals(38, BopItems.ITEMS.getEntries().size(), "Expected 38 Biomes O' Plenty compat items");
        assertEquals(10, SupplementariesBlocks.BLOCKS.getEntries().size(), "Expected 10 Supplementaries compat blocks");
        assertEquals(10, SupplementariesItems.ITEMS.getEntries().size(), "Expected 10 Supplementaries compat items");
        assertEquals(12, FarmersDelightBlocks.BLOCKS.getEntries().size(), "Expected 12 Farmer's Delight compat blocks");
        assertEquals(12, FarmersDelightItems.ITEMS.getEntries().size(), "Expected 12 Farmer's Delight compat items");
        assertEquals(14, HandcraftedBlocks.BLOCKS.getEntries().size(), "Expected 14 Handcrafted compat blocks");
        assertEquals(14, HandcraftedItems.ITEMS.getEntries().size(), "Expected 14 Handcrafted compat items");
        assertEquals(7, WaystonesBlocks.BLOCKS.getEntries().size(), "Expected 7 Waystones compat blocks");
        assertEquals(7, WaystonesItems.ITEMS.getEntries().size(), "Expected 7 Waystones compat items");
        assertEquals(1, WaystonesBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Waystones runic button BlockEntityType");
        assertEquals("infinitybuttons:waystones_runic_button",
                WaystonesBlockEntities.RUNIC_BUTTON.getId().toString(),
                "Expected waystones_runic_button BlockEntityType ID");
        assertEquals(1, AnotherFurnitureBlocks.BLOCKS.getEntries().size(), "Expected 1 Another Furniture compat block");
        assertEquals(1, AnotherFurnitureItems.ITEMS.getEntries().size(), "Expected 1 Another Furniture compat item");
        assertEquals(1, AnotherFurnitureBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Another Furniture mechanism button BlockEntityType");
        assertEquals("infinitybuttons:another_furniture_mechanism_button",
                AnotherFurnitureBlockEntities.MECHANISM_BUTTON.getId().toString(),
                "Expected another_furniture_mechanism_button BlockEntityType ID");
        assertEquals(4, DeeperDarkerBlocks.BLOCKS.getEntries().size(), "Expected 4 Deeper and Darker compat blocks");
        assertEquals(4, DeeperDarkerItems.ITEMS.getEntries().size(), "Expected 4 Deeper and Darker compat items");
        assertEquals(1, DeeperDarkerBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Deeper and Darker button BlockEntityType");
        assertEquals("infinitybuttons:deeperdarker_button",
                DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.getId().toString(),
                "Expected deeperdarker_button BlockEntityType ID");
        assertEquals(1, ExposureBlocks.BLOCKS.getEntries().size(), "Expected 1 Exposure compat block");
        assertEquals(1, ExposureItems.ITEMS.getEntries().size(), "Expected 1 Exposure compat item");
        assertEquals(1, ExposureBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Exposure optical button BlockEntityType");
        assertEquals("infinitybuttons:exposure_optical_button",
                ExposureBlockEntities.OPTICAL_BUTTON.getId().toString(),
                "Expected exposure_optical_button BlockEntityType ID");
        assertEquals(8, AetherBlocks.BLOCKS.getEntries().size(), "Expected 8 Aether compat blocks");
        assertEquals(7, AetherItems.ITEMS.getEntries().size(), "Expected 7 Aether compat items");
        assertEquals(1, AetherBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Aether celestial button BlockEntityType");
        assertEquals("infinitybuttons:aether_celestial_button",
                AetherBlockEntities.CELESTIAL_BUTTON.getId().toString(),
                "Expected aether_celestial_button BlockEntityType ID");
        assertEquals(5, TomsStorageBlocks.BLOCKS.getEntries().size(), "Expected 5 Tom's Simple Storage compat blocks");
        assertEquals(5, TomsStorageItems.ITEMS.getEntries().size(), "Expected 5 Tom's Simple Storage compat items");
        assertEquals(
                Set.of(
                        "toms_filing_cabinet_secret_button",
                        "toms_inventory_connector_secret_button",
                        "toms_trim_secret_button",
                        "toms_storage_terminal_button",
                        "toms_crafting_terminal_button"
                ),
                blockPaths(TomsStorageBlocks.BLOCKS.getEntries()),
                "Expected exact Tom's Simple Storage compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : TomsStorageBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof TomsStorageSecretButton,
                    "Expected TomsStorageSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Tom's Simple Storage compat blocks must stay zero-BlockEntity: " + entry.getId());
        }
        assertEquals(3, LootrBlocks.BLOCKS.getEntries().size(), "Expected 3 Lootr compat blocks");
        assertEquals(3, LootrItems.ITEMS.getEntries().size(), "Expected 3 Lootr compat items");
        assertEquals(
                Set.of(
                        "lootr_trophy_button",
                        "lootr_barrel_secret_button",
                        "lootr_opened_barrel_secret_button"
                ),
                blockPaths(LootrBlocks.BLOCKS.getEntries()),
                "Expected exact Lootr compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : LootrBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (LootrTrophyButton.BLOCK_ID.equals(entry.getId().getPath())) {
                assertTrue(block instanceof LootrTrophyButton,
                        "Expected LootrTrophyButton for " + entry.getId());
                assertTrue(block instanceof DecorativePropButton,
                        "Expected DecorativePropButton hierarchy for " + entry.getId());
                assertFalse(block instanceof AbstractSecretButton,
                        "LootrTrophyButton must not extend AbstractSecretButton: " + entry.getId());
            } else {
                assertTrue(block instanceof LootrSecretButton,
                        "Expected LootrSecretButton for " + entry.getId());
                assertTrue(block instanceof AbstractSecretButton,
                        "Expected AbstractSecretButton hierarchy for " + entry.getId());
            }
            assertFalse(block instanceof EntityBlock,
                    "Lootr compat blocks must stay zero-BlockEntity: " + entry.getId());
        }
        assertEquals(14, FriendsAndFoesBlocks.BLOCKS.getEntries().size(), "Expected 14 Friends&Foes compat blocks");
        assertEquals(14, FriendsAndFoesItems.ITEMS.getEntries().size(), "Expected 14 Friends&Foes compat items");
        assertEquals(1, FriendsAndFoesBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Friends&Foes copper rod button BlockEntityType");
        assertEquals("infinitybuttons:friendsandfoes_copper_rod_button",
                FriendsAndFoesBlockEntities.COPPER_ROD_BUTTON.getId().toString(),
                "Expected friendsandfoes_copper_rod_button BlockEntityType ID");
        assertEquals(7, McwLightsBlocks.BLOCKS.getEntries().size(), "Expected 7 Macaw's Lights and Lamps compat blocks");
        assertEquals(7, McwLightsItems.ITEMS.getEntries().size(), "Expected 7 Macaw's Lights and Lamps compat items");
        assertEquals(
                Set.of(
                        "mcwlights_white_lamp_secret_button",
                        "mcwlights_ceiling_light_secret_button",
                        "mcwlights_lava_lamp_button",
                        "mcwlights_bell_lantern_button",
                        "mcwlights_festive_lantern_button",
                        "mcwlights_framed_torch_button",
                        "mcwlights_golden_candle_holder_button"
                ),
                blockPaths(McwLightsBlocks.BLOCKS.getEntries()),
                "Expected exact Macaw's Lights and Lamps compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : McwLightsBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof McwLightsSecretButton,
                    "Expected McwLightsSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Macaw's Lights and Lamps compat blocks must stay zero-BlockEntity: " + entry.getId());
        }
        assertEquals(6, GalosphereBlocks.BLOCKS.getEntries().size(), "Expected 6 Galosphere compat blocks");
        assertEquals(6, GalosphereItems.ITEMS.getEntries().size(), "Expected 6 Galosphere compat items");
        assertEquals(
                Set.of(
                        "galosphere_burrow_anchor_secret_button",
                        "galosphere_combustion_table_secret_button",
                        "galosphere_chandelier_button",
                        "galosphere_pink_salt_lamp_button",
                        "galosphere_lumiere_lamp_secret_button",
                        "galosphere_allurite_lamp_secret_button"
                ),
                blockPaths(GalosphereBlocks.BLOCKS.getEntries()),
                "Expected exact Galosphere compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : GalosphereBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof GalosphereSecretButton,
                    "Expected GalosphereSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Galosphere compat blocks must stay zero-BlockEntity: " + entry.getId());
        }
        assertEquals(5, CobblemonBlocks.BLOCKS.getEntries().size(), "Expected 5 Cobblemon compat blocks");
        assertEquals(5, CobblemonItems.ITEMS.getEntries().size(), "Expected 5 Cobblemon compat items");
        assertEquals(
                Set.of(
                        "cobblemon_healing_machine_secret_button",
                        "cobblemon_fossil_analyzer_secret_button",
                        "cobblemon_monitor_secret_button",
                        "cobblemon_display_case_secret_button",
                        "cobblemon_gilded_chest_secret_button"
                ),
                blockPaths(CobblemonBlocks.BLOCKS.getEntries()),
                "Expected exact Cobblemon compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : CobblemonBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof CobblemonSecretButton,
                    "Expected CobblemonSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Cobblemon compat blocks must stay zero-BlockEntity: " + entry.getId());
        }
        assertEquals(6, VineryBlocks.BLOCKS.getEntries().size(), "Expected 6 Vinery compat blocks");
        assertEquals(6, VineryItems.ITEMS.getEntries().size(), "Expected 6 Vinery compat items");
        assertEquals(6, CookingForBlockheadsBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Cooking for Blockheads compat blocks");
        assertEquals(6, CookingForBlockheadsItems.ITEMS.getEntries().size(),
                "Expected 6 Cooking for Blockheads compat items");
        for (RegistryEntry<? extends Block> entry : CookingForBlockheadsBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof CookingForBlockheadsSecretButton,
                    "Expected CookingForBlockheadsSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity CookingForBlockheadsSecretButton for " + entry.getId());
        }
        assertEquals(6, McwFurnituresBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Macaw's Furniture compat blocks");
        assertEquals(6, McwFurnituresItems.ITEMS.getEntries().size(),
                "Expected 6 Macaw's Furniture compat items");
        for (RegistryEntry<? extends Block> entry : McwFurnituresBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof McwFurnituresSecretButton,
                    "Expected McwFurnituresSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity McwFurnituresSecretButton for " + entry.getId());
        }
        assertEquals(6, StorageDrawersBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Storage Drawers compat blocks");
        assertEquals(6, StorageDrawersItems.ITEMS.getEntries().size(),
                "Expected 6 Storage Drawers compat items");
        for (RegistryEntry<? extends Block> entry : StorageDrawersBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof StorageDrawersSecretButton,
                    "Expected StorageDrawersSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity StorageDrawersSecretButton for " + entry.getId());
        }
        assertEquals(6, FishOfThievesBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Fish of Thieves compat blocks");
        assertEquals(6, FishOfThievesItems.ITEMS.getEntries().size(),
                "Expected 6 Fish of Thieves compat items");
        for (RegistryEntry<? extends Block> entry : FishOfThievesBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof FishOfThievesSecretButton,
                    "Expected FishOfThievesSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity FishOfThievesSecretButton for " + entry.getId());
        }
        assertEquals(6, PfmCompatBlocks.BLOCKS.getEntries().size(),
                "Expected 6 Paladin's Furniture Mod compat blocks");
        assertEquals(6, PfmCompatItems.ITEMS.getEntries().size(),
                "Expected 6 Paladin's Furniture Mod compat items");
        for (RegistryEntry<? extends Block> entry : PfmCompatBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof PfmSecretButton,
                    "Expected PfmSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity PfmSecretButton for " + entry.getId());
        }
        assertEquals(4, ToughAsNailsCompatBlocks.BLOCKS.getEntries().size(),
                "Expected 4 Tough As Nails compat blocks");
        assertEquals(4, ToughAsNailsCompatItems.ITEMS.getEntries().size(),
                "Expected 4 Tough As Nails compat items");
        for (RegistryEntry<? extends Block> entry : ToughAsNailsCompatBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof ToughAsNailsSecretButton,
                    "Expected ToughAsNailsSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity ToughAsNailsSecretButton for " + entry.getId());
        }
        assertEquals(3, MagnumTorchBlocks.BLOCKS.getEntries().size(),
                "Expected 3 Magnum Torch compat blocks");
        assertEquals(3, MagnumTorchItems.ITEMS.getEntries().size(),
                "Expected 3 Magnum Torch compat items");
        for (RegistryEntry<? extends Block> entry : MagnumTorchBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof MagnumTorchSecretButton,
                    "Expected MagnumTorchSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity MagnumTorchSecretButton for " + entry.getId());
        }
        assertEquals(3, TorchMasterBlocks.BLOCKS.getEntries().size(),
                "Expected 3 TorchMaster compat blocks");
        assertEquals(3, TorchMasterItems.ITEMS.getEntries().size(),
                "Expected 3 TorchMaster compat items");
        for (RegistryEntry<? extends Block> entry : TorchMasterBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof TorchMasterSecretButton,
                    "Expected TorchMasterSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Expected zero-BlockEntity TorchMasterSecretButton for " + entry.getId());
        }
        assertEquals(
                Set.of(
                        "vinery_wine_box_secret_button",
                        "vinery_dark_cherry_drawer_secret_button",
                        "vinery_oak_wine_rack_secret_button",
                        "vinery_fermentation_barrel_secret_button",
                        "vinery_grapevine_pot_secret_button",
                        "vinery_storage_pot_secret_button"
                ),
                blockPaths(VineryBlocks.BLOCKS.getEntries()),
                "Expected exact Vinery compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : VineryBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof VinerySecretButton,
                    "Expected VinerySecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton,
                    "Expected AbstractSecretButton hierarchy for " + entry.getId());
            assertFalse(block instanceof EntityBlock,
                    "Vinery compat blocks must stay zero-BlockEntity: " + entry.getId());
        }
        assertEquals(11, AdAstraBlocks.BLOCKS.getEntries().size(), "Expected 11 Ad Astra compat blocks");
        assertEquals(11, AdAstraItems.ITEMS.getEntries().size(), "Expected 11 Ad Astra compat items");
        assertEquals(1, AdAstraBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Ad Astra button BlockEntityType");
        assertEquals("infinitybuttons:ad_astra_button",
                AdAstraBlockEntities.AD_ASTRA_BUTTON.getId().toString(),
                "Expected ad_astra_button BlockEntityType ID");
        assertEquals(
                Set.of(
                        "desh_airlock_console_button",
                        "ostrum_airlock_console_button",
                        "calorite_airlock_console_button",
                        "iron_airlock_console_button",
                        "glowing_desh_pillar_button",
                        "glowing_ostrum_pillar_button",
                        "glowing_calorite_pillar_button",
                        "chiseled_moon_stone_brick_secret_button",
                        "chiseled_mars_stone_brick_secret_button",
                        "chiseled_venus_stone_brick_secret_button",
                        "chiseled_glacio_stone_brick_secret_button"
                ),
                blockPaths(AdAstraBlocks.BLOCKS.getEntries()),
                "Expected exact Ad Astra compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : AdAstraBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (entry.getId().getPath().endsWith("_secret_button")) {
                assertTrue(block instanceof AbstractSecretButton,
                        "Expected AbstractSecretButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "Ad Astra chiseled secret buttons must stay zero-BlockEntity: " + entry.getId());
            } else {
                assertTrue(block instanceof AdAstraButton,
                        "Expected AdAstraButton for " + entry.getId());
                assertTrue(block instanceof EntityBlock,
                        "Ad Astra animated buttons must implement EntityBlock: " + entry.getId());
            }
        }
        assertEquals(11, EternalStarlightBlocks.BLOCKS.getEntries().size(),
                "Expected 11 Eternal Starlight compat blocks");
        assertEquals(9, EternalStarlightItems.ITEMS.getEntries().size(),
                "Expected 9 Eternal Starlight compat items");
        assertEquals(1, EternalStarlightBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Eternal Starlight button BlockEntityType");
        assertEquals("infinitybuttons:eternal_starlight_button",
                EternalStarlightBlockEntities.ETERNAL_STARLIGHT_BUTTON.getId().toString(),
                "Expected eternal_starlight_button BlockEntityType ID");
        assertEquals(
                Set.of(
                        "blue_starlight_crystal_button",
                        "red_starlight_crystal_button",
                        "eclipse_core_button",
                        "blazing_starcore_button",
                        "doomed_torch_button",
                        "doomed_wall_torch_button",
                        "doomed_redstone_torch_button",
                        "doomed_redstone_wall_torch_button",
                        "chiseled_grimstone_secret_button",
                        "chiseled_voidstone_secret_button",
                        "chiseled_golem_steel_secret_button"
                ),
                blockPaths(EternalStarlightBlocks.BLOCKS.getEntries()),
                "Expected exact Eternal Starlight compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : EternalStarlightBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            String path = entry.getId().getPath();
            if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof AbstractSecretButton,
                        "Expected AbstractSecretButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "Eternal Starlight chiseled secret buttons must stay zero-BlockEntity: " + entry.getId());
            } else if (path.contains("torch")) {
                assertTrue(block instanceof TorchButton || block instanceof RedstoneTorchButton,
                        "Expected torch button for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "Eternal Starlight torch buttons must stay zero-BlockEntity: " + entry.getId());
            } else {
                assertTrue(block instanceof EternalStarlightButton,
                        "Expected EternalStarlightButton for " + entry.getId());
                assertTrue(block instanceof EntityBlock,
                        "Eternal Starlight animated buttons must implement EntityBlock: " + entry.getId());
            }
        }
        assertEquals(11, RegionsUnexploredBlocks.BLOCKS.getEntries().size(),
                "Expected 11 Regions Unexplored compat blocks");
        assertEquals(11, RegionsUnexploredItems.ITEMS.getEntries().size(),
                "Expected 11 Regions Unexplored compat items");
        assertEquals(1, RegionsUnexploredBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Regions Unexplored biome button BlockEntityType");
        assertEquals("infinitybuttons:regions_unexplored_biome_button",
                RegionsUnexploredBlockEntities.REGIONS_UNEXPLORED_BIOME_BUTTON.getId().toString(),
                "Expected regions_unexplored_biome_button BlockEntityType ID");
        assertEquals(
                Set.of(
                        "ash_vent_button",
                        "brimwood_magma_button",
                        "glowing_blue_bioshroom_button",
                        "glowing_green_bioshroom_button",
                        "glowing_pink_bioshroom_button",
                        "glowing_yellow_bioshroom_button",
                        "alpha_plank_secret_button",
                        "baobab_large_button",
                        "baobab_plank_secret_button",
                        "ru_redwood_large_button",
                        "ru_redwood_plank_secret_button"
                ),
                blockPaths(RegionsUnexploredBlocks.BLOCKS.getEntries()),
                "Expected exact Regions Unexplored compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : RegionsUnexploredBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            String path = entry.getId().getPath();
            if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof AbstractSecretButton,
                        "Expected AbstractSecretButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "Regions Unexplored plank secret buttons must stay zero-BlockEntity: " + entry.getId());
            } else if (path.endsWith("_large_button")) {
                assertTrue(block instanceof WoodenButton,
                        "Expected WoodenButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "Regions Unexplored wood large buttons must stay zero-BlockEntity: " + entry.getId());
            } else {
                assertTrue(block instanceof RegionsUnexploredBiomeButton,
                        "Expected RegionsUnexploredBiomeButton for " + entry.getId());
                assertTrue(block instanceof EntityBlock,
                        "Regions Unexplored animated biome buttons must implement EntityBlock: " + entry.getId());
            }
        }
        assertEquals(9, BwgBlocks.BLOCKS.getEntries().size(),
                "Expected 9 Oh The Biomes We've Gone compat blocks");
        assertEquals(9, BwgItems.ITEMS.getEntries().size(),
                "Expected 9 Oh The Biomes We've Gone compat items");
        assertEquals(1, BwgBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 BWG arcane button BlockEntityType");
        assertEquals("infinitybuttons:bwg_arcane_button",
                BwgBlockEntities.BWG_ARCANE_BUTTON.getId().toString(),
                "Expected bwg_arcane_button BlockEntityType ID");
        assertEquals(
                Set.of(
                        "blue_enchanted_imbued_button",
                        "green_enchanted_imbued_button",
                        "frosted_amber_button",
                        "blue_enchanted_bookshelf_secret_button",
                        "chiseled_dacite_brick_secret_button",
                        "chiseled_red_rock_brick_secret_button",
                        "chiseled_frosted_amber_brick_secret_button",
                        "bwg_black_sand_button",
                        "bwg_black_sand_large_button"
                ),
                blockPaths(BwgBlocks.BLOCKS.getEntries()),
                "Expected exact Oh The Biomes We've Gone compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : BwgBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            String path = entry.getId().getPath();
            if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof AbstractSecretButton,
                        "Expected AbstractSecretButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "BWG secret buttons must stay zero-BlockEntity: " + entry.getId());
            } else if (path.startsWith("bwg_black_sand_")) {
                assertTrue(block instanceof FallingButton,
                        "Expected FallingButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "BWG black sand falling buttons must stay zero-BlockEntity: " + entry.getId());
            } else {
                assertTrue(block instanceof BwgArcaneButton,
                        "Expected BwgArcaneButton for " + entry.getId());
                assertTrue(block instanceof EntityBlock,
                        "BWG animated arcane buttons must implement EntityBlock: " + entry.getId());
            }
        }
        assertEquals(6, BumblezoneBlocks.BLOCKS.getEntries().size(),
                "Expected 6 The Bumblezone compat blocks");
        assertEquals(6, BumblezoneItems.ITEMS.getEntries().size(),
                "Expected 6 The Bumblezone compat items");
        assertEquals(1, BumblezoneBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 The Bumblezone animated button BlockEntityType");
        assertEquals("infinitybuttons:bumblezone_animated_button",
                BumblezoneBlockEntities.BUMBLEZONE_BUTTON.getId().toString(),
                "Expected bumblezone_animated_button BlockEntityType ID");
        assertEquals(
                Set.of(
                        "glistering_honey_crystal_button",
                        "royal_jelly_button",
                        "luminescent_wax_button",
                        "ancient_wax_bricks_secret_button",
                        "ancient_wax_compound_eyes_secret_button",
                        "ancient_wax_diamond_secret_button"
                ),
                blockPaths(BumblezoneBlocks.BLOCKS.getEntries()),
                "Expected exact The Bumblezone compat block IDs"
        );
        for (RegistryEntry<? extends Block> entry : BumblezoneBlocks.BLOCKS.getEntries()) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            String path = entry.getId().getPath();
            if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof AbstractSecretButton,
                        "Expected AbstractSecretButton for " + entry.getId());
                assertFalse(block instanceof EntityBlock,
                        "Bumblezone secret buttons must stay zero-BlockEntity: " + entry.getId());
            } else {
                assertTrue(block instanceof BumblezoneAnimatedButton,
                        "Expected BumblezoneAnimatedButton for " + entry.getId());
                assertTrue(block instanceof EntityBlock,
                        "Bumblezone animated buttons must implement EntityBlock: " + entry.getId());
            }
        }
        //? if neoforge {
        assertEquals(14, TwilightForestBlocks.BLOCKS.getEntries().size(), "Expected 14 Twilight Forest compat blocks");
        assertEquals(14, TwilightForestItems.ITEMS.getEntries().size(), "Expected 14 Twilight Forest compat items");
        Set<String> tfPaths = blockPaths(TwilightForestBlocks.BLOCKS.getEntries());
        assertTrue(tfPaths.contains("twilight_mangrove_plank_secret_button"),
                "Expected Twilight Forest mangrove secret button to use twilight_mangrove_* prefix");
        assertFalse(tfPaths.contains("mangrove_plank_secret_button"),
                "Twilight Forest compat must not collide with vanilla mangrove_plank_secret_button");
        //?}
    }

    @Test
    void testTrophyButtonHierarchyAndHoglinCompatibility() throws NoSuchMethodException {
        assertTrue(Modifier.isAbstract(TrophyButton.class.getModifiers()), "TrophyButton must be abstract");
        assertEquals(TrophyButton.class, HoglinTrophyButton.class.getSuperclass(),
                "HoglinTrophyButton must directly extend TrophyButton");
        assertEquals(TrophyButton.class, HandcraftedTrophyButton.class.getSuperclass(),
                "HandcraftedTrophyButton must directly extend TrophyButton");
        assertEquals("infinitybuttons:hoglin_trophy_button",
                MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON.getId().toString(),
                "HoglinTrophyButton block ID must remain unchanged for world-save compatibility");
        assertEquals("infinitybuttons:bear_trophy_button",
                HandcraftedBlocks.BEAR_TROPHY_BUTTON.getId().toString(),
                "Handcrafted trophy button ID must be registered");

        assertEquals(TrophyButton.class, HoglinTrophyButton.class.getMethod("getPressTicks").getDeclaringClass(),
                "HoglinTrophyButton must inherit getPressTicks() from TrophyButton");
        assertEquals(TrophyButton.class, HandcraftedTrophyButton.class.getMethod("getPressTicks").getDeclaringClass(),
                "HandcraftedTrophyButton must inherit getPressTicks() from TrophyButton");
        assertEquals("facing", TrophyButton.FACING.getName(), "TrophyButton must preserve FACING property");
        assertEquals("pressed", TrophyButton.PRESSED.getName(), "TrophyButton must preserve PRESSED property");
        assertEquals(TrophyButton.class, NetherTrophyButton.class.getSuperclass(),
                "NetherTrophyButton must directly extend TrophyButton");
        assertEquals(DecorativePropButton.class, NetherPropButton.class.getSuperclass(),
                "NetherPropButton must directly extend DecorativePropButton");
        assertEquals(DecorativePropButton.class, HandcraftedPropButton.class.getSuperclass(),
                "HandcraftedPropButton must directly extend DecorativePropButton");
        assertEquals(DecorativePropButton.class, LootrTrophyButton.class.getSuperclass(),
                "LootrTrophyButton must directly extend DecorativePropButton");
        assertEquals(AbstractSecretButton.class, NetherStoveSecretButton.class.getSuperclass(),
                "NetherStoveSecretButton must directly extend AbstractSecretButton");
        assertEquals(AbstractSecretButton.class, HandcraftedOvenSecretButton.class.getSuperclass(),
                "HandcraftedOvenSecretButton must directly extend AbstractSecretButton");
    }

    @Test
    void testSupplementariesMechanismButtonHierarchyAndSoundFallback() {
        assertTrue(Modifier.isAbstract(SupplementariesMechanismButton.class.getModifiers()),
                "SupplementariesMechanismButton must be abstract");
        assertTrue(EntityBlock.class.isAssignableFrom(SupplementariesMechanismButton.class),
                "SupplementariesMechanismButton must implement EntityBlock for smooth BER animations");
        assertEquals(1, SupplementariesBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Supplementaries mechanism BlockEntityType entry");
        assertEquals("infinitybuttons:supplementaries_mechanism_button",
                SupplementariesBlockEntities.MECHANISM_BUTTON.getId().toString());
        assertEquals(SupplementariesMechanismButton.class, FaucetButton.class.getSuperclass(),
                "FaucetButton must directly extend SupplementariesMechanismButton");
        assertEquals(SupplementariesMechanismButton.class, CrankButton.class.getSuperclass(),
                "CrankButton must directly extend SupplementariesMechanismButton");
        assertEquals(SupplementariesMechanismButton.class, HourglassButton.class.getSuperclass(),
                "HourglassButton must directly extend SupplementariesMechanismButton");

        assertEquals("infinitybuttons:faucet_button", SupplementariesBlocks.FAUCET_BUTTON.getId().toString());
        assertEquals("infinitybuttons:crank_button", SupplementariesBlocks.CRANK_BUTTON.getId().toString());
        assertEquals("infinitybuttons:hourglass_button", SupplementariesBlocks.HOURGLASS_BUTTON.getId().toString());

        assertEquals(
                SoundEvents.LEVER_CLICK,
                SupplementariesMechanismButton.resolveSupplementariesSound(
                        FaucetButton.SOUND_FAUCET_TURN,
                        SoundEvents.LEVER_CLICK
                ),
                "Faucet sound lookup must gracefully fall back when Supplementaries is absent"
        );
        assertEquals(
                SoundEvents.SAND_FALL,
                SupplementariesMechanismButton.resolveSupplementariesSound(
                        HourglassButton.SOUND_TURN,
                        SoundEvents.SAND_FALL
                ),
                "Hourglass sound lookup must gracefully fall back when Supplementaries is absent"
        );
    }

    @Test
    void testSupplementariesMechanismNonlinearEasingCurves() {
        assertEquals(0.0f, MechanismAnimationCurves.clamp01(-0.5f), 1.0e-5f);
        assertEquals(1.0f, MechanismAnimationCurves.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, MechanismAnimationCurves.easeOutCubic(0.0f), 1.0e-5f);
        assertEquals(1.0f, MechanismAnimationCurves.easeOutCubic(1.0f), 1.0e-5f);
        assertEquals(0.0f, MechanismAnimationCurves.easeInOutSine(0.0f), 1.0e-5f);
        assertEquals(0.5f, MechanismAnimationCurves.easeInOutSine(0.5f), 1.0e-5f);
        assertEquals(1.0f, MechanismAnimationCurves.easeInOutSine(1.0f), 1.0e-5f);

        // easeOutBack must start at 0, overshoot > 1 mid-curve, and settle cleanly at 1
        assertEquals(0.0f, MechanismAnimationCurves.easeOutBack(0.0f, 2.0f), 1.0e-5f);
        assertTrue(MechanismAnimationCurves.easeOutBack(0.6f, 2.0f) > 1.0f,
                "Expected easeOutBack to overshoot past 1.0 for tactile spring feel");
        assertEquals(1.0f, MechanismAnimationCurves.easeOutBack(1.0f, 2.0f), 1.0e-5f);

        // Faucet: overshoots past -135 deg mid-turn and settles to 0 deg on release
        assertEquals(0.0f, MechanismAnimationCurves.evaluateFaucetValveAngle(true, 0.0f, 0.0f), 1.0e-4f);
        assertTrue(MechanismAnimationCurves.evaluateFaucetValveAngle(true, 5.5f, 0.0f) < -135.0f,
                "Expected faucet valve angle to overshoot past -135° during spring open");
        assertEquals(0.0f, MechanismAnimationCurves.evaluateFaucetValveAngle(false, 0.0f, 12.0f), 1.0e-4f);
        assertEquals(0.45f, MechanismAnimationCurves.evaluateFaucetValveLiftPx(true, 9.0f, 0.0f), 1.0e-4f);
        assertEquals(0.0f, MechanismAnimationCurves.evaluateFaucetValveLiftPx(false, 0.0f, 12.0f), 1.0e-4f);

        // Crank: overshoots past +90 deg mid-turn and snaps back to 0 deg on release
        assertEquals(0.0f, MechanismAnimationCurves.evaluateCrankAngle(true, 0.0f, 0.0f), 1.0e-4f);
        assertTrue(MechanismAnimationCurves.evaluateCrankAngle(true, 6.0f, 0.0f) > 90.0f,
                "Expected crank handle angle to overshoot past 90° during spring turn");
        assertEquals(0.0f, MechanismAnimationCurves.evaluateCrankAngle(false, 0.0f, 14.0f), 1.0e-4f);
        assertEquals(0.35f, MechanismAnimationCurves.evaluateCrankPlungePx(true, 10.0f, 0.0f), 1.0e-4f);

        // Hourglass: hops upward during flip, drains monotonically from 0 -> 1, and decays tilt to 0 on release
        assertTrue(MechanismAnimationCurves.evaluateHourglassVerticalOffsetPx(true, 5.0f, 0.0f) > 0.5f,
                "Expected hourglass to hop upward mid-flip");
        assertEquals(0.0f, MechanismAnimationCurves.evaluateHourglassSandDrain(true, 5.0f, 40), 1.0e-5f);
        float midDrain = MechanismAnimationCurves.evaluateHourglassSandDrain(true, 25.0f, 40);
        assertTrue(midDrain > 0.4f && midDrain < 0.6f, "Expected mid-timer sand drain near 0.5, got " + midDrain);
        assertEquals(1.0f, MechanismAnimationCurves.evaluateHourglassSandDrain(true, 40.0f, 40), 1.0e-5f);
        assertEquals(1.0f, MechanismAnimationCurves.evaluateHourglassSandDrain(false, 0.0f, 40), 1.0e-5f);
        assertEquals(0.0f, MechanismAnimationCurves.evaluateHourglassReleaseTilt(false, 14.0f), 1.0e-5f);
    }

    @Test
    void testAnotherFurnitureMechanismButtonsAndAnimationCurves() {
        assertTrue(Modifier.isAbstract(AnotherFurnitureMechanismButton.class.getModifiers()),
                "AnotherFurnitureMechanismButton must be abstract");
        assertTrue(EntityBlock.class.isAssignableFrom(AnotherFurnitureMechanismButton.class),
                "AnotherFurnitureMechanismButton must implement EntityBlock for smooth BER animations");
        assertEquals(AnotherFurnitureMechanismButton.class, ServiceBellButton.class.getSuperclass(),
                "ServiceBellButton must directly extend AnotherFurnitureMechanismButton");

        assertEquals(Set.of(
                "service_bell_button"
        ), blockPaths(AnotherFurnitureBlocks.BLOCKS.getEntries()),
                "Expected service_bell_button in Another Furniture compat");

        // Sound resolution must gracefully fall back when Another Furniture is absent
        assertEquals(
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                AnotherFurnitureMechanismButton.resolveAnotherFurnitureSound(
                        ServiceBellButton.SOUND_SERVICE_BELL_USE,
                        SoundEvents.EXPERIENCE_ORB_PICKUP
                ),
                "Service bell sound lookup must fall back when Another Furniture is absent"
        );
        assertEquals(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                AnotherFurnitureMechanismButton.resolveAnotherFurnitureSound(
                        "not a valid id!",
                        SoundEvents.STONE_BUTTON_CLICK_ON
                ),
                "Invalid sound path must gracefully fall back"
        );

        // Nonlinear easing helpers
        assertEquals(0.0f, AnotherFurnitureAnimationCurves.clamp01(-0.5f), 1.0e-5f);
        assertEquals(1.0f, AnotherFurnitureAnimationCurves.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, AnotherFurnitureAnimationCurves.easeOutCubic(0.0f), 1.0e-5f);
        assertEquals(1.0f, AnotherFurnitureAnimationCurves.easeOutCubic(1.0f), 1.0e-5f);
        assertEquals(0.0f, AnotherFurnitureAnimationCurves.easeInOutSine(0.0f), 1.0e-5f);
        assertEquals(0.5f, AnotherFurnitureAnimationCurves.easeInOutSine(0.5f), 1.0e-5f);
        assertEquals(1.0f, AnotherFurnitureAnimationCurves.easeInOutSine(1.0f), 1.0e-5f);
        assertEquals(0.0f, AnotherFurnitureAnimationCurves.easeOutBack(0.0f, 1.8f), 1.0e-5f);
        assertTrue(AnotherFurnitureAnimationCurves.easeOutBack(0.6f, 1.8f) > 1.0f,
                "Expected easeOutBack to overshoot past 1.0");
        assertEquals(1.0f, AnotherFurnitureAnimationCurves.easeOutBack(1.0f, 1.8f), 1.0e-5f);

        // Service bell: plunger overshoots > 1.15px mid-press and returns to 0 on release
        assertEquals(0.0f, AnotherFurnitureAnimationCurves.evaluateServiceBellPlungePx(true, 0.0f, 0.0f), 1.0e-4f);
        assertTrue(AnotherFurnitureAnimationCurves.evaluateServiceBellPlungePx(true, 3.6f, 0.0f) > 1.15f,
                "Expected service bell plunger to overshoot slightly mid-press");
        assertEquals(0.0f, AnotherFurnitureAnimationCurves.evaluateServiceBellPlungePx(false, 0.0f, 10.0f), 1.0e-4f);
        assertTrue(Math.abs(AnotherFurnitureAnimationCurves.evaluateServiceBellRingWobbleDeg(true, 0.75f))
                > Math.abs(AnotherFurnitureAnimationCurves.evaluateServiceBellRingWobbleDeg(true, 25.0f)),
                "Expected service bell wobble to decay over time");
    }

    @Test
    void testBopFantasyButtonsBlockEntityAndNonlinearAnimation() {
        assertTrue(EntityBlock.class.isAssignableFrom(BopFantasyButton.class),
                "BopFantasyButton must implement EntityBlock for smooth BER animations");
        assertEquals(1, BopBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Biomes O' Plenty fantasy button BlockEntityType");
        assertEquals("infinitybuttons:bop_fantasy_button",
                BopBlockEntities.FANTASY_BUTTON.getId().toString(),
                "Expected bop_fantasy_button BlockEntityType ID");

        assertEquals(0.0f, BopFantasyAnimation.clamp01(-0.5f), 1.0e-5f);
        assertEquals(1.0f, BopFantasyAnimation.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, BopFantasyAnimation.easeOutBack(0.0f), 1.0e-5f);
        assertTrue(BopFantasyAnimation.easeOutBack(0.65f) > 1.0f,
                "Expected easeOutBack to overshoot past 1.0");
        assertEquals(1.0f, BopFantasyAnimation.easeOutBack(1.0f), 1.0e-5f);
        assertEquals(0.0f, BopFantasyAnimation.easeOutElastic(0.0f, 1.2f, 0.4f), 1.0e-5f);
        assertEquals(1.0f, BopFantasyAnimation.easeOutElastic(1.0f, 1.2f, 0.4f), 1.0e-5f);
        assertTrue(BopFantasyAnimation.dampedSpringImpulse(2.0f, 1.2f, 0.3f) > 0.0f,
                "Expected dampedSpringImpulse to oscillate cleanly");
        assertTrue(Math.abs(BopFantasyAnimation.dampedSpringImpulse(40.0f, 1.2f, 0.3f)) < 1.0e-4f,
                "Expected dampedSpringImpulse to decay to near zero");

        for (float t = 0.0f; t <= 60.0f; t += 5.0f) {
            float breath = BopFantasyAnimation.breathingWave(t, 52.0f);
            float beat = BopFantasyAnimation.heartbeatWave(t, 36.0f);
            assertTrue(breath >= 0.0f && breath <= 1.0f, "breathingWave out of [0,1]: " + breath);
            assertTrue(beat >= 0.0f && beat <= 1.0f, "heartbeatWave out of [0,1]: " + beat);
        }

        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            BopFantasyAnimation.FantasyButtonPose restPose =
                    BopFantasyAnimation.solvePose(variant, 0.0f, 40.0f, 10.0f, false, 0.0f);
            BopFantasyAnimation.FantasyButtonPose pressedPose =
                    BopFantasyAnimation.solvePose(variant, 1.0f, 40.0f, 10.0f, true, 0.0f);
            assertTrue(restPose.buttonHeightPx() > pressedPose.buttonHeightPx(),
                    "Expected pressed height < rest height for " + variant);
            assertTrue(pressedPose.glowAlpha() > restPose.glowAlpha(),
                    "Expected pressed glowAlpha > rest glowAlpha for " + variant);
            assertTrue(restPose.scaleXZ() > 0.5f && restPose.scaleY() > 0.5f,
                    "Expected positive rest scale for " + variant);
        }
    }

    @Test
    void testWaystonesRunicButtonsBlockEntityAndNonlinearAnimation() {
        assertTrue(EntityBlock.class.isAssignableFrom(WaystonesRunicButton.class),
                "WaystonesRunicButton must implement EntityBlock for smooth BER animations");
        assertEquals(1, WaystonesBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Waystones runic button BlockEntityType");
        assertEquals("infinitybuttons:waystones_runic_button",
                WaystonesBlockEntities.RUNIC_BUTTON.getId().toString(),
                "Expected waystones_runic_button BlockEntityType ID");

        assertEquals(0.0f, WaystonesRunicAnimation.clamp01(-0.5f), 1.0e-5f);
        assertEquals(1.0f, WaystonesRunicAnimation.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, WaystonesRunicAnimation.easeOutBack(0.0f), 1.0e-5f);
        assertTrue(WaystonesRunicAnimation.easeOutBack(0.65f) > 1.0f,
                "Expected easeOutBack to overshoot past 1.0");
        assertEquals(1.0f, WaystonesRunicAnimation.easeOutBack(1.0f), 1.0e-5f);
        assertEquals(0.0f, WaystonesRunicAnimation.easeInOutCubic(0.0f), 1.0e-5f);
        assertEquals(0.5f, WaystonesRunicAnimation.easeInOutCubic(0.5f), 1.0e-5f);
        assertEquals(1.0f, WaystonesRunicAnimation.easeInOutCubic(1.0f), 1.0e-5f);
        assertTrue(WaystonesRunicAnimation.dampedSpringImpulse(1.2f, 1.5f, 0.35f) > 0.0f,
                "Expected dampedSpringImpulse to oscillate cleanly");
        assertTrue(Math.abs(WaystonesRunicAnimation.dampedSpringImpulse(40.0f, 1.5f, 0.35f)) < 1.0e-4f,
                "Expected dampedSpringImpulse to decay to near zero");

        for (float t = 0.0f; t <= 60.0f; t += 5.0f) {
            float breath = WaystonesRunicAnimation.breathingWave(t, 56.0f);
            assertTrue(breath >= 0.0f && breath <= 1.0f, "breathingWave out of [0,1]: " + breath);
        }

        assertTrue(WaystonesRunicButton.Variant.WARP_PLATE_LOCK.toggleable(),
                "Warp plate lock switch must be toggleable");
        assertTrue(WaystonesRunicButton.Variant.SHARESTONE.projectile(),
                "Sharestone resonance button must be projectile-activatable");
        assertTrue(WaystonesRunicButton.Variant.PORTSTONE.projectile(),
                "Portstone resonance button must be projectile-activatable");
        assertEquals(40, WaystonesRunicButton.Variant.SHARESTONE.pressTicks());
        assertEquals(40, WaystonesRunicButton.Variant.PORTSTONE.pressTicks());
        assertEquals(30, WaystonesRunicButton.Variant.WAYSTONE.pressTicks());

        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            assertTrue(variant.pressedLight() > variant.restingLight(),
                    "Expected pressedLight > restingLight for " + variant);
            WaystonesRunicAnimation.RunicButtonPose restPose =
                    WaystonesRunicAnimation.solvePose(variant, 0.0f, 40.0f, 10.0f, false, 0.0f);
            WaystonesRunicAnimation.RunicButtonPose pressedPose =
                    WaystonesRunicAnimation.solvePose(variant, 1.0f, 40.0f, 10.0f, true, 0.0f);
            assertTrue(restPose.buttonHeightPx() > pressedPose.buttonHeightPx(),
                    "Expected pressed height < rest height for " + variant);
            assertTrue(pressedPose.glowAlpha() > restPose.glowAlpha(),
                    "Expected pressed glowAlpha > rest glowAlpha for " + variant);
            assertTrue(restPose.scaleXZ() > 0.5f && restPose.scaleY() > 0.5f,
                    "Expected positive rest scale for " + variant);
        }

        WaystonesRunicAnimation.RunicButtonPose lockRest = WaystonesRunicAnimation.solvePose(
                WaystonesRunicButton.Variant.WARP_PLATE_LOCK, 0.0f, 40.0f, 0.0f, false, 0.0f
        );
        WaystonesRunicAnimation.RunicButtonPose lockEngaged = WaystonesRunicAnimation.solvePose(
                WaystonesRunicButton.Variant.WARP_PLATE_LOCK, 1.0f, 40.0f, 0.0f, true, 0.0f
        );
        assertEquals(0.0f, lockRest.accentSpinDeg(), 0.01f,
                "Expected warp plate lock to rest at 0 degrees");
        assertEquals(90.0f, lockEngaged.accentSpinDeg(), 0.01f,
                "Expected warp plate lock to rotate 90 degrees when engaged");
        assertTrue(lockEngaged.accentLiftPx() > lockRest.accentLiftPx(),
                "Expected warp plate lock to lift slightly when engaged");
    }

    @Test
    void testDeeperDarkerButtonsBlockEntitySoundFallbackAndAnimation() {
        assertTrue(EntityBlock.class.isAssignableFrom(DeeperDarkerButton.class),
                "DeeperDarkerButton must implement EntityBlock for smooth BER animations");
        assertEquals(1, DeeperDarkerBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Deeper and Darker button BlockEntityType");
        assertEquals("infinitybuttons:deeperdarker_button",
                DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.getId().toString(),
                "Expected deeperdarker_button BlockEntityType ID");
        assertEquals(Set.of(
                "sculk_jaw_button",
                "sculk_transmitter_button",
                "porous_sculk_gleam_button",
                "ancient_vase_button"
        ), blockPaths(DeeperDarkerBlocks.BLOCKS.getEntries()),
                "Expected exact 4 curated Deeper and Darker interactive mechanism blocks");

        assertTrue(DeeperDarkerButton.Variant.SCULK_TRANSMITTER.projectile(),
                "Sculk transmitter button must be projectile-activatable");
        assertEquals(25, DeeperDarkerButton.Variant.SCULK_JAW.pressTicks());
        assertEquals(30, DeeperDarkerButton.Variant.SCULK_TRANSMITTER.pressTicks());
        assertEquals(40, DeeperDarkerButton.Variant.POROUS_SCULK_GLEAM.pressTicks());
        assertEquals(20, DeeperDarkerButton.Variant.ANCIENT_VASE.pressTicks());

        // Animation math boundary checks and NaN safety
        assertEquals(0.0f, DeeperDarkerAnimation.clamp01(-0.5f), 1.0e-5f);
        assertEquals(0.0f, DeeperDarkerAnimation.clamp01(Float.NaN), 1.0e-5f);
        assertEquals(1.0f, DeeperDarkerAnimation.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, DeeperDarkerAnimation.easeOutBack(0.0f), 1.0e-5f);
        assertTrue(DeeperDarkerAnimation.easeOutBack(0.65f) > 1.0f,
                "Expected easeOutBack to overshoot past 1.0");
        assertEquals(1.0f, DeeperDarkerAnimation.easeOutBack(1.0f), 1.0e-5f);
        assertEquals(0.0f, DeeperDarkerAnimation.easeOutCubic(0.0f), 1.0e-5f);
        assertEquals(1.0f, DeeperDarkerAnimation.easeOutCubic(1.0f), 1.0e-5f);
        assertEquals(0.0f, DeeperDarkerAnimation.easeInOutCubic(0.0f), 1.0e-5f);
        assertEquals(0.5f, DeeperDarkerAnimation.easeInOutCubic(0.5f), 1.0e-5f);
        assertEquals(1.0f, DeeperDarkerAnimation.easeInOutCubic(1.0f), 1.0e-5f);
        assertTrue(DeeperDarkerAnimation.dampedSpringImpulse(1.0f, 1.85f, 0.32f) > 0.0f,
                "Expected dampedSpringImpulse to oscillate cleanly");
        assertTrue(Math.abs(DeeperDarkerAnimation.dampedSpringImpulse(40.0f, 1.85f, 0.32f)) < 1.0e-4f,
                "Expected dampedSpringImpulse to decay to near zero");

        for (float t = 0.0f; t <= 60.0f; t += 5.0f) {
            float breath = DeeperDarkerAnimation.breathingWave(t, 56.0f);
            float pulse = DeeperDarkerAnimation.sonicPulseWave(t, 6.0f);
            assertTrue(breath >= 0.0f && breath <= 1.0f, "breathingWave out of [0,1]: " + breath);
            assertTrue(pulse >= 0.0f && pulse <= 1.0f, "sonicPulseWave out of [0,1]: " + pulse);
            int frame = DeeperDarkerAnimation.gleamFrameIndex(breath, t / 60.0f);
            assertTrue(frame >= 0 && frame <= 6, "gleamFrameIndex out of [0,6]: " + frame);
        }

        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            assertTrue(variant.pressedLight() > variant.restingLight(),
                    "Expected pressedLight > restingLight for " + variant);
            DeeperDarkerAnimation.DeeperDarkerPose restPose =
                    DeeperDarkerAnimation.solvePose(variant, 0.0f, 40.0f, 10.0f, false, 0.0f);
            DeeperDarkerAnimation.DeeperDarkerPose midPose =
                    DeeperDarkerAnimation.solvePose(variant, 0.5f, 4.0f, 10.0f, true, 0.5f);
            DeeperDarkerAnimation.DeeperDarkerPose pressedPose =
                    DeeperDarkerAnimation.solvePose(variant, 1.0f, 40.0f, 10.0f, true, 0.0f);
            for (DeeperDarkerAnimation.DeeperDarkerPose pose : List.of(
                    restPose, midPose, pressedPose, DeeperDarkerAnimation.DeeperDarkerPose.restFor(variant))) {
                assertTrue(Float.isFinite(pose.buttonHeightPx()) && pose.buttonHeightPx() > 0.0f);
                assertTrue(Float.isFinite(pose.scaleXZ()) && pose.scaleXZ() > 0.5f);
                assertTrue(Float.isFinite(pose.scaleY()) && pose.scaleY() > 0.5f);
                assertTrue(Float.isFinite(pose.tiltXDeg()) && Float.isFinite(pose.tiltZDeg()));
                assertTrue(Float.isFinite(pose.glowAlpha()) && pose.glowAlpha() >= 0.0f && pose.glowAlpha() <= 1.0f);
                assertTrue(Float.isFinite(pose.glowScale()) && pose.glowScale() > 0.0f);
                assertTrue(Float.isFinite(pose.accentLiftPx()) && Float.isFinite(pose.accentSpinDeg()));
                assertTrue(pose.gleamFrame() >= 0 && pose.gleamFrame() <= 6);
            }
            assertTrue(restPose.buttonHeightPx() > pressedPose.buttonHeightPx(),
                    "Expected pressed height < rest height for " + variant);
            assertTrue(pressedPose.glowAlpha() > restPose.glowAlpha(),
                    "Expected pressed glowAlpha > rest glowAlpha for " + variant);
        }

        // Runtime sound lookup must gracefully fall back to vanilla sounds when deeperdarker is absent
        assertEquals(
                SoundEvents.EVOKER_FANGS_ATTACK,
                CompatSoundHelper.resolve(DeeperDarkerSoundHelper.SOUND_SNAPPER_BITE, SoundEvents.EVOKER_FANGS_ATTACK),
                "Snapper bite sound lookup must fall back when deeperdarker is absent"
        );
        assertEquals(
                SoundEvents.SCULK_CLICKING,
                CompatSoundHelper.resolve(DeeperDarkerSoundHelper.SOUND_TRANSMITTER_LINK, SoundEvents.SCULK_CLICKING),
                "Transmitter link sound lookup must fall back when deeperdarker is absent"
        );
        assertEquals(
                SoundEvents.WARDEN_SONIC_BOOM,
                CompatSoundHelper.resolve(DeeperDarkerSoundHelper.SOUND_SONIC_BOOM, SoundEvents.WARDEN_SONIC_BOOM),
                "Sonic boom sound lookup must fall back when deeperdarker is absent"
        );
        assertEquals(
                SoundEvents.DECORATED_POT_HIT,
                CompatSoundHelper.resolve(DeeperDarkerSoundHelper.SOUND_VASE_HIT, SoundEvents.DECORATED_POT_HIT),
                "Vase hit sound lookup must fall back when deeperdarker is absent"
        );
        assertEquals(
                SoundEvents.SCULK_CLICKING,
                CompatSoundHelper.resolvePath(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "not a valid id!", SoundEvents.SCULK_CLICKING),
                "Invalid sound path must gracefully fall back"
        );
        assertEquals(
                SoundEvents.SCULK_CLICKING,
                CompatSoundHelper.resolvePath(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "", SoundEvents.SCULK_CLICKING),
                "Blank sound path must gracefully fall back"
        );

        RandomSource random = RandomSource.create(2026L);
        for (int i = 0; i < 32; i++) {
            float pitch = CompatSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "randomPitch out of bounds [0.5, 2.0]: " + pitch);
        }
    }

    @Test
    void testExposureOpticalButtonsAndAnimationCurves() {
        Set<String> exposureBlocks = blockPaths(ExposureBlocks.BLOCKS.getEntries());
        assertEquals(Set.of(
                "lightroom_print_button"
        ), exposureBlocks, "Expected lightroom_print_button in Exposure compat");

        assertTrue(EntityBlock.class.isAssignableFrom(ExposureOpticalButton.class),
                "ExposureOpticalButton must implement EntityBlock for smooth BER animations");
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(ExposureOpticalButton.class),
                "ExposureOpticalButton must classify as CUTOUT");

        // Placement face constraints
        assertTrue(ExposureOpticalButton.Variant.LIGHTROOM_PRINT.supportsFace(AttachFace.FLOOR));
        assertFalse(ExposureOpticalButton.Variant.LIGHTROOM_PRINT.supportsFace(AttachFace.WALL));
        assertFalse(ExposureOpticalButton.Variant.LIGHTROOM_PRINT.supportsFace(AttachFace.CEILING));

        // Darkroom light checks
        assertTrue(ExposureOpticalButton.Variant.LIGHTROOM_PRINT.pressedLight()
                > ExposureOpticalButton.Variant.LIGHTROOM_PRINT.restingLight());

        // Animation easing & pose checks
        assertEquals(0.0f, ExposureOpticalAnimation.clamp01(-0.5f), 1.0e-5f);
        assertEquals(1.0f, ExposureOpticalAnimation.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, ExposureOpticalAnimation.easeOutCubic(0.0f), 1.0e-5f);
        assertEquals(1.0f, ExposureOpticalAnimation.easeOutCubic(1.0f), 1.0e-5f);

        for (ExposureOpticalButton.Variant variant : ExposureOpticalButton.Variant.values()) {
            ExposureOpticalAnimation.OpticalPose rest =
                    ExposureOpticalAnimation.solvePose(variant, 0.0f, 40.0f, false, 0.0f);
            ExposureOpticalAnimation.OpticalPose active =
                    ExposureOpticalAnimation.solvePose(variant, 1.0f, 3.0f, true, 0.0f);
            assertFalse(rest.equals(active), "Expected active pose to differ from rest pose for " + variant);
        }

        // Runtime sound lookup must gracefully fall back to vanilla sounds when exposure is absent
        assertEquals(
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(ExposureSoundHelper.SOUND_LIGHTROOM_PRINT, SoundEvents.WOODEN_BUTTON_CLICK_ON)
        );
        assertEquals(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolvePath(ExposureCompat.EXPOSURE_MOD_ID, "not a valid id!", SoundEvents.STONE_BUTTON_CLICK_ON)
        );
    }

    @Test
    void testAetherCelestialButtonsBlockEntitySoundFallbackAndAnimation() {
        assertTrue(EntityBlock.class.isAssignableFrom(AetherCelestialButton.class),
                "AetherCelestialButton must implement EntityBlock for smooth BER animations");
        assertEquals(1, AetherBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Aether celestial button BlockEntityType");
        assertEquals("infinitybuttons:aether_celestial_button",
                AetherBlockEntities.CELESTIAL_BUTTON.getId().toString(),
                "Expected aether_celestial_button BlockEntityType ID");
        assertEquals(Set.of(
                "blue_aercloud_button",
                "aether_altar_button",
                "chest_mimic_button",
                "carved_stone_secret_button",
                "angelic_stone_secret_button",
                "hellfire_stone_secret_button",
                "ambrosium_torch_button",
                "ambrosium_wall_torch_button"
        ), blockPaths(AetherBlocks.BLOCKS.getEntries()),
                "Expected exact 8 curated Aether compat blocks");
        assertEquals(Set.of(
                "blue_aercloud_button",
                "aether_altar_button",
                "chest_mimic_button",
                "carved_stone_secret_button",
                "angelic_stone_secret_button",
                "hellfire_stone_secret_button",
                "ambrosium_torch_button"
        ), itemPaths(AetherItems.ITEMS.getEntries()),
                "Expected exact 7 curated Aether compat items");

        assertFalse(AetherCelestialButton.Variant.BLUE_AERCLOUD.projectile());
        assertFalse(AetherCelestialButton.Variant.BLUE_AERCLOUD.isToggle());
        assertTrue(AetherCelestialButton.Variant.BLUE_AERCLOUD.translucent());
        assertFalse(AetherCelestialButton.Variant.AETHER_ALTAR.projectile());
        assertFalse(AetherCelestialButton.Variant.AETHER_ALTAR.isToggle());
        assertTrue(AetherCelestialButton.Variant.AETHER_ALTAR.pressedLight()
                > AetherCelestialButton.Variant.AETHER_ALTAR.restingLight());
        assertTrue(AetherCelestialButton.Variant.CHEST_MIMIC.projectile(),
                "Chest Mimic button must be projectile-activatable");
        assertTrue(AetherCelestialButton.Variant.CHEST_MIMIC.isToggle(),
                "Chest Mimic button must be toggleable");
        assertEquals(25, AetherCelestialButton.Variant.BLUE_AERCLOUD.pressTicks());
        assertEquals(30, AetherCelestialButton.Variant.AETHER_ALTAR.pressTicks());
        assertEquals(40, AetherCelestialButton.Variant.CHEST_MIMIC.pressTicks());

        // Animation math boundary checks and NaN safety
        assertEquals(0.0f, AetherCelestialAnimation.clamp01(-0.5f), 1.0e-5f);
        assertEquals(0.0f, AetherCelestialAnimation.clamp01(Float.NaN), 1.0e-5f);
        assertEquals(1.0f, AetherCelestialAnimation.clamp01(1.5f), 1.0e-5f);
        assertEquals(0.0f, AetherCelestialAnimation.easeOutElastic(0.0f, 1.24f, 0.36f), 1.0e-5f);
        assertEquals(1.0f, AetherCelestialAnimation.easeOutElastic(1.0f, 1.24f, 0.36f), 1.0e-5f);
        assertTrue(AetherCelestialAnimation.easeOutElastic(0.15f, 1.24f, 0.36f) > 1.0f,
                "Expected easeOutElastic to overshoot past 1.0 for bouncy Aercloud rebound");

        for (float t = 0.0f; t <= 60.0f; t += 5.0f) {
            float breath = AetherCelestialAnimation.breathingWave(t, 56.0f);
            assertTrue(breath >= 0.0f && breath <= 1.0f, "breathingWave out of [0,1]: " + breath);
        }

        // Chest Mimic lid angle bounds and overshoot
        assertEquals(0.0f, AetherCelestialAnimation.mimicLidAngleDeg(0.0f, 40.0f, false), 1.0e-5f);
        assertTrue(AetherCelestialAnimation.mimicLidAngleDeg(0.65f, 2.0f, true) > 68.0f,
                "Expected mimic lid angle to overshoot 68 degrees mid-snap");
        assertEquals(68.0f,
                AetherCelestialAnimation.mimicLidAngleDeg(1.0f, 40.0f, true), 1.0e-2f);

        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            AetherCelestialAnimation.AetherCelestialPose restPose =
                    AetherCelestialAnimation.solvePose(variant, 0.0f, 40.0f, 10.0f, false, 0.0f);
            AetherCelestialAnimation.AetherCelestialPose pressedPose =
                    AetherCelestialAnimation.solvePose(variant, 1.0f, 40.0f, 10.0f, true, 0.0f);
            if (variant == AetherCelestialButton.Variant.CHEST_MIMIC) {
                assertTrue(pressedPose.lidAngleDeg() > restPose.lidAngleDeg(),
                        "Expected chest mimic lid to open when pressed");
            } else {
                assertTrue(restPose.buttonHeightPx() > pressedPose.buttonHeightPx(),
                        "Expected pressed height < rest height for " + variant);
            }
            assertTrue(pressedPose.glowAlpha() >= restPose.glowAlpha(),
                    "Expected pressed glowAlpha >= rest glowAlpha for " + variant);
            assertTrue(restPose.scaleXZ() > 0.5f && restPose.scaleY() > 0.5f,
                    "Expected positive rest scale for " + variant);
            AetherCelestialAnimation.AetherCelestialPose staticRest =
                    AetherCelestialAnimation.AetherCelestialPose.staticFor(variant, false);
            AetherCelestialAnimation.AetherCelestialPose staticPressed =
                    AetherCelestialAnimation.AetherCelestialPose.staticFor(variant, true);
            assertFalse(staticRest.equals(staticPressed),
                    "Expected static pressed pose to differ from static rest pose for " + variant);
        }

        // Runtime sound lookup must gracefully fall back to vanilla sounds when Aether is absent
        assertEquals(
                SoundEvents.SLIME_BLOCK_FALL,
                CompatSoundHelper.resolve(AetherSoundHelper.SOUND_BLUE_AERCLOUD_BOUNCE, SoundEvents.SLIME_BLOCK_FALL)
        );
        assertEquals(
                SoundEvents.ENCHANTMENT_TABLE_USE,
                CompatSoundHelper.resolve(AetherSoundHelper.SOUND_ALTAR_CRACKLE, SoundEvents.ENCHANTMENT_TABLE_USE)
        );
        assertEquals(
                SoundEvents.CHEST_OPEN,
                CompatSoundHelper.resolve(AetherSoundHelper.SOUND_CHEST_MIMIC_OPEN, SoundEvents.CHEST_OPEN)
        );
        assertEquals(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(AetherSoundHelper.SOUND_DUNGEON_TRAP_TRIGGER, SoundEvents.STONE_BUTTON_CLICK_ON)
        );
        assertEquals(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolvePath(AetherCompat.AETHER_MOD_ID, "not a valid id!", SoundEvents.STONE_BUTTON_CLICK_ON)
        );
        assertEquals(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolvePath(AetherCompat.AETHER_MOD_ID, "", SoundEvents.STONE_BUTTON_CLICK_ON)
        );

        RandomSource random = RandomSource.create(1234L);
        for (int i = 0; i < 32; i++) {
            float pitch = CompatSoundHelper.randomPitch(random, 1.0f, 0.1f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "randomPitch out of [0.5, 2.0]: " + pitch);
        }
        assertEquals(0.5f, CompatSoundHelper.randomPitch(random, 0.1f, 0.0f), 1.0e-5f);
        assertEquals(2.0f, CompatSoundHelper.randomPitch(random, 3.0f, 0.0f), 1.0e-5f);
    }

    @Test
    void testFarmersDelightKitchenButtonsAndBackwardsCompatibility() {
        Set<String> fdBlocks = blockPaths(FarmersDelightBlocks.BLOCKS.getEntries());
        assertTrue(fdBlocks.contains("tatami_secret_button"), "Existing tatami_secret_button must remain registered");
        assertTrue(fdBlocks.contains("straw_bale_secret_button"), "Existing straw_bale_secret_button must remain registered");
        assertTrue(fdBlocks.contains("rice_bale_secret_button"), "Existing rice_bale_secret_button must remain registered");
        assertTrue(fdBlocks.contains("cutting_board_button"), "Expected cutting_board_button to be registered");
        assertTrue(fdBlocks.contains("skillet_button"), "Expected skillet_button to be registered");
        assertTrue(fdBlocks.contains("cooking_pot_button"), "Expected cooking_pot_button to be registered");

        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT,
                BlockRenderLayerHelper.classifyType(FarmersDelightKitchenButton.class),
                "FarmersDelightKitchenButton must classify as CUTOUT");

        assertEquals(1, FarmersDelightBlockEntities.BLOCK_ENTITIES.getEntries().size(),
                "Expected 1 Farmer's Delight kitchen button BlockEntityType");
        assertEquals("infinitybuttons:farmersdelight_kitchen_button",
                FarmersDelightBlockEntities.KITCHEN_BUTTON.getId().toString(),
                "Expected farmersdelight_kitchen_button BlockEntityType ID");

        for (FarmersDelightKitchenButton.KitchenUtensilType type : FarmersDelightKitchenButton.KitchenUtensilType.values()) {
            assertEquals(
                    type.fallbackPressSound(),
                    FarmersDelightKitchenButton.resolveSoundEvent(type.pressSoundId(), type.fallbackPressSound()),
                    "Missing Farmer's Delight press sound must gracefully fall back to vanilla sound for " + type
            );
            assertEquals(
                    type.fallbackReleaseSound(),
                    FarmersDelightKitchenButton.resolveSoundEvent(type.releaseSoundId(), type.fallbackReleaseSound()),
                    "Missing Farmer's Delight release sound must gracefully fall back to vanilla sound for " + type
            );
            assertTrue(type.accentPressSound() != null && type.accentReleaseSound() != null,
                    "Expected non-null layered accent sounds for " + type);
            assertTrue(type.soundVolume() > 0.0f && type.accentVolume() > 0.0f,
                    "Expected positive sound volumes for " + type);
            assertFalse(type.unpressedShape().equals(type.pressedShape()),
                    "Kitchen utensil pressed shape should differ from unpressed shape for " + type);

            FarmersDelightKitchenAnimation.UtensilPose restPose =
                    FarmersDelightKitchenAnimation.solvePose(type, 0.0f, 100.0f, false);
            FarmersDelightKitchenAnimation.UtensilPose activePose =
                    FarmersDelightKitchenAnimation.solvePose(type, 0.75f, 2.5f, true);
            assertFalse(restPose.equals(activePose),
                    "Nonlinear animation pose should visibly differ between rest and active states for " + type);
        }

        // Verify nonlinear easing curves: easeOutBack overshoots 1.0 mid-transition and settles at 1.0
        assertEquals(0.0f, FarmersDelightKitchenAnimation.easeOutBack(0.0f), 1.0e-5f);
        assertEquals(1.0f, FarmersDelightKitchenAnimation.easeOutBack(1.0f), 1.0e-5f);
        assertTrue(FarmersDelightKitchenAnimation.easeOutBack(0.65f) > 1.0f,
                "Expected easeOutBack to overshoot 1.0 for tactile spring feel");
        assertEquals(0.0f, FarmersDelightKitchenAnimation.easeInOutCubic(0.0f), 1.0e-5f);
        assertEquals(0.5f, FarmersDelightKitchenAnimation.easeInOutCubic(0.5f), 1.0e-5f);
        assertEquals(1.0f, FarmersDelightKitchenAnimation.easeInOutCubic(1.0f), 1.0e-5f);
        assertEquals(0.0f, FarmersDelightKitchenAnimation.dampedSpringImpulse(0.0f, 1.2f, 0.3f), 1.0e-5f);
        assertTrue(Math.abs(FarmersDelightKitchenAnimation.dampedSpringImpulse(1.2f, 1.2f, 0.3f))
                > Math.abs(FarmersDelightKitchenAnimation.dampedSpringImpulse(20.0f, 1.2f, 0.3f)),
                "Expected dampedSpringImpulse to decay over time");

        FarmersDelightKitchenAnimation.UtensilPose potOpen = FarmersDelightKitchenAnimation.solvePose(
                FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT, 1.0f, 3.0f, true);
        assertTrue(potOpen.lidAngleDeg() > 20.0f && potOpen.spoonRiseBlocks() > 0.1f,
                "Expected cooking pot lid to pop open and spoon to rise when pressed");

        assertEquals(
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                FarmersDelightKitchenButton.resolveSoundEvent("not a valid id", SoundEvents.WOODEN_BUTTON_CLICK_ON),
                "Invalid sound resource location must gracefully fall back"
        );
        FarmersDelightKitchenButton kitchenButton = TestBlockFactory.constructTestBlock(() ->
                new FarmersDelightKitchenButton(
                        TestBlockFactory.testBlockProperties("fd_cooking_pot_disguise_test"),
                        FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT
                )
        );
        assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(kitchenButton));
        assertNull(DisguiseHelper.getCategory(null));
    }

    @Test
    void testFarmersDelightCookingPotLidGeometryAndRenderBounds() {
        float rimY = FarmersDelightKitchenAnimation.COOKING_POT_RIM_Y_BLOCKS;
        assertEquals(10.0f / 16.0f, rimY, 1.0e-6f, "Expected cooking pot rim at y = 10/16");

        // At rest, lid sits flush on the pot rim (y = 10/16) with zero angle
        FarmersDelightKitchenAnimation.UtensilPose restPose = FarmersDelightKitchenAnimation.solvePose(
                FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT, 0.0f, 100.0f, false);
        assertEquals(0.0f, restPose.lidAngleDeg(), 1.0e-5f);
        assertEquals(rimY, FarmersDelightKitchenAnimation.computeCookingPotLidWestEdgeYBlocks(restPose), 1.0e-5f,
                "Resting cooking pot lid west edge should sit at rim height y = 10/16");

        // When open (including easeOutBack overshoot and steam rattle), lidAngleDeg remains positive
        // and the negated Z-axis hinge transform raises the west edge strictly above rim y = 10/16
        FarmersDelightKitchenAnimation.RenderBounds potBounds =
                FarmersDelightKitchenAnimation.renderBoundsFor(
                        FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT);
        float maxLidTopY = 0.0f;
        for (float progress : new float[]{0.25f, 0.5f, 0.65f, 0.85f, 1.0f}) {
            for (float phase : new float[]{0.5f, 1.2f, 2.5f, 4.0f, 10.0f}) {
                FarmersDelightKitchenAnimation.UtensilPose openPose = FarmersDelightKitchenAnimation.solvePose(
                        FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT, progress, phase, true);
                assertTrue(openPose.lidAngleDeg() > 0.0f,
                        "Expected positive lidAngleDeg while cooking pot is pressed");
                float westBottomY = FarmersDelightKitchenAnimation.computeCookingPotLidWestEdgeYBlocks(openPose);
                float westTopY = FarmersDelightKitchenAnimation.computeCookingPotLidPointYBlocks(
                        FarmersDelightKitchenAnimation.COOKING_POT_LID_WEST_X_PX,
                        FarmersDelightKitchenAnimation.COOKING_POT_LID_TOP_Y_PX,
                        openPose
                );
                assertTrue(westBottomY > rimY,
                        "Opened cooking pot lid west edge must lift above rim y = 10/16, got " + westBottomY);
                assertTrue(westTopY <= potBounds.maxY(),
                        "Opened cooking pot lid top vertex must stay inside render bounds maxY="
                                + potBounds.maxY() + ", got " + westTopY);
                maxLidTopY = Math.max(maxLidTopY, westTopY);
            }
        }
        assertTrue(maxLidTopY > 1.0f,
                "Expected peak opened cooking pot lid to extend above single-block height (y = 1.0)");

        // Frustum culling bounds: expanded for SKILLET and COOKING_POT, unit-block fallback for CUTTING_BOARD / null
        assertTrue(FarmersDelightKitchenAnimation.needsExpandedRenderBounds(
                FarmersDelightKitchenButton.KitchenUtensilType.SKILLET));
        assertTrue(FarmersDelightKitchenAnimation.needsExpandedRenderBounds(
                FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT));
        assertFalse(FarmersDelightKitchenAnimation.needsExpandedRenderBounds(
                FarmersDelightKitchenButton.KitchenUtensilType.CUTTING_BOARD));
        assertFalse(FarmersDelightKitchenAnimation.needsExpandedRenderBounds(null));

        FarmersDelightKitchenAnimation.RenderBounds skilletBounds =
                FarmersDelightKitchenAnimation.renderBoundsFor(
                        FarmersDelightKitchenButton.KitchenUtensilType.SKILLET);
        assertEquals(potBounds, skilletBounds);

        // Skillet long handle spans [7, 1, 15] -> [9, 3, 27] px in north-facing local coords.
        // Verify all 4 horizontal facings (NORTH=0°, EAST=-90°, SOUTH=180°, WEST=+90° around (0.5, 0.5))
        // remain completely inside skilletBounds.
        double handleTipLocalZ = 27.0 / 16.0;
        double handleTipLocalY = 3.0 / 16.0;
        double[][] fourWayHandleTips = new double[][]{
            {0.5, handleTipLocalY, handleTipLocalZ},           // NORTH (+Z = 27/16)
            {1.0 - handleTipLocalZ, handleTipLocalY, 0.5},     // EAST  (-X = -11/16)
            {0.5, handleTipLocalY, 1.0 - handleTipLocalZ},     // SOUTH (-Z = -11/16)
            {handleTipLocalZ, handleTipLocalY, 0.5}            // WEST  (+X = 27/16)
        };
        for (double[] tip : fourWayHandleTips) {
            assertTrue(skilletBounds.containsPoint(tip[0], tip[1], tip[2]),
                    "Skillet render bounds must contain handle tip at ("
                            + tip[0] + ", " + tip[1] + ", " + tip[2] + ")");
        }

        // CUTTING_BOARD and null safely fall back to compact unit block [0, 0, 0] -> [1, 1, 1]
        FarmersDelightKitchenAnimation.RenderBounds unitBounds =
                new FarmersDelightKitchenAnimation.RenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        assertEquals(unitBounds, FarmersDelightKitchenAnimation.renderBoundsFor(
                FarmersDelightKitchenButton.KitchenUtensilType.CUTTING_BOARD));
        assertEquals(unitBounds, FarmersDelightKitchenAnimation.renderBoundsFor(null));
    }

    @Test
    void testAllCompatDatapacksHaveModLoadedConditions() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path dataRoot = repoRoot.resolve("src/main/resources/data/infinitybuttons");

        List<String> failures = new ArrayList<>();
        verifyDatapackConditions(dataRoot, itemPaths(CreateItems.ITEMS.getEntries()), CreateCompat.CREATE_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(MyNethersDelightItems.ITEMS.getEntries()), MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(BopItems.ITEMS.getEntries()), BopCompat.BOP_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(SupplementariesItems.ITEMS.getEntries()), SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(FarmersDelightItems.ITEMS.getEntries()), FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(HandcraftedItems.ITEMS.getEntries()), HandcraftedCompat.HANDCRAFTED_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(WaystonesItems.ITEMS.getEntries()), WaystonesCompat.WAYSTONES_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(AnotherFurnitureItems.ITEMS.getEntries()), AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(DeeperDarkerItems.ITEMS.getEntries()), DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(ExposureItems.ITEMS.getEntries()), ExposureCompat.EXPOSURE_MOD_ID, failures);
        verifyDatapackConditions(dataRoot, itemPaths(AetherItems.ITEMS.getEntries()), AetherCompat.AETHER_MOD_ID, failures);
        verifyDatapackConditions(
                dataRoot,
                itemPaths(TomsStorageItems.ITEMS.getEntries()),
                "compat/toms_storage/",
                TomsStorageCompat.TOMS_STORAGE_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(LootrItems.ITEMS.getEntries()),
                "compat/lootr/",
                LootrCompat.LOOTR_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(FriendsAndFoesItems.ITEMS.getEntries()),
                "compat/friendsandfoes/",
                FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(McwLightsItems.ITEMS.getEntries()),
                "compat/mcwlights/",
                McwLightsCompat.MCW_LIGHTS_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(GalosphereItems.ITEMS.getEntries()),
                "compat/galosphere/",
                GalosphereCompat.GALOSPHERE_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(CobblemonItems.ITEMS.getEntries()),
                "compat/cobblemon/",
                CobblemonCompat.COBBLEMON_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(VineryItems.ITEMS.getEntries()),
                "compat/vinery/",
                VineryCompat.VINERY_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(AdAstraItems.ITEMS.getEntries()),
                "compat/ad_astra/",
                AdAstraCompat.AD_ASTRA_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(EternalStarlightItems.ITEMS.getEntries()),
                "compat/eternal_starlight/",
                EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(RegionsUnexploredItems.ITEMS.getEntries()),
                "compat/regions_unexplored/",
                RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(BwgItems.ITEMS.getEntries()),
                "compat/biomeswevegone/",
                BwgCompat.BWG_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(BumblezoneItems.ITEMS.getEntries()),
                "compat/the_bumblezone/",
                BumblezoneCompat.BUMBLEZONE_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(CookingForBlockheadsItems.ITEMS.getEntries()),
                "compat/cookingforblockheads/",
                CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(McwFurnituresItems.ITEMS.getEntries()),
                "compat/mcwfurnitures/",
                McwFurnituresCompat.MCW_FURNITURES_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(StorageDrawersItems.ITEMS.getEntries()),
                "compat/storagedrawers/",
                StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(FishOfThievesItems.ITEMS.getEntries()),
                "compat/fishofthieves/",
                FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(PfmCompatItems.ITEMS.getEntries()),
                "compat/pfm/",
                PfmCompat.PFM_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(ToughAsNailsCompatItems.ITEMS.getEntries()),
                "compat/toughasnails/",
                ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(MagnumTorchItems.ITEMS.getEntries()),
                "compat/magnumtorch/",
                MagnumTorchCompat.MAGNUM_TORCH_MOD_ID,
                failures
        );
        verifyDatapackConditions(
                dataRoot,
                itemPaths(TorchMasterItems.ITEMS.getEntries()),
                "compat/torchmaster/",
                TorchMasterCompat.TORCHMASTER_MOD_ID,
                failures
        );
        //? if neoforge {
        verifyDatapackConditions(dataRoot, itemPaths(TwilightForestItems.ITEMS.getEntries()), TwilightForestCompat.TWILIGHT_FOREST_MOD_ID, failures);
        //?} else {
        /*verifyDatapackConditions(dataRoot, CompatTestIds.NEOFORGE_ONLY_TWILIGHT_FOREST_IDS, "twilightforest", failures);
        *///?}

        assertTrue(failures.isEmpty(), () -> "Compat datapack condition failures:\n - " + String.join("\n - ", failures));
    }

    @Test
    void testAllCompatBlocksHaveClientAssetsAndTranslations() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path assetsRoot = repoRoot.resolve("src/main/resources/assets/infinitybuttons");
        Map<String, JsonObject> locales = LocalizationParityTest.loadAllLocaleFiles(assetsRoot.resolve("lang"));
        assertTrue(locales.containsKey("en_us.json"), "Expected en_us.json to exist");
        assertTrue(locales.containsKey("zh_cn.json"), "Expected zh_cn.json to exist");

        Set<String> allCompatBlocks = new TreeSet<>();
        allCompatBlocks.addAll(blockPaths(CreateBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(MyNethersDelightBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(BopBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(SupplementariesBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(FarmersDelightBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(HandcraftedBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(WaystonesBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(AnotherFurnitureBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(DeeperDarkerBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(ExposureBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(AetherBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(TomsStorageBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(LootrBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(FriendsAndFoesBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(McwLightsBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(GalosphereBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(CobblemonBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(VineryBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(AdAstraBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(EternalStarlightBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(RegionsUnexploredBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(BwgBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(BumblezoneBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(CookingForBlockheadsBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(McwFurnituresBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(StorageDrawersBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(FishOfThievesBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(PfmCompatBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(ToughAsNailsCompatBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(MagnumTorchBlocks.BLOCKS.getEntries()));
        allCompatBlocks.addAll(blockPaths(TorchMasterBlocks.BLOCKS.getEntries()));
        //? if neoforge {
        allCompatBlocks.addAll(blockPaths(TwilightForestBlocks.BLOCKS.getEntries()));
        //?} else {
        /*allCompatBlocks.addAll(CompatTestIds.NEOFORGE_ONLY_TWILIGHT_FOREST_IDS);
        *///?}
        assertEquals(285, allCompatBlocks.size(), "Expected 285 total compat blocks");

        Set<String> allCompatItems = new TreeSet<>();
        allCompatItems.addAll(itemPaths(CreateItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(MyNethersDelightItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(BopItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(SupplementariesItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(FarmersDelightItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(HandcraftedItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(WaystonesItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(AnotherFurnitureItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(DeeperDarkerItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(ExposureItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(AetherItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(TomsStorageItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(LootrItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(FriendsAndFoesItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(McwLightsItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(GalosphereItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(CobblemonItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(VineryItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(AdAstraItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(EternalStarlightItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(RegionsUnexploredItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(BwgItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(BumblezoneItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(CookingForBlockheadsItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(McwFurnituresItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(StorageDrawersItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(FishOfThievesItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(PfmCompatItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(ToughAsNailsCompatItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(MagnumTorchItems.ITEMS.getEntries()));
        allCompatItems.addAll(itemPaths(TorchMasterItems.ITEMS.getEntries()));
        //? if neoforge {
        allCompatItems.addAll(itemPaths(TwilightForestItems.ITEMS.getEntries()));
        //?} else {
        /*allCompatItems.addAll(CompatTestIds.NEOFORGE_ONLY_TWILIGHT_FOREST_IDS);
        *///?}
        assertEquals(280, allCompatItems.size(), "Expected 280 total compat items");

        List<String> failures = new ArrayList<>();

        for (String blockId : allCompatBlocks) {
            Path blockstate = assetsRoot.resolve("blockstates/" + blockId + ".json");
            if (!Files.isRegularFile(blockstate)) {
                failures.add("Missing blockstate: " + blockstate);
            } else {
                JsonObject bsJson = parseJsonObject(blockstate);
                JsonObject variants = bsJson.getAsJsonObject("variants");
                JsonArray multipart = bsJson.getAsJsonArray("multipart");
                if (variants != null && !variants.isEmpty()) {
                    for (Map.Entry<String, JsonElement> entry : variants.entrySet()) {
                        JsonObject variant = entry.getValue().getAsJsonObject();
                        String model = variant.get("model").getAsString();
                        if (model.startsWith("infinitybuttons:")) {
                            String modelRel = model.substring("infinitybuttons:".length());
                            Path modelFile = assetsRoot.resolve("models/" + modelRel + ".json");
                            if (!Files.isRegularFile(modelFile)) {
                                failures.add("Missing referenced block model " + model + " from " + blockstate);
                            }
                        }
                    }
                } else if (multipart != null && !multipart.isEmpty()) {
                    for (JsonElement partEl : multipart) {
                        JsonElement applyEl = partEl.getAsJsonObject().get("apply");
                        if (applyEl == null) {
                            failures.add("Missing apply clause in multipart blockstate: " + blockstate);
                            continue;
                        }
                        List<JsonObject> applies = new ArrayList<>();
                        if (applyEl.isJsonArray()) {
                            for (JsonElement a : applyEl.getAsJsonArray()) {
                                applies.add(a.getAsJsonObject());
                            }
                        } else if (applyEl.isJsonObject()) {
                            applies.add(applyEl.getAsJsonObject());
                        }
                        for (JsonObject apply : applies) {
                            String model = apply.get("model").getAsString();
                            if (model.startsWith("infinitybuttons:")) {
                                String modelRel = model.substring("infinitybuttons:".length());
                                Path modelFile = assetsRoot.resolve("models/" + modelRel + ".json");
                                if (!Files.isRegularFile(modelFile)) {
                                    failures.add("Missing referenced block model " + model + " from " + blockstate);
                                }
                            }
                        }
                    }
                } else {
                    failures.add("Empty variants/multipart in blockstate: " + blockstate);
                }
            }

            String langKey = "block.infinitybuttons." + blockId;
            for (Map.Entry<String, JsonObject> localeEntry : locales.entrySet()) {
                String localeFile = localeEntry.getKey();
                JsonObject localeJson = localeEntry.getValue();
                if (!localeJson.has(langKey)
                        || !localeJson.get(langKey).isJsonPrimitive()
                        || !localeJson.get(langKey).getAsJsonPrimitive().isString()
                        || localeJson.get(langKey).getAsString().isBlank()) {
                    failures.add("Missing or blank " + localeFile + " translation for " + langKey);
                }
            }
        }

        for (String itemId : allCompatItems) {
            Path itemModel = assetsRoot.resolve("models/item/" + itemId + ".json");
            if (!Files.isRegularFile(itemModel)) {
                failures.add("Missing item model: " + itemModel);
            }
        }

        try (Stream<Path> walk = Files.walk(repoRoot.resolve("src/main/resources"))) {
            List<Path> jsonFiles = walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .toList();
            for (Path file : jsonFiles) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (content.contains("\"nethersdelight:") || content.contains("#nethersdelight:")) {
                    failures.add("Legacy nethersdelight: namespace found in " + repoRoot.relativize(file));
                }
            }
        }

        assertTrue(failures.isEmpty(), () -> "Compat asset/translation failures:\n - " + String.join("\n - ", failures));
    }

    private static final Pattern TOML_KEY_VALUE_PATTERN = Pattern.compile("^([A-Za-z0-9_.-]+)\\s*=\\s*\"([^\"]*)\"\\s*$");

    private static final Map<String, String> COMPAT_PACKAGE_TO_MOD_ID = createCompatPackageToModIdMap();

    private static final Set<String> NEOFORGE_ONLY_COMPAT_MOD_IDS = Set.of(
            "theoneprobe",
            "twilightforest"
    );

    private static final Map<String, String> COMPAT_MOD_ID_TO_README_LABEL = createCompatModIdToReadmeLabelMap();

    private static Map<String, String> createCompatPackageToModIdMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("jade", "jade");
        map.put("wthit", "wthit");
        map.put("top", "theoneprobe");
        map.put("jei", "jei");
        map.put("emi", "emi");
        map.put("rei", "roughlyenoughitems");
        map.put("sable", "sable");
        map.put("create", "create");
        map.put("mynethersdelight", "mynethersdelight");
        map.put("bop", "biomesoplenty");
        map.put("farmersdelight", "farmersdelight");
        map.put("handcrafted", "handcrafted");
        map.put("supplementaries", "supplementaries");
        map.put("twilightforest", "twilightforest");
        map.put("waystones", "waystones");
        map.put("anotherfurniture", "another_furniture");
        map.put("deeperdarker", "deeperdarker");
        map.put("exposure", "exposure");
        map.put("aether", "aether");
        map.put("tomsstorage", "toms_storage");
        map.put("lootr", "lootr");
        map.put("friendsandfoes", "friendsandfoes");
        map.put("mcwlights", "mcwlights");
        map.put("galosphere", "galosphere");
        map.put("cobblemon", "cobblemon");
        map.put("vinery", "vinery");
        map.put("ad_astra", "ad_astra");
        map.put("eternalstarlight", "eternal_starlight");
        map.put("regionsunexplored", "regions_unexplored");
        map.put("bwg", "biomeswevegone");
        map.put("bumblezone", "the_bumblezone");
        map.put("cookingforblockheads", "cookingforblockheads");
        map.put("mcwfurnitures", "mcwfurnitures");
        map.put("storagedrawers", "storagedrawers");
        map.put("fishofthieves", "fishofthieves");
        map.put("pfm", "pfm");
        map.put("toughasnails", "toughasnails");
        map.put("magnumtorch", "magnumtorch");
        map.put("torchmaster", "torchmaster");
        return Map.copyOf(map);
    }

    private static Map<String, String> createCompatModIdToReadmeLabelMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("jade", "Jade");
        map.put("wthit", "WTHIT");
        map.put("theoneprobe", "The One Probe");
        map.put("jei", "JEI");
        map.put("emi", "EMI");
        map.put("roughlyenoughitems", "REI (Roughly Enough Items)");
        map.put("sable", "Sable Companion");
        map.put("create", "Create");
        map.put("mynethersdelight", "My Nether's Delight");
        map.put("biomesoplenty", "Biomes O' Plenty");
        map.put("farmersdelight", "Farmer's Delight");
        map.put("handcrafted", "Handcrafted");
        map.put("supplementaries", "Supplementaries");
        map.put("twilightforest", "Twilight Forest");
        map.put("waystones", "Waystones");
        map.put("another_furniture", "Another Furniture");
        map.put("deeperdarker", "Deeper and Darker");
        map.put("exposure", "Exposure");
        map.put("aether", "The Aether");
        map.put("toms_storage", "Tom's Simple Storage Mod");
        map.put("lootr", "Lootr");
        map.put("friendsandfoes", "Friends&Foes");
        map.put("mcwlights", "Macaw's Lights and Lamps");
        map.put("galosphere", "Galosphere");
        map.put("cobblemon", "Cobblemon");
        map.put("vinery", "[Let's Do] Vinery");
        map.put("ad_astra", "Ad Astra");
        map.put("eternal_starlight", "Eternal Starlight");
        map.put("regions_unexplored", "Regions Unexplored");
        map.put("biomeswevegone", "Oh The Biomes We've Gone");
        map.put("the_bumblezone", "The Bumblezone");
        map.put("cookingforblockheads", "Cooking for Blockheads");
        map.put("mcwfurnitures", "Macaw's Furniture");
        map.put("storagedrawers", "Storage Drawers");
        map.put("fishofthieves", "Fish of Thieves");
        map.put("pfm", "Paladin's Furniture Mod");
        map.put("toughasnails", "Tough As Nails");
        map.put("magnumtorch", "Magnum Torch");
        map.put("torchmaster", "TorchMaster");
        return Map.copyOf(map);
    }

    @Test
    void testCompatMetadataAndReadmeStayInSync() throws IOException {
        Path repoRoot = findRepositoryRoot();

        // 1. Verify every compat subpackage in source (excluding core) is accounted for
        Path compatDir = repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/compat");
        Set<String> discoveredCompatPackages = new TreeSet<>();
        try (Stream<Path> entries = Files.list(compatDir)) {
            entries.filter(Files::isDirectory)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> !"core".equals(name))
                    .forEach(discoveredCompatPackages::add);
        }
        assertEquals(new TreeSet<>(COMPAT_PACKAGE_TO_MOD_ID.keySet()), discoveredCompatPackages,
                "Compat subpackages in source must match COMPAT_PACKAGE_TO_MOD_ID");

        Set<String> expectedNeoForgeCompatIds = new TreeSet<>(COMPAT_PACKAGE_TO_MOD_ID.values());
        Set<String> expectedFabricCompatIds = new TreeSet<>(expectedNeoForgeCompatIds);
        expectedFabricCompatIds.removeAll(NEOFORGE_ONLY_COMPAT_MOD_IDS);

        assertEquals(39, expectedNeoForgeCompatIds.size(), "Expected 39 NeoForge optional compat mods");
        assertEquals(37, expectedFabricCompatIds.size(), "Expected 37 Fabric optional compat mods");

        // 2. Verify src/main/templates/fabric.mod.json suggests block
        Path fabricModTemplate = repoRoot.resolve("src/main/templates/fabric.mod.json");
        String fabricRaw = Files.readString(fabricModTemplate, StandardCharsets.UTF_8)
                .replace("${fabric_emi_entrypoint}", "")
                .replace("${fabric_rei_entrypoint}", "");
        JsonObject fabricJson = JsonParser.parseString(fabricRaw).getAsJsonObject();
        JsonObject suggests = fabricJson.getAsJsonObject("suggests");
        assertTrue(suggests != null, "Expected suggests block in fabric.mod.json");

        Set<String> actualFabricSuggests = new TreeSet<>(suggests.keySet());
        assertEquals(expectedFabricCompatIds, actualFabricSuggests,
                "fabric.mod.json suggests must match all Fabric-supported optional compat mods");
        for (String neoForgeOnlyId : NEOFORGE_ONLY_COMPAT_MOD_IDS) {
            assertFalse(suggests.has(neoForgeOnlyId),
                    "fabric.mod.json must not declare NeoForge-only mod: " + neoForgeOnlyId);
        }
        for (Map.Entry<String, JsonElement> entry : suggests.entrySet()) {
            assertEquals("*", entry.getValue().getAsString(),
                    "Expected '*' version constraint in fabric.mod.json suggests for " + entry.getKey());
        }

        // 3. Verify src/main/templates/META-INF/neoforge.mods.toml optional dependencies
        Path neoforgeModsToml = repoRoot.resolve("src/main/templates/META-INF/neoforge.mods.toml");
        List<Map<String, String>> dependencyBlocks = parseNeoForgeDependencyBlocks(neoforgeModsToml);
        Set<String> actualNeoForgeOptionalIds = new TreeSet<>();
        Set<String> seenDependencyModIds = new TreeSet<>();
        for (Map<String, String> block : dependencyBlocks) {
            String modId = block.get("modId");
            assertTrue(modId != null && !modId.isBlank(), "Dependency block missing modId in neoforge.mods.toml");
            assertTrue(seenDependencyModIds.add(modId),
                    "Duplicate dependency block in neoforge.mods.toml for modId: " + modId);
            if ("optional".equals(block.get("type"))) {
                actualNeoForgeOptionalIds.add(modId);
                String versionRange = block.get("versionRange");
                assertTrue(versionRange != null && !versionRange.isBlank(),
                        "Optional dependency missing versionRange in neoforge.mods.toml: " + modId);
                assertEquals("NONE", block.get("ordering"),
                        "Expected ordering=\"NONE\" in neoforge.mods.toml for " + modId);
                assertEquals("BOTH", block.get("side"),
                        "Expected side=\"BOTH\" in neoforge.mods.toml for " + modId);
            }
        }
        assertEquals(expectedNeoForgeCompatIds, actualNeoForgeOptionalIds,
                "neoforge.mods.toml optional dependencies must match all NeoForge-supported compat mods");

        // 4. Verify README.md Compatibility section lists every compat mod and loader restrictions
        Path readmePath = repoRoot.resolve("README.md");
        List<String> compatBullets = extractReadmeCompatibilityBullets(readmePath);
        assertEquals(COMPAT_MOD_ID_TO_README_LABEL.size(), compatBullets.size(),
                "README.md Compatibility bullet count must match total compat mod count");

        for (Map.Entry<String, String> entry : COMPAT_MOD_ID_TO_README_LABEL.entrySet()) {
            String modId = entry.getKey();
            String boldLabel = "**" + entry.getValue() + "**";
            List<String> matchingBullets = compatBullets.stream()
                    .filter(bullet -> bullet.contains(boldLabel))
                    .toList();
            assertEquals(1, matchingBullets.size(),
                    "Expected README.md Compatibility section to list " + boldLabel + " (modId=" + modId + ")");
            String bullet = matchingBullets.get(0);
            if ("theoneprobe".equals(modId)) {
                assertTrue(bullet.contains("NeoForge") && bullet.contains("1.21.1"),
                        "Expected The One Probe bullet in README.md to document NeoForge 1.21.1 restriction: " + bullet);
            }
            if ("twilightforest".equals(modId)) {
                assertTrue(bullet.contains("NeoForge"),
                        "Expected Twilight Forest bullet in README.md to document NeoForge-only restriction: " + bullet);
            }
        }
    }

    private static List<Map<String, String>> parseNeoForgeDependencyBlocks(Path tomlFile) throws IOException {
        List<Map<String, String>> blocks = new ArrayList<>();
        Map<String, String> current = null;
        for (String rawLine : Files.readAllLines(tomlFile, StandardCharsets.UTF_8)) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("[")) {
                if ("[[dependencies.${mod_id}]]".equals(line)) {
                    current = new LinkedHashMap<>();
                    blocks.add(current);
                } else {
                    current = null;
                }
                continue;
            }
            if (current != null) {
                Matcher matcher = TOML_KEY_VALUE_PATTERN.matcher(line);
                if (matcher.matches()) {
                    current.put(matcher.group(1), matcher.group(2));
                }
            }
        }
        return blocks;
    }

    private static List<String> extractReadmeCompatibilityBullets(Path readmePath) throws IOException {
        List<String> bullets = new ArrayList<>();
        boolean inCompatibilitySection = false;
        for (String rawLine : Files.readAllLines(readmePath, StandardCharsets.UTF_8)) {
            String line = rawLine.trim();
            if (line.startsWith("## ")) {
                if (inCompatibilitySection) {
                    break;
                }
                if ("## Compatibility".equals(line)) {
                    inCompatibilitySection = true;
                }
                continue;
            }
            if (inCompatibilitySection && line.startsWith("- ")) {
                bullets.add(line);
            }
        }
        assertTrue(inCompatibilitySection, "Expected '## Compatibility' section in README.md");
        return bullets;
    }

    private static final String COMPAT_PACKAGE_PREFIX = "net/larsmans/infinitybuttons/compat/";

    private static final Map<String, String> OPTIONAL_MOD_INTERNAL_PREFIX_TO_COMPAT_PACKAGE = createOptionalModPackageMap();

    private static final Set<String> ISOLATED_OPTIONAL_API_IMPL_CLASSES = Set.of(
            "net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat",
            "net/larsmans/infinitybuttons/compat/sable/SableCompatImpl",
            "net/larsmans/infinitybuttons/compat/top/InfinityButtonsTopPlugin",
            "net/larsmans/infinitybuttons/compat/jade/InfinityButtonsJadePlugin",
            "net/larsmans/infinitybuttons/compat/jei/InfinityButtonsJeiPlugin",
            "net/larsmans/infinitybuttons/compat/emi/InfinityButtonsEmiPlugin",
            "net/larsmans/infinitybuttons/compat/rei/InfinityButtonsReiPlugin",
            "net/larsmans/infinitybuttons/compat/wthit/InfinityButtonsWthitCommonPlugin",
            "net/larsmans/infinitybuttons/compat/wthit/InfinityButtonsWthitClientPlugin"
    );

    private static final Map<String, Set<String>> ISOLATED_IMPL_GUARDED_BRIDGES = Map.of(
            "net/larsmans/infinitybuttons/compat/create/CreateCompat",
            Set.of("net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat"),
            "net/larsmans/infinitybuttons/compat/sable/SableCompat",
            Set.of("net/larsmans/infinitybuttons/compat/sable/SableCompatImpl"),
            "net/larsmans/infinitybuttons/compat/top/TopCompat",
            Set.of("net/larsmans/infinitybuttons/compat/top/InfinityButtonsTopPlugin")
    );

    private static Map<String, String> createOptionalModPackageMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("com/simibubi/create/", "net/larsmans/infinitybuttons/compat/create/");
        map.put("com/soytutta/mynethersdelight/", "net/larsmans/infinitybuttons/compat/mynethersdelight/");
        map.put("snownee/jade/", "net/larsmans/infinitybuttons/compat/jade/");
        map.put("mezz/jei/", "net/larsmans/infinitybuttons/compat/jei/");
        map.put("dev/emi/emi/", "net/larsmans/infinitybuttons/compat/emi/");
        map.put("dev/ryanhcode/sable/", "net/larsmans/infinitybuttons/compat/sable/");
        map.put("me/shedaniel/rei/", "net/larsmans/infinitybuttons/compat/rei/");
        map.put("mcp/mobius/waila/", "net/larsmans/infinitybuttons/compat/wthit/");
        map.put("mcjty/theoneprobe/", "net/larsmans/infinitybuttons/compat/top/");
        map.put("biomesoplenty/", "net/larsmans/infinitybuttons/compat/bop/");
        map.put("net/mehvahdjukaar/supplementaries/", "net/larsmans/infinitybuttons/compat/supplementaries/");
        map.put("vectorwing/farmersdelight/", "net/larsmans/infinitybuttons/compat/farmersdelight/");
        map.put("earth/terrarium/handcrafted/", "net/larsmans/infinitybuttons/compat/handcrafted/");
        map.put("twilightforest/", "net/larsmans/infinitybuttons/compat/twilightforest/");
        map.put("net/blay09/mods/waystones/", "net/larsmans/infinitybuttons/compat/waystones/");
        map.put("com/starfish_studios/another_furniture/", "net/larsmans/infinitybuttons/compat/anotherfurniture/");
        map.put("com/kyanite/deeperdarker/", "net/larsmans/infinitybuttons/compat/deeperdarker/");
        map.put("io/github/mortuusars/exposure/", "net/larsmans/infinitybuttons/compat/exposure/");
        map.put("com/aetherteam/aether/", "net/larsmans/infinitybuttons/compat/aether/");
        map.put("com/tom/storagemod/", "net/larsmans/infinitybuttons/compat/tomsstorage/");
        map.put("noobanidus/mods/lootr/", "net/larsmans/infinitybuttons/compat/lootr/");
        map.put("com/mcwlights/", "net/larsmans/infinitybuttons/compat/mcwlights/");
        map.put("net/orcinus/galosphere/", "net/larsmans/infinitybuttons/compat/galosphere/");
        map.put("com/cobblemon/", "net/larsmans/infinitybuttons/compat/cobblemon/");
        map.put("net/satisfy/vinery/", "net/larsmans/infinitybuttons/compat/vinery/");
        map.put("earth/terrarium/adastra/", "net/larsmans/infinitybuttons/compat/ad_astra/");
        map.put("cn/leolezury/eternalstarlight/", "net/larsmans/infinitybuttons/compat/eternalstarlight/");
        map.put("net/regions_unexplored/", "net/larsmans/infinitybuttons/compat/regionsunexplored/");
        map.put("net/potionstudios/biomeswevegone/", "net/larsmans/infinitybuttons/compat/bwg/");
        map.put("com/telepathicgrunt/the_bumblezone/", "net/larsmans/infinitybuttons/compat/bumblezone/");
        map.put("net/blay09/mods/cookingforblockheads/", "net/larsmans/infinitybuttons/compat/cookingforblockheads/");
        map.put("com/mcwfurnitures/", "net/larsmans/infinitybuttons/compat/mcwfurnitures/");
        map.put("com/jaquadro/minecraft/storagedrawers/", "net/larsmans/infinitybuttons/compat/storagedrawers/");
        map.put("com/stevekung/fishofthieves/", "net/larsmans/infinitybuttons/compat/fishofthieves/");
        map.put("com/unlikepaladin/", "net/larsmans/infinitybuttons/compat/pfm/");
        map.put("toughasnails/", "net/larsmans/infinitybuttons/compat/toughasnails/");
        map.put("fuzs/magnumtorch/", "net/larsmans/infinitybuttons/compat/magnumtorch/");
        map.put("net/xalcon/torchmaster/", "net/larsmans/infinitybuttons/compat/torchmaster/");
        return Map.copyOf(map);
    }

    @Test
    void testClassloadingIsolationForOptionalMods() throws IOException {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.simibubi.create.api.contraption.BlockMovementChecks"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.soytutta.mynethersdelight.MyNethersDelight"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("biomesoplenty.core.BiomesOPlenty"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.mehvahdjukaar.supplementaries.Supplementaries"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("vectorwing.farmersdelight.FarmersDelight"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("earth.terrarium.handcrafted.Handcrafted"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("twilightforest.TwilightForestMod"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.blay09.mods.waystones.Waystones"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.starfish_studios.another_furniture.AnotherFurniture"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.kyanite.deeperdarker.DeeperAndDarker"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("io.github.mortuusars.exposure.Exposure"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.aetherteam.aether.Aether"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.tom.storagemod.StorageMod"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("noobanidus.mods.lootr.common.api.LootrAPI"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.mcwlights.McwLights"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.orcinus.galosphere.Galosphere"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.cobblemon.mod.common.Cobblemon"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.satisfy.vinery.core.Vinery"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("earth.terrarium.adastra.AdAstra"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("cn.leolezury.eternalstarlight.common.EternalStarlight"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.regions_unexplored.RegionsUnexploredMod"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.potionstudios.biomeswevegone.BiomesWeveGone"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.telepathicgrunt.the_bumblezone.Bumblezone"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.blay09.mods.cookingforblockheads.CookingForBlockheads"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.mcwfurnitures.kikoz.MacawsFurnitures"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.jaquadro.minecraft.storagedrawers.StorageDrawers"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.stevekung.fishofthieves.FishOfThieves"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.unlikepaladin.pfm.PaladinFurnitureMod"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("toughasnails.core.ToughAsNails"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("fuzs.magnumtorch.MagnumTorch"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("net.xalcon.torchmaster.TorchMaster"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("snownee.jade.api.IWailaPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mezz.jei.api.IModPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.emi.emi.api.EmiPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.ryanhcode.sable.companion.SableCompanion"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("me.shedaniel.rei.api.client.plugins.REIClientPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mcp.mobius.waila.api.IWailaClientPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mcjty.theoneprobe.api.ITheOneProbe"));

        List<CompiledClass> compiledClasses = BytecodeConstantPoolScanner.scanMainModClasses();
        assertTrue(compiledClasses.size() > 50,
                "Expected full-package bytecode scan to inspect > 50 compiled classes, found: " + compiledClasses.size());

        List<String> violations = findOptionalModViolations(compiledClasses);
        assertTrue(violations.isEmpty(),
                () -> "Optional mod bytecode isolation violations:\n - " + String.join("\n - ", violations));

        List<String> boundaryViolations = findIsolatedImplBoundaryViolations(compiledClasses);
        assertTrue(boundaryViolations.isEmpty(),
                () -> "Isolated optional API entry-boundary violations:\n - "
                        + String.join("\n - ", boundaryViolations));
    }

    @Test
    void testBytecodeScannerDetectsInjectedOptionalModReference() {
        CompiledClass leakingEntry = new CompiledClass(
                "net/larsmans/infinitybuttons/InfinityButtons",
                new ConstantPoolSnapshot(
                        List.of("mezz/jei/api/IModPlugin"),
                        List.of("mezz/jei/api/IModPlugin")
                )
        );
        List<String> violations = findOptionalModViolations(List.of(leakingEntry));
        assertFalse(violations.isEmpty(), "Expected injected JEI reference outside compat/jei to be flagged");
        assertTrue(violations.get(0).contains("net.larsmans.infinitybuttons.InfinityButtons"),
                "Expected violation message to report offending class name, got: " + violations);

        CompiledClass leakingBopCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/bop/BopCompat",
                new ConstantPoolSnapshot(
                        List.of("biomesoplenty/core/BiomesOPlenty"),
                        List.of("biomesoplenty/core/BiomesOPlenty")
                )
        );
        List<String> bopViolations = findOptionalModViolations(List.of(leakingBopCompat));
        assertFalse(bopViolations.isEmpty(),
                "Expected injected Biomes O' Plenty reference in always-loaded BopCompat to be flagged");
        assertTrue(bopViolations.get(0).contains("net.larsmans.infinitybuttons.compat.bop.BopCompat"),
                "Expected violation message to report BopCompat, got: " + bopViolations);

        CompiledClass leakingSupplementariesCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/supplementaries/SupplementariesCompat",
                new ConstantPoolSnapshot(
                        List.of("net/mehvahdjukaar/supplementaries/Supplementaries"),
                        List.of("Lnet/mehvahdjukaar/supplementaries/Supplementaries;")
                )
        );
        List<String> suppViolations = findOptionalModViolations(List.of(leakingSupplementariesCompat));
        assertFalse(suppViolations.isEmpty(),
                "Expected injected Supplementaries reference in always-loaded SupplementariesCompat to be flagged");
        assertTrue(suppViolations.get(0).contains(
                        "net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat"),
                "Expected violation message to report SupplementariesCompat, got: " + suppViolations);

        CompiledClass leakingWaystonesCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/waystones/WaystonesCompat",
                new ConstantPoolSnapshot(
                        List.of("net/blay09/mods/waystones/Waystones"),
                        List.of("Lnet/blay09/mods/waystones/Waystones;")
                )
        );
        List<String> waystonesViolations = findOptionalModViolations(List.of(leakingWaystonesCompat));
        assertFalse(waystonesViolations.isEmpty(),
                "Expected injected Waystones reference in always-loaded WaystonesCompat to be flagged");
        assertTrue(waystonesViolations.get(0).contains("net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat"),
                "Expected violation message to report WaystonesCompat, got: " + waystonesViolations);

        CompiledClass leakingAnotherFurnitureCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/anotherfurniture/AnotherFurnitureCompat",
                new ConstantPoolSnapshot(
                        List.of("com/starfish_studios/another_furniture/AnotherFurniture"),
                        List.of("Lcom/starfish_studios/another_furniture/AnotherFurniture;")
                )
        );
        List<String> afViolations = findOptionalModViolations(List.of(leakingAnotherFurnitureCompat));
        assertFalse(afViolations.isEmpty(),
                "Expected injected Another Furniture reference in always-loaded AnotherFurnitureCompat to be flagged");
        assertTrue(afViolations.get(0).contains("net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat"),
                "Expected violation message to report AnotherFurnitureCompat, got: " + afViolations);

        CompiledClass leakingDeeperDarkerCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/deeperdarker/DeeperDarkerCompat",
                new ConstantPoolSnapshot(
                        List.of("com/kyanite/deeperdarker/DeeperAndDarker"),
                        List.of("Lcom/kyanite/deeperdarker/DeeperAndDarker;")
                )
        );
        List<String> ddViolations = findOptionalModViolations(List.of(leakingDeeperDarkerCompat));
        assertFalse(ddViolations.isEmpty(),
                "Expected injected Deeper and Darker reference in always-loaded DeeperDarkerCompat to be flagged");
        assertTrue(ddViolations.get(0).contains("net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat"),
                "Expected violation message to report DeeperDarkerCompat, got: " + ddViolations);

        CompiledClass leakingExposureCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/exposure/ExposureCompat",
                new ConstantPoolSnapshot(
                        List.of("io/github/mortuusars/exposure/Exposure"),
                        List.of("Lio/github/mortuusars/exposure/Exposure;")
                )
        );
        List<String> exposureViolations = findOptionalModViolations(List.of(leakingExposureCompat));
        assertFalse(exposureViolations.isEmpty(),
                "Expected injected Exposure reference in always-loaded ExposureCompat to be flagged");
        assertTrue(exposureViolations.get(0).contains("net.larsmans.infinitybuttons.compat.exposure.ExposureCompat"),
                "Expected violation message to report ExposureCompat, got: " + exposureViolations);

        CompiledClass leakingAetherCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/aether/AetherCompat",
                new ConstantPoolSnapshot(
                        List.of("com/aetherteam/aether/Aether"),
                        List.of("Lcom/aetherteam/aether/Aether;")
                )
        );
        List<String> aetherViolations = findOptionalModViolations(List.of(leakingAetherCompat));
        assertFalse(aetherViolations.isEmpty(),
                "Expected injected Aether reference in always-loaded AetherCompat to be flagged");
        assertTrue(aetherViolations.get(0).contains("net.larsmans.infinitybuttons.compat.aether.AetherCompat"),
                "Expected violation message to report AetherCompat, got: " + aetherViolations);

        CompiledClass leakingTomsStorageCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/tomsstorage/TomsStorageCompat",
                new ConstantPoolSnapshot(
                        List.of("com/tom/storagemod/StorageMod"),
                        List.of("Lcom/tom/storagemod/StorageMod;")
                )
        );
        List<String> tomsViolations = findOptionalModViolations(List.of(leakingTomsStorageCompat));
        assertFalse(tomsViolations.isEmpty(),
                "Expected injected Tom's Storage reference in always-loaded TomsStorageCompat to be flagged");
        assertTrue(tomsViolations.get(0).contains("net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat"),
                "Expected violation message to report TomsStorageCompat, got: " + tomsViolations);

        CompiledClass leakingLootrCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/lootr/LootrCompat",
                new ConstantPoolSnapshot(
                        List.of("noobanidus/mods/lootr/common/api/LootrAPI"),
                        List.of("Lnoobanidus/mods/lootr/common/api/LootrAPI;")
                )
        );
        List<String> lootrViolations = findOptionalModViolations(List.of(leakingLootrCompat));
        assertFalse(lootrViolations.isEmpty(),
                "Expected injected Lootr reference in always-loaded LootrCompat to be flagged");
        assertTrue(lootrViolations.get(0).contains("net.larsmans.infinitybuttons.compat.lootr.LootrCompat"),
                "Expected violation message to report LootrCompat, got: " + lootrViolations);

        CompiledClass leakingMcwLightsCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/mcwlights/McwLightsCompat",
                new ConstantPoolSnapshot(
                        List.of("com/mcwlights/McwLights"),
                        List.of("Lcom/mcwlights/McwLights;")
                )
        );
        List<String> mcwLightsViolations = findOptionalModViolations(List.of(leakingMcwLightsCompat));
        assertFalse(mcwLightsViolations.isEmpty(),
                "Expected injected Macaw's Lights reference in always-loaded McwLightsCompat to be flagged");
        assertTrue(mcwLightsViolations.get(0).contains("net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat"),
                "Expected violation message to report McwLightsCompat, got: " + mcwLightsViolations);

        CompiledClass leakingGalosphereCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/galosphere/GalosphereCompat",
                new ConstantPoolSnapshot(
                        List.of("net/orcinus/galosphere/Galosphere"),
                        List.of("Lnet/orcinus/galosphere/Galosphere;")
                )
        );
        List<String> galosphereViolations = findOptionalModViolations(List.of(leakingGalosphereCompat));
        assertFalse(galosphereViolations.isEmpty(),
                "Expected injected Galosphere reference in always-loaded GalosphereCompat to be flagged");
        assertTrue(galosphereViolations.get(0).contains("net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat"),
                "Expected violation message to report GalosphereCompat, got: " + galosphereViolations);

        CompiledClass leakingCobblemonCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/cobblemon/CobblemonCompat",
                new ConstantPoolSnapshot(
                        List.of("com/cobblemon/mod/common/Cobblemon"),
                        List.of("Lcom/cobblemon/mod/common/Cobblemon;")
                )
        );
        List<String> cobblemonViolations = findOptionalModViolations(List.of(leakingCobblemonCompat));
        assertFalse(cobblemonViolations.isEmpty(),
                "Expected injected Cobblemon reference in always-loaded CobblemonCompat to be flagged");
        assertTrue(cobblemonViolations.get(0).contains("net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat"),
                "Expected violation message to report CobblemonCompat, got: " + cobblemonViolations);

        CompiledClass leakingVineryCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/vinery/VineryCompat",
                new ConstantPoolSnapshot(
                        List.of("net/satisfy/vinery/core/Vinery"),
                        List.of("Lnet/satisfy/vinery/core/Vinery;")
                )
        );
        List<String> vineryViolations = findOptionalModViolations(List.of(leakingVineryCompat));
        assertFalse(vineryViolations.isEmpty(),
                "Expected injected Vinery reference in always-loaded VineryCompat to be flagged");
        assertTrue(vineryViolations.get(0).contains("net.larsmans.infinitybuttons.compat.vinery.VineryCompat"),
                "Expected violation message to report VineryCompat, got: " + vineryViolations);

        CompiledClass leakingAdAstraCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/ad_astra/AdAstraCompat",
                new ConstantPoolSnapshot(
                        List.of("earth/terrarium/adastra/AdAstra"),
                        List.of("Learth/terrarium/adastra/AdAstra;")
                )
        );
        List<String> adAstraViolations = findOptionalModViolations(List.of(leakingAdAstraCompat));
        assertFalse(adAstraViolations.isEmpty(),
                "Expected injected Ad Astra reference in always-loaded AdAstraCompat to be flagged");
        assertTrue(adAstraViolations.get(0).contains("net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat"),
                "Expected violation message to report AdAstraCompat, got: " + adAstraViolations);

        CompiledClass leakingEternalStarlightCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/eternalstarlight/EternalStarlightCompat",
                new ConstantPoolSnapshot(
                        List.of("cn/leolezury/eternalstarlight/common/EternalStarlight"),
                        List.of("Lcn/leolezury/eternalstarlight/common/EternalStarlight;")
                )
        );
        List<String> eternalStarlightViolations = findOptionalModViolations(List.of(leakingEternalStarlightCompat));
        assertFalse(eternalStarlightViolations.isEmpty(),
                "Expected injected Eternal Starlight reference in always-loaded EternalStarlightCompat to be flagged");
        assertTrue(eternalStarlightViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat"),
                "Expected violation message to report EternalStarlightCompat, got: " + eternalStarlightViolations);

        CompiledClass leakingRegionsUnexploredCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/regionsunexplored/RegionsUnexploredCompat",
                new ConstantPoolSnapshot(
                        List.of("net/regions_unexplored/RegionsUnexploredMod"),
                        List.of("Lnet/regions_unexplored/RegionsUnexploredMod;")
                )
        );
        List<String> regionsUnexploredViolations = findOptionalModViolations(List.of(leakingRegionsUnexploredCompat));
        assertFalse(regionsUnexploredViolations.isEmpty(),
                "Expected injected Regions Unexplored reference in always-loaded RegionsUnexploredCompat to be flagged");
        assertTrue(regionsUnexploredViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat"),
                "Expected violation message to report RegionsUnexploredCompat, got: " + regionsUnexploredViolations);

        CompiledClass leakingBwgCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/bwg/BwgCompat",
                new ConstantPoolSnapshot(
                        List.of("net/potionstudios/biomeswevegone/BiomesWeveGone"),
                        List.of("Lnet/potionstudios/biomeswevegone/BiomesWeveGone;")
                )
        );
        List<String> bwgViolations = findOptionalModViolations(List.of(leakingBwgCompat));
        assertFalse(bwgViolations.isEmpty(),
                "Expected injected BiomesWeveGone reference in always-loaded BwgCompat to be flagged");
        assertTrue(bwgViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.bwg.BwgCompat"),
                "Expected violation message to report BwgCompat, got: " + bwgViolations);

        CompiledClass leakingBumblezoneCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/bumblezone/BumblezoneCompat",
                new ConstantPoolSnapshot(
                        List.of("com/telepathicgrunt/the_bumblezone/Bumblezone"),
                        List.of("Lcom/telepathicgrunt/the_bumblezone/Bumblezone;")
                )
        );
        List<String> bumblezoneViolations = findOptionalModViolations(List.of(leakingBumblezoneCompat));
        assertFalse(bumblezoneViolations.isEmpty(),
                "Expected injected Bumblezone reference in always-loaded BumblezoneCompat to be flagged");
        assertTrue(bumblezoneViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat"),
                "Expected violation message to report BumblezoneCompat, got: " + bumblezoneViolations);

        CompiledClass leakingCookingForBlockheadsCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/cookingforblockheads/CookingForBlockheadsCompat",
                new ConstantPoolSnapshot(
                        List.of("net/blay09/mods/cookingforblockheads/CookingForBlockheads"),
                        List.of("Lnet/blay09/mods/cookingforblockheads/CookingForBlockheads;")
                )
        );
        List<String> cfbViolations = findOptionalModViolations(List.of(leakingCookingForBlockheadsCompat));
        assertFalse(cfbViolations.isEmpty(),
                "Expected injected CookingForBlockheads reference in always-loaded CookingForBlockheadsCompat to be flagged");
        assertTrue(cfbViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat"),
                "Expected violation message to report CookingForBlockheadsCompat, got: " + cfbViolations);

        CompiledClass leakingMcwFurnituresCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/mcwfurnitures/McwFurnituresCompat",
                new ConstantPoolSnapshot(
                        List.of("com/mcwfurnitures/kikoz/MacawsFurnitures"),
                        List.of("Lcom/mcwfurnitures/kikoz/MacawsFurnitures;")
                )
        );
        List<String> mcwFurnituresViolations = findOptionalModViolations(List.of(leakingMcwFurnituresCompat));
        assertFalse(mcwFurnituresViolations.isEmpty(),
                "Expected injected McwFurnitures reference in always-loaded McwFurnituresCompat to be flagged");
        assertTrue(mcwFurnituresViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat"),
                "Expected violation message to report McwFurnituresCompat, got: " + mcwFurnituresViolations);

        CompiledClass leakingStorageDrawersCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/storagedrawers/StorageDrawersCompat",
                new ConstantPoolSnapshot(
                        List.of("com/jaquadro/minecraft/storagedrawers/StorageDrawers"),
                        List.of("Lcom/jaquadro/minecraft/storagedrawers/StorageDrawers;")
                )
        );
        List<String> storageDrawersViolations = findOptionalModViolations(List.of(leakingStorageDrawersCompat));
        assertFalse(storageDrawersViolations.isEmpty(),
                "Expected injected StorageDrawers reference in always-loaded StorageDrawersCompat to be flagged");
        assertTrue(storageDrawersViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat"),
                "Expected violation message to report StorageDrawersCompat, got: " + storageDrawersViolations);

        CompiledClass leakingFishOfThievesCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/fishofthieves/FishOfThievesCompat",
                new ConstantPoolSnapshot(
                        List.of("com/stevekung/fishofthieves/FishOfThieves"),
                        List.of("Lcom/stevekung/fishofthieves/FishOfThieves;")
                )
        );
        List<String> fishOfThievesViolations = findOptionalModViolations(List.of(leakingFishOfThievesCompat));
        assertFalse(fishOfThievesViolations.isEmpty(),
                "Expected injected FishOfThieves reference in always-loaded FishOfThievesCompat to be flagged");
        assertTrue(fishOfThievesViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat"),
                "Expected violation message to report FishOfThievesCompat, got: " + fishOfThievesViolations);

        CompiledClass leakingPfmCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/pfm/PfmCompat",
                new ConstantPoolSnapshot(
                        List.of("com/unlikepaladin/pfm/PaladinFurnitureMod"),
                        List.of("Lcom/unlikepaladin/pfm/PaladinFurnitureMod;")
                )
        );
        List<String> pfmViolations = findOptionalModViolations(List.of(leakingPfmCompat));
        assertFalse(pfmViolations.isEmpty(),
                "Expected injected PFM reference in always-loaded PfmCompat to be flagged");
        assertTrue(pfmViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.pfm.PfmCompat"),
                "Expected violation message to report PfmCompat, got: " + pfmViolations);

        CompiledClass leakingTanCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/toughasnails/ToughAsNailsCompat",
                new ConstantPoolSnapshot(
                        List.of("toughasnails/core/ToughAsNails"),
                        List.of("Ltoughasnails/core/ToughAsNails;")
                )
        );
        List<String> tanViolations = findOptionalModViolations(List.of(leakingTanCompat));
        assertFalse(tanViolations.isEmpty(),
                "Expected injected Tough As Nails reference in always-loaded ToughAsNailsCompat to be flagged");
        assertTrue(tanViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat"),
                "Expected violation message to report ToughAsNailsCompat, got: " + tanViolations);

        CompiledClass leakingMagnumTorchCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/magnumtorch/MagnumTorchCompat",
                new ConstantPoolSnapshot(
                        List.of("fuzs/magnumtorch/MagnumTorch"),
                        List.of("Lfuzs/magnumtorch/MagnumTorch;")
                )
        );
        List<String> magnumTorchViolations = findOptionalModViolations(List.of(leakingMagnumTorchCompat));
        assertFalse(magnumTorchViolations.isEmpty(),
                "Expected injected Magnum Torch reference in always-loaded MagnumTorchCompat to be flagged");
        assertTrue(magnumTorchViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchCompat"),
                "Expected violation message to report MagnumTorchCompat, got: " + magnumTorchViolations);

        CompiledClass leakingTorchMasterCompat = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/torchmaster/TorchMasterCompat",
                new ConstantPoolSnapshot(
                        List.of("net/xalcon/torchmaster/TorchMaster"),
                        List.of("Lnet/xalcon/torchmaster/TorchMaster;")
                )
        );
        List<String> torchMasterViolations = findOptionalModViolations(List.of(leakingTorchMasterCompat));
        assertFalse(torchMasterViolations.isEmpty(),
                "Expected injected TorchMaster reference in always-loaded TorchMasterCompat to be flagged");
        assertTrue(torchMasterViolations.get(0)
                        .contains("net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterCompat"),
                "Expected violation message to report TorchMasterCompat, got: " + torchMasterViolations);

        CompiledClass allowedCreateImpl = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat",
                new ConstantPoolSnapshot(
                        List.of("com/simibubi/create/api/contraption/BlockMovementChecks"),
                        List.of("Lcom/simibubi/create/api/contraption/BlockMovementChecks;")
                )
        );
        assertTrue(findOptionalModViolations(List.of(allowedCreateImpl)).isEmpty(),
                "Expected isolated CreateContraptionCompat referencing com/simibubi/create/ to remain allowed");

        CompiledClass crossModCreateImpl = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat",
                new ConstantPoolSnapshot(
                        List.of("mezz/jei/api/IModPlugin"),
                        List.of("Lmezz/jei/api/IModPlugin;")
                )
        );
        assertFalse(findOptionalModViolations(List.of(crossModCreateImpl)).isEmpty(),
                "Expected isolated CreateContraptionCompat referencing unrelated optional mod JEI to be flagged");
    }

    @Test
    void testIsolatedImplBoundaryDetectsDirectReferenceFromNonCompatEntry() {
        CompiledClass leakingMainEntry = new CompiledClass(
                "net/larsmans/infinitybuttons/InfinityButtons",
                new ConstantPoolSnapshot(
                        List.of("net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat"),
                        List.of("()Lnet/larsmans/infinitybuttons/compat/create/CreateContraptionCompat;")
                )
        );
        List<String> mainViolations = findIsolatedImplBoundaryViolations(List.of(leakingMainEntry));
        assertFalse(mainViolations.isEmpty(),
                "Expected direct reference from InfinityButtons to CreateContraptionCompat to be flagged");
        assertTrue(mainViolations.get(0).contains("net.larsmans.infinitybuttons.InfinityButtons"),
                "Expected boundary violation to report InfinityButtons, got: " + mainViolations);

        CompiledClass leakingClientEntry = new CompiledClass(
                "net/larsmans/infinitybuttons/InfinityButtonsClient",
                new ConstantPoolSnapshot(
                        List.of(),
                        List.of("(Lnet/larsmans/infinitybuttons/compat/sable/SableCompatImpl;)V")
                )
        );
        List<String> clientViolations = findIsolatedImplBoundaryViolations(List.of(leakingClientEntry));
        assertFalse(clientViolations.isEmpty(),
                "Expected direct descriptor reference from InfinityButtonsClient to SableCompatImpl to be flagged");

        CompiledClass leakingCompatCaller = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/bop/BopCompat",
                new ConstantPoolSnapshot(
                        List.of("net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat"),
                        List.of("net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat")
                )
        );
        assertFalse(findIsolatedImplBoundaryViolations(List.of(leakingCompatCaller)).isEmpty(),
                "Expected non-bridge compat class referencing CreateContraptionCompat to be flagged");

        CompiledClass allowedBridge = new CompiledClass(
                "net/larsmans/infinitybuttons/compat/create/CreateCompat",
                new ConstantPoolSnapshot(
                        List.of("net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat"),
                        List.of("net/larsmans/infinitybuttons/compat/create/CreateContraptionCompat")
                )
        );
        assertTrue(findIsolatedImplBoundaryViolations(List.of(allowedBridge)).isEmpty(),
                "Expected guarded CreateCompat bridge referencing CreateContraptionCompat to remain allowed");
    }

    @Test
    void testModLoadedConditionRejectsMissingFabricOrNeoForgeConditions() {
        Path fakeFile = Path.of("data/infinitybuttons/recipe/fixture_compat_button.json");

        JsonObject missingFabric = JsonParser.parseString("""
                {
                  "neoforge:conditions": [
                    { "type": "neoforge:mod_loaded", "modid": "create" }
                  ]
                }
                """).getAsJsonObject();
        List<String> missingFabricFailures = new ArrayList<>();
        checkModLoadedCondition(fakeFile, missingFabric, "create", missingFabricFailures);
        assertFalse(missingFabricFailures.isEmpty(),
                "Expected missing fabric:load_conditions to be reported as a failure");
        assertTrue(missingFabricFailures.stream().anyMatch(msg -> msg.contains("fabric:load_conditions")),
                "Expected failure message to mention fabric:load_conditions, got: " + missingFabricFailures);

        JsonObject missingNeoForge = JsonParser.parseString("""
                {
                  "fabric:load_conditions": [
                    { "condition": "fabric:all_mods_loaded", "values": ["create"] }
                  ]
                }
                """).getAsJsonObject();
        List<String> missingNeoForgeFailures = new ArrayList<>();
        checkModLoadedCondition(fakeFile, missingNeoForge, "create", missingNeoForgeFailures);
        assertFalse(missingNeoForgeFailures.isEmpty(),
                "Expected missing neoforge:conditions to be reported as a failure");
        assertTrue(missingNeoForgeFailures.stream().anyMatch(msg -> msg.contains("neoforge:conditions")),
                "Expected failure message to mention neoforge:conditions, got: " + missingNeoForgeFailures);
    }

    private static List<String> findOptionalModViolations(List<CompiledClass> compiledClasses) {
        List<String> violations = new ArrayList<>();
        for (CompiledClass compiledClass : compiledClasses) {
            String internalName = compiledClass.internalName();
            String outerInternalName = compiledClass.outerInternalName();
            boolean isolatedOptionalApiImpl = ISOLATED_OPTIONAL_API_IMPL_CLASSES.contains(outerInternalName);

            for (Map.Entry<String, String> entry : OPTIONAL_MOD_INTERNAL_PREFIX_TO_COMPAT_PACKAGE.entrySet()) {
                String optionalModPrefix = entry.getKey();
                String allowedCompatPackage = entry.getValue();
                if (isolatedOptionalApiImpl && internalName.startsWith(allowedCompatPackage)) {
                    continue;
                }
                List<String> matches = compiledClass.constantPool().findPackageReferences(optionalModPrefix);
                if (!matches.isEmpty()) {
                    violations.add(compiledClass.binaryName() + " references optional mod '" + optionalModPrefix
                            + "' outside isolated compat implementation: " + matches);
                }
            }
        }
        return violations;
    }

    private static List<String> findIsolatedImplBoundaryViolations(List<CompiledClass> compiledClasses) {
        List<String> violations = new ArrayList<>();
        for (CompiledClass compiledClass : compiledClasses) {
            String internalName = compiledClass.internalName();
            String outerInternalName = compiledClass.outerInternalName();
            if (ISOLATED_OPTIONAL_API_IMPL_CLASSES.contains(outerInternalName)) {
                continue;
            }
            Set<String> allowedTargets = internalName.startsWith(COMPAT_PACKAGE_PREFIX)
                    ? ISOLATED_IMPL_GUARDED_BRIDGES.getOrDefault(outerInternalName, Set.of())
                    : Set.of();

            Set<String> referencedOuterClasses = compiledClass.constantPool().findModOuterClassReferences();
            List<String> disallowedRefs = new ArrayList<>();
            for (String referenced : referencedOuterClasses) {
                if (ISOLATED_OPTIONAL_API_IMPL_CLASSES.contains(referenced) && !allowedTargets.contains(referenced)) {
                    disallowedRefs.add(referenced);
                }
            }
            if (!disallowedRefs.isEmpty()) {
                violations.add(compiledClass.binaryName()
                        + " directly references isolated optional API implementation(s) without guarded bridge: "
                        + disallowedRefs);
            }
        }
        return violations;
    }

    private static void verifyDatapackConditions(Path dataRoot, Set<String> ids, String expectedModId, List<String> failures) throws IOException {
        verifyDatapackConditions(dataRoot, ids, "", expectedModId, failures);
    }

    private static void verifyDatapackConditions(
            Path dataRoot,
            Set<String> ids,
            String recipeSubdirPrefix,
            String expectedModId,
            List<String> failures
    ) throws IOException {
        for (String id : ids) {
            checkModLoadedCondition(dataRoot.resolve("recipe/" + recipeSubdirPrefix + id + ".json"), expectedModId, failures);
            checkModLoadedCondition(dataRoot.resolve("advancement/recipe/redstone/" + id + ".json"), expectedModId, failures);
            checkModLoadedCondition(dataRoot.resolve("loot_table/blocks/" + id + ".json"), expectedModId, failures);
        }
    }

    private static void checkModLoadedCondition(Path file, String expectedModId, List<String> failures) throws IOException {
        if (!Files.isRegularFile(file)) {
            failures.add("Missing conditional datapack file: " + file);
            return;
        }
        checkModLoadedCondition(file, parseJsonObject(file), expectedModId, failures);
    }

    private static void checkModLoadedCondition(Path file, JsonObject root, String expectedModId, List<String> failures) {
        checkNeoForgeModLoadedCondition(file, root, expectedModId, failures);
        checkFabricModLoadedCondition(file, root, expectedModId, failures);
    }

    private static void checkNeoForgeModLoadedCondition(Path file, JsonObject root, String expectedModId, List<String> failures) {
        if (!root.has("neoforge:conditions") || !root.get("neoforge:conditions").isJsonArray()) {
            failures.add("Missing neoforge:conditions array in " + file);
            return;
        }
        JsonArray conditions = root.getAsJsonArray("neoforge:conditions");
        boolean found = false;
        for (JsonElement element : conditions) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject cond = element.getAsJsonObject();
            if (cond.has("type")
                    && cond.get("type").isJsonPrimitive()
                    && "neoforge:mod_loaded".equals(cond.get("type").getAsString())
                    && cond.has("modid")
                    && cond.get("modid").isJsonPrimitive()
                    && expectedModId.equals(cond.get("modid").getAsString())) {
                found = true;
                break;
            }
        }
        if (!found) {
            failures.add("Expected neoforge:mod_loaded condition for '" + expectedModId + "' in " + file);
        }
    }

    private static void checkFabricModLoadedCondition(Path file, JsonObject root, String expectedModId, List<String> failures) {
        if (!root.has("fabric:load_conditions") || !root.get("fabric:load_conditions").isJsonArray()) {
            failures.add("Missing fabric:load_conditions array in " + file);
            return;
        }
        JsonArray conditions = root.getAsJsonArray("fabric:load_conditions");
        boolean found = false;
        for (JsonElement element : conditions) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject cond = element.getAsJsonObject();
            if (cond.has("condition")
                    && cond.get("condition").isJsonPrimitive()
                    && "fabric:all_mods_loaded".equals(cond.get("condition").getAsString())
                    && cond.has("values")
                    && cond.get("values").isJsonArray()) {
                for (JsonElement value : cond.getAsJsonArray("values")) {
                    if (value.isJsonPrimitive() && expectedModId.equals(value.getAsString())) {
                        found = true;
                        break;
                    }
                }
            }
            if (found) {
                break;
            }
        }
        if (!found) {
            failures.add("Expected fabric:all_mods_loaded condition for '" + expectedModId + "' in " + file);
        }
    }

    private static Set<String> blockPaths(Iterable<? extends RegistryEntry<? extends Block>> holders) {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Block> holder : holders) {
            paths.add(holder.getId().getPath());
        }
        return paths;
    }

    private static Set<String> itemPaths(Iterable<? extends RegistryEntry<? extends Item>> holders) {
        Set<String> paths = new TreeSet<>();
        for (RegistryEntry<? extends Item> holder : holders) {
            paths.add(holder.getId().getPath());
        }
        return paths;
    }

    private static JsonObject parseJsonObject(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static Path findRepositoryRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isDirectory(current.resolve("src/main/resources/data/infinitybuttons"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root");
    }
}
