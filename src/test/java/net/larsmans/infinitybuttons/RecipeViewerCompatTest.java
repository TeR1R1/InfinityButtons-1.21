package net.larsmans.infinitybuttons;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
//?}
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class RecipeViewerCompatTest {

    private static Path resolveResourcesRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources from " + Path.of("").toAbsolutePath());
    }

    @Test
    void testAllItemTagsHaveMatchingEmiTagIconModels() throws IOException {
        Path resourcesRoot = resolveResourcesRoot();
        Path itemTagsDir = resourcesRoot.resolve("data/infinitybuttons/tags/item");
        Path emiModelsDir = resourcesRoot.resolve("assets/emi/models/item/tags/infinitybuttons");

        Set<String> itemTagFiles;
        try (Stream<Path> stream = Files.list(itemTagsDir)) {
            itemTagFiles = stream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .collect(Collectors.toSet());
        }

        Set<String> emiModelFiles;
        try (Stream<Path> stream = Files.list(emiModelsDir)) {
            emiModelFiles = stream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .collect(Collectors.toSet());
        }

        assertEquals(15, itemTagFiles.size(), "Expected 15 item tags in data/infinitybuttons/tags/item/");
        assertEquals(itemTagFiles, emiModelFiles, "Every item tag must have a 1:1 matching EMI tag icon model");

        Path stoneLargeButtonsModel = emiModelsDir.resolve("stone_large_buttons.json");
        JsonObject stoneLargeJson = readJsonObject(stoneLargeButtonsModel);
        assertEquals("infinitybuttons:item/stone_large_button", stoneLargeJson.get("parent").getAsString());

        for (String fileName : emiModelFiles) {
            JsonObject modelJson = readJsonObject(emiModelsDir.resolve(fileName));
            JsonElement parent = modelJson.get("parent");
            assertNotNull(parent, "EMI tag icon model must define a parent: " + fileName);
            assertFalse(parent.getAsString().isBlank(), "EMI tag icon model parent must not be blank: " + fileName);
        }
    }

    @Test
    void testEmiInfoRecipeDeduplicationWhenJeiLoaded() {
        assertTrue(RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes(false),
                "EMI should register info recipes when JEI is not loaded");
        assertFalse(RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes(true),
                "EMI must skip info recipes when JEI is loaded to prevent duplicates");
        assertTrue(RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes(),
                "In test runtime without JEI, EMI info recipes should be enabled");
    }

    @Test
    void testAllInfoTranslationKeysExistInAllLocales() throws IOException {
        Path resourcesRoot = resolveResourcesRoot();
        Map<String, JsonObject> locales = LocalizationParityTest.loadAllLocaleFiles(
                resourcesRoot.resolve("assets/infinitybuttons/lang"));
        assertTrue(locales.containsKey("en_us.json"), "Expected en_us.json to exist");
        assertTrue(locales.containsKey("zh_cn.json"), "Expected zh_cn.json to exist");

        List<String> keys = RecipeViewerInfoHelper.getAllTranslationKeys();
        assertFalse(keys.isEmpty(), "Expected info translation keys to be defined");

        for (Map.Entry<String, JsonObject> localeEntry : locales.entrySet()) {
            String localeFile = localeEntry.getKey();
            JsonObject localeJson = localeEntry.getValue();
            for (String key : keys) {
                assertTrue(localeJson.has(key), "Missing key in " + localeFile + ": " + key);
                assertTrue(localeJson.get(key).isJsonPrimitive() && localeJson.get(key).getAsJsonPrimitive().isString(),
                        "Non-string translation in " + localeFile + ": " + key);
                assertFalse(localeJson.get(key).getAsString().isBlank(),
                        "Blank translation in " + localeFile + ": " + key);
            }
        }
    }

    @Test
    void testCollectBlocksMatchingFiltersNamespaceAndDeduplicatesItems() {
        Block coreSecret = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get();
        Block createSecret = constructTestBlock(CreateBlocks.CUT_ANDESITE_BRICK_SECRET_BUTTON::createUnregisteredInstance);
        Block bopSecret = constructTestBlock(BopBlocks.BRIMSTONE_BRICK_SECRET_BUTTON::createUnregisteredInstance);
        Block suppSecret = constructTestBlock(SupplementariesBlocks.CHECKER_BLOCK_SECRET_BUTTON::createUnregisteredInstance);
        Block suppFaucet = constructTestBlock(SupplementariesBlocks.FAUCET_BUTTON::createUnregisteredInstance);
        Block suppCrank = constructTestBlock(SupplementariesBlocks.CRANK_BUTTON::createUnregisteredInstance);
        Block suppHourglass = constructTestBlock(SupplementariesBlocks.HOURGLASS_BUTTON::createUnregisteredInstance);
        Block afServiceBell = constructTestBlock(AnotherFurnitureBlocks.SERVICE_BELL_BUTTON::createUnregisteredInstance);
        Block fdSecret = constructTestBlock(FarmersDelightBlocks.TATAMI_SECRET_BUTTON::createUnregisteredInstance);
        Block fdKitchen = constructTestBlock(FarmersDelightBlocks.CUTTING_BOARD_BUTTON::createUnregisteredInstance);
        Block handcraftedSecret = constructTestBlock(HandcraftedBlocks.OVEN_SECRET_BUTTON::createUnregisteredInstance);
        Block mndSecret = constructTestBlock(MyNethersDelightBlocks.NETHER_STOVE_SECRET_BUTTON::createUnregisteredInstance);
        Block tomsSecret = constructTestBlock(TomsStorageBlocks.TOMS_STORAGE_TERMINAL_BUTTON::createUnregisteredInstance);
        Block lootrSecret = constructTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON::createUnregisteredInstance);
        Block mcwLightsSecret = constructTestBlock(McwLightsBlocks.MCWLIGHTS_WHITE_LAMP_SECRET_BUTTON::createUnregisteredInstance);
        Block galosphereSecret = constructTestBlock(GalosphereBlocks.GALOSPHERE_BURROW_ANCHOR_SECRET_BUTTON::createUnregisteredInstance);
        Block cobblemonSecret = constructTestBlock(CobblemonBlocks.COBBLEMON_HEALING_MACHINE_SECRET_BUTTON::createUnregisteredInstance);
        Block vinerySecret = constructTestBlock(VineryBlocks.VINERY_WINE_BOX_SECRET_BUTTON::createUnregisteredInstance);
        Block adAstraSecret = constructTestBlock(AdAstraBlocks.CHISELED_MOON_STONE_BRICK_SECRET_BUTTON::createUnregisteredInstance);
        Block eternalStarlightSecret = constructTestBlock(
                EternalStarlightBlocks.CHISELED_GRIMSTONE_SECRET_BUTTON::createUnregisteredInstance);
        Block regionsUnexploredSecret = constructTestBlock(
                RegionsUnexploredBlocks.ALPHA_PLANK_SECRET_BUTTON::createUnregisteredInstance);
        Block bwgSecret = constructTestBlock(
                BwgBlocks.CHISELED_DACITE_BRICK_SECRET_BUTTON::createUnregisteredInstance);
        Block bumblezoneSecret = constructTestBlock(
                BumblezoneBlocks.ANCIENT_WAX_BRICKS_SECRET_BUTTON::createUnregisteredInstance);
        Block cfbSecret = constructTestBlock(
                CookingForBlockheadsBlocks.CFB_TOASTER_SECRET_BUTTON::createUnregisteredInstance);
        Block mcwFurnituresSecret = constructTestBlock(
                McwFurnituresBlocks.MCWFURNITURES_OAK_KITCHEN_SINK_SECRET_BUTTON::createUnregisteredInstance);
        Block storageDrawersSecret = constructTestBlock(
                StorageDrawersBlocks.STORAGEDRAWERS_CONTROLLER_SECRET_BUTTON::createUnregisteredInstance);
        Block fishOfThievesSecret = constructTestBlock(
                FishOfThievesBlocks.FISHOFTHIEVES_OAK_FISH_PLAQUE_SECRET_BUTTON::createUnregisteredInstance);
        Block pfmSecret = constructTestBlock(
                PfmCompatBlocks.PFM_IRON_MICROWAVE_SECRET_BUTTON::createUnregisteredInstance);
        Block tanSecret = constructTestBlock(
                ToughAsNailsCompatBlocks.TAN_THERMOREGULATOR_SECRET_BUTTON::createUnregisteredInstance);
        Block foreignSecret = constructTestBlock(InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON::createUnregisteredInstance);
        Block airItemSecret = constructTestBlock(InfinityButtonsBlocks.BRICK_SECRET_BUTTON::createUnregisteredInstance);

        Map<Block, ResourceLocation> ids = new LinkedHashMap<>();
        Map<Block, Item> items = new LinkedHashMap<>();
        ids.put(Blocks.STONE, ResourceLocation.withDefaultNamespace("stone"));
        items.put(Blocks.STONE, Items.STONE);

        ids.put(coreSecret, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "bookshelf_secret_button"));
        items.put(coreSecret, Items.BOOKSHELF);
        ids.put(createSecret, CreateBlocks.CUT_ANDESITE_BRICK_SECRET_BUTTON.getId());
        items.put(createSecret, Items.ANDESITE);
        ids.put(bopSecret, BopBlocks.BRIMSTONE_BRICK_SECRET_BUTTON.getId());
        items.put(bopSecret, Items.SPRUCE_PLANKS);
        ids.put(suppSecret, SupplementariesBlocks.CHECKER_BLOCK_SECRET_BUTTON.getId());
        items.put(suppSecret, Items.DEEPSLATE_TILES);
        ids.put(suppFaucet, SupplementariesBlocks.FAUCET_BUTTON.getId());
        items.put(suppFaucet, Items.IRON_INGOT);
        ids.put(suppCrank, SupplementariesBlocks.CRANK_BUTTON.getId());
        items.put(suppCrank, Items.LEVER);
        ids.put(suppHourglass, SupplementariesBlocks.HOURGLASS_BUTTON.getId());
        items.put(suppHourglass, Items.SAND);
        ids.put(afServiceBell, AnotherFurnitureBlocks.SERVICE_BELL_BUTTON.getId());
        items.put(afServiceBell, Items.BELL);
        ids.put(fdSecret, FarmersDelightBlocks.TATAMI_SECRET_BUTTON.getId());
        items.put(fdSecret, Items.HAY_BLOCK);
        ids.put(fdKitchen, FarmersDelightBlocks.CUTTING_BOARD_BUTTON.getId());
        items.put(fdKitchen, Items.OAK_SLAB);
        ids.put(handcraftedSecret, HandcraftedBlocks.OVEN_SECRET_BUTTON.getId());
        items.put(handcraftedSecret, Items.BRICKS);
        ids.put(mndSecret, MyNethersDelightBlocks.NETHER_STOVE_SECRET_BUTTON.getId());
        items.put(mndSecret, Items.NETHER_BRICKS);
        ids.put(tomsSecret, TomsStorageBlocks.TOMS_STORAGE_TERMINAL_BUTTON.getId());
        items.put(tomsSecret, Items.CHEST);
        ids.put(lootrSecret, LootrBlocks.LOOTR_TROPHY_BUTTON.getId());
        items.put(lootrSecret, Items.GOLD_BLOCK);
        ids.put(mcwLightsSecret, McwLightsBlocks.MCWLIGHTS_WHITE_LAMP_SECRET_BUTTON.getId());
        items.put(mcwLightsSecret, Items.REDSTONE_LAMP);
        ids.put(galosphereSecret, GalosphereBlocks.GALOSPHERE_BURROW_ANCHOR_SECRET_BUTTON.getId());
        items.put(galosphereSecret, Items.AMETHYST_BLOCK);
        ids.put(cobblemonSecret, CobblemonBlocks.COBBLEMON_HEALING_MACHINE_SECRET_BUTTON.getId());
        items.put(cobblemonSecret, Items.ENDER_PEARL);
        ids.put(vinerySecret, VineryBlocks.VINERY_WINE_BOX_SECRET_BUTTON.getId());
        items.put(vinerySecret, Items.SWEET_BERRIES);
        ids.put(adAstraSecret, AdAstraBlocks.CHISELED_MOON_STONE_BRICK_SECRET_BUTTON.getId());
        items.put(adAstraSecret, Items.END_STONE_BRICKS);
        ids.put(eternalStarlightSecret, EternalStarlightBlocks.CHISELED_GRIMSTONE_SECRET_BUTTON.getId());
        items.put(eternalStarlightSecret, Items.DEEPSLATE_BRICKS);
        ids.put(regionsUnexploredSecret, RegionsUnexploredBlocks.ALPHA_PLANK_SECRET_BUTTON.getId());
        items.put(regionsUnexploredSecret, Items.BIRCH_PLANKS);
        ids.put(bwgSecret, BwgBlocks.CHISELED_DACITE_BRICK_SECRET_BUTTON.getId());
        items.put(bwgSecret, Items.CHISELED_STONE_BRICKS);
        ids.put(bumblezoneSecret, BumblezoneBlocks.ANCIENT_WAX_BRICKS_SECRET_BUTTON.getId());
        items.put(bumblezoneSecret, Items.HONEYCOMB_BLOCK);
        ids.put(cfbSecret, CookingForBlockheadsBlocks.CFB_TOASTER_SECRET_BUTTON.getId());
        items.put(cfbSecret, Items.BREAD);
        ids.put(mcwFurnituresSecret, McwFurnituresBlocks.MCWFURNITURES_OAK_KITCHEN_SINK_SECRET_BUTTON.getId());
        items.put(mcwFurnituresSecret, Items.BARREL);
        ids.put(storageDrawersSecret, StorageDrawersBlocks.STORAGEDRAWERS_CONTROLLER_SECRET_BUTTON.getId());
        items.put(storageDrawersSecret, Items.TRAPPED_CHEST);
        ids.put(fishOfThievesSecret, FishOfThievesBlocks.FISHOFTHIEVES_OAK_FISH_PLAQUE_SECRET_BUTTON.getId());
        items.put(fishOfThievesSecret, Items.COD);
        ids.put(pfmSecret, PfmCompatBlocks.PFM_IRON_MICROWAVE_SECRET_BUTTON.getId());
        items.put(pfmSecret, Items.BLAST_FURNACE);
        ids.put(tanSecret, ToughAsNailsCompatBlocks.TAN_THERMOREGULATOR_SECRET_BUTTON.getId());
        items.put(tanSecret, Items.WATER_BUCKET);

        //? if neoforge {
        Block tfSecret = constructTestBlock(TwilightForestBlocks.MAZESTONE_BRICK_SECRET_BUTTON::createUnregisteredInstance);
        ids.put(tfSecret, TwilightForestBlocks.MAZESTONE_BRICK_SECRET_BUTTON.getId());
        items.put(tfSecret, Items.STONE_BRICKS);
        //?}

        ids.put(foreignSecret, ResourceLocation.fromNamespaceAndPath("other_mod", "oak_plank_secret_button"));
        items.put(foreignSecret, Items.OAK_PLANKS);
        ids.put(airItemSecret, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "air_item_secret_button"));
        items.put(airItemSecret, Items.AIR);

        List<ItemStack> secretStacks = RecipeViewerInfoHelper.collectBlocksMatching(
                ids.keySet(),
                ids::get,
                items::get,
                RecipeViewerInfoHelper::isSecretButtonInfoBlock
        );

        //? if neoforge {
        assertEquals(30, secretStacks.size(),
                "Expected core + all compat secret/kitchen/mechanism buttons, excluding foreign namespace and AIR items");
        //?} else {
        /*assertEquals(29, secretStacks.size(),
                "Expected core + all Fabric compat secret/kitchen/mechanism buttons, excluding foreign namespace and AIR items");
        *///?}
        List<Item> collectedItems = secretStacks.stream().map(ItemStack::getItem).toList();
        assertTrue(collectedItems.contains(Items.WATER_BUCKET),
                "Tough As Nails thermoregulator secret button must be included");
        assertTrue(collectedItems.contains(Items.BLAST_FURNACE),
                "PFM iron microwave secret button must be included");
        assertTrue(collectedItems.contains(Items.COD),
                "Fish of Thieves oak fish plaque secret button must be included");
        assertTrue(collectedItems.contains(Items.TRAPPED_CHEST),
                "Storage Drawers controller secret button must be included");
        assertTrue(collectedItems.contains(Items.BARREL),
                "Macaw's Furniture oak kitchen sink secret button must be included");
        assertTrue(collectedItems.contains(Items.BREAD),
                "Cooking for Blockheads toaster secret button must be included");
        assertTrue(collectedItems.contains(Items.HONEYCOMB_BLOCK),
                "Bumblezone ancient wax bricks secret button must be included");
        assertTrue(collectedItems.contains(Items.CHISELED_STONE_BRICKS),
                "BWG chiseled dacite brick secret button must be included");
        assertTrue(collectedItems.contains(Items.BIRCH_PLANKS),
                "Regions Unexplored alpha plank secret button must be included");
        assertTrue(collectedItems.contains(Items.DEEPSLATE_BRICKS),
                "Eternal Starlight grimstone secret button must be included");
        assertTrue(collectedItems.contains(Items.END_STONE_BRICKS), "Ad Astra moon stone brick secret button must be included");
        assertTrue(collectedItems.contains(Items.SWEET_BERRIES), "Vinery wine box secret button must be included");
        assertTrue(collectedItems.contains(Items.ENDER_PEARL), "Cobblemon healing machine secret button must be included");
        assertTrue(collectedItems.contains(Items.AMETHYST_BLOCK), "Galosphere burrow anchor secret button must be included");
        assertTrue(collectedItems.contains(Items.REDSTONE_LAMP), "McwLights white lamp secret button must be included");
        assertTrue(collectedItems.contains(Items.GOLD_BLOCK), "Lootr trophy button must be included");
        assertTrue(collectedItems.contains(Items.CHEST), "Tom's Simple Storage terminal button must be included");
        assertTrue(collectedItems.contains(Items.IRON_INGOT), "Supplementaries FaucetButton must be included");
        assertTrue(collectedItems.contains(Items.LEVER), "Supplementaries CrankButton must be included");
        assertTrue(collectedItems.contains(Items.SAND), "Supplementaries HourglassButton must be included");
        assertTrue(collectedItems.contains(Items.BELL), "Another Furniture ServiceBellButton must be included");
        assertFalse(collectedItems.contains(Items.OAK_PLANKS), "Foreign namespace block must be excluded");
        assertFalse(collectedItems.contains(Items.AIR), "Items.AIR must be excluded");
    }

    @Test
    void testSecretButtonInfoBlockMatchesDisguiseHelperCategory() {
        List<Block> secretBlocks = List.of(
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get(),
                constructTestBlock(CreateBlocks.CUT_ANDESITE_BRICK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FarmersDelightBlocks.CUTTING_BOARD_BUTTON::createUnregisteredInstance),
                constructTestBlock(SupplementariesBlocks.FAUCET_BUTTON::createUnregisteredInstance),
                constructTestBlock(SupplementariesBlocks.CRANK_BUTTON::createUnregisteredInstance),
                constructTestBlock(SupplementariesBlocks.HOURGLASS_BUTTON::createUnregisteredInstance),
                constructTestBlock(AnotherFurnitureBlocks.SERVICE_BELL_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_WHITE_LAMP_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(GalosphereBlocks.GALOSPHERE_BURROW_ANCHOR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CobblemonBlocks.COBBLEMON_HEALING_MACHINE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(VineryBlocks.VINERY_WINE_BOX_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(AdAstraBlocks.CHISELED_MOON_STONE_BRICK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(EternalStarlightBlocks.CHISELED_GRIMSTONE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(RegionsUnexploredBlocks.ALPHA_PLANK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BwgBlocks.BLUE_ENCHANTED_BOOKSHELF_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BumblezoneBlocks.ANCIENT_WAX_BRICKS_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_TOASTER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_KITCHEN_SINK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_CONTROLLER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_OAK_FISH_PLAQUE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_IRON_MICROWAVE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(ToughAsNailsCompatBlocks.TAN_THERMOREGULATOR_SECRET_BUTTON::createUnregisteredInstance)
        );
        for (Block block : secretBlocks) {
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block),
                    "Expected SECRET_BUTTON category for " + block.getClass().getSimpleName());
            assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block),
                    "Expected RecipeViewerInfoHelper.isSecretButtonInfoBlock to be true for " + block.getClass().getSimpleName());
        }

        List<Block> nonSecretBlocks = List.of(
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get(),
                InfinityButtonsBlocks.TORCH_BUTTON.get(),
                InfinityButtonsBlocks.LANTERN_BUTTON.get(),
                Blocks.STONE
        );
        for (Block block : nonSecretBlocks) {
            assertEquals(
                    DisguiseHelper.getCategory(block) == DisguiseHelper.Category.SECRET_BUTTON,
                    RecipeViewerInfoHelper.isSecretButtonInfoBlock(block),
                    "isSecretButtonInfoBlock must agree with DisguiseHelper.getCategory for " + block.getClass().getSimpleName()
            );
            assertFalse(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block));
        }
        assertFalse(RecipeViewerInfoHelper.isSecretButtonInfoBlock(null));
    }

    @Test
    void testTorchButtonsAutoDiscoveryAndDeduplicationIncludesPowderyTorches() {
        Block standingTorch = InfinityButtonsBlocks.TORCH_BUTTON.get();
        Block wallTorch = InfinityButtonsBlocks.WALL_TORCH_BUTTON.get();
        Block standingLever = InfinityButtonsBlocks.TORCH_LEVER.get();
        Block wallLever = InfinityButtonsBlocks.WALL_TORCH_LEVER.get();
        Block standingSoul = InfinityButtonsBlocks.SOUL_TORCH_BUTTON.get();
        Block wallSoul = InfinityButtonsBlocks.SOUL_WALL_TORCH_BUTTON.get();
        Block standingSoulLever = InfinityButtonsBlocks.SOUL_TORCH_LEVER.get();
        Block wallSoulLever = InfinityButtonsBlocks.SOUL_WALL_TORCH_LEVER.get();
        Block standingRedstone = InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get();
        Block wallRedstone = InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get();
        Block standingRedstoneLever = InfinityButtonsBlocks.REDSTONE_TORCH_LEVER.get();
        Block wallRedstoneLever = InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get();

        Block powderyTorch = constructTestBlock(MyNethersDelightBlocks.POWDERY_TORCH_BUTTON::createUnregisteredInstance);
        Block powderyWallTorch = constructTestBlock(
                () -> new WallTorchButton(testTorchProperties("powdery_wall_torch_button"), ParticleTypes.FLAME, false)
        );
        Block powderyLever = constructTestBlock(MyNethersDelightBlocks.POWDERY_TORCH_LEVER::createUnregisteredInstance);
        Block powderyWallLever = constructTestBlock(
                () -> new WallTorchButton(testTorchProperties("powdery_wall_torch_lever"), ParticleTypes.FLAME, true)
        );

        Map<Block, ResourceLocation> ids = new LinkedHashMap<>();
        Map<Block, Item> items = new LinkedHashMap<>();
        registerTorchPair(ids, items, standingTorch, wallTorch, "torch_button", Items.TORCH);
        registerTorchPair(ids, items, standingLever, wallLever, "torch_lever", Items.LEVER);
        registerTorchPair(ids, items, standingSoul, wallSoul, "soul_torch_button", Items.SOUL_TORCH);
        registerTorchPair(ids, items, standingSoulLever, wallSoulLever, "soul_torch_lever", Items.SOUL_LANTERN);
        registerTorchPair(ids, items, standingRedstone, wallRedstone, "redstone_torch_button", Items.REDSTONE_TORCH);
        registerTorchPair(ids, items, standingRedstoneLever, wallRedstoneLever, "redstone_torch_lever", Items.REDSTONE);
        registerTorchPair(ids, items, powderyTorch, powderyWallTorch, "powdery_torch_button", Items.GUNPOWDER);
        registerTorchPair(ids, items, powderyLever, powderyWallLever, "powdery_torch_lever", Items.BLAZE_POWDER);

        List<ItemStack> torchStacks = RecipeViewerInfoHelper.collectBlocksMatching(
                ids.keySet(),
                ids::get,
                items::get,
                RecipeViewerInfoHelper::isTorchButtonInfoBlock
        );

        assertEquals(8, torchStacks.size(),
                "16 standing/wall torch blocks (6 core + 2 powdery pairs) must deduplicate to 8 unique items");
        List<Item> uniqueItems = new ArrayList<>();
        for (ItemStack stack : torchStacks) {
            assertFalse(uniqueItems.contains(stack.getItem()), "Duplicate torch item found: " + stack.getItem());
            uniqueItems.add(stack.getItem());
        }
        assertTrue(uniqueItems.contains(Items.GUNPOWDER), "Expected powdery_torch_button to be included");
        assertTrue(uniqueItems.contains(Items.BLAZE_POWDER), "Expected powdery_torch_lever to be included");

        //? if neoforge {
        RecipeViewerInfoHelper.InfoEntry torchEntry = RecipeViewerInfoHelper.getInfoEntries().stream()
                .filter(entry -> "torch_buttons".equals(entry.id()))
                .findFirst()
                .orElseThrow();
        assertEquals(6, torchEntry.stacks().size(),
                "In NeoForge unit tests without My Nether's Delight, BuiltInRegistries scan must yield 6 unique core torch items");
        //?}
    }

    private static void registerTorchPair(
            Map<Block, ResourceLocation> ids,
            Map<Block, Item> items,
            Block standing,
            Block wall,
            String baseName,
            Item sharedItem
    ) {
        ids.put(standing, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, baseName));
        items.put(standing, sharedItem);
        ids.put(wall, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "wall_" + baseName));
        items.put(wall, sharedItem);
    }

    private static BlockBehaviour.Properties testTorchProperties(String path) {
        return TestBlockFactory.withTestId(IBRegistrationHelpers.torchProperties(14), path);
    }

    @Test
    void testClassloadingIsolationWithoutEmiOrJeiOnRuntimeClasspath() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.emi.emi.api.EmiPlugin"));
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("mezz.jei.api.IModPlugin"));

        assertNoRecipeViewerReferences(RecipeViewerInfoHelper.class);
        assertNoRecipeViewerReferences(InfinityButtons.class);
        assertNoRecipeViewerReferences(InfinityButtonsUtil.class);
    }

    private static void assertNoRecipeViewerReferences(Class<?> clazz) {
        for (Field field : clazz.getDeclaredFields()) {
            String typeName = field.getType().getName();
            assertFalse(typeName.startsWith("dev.emi.") || typeName.startsWith("mezz.jei."),
                    clazz.getSimpleName() + " field must not reference EMI/JEI types: " + field);
        }
        for (Method method : clazz.getDeclaredMethods()) {
            String returnType = method.getReturnType().getName();
            assertFalse(returnType.startsWith("dev.emi.") || returnType.startsWith("mezz.jei."),
                    clazz.getSimpleName() + " return type must not reference EMI/JEI types: " + method);
            for (Class<?> paramType : method.getParameterTypes()) {
                String paramName = paramType.getName();
                assertFalse(paramName.startsWith("dev.emi.") || paramName.startsWith("mezz.jei."),
                        clazz.getSimpleName() + " parameter type must not reference EMI/JEI types: " + method);
            }
        }
    }

    private static JsonObject readJsonObject(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
