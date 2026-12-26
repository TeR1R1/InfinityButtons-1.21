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

        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.withDefaultNamespace("oak_button"),
                CraftingInput.of(1, 1, List.of(new ItemStack(Items.OAK_PLANKS))),
                Items.OAK_BUTTON, 4)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.withDefaultNamespace("stone_button"),
                CraftingInput.of(1, 1, List.of(new ItemStack(Items.STONE))),
                Items.STONE_BUTTON, 4)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.withDefaultNamespace("cherry_button"),
                CraftingInput.of(1, 1, List.of(new ItemStack(Items.CHERRY_PLANKS))),
                Items.CHERRY_BUTTON, 4)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.withDefaultNamespace("bamboo_button"),
                CraftingInput.of(1, 1, List.of(new ItemStack(Items.BAMBOO_PLANKS))),
                Items.BAMBOO_BUTTON, 4)) {
            return;
        }
        if (!verifyCraftingRecipe(helper, server, recipeManager,
                ResourceLocation.withDefaultNamespace("polished_blackstone_button"),
                CraftingInput.of(1, 1, List.of(new ItemStack(Items.POLISHED_BLACKSTONE))),
                Items.POLISHED_BLACKSTONE_BUTTON, 4)) {
            return;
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

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
