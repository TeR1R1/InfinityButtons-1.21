package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.bop.BopBlockEntities;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopCompat;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyBlockEntity;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.create.CreateBlockEntities;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalAnimation;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalBlockEntity;
import net.larsmans.infinitybuttons.compat.create.CreateMechanicalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlockEntities;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightCompat;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenBlockEntity;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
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
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesCompat;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestCompat;
//?}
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
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;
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

import java.util.List;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
//? if neoforge && >=1.21.5 {
/*@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
*///?}
public final class CrossModCompatibilityGameTests {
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
                    "create_mechanical_buttons_state_shapes_signals_and_compat",
                    CrossModCompatibilityGameTests::createMechanicalButtonsStateShapesSignalsAndCompat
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
        RecipeManager recipeManager = helper.getLevel().getServer().getRecipeManager();

        if (!verifyConditionalCompatEntry(
                helper,
                recipeManager,
                CreateCompat.CREATE_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "cut_andesite_brick_secret_button")
        )) {
            return;
        }
        for (String mechId : List.of("brass_valve_button", "copper_pressure_valve_button", "andesite_mechanical_button")) {
            if (!verifyConditionalCompatEntry(
                    helper,
                    recipeManager,
                    CreateCompat.CREATE_MOD_ID,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, mechId)
            )) {
                return;
            }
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
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "blazier_button")
        ) || !verifyConditionalCompatEntry(
                helper,
                recipeManager,
                MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "nether_stove_secret_button")
        )) {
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
                "naga_trophy_button",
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
    public static void createMechanicalButtonsStateShapesSignalsAndCompat(GameTestHelper helper) {
        if (CreateBlockEntities.BLOCK_ENTITIES.getEntries().size() != 1) {
            GameTestBlockSupport.fail(helper, "Expected 1 Create mechanical BlockEntityType, found "
                    + CreateBlockEntities.BLOCK_ENTITIES.getEntries().size());
            return;
        }
        if (CreateMechanicalAnimation.easeOutBack(0.62f, 1.8f) <= 1.0f) {
            GameTestBlockSupport.fail(helper, "Expected CreateMechanicalAnimation.easeOutBack to overshoot 1.0");
            return;
        }
        BlockPos probePos = helper.absolutePos(new BlockPos(2, 2, 2));
        for (CreateMechanicalButton.MechanismStyle style : CreateMechanicalButton.MechanismStyle.values()) {
            for (AttachFace face : AttachFace.values()) {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    if (CreateMechanicalButton.shapeFor(face, facing, false).bounds()
                            .equals(CreateMechanicalButton.shapeFor(face, facing, true).bounds())) {
                        GameTestBlockSupport.fail(helper, "Expected pressed shape depression for " + style + " " + face + " " + facing);
                        return;
                    }
                }
            }
            // Verify particle burst and sound fallback resolution execute cleanly on live ServerLevel
            CreateMechanicalButton.spawnMechanicalParticlesForStyle(style, Direction.UP, helper.getLevel(), probePos, true);
            CreateMechanicalButton.spawnMechanicalParticlesForStyle(style, Direction.NORTH, helper.getLevel(), probePos, false);
            if (CreateMechanicalButton.resolveCreateSound(style.getCreateSoundPath(true), style.getFallbackSound(true)) == null
                    || CreateMechanicalButton.resolveCreateSound(style.getCreateSoundPath(false), style.getFallbackSound(false)) == null) {
                GameTestBlockSupport.fail(helper, "Resolved null sound for CreateMechanicalButton style " + style);
                return;
            }
        }

        if (IBServices.PLATFORM.isModLoaded(CreateCompat.CREATE_MOD_ID)) {
            BlockPos buttonPos = new BlockPos(2, 2, 2);
            helper.setBlock(buttonPos.below(), Blocks.STONE.defaultBlockState());
            helper.setBlock(buttonPos, CreateBlocks.BRASS_VALVE_BUTTON.get().defaultBlockState()
                    .setValue(CreateMechanicalButton.FACE, AttachFace.FLOOR)
                    .setValue(CreateMechanicalButton.FACING, Direction.NORTH));
            if (!(helper.getLevel().getBlockEntity(helper.absolutePos(buttonPos)) instanceof CreateMechanicalBlockEntity)) {
                GameTestBlockSupport.fail(helper, "Expected CreateMechanicalBlockEntity at " + buttonPos);
                return;
            }
            Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, buttonPos, CreateMechanicalButton.PRESSED, true,
                            "BrassValveButton pressed when Create is loaded")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15,
                            "BrassValveButton signal when Create is loaded")) {
                return;
            }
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

        // 4. If optional compat mod is loaded, verify full in-world placement, press, signal, and scheduled reset
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos propPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        ResourceLocation blazierId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "blazier_button");
        ResourceLocation jamJarId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "berry_jam_jar_button");
        Block targetBlock = null;
        if (IBServices.PLATFORM.isModLoaded(MyNethersDelightCompat.MY_NETHERS_DELIGHT_MOD_ID)
                && BuiltInRegistries.BLOCK.containsKey(blazierId)) {
            targetBlock = IBRegistrationHelpers.blockById(blazierId);
        } else if (IBServices.PLATFORM.isModLoaded(HandcraftedCompat.HANDCRAFTED_MOD_ID)
                && BuiltInRegistries.BLOCK.containsKey(jamJarId)) {
            targetBlock = IBRegistrationHelpers.blockById(jamJarId);
        }

        if (targetBlock instanceof AbstractHorizontalButton compatButton) {
            helper.setBlock(propPos, compatButton.defaultBlockState().setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
            Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, propPos, player, Direction.UP);
            if (!res.consumesAction()
                    || !GameTestBlockSupport.checkProperty(helper, propPos, AbstractHorizontalButton.PRESSED, true,
                            "Compat decorative button pressed")
                    || !GameTestBlockSupport.checkSignal(helper, propPos, Direction.UP, 15, 15,
                            "Compat decorative button signal")) {
                return;
            }
            helper.runAfterDelay(compatButton.getPressTicks() + 1, () -> {
                if (GameTestBlockSupport.checkProperty(helper, propPos, AbstractHorizontalButton.PRESSED, false,
                        "Compat decorative button reset")
                        && GameTestBlockSupport.checkSignal(helper, propPos, Direction.UP, 0, 0,
                                "Compat decorative button signal reset")) {
                    helper.succeed();
                }
            });
            return;
        }

        helper.succeed();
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

        if (!IBServices.PLATFORM.isModLoaded(BopCompat.BOP_MOD_ID)) {
            helper.succeed();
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

        if (!IBServices.PLATFORM.isModLoaded(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID)) {
            helper.succeed();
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
