package net.larsmans.infinitybuttons.gametest;

import net.larsmans.infinitybuttons.IBEvents;
//? if <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
import net.minecraft.util.TriState;
*///?}
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if <1.21.5 {
import net.neoforged.neoforge.common.util.TriState;
//?}
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
//? if <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}

//? if <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class MixinAndEventCompatibilityGameTests {

    //? if <1.21.5 {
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
        if (state.canRedstoneConnectTo(helper.getLevel(), absPos, Direction.NORTH)) {
            fail(helper, "Decorative ChainBlock should not connect to adjacent redstone dust");
            return;
        }
        if (state.getSignal(helper.getLevel(), absPos, Direction.DOWN) != 0
                || state.getDirectSignal(helper.getLevel(), absPos, Direction.DOWN) != 0) {
            fail(helper, "Decorative ChainBlock should emit 0 redstone signal");
            return;
        }
        helper.succeed();
    }

    //? if <1.21.5 {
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
        BlockPos absMiddle = helper.absolutePos(middleChainPos);
        BlockPos absLamp = helper.absolutePos(lampPos);

        BlockState topState = helper.getBlockState(topChainPos);
        BlockState middleState = helper.getBlockState(middleChainPos);

        if (topState.isSignalSource()) {
            fail(helper, "ChainBlock should not override isSignalSource() globally");
            return;
        }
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
        if (topState.canRedstoneConnectTo(helper.getLevel(), absTop, Direction.NORTH)) {
            fail(helper, "Top chain should stop connecting to redstone after middle chain is broken");
            return;
        }
        if (topState.getSignal(helper.getLevel(), absTop, Direction.DOWN) != 0
                || helper.getLevel().hasNeighborSignal(absLamp)) {
            fail(helper, "Signal above top chain should drop to 0 after middle chain is broken");
            return;
        }

        helper.succeed();
    }

    //? if <1.21.5 {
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

    //? if <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void crouchClickOverrideBypassesModToolsAndDebugStick(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos sebPos = new BlockPos(1, 2, 1);
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(sebPos, InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get().defaultBlockState());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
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

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        PlayerInteractEvent.RightClickBlock stoneBlockEvent =
                new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, absSeb, hit);
        IBEvents.onRightClickBlock(stoneBlockEvent);
        if (stoneBlockEvent.getUseBlock() != TriState.TRUE || stoneBlockEvent.getUseItem() != TriState.FALSE) {
            fail(helper, "Regular held block while sneaking should still override UseBlock=TRUE and UseItem=FALSE");
            return;
        }

        if (!IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.DEBUG_STICK))
                || IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STONE))) {
            fail(helper, "Unexpected result from shouldBypassCrouchClickOverride");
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

    private static final class TestSkeleton extends Skeleton {
        private TestSkeleton(Level level) {
            super(EntityType.SKELETON, level);
        }

        private void invokePopulateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
            this.populateDefaultEquipmentSlots(random, difficulty);
        }
    }

    private static final class ZeroDoubleRandomSource implements RandomSource {
        private final RandomSource delegate;

        private ZeroDoubleRandomSource(RandomSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public RandomSource fork() {
            return new ZeroDoubleRandomSource(this.delegate.fork());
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
            return 0.0;
        }

        @Override
        public double nextGaussian() {
            return this.delegate.nextGaussian();
        }
    }
}
