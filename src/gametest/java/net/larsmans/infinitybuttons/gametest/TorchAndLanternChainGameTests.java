package net.larsmans.infinitybuttons.gametest;

//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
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
}
