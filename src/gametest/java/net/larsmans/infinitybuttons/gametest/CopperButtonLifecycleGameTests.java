package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.advancement.WaxOffTrigger;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

import java.util.Optional;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class CopperButtonLifecycleGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void copperButtonRandomTickOxidationAndPressedPause(GameTestHelper helper) {
        BlockPos support1 = new BlockPos(1, 1, 1);
        BlockPos unpressedPos = new BlockPos(1, 2, 1);
        BlockPos support2 = new BlockPos(3, 1, 1);
        BlockPos pressedPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, support1, unpressedPos, InfinityButtonsBlocks.COPPER_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, support2, pressedPos, InfinityButtonsBlocks.COPPER_BUTTON.get());

        if (!helper.getBlockState(unpressedPos).isRandomlyTicking()) {
            GameTestBlockSupport.fail(helper, "Expected unpressed CopperButton to be randomly ticking");
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, pressedPos, player, Direction.UP);
        if (!GameTestBlockSupport.checkProperty(helper, pressedPos, AbstractButton.PRESSED, true, "Pressed CopperButton")) {
            return;
        }
        if (helper.getBlockState(pressedPos).isRandomlyTicking()) {
            GameTestBlockSupport.fail(helper, "Expected CopperButton oxidation random ticking to pause while PRESSED=true");
            return;
        }

        RandomSource random = RandomSource.create(42L);
        BlockPos absUnpressed = helper.absolutePos(unpressedPos);
        boolean oxidized = false;
        for (int i = 0; i < 500; i++) {
            BlockState current = helper.getBlockState(unpressedPos);
            if (current.is(InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get())) {
                oxidized = true;
                break;
            }
            current.randomTick(helper.getLevel(), absUnpressed, random);
        }

        if (!oxidized) {
            GameTestBlockSupport.fail(helper, "Expected CopperButton to oxidize to EXPOSED_COPPER_BUTTON via randomTick");
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void copperButtonWaxOnAndScrapeOxidation(GameTestHelper helper) {
        BlockPos support1 = new BlockPos(1, 1, 1);
        BlockPos waxPos = new BlockPos(1, 2, 1);
        BlockPos support2 = new BlockPos(3, 1, 1);
        BlockPos scrapePos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, support1, waxPos, InfinityButtonsBlocks.COPPER_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, support2, scrapePos, InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get());

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation waxOnId = ResourceLocation.withDefaultNamespace("husbandry/wax_on");

        ItemStack honeycomb = new ItemStack(Items.HONEYCOMB, 2);
        boolean waxed = GameTestBlockSupport.useItemOnBlock(helper, waxPos, player, honeycomb, Direction.UP);
        if (!waxed
                || !GameTestBlockSupport.checkBlock(helper, waxPos, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get(), "Waxed copper button")) {
            return;
        }
        if (honeycomb.getCount() != 1) {
            GameTestBlockSupport.fail(helper, "Expected honeycomb stack to shrink to 1, got " + honeycomb.getCount());
            return;
        }
        if (!GameTestBlockSupport.hasAdvancement(helper, player, waxOnId)) {
            GameTestBlockSupport.fail(helper, "Expected waxing CopperButton to award minecraft:husbandry/wax_on");
            return;
        }

        ItemStack axe = new ItemStack(Items.IRON_AXE);
        boolean scraped = GameTestBlockSupport.useItemOnBlock(helper, scrapePos, player, axe, Direction.UP);
        if (!scraped
                || !GameTestBlockSupport.checkBlock(helper, scrapePos, InfinityButtonsBlocks.COPPER_BUTTON.get(), "Scraped copper button")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void waxedCopperButtonDewaxTriggersAndHoneyBottleSticky(GameTestHelper helper) {
        BlockPos support1 = new BlockPos(1, 1, 1);
        BlockPos dewaxPos = new BlockPos(1, 2, 1);
        BlockPos support2 = new BlockPos(3, 1, 1);
        BlockPos stickyPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, support1, dewaxPos, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, support2, stickyPos, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get());

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation waxOffId = ResourceLocation.withDefaultNamespace("husbandry/wax_off");

        WaxOffTrigger waxOffTrigger = InfinityButtonsTriggers.WAX_OFF_TRIGGER.get();
        WaxOffTrigger.TriggerInstance triggerInstance = new WaxOffTrigger.TriggerInstance(Optional.empty());
        AdvancementHolder syntheticHolder = Advancement.Builder.advancement()
                .addCriterion("wax_off_test", new Criterion<>(waxOffTrigger, triggerInstance))
                .build(ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "gametest_wax_off_probe"));
        CriterionTrigger.Listener<WaxOffTrigger.TriggerInstance> listener =
                new CriterionTrigger.Listener<>(triggerInstance, syntheticHolder, "wax_off_test");

        waxOffTrigger.addPlayerListener(player.getAdvancements(), listener);
        try {
            ItemStack axe = new ItemStack(Items.IRON_AXE);
            boolean dewaxed = GameTestBlockSupport.useItemOnBlock(helper, dewaxPos, player, axe, Direction.UP);
            if (!dewaxed
                    || !GameTestBlockSupport.checkBlock(helper, dewaxPos, InfinityButtonsBlocks.COPPER_BUTTON.get(), "Dewaxed copper button")) {
                return;
            }
            if (!player.getAdvancements().getOrStartProgress(syntheticHolder).isDone()) {
                GameTestBlockSupport.fail(helper, "Expected WAX_OFF_TRIGGER to fire when dewaxing WaxedCopperButton");
                return;
            }
            if (!GameTestBlockSupport.hasAdvancement(helper, player, waxOffId)) {
                GameTestBlockSupport.fail(helper, "Expected dewaxing WaxedCopperButton to award minecraft:husbandry/wax_off");
                return;
            }
        } finally {
            waxOffTrigger.removePlayerListener(player.getAdvancements(), listener);
        }

        ItemStack honeyBottle = new ItemStack(Items.HONEY_BOTTLE, 1);
        boolean madeSticky = GameTestBlockSupport.useItemOnBlock(helper, stickyPos, player, honeyBottle, Direction.UP);
        if (!madeSticky
                || !GameTestBlockSupport.checkBlock(helper, stickyPos, InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get(), "Sticky copper button")) {
            return;
        }
        ItemStack heldAfter = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!heldAfter.is(Items.GLASS_BOTTLE)) {
            GameTestBlockSupport.fail(helper, "Expected honey bottle to return GLASS_BOTTLE, got " + heldAfter);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void stickyCopperButtonToggleAndAxeUnstickResetsPressed(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(2, 1, 2);
        BlockPos buttonPos = new BlockPos(2, 2, 2);
        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "StickyCopperButton toggled on")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "StickyCopperButton active signal")) {
            return;
        }

        helper.runAfterDelay(55, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "StickyCopperButton persists without auto-reset")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "StickyCopperButton persistent signal")) {
                return;
            }

            ItemStack axe = new ItemStack(Items.IRON_AXE);
            boolean unstuck = GameTestBlockSupport.useItemOnBlock(helper, buttonPos, player, axe, Direction.UP);
            if (!unstuck
                    || !GameTestBlockSupport.checkBlock(helper, buttonPos, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get(), "Unstuck to WaxedCopperButton")
                    || !GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "Unstuck resets PRESSED=false")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "Unstuck signal cleared")) {
                return;
            }

            helper.succeed();
        });
    }
}
