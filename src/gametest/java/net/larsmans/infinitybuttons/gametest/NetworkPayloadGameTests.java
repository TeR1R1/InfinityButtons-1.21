package net.larsmans.infinitybuttons.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.ReferenceCountUtil;
//? if neoforge {
import net.larsmans.infinitybuttons.IBEvents;
//?}
//? if neoforge && <1.21.5 {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.AlarmPayload;
import net.larsmans.infinitybuttons.network.ConfigSyncPayload;
import net.larsmans.infinitybuttons.network.IBNetwork;
import net.larsmans.infinitybuttons.network.LetterButtonSelectPayload;
import net.larsmans.infinitybuttons.network.OpenLetterScreenPayload;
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
//? if fabric {
/*import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.impl.networking.RegistrationPayload;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
*///?}
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.border.WorldBorder;
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//?}
//? if neoforge {
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
//?}

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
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
    public static void letterButtonSelectRejectsDisallowedInteraction(GameTestHelper helper) {
        BlockPos buttonPos = placeLetterButton(helper, new BlockPos(1, 2, 1));
        BlockPos absPos = helper.absolutePos(buttonPos);
        ServerLevel level = helper.getLevel();

        ServerPlayer player = createRealServerPlayer(level, GameType.SURVIVAL);
        player.setPos(absPos.getX() + 0.5, absPos.getY(), absPos.getZ() + 0.5);

        WorldBorder border = level.getWorldBorder();
        double originalCenterX = border.getCenterX();
        double originalCenterZ = border.getCenterZ();
        double originalSize = border.getSize();
        try {
            border.setCenter(absPos.getX() + 10_000.0, absPos.getZ() + 10_000.0);
            border.setSize(16.0);

            if (!level.isLoaded(absPos)) {
                fail(helper, "Expected LetterButton chunk to remain loaded for mayInteract test");
                return;
            }
            if (!LetterButton.canEdit(player)) {
                fail(helper, "Expected survival player to satisfy LetterButton.canEdit");
                return;
            }
            if (!player.canInteractWithBlock(absPos, 1.0)) {
                fail(helper, "Expected positioned player to remain within block interaction reach");
                return;
            }
            if (level.mayInteract(player, absPos)) {
                fail(helper, "Expected level.mayInteract to return false outside shrunk WorldBorder");
                return;
            }

            LetterButtonSelectPayload.handle(
                    new LetterButtonSelectPayload(absPos, LetterButtonEnum.W),
                    player
            );

            LetterButtonEnum actual = helper.getBlockState(buttonPos).getValue(LetterButton.CHARACTER);
            if (actual != LetterButtonEnum.NONE) {
                fail(helper, "Player failing level.mayInteract unexpectedly modified LetterButton to " + actual);
                return;
            }
        } finally {
            border.setCenter(originalCenterX, originalCenterZ);
            border.setSize(originalSize);
        }

        if (!level.mayInteract(player, absPos)) {
            fail(helper, "Expected WorldBorder restoration to re-enable level.mayInteract");
            return;
        }

        helper.succeed();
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

        TestPlayerSession session = createRealServerPlayerSession(helper.getLevel(), GameType.SURVIVAL);
        ServerPlayer serverPlayer = session.player();
        EmbeddedChannel channel = session.channel();
        //? if neoforge {
        for (ServerPlayer existing : helper.getLevel().players()) {
            NetworkRegistry.configureMockConnection(existing.connection.getConnection());
        }
        //?}
        ArmorStand armorStand = helper.spawn(EntityType.ARMOR_STAND, new BlockPos(2, 1, 1));

        LetterButton letterButton = (LetterButton) InfinityButtonsBlocks.LETTER_BUTTON.get();
        BlockPos absLetterPos = helper.absolutePos(letterPos);
        BlockPos absEmergencyPos = helper.absolutePos(emergencyPos);

        drainOutboundMessages(channel);
        letterButton.openScreen(absLetterPos, serverPlayer);
        List<CustomPacketPayload> openScreenPayloads = drainOutboundCustomPayloads(channel);
        OpenLetterScreenPayload expectedOpenPayload = new OpenLetterScreenPayload(absLetterPos);
        if (openScreenPayloads.size() != 1 || !expectedOpenPayload.equals(openScreenPayloads.get(0))) {
            fail(helper, "Expected single outbound " + expectedOpenPayload + ", got " + openScreenPayloads);
            return;
        }

        letterButton.openScreen(absLetterPos, armorStand);
        letterButton.openScreen(absLetterPos, null);
        List<CustomPacketPayload> nonPlayerPayloads = drainOutboundCustomPayloads(channel);
        if (!nonPlayerPayloads.isEmpty()) {
            fail(helper, "Expected no outbound payloads for ArmorStand/null openScreen, got " + nonPlayerPayloads);
            return;
        }

        serverPlayer.setPos(absEmergencyPos.getX() + 0.5, absEmergencyPos.getY(), absEmergencyPos.getZ() + 0.5);
        drainOutboundMessages(channel);
        InfinityButtonsConfig.ServerConfig currentServerConfig = InfinityButtonsConfig.server();
        EmergencyButton.emergencySound(helper.getLevel(), absEmergencyPos);
        List<CustomPacketPayload> alarmPayloads = drainOutboundCustomPayloads(channel);
        AlarmPayload expectedAlarmPayload = new AlarmPayload(
                absEmergencyPos,
                currentServerConfig.alarmSoundType()
        );
        if (alarmPayloads.size() != 1 || !expectedAlarmPayload.equals(alarmPayloads.get(0))) {
            fail(helper, "Expected single outbound " + expectedAlarmPayload + ", got " + alarmPayloads);
            return;
        }
        if (currentServerConfig.alarmSoundType() == AlarmEnum.RANGE) {
            double outOfRangeOffset = InfinityButtonsConfig.alarmSoundRangeBlocks(currentServerConfig.alarmSoundRange()) + 16.0;
            serverPlayer.setPos(
                    absEmergencyPos.getX() + 0.5 + outOfRangeOffset,
                    absEmergencyPos.getY(),
                    absEmergencyPos.getZ() + 0.5
            );
            drainOutboundMessages(channel);
            EmergencyButton.emergencySound(helper.getLevel(), absEmergencyPos);
            List<CustomPacketPayload> outOfRangeAlarmPayloads = drainOutboundCustomPayloads(channel);
            if (!outOfRangeAlarmPayloads.isEmpty()) {
                fail(helper, "Expected no outbound AlarmPayload for out-of-range player in RANGE mode, got " + outOfRangeAlarmPayloads);
                return;
            }
        }

        IBNetwork.sendConfigSync(serverPlayer);
        List<CustomPacketPayload> configSyncPayloads = drainOutboundCustomPayloads(channel);
        ConfigSyncPayload expectedConfigPayload = ConfigSyncPayload.fromServerConfig(InfinityButtonsConfig.server());
        if (configSyncPayloads.size() != 1 || !expectedConfigPayload.equals(configSyncPayloads.get(0))) {
            fail(helper, "Expected single outbound " + expectedConfigPayload + ", got " + configSyncPayloads);
            return;
        }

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

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void buttonFeedbackBlockEventPacketDispatch(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos buttonPos = new BlockPos(1, 2, 1);
        Block buttonBlock = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get();
        GameTestBlockSupport.placeFloorButton(helper, supportPos, buttonPos, buttonBlock);

        ServerLevel level = helper.getLevel();
        BlockPos absButtonPos = helper.absolutePos(buttonPos);
        TestPlayerSession session = createRealServerPlayerSession(level, GameType.SURVIVAL);
        ServerPlayer serverPlayer = session.player();
        EmbeddedChannel channel = session.channel();
        serverPlayer.setPos(absButtonPos.getX() + 0.5, absButtonPos.getY(), absButtonPos.getZ() + 0.5);
        drainOutboundMessages(channel);

        // 1. Manual click must emit a server-side ClientboundBlockEventPacket with BLOCK_EVENT_PRESS (100)
        GameTestBlockSupport.useWithoutItemOnFace(helper, buttonPos, serverPlayer, Direction.UP);
        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "Wooden button manual press")) {
            closePlayerSession(level, session);
            return;
        }

        helper.runAfterDelay(2, () -> {
            List<ClientboundBlockEventPacket> manualEvents = drainOutboundBlockEventsAt(channel, absButtonPos);
            boolean sawManualPress = manualEvents.stream().anyMatch(packet ->
                    packet.getBlock() == buttonBlock
                            && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_PRESS);
            if (!sawManualPress) {
                closePlayerSession(level, session);
                fail(helper, "Expected ClientboundBlockEventPacket with BLOCK_EVENT_PRESS (100) for manual button press, got " + manualEvents.size() + " packet(s)");
                return;
            }

            // 2. Timed auto-release via tick() must emit BLOCK_EVENT_RELEASE (101)
            helper.runAfterDelay(31, () -> {
                if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, false, "Wooden button auto-release")) {
                    closePlayerSession(level, session);
                    return;
                }
                List<ClientboundBlockEventPacket> releaseEvents = drainOutboundBlockEventsAt(channel, absButtonPos);
                boolean sawRelease = releaseEvents.stream().anyMatch(packet ->
                        packet.getBlock() == buttonBlock
                                && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_RELEASE);
                if (!sawRelease) {
                    closePlayerSession(level, session);
                    fail(helper, "Expected ClientboundBlockEventPacket with BLOCK_EVENT_RELEASE (101) on timed release, got " + releaseEvents.size() + " packet(s)");
                    return;
                }

                // 3. Arrow trigger via tryPowerWithProjectiles() must emit BLOCK_EVENT_PRESS (100)
                drainOutboundMessages(channel);
                Arrow arrow = GameTestBlockSupport.spawnStationaryArrow(helper, buttonPos);
                helper.runAfterDelay(4, () -> {
                    try {
                        if (!GameTestBlockSupport.checkProperty(helper, buttonPos, AbstractButton.PRESSED, true, "Wooden button arrow press")) {
                            closePlayerSession(level, session);
                            return;
                        }
                        List<ClientboundBlockEventPacket> arrowEvents = drainOutboundBlockEventsAt(channel, absButtonPos);
                        boolean sawPress = arrowEvents.stream().anyMatch(packet ->
                                packet.getBlock() == buttonBlock
                                        && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_PRESS);
                        if (!sawPress) {
                            closePlayerSession(level, session);
                            fail(helper, "Expected ClientboundBlockEventPacket with BLOCK_EVENT_PRESS (100) on arrow trigger, got " + arrowEvents.size() + " packet(s)");
                            return;
                        }
                    } finally {
                        arrow.discard();
                    }

                    // 4. SafeEmergencyButton cover open/close must emit BLOCK_EVENT_COVER_OPEN (102) and BLOCK_EVENT_COVER_CLOSE (103)
                    BlockPos safeSupportPos = new BlockPos(3, 1, 1);
                    BlockPos safePos = new BlockPos(3, 2, 1);
                    Block safeBlock = InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get();
                    GameTestBlockSupport.placeFloorButton(helper, safeSupportPos, safePos, safeBlock);
                    BlockPos absSafePos = helper.absolutePos(safePos);
                    drainOutboundMessages(channel);

                    serverPlayer.setShiftKeyDown(true);
                    GameTestBlockSupport.useWithoutItemOnFace(helper, safePos, serverPlayer, Direction.UP);
                    if (!GameTestBlockSupport.checkProperty(helper, safePos, SafeEmergencyButton.STATE,
                            SEBStateEnum.OPEN,
                            "SafeEmergencyButton cover open")) {
                        serverPlayer.setShiftKeyDown(false);
                        closePlayerSession(level, session);
                        return;
                    }

                    helper.runAfterDelay(2, () -> {
                        List<ClientboundBlockEventPacket> openEvents = drainOutboundBlockEventsAt(channel, absSafePos);
                        boolean sawCoverOpen = openEvents.stream().anyMatch(packet ->
                                packet.getBlock() == safeBlock
                                        && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_COVER_OPEN);
                        if (!sawCoverOpen) {
                            serverPlayer.setShiftKeyDown(false);
                            closePlayerSession(level, session);
                            fail(helper, "Expected ClientboundBlockEventPacket with BLOCK_EVENT_COVER_OPEN (102), got " + openEvents.size() + " packet(s)");
                            return;
                        }

                        GameTestBlockSupport.useWithoutItemOnFace(helper, safePos, serverPlayer, Direction.UP);
                        serverPlayer.setShiftKeyDown(false);
                        if (!GameTestBlockSupport.checkProperty(helper, safePos, SafeEmergencyButton.STATE,
                                SEBStateEnum.CLOSED,
                                "SafeEmergencyButton cover close")) {
                            closePlayerSession(level, session);
                            return;
                        }

                        helper.runAfterDelay(2, () -> {
                            List<ClientboundBlockEventPacket> closeEvents = drainOutboundBlockEventsAt(channel, absSafePos);
                            boolean sawCoverClose = closeEvents.stream().anyMatch(packet ->
                                    packet.getBlock() == safeBlock
                                            && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_COVER_CLOSE);
                            if (!sawCoverClose) {
                                closePlayerSession(level, session);
                                fail(helper, "Expected ClientboundBlockEventPacket with BLOCK_EVENT_COVER_CLOSE (103), got " + closeEvents.size() + " packet(s)");
                                return;
                            }

                            // 5. Secret button, torch lever, and console lever must also broadcast ClientboundBlockEventPacket
                            BlockPos secretPos = new BlockPos(1, 2, 3);
                            Block secretBlock = InfinityButtonsBlocks.STONE_BRICK_SECRET_BUTTON.get();
                            helper.setBlock(secretPos, secretBlock.defaultBlockState()
                                    .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
                            BlockPos absSecretPos = helper.absolutePos(secretPos);

                            BlockPos torchSupportPos = new BlockPos(2, 1, 3);
                            BlockPos torchPos = new BlockPos(2, 2, 3);
                            Block torchLeverBlock = InfinityButtonsBlocks.TORCH_LEVER.get();
                            helper.setBlock(torchSupportPos, Blocks.STONE);
                            helper.setBlock(torchPos, torchLeverBlock.defaultBlockState()
                                    .setValue(AbstractHorizontalButton.FACING, Direction.NORTH));
                            BlockPos absTorchPos = helper.absolutePos(torchPos);

                            BlockPos consoleSupportPos = new BlockPos(3, 1, 3);
                            BlockPos consolePos = new BlockPos(3, 2, 3);
                            Block consoleLeverBlock = InfinityButtonsBlocks.CONSOLE_LEVER.get();
                            GameTestBlockSupport.placeFloorButton(helper, consoleSupportPos, consolePos, consoleLeverBlock);
                            BlockPos absConsolePos = helper.absolutePos(consolePos);

                            drainOutboundMessages(channel);

                            GameTestBlockSupport.useWithoutItemOnFace(helper, secretPos, serverPlayer, Direction.NORTH);
                            GameTestBlockSupport.useWithoutItemOnFace(helper, torchPos, serverPlayer, Direction.UP);
                            GameTestBlockSupport.useWithoutItemOnFace(helper, consolePos, serverPlayer, Direction.UP);

                            if (!GameTestBlockSupport.checkProperty(helper, secretPos, AbstractHorizontalButton.PRESSED, true, "Secret button press")
                                    || !GameTestBlockSupport.checkProperty(helper, torchPos, AbstractHorizontalButton.PRESSED, true, "Torch lever press")
                                    || !GameTestBlockSupport.checkProperty(helper, consolePos, AbstractButton.PRESSED, true, "Console lever press")) {
                                closePlayerSession(level, session);
                                return;
                            }

                            helper.runAfterDelay(2, () -> {
                                List<ClientboundBlockEventPacket> pressEvents = drainOutboundBlockEvents(channel);
                                boolean sawSecretPress = pressEvents.stream().anyMatch(packet ->
                                        absSecretPos.equals(packet.getPos())
                                                && packet.getBlock() == secretBlock
                                                && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_PRESS);
                                boolean sawTorchPress = pressEvents.stream().anyMatch(packet ->
                                        absTorchPos.equals(packet.getPos())
                                                && packet.getBlock() == torchLeverBlock
                                                && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_PRESS);
                                boolean sawConsolePress = pressEvents.stream().anyMatch(packet ->
                                        absConsolePos.equals(packet.getPos())
                                                && packet.getBlock() == consoleLeverBlock
                                                && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_PRESS);
                                if (!sawSecretPress || !sawTorchPress || !sawConsolePress) {
                                    closePlayerSession(level, session);
                                    fail(helper, "Expected BLOCK_EVENT_PRESS (100) for secret=" + sawSecretPress
                                            + ", torchLever=" + sawTorchPress
                                            + ", consoleLever=" + sawConsolePress);
                                    return;
                                }

                                // Toggle torch lever and console lever off -> BLOCK_EVENT_RELEASE (101)
                                drainOutboundMessages(channel);
                                GameTestBlockSupport.useWithoutItemOnFace(helper, torchPos, serverPlayer, Direction.UP);
                                GameTestBlockSupport.useWithoutItemOnFace(helper, consolePos, serverPlayer, Direction.UP);
                                if (!GameTestBlockSupport.checkProperty(helper, torchPos, AbstractHorizontalButton.PRESSED, false, "Torch lever release")
                                        || !GameTestBlockSupport.checkProperty(helper, consolePos, AbstractButton.PRESSED, false, "Console lever release")) {
                                    closePlayerSession(level, session);
                                    return;
                                }

                                helper.runAfterDelay(2, () -> {
                                    try {
                                        List<ClientboundBlockEventPacket> leverReleaseEvents = drainOutboundBlockEvents(channel);
                                        boolean sawTorchRelease = leverReleaseEvents.stream().anyMatch(packet ->
                                                absTorchPos.equals(packet.getPos())
                                                        && packet.getBlock() == torchLeverBlock
                                                        && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_RELEASE);
                                        boolean sawConsoleRelease = leverReleaseEvents.stream().anyMatch(packet ->
                                                absConsolePos.equals(packet.getPos())
                                                        && packet.getBlock() == consoleLeverBlock
                                                        && packet.getB0() == ButtonFeedbackHelper.BLOCK_EVENT_RELEASE);
                                        if (!sawTorchRelease || !sawConsoleRelease) {
                                            fail(helper, "Expected BLOCK_EVENT_RELEASE (101) for torchLever=" + sawTorchRelease
                                                    + ", consoleLever=" + sawConsoleRelease);
                                            return;
                                        }
                                        helper.succeed();
                                    } finally {
                                        closePlayerSession(level, session);
                                    }
                                });
                            });
                        });
                    });
                });
            });
        });
    }

    //? if neoforge && <1.21.5 {
    @GameTest(template = "empty")
    //?}
    public static void emergencyButtonGlobalModeBroadcastsAlarmPayloadBeyondRange(GameTestHelper helper) {
        BlockPos supportPos = new BlockPos(1, 1, 1);
        BlockPos emergencyPos = new BlockPos(1, 2, 1);
        GameTestBlockSupport.placeFloorButton(helper, supportPos, emergencyPos, InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get());

        ServerLevel level = helper.getLevel();
        BlockPos absEmergencyPos = helper.absolutePos(emergencyPos);
        InfinityButtonsConfig.ServerConfig originalConfig = InfinityButtonsConfig.server();
        Path tempConfigDir = null;
        TestPlayerSession session = null;
        try {
            tempConfigDir = Files.createTempDirectory("ib-alarm-global-payload-gametest");
            InfinityButtonsConfig.ServerConfig globalConfig = new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.GLOBAL,
                    InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE,
                    originalConfig.alarmVillagerPanic(),
                    originalConfig.forceHideSecretButtons(),
                    originalConfig.forceHideTorchButtons(),
                    originalConfig.forceHideLanternButtons()
            );
            InfinityButtonsConfig.saveServer(tempConfigDir, globalConfig);
            InfinityButtonsConfig.loadServer(tempConfigDir);

            session = createRealServerPlayerSession(level, GameType.SURVIVAL);
            ServerPlayer serverPlayer = session.player();
            EmbeddedChannel channel = session.channel();
            //? if neoforge {
            for (ServerPlayer existing : level.players()) {
                NetworkRegistry.configureMockConnection(existing.connection.getConnection());
            }
            //?}

            double beyondRangeOffset = InfinityButtonsConfig.alarmSoundRangeBlocks(InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE) + 64.0;
            serverPlayer.setPos(
                    absEmergencyPos.getX() + 0.5 + beyondRangeOffset,
                    absEmergencyPos.getY(),
                    absEmergencyPos.getZ() + 0.5
            );
            drainOutboundMessages(channel);

            EmergencyButton.emergencySound(level, absEmergencyPos);
            List<CustomPacketPayload> payloads = drainOutboundCustomPayloads(channel);
            AlarmPayload expected = new AlarmPayload(absEmergencyPos, AlarmEnum.GLOBAL);
            if (payloads.size() != 1 || !expected.equals(payloads.get(0))) {
                fail(helper, "Expected single outbound " + expected + " for out-of-range player in GLOBAL mode, got " + payloads);
                return;
            }

            helper.succeed();
        } catch (IOException e) {
            fail(helper, "Failed to set temporary server config for GLOBAL alarm payload test: " + e.getMessage());
        } finally {
            if (session != null) {
                closePlayerSession(level, session);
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
    @GameTest(template = "empty")
    //?}
    public static void playerLoginSendsConfigSyncPayload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        InfinityButtonsConfig.ServerConfig originalConfig = InfinityButtonsConfig.server();
        Path tempConfigDir = null;
        TestPlayerSession session = null;
        try {
            tempConfigDir = Files.createTempDirectory("ib-login-config-sync-gametest");
            InfinityButtonsConfig.ServerConfig customConfig = new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.GLOBAL,
                    42,
                    false,
                    true,
                    true,
                    true
            );
            InfinityButtonsConfig.saveServer(tempConfigDir, customConfig);
            InfinityButtonsConfig.loadServer(tempConfigDir);

            session = createRealServerPlayerSession(level, GameType.SURVIVAL);
            ServerPlayer serverPlayer = session.player();
            EmbeddedChannel channel = session.channel();
            drainOutboundMessages(channel);

            //? if neoforge {
            IBEvents.onPlayerLoggedIn(new PlayerEvent.PlayerLoggedInEvent(serverPlayer));
            //?} else {
            /*ServerPlayConnectionEvents.JOIN.invoker().onPlayReady(
                    serverPlayer.connection,
                    ServerPlayNetworking.getSender(serverPlayer),
                    level.getServer()
            );
            *///?}

            List<CustomPacketPayload> payloads = drainOutboundCustomPayloads(channel);
            ConfigSyncPayload expected = ConfigSyncPayload.fromServerConfig(customConfig);
            if (!payloads.contains(expected)) {
                fail(helper, "Expected player login to dispatch " + expected + ", got " + payloads);
                return;
            }

            helper.succeed();
        } catch (IOException e) {
            fail(helper, "Failed to set temporary server config for login config sync test: " + e.getMessage());
        } finally {
            if (session != null) {
                closePlayerSession(level, session);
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
        return createRealServerPlayerSession(level, gameType).player();
    }

    private static TestPlayerSession createRealServerPlayerSession(ServerLevel level, GameType gameType) {
        MinecraftServer server = level.getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "ib-net-test-player");
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new TestServerPlayer(server, level, cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        //? if neoforge {
        NetworkRegistry.configureMockConnection(connection);
        //?}
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(gameType);
        //? if fabric {
        /*player.connection.handleCustomPayload(new ServerboundCustomPayloadPacket(new RegistrationPayload(
                RegistrationPayload.REGISTER,
                List.of(
                        OpenLetterScreenPayload.TYPE.id(),
                        AlarmPayload.TYPE.id(),
                        ConfigSyncPayload.TYPE.id()
                )
        )));
        *///?}
        drainOutboundMessages(channel);
        return new TestPlayerSession(player, channel);
    }

    private static void drainOutboundMessages(EmbeddedChannel channel) {
        channel.runPendingTasks();
        Object message;
        while ((message = channel.outboundMessages().poll()) != null) {
            ReferenceCountUtil.release(message);
        }
    }

    private static List<CustomPacketPayload> drainOutboundCustomPayloads(EmbeddedChannel channel) {
        channel.runPendingTasks();
        List<CustomPacketPayload> payloads = new ArrayList<>();
        Object message;
        while ((message = channel.outboundMessages().poll()) != null) {
            try {
                collectCustomPayloads(message, payloads);
            } finally {
                ReferenceCountUtil.release(message);
            }
        }
        return payloads;
    }

    private static void collectCustomPayloads(Object message, List<CustomPacketPayload> target) {
        if (message instanceof ClientboundCustomPayloadPacket customPacket) {
            target.add(customPacket.payload());
            return;
        }
        if (message instanceof ClientboundBundlePacket bundlePacket) {
            for (Packet<?> subPacket : bundlePacket.subPackets()) {
                collectCustomPayloads(subPacket, target);
            }
        }
    }

    private static List<ClientboundBlockEventPacket> drainOutboundBlockEvents(EmbeddedChannel channel) {
        channel.runPendingTasks();
        List<ClientboundBlockEventPacket> packets = new ArrayList<>();
        Object message;
        while ((message = channel.outboundMessages().poll()) != null) {
            try {
                collectBlockEvents(message, packets);
            } finally {
                ReferenceCountUtil.release(message);
            }
        }
        return packets;
    }

    private static List<ClientboundBlockEventPacket> drainOutboundBlockEventsAt(EmbeddedChannel channel, BlockPos pos) {
        List<ClientboundBlockEventPacket> all = drainOutboundBlockEvents(channel);
        List<ClientboundBlockEventPacket> matching = new ArrayList<>();
        for (ClientboundBlockEventPacket packet : all) {
            if (pos.equals(packet.getPos())) {
                matching.add(packet);
            }
        }
        return matching;
    }

    private static void collectBlockEvents(Object message, List<ClientboundBlockEventPacket> target) {
        if (message instanceof ClientboundBlockEventPacket blockEventPacket) {
            target.add(blockEventPacket);
            return;
        }
        if (message instanceof ClientboundBundlePacket bundlePacket) {
            for (Packet<?> subPacket : bundlePacket.subPackets()) {
                collectBlockEvents(subPacket, target);
            }
        }
    }

    private static void closePlayerSession(ServerLevel level, TestPlayerSession session) {
        try {
            level.getServer().getPlayerList().remove(session.player());
        } finally {
            drainOutboundMessages(session.channel());
            session.channel().finishAndReleaseAll();
        }
    }

    private record TestPlayerSession(ServerPlayer player, EmbeddedChannel channel) {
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
