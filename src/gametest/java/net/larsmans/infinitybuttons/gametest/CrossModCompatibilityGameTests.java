package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.jade.JadeDisguiseHelper;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && >=1.21.5 {
/*import net.minecraft.core.Holder;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
//? if neoforge && >=1.21.5 {
/*import net.minecraft.gametest.framework.FunctionGameTestInstance;
*///?}
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if neoforge && >=1.21.5 {
/*import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
*///?}
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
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

import java.util.List;
//? if neoforge && >=1.21.5 {
/*import java.util.function.Consumer;
*///?}

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
//? if neoforge && >=1.21.5 {
/*@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
*///?}
public final class CrossModCompatibilityGameTests {
    //? if neoforge && >=1.21.5 {
    /*private static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");

    private static final ResourceKey<Consumer<GameTestHelper>> SOFT_DEPENDENCY_ISOLATION =
            key("soft_dependency_helpers_work_without_optional_mods");
    private static final ResourceKey<Consumer<GameTestHelper>> CONDITIONAL_COMPAT_REGISTRATION =
            key("conditional_compat_blocks_and_recipes_match_loaded_mods");
    private static final ResourceKey<Consumer<GameTestHelper>> OPTIONAL_COMPAT_RUNTIME_SANITY =
            key("core_buttons_work_alongside_optional_compat_mods");
    *///?}

    private CrossModCompatibilityGameTests() {
    }

    //? if neoforge && >=1.21.5 {
    /*@SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            helper.register(SOFT_DEPENDENCY_ISOLATION,
                    CrossModCompatibilityGameTests::softDependencyHelpersWorkWithoutOptionalMods);
            helper.register(CONDITIONAL_COMPAT_REGISTRATION,
                    CrossModCompatibilityGameTests::conditionalCompatBlocksAndRecipesMatchLoadedMods);
            helper.register(OPTIONAL_COMPAT_RUNTIME_SANITY,
                    CrossModCompatibilityGameTests::coreButtonsWorkAlongsideOptionalCompatMods);
        });
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "cross_mod_compat")
        );
        register(event, environment, SOFT_DEPENDENCY_ISOLATION);
        register(event, environment, CONDITIONAL_COMPAT_REGISTRATION);
        register(event, environment, OPTIONAL_COMPAT_RUNTIME_SANITY);
    }

    private static ResourceKey<Consumer<GameTestHelper>> key(String path) {
        return ResourceKey.create(
                Registries.TEST_FUNCTION,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, path)
        );
    }

    private static void register(
            RegisterGameTestsEvent event,
            Holder<TestEnvironmentDefinition> environment,
            ResourceKey<Consumer<GameTestHelper>> functionKey
    ) {
        TestData<Holder<TestEnvironmentDefinition>> testData =
                new TestData<>(environment, EMPTY_STRUCTURE, 100, 0, true);
        event.registerTest(functionKey.location(), new FunctionGameTestInstance(functionKey, testData));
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
        )) {
            return;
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

    private static boolean verifyConditionalCompatEntry(
            GameTestHelper helper,
            RecipeManager recipeManager,
            String modId,
            ResourceLocation entryId
    ) {
        boolean modLoaded = IBServices.PLATFORM.isModLoaded(modId);
        boolean blockPresent = BuiltInRegistries.BLOCK.containsKey(entryId);
        boolean recipePresent = hasRecipe(recipeManager, entryId);

        if (blockPresent != modLoaded) {
            GameTestBlockSupport.fail(helper, "Block " + entryId + " presence (" + blockPresent
                    + ") did not match mod '" + modId + "' loaded state (" + modLoaded + ")");
            return false;
        }
        if (recipePresent != modLoaded) {
            GameTestBlockSupport.fail(helper, "Recipe " + entryId + " presence (" + recipePresent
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
