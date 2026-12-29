package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.IBEvents;
//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
//? if fabric {
/*import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
*///?}
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.larsmans.infinitybuttons.platform.IBServices;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
//? if fabric {
/*import net.minecraft.world.InteractionResult;
*///?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if fabric {
/*import net.minecraft.world.item.context.BlockPlaceContext;
*///?}
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
//? if fabric {
/*import net.minecraft.world.level.block.RedStoneWireBlock;
*///?}
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
//? if fabric {
/*import net.minecraft.world.level.block.state.properties.RedstoneSide;
*///?}
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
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
public class MixinAndEventCompatibilityGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void decorativeChainDoesNotConnectOrEmitRedstone(GameTestHelper helper) {
        BlockPos chainPos = new BlockPos(1, 2, 1);
        helper.setBlock(chainPos, Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));

        BlockPos absPos = helper.absolutePos(chainPos);
        BlockState state = helper.getBlockState(chainPos);
        if (state.isSignalSource()) {
            fail(helper, "Decorative ChainBlock should not unconditionally report isSignalSource() == true");
            return;
        }
        //? if neoforge {
        if (state.canRedstoneConnectTo(helper.getLevel(), absPos, Direction.NORTH)) {
            fail(helper, "Decorative ChainBlock should not connect to adjacent redstone dust");
            return;
        }
        //?} else {
        /*placeRedstoneDustLine(helper, chainPos.east());
        if (helper.getBlockState(chainPos.east()).getValue(RedStoneWireBlock.WEST) != RedstoneSide.NONE) {
            fail(helper, "Decorative ChainBlock should not connect to adjacent redstone dust");
            return;
        }
        *///?}
        if (state.getSignal(helper.getLevel(), absPos, Direction.DOWN) != 0
                || state.getDirectSignal(helper.getLevel(), absPos, Direction.DOWN) != 0) {
            fail(helper, "Decorative ChainBlock should emit 0 redstone signal");
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void lanternButtonChainConditionallyConnectsAndTransmitsRedstone(GameTestHelper helper) {
        BlockPos lampPos = new BlockPos(1, 5, 1);
        BlockPos topChainPos = new BlockPos(1, 4, 1);
        BlockPos middleChainPos = new BlockPos(1, 3, 1);
        BlockPos lanternLeverPos = new BlockPos(1, 2, 1);

        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        helper.setBlock(lampPos, Blocks.REDSTONE_LAMP);
        helper.setBlock(topChainPos, verticalChain);
        helper.setBlock(middleChainPos, verticalChain);
        helper.setBlock(lanternLeverPos, InfinityButtonsBlocks.LANTERN_LEVER.get().defaultBlockState());

        BlockPos absTop = helper.absolutePos(topChainPos);
        //? if neoforge {
        BlockPos absMiddle = helper.absolutePos(middleChainPos);
        //?}
        BlockPos absLamp = helper.absolutePos(lampPos);

        BlockState topState = helper.getBlockState(topChainPos);
        //? if neoforge {
        BlockState middleState = helper.getBlockState(middleChainPos);
        //?}

        if (topState.isSignalSource()) {
            fail(helper, "ChainBlock should not override isSignalSource() globally");
            return;
        }
        //? if neoforge {
        if (!topState.canRedstoneConnectTo(helper.getLevel(), absTop, Direction.NORTH)) {
            fail(helper, "Top vertical chain connected to LanternButton should allow horizontal redstone connection");
            return;
        }
        if (topState.canRedstoneConnectTo(helper.getLevel(), absTop, null)) {
            fail(helper, "Top vertical chain should not connect to redstone when direction is null");
            return;
        }
        if (middleState.canRedstoneConnectTo(helper.getLevel(), absMiddle, Direction.NORTH)) {
            fail(helper, "Middle chain in a LanternButton column should not connect to redstone");
            return;
        }
        //?} else {
        /*BlockPos topWirePos = topChainPos.east();
        placeRedstoneDustLine(helper, topWirePos);
        if (helper.getBlockState(topWirePos).getValue(RedStoneWireBlock.WEST) != RedstoneSide.SIDE) {
            fail(helper, "Expected RedStoneWireBlockMixin to connect dust to top ChainBlock above LanternButton (RedstoneSide.SIDE)");
            return;
        }
        BlockPos middleWirePos = middleChainPos.west();
        placeRedstoneDustLine(helper, middleWirePos);
        if (helper.getBlockState(middleWirePos).getValue(RedStoneWireBlock.EAST) != RedstoneSide.NONE) {
            fail(helper, "Middle chain in a LanternButton column should not connect to adjacent redstone dust");
            return;
        }
        *///?}
        if (topState.getSignal(helper.getLevel(), absTop, Direction.DOWN) != 0
                || helper.getBlockState(lampPos).getValue(RedstoneLampBlock.LIT)) {
            fail(helper, "Unpressed LanternLever should not power top chain or lamp");
            return;
        }

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(lanternLeverPos, player);

        if (topState.getSignal(helper.getLevel(), absTop, Direction.DOWN) != 15
                || topState.getDirectSignal(helper.getLevel(), absTop, Direction.DOWN) != 15) {
            fail(helper, "Pressed LanternLever should transmit 15 weak and direct signal upward through top chain");
            return;
        }
        if (topState.getSignal(helper.getLevel(), absTop, Direction.NORTH) != 0) {
            fail(helper, "Top chain should only emit signal upward (direction == DOWN)");
            return;
        }
        if (!helper.getBlockState(lampPos).getValue(RedstoneLampBlock.LIT)) {
            fail(helper, "Redstone lamp above top chain should light up when LanternLever is pressed");
            return;
        }

        // Breaking a middle chain should disconnect and drop the upward signal immediately
        helper.setBlock(middleChainPos, Blocks.AIR);
        //? if neoforge {
        if (topState.canRedstoneConnectTo(helper.getLevel(), absTop, Direction.NORTH)) {
            fail(helper, "Top chain should stop connecting to redstone after middle chain is broken");
            return;
        }
        //?} else {
        /*// Trigger shape recalculation on the adjacent redstone dust after middle chain removal
        placeRedstoneDustLine(helper, topWirePos);
        if (helper.getBlockState(topWirePos).getValue(RedStoneWireBlock.WEST) != RedstoneSide.NONE) {
            fail(helper, "Top chain should stop connecting to redstone dust after middle chain is broken");
            return;
        }
        *///?}
        if (topState.getSignal(helper.getLevel(), absTop, Direction.DOWN) != 0
                || helper.getLevel().hasNeighborSignal(absLamp)) {
            fail(helper, "Signal above top chain should drop to 0 after middle chain is broken");
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void mobMixinPreservesDefaultEquipmentOnEasterEgg(GameTestHelper helper) {
        TestSkeleton skeleton = new TestSkeleton(helper.getLevel());
        DifficultyInstance difficulty = helper.getLevel().getCurrentDifficultyAt(helper.absolutePos(BlockPos.ZERO));
        RandomSource alwaysTriggerRandom = new ZeroDoubleRandomSource(RandomSource.create(42L));

        skeleton.invokePopulateDefaultEquipmentSlots(alwaysTriggerRandom, difficulty);

        ItemStack mainHand = skeleton.getItemBySlot(EquipmentSlot.MAINHAND);
        if (!mainHand.is(Items.BOW)) {
            fail(helper, "Expected Skeleton to keep default MAINHAND bow when MobMixin triggers, got " + mainHand);
            return;
        }
        ItemStack head = skeleton.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof SafeEmergencyButtonItem)) {
            fail(helper, "Expected MobMixin easter egg to equip SafeEmergencyButtonItem on HEAD, got " + head);
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void mobMixinDoesNotEquipButtonWhenRandomAtOrAboveThreshold(GameTestHelper helper) {
        TestSkeleton skeleton = new TestSkeleton(helper.getLevel());
        DifficultyInstance difficulty = helper.getLevel().getCurrentDifficultyAt(helper.absolutePos(BlockPos.ZERO));
        RandomSource boundaryRandom = new FixedDoubleRandomSource(RandomSource.create(42L), 0.001);

        skeleton.invokePopulateDefaultEquipmentSlots(boundaryRandom, difficulty);

        ItemStack mainHand = skeleton.getItemBySlot(EquipmentSlot.MAINHAND);
        if (!mainHand.is(Items.BOW)) {
            fail(helper, "Expected Skeleton to keep default MAINHAND bow when MobMixin does not trigger, got " + mainHand);
            return;
        }
        ItemStack head = skeleton.getItemBySlot(EquipmentSlot.HEAD);
        if (head.getItem() instanceof SafeEmergencyButtonItem) {
            fail(helper, "Expected MobMixin not to equip SafeEmergencyButtonItem when random.nextDouble() >= 0.001, got " + head);
            return;
        }
        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void crouchClickOverrideBypassesModToolsAndDebugStick(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos sebPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(sebPos, InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get().defaultBlockState());

        Player player = GameTestBlockSupport.makePlayer(helper, GameType.SURVIVAL);
        ItemStack wrenchStack = new ItemStack(Items.BLAZE_ROD);
        if (!IBServices.PLATFORM.isWrench(wrenchStack)) {
            fail(helper, "Expected test-tagged blaze_rod to match c:tools/wrench tag");
            return;
        }

        //? if neoforge {
        player.setShiftKeyDown(true);

        BlockPos absSeb = helper.absolutePos(sebPos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absSeb), Direction.UP, absSeb, false);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DEBUG_STICK));
        PlayerInteractEvent.RightClickBlock debugStickEvent =
                new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, absSeb, hit);
        IBEvents.onRightClickBlock(debugStickEvent);
        if (debugStickEvent.getUseBlock() != TriState.DEFAULT || debugStickEvent.getUseItem() != TriState.DEFAULT) {
            fail(helper, "Debug stick should bypass crouch-click UseBlock/UseItem override");
            return;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, wrenchStack);
        PlayerInteractEvent.RightClickBlock wrenchEvent =
                new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, absSeb, hit);
        IBEvents.onRightClickBlock(wrenchEvent);
        if (wrenchEvent.getUseBlock() != TriState.DEFAULT || wrenchEvent.getUseItem() != TriState.DEFAULT) {
            fail(helper, "Item tagged c:tools/wrench should bypass crouch-click UseBlock/UseItem override");
            return;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        PlayerInteractEvent.RightClickBlock stoneBlockEvent =
                new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, absSeb, hit);
        IBEvents.onRightClickBlock(stoneBlockEvent);
        if (stoneBlockEvent.getUseBlock() != TriState.TRUE || stoneBlockEvent.getUseItem() != TriState.FALSE) {
            fail(helper, "Regular held block while sneaking should still override UseBlock=TRUE and UseItem=FALSE");
            return;
        }
        //?} else {
        /*player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DEBUG_STICK));
        InteractionResult debugStickRes = GameTestBlockSupport.invokeUseBlockCallback(helper, sebPos, player, true);
        if (debugStickRes != InteractionResult.PASS
                || helper.getBlockState(sebPos).getValue(SafeEmergencyButton.STATE) != SEBStateEnum.CLOSED) {
            fail(helper, "Debug stick should bypass Fabric UseBlockCallback crouch-click override");
            return;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, wrenchStack);
        InteractionResult wrenchRes = GameTestBlockSupport.invokeUseBlockCallback(helper, sebPos, player, true);
        if (wrenchRes != InteractionResult.PASS
                || helper.getBlockState(sebPos).getValue(SafeEmergencyButton.STATE) != SEBStateEnum.CLOSED) {
            fail(helper, "Item tagged c:tools/wrench should bypass Fabric UseBlockCallback crouch-click override");
            return;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        InteractionResult stoneRes = GameTestBlockSupport.invokeUseBlockCallback(helper, sebPos, player, true);
        if (!stoneRes.consumesAction()
                || helper.getBlockState(sebPos).getValue(SafeEmergencyButton.STATE) != SEBStateEnum.OPEN) {
            fail(helper, "Regular held block while sneaking should trigger Fabric UseBlockCallback override");
            return;
        }
        *///?}

        if (!IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.DEBUG_STICK))
                || !IBEvents.shouldBypassCrouchClickOverride(wrenchStack)
                || IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STONE))) {
            fail(helper, "Unexpected result from shouldBypassCrouchClickOverride");
            return;
        }

        helper.succeed();
    }

    //? if fabric {
    /*private static void placeRedstoneDustLine(GameTestHelper helper, BlockPos wirePos) {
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
    *///?}

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }

    private static final class TestSkeleton extends Skeleton {
        private TestSkeleton(Level level) {
            super(EntityType.SKELETON, level);
        }

        private void invokePopulateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
            this.populateDefaultEquipmentSlots(random, difficulty);
        }
    }

    private static final class ZeroDoubleRandomSource extends FixedDoubleRandomSource {
        private ZeroDoubleRandomSource(RandomSource delegate) {
            super(delegate, 0.0);
        }
    }

    private static class FixedDoubleRandomSource implements RandomSource {
        private final RandomSource delegate;
        private final double fixedDouble;

        private FixedDoubleRandomSource(RandomSource delegate, double fixedDouble) {
            this.delegate = delegate;
            this.fixedDouble = fixedDouble;
        }

        @Override
        public RandomSource fork() {
            return new FixedDoubleRandomSource(this.delegate.fork(), this.fixedDouble);
        }

        @Override
        public PositionalRandomFactory forkPositional() {
            return this.delegate.forkPositional();
        }

        @Override
        public void setSeed(long seed) {
            this.delegate.setSeed(seed);
        }

        @Override
        public int nextInt() {
            return this.delegate.nextInt();
        }

        @Override
        public int nextInt(int bound) {
            return this.delegate.nextInt(bound);
        }

        @Override
        public long nextLong() {
            return this.delegate.nextLong();
        }

        @Override
        public boolean nextBoolean() {
            return this.delegate.nextBoolean();
        }

        @Override
        public float nextFloat() {
            return this.delegate.nextFloat();
        }

        @Override
        public double nextDouble() {
            return this.fixedDouble;
        }

        @Override
        public double nextGaussian() {
            return this.delegate.nextGaussian();
        }
    }
}
