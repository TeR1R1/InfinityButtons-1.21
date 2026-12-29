package net.larsmans.infinitybuttons.gametest;

//? if neoforge {
import net.larsmans.infinitybuttons.IBEvents;
//?}
//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
//? if neoforge && >=1.21.5 {
/*import net.minecraft.util.TriState;
*///?}
import net.minecraft.world.InteractionHand;
//? if fabric || >=1.21.4 {
/*import net.minecraft.world.InteractionResult;
*///?}
//? if <1.21.4 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.common.util.TriState;
//?}
//? if neoforge {
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
//?}
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class ButtonRegressionGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void redstoneTorchLightLevelsDependOnLit(GameTestHelper helper) {
        Block[] blocks = new Block[]{
                InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get(),
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get(),
                InfinityButtonsBlocks.REDSTONE_TORCH_LEVER.get(),
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get()
        };

        for (Block block : blocks) {
            BlockState unlit = block.defaultBlockState();
            BlockState lit = unlit.setValue(RedstoneTorchButton.LIT, true);
            if (unlit.getLightEmission() != 0) {
                fail(helper, "Expected unlit light emission 0 for " + block + ", got " + unlit.getLightEmission());
                return;
            }
            if (lit.getLightEmission() != 7) {
                fail(helper, "Expected lit light emission 7 for " + block + ", got " + lit.getLightEmission());
                return;
            }
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonsDoNotOcclude(GameTestHelper helper) {
        if (InfinityButtonsBlocks.LETTER_BUTTON.get().defaultBlockState().canOcclude()) {
            fail(helper, "Expected LETTER_BUTTON to have noOcclusion()");
            return;
        }
        if (InfinityButtonsBlocks.LETTER_LEVER.get().defaultBlockState().canOcclude()) {
            fail(helper, "Expected LETTER_LEVER to have noOcclusion()");
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void waterloggedPrismarineButtonLeavesWaterWhenSupportBroken(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);

        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.PRISMARINE_BUTTON.get().defaultBlockState()
                .setValue(PrismarineButton.FACE, AttachFace.FLOOR)
                .setValue(PrismarineButton.WATERLOGGED, true));

        helper.setBlock(supportPos, Blocks.AIR);

        BlockState remaining = helper.getBlockState(buttonPos);
        if (!remaining.is(Blocks.WATER)) {
            fail(helper, "Expected water source at " + buttonPos + " after support removal, got " + remaining);
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void torchLeversToggleWithoutAutoResetAndWallShapeMatchesVanilla(GameTestHelper helper) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockState wallState = InfinityButtonsBlocks.WALL_TORCH_BUTTON.get().defaultBlockState()
                    .setValue(AbstractHorizontalButton.FACING, dir);
            if (!wallState.getShape(helper.getLevel(), BlockPos.ZERO).equals(WallTorchBlock.getShape(wallState))) {
                fail(helper, "WallTorchButton shape mismatch for direction " + dir);
                return;
            }
        }

        BlockPos torchSupport = new BlockPos(1, 1, 1);
        BlockPos torchLeverPos = new BlockPos(1, 2, 1);
        BlockPos redstoneSupport = new BlockPos(3, 1, 1);
        BlockPos redstoneLeverPos = new BlockPos(3, 2, 1);

        helper.setBlock(torchSupport, Blocks.STONE);
        helper.setBlock(torchLeverPos, InfinityButtonsBlocks.TORCH_LEVER.get().defaultBlockState());
        helper.setBlock(redstoneSupport, Blocks.STONE);
        helper.setBlock(redstoneLeverPos, InfinityButtonsBlocks.REDSTONE_TORCH_LEVER.get().defaultBlockState());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(torchLeverPos, player);
        helper.useBlock(redstoneLeverPos, player);

        if (!helper.getBlockState(torchLeverPos).getValue(TorchButton.PRESSED)) {
            fail(helper, "Expected TORCH_LEVER to toggle ON");
            return;
        }
        if (!helper.getBlockState(redstoneLeverPos).getValue(RedstoneTorchButton.LIT)) {
            fail(helper, "Expected REDSTONE_TORCH_LEVER to toggle LIT");
            return;
        }

        helper.runAfterDelay(65, () -> {
            if (!helper.getBlockState(torchLeverPos).getValue(TorchButton.PRESSED)) {
                fail(helper, "TORCH_LEVER unexpectedly auto-reset");
                return;
            }
            if (!helper.getBlockState(redstoneLeverPos).getValue(RedstoneTorchButton.LIT)) {
                fail(helper, "REDSTONE_TORCH_LEVER unexpectedly auto-reset");
                return;
            }

            helper.useBlock(torchLeverPos, player);
            helper.useBlock(redstoneLeverPos, player);

            if (helper.getBlockState(torchLeverPos).getValue(TorchButton.PRESSED)) {
                fail(helper, "Expected TORCH_LEVER to toggle OFF");
                return;
            }
            if (helper.getBlockState(redstoneLeverPos).getValue(RedstoneTorchButton.LIT)) {
                fail(helper, "Expected REDSTONE_TORCH_LEVER to toggle UNLIT");
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void copperButtonItemAbilitiesAndFallbacks(GameTestHelper helper) {
        BlockPos support1 = new BlockPos(1, 1, 1);
        BlockPos pos1 = new BlockPos(1, 2, 1);
        BlockPos support2 = new BlockPos(2, 1, 1);
        BlockPos pos2 = new BlockPos(2, 2, 1);
        BlockPos support3 = new BlockPos(3, 1, 1);
        BlockPos pos3 = new BlockPos(3, 2, 1);

        helper.setBlock(support1, Blocks.STONE);
        helper.setBlock(pos1, InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get().defaultBlockState());
        helper.setBlock(support2, Blocks.STONE);
        helper.setBlock(pos2, InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get().defaultBlockState());
        helper.setBlock(support3, Blocks.STONE);
        helper.setBlock(pos3, InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get().defaultBlockState());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack axe = new ItemStack(Items.IRON_AXE);
        player.setItemInHand(InteractionHand.MAIN_HAND, axe);

        BlockPos abs1 = helper.absolutePos(pos1);
        BlockHitResult hit1 = new BlockHitResult(Vec3.atCenterOf(abs1), Direction.UP, abs1, false);
        var scrapeRes = helper.getBlockState(pos1)
                .useItemOn(axe, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit1);
        if (!scrapeRes.consumesAction() || !helper.getBlockState(pos1).is(InfinityButtonsBlocks.COPPER_BUTTON.get())) {
            fail(helper, "Expected axe to scrape EXPOSED_COPPER_BUTTON to COPPER_BUTTON");
            return;
        }
        if (axe.getDamageValue() != 1) {
            fail(helper, "Expected axe durability damage 1 after scraping, got " + axe.getDamageValue());
            return;
        }

        var fallbackRes = helper.getBlockState(pos1)
                .useItemOn(axe, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit1);
        //? if >=1.21.4 {
        /*if (fallbackRes != InteractionResult.TRY_WITH_EMPTY_HAND) {
            fail(helper, "Expected TRY_WITH_EMPTY_HAND on unaffected copper button, got " + fallbackRes);
            return;
        }
        *///?} else {
        if (fallbackRes != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            fail(helper, "Expected PASS_TO_DEFAULT_BLOCK_INTERACTION on unaffected copper button, got " + fallbackRes);
            return;
        }
        //?}

        BlockPos abs2 = helper.absolutePos(pos2);
        BlockHitResult hit2 = new BlockHitResult(Vec3.atCenterOf(abs2), Direction.UP, abs2, false);
        var dewaxRes = helper.getBlockState(pos2)
                .useItemOn(axe, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit2);
        if (!dewaxRes.consumesAction() || !helper.getBlockState(pos2).is(InfinityButtonsBlocks.COPPER_BUTTON.get())) {
            fail(helper, "Expected axe to dewax WAXED_COPPER_BUTTON to COPPER_BUTTON");
            return;
        }
        if (axe.getDamageValue() != 2) {
            fail(helper, "Expected axe durability damage 2 after dewaxing, got " + axe.getDamageValue());
            return;
        }

        BlockPos abs3 = helper.absolutePos(pos3);
        BlockHitResult hit3 = new BlockHitResult(Vec3.atCenterOf(abs3), Direction.UP, abs3, false);
        var unstickRes = helper.getBlockState(pos3)
                .useItemOn(axe, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit3);
        if (!unstickRes.consumesAction() || !helper.getBlockState(pos3).is(InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get())) {
            fail(helper, "Expected axe to unstick STICKY_COPPER_BUTTON to WAXED_COPPER_BUTTON");
            return;
        }
        if (axe.getDamageValue() != 3) {
            fail(helper, "Expected axe durability damage 3 after unsticking, got " + axe.getDamageValue());
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void adventureModeSyncAndSneakEventGuard(GameTestHelper helper) {
        Player survivalPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        GameType.SURVIVAL.updatePlayerAbilities(survivalPlayer.getAbilities());
        Player adventurePlayer = helper.makeMockPlayer(GameType.ADVENTURE);
        GameType.ADVENTURE.updatePlayerAbilities(adventurePlayer.getAbilities());

        if (!LetterButton.canEdit(survivalPlayer)) {
            fail(helper, "Expected survival player to be able to edit LetterButton");
            return;
        }
        if (LetterButton.canEdit(adventurePlayer)) {
            fail(helper, "Expected adventure player not to be able to edit LetterButton");
            return;
        }

        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos sebPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(sebPos, InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get().defaultBlockState());

        adventurePlayer.setShiftKeyDown(true);
        helper.useBlock(sebPos, adventurePlayer);
        if (helper.getBlockState(sebPos).getValue(SafeEmergencyButton.STATE) != SEBStateEnum.CLOSED) {
            fail(helper, "Adventure player should not be able to open SafeEmergencyButton case");
            return;
        }

        //? if neoforge {
        BlockPos absSeb = helper.absolutePos(sebPos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absSeb), Direction.UP, absSeb, false);

        survivalPlayer.setShiftKeyDown(false);
        PlayerInteractEvent.RightClickBlock standingEvent =
                new PlayerInteractEvent.RightClickBlock(survivalPlayer, InteractionHand.MAIN_HAND, absSeb, hit);
        IBEvents.onRightClickBlock(standingEvent);
        if (standingEvent.getUseBlock() != TriState.DEFAULT || standingEvent.getUseItem() != TriState.DEFAULT) {
            fail(helper, "Standing right-click should not override UseBlock/UseItem");
            return;
        }

        survivalPlayer.setShiftKeyDown(true);
        PlayerInteractEvent.RightClickBlock sneakingEvent =
                new PlayerInteractEvent.RightClickBlock(survivalPlayer, InteractionHand.MAIN_HAND, absSeb, hit);
        IBEvents.onRightClickBlock(sneakingEvent);
        if (sneakingEvent.getUseBlock() != TriState.TRUE || sneakingEvent.getUseItem() != TriState.FALSE) {
            fail(helper, "Sneaking right-click should override UseBlock=TRUE and UseItem=FALSE");
            return;
        }

        helper.useBlock(sebPos, survivalPlayer);
        //?} else {
        /*InteractionResult standingResult = GameTestBlockSupport.invokeUseBlockCallback(helper, sebPos, survivalPlayer, false);
        if (standingResult != InteractionResult.PASS) {
            fail(helper, "Standing right-click should return PASS from UseBlockCallback, got " + standingResult);
            return;
        }

        InteractionResult sneakingResult = GameTestBlockSupport.invokeUseBlockCallback(helper, sebPos, survivalPlayer, true);
        if (!sneakingResult.consumesAction()) {
            fail(helper, "Sneaking right-click should consume action via UseBlockCallback, got " + sneakingResult);
            return;
        }
        *///?}
        if (helper.getBlockState(sebPos).getValue(SafeEmergencyButton.STATE) != SEBStateEnum.OPEN) {
            fail(helper, "Survival player should be able to open SafeEmergencyButton case while sneaking");
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void supportBlockBreakCascadesAndClearsPressedRedstone(GameTestHelper helper) {
        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);

        // 1. DoorbellButton attached to wall
        BlockPos doorbellWallPos = new BlockPos(1, 2, 0);
        BlockPos doorbellPos = new BlockPos(1, 2, 1);
        BlockPos doorbellWireBase = new BlockPos(1, 1, 2);
        BlockPos doorbellWirePos = new BlockPos(1, 2, 2);
        helper.setBlock(doorbellWallPos, Blocks.STONE);
        helper.setBlock(doorbellPos, InfinityButtonsBlocks.DOORBELL_BUTTON.get().defaultBlockState()
                .setValue(DoorbellButton.FACING, Direction.SOUTH));
        helper.setBlock(doorbellWireBase, Blocks.STONE);
        helper.setBlock(doorbellWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, doorbellPos, player, Direction.SOUTH);
        if (!GameTestBlockSupport.checkProperty(helper, doorbellPos, DoorbellButton.PRESSED, true, "DoorbellButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, doorbellWirePos, RedStoneWireBlock.POWER, 15, "DoorbellButton wire powered")) {
            return;
        }
        helper.setBlock(doorbellWallPos, Blocks.AIR);
        if (!helper.getBlockState(doorbellPos).isAir()
                || !GameTestBlockSupport.checkProperty(helper, doorbellWirePos, RedStoneWireBlock.POWER, 0, "DoorbellButton wire cleared after support break")) {
            if (!helper.getBlockState(doorbellPos).isAir()) {
                fail(helper, "Expected DoorbellButton to break when wall support is removed, got " + helper.getBlockState(doorbellPos));
            }
            return;
        }

        // 2. TorchButton on floor
        BlockPos torchFloorPos = new BlockPos(3, 1, 1);
        BlockPos torchPos = new BlockPos(3, 2, 1);
        BlockPos torchWireBase = new BlockPos(3, 1, 2);
        BlockPos torchWirePos = new BlockPos(3, 2, 2);
        helper.setBlock(torchFloorPos, Blocks.STONE);
        helper.setBlock(torchPos, InfinityButtonsBlocks.TORCH_BUTTON.get().defaultBlockState());
        helper.setBlock(torchWireBase, Blocks.STONE);
        helper.setBlock(torchWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, torchPos, player, Direction.UP);
        if (!GameTestBlockSupport.checkProperty(helper, torchPos, TorchButton.PRESSED, true, "TorchButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, torchWirePos, RedStoneWireBlock.POWER, 15, "TorchButton wire powered")) {
            return;
        }
        helper.setBlock(torchFloorPos, Blocks.AIR);
        if (!helper.getBlockState(torchPos).isAir()
                || !GameTestBlockSupport.checkProperty(helper, torchWirePos, RedStoneWireBlock.POWER, 0, "TorchButton wire cleared after support break")) {
            if (!helper.getBlockState(torchPos).isAir()) {
                fail(helper, "Expected TorchButton to break when floor support is removed, got " + helper.getBlockState(torchPos));
            }
            return;
        }

        // 3. WallTorchButton on wall
        BlockPos wallTorchSupportPos = new BlockPos(1, 2, 4);
        BlockPos wallTorchPos = new BlockPos(1, 2, 3);
        BlockPos wallTorchWireBase = new BlockPos(2, 1, 3);
        BlockPos wallTorchWirePos = new BlockPos(2, 2, 3);
        helper.setBlock(wallTorchSupportPos, Blocks.STONE);
        helper.setBlock(wallTorchPos, InfinityButtonsBlocks.WALL_TORCH_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
        helper.setBlock(wallTorchWireBase, Blocks.STONE);
        helper.setBlock(wallTorchWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, wallTorchPos, player, Direction.NORTH);
        if (!GameTestBlockSupport.checkProperty(helper, wallTorchPos, TorchButton.PRESSED, true, "WallTorchButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, wallTorchWirePos, RedStoneWireBlock.POWER, 15, "WallTorchButton wire powered")) {
            return;
        }
        helper.setBlock(wallTorchSupportPos, Blocks.AIR);
        if (!helper.getBlockState(wallTorchPos).isAir()
                || !GameTestBlockSupport.checkProperty(helper, wallTorchWirePos, RedStoneWireBlock.POWER, 0, "WallTorchButton wire cleared after support break")) {
            if (!helper.getBlockState(wallTorchPos).isAir()) {
                fail(helper, "Expected WallTorchButton to break when wall support is removed, got " + helper.getBlockState(wallTorchPos));
            }
            return;
        }

        // 4. LanternButton hanging from ceiling support
        BlockPos lanternCeilingPos = new BlockPos(4, 3, 3);
        BlockPos lanternPos = new BlockPos(4, 2, 3);
        BlockPos lanternWireBase = new BlockPos(4, 1, 4);
        BlockPos lanternWirePos = new BlockPos(4, 2, 4);
        helper.setBlock(lanternCeilingPos, Blocks.STONE);
        helper.setBlock(lanternPos, InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState());
        helper.setBlock(lanternWireBase, Blocks.STONE);
        helper.setBlock(lanternWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, lanternPos, player, Direction.NORTH);
        if (!GameTestBlockSupport.checkProperty(helper, lanternPos, LanternButton.PRESSED, true, "LanternButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, lanternWirePos, RedStoneWireBlock.POWER, 15, "LanternButton wire powered")) {
            return;
        }
        helper.setBlock(lanternCeilingPos, Blocks.AIR);
        if (!helper.getBlockState(lanternPos).isAir()
                || !GameTestBlockSupport.checkProperty(helper, lanternWirePos, RedStoneWireBlock.POWER, 0, "LanternButton wire cleared after support break")) {
            if (!helper.getBlockState(lanternPos).isAir()) {
                fail(helper, "Expected LanternButton to break when ceiling support is removed, got " + helper.getBlockState(lanternPos));
            }
            return;
        }

        helper.succeed();
    }

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }
}
