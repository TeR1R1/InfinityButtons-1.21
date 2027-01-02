package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlockEntities;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraButtonBlockEntity;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraCompat;
import net.larsmans.infinitybuttons.compat.aether.AetherBlockEntities;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialBlockEntity;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.aether.AetherCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlockEntities;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureCompat;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyBlockEntity;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedBlockEntity;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneAnimatedButton;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlockEntities;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneCompat;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneItems;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsCompat;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsItems;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresCompat;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresItems;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersCompat;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersItems;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesCompat;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesItems;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodBlockEntity;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CopperRodButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.CrabEggSafeEmergencyButton;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlockEntities;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompat;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatItems;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompat;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatItems;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneBlockEntity;
import net.larsmans.infinitybuttons.compat.bwg.BwgArcaneButton;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlockEntities;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchCompat;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchItems;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterCompat;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterItems;
import net.larsmans.infinitybuttons.compat.bwg.BwgCompat;
import net.larsmans.infinitybuttons.compat.bwg.BwgItems;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntities;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlockEntity;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntities;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlockEntity;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightButton;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightCompat;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlockEntities;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureCompat;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalBlockEntity;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenBlockEntity;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedCompat;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedOvenSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.jade.JadeDisguiseHelper;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherStoveSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherTrophyButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeBlockEntity;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBiomeButton;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlockEntities;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredCompat;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredItems;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlockEntities;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageCompat;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageSecretButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrCompat;
import net.larsmans.infinitybuttons.compat.lootr.LootrSecretButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrTrophyButton;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsCompat;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereCompat;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonCompat;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonSecretButton;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryCompat;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlockEntities;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesCompat;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicBlockEntity;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if neoforge && >=1.21.5 {
/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
//? if neoforge && >=1.21.5 {
/*@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
*///?}
public final class CrossModCompatibilityGameTests {
    public static final String EXPECTED_COMPAT_MODS_PROPERTY = "infinitybuttons.expectedCompatMods";
    private static final Logger LOGGER = LoggerFactory.getLogger(CrossModCompatibilityGameTests.class);

    //? if neoforge && >=1.21.5 {
    /*private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
            GameTestRegistrarSupport.test(
                    "soft_dependency_helpers_work_without_optional_mods",
                    CrossModCompatibilityGameTests::softDependencyHelpersWorkWithoutOptionalMods
            ),
            GameTestRegistrarSupport.test(
                    "conditional_compat_blocks_and_recipes_match_loaded_mods",
                    CrossModCompatibilityGameTests::conditionalCompatBlocksAndRecipesMatchLoadedMods
            ),
            GameTestRegistrarSupport.test(
                    "core_buttons_work_alongside_optional_compat_mods",
                    CrossModCompatibilityGameTests::coreButtonsWorkAlongsideOptionalCompatMods
            ),
            GameTestRegistrarSupport.test(
                    "immersive_compat_buttons_shapes_signals_and_reset",
                    CrossModCompatibilityGameTests::immersiveCompatButtonsShapesSignalsAndReset
            ),
            GameTestRegistrarSupport.test(
                    "bop_fantasy_biome_buttons_behavior_and_lighting",
                    CrossModCompatibilityGameTests::bopFantasyBiomeButtonsBehaviorAndLighting
            ),
            GameTestRegistrarSupport.test(
                    "farmers_delight_kitchen_buttons_interact_signal_and_reset",
                    CrossModCompatibilityGameTests::farmersDelightKitchenButtonsInteractSignalAndReset
            ),
            GameTestRegistrarSupport.test(
                    "supplementaries_mechanism_buttons_interact_signal_and_reset",
                    CrossModCompatibilityGameTests::supplementariesMechanismButtonsInteractSignalAndReset
            ),
            GameTestRegistrarSupport.test(
                    "twilight_forest_buttons_behavior_lighting_and_reset",
                    CrossModCompatibilityGameTests::twilightForestButtonsBehaviorLightingAndReset
            ),
            GameTestRegistrarSupport.test(
                    "aether_celestial_buttons_behavior_lighting_and_reset",
                    CrossModCompatibilityGameTests::aetherCelestialButtonsBehaviorLightingAndReset
            ),
            GameTestRegistrarSupport.test(
                    "another_furniture_service_bell_button_interact_signal_and_reset",
                    CrossModCompatibilityGameTests::anotherFurnitureServiceBellButtonInteractSignalAndReset
            ),
            GameTestRegistrarSupport.test(
                    "deeper_darker_buttons_behavior_lighting_and_reset",
                    CrossModCompatibilityGameTests::deeperDarkerButtonsBehaviorLightingAndReset
            ),
            GameTestRegistrarSupport.test(
                    "exposure_lightroom_button_interact_lighting_and_reset",
                    CrossModCompatibilityGameTests::exposureLightroomButtonInteractLightingAndReset
            ),
            GameTestRegistrarSupport.test(
                    "waystones_runic_buttons_behavior_lighting_and_reset",
                    CrossModCompatibilityGameTests::waystonesRunicButtonsBehaviorLightingAndReset
            ),
            GameTestRegistrarSupport.test(
                    "toms_storage_secret_buttons_behavior_and_disguise",
                    CrossModCompatibilityGameTests::tomsStorageSecretButtonsBehaviorAndDisguise
            ),
            GameTestRegistrarSupport.test(
                    "lootr_secret_buttons_behavior_and_disguise",
                    CrossModCompatibilityGameTests::lootrSecretButtonsBehaviorAndDisguise
            ),
            GameTestRegistrarSupport.test(
                    "animated_compat_buttons_behavior_block_entity_and_reset",
                    CrossModCompatibilityGameTests::animatedCompatButtonsBehaviorBlockEntityAndReset
            ),
            GameTestRegistrarSupport.test(
                    "furniture_kitchen_secret_buttons_interact_signal_and_reset",
                    CrossModCompatibilityGameTests::furnitureKitchenSecretButtonsInteractSignalAndReset
            ),
            GameTestRegistrarSupport.test(
                    "storage_utility_compat_buttons_interact_signal_and_reset",
                    CrossModCompatibilityGameTests::storageUtilityCompatButtonsInteractSignalAndReset
            ),
            GameTestRegistrarSupport.test(
                    "themed_decor_secret_buttons_interact_signal_and_reset",
                    CrossModCompatibilityGameTests::themedDecorSecretButtonsInteractSignalAndReset
            )
    );
    *///?}

    private CrossModCompatibilityGameTests() {
    }

    //? if neoforge && >=1.21.5 {
    /*@SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        GameTestRegistrarSupport.registerGameTests(
                event,
                "cross_mod_compat",
                GameTestRegistrarSupport.DEFAULT_MAX_TICKS,
                TESTS
        );
    }
    *///?}

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void softDependencyHelpersWorkWithoutOptionalMods(GameTestHelper helper) {
        // SableCompat isolation
        BlockPos samplePos = helper.absolutePos(new BlockPos(1, 2, 1));
        Vec3 pointA = Vec3.atCenterOf(samplePos);
        Vec3 pointB = pointA.add(3.0, 4.0, 0.0);
        Vec3 projected = SableCompat.projectOutOfSubLevel(helper.getLevel(), pointA);
        Vec3 projectedBlock = SableCompat.projectBlockPos(helper.getLevel(), samplePos);
        double distance = SableCompat.distanceWithSubLevels(helper.getLevel(), pointA, pointB);
        if (projected == null || projectedBlock == null) {
            GameTestBlockSupport.fail(helper, "SableCompat returned null projected coordinates");
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded("sable")) {
            if (!projected.equals(pointA) || !projectedBlock.equals(pointA)) {
                GameTestBlockSupport.fail(helper, "Expected SableCompat identity fallback when sable is absent");
                return;
            }
            if (Math.abs(distance - 5.0) > 1.0e-6) {
                GameTestBlockSupport.fail(helper, "Expected SableCompat fallback distance 5.0, got " + distance);
                return;
            }
        }

        // JadeDisguiseHelper isolation
        BlockState secretState = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState();
        BlockState torchState = InfinityButtonsBlocks.TORCH_BUTTON.get().defaultBlockState();
        BlockState lanternState = InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState();

        if (JadeDisguiseHelper.getCategory(secretState.getBlock()) != JadeDisguiseHelper.Category.SECRET_BUTTON
                || JadeDisguiseHelper.getCategory(torchState.getBlock()) != JadeDisguiseHelper.Category.TORCH_BUTTON
                || JadeDisguiseHelper.getCategory(lanternState.getBlock()) != JadeDisguiseHelper.Category.LANTERN_BUTTON) {
            GameTestBlockSupport.fail(helper, "JadeDisguiseHelper returned unexpected categories");
            return;
        }
        BlockState secretDisguise = JadeDisguiseHelper.getDisguisedState(secretState, true, false);
        BlockState lanternDisguise = JadeDisguiseHelper.resolveDisguiseState(lanternState);
        if (secretDisguise == null || !secretDisguise.is(Blocks.BOOKSHELF)) {
            GameTestBlockSupport.fail(helper, "Expected BookshelfSecretButton Jade disguise to be Bookshelf, got " + secretDisguise);
            return;
        }
        if (lanternDisguise == null || !lanternDisguise.is(Blocks.LANTERN)
                || !lanternDisguise.getValue(LanternBlock.HANGING)) {
            GameTestBlockSupport.fail(helper, "Expected LanternButton Jade disguise to be hanging Lantern, got " + lanternDisguise);
            return;
        }
        if (JadeDisguiseHelper.getDisguisedState(secretState, false, false) != null) {
            GameTestBlockSupport.fail(helper, "Expected null Jade disguise when neither server nor client hides it");
            return;
        }
        // Ensure server config lookup executes cleanly without throwing
        JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.SECRET_BUTTON);

        // RecipeViewerInfoHelper isolation
        boolean jeiLoaded = IBServices.PLATFORM.isModLoaded(RecipeViewerInfoHelper.JEI_MOD_ID);
        if (RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes() != !jeiLoaded) {
            GameTestBlockSupport.fail(helper, "RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes() disagreed with JEI load state");
            return;
        }
        List<RecipeViewerInfoHelper.InfoEntry> infoEntries = RecipeViewerInfoHelper.getInfoEntries();
        if (infoEntries.isEmpty() || RecipeViewerInfoHelper.getAllTranslationKeys().isEmpty()) {
            GameTestBlockSupport.fail(helper, "Expected non-empty RecipeViewerInfoHelper entries and translation keys");
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void conditionalCompatBlocksAndRecipesMatchLoadedMods(GameTestHelper helper) {
        if (!assertAllExpectedCompatModsLoaded(helper)) {
            return;
        }
        RecipeManager recipeManager = helper.getLevel().getServer().getRecipeManager();

        if (!verifyConditionalCompatEntry(
                helper,
                recipeManager,
                CreateCompat.CREATE_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "cut_andesite_brick_secret_button")
        )) {
            return;
        }

        if (!verifyConditionalCompatEntry(
                helper,
                recipeManager,
                MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "hoglin_trophy_button")
        ) || !verifyConditionalCompatEntry(
                helper,
                recipeManager,
                MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "nether_stove_secret_button")
        )) {
            return;
        }
        boolean mndLoaded = IBServices.PLATFORM.isModLoaded(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID);
        ResourceLocation blazierButtonId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "blazier_button");
        if (BuiltInRegistries.BLOCK.containsKey(blazierButtonId) != mndLoaded) {
            GameTestBlockSupport.fail(helper, "Block " + blazierButtonId + " presence ("
                    + BuiltInRegistries.BLOCK.containsKey(blazierButtonId)
                    + ") did not match mod '" + MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID + "' loaded state (" + mndLoaded + ")");
            return;
        }
        boolean mndBlazierItemPresent = BuiltInRegistries.ITEM.containsKey(
                ResourceLocation.fromNamespaceAndPath(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID, "blazier")
        );
        if (hasRecipe(recipeManager, blazierButtonId) != (mndLoaded && mndBlazierItemPresent)) {
            GameTestBlockSupport.fail(helper, "Recipe " + blazierButtonId + " presence ("
                    + hasRecipe(recipeManager, blazierButtonId)
                    + ") did not match expected state (" + (mndLoaded && mndBlazierItemPresent) + ")");
            return;
        }

        if (!verifyConditionalCompatEntry(
                helper,
                recipeManager,
                HandcraftedCompat.HANDCRAFTED_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "bear_trophy_button")
        ) || !verifyConditionalCompatEntry(
                helper,
                recipeManager,
                HandcraftedCompat.HANDCRAFTED_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "berry_jam_jar_button")
        ) || !verifyConditionalCompatEntry(
                helper,
                recipeManager,
                HandcraftedCompat.HANDCRAFTED_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "oven_secret_button")
        )) {
            return;
        }

        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    BopCompat.BOP_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId())
            )) {
                return;
            }
        }

        //? if neoforge {
        for (String tfId : List.of(
                "carminite_reactor_button",
                "firefly_jar_button",
                "cicada_jar_button"
        )) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    TwilightForestCompat.TWILIGHT_FOREST_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, tfId)
            )) {
                return;
            }
        }
        //?}

        for (String suppId : List.of("faucet_button", "crank_button", "hourglass_button")) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    SupplementariesCompat.SUPPLEMENTARIES_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, suppId)
            )) {
                return;
            }
        }

        for (String fdId : List.of("tatami_secret_button", "cutting_board_button", "skillet_button", "cooking_pot_button")) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, fdId)
            )) {
                return;
            }
        }

        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    AetherCompat.AETHER_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId())
            )) {
                return;
            }
        }
        for (String aetherId : List.of(
                "carved_stone_secret_button",
                "angelic_stone_secret_button",
                "hellfire_stone_secret_button",
                "ambrosium_torch_button"
        )) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    AetherCompat.AETHER_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, aetherId)
            )) {
                return;
            }
        }
        boolean aetherLoaded = IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID);
        ResourceLocation ambrosiumWallId = ResourceLocation.fromNamespaceAndPath(
                InfinityButtons.MOD_ID,
                "ambrosium_wall_torch_button"
        );
        if (BuiltInRegistries.BLOCK.containsKey(ambrosiumWallId) != aetherLoaded) {
            GameTestBlockSupport.fail(helper, "Block " + ambrosiumWallId + " presence ("
                    + BuiltInRegistries.BLOCK.containsKey(ambrosiumWallId)
                    + ") did not match mod '" + AetherCompat.AETHER_MOD_ID + "' loaded state (" + aetherLoaded + ")");
            return;
        }

        if (!verifyConditionalCompatEntry(
                helper,
                recipeManager,
                AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "service_bell_button")
        )) {
            return;
        }

        for (TomsStorageSecretButton.Variant variant : TomsStorageSecretButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    TomsStorageCompat.TOMS_STORAGE_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId()),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/toms_storage/" + variant.blockId())
            )) {
                return;
            }
        }

        if (!verifyConditionalCompatEntry(
                helper,
                recipeManager,
                LootrCompat.LOOTR_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, LootrTrophyButton.BLOCK_ID),
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/lootr/" + LootrTrophyButton.BLOCK_ID)
        )) {
            return;
        }

        for (LootrSecretButton.Variant variant : LootrSecretButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    LootrCompat.LOOTR_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId()),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/lootr/" + variant.blockId())
            )) {
                return;
            }
        }

        for (McwLightsSecretButton.Variant variant : McwLightsSecretButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    McwLightsCompat.MCW_LIGHTS_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId()),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/mcwlights/" + variant.blockId())
            )) {
                return;
            }
        }

        for (GalosphereSecretButton.Variant variant : GalosphereSecretButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    GalosphereCompat.GALOSPHERE_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId()),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/galosphere/" + variant.blockId())
            )) {
                return;
            }
        }

        for (CobblemonSecretButton.Variant variant : CobblemonSecretButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    CobblemonCompat.COBBLEMON_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId()),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/cobblemon/" + variant.blockId())
            )) {
                return;
            }
        }

        for (VinerySecretButton.Variant variant : VinerySecretButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    VineryCompat.VINERY_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId()),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/vinery/" + variant.blockId())
            )) {
                return;
            }
        }

        for (var entry : AdAstraBlocks.BLOCKS.getEntries()) {
            String blockPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    AdAstraCompat.AD_ASTRA_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "compat/ad_astra/" + blockPath)
            )) {
                return;
            }
        }

        for (var entry : EternalStarlightItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/eternal_starlight/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : RegionsUnexploredItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/regions_unexplored/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : BwgItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    BwgCompat.BWG_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/biomeswevegone/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : BumblezoneItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    BumblezoneCompat.BUMBLEZONE_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/the_bumblezone/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : CookingForBlockheadsItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/cookingforblockheads/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : McwFurnituresItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    McwFurnituresCompat.MCW_FURNITURES_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/mcwfurnitures/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : StorageDrawersItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/storagedrawers/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : FishOfThievesItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/fishofthieves/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : PfmCompatItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    PfmCompat.PFM_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/pfm/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : ToughAsNailsCompatItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/toughasnails/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : MagnumTorchItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    MagnumTorchCompat.MAGNUM_TORCH_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/magnumtorch/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (var entry : TorchMasterItems.ITEMS.getEntries()) {
            String itemPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    TorchMasterCompat.TORCHMASTER_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/torchmaster/" + itemPath
                    )
            )) {
                return;
            }
        }

        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    DeeperDarkerCompat.DEEPER_DARKER_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId())
            )) {
                return;
            }
        }

        for (ExposureOpticalButton.Variant variant : ExposureOpticalButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    ExposureCompat.EXPOSURE_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId())
            )) {
                return;
            }
        }

        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    WaystonesCompat.WAYSTONES_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId())
            )) {
                return;
            }
        }

        for (var entry : FriendsAndFoesBlocks.BLOCKS.getEntries()) {
            String blockPath = entry.getId().getPath();
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID,
                    entry.getId(),
                    ResourceLocation.fromNamespaceAndPath(
                            InfinityButtons.MOD_ID,
                            "compat/friendsandfoes/" + blockPath
                    )
            )) {
                return;
            }
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void coreButtonsWorkAlongsideOptionalCompatMods(GameTestHelper helper) {
        if (!IBServices.PLATFORM.isModLoaded(InfinityButtons.MOD_ID)) {
            GameTestBlockSupport.fail(helper, "Expected platform mod loader to report infinitybuttons as loaded");
            return;
        }

        boolean jadeLoaded = IBServices.PLATFORM.isModLoaded("jade");
        boolean jeiLoaded = IBServices.PLATFORM.isModLoaded(RecipeViewerInfoHelper.JEI_MOD_ID);
        boolean emiLoaded = IBServices.PLATFORM.isModLoaded(RecipeViewerInfoHelper.EMI_MOD_ID);

        if (RecipeViewerInfoHelper.shouldRegisterEmiInfoRecipes() != !jeiLoaded) {
            GameTestBlockSupport.fail(helper, "Unexpected EMI info recipe toggle for jade=" + jadeLoaded
                    + ", jei=" + jeiLoaded + ", emi=" + emiLoaded);
            return;
        }

        // Verify placing and pressing a secret button works cleanly alongside any loaded compat mods
        BlockPos secretPos = new BlockPos(1, 2, 2);
        BlockState secretState = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH);
        helper.setBlock(secretPos, secretState);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult secretRes = GameTestBlockSupport.useWithoutItemOnFace(helper, secretPos, player, Direction.NORTH);
        if (!secretRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, secretPos, AbstractHorizontalButton.PRESSED, true,
                        "SecretButton pressed alongside optional compat mods")
                || !GameTestBlockSupport.checkSignal(helper, secretPos, Direction.NORTH, 15, 15,
                        "SecretButton signal alongside optional compat mods")) {
            return;
        }

        // Verify placing and pressing a lantern button hanging from a vertical chain works cleanly
        BlockPos chainPos = new BlockPos(3, 3, 2);
        BlockPos lanternPos = new BlockPos(3, 2, 2);
        helper.setBlock(chainPos, Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
        helper.setBlock(lanternPos, InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState());

        InteractionResult lanternRes = GameTestBlockSupport.useWithoutItemOnFace(helper, lanternPos, player, Direction.NORTH);
        if (!lanternRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, lanternPos, LanternButton.PRESSED, true,
                        "LanternButton pressed alongside optional compat mods")
                || !GameTestBlockSupport.checkSignal(helper, chainPos, Direction.DOWN, 15, 15,
                        "LanternButton chain signal alongside optional compat mods")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void immersiveCompatButtonsShapesSignalsAndReset(GameTestHelper helper) {
        // 1. Verify refined TrophyButton recessed pressed VoxelShapes across all 4 horizontal directions
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape idleShape = TrophyButton.getDefaultIdleShape(facing);
            VoxelShape pressedShape = TrophyButton.getDefaultPressedShape(facing);
            if (idleShape.isEmpty() || pressedShape.isEmpty() || idleShape.equals(pressedShape)) {
                GameTestBlockSupport.fail(helper, "Expected distinct recessed pressed VoxelShape for TrophyButton facing " + facing);
                return;
            }
        }
        if (!TrophyButton.class.isAssignableFrom(HoglinTrophyButton.class)
                || !TrophyButton.class.isAssignableFrom(NetherTrophyButton.class)
                || !TrophyButton.class.isAssignableFrom(HandcraftedTrophyButton.class)
                || NetherTrophyButton.Variant.values().length != 3
                || HandcraftedTrophyButton.Style.values().length != 6) {
            GameTestBlockSupport.fail(helper, "Unexpected trophy button hierarchy or variant/style counts");
            return;
        }

        // 2. Verify MND and Handcrafted DecorativePropButton style shapes, press ticks, and render layers
        for (NetherPropButton.Style style : NetherPropButton.Style.values()) {
            if (style.getIdleShape().isEmpty()
                    || style.getPressedShape().isEmpty()
                    || style.getIdleShape().equals(style.getPressedShape())
                    || style.getPressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, "Unexpected shape or pressTicks for NetherPropButton style " + style);
                return;
            }
        }
        if (BlockRenderLayerHelper.classifyPropRenderLayer(NetherPropButton.Style.BLAZIER.getRenderLayer())
                != BlockRenderLayerHelper.RenderLayer.CUTOUT
                || BlockRenderLayerHelper.classifyPropRenderLayer(NetherPropButton.Style.POTTED_BULLET_PEPPER.getRenderLayer())
                != BlockRenderLayerHelper.RenderLayer.CUTOUT) {
            GameTestBlockSupport.fail(helper, "Expected CUTOUT render layer for MND decorative prop styles");
            return;
        }

        for (HandcraftedPropButton.Style style : HandcraftedPropButton.Style.values()) {
            if (style.getIdleShape().isEmpty()
                    || style.getPressedShape().isEmpty()
                    || style.getIdleShape().equals(style.getPressedShape())
                    || style.getPressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, "Unexpected shape or pressTicks for HandcraftedPropButton style " + style);
                return;
            }
        }
        if (BlockRenderLayerHelper.classifyPropRenderLayer(HandcraftedPropButton.Style.BERRY_JAM_JAR.getRenderLayer())
                != BlockRenderLayerHelper.RenderLayer.TRANSLUCENT
                || BlockRenderLayerHelper.classifyPropRenderLayer(HandcraftedPropButton.Style.GOLDEN_MEDIUM_POT.getRenderLayer())
                != null) {
            GameTestBlockSupport.fail(helper, "Unexpected render layer for Handcrafted decorative prop styles");
            return;
        }

        // 3. Verify NetherStoveSecretButton and HandcraftedOvenSecretButton extend AbstractSecretButton
        if (!AbstractSecretButton.class.isAssignableFrom(NetherStoveSecretButton.class)
                || !AbstractSecretButton.class.isAssignableFrom(HandcraftedOvenSecretButton.class)) {
            GameTestBlockSupport.fail(helper, "Expected stove and oven secret buttons to extend AbstractSecretButton");
            return;
        }

        // 4. Verify expected compat mods are actually loaded and test My Nether's Delight and Handcrafted independently
        if (!assertExpectedCompatModLoaded(helper, MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)
                || !assertExpectedCompatModLoaded(helper, HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            return;
        }

        List<PlacedImmersiveButton> placedButtons = new ArrayList<>();
        ResourceLocation blazierId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "blazier_button");
        if (IBServices.PLATFORM.isModLoaded(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)) {
            if (!BuiltInRegistries.BLOCK.containsKey(blazierId)) {
                GameTestBlockSupport.fail(helper, "My Nether's Delight is loaded but blazier_button is not registered");
                return;
            }
            Block block = IBRegistrationHelpers.blockById(blazierId);
            if (!(block instanceof AbstractHorizontalButton mndButton)) {
                GameTestBlockSupport.fail(helper, "Expected blazier_button to be an AbstractHorizontalButton");
                return;
            }
            placedButtons.add(new PlacedImmersiveButton("blazier_button", new BlockPos(1, 2, 1), mndButton));
        }

        ResourceLocation jamJarId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "berry_jam_jar_button");
        if (IBServices.PLATFORM.isModLoaded(HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            if (!BuiltInRegistries.BLOCK.containsKey(jamJarId)) {
                GameTestBlockSupport.fail(helper, "Handcrafted is loaded but berry_jam_jar_button is not registered");
                return;
            }
            Block block = IBRegistrationHelpers.blockById(jamJarId);
            if (!(block instanceof AbstractHorizontalButton handcraftedButton)) {
                GameTestBlockSupport.fail(helper, "Expected berry_jam_jar_button to be an AbstractHorizontalButton");
                return;
            }
            placedButtons.add(new PlacedImmersiveButton("berry_jam_jar_button", new BlockPos(3, 2, 1), handcraftedButton));
        }

        if (placedButtons.isEmpty()) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "immersiveCompatButtonsShapesSignalsAndReset",
                    MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID + "," + HandcraftedCompat.HANDCRAFTED_MOD_ID
            );
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        int maxResetDelay = 0;
        for (PlacedImmersiveButton entry : placedButtons) {
            helper.setBlock(entry.pos().below(), Blocks.STONE);
            helper.setBlock(entry.pos(), entry.button().defaultBlockState()
                    .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, entry.pos(), player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractHorizontalButton.PRESSED, true,
                            entry.label() + " pressed")
                    || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.UP, 15, 15,
                            entry.label() + " signal")) {
                return;
            }
            maxResetDelay = Math.max(maxResetDelay, entry.button().getPressTicks() + 1);
        }

        helper.runAfterDelay(maxResetDelay, () -> {
            for (PlacedImmersiveButton entry : placedButtons) {
                if (!GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractHorizontalButton.PRESSED, false,
                        entry.label() + " reset")
                        || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.UP, 0, 0,
                                entry.label() + " signal reset")) {
                    return;
                }
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void bopFantasyBiomeButtonsBehaviorAndLighting(GameTestHelper helper) {
        if (BopBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Biomes O' Plenty fantasy BlockEntityType, found "
                    + BopBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        if (BopFantasyAnimation.easeOutBack(0.65f) <= 1.0f) {
            GameTestBlockSupport.fail(helper, "Expected BopFantasyAnimation.easeOutBack to overshoot 1.0");
            return;
        }
        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            if (BopFantasyButton.createProperties(variant) == null) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " returned null properties");
                return;
            }
            if (variant.restingLight() <= 0 || variant.pressedLight() <= variant.restingLight() || variant.pressedLight() > 15) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has invalid light progression: "
                        + variant.restingLight() + " -> " + variant.pressedLight());
                return;
            }
            if (variant.pressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has non-positive press ticks: " + variant.pressTicks());
                return;
            }
            if (variant.lightLevel(false) != variant.restingLight()
                    || variant.lightLevel(true) != variant.pressedLight()) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " lightLevel(pressed) mismatch");
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, BopCompat.BOP_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "bopFantasyBiomeButtonsBehaviorAndLighting",
                    BopCompat.BOP_MOD_ID
            );
            return;
        }

        // When Biomes O' Plenty is loaded, verify full in-world placement, interaction, signal, light, and toggle/pulse behavior
        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);

        BlockPos glowPos = new BlockPos(1, 2, 1);
        BlockPos rosePos = new BlockPos(2, 2, 1);
        BlockPos fleshPos = new BlockPos(3, 2, 1);
        BlockPos brimstonePos = new BlockPos(4, 2, 1);

        helper.setBlock(glowPos, BopBlocks.GLOWSHROOM_BUTTON.get().defaultBlockState());
        helper.setBlock(rosePos, BopBlocks.ROSE_QUARTZ_BUTTON.get().defaultBlockState());
        helper.setBlock(fleshPos, BopBlocks.FLESH_BUTTON.get().defaultBlockState());
        helper.setBlock(brimstonePos, BopBlocks.BRIMSTONE_FUMAROLE_BUTTON.get().defaultBlockState());

        for (BlockPos pos : List.of(glowPos, rosePos, fleshPos, brimstonePos)) {
            if (!(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof BopFantasyBlockEntity)) {
                GameTestBlockSupport.fail(helper, "Expected BopFantasyBlockEntity at " + pos);
                return;
            }
            BlockState restingState = helper.getBlockState(pos);
            BopFantasyButton fantasy = (BopFantasyButton) restingState.getBlock();
            if (restingState.getLightEmission() != fantasy.getVariant().restingLight()) {
                GameTestBlockSupport.fail(helper, fantasy.getVariant().blockId() + " resting light mismatch");
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, pos, player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, pos, AbstractButton.PRESSED, true, "BopFantasyButton pressed")
                    || !GameTestBlockSupport.checkSignal(helper, pos, Direction.UP, 15, 15, "BopFantasyButton active signal")) {
                return;
            }
            if (helper.getBlockState(pos).getLightEmission() != fantasy.getVariant().pressedLight()) {
                GameTestBlockSupport.fail(helper, fantasy.getVariant().blockId() + " pressed light mismatch");
                return;
            }
        }

        InteractionResult toggleOff = GameTestBlockSupport.useWithoutItemOnFace(helper, rosePos, player, Direction.UP);
        if (!toggleOff.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, rosePos, AbstractButton.PRESSED, false, "RoseQuartz toggle off")
                || !GameTestBlockSupport.checkSignal(helper, rosePos, Direction.UP, 0, 0, "RoseQuartz signal off")) {
            return;
        }

        helper.runAtTickTime(17, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, brimstonePos, AbstractButton.PRESSED, false, "Brimstone auto-released after 15t")
                    || !GameTestBlockSupport.checkProperty(helper, glowPos, AbstractButton.PRESSED, true, "Glowshroom still active at 17t")
                    || !GameTestBlockSupport.checkProperty(helper, fleshPos, AbstractButton.PRESSED, true, "Flesh still active at 17t")) {
                return;
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, glowPos, AbstractButton.PRESSED, false, "Glowshroom auto-released after 30t")
                    || !GameTestBlockSupport.checkProperty(helper, fleshPos, AbstractButton.PRESSED, true, "Flesh still active at 32t")) {
                return;
            }
        });
        helper.runAtTickTime(53, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, fleshPos, AbstractButton.PRESSED, false, "Flesh auto-released after 50t")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void farmersDelightKitchenButtonsInteractSignalAndReset(GameTestHelper helper) {
        if (FarmersDelightBlocks.BLOCKS.getEntries().size() != 12) {
            GameTestBlockSupport.fail(helper, "Expected 12 Farmer's Delight compat blocks, found "
                    + FarmersDelightBlocks.BLOCKS.getEntries().size());
            return;
        }

        if (FarmersDelightBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Farmer's Delight kitchen BlockEntityType, found "
                    + FarmersDelightBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        if (FarmersDelightKitchenAnimation.easeOutBack(0.65f) <= 1.0f) {
            GameTestBlockSupport.fail(helper, "Expected easeOutBack to overshoot 1.0");
            return;
        }

        for (FarmersDelightKitchenButton.KitchenUtensilType type : FarmersDelightKitchenButton.KitchenUtensilType.values()) {
            if (type.pressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, "Expected positive pressTicks for " + type);
                return;
            }
            if (FarmersDelightKitchenButton.resolveSoundEvent(type.pressSoundId(), type.fallbackPressSound()) == null) {
                GameTestBlockSupport.fail(helper, "Expected non-null press sound for " + type);
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "farmersDelightKitchenButtonsInteractSignalAndReset",
                    FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID
            );
            return;
        }

        BlockPos counterPos = new BlockPos(2, 1, 2);
        BlockPos utensilPos = new BlockPos(2, 2, 2);
        helper.setBlock(counterPos, Blocks.STONE.defaultBlockState());
        BlockState potState = FarmersDelightBlocks.COOKING_POT_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH);
        helper.setBlock(utensilPos, potState);
        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(utensilPos)) instanceof FarmersDelightKitchenBlockEntity)) {
            GameTestBlockSupport.fail(helper, "Expected FarmersDelightKitchenBlockEntity at cooking_pot_button position");
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult pressRes = GameTestBlockSupport.useWithoutItemOnFace(helper, utensilPos, player, Direction.UP);
        if (!pressRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, utensilPos, AbstractHorizontalButton.PRESSED, true,
                        "CookingPotButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, utensilPos, Direction.UP, 15, 15,
                        "CookingPotButton downward signal")) {
            return;
        }

        int resetDelay = FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT.pressTicks() + 2;
        helper.runAfterDelay(resetDelay, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, utensilPos, AbstractHorizontalButton.PRESSED, false,
                    "CookingPotButton reset after pressTicks")
                    || !GameTestBlockSupport.checkSignal(helper, utensilPos, Direction.UP, 0, 0,
                            "CookingPotButton signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void supplementariesMechanismButtonsInteractSignalAndReset(GameTestHelper helper) {
        if (SupplementariesBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Supplementaries mechanism BlockEntityType, found "
                    + SupplementariesBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        if (SupplementariesMechanismButton.resolveSupplementariesSound(
                FaucetButton.SOUND_FAUCET_TURN, net.minecraft.sounds.SoundEvents.LEVER_CLICK) == null
                || SupplementariesMechanismButton.resolveSupplementariesSound(
                        CrankButton.SOUND_CRANK, net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_ON) == null
                || SupplementariesMechanismButton.resolveSupplementariesSound(
                        HourglassButton.SOUND_TURN, net.minecraft.sounds.SoundEvents.SAND_FALL) == null
                || SupplementariesMechanismButton.resolveSupplementariesSound(
                        HourglassButton.SOUND_TICK, net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_OFF) == null) {
            GameTestBlockSupport.fail(helper, "Resolved null sound for Supplementaries mechanism button");
            return;
        }

        if (!assertExpectedCompatModLoaded(helper, SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "supplementariesMechanismButtonsInteractSignalAndReset",
                    SupplementariesCompat.SUPPLEMENTARIES_MOD_ID
            );
            return;
        }

        BlockPos faucetWallPos = new BlockPos(1, 2, 0);
        BlockPos faucetPos = new BlockPos(1, 2, 1);
        BlockPos crankWallPos = new BlockPos(3, 2, 0);
        BlockPos crankPos = new BlockPos(3, 2, 1);
        BlockPos hourglassSupportPos = new BlockPos(2, 1, 3);
        BlockPos hourglassPos = new BlockPos(2, 2, 3);

        helper.setBlock(faucetWallPos, Blocks.STONE);
        helper.setBlock(crankWallPos, Blocks.STONE);
        helper.setBlock(hourglassSupportPos, Blocks.STONE);

        helper.setBlock(faucetPos, SupplementariesBlocks.FAUCET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.SOUTH));
        helper.setBlock(crankPos, SupplementariesBlocks.CRANK_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.SOUTH));
        helper.setBlock(hourglassPos, SupplementariesBlocks.HOURGLASS_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));

        for (BlockPos pos : List.of(faucetPos, crankPos, hourglassPos)) {
            if (!(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof SupplementariesMechanismBlockEntity)) {
                GameTestBlockSupport.fail(helper, "Expected SupplementariesMechanismBlockEntity at " + pos);
                return;
            }
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult faucetRes = GameTestBlockSupport.useWithoutItemOnFace(helper, faucetPos, player, Direction.SOUTH);
        InteractionResult crankRes = GameTestBlockSupport.useWithoutItemOnFace(helper, crankPos, player, Direction.SOUTH);
        InteractionResult hourglassRes = GameTestBlockSupport.useWithoutItemOnFace(helper, hourglassPos, player, Direction.UP);

        if (!faucetRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, faucetPos, AbstractHorizontalButton.PRESSED, true, "FaucetButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, faucetPos, Direction.SOUTH, 15, 15, "FaucetButton active signal")) {
            return;
        }
        if (!crankRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, crankPos, AbstractHorizontalButton.PRESSED, true, "CrankButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, crankPos, Direction.SOUTH, 15, 15, "CrankButton active signal")) {
            return;
        }
        if (!hourglassRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, hourglassPos, AbstractHorizontalButton.PRESSED, true, "HourglassButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, hourglassPos, Direction.UP, 15, 15, "HourglassButton active signal")) {
            return;
        }

        helper.runAtTickTime(27, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, crankPos, AbstractHorizontalButton.PRESSED, false, "CrankButton reset after 25t")
                    || !GameTestBlockSupport.checkSignal(helper, crankPos, Direction.SOUTH, 0, 0, "CrankButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, faucetPos, AbstractHorizontalButton.PRESSED, true, "FaucetButton still active at 27t")
                    || !GameTestBlockSupport.checkProperty(helper, hourglassPos, AbstractHorizontalButton.PRESSED, true, "HourglassButton still active at 27t")) {
                return;
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, faucetPos, AbstractHorizontalButton.PRESSED, false, "FaucetButton reset after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, faucetPos, Direction.SOUTH, 0, 0, "FaucetButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, hourglassPos, AbstractHorizontalButton.PRESSED, true, "HourglassButton still active at 32t")) {
                return;
            }
        });
        helper.runAtTickTime(42, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, hourglassPos, AbstractHorizontalButton.PRESSED, false, "HourglassButton reset after 40t")
                    || !GameTestBlockSupport.checkSignal(helper, hourglassPos, Direction.UP, 0, 0, "HourglassButton signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge {
    //? if <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void twilightForestButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        for (TwilightJarButton.JarType jarType : TwilightJarButton.JarType.values()) {
            if (jarType.pressedLight() <= jarType.idleLight()
                    || jarType.resolvePressSound() == null
                    || jarType.resolveReleaseSound() == null) {
                GameTestBlockSupport.fail(helper, "Invalid light or sound configuration for TwilightJarButton " + jarType);
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "twilightForestButtonsBehaviorLightingAndReset",
                    TwilightForestCompat.TWILIGHT_FOREST_MOD_ID
            );
            return;
        }

        BlockPos reactorPos = new BlockPos(1, 2, 1);
        BlockPos fireflySupportPos = new BlockPos(1, 1, 3);
        BlockPos fireflyPos = new BlockPos(1, 2, 3);
        BlockPos cicadaSupportPos = new BlockPos(3, 1, 3);
        BlockPos cicadaPos = new BlockPos(3, 2, 3);

        helper.setBlock(fireflySupportPos, Blocks.STONE);
        helper.setBlock(cicadaSupportPos, Blocks.STONE);

        helper.setBlock(reactorPos, TwilightForestBlocks.CARMINITE_REACTOR_BUTTON.get().defaultBlockState()
                .setValue(CarminiteReactorButton.FACING, Direction.NORTH));
        helper.setBlock(fireflyPos, TwilightForestBlocks.FIREFLY_JAR_BUTTON.get().defaultBlockState()
                .setValue(TwilightJarButton.FACING, Direction.NORTH));
        helper.setBlock(cicadaPos, TwilightForestBlocks.CICADA_JAR_BUTTON.get().defaultBlockState()
                .setValue(TwilightJarButton.FACING, Direction.NORTH));

        if (helper.getBlockState(reactorPos).getLightEmission() != 4
                || helper.getBlockState(fireflyPos).getLightEmission() != 10
                || helper.getBlockState(cicadaPos).getLightEmission() != 0) {
            GameTestBlockSupport.fail(helper, "Unexpected idle light emission for Twilight Forest buttons");
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult reactorRes = GameTestBlockSupport.useWithoutItemOnFace(helper, reactorPos, player, Direction.NORTH);
        InteractionResult fireflyRes = GameTestBlockSupport.useWithoutItemOnFace(helper, fireflyPos, player, Direction.UP);
        InteractionResult cicadaRes = GameTestBlockSupport.useWithoutItemOnFace(helper, cicadaPos, player, Direction.UP);

        if (!reactorRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, reactorPos, CarminiteReactorButton.PRESSED, true, "CarminiteReactorButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, reactorPos, Direction.NORTH, 15, 15, "CarminiteReactorButton active signal")
                || helper.getBlockState(reactorPos).getLightEmission() != 13) {
            if (helper.getBlockState(reactorPos).getLightEmission() != 13) {
                GameTestBlockSupport.fail(helper, "Expected CarminiteReactorButton pressed light 13");
            }
            return;
        }
        if (!fireflyRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, fireflyPos, TwilightJarButton.PRESSED, true, "FireflyJarButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, fireflyPos, Direction.UP, 15, 15, "FireflyJarButton active signal")
                || helper.getBlockState(fireflyPos).getLightEmission() != 15) {
            if (helper.getBlockState(fireflyPos).getLightEmission() != 15) {
                GameTestBlockSupport.fail(helper, "Expected FireflyJarButton pressed light 15");
            }
            return;
        }
        if (!cicadaRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, cicadaPos, TwilightJarButton.PRESSED, true, "CicadaJarButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, cicadaPos, Direction.UP, 15, 15, "CicadaJarButton active signal")
                || helper.getBlockState(cicadaPos).getLightEmission() != 6) {
            if (helper.getBlockState(cicadaPos).getLightEmission() != 6) {
                GameTestBlockSupport.fail(helper, "Expected CicadaJarButton pressed light 6");
            }
            return;
        }

        helper.runAtTickTime(27, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, fireflyPos, TwilightJarButton.PRESSED, false, "FireflyJarButton reset after 25t")
                    || !GameTestBlockSupport.checkSignal(helper, fireflyPos, Direction.UP, 0, 0, "FireflyJarButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, cicadaPos, TwilightJarButton.PRESSED, false, "CicadaJarButton reset after 25t")
                    || !GameTestBlockSupport.checkSignal(helper, cicadaPos, Direction.UP, 0, 0, "CicadaJarButton signal reset")) {
                return;
            }
            if (helper.getBlockState(fireflyPos).getLightEmission() != 10
                    || helper.getBlockState(cicadaPos).getLightEmission() != 0) {
                GameTestBlockSupport.fail(helper, "Expected TwilightJarButton light levels to reset to idle values");
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, reactorPos, CarminiteReactorButton.PRESSED, false, "CarminiteReactorButton reset after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, reactorPos, Direction.NORTH, 0, 0, "CarminiteReactorButton signal reset")) {
                return;
            }
            if (helper.getBlockState(reactorPos).getLightEmission() != 4) {
                GameTestBlockSupport.fail(helper, "Expected CarminiteReactorButton light reset to 4");
                return;
            }
            helper.succeed();
        });
    }
    //?}

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void aetherCelestialButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        if (AetherBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Aether celestial BlockEntityType, found "
                    + AetherBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            if (AetherCelestialButton.createProperties(variant) == null) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " returned null properties");
                return;
            }
            if (variant.restingLight() < 0 || variant.pressedLight() <= variant.restingLight() || variant.pressedLight() > 15) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has invalid light progression: "
                        + variant.restingLight() + " -> " + variant.pressedLight());
                return;
            }
            if (variant.pressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has non-positive press ticks: " + variant.pressTicks());
                return;
            }
            if (variant.lightLevel(false) != variant.restingLight()
                    || variant.lightLevel(true) != variant.pressedLight()) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " lightLevel(pressed) mismatch");
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, AetherCompat.AETHER_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(AetherCompat.AETHER_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "aetherCelestialButtonsBehaviorLightingAndReset",
                    AetherCompat.AETHER_MOD_ID
            );
            return;
        }

        BlockPos aercloudPos = new BlockPos(1, 2, 1);
        BlockPos altarPos = new BlockPos(2, 2, 1);
        BlockPos mimicPos = new BlockPos(3, 2, 1);
        for (BlockPos pos : List.of(aercloudPos, altarPos, mimicPos)) {
            helper.setBlock(pos.below(), Blocks.STONE);
        }

        helper.setBlock(aercloudPos, AetherBlocks.BLUE_AERCLOUD_BUTTON.get().defaultBlockState());
        helper.setBlock(altarPos, AetherBlocks.AETHER_ALTAR_BUTTON.get().defaultBlockState());
        helper.setBlock(mimicPos, AetherBlocks.CHEST_MIMIC_BUTTON.get().defaultBlockState());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        for (BlockPos pos : List.of(aercloudPos, altarPos, mimicPos)) {
            if (!(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof AetherCelestialBlockEntity)) {
                GameTestBlockSupport.fail(helper, "Expected AetherCelestialBlockEntity at " + pos);
                return;
            }
            BlockState restingState = helper.getBlockState(pos);
            AetherCelestialButton celestial = (AetherCelestialButton) restingState.getBlock();
            if (restingState.getLightEmission() != celestial.getVariant().restingLight()) {
                GameTestBlockSupport.fail(helper, celestial.getVariant().blockId() + " resting light mismatch");
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, pos, player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, pos, AbstractButton.PRESSED, true, "AetherCelestialButton pressed")
                    || !GameTestBlockSupport.checkSignal(helper, pos, Direction.UP, 15, 15, "AetherCelestialButton active signal")) {
                return;
            }
            if (helper.getBlockState(pos).getLightEmission() != celestial.getVariant().pressedLight()) {
                GameTestBlockSupport.fail(helper, celestial.getVariant().blockId() + " pressed light mismatch");
                return;
            }
        }

        InteractionResult toggleOff = GameTestBlockSupport.useWithoutItemOnFace(helper, mimicPos, player, Direction.UP);
        if (!toggleOff.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, mimicPos, AbstractButton.PRESSED, false, "ChestMimicButton toggle off")
                || !GameTestBlockSupport.checkSignal(helper, mimicPos, Direction.UP, 0, 0, "ChestMimicButton signal off")) {
            return;
        }

        helper.runAtTickTime(27, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, aercloudPos, AbstractButton.PRESSED, false, "BlueAercloud auto-released after 25t")
                    || !GameTestBlockSupport.checkSignal(helper, aercloudPos, Direction.UP, 0, 0, "BlueAercloud signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, altarPos, AbstractButton.PRESSED, true, "AetherAltar still active at 27t")) {
                return;
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, altarPos, AbstractButton.PRESSED, false, "AetherAltar auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, altarPos, Direction.UP, 0, 0, "AetherAltar signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void anotherFurnitureServiceBellButtonInteractSignalAndReset(GameTestHelper helper) {
        if (AnotherFurnitureBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Another Furniture mechanism BlockEntityType, found "
                    + AnotherFurnitureBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }

        if (!assertExpectedCompatModLoaded(helper, AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "anotherFurnitureServiceBellButtonInteractSignalAndReset",
                    AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID
            );
            return;
        }

        BlockPos supportPos = new BlockPos(2, 1, 2);
        BlockPos bellPos = new BlockPos(2, 2, 2);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(bellPos, AnotherFurnitureBlocks.SERVICE_BELL_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));

        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(bellPos)) instanceof AnotherFurnitureMechanismBlockEntity)) {
            GameTestBlockSupport.fail(helper, "Expected AnotherFurnitureMechanismBlockEntity at service_bell_button position");
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult pressRes = GameTestBlockSupport.useWithoutItemOnFace(helper, bellPos, player, Direction.UP);
        if (!pressRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, bellPos, AbstractHorizontalButton.PRESSED, true, "ServiceBellButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, bellPos, Direction.UP, 15, 15, "ServiceBellButton active signal")) {
            return;
        }

        helper.runAfterDelay(22, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, bellPos, AbstractHorizontalButton.PRESSED, false, "ServiceBellButton reset after 20t")
                    || !GameTestBlockSupport.checkSignal(helper, bellPos, Direction.UP, 0, 0, "ServiceBellButton signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void deeperDarkerButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        if (DeeperDarkerBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Deeper and Darker BlockEntityType, found "
                    + DeeperDarkerBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            if (DeeperDarkerButton.createProperties(variant) == null) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " returned null properties");
                return;
            }
            if (variant.restingLight() < 0 || variant.pressedLight() <= variant.restingLight() || variant.pressedLight() > 15) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has invalid light progression: "
                        + variant.restingLight() + " -> " + variant.pressedLight());
                return;
            }
            if (variant.pressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has non-positive press ticks: " + variant.pressTicks());
                return;
            }
            if (variant.lightLevel(false) != variant.restingLight()
                    || variant.lightLevel(true) != variant.pressedLight()) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " lightLevel(pressed) mismatch");
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "deeperDarkerButtonsBehaviorLightingAndReset",
                    DeeperDarkerCompat.DEEPER_DARKER_MOD_ID
            );
            return;
        }

        BlockPos vasePos = new BlockPos(1, 2, 1);
        BlockPos jawPos = new BlockPos(2, 2, 1);
        BlockPos transmitterPos = new BlockPos(3, 2, 1);
        BlockPos gleamPos = new BlockPos(4, 2, 1);
        for (BlockPos pos : List.of(vasePos, jawPos, transmitterPos, gleamPos)) {
            helper.setBlock(pos.below(), Blocks.STONE);
        }

        helper.setBlock(vasePos, DeeperDarkerBlocks.ANCIENT_VASE_BUTTON.get().defaultBlockState());
        helper.setBlock(jawPos, DeeperDarkerBlocks.SCULK_JAW_BUTTON.get().defaultBlockState());
        helper.setBlock(transmitterPos, DeeperDarkerBlocks.SCULK_TRANSMITTER_BUTTON.get().defaultBlockState());
        helper.setBlock(gleamPos, DeeperDarkerBlocks.POROUS_SCULK_GLEAM_BUTTON.get().defaultBlockState());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        for (BlockPos pos : List.of(vasePos, jawPos, transmitterPos, gleamPos)) {
            if (!(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof DeeperDarkerBlockEntity)) {
                GameTestBlockSupport.fail(helper, "Expected DeeperDarkerBlockEntity at " + pos);
                return;
            }
            BlockState restingState = helper.getBlockState(pos);
            DeeperDarkerButton button = (DeeperDarkerButton) restingState.getBlock();
            if (restingState.getLightEmission() != button.getVariant().restingLight()) {
                GameTestBlockSupport.fail(helper, button.getVariant().blockId() + " resting light mismatch");
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, pos, player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, pos, AbstractButton.PRESSED, true, "DeeperDarkerButton pressed")
                    || !GameTestBlockSupport.checkSignal(helper, pos, Direction.UP, 15, 15, "DeeperDarkerButton active signal")) {
                return;
            }
            if (helper.getBlockState(pos).getLightEmission() != button.getVariant().pressedLight()) {
                GameTestBlockSupport.fail(helper, button.getVariant().blockId() + " pressed light mismatch");
                return;
            }
        }

        helper.runAtTickTime(22, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, vasePos, AbstractButton.PRESSED, false, "AncientVase auto-released after 20t")
                    || !GameTestBlockSupport.checkSignal(helper, vasePos, Direction.UP, 0, 0, "AncientVase signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, jawPos, AbstractButton.PRESSED, true, "SculkJaw still active at 22t")) {
                return;
            }
        });
        helper.runAtTickTime(27, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, jawPos, AbstractButton.PRESSED, false, "SculkJaw auto-released after 25t")
                    || !GameTestBlockSupport.checkProperty(helper, transmitterPos, AbstractButton.PRESSED, true, "SculkTransmitter still active at 27t")) {
                return;
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, transmitterPos, AbstractButton.PRESSED, false, "SculkTransmitter auto-released after 30t")
                    || !GameTestBlockSupport.checkProperty(helper, gleamPos, AbstractButton.PRESSED, true, "PorousSculkGleam still active at 32t")) {
                return;
            }
        });
        helper.runAtTickTime(42, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, gleamPos, AbstractButton.PRESSED, false, "PorousSculkGleam auto-released after 40t")
                    || !GameTestBlockSupport.checkSignal(helper, gleamPos, Direction.UP, 0, 0, "PorousSculkGleam signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void exposureLightroomButtonInteractLightingAndReset(GameTestHelper helper) {
        if (ExposureBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Exposure optical BlockEntityType, found "
                    + ExposureBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        for (ExposureOpticalButton.Variant variant : ExposureOpticalButton.Variant.values()) {
            if (ExposureOpticalButton.createProperties(variant) == null) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " returned null properties");
                return;
            }
            if (variant.restingLight() < 0 || variant.pressedLight() <= variant.restingLight() || variant.pressedLight() > 15) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has invalid light progression: "
                        + variant.restingLight() + " -> " + variant.pressedLight());
                return;
            }
            if (variant.pressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has non-positive press ticks: " + variant.pressTicks());
                return;
            }
            if (variant.lightLevel(false) != variant.restingLight()
                    || variant.lightLevel(true) != variant.pressedLight()) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " lightLevel(pressed) mismatch");
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, ExposureCompat.EXPOSURE_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(ExposureCompat.EXPOSURE_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "exposureLightroomButtonInteractLightingAndReset",
                    ExposureCompat.EXPOSURE_MOD_ID
            );
            return;
        }

        BlockPos supportPos = new BlockPos(2, 1, 2);
        BlockPos buttonPos = new BlockPos(2, 2, 2);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, ExposureBlocks.LIGHTROOM_PRINT_BUTTON.get().defaultBlockState());

        if (!(helper.getLevel().getBlockEntity(helper.absolutePos(buttonPos)) instanceof ExposureOpticalBlockEntity)) {
            GameTestBlockSupport.fail(helper, "Expected ExposureOpticalBlockEntity at lightroom_print_button position");
            return;
        }
        ExposureOpticalButton.Variant lightroom = ExposureOpticalButton.Variant.LIGHTROOM_PRINT;
        if (helper.getBlockState(buttonPos).getLightEmission() != lightroom.restingLight()) {
            GameTestBlockSupport.fail(helper, "Expected LightroomPrintButton resting light " + lightroom.restingLight());
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult pressRes = GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
        if (!pressRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "LightroomPrintButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "LightroomPrintButton active signal")) {
            return;
        }
        if (helper.getBlockState(buttonPos).getLightEmission() != lightroom.pressedLight()) {
            GameTestBlockSupport.fail(helper, "Expected LightroomPrintButton pressed light " + lightroom.pressedLight());
            return;
        }

        helper.runAfterDelay(lightroom.pressTicks() + 2, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "LightroomPrintButton reset after 35t")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "LightroomPrintButton signal reset")) {
                return;
            }
            if (helper.getBlockState(buttonPos).getLightEmission() != lightroom.restingLight()) {
                GameTestBlockSupport.fail(helper, "Expected LightroomPrintButton light reset to " + lightroom.restingLight());
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void waystonesRunicButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        if (WaystonesBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Waystones runic BlockEntityType, found "
                    + WaystonesBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            if (WaystonesRunicButton.createProperties(variant) == null) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " returned null properties");
                return;
            }
            if (variant.restingLight() <= 0 || variant.pressedLight() <= variant.restingLight() || variant.pressedLight() > 15) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has invalid light progression: "
                        + variant.restingLight() + " -> " + variant.pressedLight());
                return;
            }
            if (variant.pressTicks() <= 0) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " has non-positive press ticks: " + variant.pressTicks());
                return;
            }
            if (variant.lightLevel(false) != variant.restingLight()
                    || variant.lightLevel(true) != variant.pressedLight()) {
                GameTestBlockSupport.fail(helper, variant.blockId() + " lightLevel(pressed) mismatch");
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, WaystonesCompat.WAYSTONES_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(WaystonesCompat.WAYSTONES_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "waystonesRunicButtonsBehaviorLightingAndReset",
                    WaystonesCompat.WAYSTONES_MOD_ID
            );
            return;
        }

        BlockPos waystonePos = new BlockPos(1, 2, 1);
        BlockPos warpPlatePos = new BlockPos(2, 2, 1);
        BlockPos sharestonePos = new BlockPos(3, 2, 1);
        for (BlockPos pos : List.of(waystonePos, warpPlatePos, sharestonePos)) {
            helper.setBlock(pos.below(), Blocks.STONE);
        }

        helper.setBlock(waystonePos, WaystonesBlocks.WAYSTONE_RUNIC_BUTTON.get().defaultBlockState());
        helper.setBlock(warpPlatePos, WaystonesBlocks.WARP_PLATE_LOCK_BUTTON.get().defaultBlockState());
        helper.setBlock(sharestonePos, WaystonesBlocks.SHARESTONE_RESONANCE_BUTTON.get().defaultBlockState());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        for (BlockPos pos : List.of(waystonePos, warpPlatePos, sharestonePos)) {
            if (!(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof WaystonesRunicBlockEntity)) {
                GameTestBlockSupport.fail(helper, "Expected WaystonesRunicBlockEntity at " + pos);
                return;
            }
            BlockState restingState = helper.getBlockState(pos);
            WaystonesRunicButton runic = (WaystonesRunicButton) restingState.getBlock();
            if (restingState.getLightEmission() != runic.getVariant().restingLight()) {
                GameTestBlockSupport.fail(helper, runic.getVariant().blockId() + " resting light mismatch");
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, pos, player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, pos, AbstractButton.PRESSED, true, "WaystonesRunicButton pressed")
                    || !GameTestBlockSupport.checkSignal(helper, pos, Direction.UP, 15, 15, "WaystonesRunicButton active signal")) {
                return;
            }
            if (helper.getBlockState(pos).getLightEmission() != runic.getVariant().pressedLight()) {
                GameTestBlockSupport.fail(helper, runic.getVariant().blockId() + " pressed light mismatch");
                return;
            }
        }

        InteractionResult toggleOff = GameTestBlockSupport.useWithoutItemOnFace(helper, warpPlatePos, player, Direction.UP);
        if (!toggleOff.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, warpPlatePos, AbstractButton.PRESSED, false, "WarpPlateLock toggle off")
                || !GameTestBlockSupport.checkSignal(helper, warpPlatePos, Direction.UP, 0, 0, "WarpPlateLock signal off")) {
            return;
        }

        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, waystonePos, AbstractButton.PRESSED, false, "WaystoneRunic auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, waystonePos, Direction.UP, 0, 0, "WaystoneRunic signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, sharestonePos, AbstractButton.PRESSED, true, "Sharestones still active at 32t")) {
                return;
            }
        });
        helper.runAtTickTime(42, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, sharestonePos, AbstractButton.PRESSED, false, "Sharestone auto-released after 40t")
                    || !GameTestBlockSupport.checkSignal(helper, sharestonePos, Direction.UP, 0, 0, "Sharestone signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void tomsStorageSecretButtonsBehaviorAndDisguise(GameTestHelper helper) {
        if (TomsStorageBlocks.BLOCKS.getEntries().size() != 5) {
            GameTestBlockSupport.fail(helper, "Expected 5 Tom's Storage compat blocks, found "
                    + TomsStorageBlocks.BLOCKS.getEntries().size());
            return;
        }
        for (TomsStorageSecretButton.Variant variant : TomsStorageSecretButton.Variant.values()) {
            if (variant.blockId().isBlank()
                    || variant.disguiseTargetPath().isBlank()
                    || variant.pressTicks() <= 0
                    || variant.feedbackProfile() == null
                    || variant.fallbackDustBlock() == null) {
                GameTestBlockSupport.fail(helper, "Invalid metadata for TomsStorageSecretButton variant " + variant);
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, TomsStorageCompat.TOMS_STORAGE_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(TomsStorageCompat.TOMS_STORAGE_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "tomsStorageSecretButtonsBehaviorAndDisguise",
                    TomsStorageCompat.TOMS_STORAGE_MOD_ID
            );
            return;
        }

        BlockPos filingCabinetPos = new BlockPos(1, 2, 1);
        BlockPos connectorPos = new BlockPos(2, 2, 1);
        BlockPos trimPos = new BlockPos(3, 2, 1);
        BlockPos storageTerminalPos = new BlockPos(1, 2, 3);
        BlockPos craftingTerminalPos = new BlockPos(3, 2, 3);

        helper.setBlock(filingCabinetPos, TomsStorageBlocks.TOMS_FILING_CABINET_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(connectorPos, TomsStorageBlocks.TOMS_INVENTORY_CONNECTOR_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(trimPos, TomsStorageBlocks.TOMS_TRIM_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(storageTerminalPos, TomsStorageBlocks.TOMS_STORAGE_TERMINAL_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(craftingTerminalPos, TomsStorageBlocks.TOMS_CRAFTING_TERMINAL_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        List<BlockPos> allPositions = List.of(
                filingCabinetPos,
                connectorPos,
                trimPos,
                storageTerminalPos,
                craftingTerminalPos
        );
        for (BlockPos pos : allPositions) {
            BlockState state = helper.getBlockState(pos);
            if (!(state.getBlock() instanceof TomsStorageSecretButton secretButton)) {
                GameTestBlockSupport.fail(helper, "Expected TomsStorageSecretButton at " + pos);
                return;
            }
            if (JadeDisguiseHelper.getCategory(secretButton) != JadeDisguiseHelper.Category.SECRET_BUTTON) {
                GameTestBlockSupport.fail(helper, "Expected SECRET_BUTTON Jade category for "
                        + secretButton.getVariant().blockId());
                return;
            }
            BlockState disguise = JadeDisguiseHelper.resolveDisguiseState(state);
            ResourceLocation expectedDisguiseId = ResourceLocation.fromNamespaceAndPath(
                    TomsStorageCompat.TOMS_STORAGE_MOD_ID,
                    secretButton.getVariant().disguiseTargetPath()
            );
            if (disguise == null
                    || !BuiltInRegistries.BLOCK.getKey(disguise.getBlock()).equals(expectedDisguiseId)) {
                GameTestBlockSupport.fail(helper, "Expected disguise " + expectedDisguiseId
                        + " for " + secretButton.getVariant().blockId() + ", got " + disguise);
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, pos, player, Direction.NORTH);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, pos, AbstractHorizontalButton.PRESSED, true,
                            secretButton.getVariant().blockId() + " pressed")
                    || !GameTestBlockSupport.checkSignal(helper, pos, Direction.NORTH, 15, 15,
                            secretButton.getVariant().blockId() + " active signal")) {
                return;
            }
        }

        helper.runAtTickTime(22, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, storageTerminalPos, AbstractHorizontalButton.PRESSED, false,
                    "StorageTerminalButton auto-released after 20t")
                    || !GameTestBlockSupport.checkSignal(helper, storageTerminalPos, Direction.NORTH, 0, 0,
                            "StorageTerminalButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, craftingTerminalPos, AbstractHorizontalButton.PRESSED, false,
                            "CraftingTerminalButton auto-released after 20t")
                    || !GameTestBlockSupport.checkSignal(helper, craftingTerminalPos, Direction.NORTH, 0, 0,
                            "CraftingTerminalButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, filingCabinetPos, AbstractHorizontalButton.PRESSED, true,
                            "FilingCabinetSecretButton still active at 22t")
                    || !GameTestBlockSupport.checkProperty(helper, connectorPos, AbstractHorizontalButton.PRESSED, true,
                            "InventoryConnectorSecretButton still active at 22t")
                    || !GameTestBlockSupport.checkProperty(helper, trimPos, AbstractHorizontalButton.PRESSED, true,
                            "TrimSecretButton still active at 22t")) {
                return;
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, filingCabinetPos, AbstractHorizontalButton.PRESSED, false,
                    "FilingCabinetSecretButton auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, filingCabinetPos, Direction.NORTH, 0, 0,
                            "FilingCabinetSecretButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, connectorPos, AbstractHorizontalButton.PRESSED, false,
                            "InventoryConnectorSecretButton auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, connectorPos, Direction.NORTH, 0, 0,
                            "InventoryConnectorSecretButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, trimPos, AbstractHorizontalButton.PRESSED, false,
                            "TrimSecretButton auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, trimPos, Direction.NORTH, 0, 0,
                            "TrimSecretButton signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void lootrSecretButtonsBehaviorAndDisguise(GameTestHelper helper) {
        if (LootrBlocks.BLOCKS.getEntries().size() != 3) {
            GameTestBlockSupport.fail(helper, "Expected 3 Lootr compat blocks, found "
                    + LootrBlocks.BLOCKS.getEntries().size());
            return;
        }
        if (!DecorativePropButton.class.isAssignableFrom(LootrTrophyButton.class)
                || AbstractSecretButton.class.isAssignableFrom(LootrTrophyButton.class)
                || LootrTrophyButton.TROPHY_SHAPE.isEmpty()
                || LootrTrophyButton.TROPHY_SHAPE.equals(Shapes.block())
                || LootrTrophyButton.PRESS_TICKS <= 0) {
            GameTestBlockSupport.fail(helper, "Unexpected LootrTrophyButton hierarchy, shape, or pressTicks");
            return;
        }
        for (LootrSecretButton.Variant variant : LootrSecretButton.Variant.values()) {
            if (variant.blockId().isBlank()
                    || variant.disguiseTargetPath().isBlank()
                    || variant.pressTicks() <= 0
                    || variant.feedbackProfile() == null
                    || variant.fallbackDustBlock() == null) {
                GameTestBlockSupport.fail(helper, "Invalid metadata for LootrSecretButton variant " + variant);
                return;
            }
        }

        if (!assertExpectedCompatModLoaded(helper, LootrCompat.LOOTR_MOD_ID)) {
            return;
        }
        if (!IBServices.PLATFORM.isModLoaded(LootrCompat.LOOTR_MOD_ID)) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "lootrSecretButtonsBehaviorAndDisguise",
                    LootrCompat.LOOTR_MOD_ID
            );
            return;
        }

        BlockPos trophyPos = new BlockPos(1, 2, 1);
        BlockPos barrelPos = new BlockPos(2, 2, 1);
        BlockPos openedBarrelPos = new BlockPos(3, 2, 1);
        helper.setBlock(trophyPos.below(), Blocks.STONE);

        helper.setBlock(trophyPos, LootrBlocks.LOOTR_TROPHY_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(barrelPos, LootrBlocks.LOOTR_BARREL_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(openedBarrelPos, LootrBlocks.LOOTR_OPENED_BARREL_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));

        BlockState trophyState = helper.getBlockState(trophyPos);
        if (!(trophyState.getBlock() instanceof LootrTrophyButton trophyButton)
                || trophyState.getBlock() instanceof AbstractSecretButton) {
            GameTestBlockSupport.fail(helper, "Expected non-AbstractSecretButton LootrTrophyButton at " + trophyPos);
            return;
        }
        VoxelShape trophyWorldShape = trophyState.getShape(helper.getLevel(), helper.absolutePos(trophyPos));
        if (!LootrTrophyButton.TROPHY_SHAPE.equals(trophyWorldShape) || Shapes.block().equals(trophyWorldShape)) {
            GameTestBlockSupport.fail(helper, "Expected non-full-block TROPHY_SHAPE for lootr_trophy_button, got "
                    + trophyWorldShape);
            return;
        }
        if (JadeDisguiseHelper.getCategory(trophyButton) != JadeDisguiseHelper.Category.SECRET_BUTTON) {
            GameTestBlockSupport.fail(helper, "Expected SECRET_BUTTON Jade category for lootr_trophy_button");
            return;
        }
        BlockState trophyDisguise = JadeDisguiseHelper.resolveDisguiseState(trophyState);
        ResourceLocation expectedTrophyId = ResourceLocation.fromNamespaceAndPath(
                LootrCompat.LOOTR_MOD_ID,
                LootrTrophyButton.DISGUISE_TARGET_PATH
        );
        if (trophyDisguise == null
                || !BuiltInRegistries.BLOCK.getKey(trophyDisguise.getBlock()).equals(expectedTrophyId)) {
            GameTestBlockSupport.fail(helper, "Expected disguise " + expectedTrophyId
                    + " for lootr_trophy_button, got " + trophyDisguise);
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult trophyRes = GameTestBlockSupport.useWithoutItemOnFace(helper, trophyPos, player, Direction.UP);
        if (!trophyRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, trophyPos, AbstractHorizontalButton.PRESSED, true,
                        "LootrTrophyButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, trophyPos, Direction.UP, 15, 15,
                        "LootrTrophyButton active signal")) {
            return;
        }

        for (BlockPos pos : List.of(barrelPos, openedBarrelPos)) {
            BlockState state = helper.getBlockState(pos);
            if (!(state.getBlock() instanceof LootrSecretButton secretButton)) {
                GameTestBlockSupport.fail(helper, "Expected LootrSecretButton at " + pos);
                return;
            }
            VoxelShape barrelWorldShape = state.getShape(helper.getLevel(), helper.absolutePos(pos));
            if (!Shapes.block().equals(barrelWorldShape)) {
                GameTestBlockSupport.fail(helper, "Expected full-block shape for "
                        + secretButton.getVariant().blockId() + ", got " + barrelWorldShape);
                return;
            }
            if (JadeDisguiseHelper.getCategory(secretButton) != JadeDisguiseHelper.Category.SECRET_BUTTON) {
                GameTestBlockSupport.fail(helper, "Expected SECRET_BUTTON Jade category for "
                        + secretButton.getVariant().blockId());
                return;
            }
            BlockState disguise = JadeDisguiseHelper.resolveDisguiseState(state);
            ResourceLocation expectedDisguiseId = ResourceLocation.fromNamespaceAndPath(
                    LootrCompat.LOOTR_MOD_ID,
                    secretButton.getVariant().disguiseTargetPath()
            );
            if (disguise == null
                    || !BuiltInRegistries.BLOCK.getKey(disguise.getBlock()).equals(expectedDisguiseId)) {
                GameTestBlockSupport.fail(helper, "Expected disguise " + expectedDisguiseId
                        + " for " + secretButton.getVariant().blockId() + ", got " + disguise);
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, pos, player, Direction.NORTH);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, pos, AbstractHorizontalButton.PRESSED, true,
                            secretButton.getVariant().blockId() + " pressed")
                    || !GameTestBlockSupport.checkSignal(helper, pos, Direction.NORTH, 15, 15,
                            secretButton.getVariant().blockId() + " active signal")) {
                return;
            }
        }

        helper.runAtTickTime(22, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, trophyPos, AbstractHorizontalButton.PRESSED, false,
                    "LootrTrophyButton auto-released after 20t")
                    || !GameTestBlockSupport.checkSignal(helper, trophyPos, Direction.UP, 0, 0,
                            "LootrTrophyButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, barrelPos, AbstractHorizontalButton.PRESSED, true,
                            "LootrBarrelSecretButton still active at 22t")
                    || !GameTestBlockSupport.checkProperty(helper, openedBarrelPos, AbstractHorizontalButton.PRESSED, true,
                            "LootrOpenedBarrelSecretButton still active at 22t")) {
                return;
            }
        });
        helper.runAtTickTime(32, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, barrelPos, AbstractHorizontalButton.PRESSED, false,
                    "LootrBarrelSecretButton auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, barrelPos, Direction.NORTH, 0, 0,
                            "LootrBarrelSecretButton signal reset")
                    || !GameTestBlockSupport.checkProperty(helper, openedBarrelPos, AbstractHorizontalButton.PRESSED, false,
                            "LootrOpenedBarrelSecretButton auto-released after 30t")
                    || !GameTestBlockSupport.checkSignal(helper, openedBarrelPos, Direction.NORTH, 0, 0,
                            "LootrOpenedBarrelSecretButton signal reset")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void animatedCompatButtonsBehaviorBlockEntityAndReset(GameTestHelper helper) {
        if (AdAstraBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1
                || BumblezoneBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1
                || BwgBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1
                || EternalStarlightBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1
                || RegionsUnexploredBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1
                || FriendsAndFoesBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 BlockEntityType per animated compat mod");
            return;
        }
        if (AdAstraButton.Variant.values().length == 0
                || BumblezoneAnimatedButton.Variant.values().length == 0
                || BwgArcaneButton.Variant.values().length == 0
                || EternalStarlightButton.Variant.values().length == 0
                || RegionsUnexploredBiomeButton.Variant.values().length == 0
                || CopperRodButton.Variant.values().length != 3
                || FriendsAndFoesBlocks.BLOCKS.getEntries().size() != 14) {
            GameTestBlockSupport.fail(helper, "Unexpected animated compat variant or FriendsAndFoes block count");
            return;
        }

        List<String> groupMods = List.of(
                AdAstraCompat.AD_ASTRA_MOD_ID,
                BumblezoneCompat.BUMBLEZONE_MOD_ID,
                BwgCompat.BWG_MOD_ID,
                EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID,
                RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID,
                FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID
        );
        for (String modId : groupMods) {
            if (!assertExpectedCompatModLoaded(helper, modId)) {
                return;
            }
        }

        List<PlacedAnimatedButton> placed = new ArrayList<>();
        int nextX = 1;
        if (IBServices.PLATFORM.isModLoaded(AdAstraCompat.AD_ASTRA_MOD_ID)) {
            Block block = AdAstraBlocks.DESH_AIRLOCK_CONSOLE_BUTTON.get();
            if (!(block instanceof AdAstraButton animated)) {
                GameTestBlockSupport.fail(helper, "Expected AdAstraButton for desh_airlock_console_button");
                return;
            }
            placed.add(new PlacedAnimatedButton("ad_astra:desh_airlock_console_button",
                    new BlockPos(nextX++, 2, 1), animated, AdAstraButtonBlockEntity.class,
                    animated.getVariant().restingLight(), animated.getVariant().pressedLight()));
        }
        if (IBServices.PLATFORM.isModLoaded(BumblezoneCompat.BUMBLEZONE_MOD_ID)) {
            Block block = BumblezoneBlocks.GLISTERING_HONEY_CRYSTAL_BUTTON.get();
            if (!(block instanceof BumblezoneAnimatedButton animated)) {
                GameTestBlockSupport.fail(helper, "Expected BumblezoneAnimatedButton for glistering_honey_crystal_button");
                return;
            }
            placed.add(new PlacedAnimatedButton("the_bumblezone:glistering_honey_crystal_button",
                    new BlockPos(nextX++, 2, 1), animated, BumblezoneAnimatedBlockEntity.class,
                    animated.getVariant().restingLight(), animated.getVariant().pressedLight()));
        }
        if (IBServices.PLATFORM.isModLoaded(BwgCompat.BWG_MOD_ID)) {
            Block block = BwgBlocks.BLUE_ENCHANTED_IMBUED_BUTTON.get();
            if (!(block instanceof BwgArcaneButton animated)) {
                GameTestBlockSupport.fail(helper, "Expected BwgArcaneButton for blue_enchanted_imbued_button");
                return;
            }
            placed.add(new PlacedAnimatedButton("biomeswevegone:blue_enchanted_imbued_button",
                    new BlockPos(nextX++, 2, 1), animated, BwgArcaneBlockEntity.class,
                    animated.getVariant().restingLight(), animated.getVariant().pressedLight()));
        }
        if (IBServices.PLATFORM.isModLoaded(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID)) {
            Block pulseBlock = EternalStarlightBlocks.BLUE_STARLIGHT_CRYSTAL_BUTTON.get();
            Block toggleBlock = EternalStarlightBlocks.ECLIPSE_CORE_BUTTON.get();
            if (!(pulseBlock instanceof EternalStarlightButton pulse)
                    || !(toggleBlock instanceof EternalStarlightButton toggle)) {
                GameTestBlockSupport.fail(helper, "Expected EternalStarlightButton instances");
                return;
            }
            placed.add(new PlacedAnimatedButton("eternal_starlight:blue_starlight_crystal_button",
                    new BlockPos(nextX++, 2, 1), pulse, EternalStarlightBlockEntity.class,
                    pulse.getVariant().restingLight(), pulse.getVariant().pressedLight()));
            placed.add(new PlacedAnimatedButton("eternal_starlight:eclipse_core_button",
                    new BlockPos(nextX++, 2, 1), toggle, EternalStarlightBlockEntity.class,
                    toggle.getVariant().restingLight(), toggle.getVariant().pressedLight()));
        }
        if (IBServices.PLATFORM.isModLoaded(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID)) {
            Block block = RegionsUnexploredBlocks.ASH_VENT_BUTTON.get();
            if (!(block instanceof RegionsUnexploredBiomeButton animated)) {
                GameTestBlockSupport.fail(helper, "Expected RegionsUnexploredBiomeButton for ash_vent_button");
                return;
            }
            placed.add(new PlacedAnimatedButton("regions_unexplored:ash_vent_button",
                    new BlockPos(nextX++, 2, 1), animated, RegionsUnexploredBiomeBlockEntity.class,
                    animated.getVariant().restingLight(), animated.getVariant().pressedLight()));
        }
        BlockPos crabEggPos = null;
        if (IBServices.PLATFORM.isModLoaded(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            Block rodBlock = FriendsAndFoesBlocks.EXPOSED_LIGHTNING_ROD_BUTTON.get();
            Block crabEggBlock = FriendsAndFoesBlocks.CRAB_EGG_SAFE_EMERGENCY_BUTTON.get();
            if (!(rodBlock instanceof CopperRodButton rod)
                    || !(crabEggBlock instanceof CrabEggSafeEmergencyButton)) {
                GameTestBlockSupport.fail(helper, "Expected CopperRodButton and CrabEggSafeEmergencyButton");
                return;
            }
            placed.add(new PlacedAnimatedButton("friendsandfoes:exposed_lightning_rod_button",
                    new BlockPos(nextX++, 2, 1), rod, CopperRodBlockEntity.class,
                    0, rod.getVariant().pressedLight()));
            crabEggPos = new BlockPos(nextX, 2, 1);
            helper.setBlock(crabEggPos.below(), Blocks.STONE);
            helper.setBlock(crabEggPos, crabEggBlock.defaultBlockState());
        }

        if (placed.isEmpty() && crabEggPos == null) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "animatedCompatButtonsBehaviorBlockEntityAndReset",
                    String.join(",", groupMods)
            );
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        int maxResetDelay = 0;
        for (PlacedAnimatedButton entry : placed) {
            helper.setBlock(entry.pos().below(), Blocks.STONE);
            helper.setBlock(entry.pos(), entry.button().defaultBlockState());
            if (!entry.blockEntityClass().isInstance(helper.getLevel().getBlockEntity(helper.absolutePos(entry.pos())))) {
                GameTestBlockSupport.fail(helper, "Expected " + entry.blockEntityClass().getSimpleName()
                        + " at " + entry.pos() + " for " + entry.label());
                return;
            }
            if (helper.getBlockState(entry.pos()).getLightEmission() != entry.restingLight()) {
                GameTestBlockSupport.fail(helper, "Resting light mismatch for " + entry.label());
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, entry.pos(), player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractButton.PRESSED, true,
                            entry.label() + " pressed")
                    || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.UP, 15, 15,
                            entry.label() + " active signal")) {
                return;
            }
            if (helper.getBlockState(entry.pos()).getLightEmission() != entry.pressedLight()) {
                GameTestBlockSupport.fail(helper, "Pressed light mismatch for " + entry.label());
                return;
            }
            if (entry.button().isToggleable()) {
                InteractionResult offRes = GameTestBlockSupport.useWithoutItemOnFace(
                        helper, entry.pos(), player, Direction.UP);
                if (!offRes.consumesAction()
                        || !GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractButton.PRESSED, false,
                                entry.label() + " toggle off")
                        || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.UP, 0, 0,
                                entry.label() + " toggle off signal")) {
                    return;
                }
            } else {
                maxResetDelay = Math.max(maxResetDelay, entry.button().getPressTicks() + 2);
            }
        }

        BlockPos finalCrabEggPos = crabEggPos;
        if (finalCrabEggPos != null) {
            InteractionResult openRes = GameTestBlockSupport.useWithoutItemOnFace(
                    helper, finalCrabEggPos, player, Direction.UP);
            if (!openRes.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, finalCrabEggPos, SafeEmergencyButton.STATE,
                            SEBStateEnum.OPEN, "crab_egg_safe_emergency_button opened")) {
                return;
            }
            InteractionResult pressRes = GameTestBlockSupport.useWithoutItemOnFace(
                    helper, finalCrabEggPos, player, Direction.UP);
            if (!pressRes.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, finalCrabEggPos, SafeEmergencyButton.STATE,
                            SEBStateEnum.PRESSED, "crab_egg_safe_emergency_button pressed")
                    || !GameTestBlockSupport.checkSignal(helper, finalCrabEggPos, Direction.UP, 15, 15,
                            "crab_egg_safe_emergency_button active signal")) {
                return;
            }
            maxResetDelay = Math.max(maxResetDelay, 12);
        }

        if (maxResetDelay <= 0) {
            helper.succeed();
            return;
        }
        helper.runAfterDelay(maxResetDelay, () -> {
            for (PlacedAnimatedButton entry : placed) {
                if (!entry.button().isToggleable()) {
                    if (!GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractButton.PRESSED, false,
                            entry.label() + " reset")
                            || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.UP, 0, 0,
                                    entry.label() + " signal reset")) {
                        return;
                    }
                }
            }
            if (finalCrabEggPos != null) {
                if (!GameTestBlockSupport.checkProperty(helper, finalCrabEggPos, SafeEmergencyButton.STATE,
                        SEBStateEnum.OPEN, "crab_egg_safe_emergency_button returned to OPEN")
                        || !GameTestBlockSupport.checkSignal(helper, finalCrabEggPos, Direction.UP, 0, 0,
                                "crab_egg_safe_emergency_button signal reset")) {
                    return;
                }
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void furnitureKitchenSecretButtonsInteractSignalAndReset(GameTestHelper helper) {
        if (CookingForBlockheadsBlocks.BLOCKS.getEntries().isEmpty()
                || McwFurnituresBlocks.BLOCKS.getEntries().isEmpty()
                || PfmCompatBlocks.BLOCKS.getEntries().isEmpty()
                || HandcraftedBlocks.BLOCKS.getEntries().isEmpty()) {
            GameTestBlockSupport.fail(helper, "Expected non-empty furniture and kitchen compat block registries");
            return;
        }

        List<String> groupMods = List.of(
                CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID,
                McwFurnituresCompat.MCW_FURNITURES_MOD_ID,
                PfmCompat.PFM_MOD_ID,
                HandcraftedCompat.HANDCRAFTED_MOD_ID
        );
        for (String modId : groupMods) {
            if (!assertExpectedCompatModLoaded(helper, modId)) {
                return;
            }
        }

        List<PlacedImmersiveButton> placed = new ArrayList<>();
        int nextX = 1;
        if (IBServices.PLATFORM.isModLoaded(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID)) {
            Block block = CookingForBlockheadsBlocks.CFB_TOASTER_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper, "Expected AbstractSecretButton for cfb_toaster_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("cookingforblockheads:cfb_toaster_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(McwFurnituresCompat.MCW_FURNITURES_MOD_ID)) {
            Block block = McwFurnituresBlocks.MCWFURNITURES_OAK_KITCHEN_SINK_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for mcwfurnitures_oak_kitchen_sink_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("mcwfurnitures:mcwfurnitures_oak_kitchen_sink_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(PfmCompat.PFM_MOD_ID)) {
            Block block = PfmCompatBlocks.PFM_IRON_MICROWAVE_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper, "Expected AbstractSecretButton for pfm_iron_microwave_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("pfm:pfm_iron_microwave_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(HandcraftedCompat.HANDCRAFTED_MOD_ID)) {
            Block block = HandcraftedBlocks.OVEN_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper, "Expected AbstractSecretButton for oven_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("handcrafted:oven_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }

        if (placed.isEmpty()) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "furnitureKitchenSecretButtonsInteractSignalAndReset",
                    String.join(",", groupMods)
            );
            return;
        }

        runGroupedSecretButtonBehaviorTest(helper, placed);
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void storageUtilityCompatButtonsInteractSignalAndReset(GameTestHelper helper) {
        if (StorageDrawersBlocks.BLOCKS.getEntries().isEmpty()
                || ToughAsNailsCompatBlocks.BLOCKS.getEntries().isEmpty()
                || McwLightsBlocks.BLOCKS.getEntries().isEmpty()) {
            GameTestBlockSupport.fail(helper, "Expected non-empty storage and utility compat block registries");
            return;
        }

        List<String> groupMods = List.of(
                StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID,
                ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID,
                McwLightsCompat.MCW_LIGHTS_MOD_ID
        );
        for (String modId : groupMods) {
            if (!assertExpectedCompatModLoaded(helper, modId)) {
                return;
            }
        }

        List<PlacedImmersiveButton> placed = new ArrayList<>();
        int nextX = 1;
        if (IBServices.PLATFORM.isModLoaded(StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID)) {
            Block block = StorageDrawersBlocks.STORAGEDRAWERS_CONTROLLER_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for storagedrawers_controller_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("storagedrawers:storagedrawers_controller_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID)) {
            Block block = ToughAsNailsCompatBlocks.TAN_TEMPERATURE_GAUGE_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for tan_temperature_gauge_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("toughasnails:tan_temperature_gauge_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(McwLightsCompat.MCW_LIGHTS_MOD_ID)) {
            Block block = McwLightsBlocks.MCWLIGHTS_WHITE_LAMP_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for mcwlights_white_lamp_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("mcwlights:mcwlights_white_lamp_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }

        if (placed.isEmpty()) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "storageUtilityCompatButtonsInteractSignalAndReset",
                    String.join(",", groupMods)
            );
            return;
        }

        runGroupedSecretButtonBehaviorTest(helper, placed);
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void themedDecorSecretButtonsInteractSignalAndReset(GameTestHelper helper) {
        if (CobblemonBlocks.BLOCKS.getEntries().isEmpty()
                || FishOfThievesBlocks.BLOCKS.getEntries().isEmpty()
                || GalosphereBlocks.BLOCKS.getEntries().isEmpty()
                || VineryBlocks.BLOCKS.getEntries().isEmpty()) {
            GameTestBlockSupport.fail(helper, "Expected non-empty themed decor compat block registries");
            return;
        }

        List<String> groupMods = List.of(
                CobblemonCompat.COBBLEMON_MOD_ID,
                FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
                GalosphereCompat.GALOSPHERE_MOD_ID,
                VineryCompat.VINERY_MOD_ID
        );
        for (String modId : groupMods) {
            if (!assertExpectedCompatModLoaded(helper, modId)) {
                return;
            }
        }

        List<PlacedImmersiveButton> placed = new ArrayList<>();
        int nextX = 1;
        if (IBServices.PLATFORM.isModLoaded(CobblemonCompat.COBBLEMON_MOD_ID)) {
            Block block = CobblemonBlocks.COBBLEMON_HEALING_MACHINE_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for cobblemon_healing_machine_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("cobblemon:cobblemon_healing_machine_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID)) {
            Block block = FishOfThievesBlocks.FISHOFTHIEVES_OAK_FISH_PLAQUE_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for fishofthieves_oak_fish_plaque_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("fishofthieves:fishofthieves_oak_fish_plaque_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(GalosphereCompat.GALOSPHERE_MOD_ID)) {
            Block block = GalosphereBlocks.GALOSPHERE_BURROW_ANCHOR_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for galosphere_burrow_anchor_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("galosphere:galosphere_burrow_anchor_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }
        if (IBServices.PLATFORM.isModLoaded(VineryCompat.VINERY_MOD_ID)) {
            Block block = VineryBlocks.VINERY_WINE_BOX_SECRET_BUTTON.get();
            if (!(block instanceof AbstractSecretButton secret)) {
                GameTestBlockSupport.fail(helper,
                        "Expected AbstractSecretButton for vinery_wine_box_secret_button");
                return;
            }
            placed.add(new PlacedImmersiveButton("vinery:vinery_wine_box_secret_button",
                    new BlockPos(nextX++, 2, 1), secret));
        }

        if (placed.isEmpty()) {
            succeedWithOptionalCompatFallback(
                    helper,
                    "themedDecorSecretButtonsInteractSignalAndReset",
                    String.join(",", groupMods)
            );
            return;
        }

        runGroupedSecretButtonBehaviorTest(helper, placed);
    }

    private static void runGroupedSecretButtonBehaviorTest(
            GameTestHelper helper,
            List<PlacedImmersiveButton> placed
    ) {
        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        int maxResetDelay = 0;
        for (PlacedImmersiveButton entry : placed) {
            helper.setBlock(entry.pos().below(), Blocks.STONE);
            helper.setBlock(entry.pos(), entry.button().defaultBlockState()
                    .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
            if (JadeDisguiseHelper.getCategory(entry.button()) != JadeDisguiseHelper.Category.SECRET_BUTTON) {
                GameTestBlockSupport.fail(helper, "Expected SECRET_BUTTON Jade category for " + entry.label());
                return;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(
                    helper, entry.pos(), player, Direction.NORTH);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractHorizontalButton.PRESSED, true,
                            entry.label() + " pressed")
                    || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.NORTH, 15, 15,
                            entry.label() + " active signal")) {
                return;
            }
            maxResetDelay = Math.max(maxResetDelay, entry.button().getPressTicks() + 2);
        }

        helper.runAfterDelay(maxResetDelay, () -> {
            for (PlacedImmersiveButton entry : placed) {
                if (!GameTestBlockSupport.checkProperty(helper, entry.pos(), AbstractHorizontalButton.PRESSED, false,
                        entry.label() + " reset")
                        || !GameTestBlockSupport.checkSignal(helper, entry.pos(), Direction.NORTH, 0, 0,
                                entry.label() + " signal reset")) {
                    return;
                }
            }
            helper.succeed();
        });
    }

    private static void succeedWithOptionalCompatFallback(
            GameTestHelper helper,
            String testName,
            String missingMods
    ) {
        LOGGER.info(
                "[IB_COMPAT_FALLBACK] test={} missingMods={} reason=optional_compat_mod_not_loaded",
                testName,
                missingMods
        );
        helper.succeed();
    }

    private static Set<String> getExpectedCompatMods() {
        String raw = System.getProperty(EXPECTED_COMPAT_MODS_PROPERTY, "");
        if (raw.isBlank()) {
            return Set.of();
        }
        Set<String> expected = new LinkedHashSet<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) {
                expected.add(trimmed);
            }
        }
        return expected;
    }

    private static boolean assertExpectedCompatModLoaded(GameTestHelper helper, String modId) {
        if (getExpectedCompatMods().contains(modId.toLowerCase(Locale.ROOT))
                && !IBServices.PLATFORM.isModLoaded(modId)) {
            GameTestBlockSupport.fail(helper, "Expected compat mod '" + modId + "' (configured via -D"
                    + EXPECTED_COMPAT_MODS_PROPERTY + ") to be loaded, but it is not loaded");
            return false;
        }
        return true;
    }

    private static boolean assertAllExpectedCompatModsLoaded(GameTestHelper helper) {
        for (String modId : getExpectedCompatMods()) {
            if (!IBServices.PLATFORM.isModLoaded(modId)) {
                GameTestBlockSupport.fail(helper, "Expected compat mod '" + modId + "' (configured via -D"
                        + EXPECTED_COMPAT_MODS_PROPERTY + ") to be loaded, but it is not loaded");
                return false;
            }
        }
        return true;
    }

    private record PlacedImmersiveButton(String label, BlockPos pos, AbstractHorizontalButton button) {
    }

    private record PlacedAnimatedButton(
            String label,
            BlockPos pos,
            AbstractAnimatedCompatButton button,
            Class<? extends AbstractAnimatedCompatBlockEntity> blockEntityClass,
            int restingLight,
            int pressedLight
    ) {
    }

    private static boolean verifyConditionalCompatEntry(
            GameTestHelper helper,
            RecipeManager recipeManager,
            String modId,
            ResourceLocation entryId
    ) {
        return verifyConditionalCompatEntry(helper, recipeManager, modId, entryId, entryId);
    }

    private static boolean verifyConditionalCompatEntry(
            GameTestHelper helper,
            RecipeManager recipeManager,
            String modId,
            ResourceLocation blockId,
            ResourceLocation recipeId
    ) {
        boolean modLoaded = IBServices.PLATFORM.isModLoaded(modId);
        boolean blockPresent = BuiltInRegistries.BLOCK.containsKey(blockId);
        boolean recipePresent = hasRecipe(recipeManager, recipeId);

        if (blockPresent != modLoaded) {
            GameTestBlockSupport.fail(helper, "Block " + blockId + " presence (" + blockPresent
                    + ") did not match mod '" + modId + "' loaded state (" + modLoaded + ")");
            return false;
        }
        if (recipePresent != modLoaded) {
            GameTestBlockSupport.fail(helper, "Recipe " + recipeId + " presence (" + recipePresent
                    + ") did not match mod '" + modId + "' loaded state (" + modLoaded + ")");
            return false;
        }
        return true;
    }

    private static boolean hasRecipe(RecipeManager recipeManager, ResourceLocation recipeId) {
        //? if >=1.21.4 {
        /*return recipeManager.byKey(ResourceKey.create(Registries.RECIPE, recipeId)).isPresent();
        *///?} else {
        return recipeManager.byKey(recipeId).isPresent();
        //?}
    }
}
