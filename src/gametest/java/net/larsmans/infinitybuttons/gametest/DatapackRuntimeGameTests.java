package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.advancement.WaxOffTrigger;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class DatapackRuntimeGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void serverLootTablesResolveForAllBlocksAndDropExpectedItems(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();

        int checkedBlocks = 0;
        for (RegistryEntry<? extends Block> holder : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = holder.get();
            checkedBlocks++;
            //? if >=1.21.4 {
            /*Optional<ResourceKey<LootTable>> lootKeyOpt = block.getLootTable();
            if (lootKeyOpt.isEmpty()) {
                fail(helper, "Expected non-empty loot table key for block " + holder.getId());
                return;
            }
            LootTable table = server.reloadableRegistries().getLootTable(lootKeyOpt.get());
            *///?} else {
            ResourceKey<LootTable> lootKey = block.getLootTable();
            LootTable table = server.reloadableRegistries().getLootTable(lootKey);
            //?}
            if (table == LootTable.EMPTY) {
                fail(helper, "Resolved LootTable.EMPTY for block " + holder.getId());
                return;
            }
        }

        if (checkedBlocks == 0) {
            fail(helper, "No blocks were registered in InfinityButtonsBlocks");
            return;
        }

        Vec3 origin = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
        if (!verifyBlockDrop(helper, level, origin,
                InfinityButtonsBlocks.POLISHED_BLACKSTONE_LARGE_BUTTON.get().defaultBlockState(),
                ItemStack.EMPTY,
                InfinityButtonsBlocks.POLISHED_BLACKSTONE_LARGE_BUTTON.get().asItem())) {
            return;
        }
        if (!verifyBlockDrop(helper, level, origin,
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().defaultBlockState(),
                ItemStack.EMPTY,
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().asItem())) {
            return;
        }
        if (!verifyBlockDrop(helper, level, origin,
                InfinityButtonsBlocks.COPPER_BUTTON.get().defaultBlockState(),
                new ItemStack(Items.IRON_PICKAXE),
                InfinityButtonsBlocks.COPPER_BUTTON.get().asItem())) {
            return;
        }
        if (!verifyBlockDrop(helper, level, origin,
                InfinityButtonsBlocks.WALL_TORCH_BUTTON.get().defaultBlockState(),
                ItemStack.EMPTY,
                InfinityButtonsBlocks.TORCH_BUTTON.get().asItem())) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void serverRecipesLoadModAndVanillaOverrideButtons(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        RecipeManager recipeManager = server.getRecipeManager();

        List<VanillaButtonOverrideExpectation> vanillaOverrides = new ArrayList<>(List.of(
                new VanillaButtonOverrideExpectation("oak_button", Items.OAK_PLANKS, Items.OAK_BUTTON),
                new VanillaButtonOverrideExpectation("spruce_button", Items.SPRUCE_PLANKS, Items.SPRUCE_BUTTON),
                new VanillaButtonOverrideExpectation("birch_button", Items.BIRCH_PLANKS, Items.BIRCH_BUTTON),
                new VanillaButtonOverrideExpectation("jungle_button", Items.JUNGLE_PLANKS, Items.JUNGLE_BUTTON),
                new VanillaButtonOverrideExpectation("acacia_button", Items.ACACIA_PLANKS, Items.ACACIA_BUTTON),
                new VanillaButtonOverrideExpectation("dark_oak_button", Items.DARK_OAK_PLANKS, Items.DARK_OAK_BUTTON),
                new VanillaButtonOverrideExpectation("mangrove_button", Items.MANGROVE_PLANKS, Items.MANGROVE_BUTTON),
                new VanillaButtonOverrideExpectation("cherry_button", Items.CHERRY_PLANKS, Items.CHERRY_BUTTON),
                new VanillaButtonOverrideExpectation("bamboo_button", Items.BAMBOO_PLANKS, Items.BAMBOO_BUTTON),
                new VanillaButtonOverrideExpectation("crimson_button", Items.CRIMSON_PLANKS, Items.CRIMSON_BUTTON),
                new VanillaButtonOverrideExpectation("warped_button", Items.WARPED_PLANKS, Items.WARPED_BUTTON),
                new VanillaButtonOverrideExpectation("stone_button", Items.STONE, Items.STONE_BUTTON),
                new VanillaButtonOverrideExpectation(
                        "polished_blackstone_button",
                        Items.POLISHED_BLACKSTONE,
                        Items.POLISHED_BLACKSTONE_BUTTON
                )
        ));
        //? if >=1.21.4 {
        /*vanillaOverrides.add(new VanillaButtonOverrideExpectation(
                "pale_oak_button",
                Items.PALE_OAK_PLANKS,
                Items.PALE_OAK_BUTTON
        ));
        *///?}
        for (VanillaButtonOverrideExpectation override : vanillaOverrides) {
            if (!verifyCraftingRecipe(helper, server, recipeManager,
                    ResourceLocation.withDefaultNamespace(override.recipePath()),
                    CraftingInput.of(1, 1, List.of(new ItemStack(override.ingredient()))),
                    override.result(), 4)) {
                return;
            }
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "copper_button"),
                CraftingInput.of(2, 1, List.of(new ItemStack(Items.COPPER_BLOCK), new ItemStack(Items.STONE_BUTTON))),
                InfinityButtonsBlocks.COPPER_BUTTON.get().asItem(), 2)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "polished_blackstone_large_button"),
                CraftingInput.of(2, 1, List.of(
                        new ItemStack(Items.POLISHED_BLACKSTONE_BUTTON),
                        new ItemStack(Items.POLISHED_BLACKSTONE_BUTTON))),
                InfinityButtonsBlocks.POLISHED_BLACKSTONE_LARGE_BUTTON.get().asItem(), 1)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "oak_large_button"),
                CraftingInput.of(2, 1, List.of(new ItemStack(Items.OAK_BUTTON), new ItemStack(Items.OAK_BUTTON))),
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().asItem(), 1)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "red_emergency_button"),
                CraftingInput.of(2, 1, List.of(new ItemStack(Items.RED_DYE), new ItemStack(Items.STONE_BUTTON))),
                InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get().asItem(), 1)) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void emergencyButtonPressTriggersEmergencyAdvancement(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get().defaultBlockState());

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "emergency");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Advancement " + advancementId + " should not be granted before pressing emergency button");
            return;
        }

        helper.useBlock(buttonPos, player);

        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Expected EMERGENCY_TRIGGER to grant advancement " + advancementId);
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void waxedCopperButtonAxeScrapeTriggersWaxOffAndVanillaAdvancement(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get().defaultBlockState());

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation waxOffId = ResourceLocation.withDefaultNamespace("husbandry/wax_off");
        AdvancementHolder vanillaWaxOff = helper.getLevel().getServer().getAdvancements().get(waxOffId);
        if (vanillaWaxOff == null) {
            fail(helper, "Vanilla advancement not found: " + waxOffId);
            return;
        }
        if (player.getAdvancements().getOrStartProgress(vanillaWaxOff).isDone()) {
            fail(helper, "Vanilla advancement " + waxOffId + " should not be granted before scraping wax");
            return;
        }

        WaxOffTrigger waxOffTrigger = InfinityButtonsTriggers.WAX_OFF_TRIGGER.get();
        WaxOffTrigger.TriggerInstance triggerInstance = new WaxOffTrigger.TriggerInstance(Optional.empty());
        AdvancementHolder probeAdvancement = Advancement.Builder.advancement()
                .addCriterion("wax_off_probe", waxOffTrigger.createCriterion(triggerInstance))
                .build(ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "gametest_wax_off_probe"));
        CriterionTrigger.Listener<WaxOffTrigger.TriggerInstance> listener =
                new CriterionTrigger.Listener<>(triggerInstance, probeAdvancement, "wax_off_probe");
        waxOffTrigger.addPlayerListener(player.getAdvancements(), listener);

        try {
            ItemStack axe = new ItemStack(Items.IRON_AXE);
            player.setItemInHand(InteractionHand.MAIN_HAND, axe);
            BlockPos absPos = helper.absolutePos(buttonPos);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
            var result = helper.getBlockState(buttonPos)
                    .useItemOn(axe, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);

            if (!result.consumesAction()) {
                fail(helper, "Expected axe scraping on WAXED_COPPER_BUTTON to consume action");
                return;
            }
            if (!helper.getBlockState(buttonPos).is(InfinityButtonsBlocks.COPPER_BUTTON.get())) {
                fail(helper, "Expected WAXED_COPPER_BUTTON to become COPPER_BUTTON after axe scrape");
                return;
            }
            if (!player.getAdvancements().getOrStartProgress(probeAdvancement).isDone()) {
                fail(helper, "Expected WAX_OFF_TRIGGER to fire when scraping WAXED_COPPER_BUTTON");
                return;
            }
            if (!player.getAdvancements().getOrStartProgress(vanillaWaxOff).isDone()) {
                fail(helper, "Expected scraping WAXED_COPPER_BUTTON to award " + waxOffId);
                return;
            }
        } finally {
            waxOffTrigger.removePlayerListener(player.getAdvancements(), listener);
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void copperButtonHoneycombWaxingAwardsVanillaWaxOnAdvancement(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.COPPER_BUTTON.get().defaultBlockState());

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation waxOnId = ResourceLocation.withDefaultNamespace("husbandry/wax_on");
        AdvancementHolder vanillaWaxOn = helper.getLevel().getServer().getAdvancements().get(waxOnId);
        if (vanillaWaxOn == null) {
            fail(helper, "Vanilla advancement not found: " + waxOnId);
            return;
        }
        if (player.getAdvancements().getOrStartProgress(vanillaWaxOn).isDone()) {
            fail(helper, "Vanilla advancement " + waxOnId + " should not be granted before waxing");
            return;
        }

        ItemStack honeycomb = new ItemStack(Items.HONEYCOMB);
        player.setItemInHand(InteractionHand.MAIN_HAND, honeycomb);
        BlockPos absPos = helper.absolutePos(buttonPos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
        var result = helper.getBlockState(buttonPos)
                .useItemOn(honeycomb, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);

        if (!result.consumesAction()) {
            fail(helper, "Expected honeycomb waxing on COPPER_BUTTON to consume action");
            return;
        }
        if (!helper.getBlockState(buttonPos).is(InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get())) {
            fail(helper, "Expected COPPER_BUTTON to become WAXED_COPPER_BUTTON after waxing");
            return;
        }
        if (!player.getAdvancements().getOrStartProgress(vanillaWaxOn).isDone()) {
            fail(helper, "Expected waxing COPPER_BUTTON to award " + waxOnId);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void doorbellAndDoorbellButtonPressGrantDingDongAdvancement(GameTestHelper helper) {
        BlockPos bellSupport = new BlockPos(1, 2, 2);
        BlockPos bellPos = new BlockPos(1, 2, 1);
        BlockPos btnSupport = new BlockPos(3, 2, 2);
        BlockPos btnPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeWallBlock(
                helper,
                bellSupport,
                bellPos,
                InfinityButtonsBlocks.DOORBELL.get().defaultBlockState().setValue(Doorbell.FACING, Direction.NORTH)
        );
        GameTestBlockSupport.placeWallBlock(
                helper,
                btnSupport,
                btnPos,
                InfinityButtonsBlocks.DOORBELL_BUTTON.get().defaultBlockState().setValue(DoorbellButton.FACING, Direction.NORTH)
        );

        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "ding_dong");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }

        if (!verifyDoorbellPressGrantsAdvancement(helper, bellPos, advancement, advancementId, "doorbell")) {
            return;
        }
        if (!verifyDoorbellPressGrantsAdvancement(helper, btnPos, advancement, advancementId, "doorbell_button")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void buttonInventoryPickupGrantsFirstButtonAdvancement(GameTestHelper helper) {
        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "first_button");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Advancement " + advancementId + " should not be granted before receiving a button item");
            return;
        }

        ItemStack stack = new ItemStack(InfinityButtonsBlocks.IRON_BUTTON.get());
        if (!player.getInventory().add(stack)) {
            fail(helper, "Failed to add IRON_BUTTON to mock player inventory");
            return;
        }
        player.inventoryMenu.broadcastChanges();

        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Expected adding IRON_BUTTON to inventory to grant advancement " + advancementId);
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonAndLeverPlacementGrantLetterButtonAdvancement(GameTestHelper helper) {
        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "letter_button");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }

        if (!verifyBlockPlacementGrantsAdvancement(
                helper,
                new BlockPos(1, 1, 1),
                new BlockPos(1, 2, 1),
                InfinityButtonsBlocks.LETTER_BUTTON.get(),
                advancement,
                advancementId,
                "letter_button")) {
            return;
        }
        if (!verifyBlockPlacementGrantsAdvancement(
                helper,
                new BlockPos(3, 1, 1),
                new BlockPos(3, 2, 1),
                InfinityButtonsBlocks.LETTER_LEVER.get(),
                advancement,
                advancementId,
                "letter_lever")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void secretButtonPlacementGrantsSecretButtonAdvancement(GameTestHelper helper) {
        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "secret_button");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }

        if (!verifyBlockPlacementGrantsAdvancement(
                helper,
                new BlockPos(1, 1, 1),
                new BlockPos(1, 2, 1),
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get(),
                advancement,
                advancementId,
                "bookshelf_secret_button")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void honeyBottleOnWaxedCopperButtonGrantsStickyAdvancement(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get().defaultBlockState());

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        BlockPos absPos = helper.absolutePos(buttonPos);
        player.setPos(absPos.getX() + 0.5, absPos.getY(), absPos.getZ() + 2.5);

        ResourceLocation advancementId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "sticky");
        AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(advancementId);
        if (advancement == null) {
            fail(helper, "Advancement not found: " + advancementId);
            return;
        }
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Advancement " + advancementId + " should not be granted before applying honey bottle");
            return;
        }

        ItemStack honeyBottle = new ItemStack(Items.HONEY_BOTTLE);
        player.setItemInHand(InteractionHand.MAIN_HAND, honeyBottle);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
        var result = player.gameMode.useItemOn(player, helper.getLevel(), honeyBottle, InteractionHand.MAIN_HAND, hit);

        if (!result.consumesAction()) {
            fail(helper, "Expected using HONEY_BOTTLE on WAXED_COPPER_BUTTON via ServerPlayerGameMode.useItemOn to consume action");
            return;
        }
        if (!helper.getBlockState(buttonPos).is(InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get())) {
            fail(helper, "Expected WAXED_COPPER_BUTTON to become STICKY_COPPER_BUTTON after applying honey bottle");
            return;
        }
        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Expected applying HONEY_BOTTLE to WAXED_COPPER_BUTTON to grant advancement " + advancementId);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void serverStonecuttingRecipesLoadAndAssembleExpectedButtons(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        RecipeManager recipeManager = server.getRecipeManager();

        List<StonecuttingRecipeExpectation> expectations = List.of(
                new StonecuttingRecipeExpectation(
                        "andesite_button_from_andesite_stonecutting",
                        Items.ANDESITE,
                        InfinityButtonsBlocks.ANDESITE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "calcite_button_from_calcite_stonecutting",
                        Items.CALCITE,
                        InfinityButtonsBlocks.CALCITE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "dark_prismarine_button_from_dark_prismarine_stonecutting",
                        Items.DARK_PRISMARINE,
                        InfinityButtonsBlocks.DARK_PRISMARINE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "deepslate_button_from_deepslate_stonecutting",
                        Items.DEEPSLATE,
                        InfinityButtonsBlocks.DEEPSLATE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "diorite_button_from_diorite_stonecutting",
                        Items.DIORITE,
                        InfinityButtonsBlocks.DIORITE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "dripstone_button_from_dripstone_block_stonecutting",
                        Items.DRIPSTONE_BLOCK,
                        InfinityButtonsBlocks.DRIPSTONE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "granite_button_from_granite_stonecutting",
                        Items.GRANITE,
                        InfinityButtonsBlocks.GRANITE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "polished_blackstone_button_from_polished_blackstone_stonecutting",
                        Items.POLISHED_BLACKSTONE,
                        Items.POLISHED_BLACKSTONE_BUTTON,
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "prismarine_brick_button_from_prismarine_bricks_stonecutting",
                        Items.PRISMARINE_BRICKS,
                        InfinityButtonsBlocks.PRISMARINE_BRICK_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "prismarine_button_from_prismarine_stonecutting",
                        Items.PRISMARINE,
                        InfinityButtonsBlocks.PRISMARINE_BUTTON.get().asItem(),
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "stone_button_from_stone_stonecutting",
                        Items.STONE,
                        Items.STONE_BUTTON,
                        8
                ),
                new StonecuttingRecipeExpectation(
                        "tuff_button_from_tuff_stonecutting",
                        Items.TUFF,
                        InfinityButtonsBlocks.TUFF_BUTTON.get().asItem(),
                        8
                )
        );

        for (StonecuttingRecipeExpectation expectation : expectations) {
            ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                    InfinityButtons.MOD_ID,
                    expectation.recipePath()
            );
            if (!verifyStonecuttingRecipe(
                    helper,
                    server,
                    recipeManager,
                    recipeId,
                    new SingleRecipeInput(new ItemStack(expectation.ingredient())),
                    expectation.result(),
                    expectation.count())) {
                return;
            }
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void toolRestrictedButtonsRequireCorrectToolForDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 origin = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);

        List<Block> restrictedBlocks = List.of(
                InfinityButtonsBlocks.COPPER_BUTTON.get(),
                InfinityButtonsBlocks.IRON_BUTTON.get(),
                InfinityButtonsBlocks.BRICK_SECRET_BUTTON.get(),
                InfinityButtonsBlocks.STONE_BRICK_SECRET_BUTTON.get()
        );

        ItemStack emptyHand = ItemStack.EMPTY;
        ItemStack wrongTool = new ItemStack(Items.IRON_SHOVEL);
        ItemStack correctTool = new ItemStack(Items.IRON_PICKAXE);

        for (Block block : restrictedBlocks) {
            BlockState state = block.defaultBlockState();
            if (!state.requiresCorrectToolForDrops()) {
                fail(helper, "Expected block " + block + " to require correct tool for drops");
                return;
            }

            player.setItemInHand(InteractionHand.MAIN_HAND, emptyHand);
            if (emptyHand.isCorrectToolForDrops(state) || player.hasCorrectToolForDrops(state)) {
                fail(helper, "Expected empty hand to NOT satisfy correct tool for " + block);
                return;
            }

            player.setItemInHand(InteractionHand.MAIN_HAND, wrongTool);
            if (wrongTool.isCorrectToolForDrops(state) || player.hasCorrectToolForDrops(state)) {
                fail(helper, "Expected IRON_SHOVEL to NOT satisfy correct tool for " + block);
                return;
            }

            player.setItemInHand(InteractionHand.MAIN_HAND, correctTool);
            if (!correctTool.isCorrectToolForDrops(state) || !player.hasCorrectToolForDrops(state)) {
                fail(helper, "Expected IRON_PICKAXE to satisfy correct tool for " + block);
                return;
            }

            if (!verifyBlockDrop(helper, level, origin, state, correctTool, block.asItem())) {
                return;
            }
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void rootAdvancementLoadsWithoutParentAndTriggersOnInventoryChange(GameTestHelper helper) {
        ResourceLocation rootId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "root");
        AdvancementHolder rootAdvancement = helper.getLevel().getServer().getAdvancements().get(rootId);
        if (rootAdvancement == null) {
            fail(helper, "Root advancement not found: " + rootId);
            return;
        }
        if (rootAdvancement.value().parent().isPresent()) {
            fail(helper, "Expected root advancement " + rootId + " to have no parent, got "
                    + rootAdvancement.value().parent().get());
            return;
        }

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        if (player.getAdvancements().getOrStartProgress(rootAdvancement).isDone()) {
            fail(helper, "Advancement " + rootId + " should not be granted before inventory change");
            return;
        }

        if (!player.getInventory().add(new ItemStack(Items.STONE))) {
            fail(helper, "Failed to add STONE to mock player inventory");
            return;
        }
        player.inventoryMenu.broadcastChanges();

        if (!player.getAdvancements().getOrStartProgress(rootAdvancement).isDone()) {
            fail(helper, "Expected inventory change to grant root advancement " + rootId);
            return;
        }

        helper.succeed();
    }

    private static boolean verifyBlockPlacementGrantsAdvancement(
            GameTestHelper helper,
            BlockPos supportPos,
            BlockPos targetPos,
            Block expectedBlock,
            AdvancementHolder advancement,
            ResourceLocation advancementId,
            String blockLabel
    ) {
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(targetPos, Blocks.AIR);

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        BlockPos absSupport = helper.absolutePos(supportPos);
        player.setPos(absSupport.getX() + 0.5, absSupport.getY() + 1.0, absSupport.getZ() + 2.5);

        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Advancement " + advancementId + " should not be granted before placing " + blockLabel);
            return false;
        }

        ItemStack stack = new ItemStack(expectedBlock);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(
                new Vec3(absSupport.getX() + 0.5, absSupport.getY() + 1.0, absSupport.getZ() + 0.5),
                Direction.UP,
                absSupport,
                false
        );
        var result = player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction()) {
            fail(helper, "Expected placing " + blockLabel + " via ServerPlayerGameMode.useItemOn to consume action");
            return false;
        }
        if (!helper.getBlockState(targetPos).is(expectedBlock)) {
            fail(helper, "Expected " + blockLabel + " to be placed at " + targetPos
                    + ", got " + helper.getBlockState(targetPos).getBlock());
            return false;
        }
        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Expected placing " + blockLabel + " to grant advancement " + advancementId);
            return false;
        }
        return true;
    }

    private record VanillaButtonOverrideExpectation(String recipePath, Item ingredient, Item result) {
    }

    private record StonecuttingRecipeExpectation(String recipePath, Item ingredient, Item result, int count) {
    }

    private static boolean verifyDoorbellPressGrantsAdvancement(
            GameTestHelper helper,
            BlockPos relativePos,
            AdvancementHolder advancement,
            ResourceLocation advancementId,
            String blockLabel
    ) {
        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Advancement " + advancementId + " should not be granted before pressing " + blockLabel);
            return false;
        }

        BlockPos absPos = helper.absolutePos(relativePos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.NORTH, absPos, false);
        var result = player.gameMode.useItemOn(player, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
        if (!result.consumesAction()) {
            fail(helper, "Expected pressing " + blockLabel + " via ServerPlayerGameMode.useItemOn to consume action");
            return false;
        }
        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            fail(helper, "Expected pressing " + blockLabel + " to grant advancement " + advancementId);
            return false;
        }
        return true;
    }

    private static boolean verifyBlockDrop(
            GameTestHelper helper,
            ServerLevel level,
            Vec3 origin,
            BlockState state,
            ItemStack tool,
            Item expectedDrop
    ) {
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, origin)
                .withParameter(LootContextParams.TOOL, tool);
        List<ItemStack> drops = state.getDrops(params);
        if (drops.size() != 1 || !drops.get(0).is(expectedDrop) || drops.get(0).getCount() != 1) {
            fail(helper, "Expected drop 1x " + expectedDrop + " for " + state.getBlock() + ", got " + drops);
            return false;
        }
        return true;
    }

    private static boolean verifyCraftingRecipe(
            GameTestHelper helper,
            MinecraftServer server,
            RecipeManager recipeManager,
            ResourceLocation recipeId,
            CraftingInput input,
            Item expectedItem,
            int expectedCount
    ) {
        //? if >=1.21.4 {
        /*Optional<RecipeHolder<?>> holderOpt = recipeManager.byKey(ResourceKey.create(Registries.RECIPE, recipeId));
        *///?} else {
        Optional<RecipeHolder<?>> holderOpt = recipeManager.byKey(recipeId);
        //?}
        if (holderOpt.isEmpty()) {
            fail(helper, "Recipe not loaded in RecipeManager: " + recipeId);
            return false;
        }
        if (!(holderOpt.get().value() instanceof CraftingRecipe craftingRecipe)) {
            fail(helper, "Expected CraftingRecipe for " + recipeId + ", got " + holderOpt.get().value().getClass().getSimpleName());
            return false;
        }
        if (!craftingRecipe.matches(input, helper.getLevel())) {
            fail(helper, "CraftingRecipe " + recipeId + " did not match expected input");
            return false;
        }
        ItemStack output = craftingRecipe.assemble(input, server.registryAccess());
        if (!output.is(expectedItem) || output.getCount() != expectedCount) {
            fail(helper, "Recipe " + recipeId + " produced " + output + ", expected " + expectedCount + "x " + expectedItem);
            return false;
        }
        return true;
    }

    private static boolean verifyStonecuttingRecipe(
            GameTestHelper helper,
            MinecraftServer server,
            RecipeManager recipeManager,
            ResourceLocation recipeId,
            SingleRecipeInput input,
            Item expectedItem,
            int expectedCount
    ) {
        //? if >=1.21.4 {
        /*Optional<RecipeHolder<?>> holderOpt = recipeManager.byKey(ResourceKey.create(Registries.RECIPE, recipeId));
        *///?} else {
        Optional<RecipeHolder<?>> holderOpt = recipeManager.byKey(recipeId);
        //?}
        if (holderOpt.isEmpty()) {
            fail(helper, "Stonecutting recipe not loaded in RecipeManager: " + recipeId);
            return false;
        }
        if (!(holderOpt.get().value() instanceof StonecutterRecipe stonecutterRecipe)) {
            fail(helper, "Expected StonecutterRecipe for " + recipeId + ", got "
                    + holderOpt.get().value().getClass().getSimpleName());
            return false;
        }
        if (!stonecutterRecipe.matches(input, helper.getLevel())) {
            fail(helper, "StonecutterRecipe " + recipeId + " did not match expected input");
            return false;
        }
        ItemStack output = stonecutterRecipe.assemble(input, server.registryAccess());
        if (!output.is(expectedItem) || output.getCount() != expectedCount) {
            fail(helper, "Stonecutting recipe " + recipeId + " produced " + output
                    + ", expected " + expectedCount + "x " + expectedItem);
            return false;
        }
        return true;
    }

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
