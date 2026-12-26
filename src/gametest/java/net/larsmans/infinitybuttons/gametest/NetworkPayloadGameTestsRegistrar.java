package net.larsmans.infinitybuttons.gametest;

//? if neoforge && >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.Consumer;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
public final class NetworkPayloadGameTestsRegistrar {
    private static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");

    private static final ResourceKey<Consumer<GameTestHelper>> REJECTS_UNLOADED_CHUNK =
            key("letter_button_select_rejects_unloaded_chunk");
    private static final ResourceKey<Consumer<GameTestHelper>> REJECTS_OUT_OF_REACH =
            key("letter_button_select_rejects_out_of_reach");
    private static final ResourceKey<Consumer<GameTestHelper>> REJECTS_SPECTATOR_AND_ADVENTURE =
            key("letter_button_select_rejects_spectator_and_adventure");
    private static final ResourceKey<Consumer<GameTestHelper>> IGNORES_NON_LETTER_BUTTON_BLOCK =
            key("letter_button_select_ignores_non_letter_button_block");
    private static final ResourceKey<Consumer<GameTestHelper>> IGNORES_NON_SERVER_PLAYER =
            key("letter_button_select_ignores_non_server_player");
    private static final ResourceKey<Consumer<GameTestHelper>> ALLOWS_SURVIVAL_AND_CREATIVE =
            key("letter_button_select_allows_survival_and_creative_and_notifies_neighbors");
    private static final ResourceKey<Consumer<GameTestHelper>> SERVER_PACKET_DISPATCH_SMOKE =
            key("server_packet_dispatch_smoke_test");

    private NetworkPayloadGameTestsRegistrar() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            helper.register(REJECTS_UNLOADED_CHUNK, NetworkPayloadGameTests::letterButtonSelectRejectsUnloadedChunk);
            helper.register(REJECTS_OUT_OF_REACH, NetworkPayloadGameTests::letterButtonSelectRejectsOutOfReach);
            helper.register(
                    REJECTS_SPECTATOR_AND_ADVENTURE,
                    NetworkPayloadGameTests::letterButtonSelectRejectsSpectatorAndAdventure
            );
            helper.register(
                    IGNORES_NON_LETTER_BUTTON_BLOCK,
                    NetworkPayloadGameTests::letterButtonSelectIgnoresNonLetterButtonBlock
            );
            helper.register(
                    IGNORES_NON_SERVER_PLAYER,
                    NetworkPayloadGameTests::letterButtonSelectIgnoresNonServerPlayer
            );
            helper.register(
                    ALLOWS_SURVIVAL_AND_CREATIVE,
                    NetworkPayloadGameTests::letterButtonSelectAllowsSurvivalAndCreativeAndNotifiesNeighbors
            );
            helper.register(
                    SERVER_PACKET_DISPATCH_SMOKE,
                    NetworkPayloadGameTests::serverPacketDispatchSmokeTest
            );
        });
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "network_payload")
        );
        register(event, environment, REJECTS_UNLOADED_CHUNK);
        register(event, environment, REJECTS_OUT_OF_REACH);
        register(event, environment, REJECTS_SPECTATOR_AND_ADVENTURE);
        register(event, environment, IGNORES_NON_LETTER_BUTTON_BLOCK);
        register(event, environment, IGNORES_NON_SERVER_PLAYER);
        register(event, environment, ALLOWS_SURVIVAL_AND_CREATIVE);
        register(event, environment, SERVER_PACKET_DISPATCH_SMOKE);
    }

    private static ResourceKey<Consumer<GameTestHelper>> key(String path) {
        return ResourceKey.create(
                Registries.TEST_FUNCTION,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, path)
        );
    }

    private static void register(
            RegisterGameTestsEvent event,
            Holder<TestEnvironmentDefinition> environment,
            ResourceKey<Consumer<GameTestHelper>> functionKey
    ) {
        TestData<Holder<TestEnvironmentDefinition>> testData =
                new TestData<>(environment, EMPTY_STRUCTURE, 100, 0, true);
        event.registerTest(functionKey.location(), new FunctionGameTestInstance(functionKey, testData));
    }
}
*///?} else {
public final class NetworkPayloadGameTestsRegistrar {
    private NetworkPayloadGameTestsRegistrar() {
    }
}
//?}
