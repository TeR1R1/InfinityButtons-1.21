package net.larsmans.infinitybuttons.gametest;

//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if neoforge && >=1.21.5 {
/*import net.minecraft.util.TriState;
*///?}
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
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
public class CoreButtonRedstoneGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void woodenButtonPressDurationSignalsAndArrowTrigger(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.OAK_LARGE_BUTTON.get());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult clickResult = GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
        if (!clickResult.consumesAction()) {
            GameTestBlockSupport.fail(helper, "Expected WoodenButton click to consume action, got " + clickResult);
            return;
        }
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "WoodenButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "WoodenButton active signal")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.NORTH, 15, 0, "WoodenButton side signal")) {
            return;
        }

        helper.runAfterDelay(29, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "WoodenButton before 30t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "WoodenButton after 30t")
                        || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "WoodenButton released signal")) {
                    return;
                }

                Arrow arrow = GameTestBlockSupport.spawnStationaryArrow(helper, buttonPos);
                helper.runAfterDelay(2, () -> {
                    if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "WoodenButton arrow trigger")
                            || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "WoodenButton arrow signal")) {
                        return;
                    }
                    arrow.discard();
                    helper.runAfterDelay(32, () -> {
                        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "WoodenButton arrow release")) {
                            return;
                        }
                        helper.succeed();
                    });
                });
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void stoneAndDiamondButtonsPressDurationAndIgnoreArrows(GameTestHelper helper) {
        BlockPos stoneSupport = new BlockPos(1, 1, 1);
        BlockPos stonePos = new BlockPos(1, 2, 1);
        BlockPos diamondSupport = new BlockPos(3, 1, 1);
        BlockPos diamondPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, stoneSupport, stonePos, InfinityButtonsBlocks.DEEPSLATE_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, diamondSupport, diamondPos, InfinityButtonsBlocks.DIAMOND_BUTTON.get());

        Arrow stoneArrow = GameTestBlockSupport.spawnStationaryArrow(helper, stonePos);
        Arrow diamondArrow = GameTestBlockSupport.spawnStationaryArrow(helper, diamondPos);

        helper.runAfterDelay(3, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, stonePos, AbstractButton.PRESSED, false, "StoneButton ignores arrow")
                    || !GameTestBlockSupport.checkProperty(helper, diamondPos, AbstractButton.PRESSED, false, "DiamondButton ignores arrow")) {
                return;
            }
            stoneArrow.discard();
            diamondArrow.discard();

            Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
            GameTestBlockSupport.useWithoutItemOnFace(helper, stonePos, player, Direction.UP);
            GameTestBlockSupport.useWithoutItemOnFace(helper, diamondPos, player, Direction.UP);

            if (!GameTestBlockSupport.checkProperty(helper, stonePos, AbstractButton.PRESSED, true, "StoneButton pressed")
                    || !GameTestBlockSupport.checkSignal(helper, stonePos, Direction.UP, 15, 15, "StoneButton signal")
                    || !GameTestBlockSupport.checkProperty(helper, diamondPos, AbstractButton.PRESSED, true, "DiamondButton pressed")
                    || !GameTestBlockSupport.checkSignal(helper, diamondPos, Direction.UP, 15, 15, "DiamondButton signal")) {
                return;
            }

            helper.runAfterDelay(19, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, stonePos, AbstractButton.PRESSED, true, "StoneButton at 19t")
                        || !GameTestBlockSupport.checkProperty(helper, diamondPos, AbstractButton.PRESSED, true, "DiamondButton at 19t")) {
                    return;
                }
                helper.runAfterDelay(2, () -> {
                    if (!GameTestBlockSupport.checkProperty(helper, stonePos, AbstractButton.PRESSED, false, "StoneButton after 20t")
                            || !GameTestBlockSupport.checkProperty(helper, diamondPos, AbstractButton.PRESSED, false, "DiamondButton after 20t")) {
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void arrowButtonRejectsManualClickAndTriggersOnArrow(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.IRON_BUTTON.get());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        InteractionResult manual = GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
        if (manual != InteractionResult.FAIL) {
            GameTestBlockSupport.fail(helper, "Expected ArrowButton manual click to return FAIL, got " + manual);
            return;
        }
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "ArrowButton stays unpressed")) {
            return;
        }

        Arrow arrow = GameTestBlockSupport.spawnStationaryArrow(helper, buttonPos);
        helper.runAfterDelay(2, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "ArrowButton arrow press")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "ArrowButton signal")) {
                return;
            }
            arrow.discard();
            helper.runAfterDelay(12, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "ArrowButton release after 10t")
                        || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "ArrowButton signal cleared")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void emeraldButtonReleasesWithinValidWindow(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.EMERALD_BUTTON.get());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "EmeraldButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "EmeraldButton signal")) {
            return;
        }

        helper.runAfterDelay(9, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "EmeraldButton still pressed at 9t")) {
                return;
            }
            pollEmeraldRelease(helper, buttonPos, 10);
        });
    }

    private static void pollEmeraldRelease(GameTestHelper helper, BlockPos buttonPos, int elapsedTicks) {
        helper.runAfterDelay(1, () -> {
            boolean pressed = helper.getBlockState(buttonPos).getValue(AbstractButton.PRESSED);
            if (!pressed) {
                if (!GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "EmeraldButton released signal")) {
                    return;
                }
                helper.succeed();
                return;
            }
            if (elapsedTicks >= 92) {
                GameTestBlockSupport.fail(helper, "EmeraldButton did not release within 10..90 ticks (still pressed at tick " + elapsedTicks + ")");
                return;
            }
            pollEmeraldRelease(helper, buttonPos, elapsedTicks + 1);
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void prismarineButtonWaterloggedPlacementArrowAndDuration(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(2, 1, 2);
        BlockPos buttonPos = new BlockPos(2, 2, 2);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, Blocks.WATER);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        player.setXRot(90.0f);
        BlockPos absPos = helper.absolutePos(buttonPos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
        BlockPlaceContext context = new BlockPlaceContext(
                player,
                InteractionHand.MAIN_HAND,
                new ItemStack(InfinityButtonsBlocks.PRISMARINE_BUTTON.get()),
                hit
        );
        BlockState placed = InfinityButtonsBlocks.PRISMARINE_BUTTON.get().getStateForPlacement(context);
        if (placed == null || !placed.getValue(PrismarineButton.WATERLOGGED)
                || placed.getValue(PrismarineButton.FACE) != AttachFace.FLOOR) {
            GameTestBlockSupport.fail(helper, "Expected waterlogged floor PrismarineButton placement, got " + placed);
            return;
        }
        helper.setBlock(buttonPos, placed);

        Arrow arrow = GameTestBlockSupport.spawnStationaryArrow(helper, buttonPos);
        helper.runAfterDelay(2, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "PrismarineButton arrow trigger")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "PrismarineButton active signal")) {
                return;
            }
            arrow.discard();
            helper.runAfterDelay(22, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "PrismarineButton 20t release")
                        || !GameTestBlockSupport.checkProperty(helper, buttonPos, PrismarineButton.WATERLOGGED, true, "PrismarineButton remains waterlogged")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void fallingButtonSignalThenSelfDestruct(GameTestHelper helper) {
        BlockPos sandSupport = new BlockPos(1, 1, 1);
        BlockPos sandPos = new BlockPos(1, 2, 1);
        BlockPos gravelSupport = new BlockPos(3, 1, 1);
        BlockPos gravelPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, sandSupport, sandPos, InfinityButtonsBlocks.SAND_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, gravelSupport, gravelPos, InfinityButtonsBlocks.GRAVEL_BUTTON.get());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, sandPos, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, gravelPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, sandPos, AbstractButton.PRESSED, true, "SandButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, sandPos, Direction.UP, 15, 15, "SandButton signal")
                || !GameTestBlockSupport.checkProperty(helper, gravelPos, AbstractButton.PRESSED, true, "GravelButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, gravelPos, Direction.UP, 15, 15, "GravelButton signal")) {
            return;
        }

        helper.runAfterDelay(11, () -> {
            if (!GameTestBlockSupport.checkBlock(helper, sandPos, Blocks.AIR, "SandButton self-destructs")
                    || !GameTestBlockSupport.checkBlock(helper, gravelPos, Blocks.AIR, "GravelButton self-destructs")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void consoleButtonAndLeverModes(GameTestHelper helper) {
        BlockPos buttonSupport = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos leverSupport = new BlockPos(3, 1, 1);
        BlockPos leverPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, buttonSupport, buttonPos, InfinityButtonsBlocks.CONSOLE_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, leverSupport, leverPos, InfinityButtonsBlocks.CONSOLE_LEVER.get());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, leverPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "ConsoleButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "ConsoleButton signal")
                || !GameTestBlockSupport.checkProperty(helper, leverPos, AbstractButton.PRESSED, true, "ConsoleLever toggled on")
                || !GameTestBlockSupport.checkSignal(helper, leverPos, Direction.UP, 15, 15, "ConsoleLever signal")) {
            return;
        }

        helper.runAfterDelay(59, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "ConsoleButton at 59t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "ConsoleButton released at 60t")
                        || !GameTestBlockSupport.checkProperty(helper, leverPos, AbstractButton.PRESSED, true, "ConsoleLever stays on")) {
                    return;
                }
                GameTestBlockSupport.useWithoutItemOnFace(helper, leverPos, player, Direction.UP);
                if (!GameTestBlockSupport.checkProperty(helper, leverPos, AbstractButton.PRESSED, false, "ConsoleLever toggled off")
                        || !GameTestBlockSupport.checkSignal(helper, leverPos, Direction.UP, 0, 0, "ConsoleLever signal cleared")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void doorbellZeroSignalAndDoorbellButtonSignal(GameTestHelper helper) {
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

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, bellPos, player, Direction.NORTH);
        GameTestBlockSupport.useWithoutItemOnFace(helper, btnPos, player, Direction.NORTH);

        if (helper.getBlockState(bellPos).isSignalSource()) {
            GameTestBlockSupport.fail(helper, "Expected Doorbell isSignalSource to be false");
            return;
        }
        if (!GameTestBlockSupport.checkProperty(helper, bellPos, Doorbell.PRESSED, true, "Doorbell pressed")
                || !GameTestBlockSupport.checkSignal(helper, bellPos, Direction.NORTH, 0, 0, "Doorbell zero signal")
                || !GameTestBlockSupport.checkProperty(helper, btnPos, DoorbellButton.PRESSED, true, "DoorbellButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, btnPos, Direction.NORTH, 15, 15, "DoorbellButton signal")) {
            return;
        }

        helper.runAfterDelay(14, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, btnPos, DoorbellButton.PRESSED, true, "DoorbellButton at 14t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, bellPos, Doorbell.PRESSED, false, "Doorbell released at 15t")
                        || !GameTestBlockSupport.checkProperty(helper, btnPos, DoorbellButton.PRESSED, false, "DoorbellButton released at 15t")
                        || !GameTestBlockSupport.checkSignal(helper, btnPos, Direction.NORTH, 0, 0, "DoorbellButton signal cleared")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void lampButtonAndLampLeverDynamicLight(GameTestHelper helper) {
        BlockPos buttonSupport = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos leverSupport = new BlockPos(3, 1, 1);
        BlockPos leverPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, buttonSupport, buttonPos, InfinityButtonsBlocks.LAMP_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, leverSupport, leverPos, InfinityButtonsBlocks.LAMP_LEVER.get());

        if (helper.getBlockState(buttonPos).getLightEmission() != 0
                || helper.getBlockState(leverPos).getLightEmission() != 0) {
            GameTestBlockSupport.fail(helper, "Expected unpressed LampButton/LampLever light emission to be 0");
            return;
        }

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, leverPos, player, Direction.UP);

        if (helper.getBlockState(buttonPos).getLightEmission() != 15
                || helper.getBlockState(leverPos).getLightEmission() != 15) {
            GameTestBlockSupport.fail(helper, "Expected pressed LampButton/LampLever light emission to be 15");
            return;
        }

        helper.runAfterDelay(21, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, LampButton.PRESSED, false, "LampButton released at 20t")
                    || helper.getBlockState(buttonPos).getLightEmission() != 0) {
                GameTestBlockSupport.fail(helper, "Expected LampButton light emission to return to 0 after release");
                return;
            }
            if (!GameTestBlockSupport.checkProperty(helper, leverPos, LampButton.PRESSED, true, "LampLever stays on")
                    || helper.getBlockState(leverPos).getLightEmission() != 15) {
                GameTestBlockSupport.fail(helper, "Expected LampLever to stay lit at 15");
                return;
            }
            GameTestBlockSupport.useWithoutItemOnFace(helper, leverPos, player, Direction.UP);
            if (!GameTestBlockSupport.checkProperty(helper, leverPos, LampButton.PRESSED, false, "LampLever toggled off")
                    || helper.getBlockState(leverPos).getLightEmission() != 0) {
                GameTestBlockSupport.fail(helper, "Expected LampLever light emission to return to 0 when toggled off");
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void letterButtonAndLeverEditGuardsAndEvents(GameTestHelper helper) {
        BlockPos buttonSupport = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos leverSupport = new BlockPos(3, 1, 1);
        BlockPos leverPos = new BlockPos(3, 2, 1);

        GameTestBlockSupport.placeFloorButton(helper, buttonSupport, buttonPos, InfinityButtonsBlocks.LETTER_BUTTON.get());
        GameTestBlockSupport.placeFloorButton(helper, leverSupport, leverPos, InfinityButtonsBlocks.LETTER_LEVER.get());

        Player survival = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        Player adventure = GameTestBlockSupport.makePlayer(helper, GameType.ADVENTURE);
        Player spectator = GameTestBlockSupport.makePlayer(helper, GameType.SPECTATOR);

        if (!LetterButton.canEdit(survival) || LetterButton.canEdit(adventure) || LetterButton.canEdit(spectator)) {
            GameTestBlockSupport.fail(helper, "Unexpected LetterButton.canEdit result for survival/adventure/spectator");
            return;
        }

        InteractionResult spectatorResult = GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, spectator, Direction.UP);
        if (spectatorResult != InteractionResult.FAIL) {
            GameTestBlockSupport.fail(helper, "Expected spectator click on LetterButton to return FAIL, got " + spectatorResult);
            return;
        }

        //? if neoforge {
        PlayerInteractEvent.RightClickBlock sneakEvent =
                GameTestBlockSupport.fireRightClickBlockEvent(helper, buttonPos, survival, true);
        if (sneakEvent.getUseBlock() != TriState.TRUE || sneakEvent.getUseItem() != TriState.FALSE) {
            GameTestBlockSupport.fail(helper, "Expected IBEvents crouch override on LetterButton");
            return;
        }
        //?} else {
        /*InteractionResult sneakResult = GameTestBlockSupport.invokeUseBlockCallback(helper, buttonPos, survival, true);
        if (!sneakResult.consumesAction()) {
            GameTestBlockSupport.fail(helper, "Expected Fabric UseBlockCallback crouch override on LetterButton, got " + sneakResult);
            return;
        }
        *///?}

        LetterButton letterBlock = (LetterButton) InfinityButtonsBlocks.LETTER_BUTTON.get();
        letterBlock.setState(helper.getBlockState(buttonPos), helper.getLevel(), helper.absolutePos(buttonPos), LetterButtonEnum.A);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, LetterButton.CHARACTER, LetterButtonEnum.A, "LetterButton CHARACTER update")) {
            return;
        }

        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, survival, Direction.UP);
        GameTestBlockSupport.useWithoutItemOnFace(helper, leverPos, survival, Direction.UP);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "LetterButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, leverPos, AbstractButton.PRESSED, true, "LetterLever toggled on")) {
            return;
        }

        helper.runAfterDelay(31, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "LetterButton released at 30t")
                    || !GameTestBlockSupport.checkProperty(helper, leverPos, AbstractButton.PRESSED, true, "LetterLever stays on")) {
                return;
            }
            GameTestBlockSupport.useWithoutItemOnFace(helper, leverPos, survival, Direction.UP);
            if (!GameTestBlockSupport.checkProperty(helper, leverPos, AbstractButton.PRESSED, false, "LetterLever toggled off")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void abstractButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 2, 1);
        BlockPos buttonPos = new BlockPos(1, 3, 1);
        BlockPos adjacentWireSupport = new BlockPos(2, 2, 1);
        BlockPos adjacentWirePos = new BlockPos(2, 3, 1);
        BlockPos supportWireBase = new BlockPos(1, 1, 2);
        BlockPos supportWirePos = new BlockPos(1, 2, 2);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.OAK_LARGE_BUTTON.get());
        helper.setBlock(adjacentWireSupport, Blocks.STONE);
        helper.setBlock(adjacentWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(supportWireBase, Blocks.STONE);
        helper.setBlock(supportWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "AbstractButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 15, "AbstractButton adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 15, "AbstractButton support-adjacent wire powered")) {
            return;
        }

        helper.setBlock(buttonPos, Blocks.AIR);

        if (!GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 0, "AbstractButton adjacent wire cleared on removal")
                || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 0, "AbstractButton support-adjacent wire cleared on removal")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void pistonPushDestroysPressedAttachedButtonsAndClearsRedstone(GameTestHelper helper) {
        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        runFloorAttachedPistonCase(
                helper,
                player,
                InfinityButtonsBlocks.DEEPSLATE_BUTTON.get().defaultBlockState().setValue(AbstractButton.FACE, AttachFace.FLOOR),
                InfinityButtonsBlocks.DEEPSLATE_BUTTON.get().asItem(),
                "DeepslateButton",
                () -> runFloorAttachedPistonCase(
                        helper,
                        player,
                        InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get().defaultBlockState().setValue(AbstractButton.FACE, AttachFace.FLOOR),
                        InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get().asItem(),
                        "RedEmergencyButton",
                        () -> runLanternPistonCase(
                                helper,
                                player,
                                () -> runRedstoneTorchPistonCase(helper, player, helper::succeed)
                        )
                )
        );
    }

    private static void clearPistonTestArea(GameTestHelper helper) {
        for (int x = 1; x <= 5; x++) {
            for (int y = 1; y <= 5; y++) {
                for (int z = 1; z <= 4; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
        }
        AABB box = new AABB(helper.absolutePos(new BlockPos(3, 3, 2))).inflate(4.0d);
        for (ItemEntity itemEntity : helper.getLevel().getEntitiesOfClass(ItemEntity.class, box)) {
            itemEntity.discard();
        }
    }

    private static boolean assertDroppedItemPresent(GameTestHelper helper, BlockPos relativeCenter, Item expectedItem, String label) {
        AABB box = new AABB(helper.absolutePos(relativeCenter)).inflate(3.5d);
        boolean found = !helper.getLevel().getEntitiesOfClass(
                ItemEntity.class,
                box,
                entity -> entity.isAlive() && entity.getItem().is(expectedItem)
        ).isEmpty();
        if (!found) {
            GameTestBlockSupport.fail(helper, "Expected " + label + " to drop item " + expectedItem + " when pushed by piston");
            return false;
        }
        return true;
    }

    private static void runFloorAttachedPistonCase(
            GameTestHelper helper,
            Player player,
            BlockState buttonState,
            Item expectedDrop,
            String label,
            Runnable onComplete
    ) {
        clearPistonTestArea(helper);
        BlockPos pistonPowerPos = new BlockPos(1, 3, 2);
        BlockPos pistonPos = new BlockPos(2, 3, 2);
        BlockPos supportPos = new BlockPos(3, 2, 2);
        BlockPos buttonPos = new BlockPos(3, 3, 2);
        BlockPos adjacentWireBase = new BlockPos(3, 2, 3);
        BlockPos adjacentWirePos = new BlockPos(3, 3, 3);
        BlockPos supportWireBase = new BlockPos(4, 1, 2);
        BlockPos supportWirePos = new BlockPos(4, 2, 2);

        helper.setBlock(pistonPos, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, buttonState);
        helper.setBlock(adjacentWireBase, Blocks.STONE);
        helper.setBlock(adjacentWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(supportWireBase, Blocks.STONE);
        helper.setBlock(supportWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, label + " pressed")
                || !GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 15, label + " adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 15, label + " support wire powered")) {
            return;
        }

        helper.setBlock(pistonPowerPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(5, () -> {
            if (!helper.getBlockState(buttonPos).is(Blocks.PISTON_HEAD)) {
                GameTestBlockSupport.fail(helper, "Expected piston head at " + buttonPos + " after pushing " + label
                        + ", got " + helper.getBlockState(buttonPos));
                return;
            }
            if (!GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 0, label + " adjacent wire cleared after piston push")
                    || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 0, label + " support wire cleared after piston push")
                    || !assertDroppedItemPresent(helper, buttonPos, expectedDrop, label)) {
                return;
            }
            onComplete.run();
        });
    }

    private static void runLanternPistonCase(GameTestHelper helper, Player player, Runnable onComplete) {
        clearPistonTestArea(helper);
        BlockPos pistonPowerPos = new BlockPos(1, 3, 2);
        BlockPos pistonPos = new BlockPos(2, 3, 2);
        BlockPos buttonPos = new BlockPos(3, 3, 2);
        BlockPos supportPos = new BlockPos(3, 4, 2);
        BlockPos supportWirePos = new BlockPos(3, 5, 2);
        BlockPos adjacentWireBase = new BlockPos(3, 2, 3);
        BlockPos adjacentWirePos = new BlockPos(3, 3, 3);

        helper.setBlock(pistonPos, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.LANTERN_BUTTON.get().defaultBlockState());
        helper.setBlock(supportWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(adjacentWireBase, Blocks.STONE);
        helper.setBlock(adjacentWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.NORTH);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, LanternButton.PRESSED, true, "LanternButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 15, "LanternButton adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 15, "LanternButton support wire powered")) {
            return;
        }

        helper.setBlock(pistonPowerPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(5, () -> {
            if (!helper.getBlockState(buttonPos).is(Blocks.PISTON_HEAD)) {
                GameTestBlockSupport.fail(helper, "Expected piston head at " + buttonPos + " after pushing LanternButton, got "
                        + helper.getBlockState(buttonPos));
                return;
            }
            if (!GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 0, "LanternButton adjacent wire cleared after piston push")
                    || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 0, "LanternButton support wire cleared after piston push")
                    || !assertDroppedItemPresent(helper, buttonPos, InfinityButtonsBlocks.LANTERN_BUTTON.get().asItem(), "LanternButton")) {
                return;
            }
            onComplete.run();
        });
    }

    private static void runRedstoneTorchPistonCase(GameTestHelper helper, Player player, Runnable onComplete) {
        clearPistonTestArea(helper);
        BlockPos pistonPowerPos = new BlockPos(1, 3, 2);
        BlockPos pistonPos = new BlockPos(2, 3, 2);
        BlockPos supportPos = new BlockPos(3, 2, 2);
        BlockPos buttonPos = new BlockPos(3, 3, 2);
        BlockPos aboveBlockPos = new BlockPos(3, 4, 2);
        BlockPos aboveWirePos = new BlockPos(3, 5, 2);
        BlockPos adjacentWireBase = new BlockPos(3, 2, 3);
        BlockPos adjacentWirePos = new BlockPos(3, 3, 3);

        helper.setBlock(pistonPos, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState());
        helper.setBlock(aboveBlockPos, Blocks.STONE);
        helper.setBlock(aboveWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(adjacentWireBase, Blocks.STONE);
        helper.setBlock(adjacentWirePos, Blocks.REDSTONE_WIRE);

        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.NORTH);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, RedstoneTorchButton.LIT, true, "RedstoneTorchButton lit")
                || !GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 15, "RedstoneTorchButton adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, aboveWirePos, RedStoneWireBlock.POWER, 15, "RedstoneTorchButton above wire powered")) {
            return;
        }

        helper.setBlock(pistonPowerPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(5, () -> {
            if (!helper.getBlockState(buttonPos).is(Blocks.PISTON_HEAD)) {
                GameTestBlockSupport.fail(helper, "Expected piston head at " + buttonPos + " after pushing RedstoneTorchButton, got "
                        + helper.getBlockState(buttonPos));
                return;
            }
            if (!GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 0, "RedstoneTorchButton adjacent wire cleared after piston push")
                    || !GameTestBlockSupport.checkProperty(helper, aboveWirePos, RedStoneWireBlock.POWER, 0, "RedstoneTorchButton above wire cleared after piston push")
                    || !assertDroppedItemPresent(helper, buttonPos, InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().asItem(), "RedstoneTorchButton")) {
                return;
            }
            onComplete.run();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void arrowInHitboxExtendsWoodenButtonPulseUntilRemoved(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.OAK_LARGE_BUTTON.get());

        Arrow arrow = GameTestBlockSupport.spawnStationaryArrow(helper, buttonPos);
        helper.runAfterDelay(2, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "WoodenButton pressed by arrow")
                    || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "WoodenButton active arrow signal")) {
                return;
            }
            // Wait past the initial 30-tick pulse while the arrow remains inside the button hitbox
            helper.runAfterDelay(35, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "WoodenButton pulse extended while arrow remains")
                        || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "WoodenButton extended arrow signal")) {
                    return;
                }
                arrow.discard();
                helper.runAfterDelay(32, () -> {
                    if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "WoodenButton releases after arrow removed")
                            || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "WoodenButton signal cleared after arrow removed")) {
                        return;
                    }
                    helper.succeed();
                });
            });
        });
    }
}
