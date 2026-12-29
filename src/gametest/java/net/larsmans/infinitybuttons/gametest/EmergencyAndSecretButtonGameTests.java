package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
//? if fabric {
/*import net.minecraft.tags.BlockTags;
*///?}
//? if neoforge && >=1.21.5 {
/*import net.minecraft.util.TriState;
*///?}
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class EmergencyAndSecretButtonGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void emergencyButtonSignalTriggerAndVillagerPanic(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos villagerFloor = new BlockPos(3, 1, 2);
        BlockPos villagerPos = new BlockPos(3, 2, 2);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get());
        helper.setBlock(villagerFloor, Blocks.STONE);
        Villager villager = helper.spawn(EntityType.VILLAGER, villagerPos);

        if (villager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME).isPresent()) {
            GameTestBlockSupport.fail(helper, "Villager should not have HEARD_BELL_TIME before emergency press");
            return;
        }

        ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        ResourceLocation emergencyAdvId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "emergency");

        long gameTimeBefore = helper.getLevel().getGameTime();
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "EmergencyButton pressed")
                || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 15, 15, "EmergencyButton signal")) {
            return;
        }
        if (!GameTestBlockSupport.hasAdvancement(helper, player, emergencyAdvId)) {
            GameTestBlockSupport.fail(helper, "Expected EMERGENCY_TRIGGER to grant infinitybuttons:emergency");
            return;
        }
        Optional<Long> bellMemory = villager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME);
        if (bellMemory.isEmpty() || bellMemory.get() != gameTimeBefore) {
            GameTestBlockSupport.fail(helper, "Expected villager HEARD_BELL_TIME=" + gameTimeBefore + ", got " + bellMemory);
            return;
        }

        helper.runAfterDelay(9, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "EmergencyButton at 9t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "EmergencyButton released at 10t")
                        || !GameTestBlockSupport.checkSignal(helper, buttonPos, Direction.UP, 0, 0, "EmergencyButton signal cleared")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void safeEmergencyButtonStateMachineAndVillagerPanic(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos sebPos = new BlockPos(1, 2, 1);
        BlockPos villagerFloor = new BlockPos(3, 1, 2);
        BlockPos villagerPos = new BlockPos(3, 2, 2);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, sebPos, InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get());
        helper.setBlock(villagerFloor, Blocks.STONE);
        Villager villager = helper.spawn(EntityType.VILLAGER, villagerPos);

        ServerPlayer survival = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
        Player adventure = GameTestBlockSupport.makePlayer(helper, GameType.ADVENTURE);

        if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.CLOSED, "Initial CLOSED state")) {
            return;
        }

        // Direct click on CLOSED is ignored
        GameTestBlockSupport.useWithoutItemOnFace(helper, sebPos, survival, Direction.UP);
        if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.CLOSED, "Direct click on CLOSED ignored")
                || !GameTestBlockSupport.checkSignal(helper, sebPos, Direction.UP, 0, 0, "CLOSED emits no signal")) {
            return;
        }

        // Adventure player cannot open cover
        GameTestBlockSupport.sneakUseWithoutItem(helper, sebPos, adventure);
        if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.CLOSED, "Adventure cannot open cover")) {
            return;
        }

        // IBEvents / UseBlockCallback sneak override
        //? if neoforge {
        PlayerInteractEvent.RightClickBlock sneakEvent =
                GameTestBlockSupport.fireRightClickBlockEvent(helper, sebPos, survival, true);
        if (sneakEvent.getUseBlock() != TriState.TRUE || sneakEvent.getUseItem() != TriState.FALSE) {
            GameTestBlockSupport.fail(helper, "Expected IBEvents crouch override on SafeEmergencyButton");
            return;
        }

        // Survival sneak-click opens cover to OPEN
        GameTestBlockSupport.sneakUseWithoutItem(helper, sebPos, survival);
        //?} else {
        /*InteractionResult sneakResult = GameTestBlockSupport.invokeUseBlockCallback(helper, sebPos, survival, true);
        if (!sneakResult.consumesAction()) {
            GameTestBlockSupport.fail(helper, "Expected Fabric UseBlockCallback crouch override on SafeEmergencyButton, got " + sneakResult);
            return;
        }
        *///?}
        if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.OPEN, "Opened to OPEN")
                || !GameTestBlockSupport.checkSignal(helper, sebPos, Direction.UP, 0, 0, "OPEN emits no signal")) {
            return;
        }

        // Click on OPEN presses button, triggers signal + advancement + villager panic
        ResourceLocation emergencyAdvId = ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "emergency");
        long pressTime = helper.getLevel().getGameTime();
        GameTestBlockSupport.useWithoutItemOnFace(helper, sebPos, survival, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.PRESSED, "Pressed from OPEN")
                || !GameTestBlockSupport.checkSignal(helper, sebPos, Direction.UP, 15, 15, "PRESSED signal")) {
            return;
        }
        if (!GameTestBlockSupport.hasAdvancement(helper, survival, emergencyAdvId)) {
            GameTestBlockSupport.fail(helper, "Expected SafeEmergencyButton press to grant infinitybuttons:emergency");
            return;
        }
        Optional<Long> bellMemory = villager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME);
        if (bellMemory.isEmpty() || bellMemory.get() != pressTime) {
            GameTestBlockSupport.fail(helper, "Expected villager HEARD_BELL_TIME=" + pressTime + ", got " + bellMemory);
            return;
        }

        helper.runAfterDelay(11, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.OPEN, "Returns to OPEN after 10t")
                    || !GameTestBlockSupport.checkSignal(helper, sebPos, Direction.UP, 0, 0, "OPEN signal cleared")) {
                return;
            }
            // Survival sneak-click closes cover back to CLOSED
            GameTestBlockSupport.sneakUseWithoutItem(helper, sebPos, survival);
            if (!GameTestBlockSupport.checkProperty(helper, sebPos, SafeEmergencyButton.STATE, SEBStateEnum.CLOSED, "Closed back to CLOSED")) {
                return;
            }
            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void secretButtonFacingGuardAndBookshelfEnchantPower(GameTestHelper helper) {
        BlockPos bookshelfPos = new BlockPos(1, 2, 2);
        BlockPos brickPos = new BlockPos(3, 2, 2);

        BlockState bookshelfState = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH);
        BlockState brickState = InfinityButtonsBlocks.BRICK_SECRET_BUTTON.get().defaultBlockState()
                .setValue(AbstractHorizontalButton.FACING, Direction.NORTH);

        helper.setBlock(bookshelfPos, bookshelfState);
        helper.setBlock(brickPos, brickState);

        //? if neoforge {
        float bookshelfBonus = helper.getBlockState(bookshelfPos)
                .getEnchantPowerBonus(helper.getLevel(), helper.absolutePos(bookshelfPos));
        float brickBonus = helper.getBlockState(brickPos)
                .getEnchantPowerBonus(helper.getLevel(), helper.absolutePos(brickPos));
        if (bookshelfBonus != 1.0f) {
            GameTestBlockSupport.fail(helper, "Expected BookshelfSecretButton enchant power 1.0f, got " + bookshelfBonus);
            return;
        }
        if (brickBonus != 0.0f) {
            GameTestBlockSupport.fail(helper, "Expected BrickSecretButton enchant power 0.0f, got " + brickBonus);
            return;
        }
        //?} else {
        /*if (!helper.getBlockState(bookshelfPos).is(BlockTags.ENCHANTMENT_POWER_PROVIDER)) {
            GameTestBlockSupport.fail(helper, "Expected BookshelfSecretButton to be in ENCHANTMENT_POWER_PROVIDER tag");
            return;
        }
        if (helper.getBlockState(brickPos).is(BlockTags.ENCHANTMENT_POWER_PROVIDER)) {
            GameTestBlockSupport.fail(helper, "Expected BrickSecretButton not to be in ENCHANTMENT_POWER_PROVIDER tag");
            return;
        }
        *///?}

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        for (Direction face : Direction.values()) {
            if (face == Direction.NORTH) {
                continue;
            }
            InteractionResult res = GameTestBlockSupport.useWithoutItemOnFace(helper, bookshelfPos, player, face);
            if (res != InteractionResult.FAIL
                    || !GameTestBlockSupport.checkProperty(helper, bookshelfPos, AbstractHorizontalButton.PRESSED, false, "Non-facing click ignored " + face)) {
                return;
            }
        }

        InteractionResult frontRes = GameTestBlockSupport.useWithoutItemOnFace(helper, bookshelfPos, player, Direction.NORTH);
        if (!frontRes.consumesAction()
                || !GameTestBlockSupport.checkProperty(helper, bookshelfPos, AbstractHorizontalButton.PRESSED, true, "Front face activates secret button")
                || !GameTestBlockSupport.checkSignal(helper, bookshelfPos, Direction.NORTH, 15, 15, "Secret button active signal")) {
            return;
        }

        helper.runAfterDelay(49, () -> {
            if (!GameTestBlockSupport.checkProperty(helper, bookshelfPos, AbstractHorizontalButton.PRESSED, true, "SecretButton at 49t")) {
                return;
            }
            helper.runAfterDelay(2, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, bookshelfPos, AbstractHorizontalButton.PRESSED, false, "SecretButton released at 50t")
                        || !GameTestBlockSupport.checkSignal(helper, bookshelfPos, Direction.NORTH, 0, 0, "SecretButton signal cleared")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void emergencyButtonRangeModeVillagerPanicUsesBlockMultiplier(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos inRangePos = buttonPos.above(10);
        BlockPos outOfRangePos = buttonPos.above(20);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get());

        InfinityButtonsConfig.ServerConfig originalConfig = InfinityButtonsConfig.server();
        Path tempConfigDir = null;
        Villager inRangeVillager = null;
        Villager outOfRangeVillager = null;
        try {
            tempConfigDir = Files.createTempDirectory("ib-alarm-range-gametest");
            InfinityButtonsConfig.ServerConfig rangeOneConfig = new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.RANGE,
                    InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE,
                    true,
                    originalConfig.forceHideSecretButtons(),
                    originalConfig.forceHideTorchButtons(),
                    originalConfig.forceHideLanternButtons()
            );
            InfinityButtonsConfig.saveServer(tempConfigDir, rangeOneConfig);
            InfinityButtonsConfig.loadServer(tempConfigDir);

            inRangeVillager = helper.spawn(EntityType.VILLAGER, inRangePos);
            inRangeVillager.setNoGravity(true);
            outOfRangeVillager = helper.spawn(EntityType.VILLAGER, outOfRangePos);
            outOfRangeVillager.setNoGravity(true);

            ServerPlayer player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
            long gameTimeBefore = helper.getLevel().getGameTime();
            GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

            Optional<Long> inRangeBell = inRangeVillager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME);
            if (inRangeBell.isEmpty() || inRangeBell.get() != gameTimeBefore) {
                GameTestBlockSupport.fail(
                        helper,
                        "Expected villager at 10 blocks (within 1*16=16 blocks) to panic with HEARD_BELL_TIME="
                                + gameTimeBefore + ", got " + inRangeBell
                );
                return;
            }
            Optional<Long> outOfRangeBell = outOfRangeVillager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME);
            if (outOfRangeBell.isPresent()) {
                GameTestBlockSupport.fail(
                        helper,
                        "Expected villager at 20 blocks (beyond 1*16=16 blocks) not to panic, got " + outOfRangeBell
                );
                return;
            }

            helper.succeed();
        } catch (IOException e) {
            GameTestBlockSupport.fail(helper, "Failed to set temporary server config for alarm range test: " + e.getMessage());
        } finally {
            if (inRangeVillager != null) {
                inRangeVillager.discard();
            }
            if (outOfRangeVillager != null) {
                outOfRangeVillager.discard();
            }
            if (tempConfigDir != null) {
                try {
                    InfinityButtonsConfig.saveServer(tempConfigDir, originalConfig);
                    InfinityButtonsConfig.loadServer(tempConfigDir);
                } catch (IOException ignored) {
                    // Best-effort restore.
                }
                try {
                    Files.deleteIfExists(tempConfigDir.resolve(InfinityButtonsConfig.SERVER_FILE_NAME));
                    Files.deleteIfExists(tempConfigDir);
                } catch (IOException ignored) {
                    // Best-effort cleanup.
                }
            }
        }
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void horizontalSecretButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        BlockPos buttonPos = new BlockPos(2, 2, 2);
        BlockPos backingPos = new BlockPos(2, 2, 3);
        BlockPos adjacentWireBase = new BlockPos(3, 1, 2);
        BlockPos adjacentWirePos = new BlockPos(3, 2, 2);
        BlockPos backingWireBase = new BlockPos(2, 1, 4);
        BlockPos backingWirePos = new BlockPos(2, 2, 4);

        helper.setBlock(backingPos, Blocks.STONE);
        helper.setBlock(
                buttonPos,
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState()
                        .setValue(AbstractHorizontalButton.FACING, Direction.NORTH)
        );
        helper.setBlock(adjacentWireBase, Blocks.STONE);
        helper.setBlock(adjacentWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(backingWireBase, Blocks.STONE);
        helper.setBlock(backingWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractHorizontalButton.PRESSED, true, "AbstractHorizontalButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 15, "AbstractHorizontalButton adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, backingWirePos, RedStoneWireBlock.POWER, 15, "AbstractHorizontalButton backing-adjacent wire powered")) {
            return;
        }

        helper.setBlock(buttonPos, Blocks.AIR);

        if (!GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 0, "AbstractHorizontalButton adjacent wire cleared on removal")
                || !GameTestBlockSupport.checkProperty(helper, backingWirePos, RedStoneWireBlock.POWER, 0, "AbstractHorizontalButton backing-adjacent wire cleared on removal")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void safeEmergencyButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 2, 1);
        BlockPos buttonPos = new BlockPos(1, 3, 1);
        BlockPos adjacentWireBase = new BlockPos(2, 2, 1);
        BlockPos adjacentWirePos = new BlockPos(2, 3, 1);
        BlockPos supportWireBase = new BlockPos(1, 1, 2);
        BlockPos supportWirePos = new BlockPos(1, 2, 2);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get());
        helper.setBlock(adjacentWireBase, Blocks.STONE);
        helper.setBlock(adjacentWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(supportWireBase, Blocks.STONE);
        helper.setBlock(supportWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.sneakUseWithoutItem(helper, buttonPos, player);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, SafeEmergencyButton.STATE, SEBStateEnum.OPEN, "SafeEmergencyButton opened")) {
            return;
        }
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, SafeEmergencyButton.STATE, SEBStateEnum.PRESSED, "SafeEmergencyButton pressed")
                || !GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 15, "SafeEmergencyButton adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 15, "SafeEmergencyButton support-adjacent wire powered")) {
            return;
        }

        helper.setBlock(buttonPos, Blocks.AIR);

        if (!GameTestBlockSupport.checkProperty(helper, adjacentWirePos, RedStoneWireBlock.POWER, 0, "SafeEmergencyButton adjacent wire cleared on removal")
                || !GameTestBlockSupport.checkProperty(helper, supportWirePos, RedStoneWireBlock.POWER, 0, "SafeEmergencyButton support-adjacent wire cleared on removal")) {
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void emergencyButtonGlobalModeVillagerPanicBeyondRange(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos beyondRangePos = buttonPos.above(24);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get());

        InfinityButtonsConfig.ServerConfig originalConfig = InfinityButtonsConfig.server();
        Path tempConfigDir = null;
        Villager farVillager = null;
        ServerPlayer player = null;
        try {
            tempConfigDir = Files.createTempDirectory("ib-alarm-global-villager-gametest");
            InfinityButtonsConfig.ServerConfig globalConfig = new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.GLOBAL,
                    InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE,
                    true,
                    originalConfig.forceHideSecretButtons(),
                    originalConfig.forceHideTorchButtons(),
                    originalConfig.forceHideLanternButtons()
            );
            InfinityButtonsConfig.saveServer(tempConfigDir, globalConfig);
            InfinityButtonsConfig.loadServer(tempConfigDir);

            farVillager = helper.spawn(EntityType.VILLAGER, beyondRangePos);
            farVillager.setNoGravity(true);

            player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
            long gameTimeBefore = helper.getLevel().getGameTime();
            GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

            Optional<Long> bellMemory = farVillager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME);
            if (bellMemory.isEmpty() || bellMemory.get() != gameTimeBefore) {
                GameTestBlockSupport.fail(
                        helper,
                        "Expected villager at 24 blocks to panic in GLOBAL mode with HEARD_BELL_TIME="
                                + gameTimeBefore + ", got " + bellMemory
                );
                return;
            }

            helper.succeed();
        } catch (IOException e) {
            GameTestBlockSupport.fail(helper, "Failed to set temporary server config for GLOBAL villager panic test: " + e.getMessage());
        } finally {
            if (farVillager != null) {
                farVillager.discard();
            }
            if (player != null) {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
            restoreServerConfig(tempConfigDir, originalConfig);
        }
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void emergencyButtonVillagerPanicDisabledSuppressesBellMemory(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        BlockPos inRangePos = buttonPos.above(4);

        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get());

        InfinityButtonsConfig.ServerConfig originalConfig = InfinityButtonsConfig.server();
        Path tempConfigDir = null;
        Villager nearbyVillager = null;
        ServerPlayer player = null;
        try {
            tempConfigDir = Files.createTempDirectory("ib-alarm-panic-disabled-gametest");
            InfinityButtonsConfig.ServerConfig panicDisabledConfig = new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.RANGE,
                    InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE,
                    false,
                    originalConfig.forceHideSecretButtons(),
                    originalConfig.forceHideTorchButtons(),
                    originalConfig.forceHideLanternButtons()
            );
            InfinityButtonsConfig.saveServer(tempConfigDir, panicDisabledConfig);
            InfinityButtonsConfig.loadServer(tempConfigDir);

            nearbyVillager = helper.spawn(EntityType.VILLAGER, inRangePos);
            nearbyVillager.setNoGravity(true);

            player = GameTestBlockSupport.makeSurvivalServerPlayer(helper);
            GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, player, Direction.UP);

            if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "EmergencyButton pressed with panic disabled")) {
                return;
            }
            Optional<Long> bellMemory = nearbyVillager.getBrain().getMemory(MemoryModuleType.HEARD_BELL_TIME);
            if (bellMemory.isPresent()) {
                GameTestBlockSupport.fail(
                        helper,
                        "Expected in-range villager not to record HEARD_BELL_TIME when alarmVillagerPanic=false, got " + bellMemory
                );
                return;
            }

            helper.succeed();
        } catch (IOException e) {
            GameTestBlockSupport.fail(helper, "Failed to set temporary server config for panic-disabled test: " + e.getMessage());
        } finally {
            if (nearbyVillager != null) {
                nearbyVillager.discard();
            }
            if (player != null) {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
            restoreServerConfig(tempConfigDir, originalConfig);
        }
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty", timeoutTicks = 200)
    //?}
    public static void pistonPushMovesPressedSecretButtonClearsOldRedstoneAndReleases(GameTestHelper helper) {
        BlockPos pistonPowerPos = new BlockPos(1, 2, 2);
        BlockPos pistonPos = new BlockPos(2, 2, 2);
        BlockPos oldButtonPos = new BlockPos(3, 2, 2);
        BlockPos newButtonPos = new BlockPos(4, 2, 2);
        BlockPos oldAdjacentWireBase = new BlockPos(3, 1, 1);
        BlockPos oldAdjacentWirePos = new BlockPos(3, 2, 1);
        BlockPos oldBackingPos = new BlockPos(3, 2, 3);
        BlockPos oldBackingWireBase = new BlockPos(3, 1, 4);
        BlockPos oldBackingWirePos = new BlockPos(3, 2, 4);
        BlockPos newAdjacentWireBase = new BlockPos(5, 1, 2);
        BlockPos newAdjacentWirePos = new BlockPos(5, 2, 2);

        helper.setBlock(pistonPos, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(oldBackingPos, Blocks.STONE);
        helper.setBlock(
                oldButtonPos,
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState()
                        .setValue(AbstractHorizontalButton.FACING, Direction.NORTH)
        );
        helper.setBlock(oldAdjacentWireBase, Blocks.STONE);
        helper.setBlock(oldAdjacentWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(oldBackingWireBase, Blocks.STONE);
        helper.setBlock(oldBackingWirePos, Blocks.REDSTONE_WIRE);
        helper.setBlock(newAdjacentWireBase, Blocks.STONE);
        helper.setBlock(newAdjacentWirePos, Blocks.REDSTONE_WIRE);

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        GameTestBlockSupport.useWithoutItemOnFace(helper, oldButtonPos, player, Direction.NORTH);

        if (!GameTestBlockSupport.checkProperty(helper, oldButtonPos, AbstractHorizontalButton.PRESSED, true, "SecretButton pressed before piston push")
                || !GameTestBlockSupport.checkProperty(helper, oldAdjacentWirePos, RedStoneWireBlock.POWER, 15, "SecretButton old adjacent wire powered")
                || !GameTestBlockSupport.checkProperty(helper, oldBackingWirePos, RedStoneWireBlock.POWER, 15, "SecretButton old backing wire powered")) {
            return;
        }

        helper.setBlock(pistonPowerPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(5, () -> {
            if (!helper.getBlockState(newButtonPos).is(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get())) {
                GameTestBlockSupport.fail(helper, "Expected BOOKSHELF_SECRET_BUTTON at " + newButtonPos + " after piston push, got "
                        + helper.getBlockState(newButtonPos));
                return;
            }
            if (!GameTestBlockSupport.checkProperty(helper, oldAdjacentWirePos, RedStoneWireBlock.POWER, 0, "SecretButton old adjacent wire cleared after piston push")
                    || !GameTestBlockSupport.checkProperty(helper, oldBackingWirePos, RedStoneWireBlock.POWER, 0, "SecretButton old backing wire cleared after piston push")
                    || !GameTestBlockSupport.checkProperty(helper, newAdjacentWirePos, RedStoneWireBlock.POWER, 15, "SecretButton new adjacent wire powered after piston push")) {
                return;
            }

            helper.runAfterDelay(55, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, newButtonPos, AbstractHorizontalButton.PRESSED, false, "SecretButton released at new position")
                        || !GameTestBlockSupport.checkProperty(helper, newAdjacentWirePos, RedStoneWireBlock.POWER, 0, "SecretButton new adjacent wire cleared on release")) {
                    return;
                }

                GameTestBlockSupport.useWithoutItemOnFace(helper, newButtonPos, player, Direction.NORTH);
                if (!GameTestBlockSupport.checkProperty(helper, newButtonPos, AbstractHorizontalButton.PRESSED, true, "SecretButton re-pressable at new position")
                        || !GameTestBlockSupport.checkProperty(helper, newAdjacentWirePos, RedStoneWireBlock.POWER, 15, "SecretButton new adjacent wire re-powered")) {
                    return;
                }
                helper.succeed();
            });
        });
    }

    private static void restoreServerConfig(Path tempConfigDir, InfinityButtonsConfig.ServerConfig originalConfig) {
        if (tempConfigDir == null) {
            return;
        }
        try {
            InfinityButtonsConfig.saveServer(tempConfigDir, originalConfig);
            InfinityButtonsConfig.loadServer(tempConfigDir);
        } catch (IOException ignored) {
            // Best-effort restore.
        }
        try {
            Files.deleteIfExists(tempConfigDir.resolve(InfinityButtonsConfig.SERVER_FILE_NAME));
            Files.deleteIfExists(tempConfigDir);
        } catch (IOException ignored) {
            // Best-effort cleanup.
        }
    }
}
