package net.larsmans.infinitybuttons.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.ConfigSyncPayload;
import net.larsmans.infinitybuttons.network.IBNetwork;
import net.larsmans.infinitybuttons.network.LetterButtonSelectPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if neoforge && <1.21.5 {
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
//? if >=1.21.5 {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}
//? if neoforge {
import net.neoforged.neoforge.network.registration.NetworkRegistry;
//?}

import java.util.UUID;

//? if neoforge && <1.21.5 {
@GameTestHolder(InfinityButtons.MOD_ID)
@PrefixGameTestTemplate(false)
//?}
public class NetworkPayloadGameTests {

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonSelectRejectsUnloadedChunk(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createRealServerPlayer(level, GameType.SURVIVAL);
        BlockPos unloadedPos = new BlockPos(300_000, 64, 300_000);

        if (level.isLoaded(unloadedPos)) {
            fail(helper, "Expected far-away position " + unloadedPos + " to be unloaded before test");
            return;
        }

        LetterButtonSelectPayload payload = new LetterButtonSelectPayload(unloadedPos, LetterButtonEnum.A);
        LetterButtonSelectPayload.handle(payload, player);

        if (level.isLoaded(unloadedPos)) {
            fail(helper, "LetterButtonSelectPayload.handle unexpectedly loaded chunk at " + unloadedPos);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonSelectRejectsOutOfReach(GameTestHelper helper) {
        BlockPos buttonPos = placeLetterButton(helper, new BlockPos(1, 2, 1));
        BlockPos absPos = helper.absolutePos(buttonPos);

        ServerPlayer player = createRealServerPlayer(helper.getLevel(), GameType.SURVIVAL);
        player.setPos(absPos.getX() + 50.5, absPos.getY(), absPos.getZ() + 50.5);

        if (!LetterButton.canEdit(player)) {
            fail(helper, "Expected survival player to satisfy LetterButton.canEdit");
            return;
        }
        if (player.canInteractWithBlock(absPos, 1.0)) {
            fail(helper, "Expected distant player to be out of interaction reach");
            return;
        }

        LetterButtonSelectPayload payload = new LetterButtonSelectPayload(absPos, LetterButtonEnum.Z);
        LetterButtonSelectPayload.handle(payload, player);

        LetterButtonEnum actual = helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER);
        if (actual != LetterButtonEnum.NONE) {
            fail(helper, "Out-of-reach player unexpectedly modified LetterButton to " + actual);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonSelectRejectsSpectatorAndAdventure(GameTestHelper helper) {
        BlockPos buttonPos = placeLetterButton(helper, new BlockPos(1, 2, 1));
        BlockPos absPos = helper.absolutePos(buttonPos);

        ServerPlayer player = createRealServerPlayer(helper.getLevel(), GameType.SPECTATOR);
        player.setPos(absPos.getX() + 0.5, absPos.getY(), absPos.getZ() + 0.5);

        if (!player.isSpectator() || LetterButton.canEdit(player)) {
            fail(helper, "Expected spectator player to fail LetterButton.canEdit");
            return;
        }
        if (!player.canInteractWithBlock(absPos, 1.0)) {
            fail(helper, "Expected positioned player to be within block reach");
            return;
        }

        LetterButtonSelectPayload.handle(
                new LetterButtonSelectPayload(absPos, LetterButtonEnum.S),
                player
        );
        if (helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER) != LetterButtonEnum.NONE) {
            fail(helper, "Spectator player unexpectedly modified LetterButton");
            return;
        }

        player.setGameMode(GameType.ADVENTURE);
        if (player.isSpectator() || player.getAbilities().mayBuild || LetterButton.canEdit(player)) {
            fail(helper, "Expected adventure player to have mayBuild=false and fail LetterButton.canEdit");
            return;
        }

        LetterButtonSelectPayload.handle(
                new LetterButtonSelectPayload(absPos, LetterButtonEnum.A),
                player
        );
        if (helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER) != LetterButtonEnum.NONE) {
            fail(helper, "Adventure player unexpectedly modified LetterButton");
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonSelectIgnoresNonLetterButtonBlock(GameTestHelper helper) {
        BlockPos stonePos = new BlockPos(1, 2, 1);
        helper.setBlock(stonePos, Blocks.STONE);
        BlockPos absPos = helper.absolutePos(stonePos);

        ServerPlayer player = createRealServerPlayer(helper.getLevel(), GameType.SURVIVAL);
        player.setPos(absPos.getX() + 0.5, absPos.getY(), absPos.getZ() + 0.5);

        LetterButtonSelectPayload.handle(
                new LetterButtonSelectPayload(absPos, LetterButtonEnum.B),
                player
        );

        BlockState stateAfter = helper.getBlockState(stonePos);
        if (!stateAfter.is(Blocks.STONE)) {
            fail(helper, "Expected STONE block to remain unchanged, got " + stateAfter);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonSelectIgnoresNonServerPlayer(GameTestHelper helper) {
        BlockPos buttonPos = placeLetterButton(helper, new BlockPos(1, 2, 1));
        BlockPos absPos = helper.absolutePos(buttonPos);

        Player nonServerPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
        GameType.SURVIVAL.updatePlayerAbilities(nonServerPlayer.getAbilities());
        nonServerPlayer.setPos(absPos.getX() + 0.5, absPos.getY(), absPos.getZ() + 0.5);

        if (nonServerPlayer instanceof ServerPlayer) {
            fail(helper, "Expected helper.makeMockPlayer not to be a ServerPlayer");
            return;
        }

        LetterButtonSelectPayload.handle(
                new LetterButtonSelectPayload(absPos, LetterButtonEnum.C),
                nonServerPlayer
        );

        LetterButtonEnum actual = helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER);
        if (actual != LetterButtonEnum.NONE) {
            fail(helper, "Non-ServerPlayer sender unexpectedly modified LetterButton to " + actual);
            return;
        }

        helper.succeed();
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void letterButtonSelectAllowsSurvivalAndCreativeAndNotifiesNeighbors(GameTestHelper helper) {
        BlockPos buttonPos = placeLetterButton(helper, new BlockPos(1, 2, 1));
        BlockPos observerPos = new BlockPos(2, 2, 1);
        helper.setBlock(
                observerPos,
                Blocks.OBSERVER.defaultBlockState().setValue(ObserverBlock.FACING, Direction.WEST)
        );

        BlockPos absPos = helper.absolutePos(buttonPos);
        ServerPlayer player = createRealServerPlayer(helper.getLevel(), GameType.SURVIVAL);
        player.setPos(absPos.getX() + 0.5, absPos.getY(), absPos.getZ() + 0.5);

        LetterButtonSelectPayload.handle(
                new LetterButtonSelectPayload(absPos, LetterButtonEnum.M),
                player
        );
        if (helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER) != LetterButtonEnum.M) {
            fail(helper, "Expected survival player to update LetterButton CHARACTER to M");
            return;
        }

        helper.runAfterDelay(2, () -> {
            if (!helper.getBlockState(observerPos).getValue(ObserverBlock.POWERED)) {
                fail(helper, "Expected adjacent observer to detect LetterButton state update");
                return;
            }

            player.setGameMode(GameType.CREATIVE);
            LetterButtonSelectPayload.handle(
                    new LetterButtonSelectPayload(absPos, LetterButtonEnum.Q_MARK),
                    player
            );
            if (helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER) != LetterButtonEnum.Q_MARK) {
                fail(helper, "Expected creative player to update LetterButton CHARACTER to Q_MARK");
                return;
            }

            helper.succeed();
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void serverPacketDispatchSmokeTest(GameTestHelper helper) {
        BlockPos letterPos = placeLetterButton(helper, new BlockPos(1, 2, 1));
        BlockPos emergencySupportPos = new BlockPos(3, 1, 1);
        BlockPos emergencyPos = new BlockPos(3, 2, 1);
        helper.setBlock(emergencySupportPos, Blocks.STONE);
        helper.setBlock(
                emergencyPos,
                InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get().defaultBlockState()
                        .setValue(EmergencyButton.FACE, AttachFace.FLOOR)
        );

        ServerPlayer serverPlayer = createRealServerPlayer(helper.getLevel(), GameType.SURVIVAL);
        //? if neoforge {
        for (ServerPlayer existing : helper.getLevel().players()) {
            NetworkRegistry.configureMockConnection(existing.connection.getConnection());
        }
        //?}
        ArmorStand armorStand = helper.spawn(EntityType.ARMOR_STAND, new BlockPos(2, 1, 1));

        LetterButton letterButton = (LetterButton) InfinityButtonsBlocks.LETTER_BUTTON.get();
        BlockPos absLetterPos = helper.absolutePos(letterPos);
        BlockPos absEmergencyPos = helper.absolutePos(emergencyPos);

        letterButton.openScreen(absLetterPos, serverPlayer);
        letterButton.openScreen(absLetterPos, armorStand);
        letterButton.openScreen(absLetterPos, null);

        EmergencyButton.emergencySound(helper.getLevel(), absEmergencyPos);
        IBNetwork.sendConfigSync(serverPlayer);

        // Verify ConfigSyncPayload codec round-trip and synced server config override lifecycle
        InfinityButtonsConfig.ServerConfig customConfig = new InfinityButtonsConfig.ServerConfig(
                AlarmEnum.GLOBAL,
                14,
                false,
                true,
                true,
                true
        );
        ConfigSyncPayload outbound = ConfigSyncPayload.fromServerConfig(customConfig);
        //? if neoforge {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(),
                helper.getLevel().registryAccess(),
                net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE
        );
        //?} else {
        /*RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(),
                helper.getLevel().registryAccess()
        );
        *///?}
        try {
            ConfigSyncPayload.STREAM_CODEC.encode(buf, outbound);
            ConfigSyncPayload decoded = ConfigSyncPayload.STREAM_CODEC.decode(buf);
            if (!outbound.equals(decoded)) {
                fail(helper, "ConfigSyncPayload codec round-trip mismatch: expected " + outbound + ", got " + decoded);
                return;
            }
            InfinityButtonsConfig.applySyncedServerConfig(decoded.toServerConfig());
            if (!InfinityButtonsConfig.isServerSynced()
                    || !customConfig.equals(InfinityButtonsConfig.effectiveServer())) {
                fail(helper, "Expected effectiveServer() to reflect synced ConfigSyncPayload");
                return;
            }
        } finally {
            buf.release();
            InfinityButtonsConfig.clearSyncedServerConfig();
        }
        if (InfinityButtonsConfig.isServerSynced()) {
            fail(helper, "Expected clearSyncedServerConfig() to clear synced server config");
            return;
        }

        helper.succeed();
    }

    private static BlockPos placeLetterButton(GameTestHelper helper, BlockPos buttonPos) {
        helper.setBlock(buttonPos.below(), Blocks.STONE);
        helper.setBlock(
                buttonPos,
                InfinityButtonsBlocks.LETTER_BUTTON.get().defaultBlockState()
                        .setValue(LetterButton.FACE, AttachFace.FLOOR)
        );
        return buttonPos;
    }

    private static ServerPlayer createRealServerPlayer(ServerLevel level, GameType gameType) {
        MinecraftServer server = level.getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "ib-net-test-player");
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new TestServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        //? if neoforge {
        NetworkRegistry.configureMockConnection(connection);
        //?}
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(gameType);
        return player;
    }

    private static void fail(GameTestHelper helper, String message) {
        //? if >=1.21.5 {
        /*helper.fail(Component.literal(message));
        *///?} else {
        helper.fail(message);
        //?}
    }

    private static final class TestServerPlayer extends ServerPlayer {
        private TestServerPlayer(
                MinecraftServer server,
                ServerLevel level,
                GameProfile profile,
                ClientInformation clientInformation
        ) {
            super(server, level, profile, clientInformation);
        }
    }
}
