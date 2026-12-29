package net.larsmans.infinitybuttons.gametest;

//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class TorchAndLanternChainGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void torchButtonAndWallTorchButtonSignalsAndTiming(GameTestHelper helper) {
        BlockPos floorSupport = new BlockPos(1, 1, 1);
        BlockPos floorTorch = new BlockPos(1, 2, 1);
        BlockPos wallSupport = new BlockPos(3, 2, 2);
        BlockPos wallTorch = new BlockPos(3, 2, 1);

        helper.setBlock(floorSupport, Blocks.STONE);
        helper.setBlock(floorTorch, InfinityButtonsBlocks.TORCH_BUTTON.get().defaultBlockState());
        GameTestBlockSupport.placeWallBlock(
                helper,
                wallSupport,
                wallTorch,
                InfinityButtonsBlocks.WALL_TORCH_BUTTON.get().defaultBlockState()
                        .setValue(AbstractHorizontalButton.FACING, Direction.NORTH)
        );

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, floorTorch, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, wallTorch, player, Direction.NORTH);

        // Floor torch: direct signal downward (direction == Direction.UP in getDirectSignal)
        if (!GameTestBlockSupport.checkProperty(helper, floorTorch, TorchButton.PRESSED, true, "TorchButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, floorTorch, Direction.UP, 15, 15, "TorchButton downward strong signal")
                || !GameTestBlockSupport.checkSignal(helper, floorTorch, Direction.NORTH, 15, 0, "TorchButton side weak signal")) {
            return;
        }
        // Wall torch facing NORTH: direct signal into SOUTH wall (direction == FACING == NORTH)
        if (!GameTestBlockSupport.checkProperty(helper, wallTorch, TorchButton.PRESSED, true, "WallTorchButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, wallTorch, Direction.NORTH, 15, 15, "WallTorchButton back strong signal")
                || !GameTestBlockSupport.checkSignal(helper, wallTorch, Direction.UP, 15, 0, "WallTorchButton non-back weak signal")) {
            return;
        }

        helper.runAfterDelay(49, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, floorTorch, TorchButton.PRESSED, true, "TorchButton at 49t")
                    || !GameTestBlockSupport.checkProperty(helper, wallTorch, TorchButton.PRESSED, true, "WallTorchButton at 49t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, floorTorch, TorchButton.PRESSED, false, "TorchButton released at 50t")
                        || !GameTestBlockSupport.checkProperty(helper, wallTorch, TorchButton.PRESSED, false, "WallTorchButton released at 50t")
                        || !GameTestBlockSupport.checkSignal(helper, floorTorch, Direction.UP, 0, 0, "TorchButton signal cleared")
                        || !GameTestBlockSupport.checkSignal(helper, wallTorch, Direction.NORTH, 0, 0, "WallTorchButton signal cleared")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void torchLeverAndWallTorchLeverPersistentToggle(GameTestHelper helper) {
        BlockPos floorSupport = new BlockPos(1, 1, 1);
        BlockPos floorLever = new BlockPos(1, 2, 1);
        BlockPos wallSupport = new BlockPos(3, 2, 2);
        BlockPos wallLever = new BlockPos(3, 2, 1);

        helper.setBlock(floorSupport, Blocks.STONE);
        helper.setBlock(floorLever, InfinityButtonsBlocks.TORCH_LEVER.get().defaultBlockState());
        GameTestBlockSupport.placeWallBlock(
                helper,
                wallSupport,
                wallLever,
                InfinityButtonsBlocks.WALL_TORCH_LEVER.get().defaultBlockState()
                        .setValue(AbstractHorizontalButton.FACING, Direction.NORTH)
        );

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, floorLever, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, wallLever, player, Direction.NORTH);

        helper.runAfterDelay(55, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, floorLever, TorchButton.PRESSED, true, "TorchLever persists")
                    || !GameTestBlockSupport.checkProperty(helper, wallLever, TorchButton.PRESSED, true, "WallTorchLever persists")
                    || !GameTestBlockSupport.checkSignal(helper, floorLever, Direction.UP, 15, 15, "TorchLever signal")
                    || !GameTestBlockSupport.checkSignal(helper, wallLever, Direction.NORTH, 15, 15, "WallTorchLever signal")) {
                return;
            }
            GameTestBlockSupport.useWithoutItemOnFace(helper, floorLever, player, Direction.UP);
            GameTestBlockSupport.useWithoutItemOnFace(helper, wallLever, player, Direction.NORTH);
            if (!GameTestBlockSupport.checkProperty(helper, floorLever, TorchButton.PRESSED, false, "TorchLever off")
                    || !GameTestBlockSupport.checkProperty(helper, wallLever, TorchButton.PRESSED, false, "WallTorchLever off")
                    || !GameTestBlockSupport.checkSignal(helper, floorLever, Direction.UP, 0, 0, "TorchLever signal off")
                    || !GameTestBlockSupport.checkSignal(helper, wallLever, Direction.NORTH, 0, 0, "WallTorchLever signal off")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void redstoneTorchButtonAndLeverVariants(GameTestHelper helper) {
        // Floor RedstoneTorchButton + adjacent redstone wire to verify neighbor updates
        BlockPos floorSupport = new BlockPos(1, 1, 1);
        BlockPos floorTorch = new BlockPos(1, 2, 1);
        BlockPos floorWireBase = new BlockPos(0, 1, 1);
        BlockPos floorWire = new BlockPos(0, 2, 1);

        // Wall RedstoneWallTorchButton + adjacent redstone wire
        BlockPos wallSupport = new BlockPos(3, 2, 2);
        BlockPos wallTorch = new BlockPos(3, 2, 1);
        BlockPos wallWireBase = new BlockPos(4, 1, 1);
        BlockPos wallWire = new BlockPos(4, 2, 1);

        // Wall RedstoneWallTorchLever (persistent)
        BlockPos wallLeverSupport = new BlockPos(3, 2, 4);
        BlockPos wallLever = new BlockPos(3, 2, 3);

        helper.setBlock(floorSupport, Blocks.STONE);
        helper.setBlock(floorTorch, InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState());
        helper.setBlock(floorWireBase, Blocks.STONE);
        helper.setBlock(floorWire, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.placeWallBlock(
                helper,
                wallSupport,
                wallTorch,
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get().defaultBlockState()
                        .setValue(RedstoneWallTorchButton.FACING, Direction.NORTH)
        );
        helper.setBlock(wallWireBase, Blocks.STONE);
        helper.setBlock(wallWire, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.placeWallBlock(
                helper,
                wallLeverSupport,
                wallLever,
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get().defaultBlockState()
                        .setValue(RedstoneWallTorchButton.FACING, Direction.NORTH)
        );

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, floorTorch, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, wallTorch, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, wallLever, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, floorTorch, RedstoneTorchButton.LIT, true, "RedstoneTorchButton lit")
                || !GameTestBlockSupport.checkProperty(helper, floorWire, RedStoneWireBlock.POWER, 15, "Floor wire updated to 15")
                || !GameTestBlockSupport.checkProperty(helper, wallTorch, RedstoneTorchButton.LIT, true, "RedstoneWallTorchButton lit")
                || !GameTestBlockSupport.checkProperty(helper, wallWire, RedStoneWireBlock.POWER, 15, "Wall wire updated to 15")
                || !GameTestBlockSupport.checkProperty(helper, wallLever, RedstoneTorchButton.LIT, true, "RedstoneWallTorchLever lit")) {
            return;
        }

        helper.runAfterDelay(59, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, floorTorch, RedstoneTorchButton.LIT, true, "RedstoneTorchButton at 59t")
                    || !GameTestBlockSupport.checkProperty(helper, wallTorch, RedstoneTorchButton.LIT, true, "RedstoneWallTorchButton at 59t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, floorTorch, RedstoneTorchButton.LIT, false, "RedstoneTorchButton off at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, floorWire, RedStoneWireBlock.POWER, 0, "Floor wire updated to 0")
                        || !GameTestBlockSupport.checkProperty(helper, wallTorch, RedstoneTorchButton.LIT, false, "RedstoneWallTorchButton off at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, wallWire, RedStoneWireBlock.POWER, 0, "Wall wire updated to 0")
                        || !GameTestBlockSupport.checkProperty(helper, wallLever, RedstoneTorchButton.LIT, true, "RedstoneWallTorchLever stays lit")) {
                    return;
                }
                GameTestBlockSupport.useWithoutItemOnFace(helper, wallLever, player, Direction.NORTH);
                if (!GameTestBlockSupport.checkProperty(helper, wallLever, RedstoneTorchButton.LIT, false, "RedstoneWallTorchLever toggled off")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void lanternButtonAndLeverPlacementAndTiming(GameTestHelper helper) {
        BlockPos ceiling1 = new BlockPos(1, 3, 2);
        BlockPos lanternBtnPos = new BlockPos(1, 2, 2);
        BlockPos ceiling2 = new BlockPos(3, 3, 2);
        BlockPos lanternLeverPos = new BlockPos(3, 2, 2);

        helper.setBlock(ceiling1, Blocks.STONE);
        helper.setBlock(lanternBtnPos, Blocks.WATER);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        BlockPos absLantern = helper.absolutePos(lanternBtnPos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absLantern), Direction.DOWN, absLantern, false);
        BlockPlaceContext context = new BlockPlaceContext(
                player,
                InteractionHand.MAIN_HAND,
                new ItemStack(InfinityButtonsBlocks.LANTERN_BUTTON.get()),
                hit
        );
        BlockState placed = InfinityButtonsBlocks.LANTERN_BUTTON.get().getStateForPlacement(context);
        if (placed == null || !placed.getValue(LanternBlock.WATERLOGGED)) {
            GameTestBlockSupport.fail(helper, "Expected waterlogged LanternButton placement, got " + placed);
            return;
        }
        helper.setBlock(lanternBtnPos, placed);

        helper.setBlock(ceiling2, Blocks.STONE);
        helper.setBlock(lanternLeverPos, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());

        GameTestBlockSupport.useWithoutItemOnFace(helper, lanternBtnPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, lanternLeverPos, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, lanternBtnPos, LanternButton.PRESSED, true, "LanternButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, lanternBtnPos, Direction.DOWN, 15, 15, "LanternButton signal")
                || !GameTestBlockSupport.checkProperty(helper, lanternLeverPos, LanternButton.PRESSED, true, "LanternLever toggled on")) {
            return;
        }

        helper.runAfterDelay(29, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, lanternBtnPos, LanternButton.PRESSED, true, "LanternButton at 29t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, lanternBtnPos, LanternButton.PRESSED, false, "LanternButton released at 30t")
                        || !GameTestBlockSupport.checkProperty(helper, lanternBtnPos, LanternBlock.WATERLOGGED, true, "LanternButton stays waterlogged")
                        || !GameTestBlockSupport.checkProperty(helper, lanternLeverPos, LanternButton.PRESSED, true, "LanternLever stays on")) {
                    return;
                }
                GameTestBlockSupport.useWithoutItemOnFace(helper, lanternLeverPos, player, Direction.NORTH);
                if (!GameTestBlockSupport.checkProperty(helper, lanternLeverPos, LanternButton.PRESSED, false, "LanternLever toggled off")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void lanternChainVerticalConductionAndRemoval(GameTestHelper helper) {
        // Vertical Y-axis chain stack at x=2, z=2:
        // y=4: STONE (ceiling), x=1,y=4,z=2: REDSTONE_WIRE on STONE at x=1,y=3,z=2
        // y=3: CHAIN (Y) - top chain
        // y=2: CHAIN (Y) - lower chain
        // y=1: LANTERN_LEVER
        BlockPos ceilingPos = new BlockPos(2, 4, 2);
        BlockPos topChainPos = new BlockPos(2, 3, 2);
        BlockPos lowChainPos = new BlockPos(2, 2, 2);
        BlockPos lanternPos = new BlockPos(2, 1, 2);
        BlockPos wireBase = new BlockPos(1, 3, 2);
        BlockPos wirePos = new BlockPos(1, 4, 2);

        helper.setBlock(ceilingPos, Blocks.STONE);
        helper.setBlock(topChainPos, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y));
        helper.setBlock(lowChainPos, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y));
        helper.setBlock(lanternPos, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());
        helper.setBlock(wireBase, Blocks.STONE);
        helper.setBlock(wirePos, Blocks.REDSTONE_WIRE);

        // Parallel stack with a horizontal X-axis chain breaking conduction at x=4, z=2:
        BlockPos horizTopChain = new BlockPos(4, 3, 2);
        BlockPos horizMidChain = new BlockPos(4, 2, 2);
        BlockPos horizLantern = new BlockPos(4, 1, 2);

        helper.setBlock(new BlockPos(4, 4, 2), Blocks.STONE);
        helper.setBlock(horizTopChain, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y));
        helper.setBlock(horizMidChain, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.X));
        helper.setBlock(horizLantern, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, lanternPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, horizLantern, player, Direction.NORTH);

        // Top chain of vertical Y stack conducts 15 weak + direct upward (Direction.DOWN)
        if (!GameTestBlockSupport.checkSignal(helper, topChainPos, Direction.DOWN, 15, 15, "Top vertical chain conducts 15")
                || !GameTestBlockSupport.checkSignal(helper, lowChainPos, Direction.DOWN, 0, 0, "Intermediate chain does not emit")
                || !GameTestBlockSupport.checkProperty(helper, wirePos, RedStoneWireBlock.POWER, 15, "Ceiling adjacent wire powered via chain")) {
            return;
        }

        // Horizontal non-Y chain interrupts conduction
        if (!GameTestBlockSupport.checkSignal(helper, horizTopChain, Direction.DOWN, 0, 0, "Horizontal chain blocks conduction")) {
            return;
        }

        // Removing the top chain clears neighbor signal on the ceiling block and adjacent wire
        helper.setBlock(topChainPos, Blocks.AIR);
        if (!GameTestBlockSupport.checkProperty(helper, wirePos, RedStoneWireBlock.POWER, 0, "Removing top chain clears ceiling neighbor signal")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void lanternChainWithHorizontalChainAboveConductsAndClears(GameTestHelper helper) {
        // Column 1 (x=2, z=2): LanternLever -> Y chain -> X horizontal chain -> unrelated Y chain
        BlockPos xLanternPos = new BlockPos(2, 1, 2);
        BlockPos xTopChainPos = new BlockPos(2, 2, 2);
        BlockPos xHorizChainPos = new BlockPos(2, 3, 2);
        BlockPos xUpperChainPos = new BlockPos(2, 4, 2);
        BlockPos xWirePos = new BlockPos(1, 2, 2);

        // Column 2 (x=5, z=2): LanternLever -> Y chain -> Z horizontal chain -> unrelated Y chain
        BlockPos zLanternPos = new BlockPos(5, 1, 2);
        BlockPos zTopChainPos = new BlockPos(5, 2, 2);
        BlockPos zHorizChainPos = new BlockPos(5, 3, 2);
        BlockPos zUpperChainPos = new BlockPos(5, 4, 2);
        BlockPos zWirePos = new BlockPos(4, 2, 2);

        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState horizontalXChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.X);
        BlockState horizontalZChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Z);

        helper.setBlock(xUpperChainPos, verticalChain);
        helper.setBlock(xHorizChainPos, horizontalXChain);
        helper.setBlock(xTopChainPos, verticalChain);
        helper.setBlock(xLanternPos, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());
        placeRedstoneDustLine(helper, xWirePos);

        helper.setBlock(zUpperChainPos, verticalChain);
        helper.setBlock(zHorizChainPos, horizontalZChain);
        helper.setBlock(zTopChainPos, verticalChain);
        helper.setBlock(zLanternPos, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());
        placeRedstoneDustLine(helper, zWirePos);

        // checkChains must stop at the top vertical chain and not traverse horizontal chains
        int xChainCount = InfinityButtonsUtil.checkChains(helper.getLevel(), helper.absolutePos(xLanternPos));
        int zChainCount = InfinityButtonsUtil.checkChains(helper.getLevel(), helper.absolutePos(zLanternPos));
        if (xChainCount != 1 || zChainCount != 1) {
            GameTestBlockSupport.fail(helper, "Expected checkChains=1 before horizontal chain, got x=" + xChainCount + ", z=" + zChainCount);
            return;
        }

        // Top vertical chain must be recognized as top lantern chain and connect to adjacent redstone wire
        if (!InfinityButtonsUtil.isTopLanternButtonChain(helper.getBlockState(xTopChainPos), helper.getLevel(), helper.absolutePos(xTopChainPos))
                || !InfinityButtonsUtil.isTopLanternButtonChain(helper.getBlockState(zTopChainPos), helper.getLevel(), helper.absolutePos(zTopChainPos))) {
            GameTestBlockSupport.fail(helper, "Expected top vertical chain beneath horizontal chain to be top lantern chain");
            return;
        }
        if (InfinityButtonsUtil.isTopLanternButtonChain(helper.getBlockState(xHorizChainPos), helper.getLevel(), helper.absolutePos(xHorizChainPos))
                || InfinityButtonsUtil.isTopLanternButtonChain(helper.getBlockState(xUpperChainPos), helper.getLevel(), helper.absolutePos(xUpperChainPos))
                || InfinityButtonsUtil.isTopLanternButtonChain(helper.getBlockState(zHorizChainPos), helper.getLevel(), helper.absolutePos(zHorizChainPos))
                || InfinityButtonsUtil.isTopLanternButtonChain(helper.getBlockState(zUpperChainPos), helper.getLevel(), helper.absolutePos(zUpperChainPos))) {
            GameTestBlockSupport.fail(helper, "Horizontal or upper unrelated vertical chain must not be treated as top lantern chain");
            return;
        }
        if (!GameTestBlockSupport.checkProperty(helper, xWirePos, RedStoneWireBlock.EAST, RedstoneSide.SIDE, "Wire connects to top chain below X chain")
                || !GameTestBlockSupport.checkProperty(helper, zWirePos, RedStoneWireBlock.EAST, RedstoneSide.SIDE, "Wire connects to top chain below Z chain")) {
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, xLanternPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, zLanternPos, player, Direction.NORTH);

        // Powered top vertical chains emit 15 upward; horizontal and upper vertical chains emit 0
        if (!GameTestBlockSupport.checkSignal(helper, xTopChainPos, Direction.DOWN, 15, 15, "Top chain below X chain emits 15")
                || !GameTestBlockSupport.checkSignal(helper, xHorizChainPos, Direction.DOWN, 0, 0, "X horizontal chain emits 0")
                || !GameTestBlockSupport.checkSignal(helper, xUpperChainPos, Direction.DOWN, 0, 0, "Upper vertical chain above X chain emits 0")
                || !GameTestBlockSupport.checkSignal(helper, zTopChainPos, Direction.DOWN, 15, 15, "Top chain below Z chain emits 15")
                || !GameTestBlockSupport.checkSignal(helper, zHorizChainPos, Direction.DOWN, 0, 0, "Z horizontal chain emits 0")
                || !GameTestBlockSupport.checkSignal(helper, zUpperChainPos, Direction.DOWN, 0, 0, "Upper vertical chain above Z chain emits 0")) {
            return;
        }

        // Toggling off clears signal cleanly
        GameTestBlockSupport.useWithoutItemOnFace(helper, xLanternPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, zLanternPos, player, Direction.NORTH);
        if (!GameTestBlockSupport.checkSignal(helper, xTopChainPos, Direction.DOWN, 0, 0, "Top chain below X chain cleared on toggle off")
                || !GameTestBlockSupport.checkSignal(helper, zTopChainPos, Direction.DOWN, 0, 0, "Top chain below Z chain cleared on toggle off")) {
            return;
        }

        // Toggle back on, then remove top vertical chains and verify wire disconnects and upper chains stay at 0
        GameTestBlockSupport.useWithoutItemOnFace(helper, xLanternPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, zLanternPos, player, Direction.NORTH);
        helper.setBlock(xTopChainPos, Blocks.AIR);
        helper.setBlock(zTopChainPos, Blocks.AIR);
        placeRedstoneDustLine(helper, xWirePos);
        placeRedstoneDustLine(helper, zWirePos);

        if (!GameTestBlockSupport.checkProperty(helper, xWirePos, RedStoneWireBlock.EAST, RedstoneSide.NONE, "Wire disconnects after X column top chain removed")
                || !GameTestBlockSupport.checkProperty(helper, zWirePos, RedStoneWireBlock.EAST, RedstoneSide.NONE, "Wire disconnects after Z column top chain removed")
                || !GameTestBlockSupport.checkSignal(helper, xHorizChainPos, Direction.DOWN, 0, 0, "X horizontal chain stays 0 after removal")
                || !GameTestBlockSupport.checkSignal(helper, zHorizChainPos, Direction.DOWN, 0, 0, "Z horizontal chain stays 0 after removal")) {
            return;
        }

        helper.succeed();
    }

    private static void placeRedstoneDustLine(GameTestHelper helper, BlockPos wirePos) {
        BlockPos neighborWirePos = wirePos.south();
        helper.setBlock(wirePos.below(), Blocks.STONE);
        helper.setBlock(neighborWirePos.below(), Blocks.STONE);
        helper.setBlock(neighborWirePos, Blocks.REDSTONE_WIRE);
        Player placer = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        BlockPos absSupport = helper.absolutePos(wirePos.below());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absSupport), Direction.UP, absSupport, false);
        BlockPlaceContext context = new BlockPlaceContext(
                helper.getLevel(),
                placer,
                InteractionHand.MAIN_HAND,
                new ItemStack(Items.REDSTONE),
                hit
        );
        BlockState placed = Blocks.REDSTONE_WIRE.getStateForPlacement(context);
        helper.setBlock(wirePos, placed != null ? placed : Blocks.REDSTONE_WIRE.defaultBlockState());
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void redstoneTorchButtonAndLeverStrongPowerAbove(GameTestHelper helper) {
        // 1. Floor RedstoneTorchButton
        BlockPos floorBtnSupport = new BlockPos(1, 1, 1);
        BlockPos floorBtnPos = new BlockPos(1, 2, 1);
        BlockPos floorBtnAboveBlock = new BlockPos(1, 3, 1);
        BlockPos floorBtnAboveWire = new BlockPos(1, 4, 1);

        // 2. Wall RedstoneWallTorchButton
        BlockPos wallBtnSupport = new BlockPos(3, 2, 2);
        BlockPos wallBtnPos = new BlockPos(3, 2, 1);
        BlockPos wallBtnAboveBlock = new BlockPos(3, 3, 1);
        BlockPos wallBtnAboveWire = new BlockPos(3, 4, 1);

        // 3. Floor RedstoneTorchLever
        BlockPos floorLeverSupport = new BlockPos(1, 1, 3);
        BlockPos floorLeverPos = new BlockPos(1, 2, 3);
        BlockPos floorLeverAboveBlock = new BlockPos(1, 3, 3);
        BlockPos floorLeverAboveWire = new BlockPos(1, 4, 3);

        // 4. Wall RedstoneWallTorchLever
        BlockPos wallLeverSupport = new BlockPos(3, 2, 4);
        BlockPos wallLeverPos = new BlockPos(3, 2, 3);
        BlockPos wallLeverAboveBlock = new BlockPos(3, 3, 3);
        BlockPos wallLeverAboveWire = new BlockPos(3, 4, 3);

        helper.setBlock(floorBtnSupport, Blocks.STONE);
        helper.setBlock(floorBtnPos, InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState());
        helper.setBlock(floorBtnAboveBlock, Blocks.STONE);
        helper.setBlock(floorBtnAboveWire, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.placeWallBlock(
                helper,
                wallBtnSupport,
                wallBtnPos,
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get().defaultBlockState()
                        .setValue(RedstoneWallTorchButton.FACING, Direction.NORTH)
        );
        helper.setBlock(wallBtnAboveBlock, Blocks.STONE);
        helper.setBlock(wallBtnAboveWire, Blocks.REDSTONE_WIRE);

        helper.setBlock(floorLeverSupport, Blocks.STONE);
        helper.setBlock(floorLeverPos, InfinityButtonsBlocks.REDSTONE_TORCH_LEVER.get().defaultBlockState());
        helper.setBlock(floorLeverAboveBlock, Blocks.STONE);
        helper.setBlock(floorLeverAboveWire, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.placeWallBlock(
                helper,
                wallLeverSupport,
                wallLeverPos,
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get().defaultBlockState()
                        .setValue(RedstoneWallTorchButton.FACING, Direction.NORTH)
        );
        helper.setBlock(wallLeverAboveBlock, Blocks.STONE);
        helper.setBlock(wallLeverAboveWire, Blocks.REDSTONE_WIRE);

        if (!GameTestBlockSupport.checkProperty(helper, floorBtnAboveWire, RedStoneWireBlock.POWER, 0, "Floor button above wire starts at 0")
                || !GameTestBlockSupport.checkProperty(helper, wallBtnAboveWire, RedStoneWireBlock.POWER, 0, "Wall button above wire starts at 0")
                || !GameTestBlockSupport.checkProperty(helper, floorLeverAboveWire, RedStoneWireBlock.POWER, 0, "Floor lever above wire starts at 0")
                || !GameTestBlockSupport.checkProperty(helper, wallLeverAboveWire, RedStoneWireBlock.POWER, 0, "Wall lever above wire starts at 0")) {
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, floorBtnPos, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, wallBtnPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, floorLeverPos, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, wallLeverPos, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, floorBtnAboveWire, RedStoneWireBlock.POWER, 15, "Floor button strongly powers block above")
                || !GameTestBlockSupport.checkProperty(helper, wallBtnAboveWire, RedStoneWireBlock.POWER, 15, "Wall button strongly powers block above")
                || !GameTestBlockSupport.checkProperty(helper, floorLeverAboveWire, RedStoneWireBlock.POWER, 15, "Floor lever strongly powers block above")
                || !GameTestBlockSupport.checkProperty(helper, wallLeverAboveWire, RedStoneWireBlock.POWER, 15, "Wall lever strongly powers block above")) {
            return;
        }

        helper.runAfterDelay(59, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, floorBtnAboveWire, RedStoneWireBlock.POWER, 15, "Floor button above wire powered at 59t")
                    || !GameTestBlockSupport.checkProperty(helper, wallBtnAboveWire, RedStoneWireBlock.POWER, 15, "Wall button above wire powered at 59t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, floorBtnPos, RedstoneTorchButton.LIT, false, "Floor button off at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, floorBtnAboveWire, RedStoneWireBlock.POWER, 0, "Floor button above wire cleared at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, wallBtnPos, RedstoneTorchButton.LIT, false, "Wall button off at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, wallBtnAboveWire, RedStoneWireBlock.POWER, 0, "Wall button above wire cleared at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, floorLeverAboveWire, RedStoneWireBlock.POWER, 15, "Floor lever above wire stays 15")
                        || !GameTestBlockSupport.checkProperty(helper, wallLeverAboveWire, RedStoneWireBlock.POWER, 15, "Wall lever above wire stays 15")) {
                    return;
                }
                GameTestBlockSupport.useWithoutItemOnFace(helper, floorLeverPos, player, Direction.UP);
                GameTestBlockSupport.useWithoutItemOnFace(helper, wallLeverPos, player, Direction.NORTH);
                if (!GameTestBlockSupport.checkProperty(helper, floorLeverPos, RedstoneTorchButton.LIT, false, "Floor lever toggled off")
                        || !GameTestBlockSupport.checkProperty(helper, floorLeverAboveWire, RedStoneWireBlock.POWER, 0, "Floor lever above wire cleared on toggle off")
                        || !GameTestBlockSupport.checkProperty(helper, wallLeverPos, RedstoneTorchButton.LIT, false, "Wall lever toggled off")
                        || !GameTestBlockSupport.checkProperty(helper, wallLeverAboveWire, RedStoneWireBlock.POWER, 0, "Wall lever above wire cleared on toggle off")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void lanternButtonPressedRemovalClearsChainRedstone(GameTestHelper helper) {
        BlockPos ceilingPos = new BlockPos(2, 5, 2);
        BlockPos topChainPos = new BlockPos(2, 4, 2);
        BlockPos lowChainPos = new BlockPos(2, 3, 2);
        BlockPos lanternPos = new BlockPos(2, 2, 2);
        BlockPos ceilingWireBase = new BlockPos(1, 4, 2);
        BlockPos ceilingWirePos = new BlockPos(1, 5, 2);
        BlockPos lanternSideWireBase = new BlockPos(3, 1, 2);
        BlockPos lanternSideWirePos = new BlockPos(3, 2, 2);

        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        helper.setBlock(ceilingPos, Blocks.STONE);
        helper.setBlock(topChainPos, verticalChain);
        helper.setBlock(lowChainPos, verticalChain);
        helper.setBlock(lanternPos, InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState());
        helper.setBlock(ceilingWireBase, Blocks.STONE);
        helper.setBlock(ceilingWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(lanternSideWireBase, Blocks.STONE);
        helper.setBlock(lanternSideWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, lanternPos, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, lanternPos, LanternButton.PRESSED, true, "LanternButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, topChainPos, Direction.DOWN, 15, 15, "LanternButton top chain powered")
                || !GameTestBlockSupport.checkProperty(helper, ceilingWirePos, RedStoneWireBlock.POWER, 15, "LanternButton ceiling wire powered")
                || !GameTestBlockSupport.checkProperty(helper, lanternSideWirePos, RedStoneWireBlock.POWER, 15, "LanternButton side wire powered")) {
            return;
        }

        helper.setBlock(lanternPos, Blocks.AIR);

        if (!GameTestBlockSupport.checkSignal(helper, topChainPos, Direction.DOWN, 0, 0, "LanternButton top chain cleared on removal")
                || !GameTestBlockSupport.checkProperty(helper, ceilingWirePos, RedStoneWireBlock.POWER, 0, "LanternButton ceiling wire cleared on removal")
                || !GameTestBlockSupport.checkProperty(helper, lanternSideWirePos, RedStoneWireBlock.POWER, 0, "LanternButton side wire cleared on removal")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void redstoneTorchButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos torchPos = new BlockPos(1, 2, 1);
        BlockPos aboveBlockPos = new BlockPos(1, 3, 1);
        BlockPos aboveWirePos = new BlockPos(1, 4, 1);
        BlockPos sideWireBase = new BlockPos(2, 1, 1);
        BlockPos sideWirePos = new BlockPos(2, 2, 1);

        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(torchPos, InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState());
        helper.setBlock(aboveBlockPos, Blocks.STONE);
        helper.setBlock(aboveWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(sideWireBase, Blocks.STONE);
        helper.setBlock(sideWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, torchPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, torchPos, RedstoneTorchButton.LIT, true, "RedstoneTorchButton lit")
                || !GameTestBlockSupport.checkProperty(helper, aboveWirePos, RedStoneWireBlock.POWER, 15, "RedstoneTorchButton above wire powered")
                || !GameTestBlockSupport.checkProperty(helper, sideWirePos, RedStoneWireBlock.POWER, 15, "RedstoneTorchButton side wire powered")) {
            return;
        }

        helper.setBlock(torchPos, Blocks.AIR);

        if (!GameTestBlockSupport.checkProperty(helper, aboveWirePos, RedStoneWireBlock.POWER, 0, "RedstoneTorchButton above wire cleared on removal")
                || !GameTestBlockSupport.checkProperty(helper, sideWirePos, RedStoneWireBlock.POWER, 0, "RedstoneTorchButton side wire cleared on removal")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void lanternChainAxisRotationClearsRedstone(GameTestHelper helper) {
        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Y);
        BlockState horizontalXChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.X);
        BlockState horizontalZChain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Z);

        // Column 1 (x=2, z=2): rotate top vertical chain (distance == 0) in-place Y -> X -> Z
        BlockPos topCeilingPos = new BlockPos(2, 4, 2);
        BlockPos topColTopChain = new BlockPos(2, 3, 2);
        BlockPos topColLowChain = new BlockPos(2, 2, 2);
        BlockPos topColLantern = new BlockPos(2, 1, 2);
        BlockPos topWireBase = new BlockPos(1, 3, 2);
        BlockPos topWirePos = new BlockPos(1, 4, 2);

        helper.setBlock(topCeilingPos, Blocks.STONE);
        helper.setBlock(topColTopChain, verticalChain);
        helper.setBlock(topColLowChain, verticalChain);
        helper.setBlock(topColLantern, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());
        helper.setBlock(topWireBase, Blocks.STONE);
        helper.setBlock(topWirePos, Blocks.REDSTONE_WIRE);

        // Column 2 (x=5, z=2): rotate middle vertical chain (distance == 1) in-place Y -> Z
        BlockPos midCeilingPos = new BlockPos(5, 5, 2);
        BlockPos midColTopChain = new BlockPos(5, 4, 2);
        BlockPos midColMidChain = new BlockPos(5, 3, 2);
        BlockPos midColLowChain = new BlockPos(5, 2, 2);
        BlockPos midColLantern = new BlockPos(5, 1, 2);
        BlockPos midWireBase = new BlockPos(4, 4, 2);
        BlockPos midWirePos = new BlockPos(4, 5, 2);

        helper.setBlock(midCeilingPos, Blocks.STONE);
        helper.setBlock(midColTopChain, verticalChain);
        helper.setBlock(midColMidChain, verticalChain);
        helper.setBlock(midColLowChain, verticalChain);
        helper.setBlock(midColLantern, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());
        helper.setBlock(midWireBase, Blocks.STONE);
        helper.setBlock(midWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, topColLantern, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, midColLantern, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, topColLantern, LanternButton.PRESSED, true, "Top-rotation lantern lever pressed")
                || !GameTestBlockSupport.checkSignal(helper, topColTopChain, Direction.DOWN, 15, 15, "Top-rotation top chain powered")
                || !GameTestBlockSupport.checkProperty(helper, topWirePos, RedStoneWireBlock.POWER, 15, "Top-rotation ceiling wire powered")
                || !GameTestBlockSupport.checkProperty(helper, midColLantern, LanternButton.PRESSED, true, "Mid-rotation lantern lever pressed")
                || !GameTestBlockSupport.checkSignal(helper, midColTopChain, Direction.DOWN, 15, 15, "Mid-rotation top chain powered")
                || !GameTestBlockSupport.checkProperty(helper, midWirePos, RedStoneWireBlock.POWER, 15, "Mid-rotation ceiling wire powered")) {
            return;
        }

        // Rotate top chain in-place from Y to X
        helper.setBlock(topColTopChain, horizontalXChain);
        if (!GameTestBlockSupport.checkProperty(helper, topColLantern, LanternButton.PRESSED, true, "Top-rotation lantern lever stays pressed")
                || !GameTestBlockSupport.checkSignal(helper, topColTopChain, Direction.DOWN, 0, 0, "Rotated top chain stops emitting")
                || !GameTestBlockSupport.checkProperty(helper, topWirePos, RedStoneWireBlock.POWER, 0, "Rotating top chain clears ceiling wire immediately")) {
            return;
        }

        // Rotating between horizontal axes (X -> Z) keeps ceiling wire at 0
        helper.setBlock(topColTopChain, horizontalZChain);
        if (!GameTestBlockSupport.checkProperty(helper, topWirePos, RedStoneWireBlock.POWER, 0, "Horizontal X->Z chain rotation keeps ceiling wire at 0")) {
            return;
        }

        // Rotate middle chain in-place from Y to Z
        helper.setBlock(midColMidChain, horizontalZChain);
        if (!GameTestBlockSupport.checkProperty(helper, midColLantern, LanternButton.PRESSED, true, "Mid-rotation lantern lever stays pressed")
                || !GameTestBlockSupport.checkSignal(helper, midColTopChain, Direction.DOWN, 0, 0, "Top chain above rotated mid chain stops emitting")
                || !GameTestBlockSupport.checkProperty(helper, midWirePos, RedStoneWireBlock.POWER, 0, "Rotating middle chain clears ceiling wire immediately")) {
            return;
        }

        helper.succeed();
    }
}
