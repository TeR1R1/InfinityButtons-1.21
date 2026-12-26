package net.larsmans.infinitybuttons.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
//? if fabric {
/*import net.fabricmc.fabric.api.event.player.UseBlockCallback;
*///?}
//? if neoforge {
import net.larsmans.infinitybuttons.IBEvents;
//?}
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.4 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//? if neoforge {
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
//?}

import java.util.UUID;

public final class GameTestBlockSupport {
    private GameTestBlockSupport() {
    }

    public static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }

    public static void placeFloorButton(GameTestHelper helper, BlockPos supportPos, BlockPos buttonPos, Block block) {
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(buttonPos, block.defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR));
    }

    public static void placeWallBlock(GameTestHelper helper, BlockPos supportPos, BlockPos blockPos, BlockState state) {
        helper.setBlock(supportPos, Blocks.STONE);
        helper.setBlock(blockPos, state);
    }

    public static Player makePlayer(GameTestHelper helper, GameType gameType) {
        Player player = helper.makeMockPlayer(gameType);
        gameType.updatePlayerAbilities(player.getAbilities());
        return player;
    }

    public static ServerPlayer makeSurvivalServerPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "test-mock-player");
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new MockServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        //? if neoforge {
        NetworkRegistry.configureMockConnection(connection);
        //?}
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        GameType.SURVIVAL.updatePlayerAbilities(player.getAbilities());
        return player;
    }

    public static InteractionResult useWithoutItemOnFace(
            GameTestHelper helper,
            BlockPos relativePos,
            Player player,
            Direction face
    ) {
        BlockPos absPos = helper.absolutePos(relativePos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), face, absPos, false);
        return helper.getBlockState(relativePos).useWithoutItem(helper.getLevel(), player, hit);
    }

    public static boolean useItemOnBlock(
            GameTestHelper helper,
            BlockPos relativePos,
            Player player,
            ItemStack stack,
            Direction face
    ) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos absPos = helper.absolutePos(relativePos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), face, absPos, false);
        //? if >=1.21.4 {
        /*InteractionResult result = helper.getBlockState(relativePos)
                .useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        return result.consumesAction();
        *///?} else {
        ItemInteractionResult result = helper.getBlockState(relativePos)
                .useItemOn(stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        return result.consumesAction();
        //?}
    }

    public static InteractionResult sneakUseWithoutItem(GameTestHelper helper, BlockPos relativePos, Player player) {
        boolean previous = player.isShiftKeyDown();
        player.setShiftKeyDown(true);
        try {
            return useWithoutItemOnFace(helper, relativePos, player, Direction.UP);
        } finally {
            player.setShiftKeyDown(previous);
        }
    }

    //? if neoforge {
    public static PlayerInteractEvent.RightClickBlock fireRightClickBlockEvent(
            GameTestHelper helper,
            BlockPos relativePos,
            Player player,
            boolean sneaking
    ) {
        boolean previous = player.isShiftKeyDown();
        player.setShiftKeyDown(sneaking);
        try {
            BlockPos absPos = helper.absolutePos(relativePos);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
            PlayerInteractEvent.RightClickBlock event =
                    new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, absPos, hit);
            IBEvents.onRightClickBlock(event);
            return event;
        } finally {
            player.setShiftKeyDown(previous);
        }
    }
    //?}

    //? if fabric {
    /*public static InteractionResult invokeUseBlockCallback(
            GameTestHelper helper,
            BlockPos relativePos,
            Player player,
            boolean sneaking
    ) {
        boolean previous = player.isShiftKeyDown();
        player.setShiftKeyDown(sneaking);
        try {
            BlockPos absPos = helper.absolutePos(relativePos);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false);
            return UseBlockCallback.EVENT.invoker().interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
        } finally {
            player.setShiftKeyDown(previous);
        }
    }
    *///?}

    public static Arrow spawnStationaryArrow(GameTestHelper helper, BlockPos relativePos) {
        Arrow arrow = helper.spawn(EntityType.ARROW, relativePos);
        BlockPos absPos = helper.absolutePos(relativePos);
        arrow.setNoGravity(true);
        arrow.setDeltaMovement(Vec3.ZERO);
        arrow.setPos(absPos.getX() + 0.5, absPos.getY() + 0.05, absPos.getZ() + 0.5);
        return arrow;
    }

    public static boolean checkSignal(
            GameTestHelper helper,
            BlockPos relativePos,
            Direction direction,
            int expectedWeak,
            int expectedDirect,
            String context
    ) {
        BlockPos absPos = helper.absolutePos(relativePos);
        BlockState state = helper.getBlockState(relativePos);
        int weak = state.getSignal(helper.getLevel(), absPos, direction);
        int direct = state.getDirectSignal(helper.getLevel(), absPos, direction);
        if (weak != expectedWeak || direct != expectedDirect) {
            fail(helper, context + ": expected weak=" + expectedWeak + ", direct=" + expectedDirect
                    + " at " + relativePos + " dir=" + direction + ", got weak=" + weak + ", direct=" + direct);
            return false;
        }
        return true;
    }

    public static <T extends Comparable<T>> boolean checkProperty(
            GameTestHelper helper,
            BlockPos relativePos,
            Property<T> property,
            T expected,
            String context
    ) {
        BlockState state = helper.getBlockState(relativePos);
        if (!state.hasProperty(property)) {
            fail(helper, context + ": block " + state.getBlock() + " missing property " + property.getName());
            return false;
        }
        T actual = state.getValue(property);
        if (!expected.equals(actual)) {
            fail(helper, context + ": expected " + property.getName() + "=" + expected + ", got " + actual);
            return false;
        }
        return true;
    }

    public static boolean checkBlock(GameTestHelper helper, BlockPos relativePos, Block expected, String context) {
        BlockState state = helper.getBlockState(relativePos);
        if (!state.is(expected)) {
            fail(helper, context + ": expected block " + expected + ", got " + state.getBlock());
            return false;
        }
        return true;
    }

    public static boolean hasAdvancement(GameTestHelper helper, ServerPlayer player, ResourceLocation id) {
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(id);
        if (holder == null) {
            return false;
        }
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static final class MockServerPlayer extends ServerPlayer {
        private MockServerPlayer(
                MinecraftServer server,
                ServerLevel level,
                GameProfile profile,
                ClientInformation clientInformation
        ) {
            super(server, level, profile, clientInformation);
        }
    }
}
