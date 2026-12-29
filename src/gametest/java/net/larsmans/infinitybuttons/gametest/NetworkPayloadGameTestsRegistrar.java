package net.larsmans.infinitybuttons.gametest;

//? if neoforge && >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
public final class NetworkPayloadGameTestsRegistrar {
    private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
            GameTestRegistrarSupport.test(
                    "letter_button_select_rejects_unloaded_chunk",
                    NetworkPayloadGameTests::letterButtonSelectRejectsUnloadedChunk
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_select_rejects_out_of_reach",
                    NetworkPayloadGameTests::letterButtonSelectRejectsOutOfReach
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_select_rejects_spectator_and_adventure",
                    NetworkPayloadGameTests::letterButtonSelectRejectsSpectatorAndAdventure
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_select_ignores_non_letter_button_block",
                    NetworkPayloadGameTests::letterButtonSelectIgnoresNonLetterButtonBlock
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_select_ignores_non_server_player",
                    NetworkPayloadGameTests::letterButtonSelectIgnoresNonServerPlayer
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_select_allows_survival_and_creative_and_notifies_neighbors",
                    NetworkPayloadGameTests::letterButtonSelectAllowsSurvivalAndCreativeAndNotifiesNeighbors
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_select_rejects_disallowed_interaction",
                    NetworkPayloadGameTests::letterButtonSelectRejectsDisallowedInteraction
            ),
            GameTestRegistrarSupport.test(
                    "server_packet_dispatch_smoke_test",
                    NetworkPayloadGameTests::serverPacketDispatchSmokeTest
            ),
            GameTestRegistrarSupport.test(
                    "button_feedback_block_event_packet_dispatch",
                    NetworkPayloadGameTests::buttonFeedbackBlockEventPacketDispatch
            ),
            GameTestRegistrarSupport.test(
                    "emergency_button_global_mode_broadcasts_alarm_payload_beyond_range",
                    NetworkPayloadGameTests::emergencyButtonGlobalModeBroadcastsAlarmPayloadBeyondRange
            ),
            GameTestRegistrarSupport.test(
                    "player_login_sends_config_sync_payload",
                    NetworkPayloadGameTests::playerLoginSendsConfigSyncPayload
            )
    );

    private NetworkPayloadGameTestsRegistrar() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        GameTestRegistrarSupport.registerGameTests(
                event,
                "network_payload",
                GameTestRegistrarSupport.DEFAULT_MAX_TICKS,
                TESTS
        );
    }
}
*///?} else {
public final class NetworkPayloadGameTestsRegistrar {
    private NetworkPayloadGameTestsRegistrar() {
    }
}
//?}
