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
public final class BlockRedstoneGameTestsRegistrar {
    private static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");
    private static final int MAX_TICKS = 200;

    private static final ResourceKey<Consumer<GameTestHelper>> WOODEN_BUTTON =
            key("wooden_button_press_duration_signals_and_arrow_trigger");
    private static final ResourceKey<Consumer<GameTestHelper>> STONE_AND_DIAMOND =
            key("stone_and_diamond_buttons_press_duration_and_ignore_arrows");
    private static final ResourceKey<Consumer<GameTestHelper>> ARROW_BUTTON =
            key("arrow_button_rejects_manual_click_and_triggers_on_arrow");
    private static final ResourceKey<Consumer<GameTestHelper>> EMERALD_BUTTON =
            key("emerald_button_releases_within_valid_window");
    private static final ResourceKey<Consumer<GameTestHelper>> PRISMARINE_BUTTON =
            key("prismarine_button_waterlogged_placement_arrow_and_duration");
    private static final ResourceKey<Consumer<GameTestHelper>> FALLING_BUTTON =
            key("falling_button_signal_then_self_destruct");
    private static final ResourceKey<Consumer<GameTestHelper>> CONSOLE_BUTTON =
            key("console_button_and_lever_modes");
    private static final ResourceKey<Consumer<GameTestHelper>> DOORBELL =
            key("doorbell_zero_signal_and_doorbell_button_signal");
    private static final ResourceKey<Consumer<GameTestHelper>> LAMP_BUTTON =
            key("lamp_button_and_lamp_lever_dynamic_light");
    private static final ResourceKey<Consumer<GameTestHelper>> LETTER_BUTTON =
            key("letter_button_and_lever_edit_guards_and_events");

    private static final ResourceKey<Consumer<GameTestHelper>> COPPER_OXIDATION =
            key("copper_button_random_tick_oxidation_and_pressed_pause");
    private static final ResourceKey<Consumer<GameTestHelper>> COPPER_WAX_SCRAPE =
            key("copper_button_wax_on_and_scrape_oxidation");
    private static final ResourceKey<Consumer<GameTestHelper>> WAXED_COPPER_DEWAX_STICKY =
            key("waxed_copper_button_dewax_triggers_and_honey_bottle_sticky");
    private static final ResourceKey<Consumer<GameTestHelper>> STICKY_COPPER_TOGGLE =
            key("sticky_copper_button_toggle_and_axe_unstick_resets_pressed");

    private static final ResourceKey<Consumer<GameTestHelper>> EMERGENCY_BUTTON =
            key("emergency_button_signal_trigger_and_villager_panic");
    private static final ResourceKey<Consumer<GameTestHelper>> SAFE_EMERGENCY_BUTTON =
            key("safe_emergency_button_state_machine_and_villager_panic");
    private static final ResourceKey<Consumer<GameTestHelper>> SECRET_BUTTON =
            key("secret_button_facing_guard_and_bookshelf_enchant_power");

    private static final ResourceKey<Consumer<GameTestHelper>> TORCH_BUTTON =
            key("torch_button_and_wall_torch_button_signals_and_timing");
    private static final ResourceKey<Consumer<GameTestHelper>> TORCH_LEVER =
            key("torch_lever_and_wall_torch_lever_persistent_toggle");
    private static final ResourceKey<Consumer<GameTestHelper>> REDSTONE_TORCH =
            key("redstone_torch_button_and_lever_variants");
    private static final ResourceKey<Consumer<GameTestHelper>> LANTERN_BUTTON =
            key("lantern_button_and_lever_placement_and_timing");
    private static final ResourceKey<Consumer<GameTestHelper>> LANTERN_CHAIN =
            key("lantern_chain_vertical_conduction_and_removal");

    private BlockRedstoneGameTestsRegistrar() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            helper.register(WOODEN_BUTTON, CoreButtonRedstoneGameTests::woodenButtonPressDurationSignalsAndArrowTrigger);
            helper.register(STONE_AND_DIAMOND, CoreButtonRedstoneGameTests::stoneAndDiamondButtonsPressDurationAndIgnoreArrows);
            helper.register(ARROW_BUTTON, CoreButtonRedstoneGameTests::arrowButtonRejectsManualClickAndTriggersOnArrow);
            helper.register(EMERALD_BUTTON, CoreButtonRedstoneGameTests::emeraldButtonReleasesWithinValidWindow);
            helper.register(PRISMARINE_BUTTON, CoreButtonRedstoneGameTests::prismarineButtonWaterloggedPlacementArrowAndDuration);
            helper.register(FALLING_BUTTON, CoreButtonRedstoneGameTests::fallingButtonSignalThenSelfDestruct);
            helper.register(CONSOLE_BUTTON, CoreButtonRedstoneGameTests::consoleButtonAndLeverModes);
            helper.register(DOORBELL, CoreButtonRedstoneGameTests::doorbellZeroSignalAndDoorbellButtonSignal);
            helper.register(LAMP_BUTTON, CoreButtonRedstoneGameTests::lampButtonAndLampLeverDynamicLight);
            helper.register(LETTER_BUTTON, CoreButtonRedstoneGameTests::letterButtonAndLeverEditGuardsAndEvents);

            helper.register(COPPER_OXIDATION, CopperButtonLifecycleGameTests::copperButtonRandomTickOxidationAndPressedPause);
            helper.register(COPPER_WAX_SCRAPE, CopperButtonLifecycleGameTests::copperButtonWaxOnAndScrapeOxidation);
            helper.register(WAXED_COPPER_DEWAX_STICKY, CopperButtonLifecycleGameTests::waxedCopperButtonDewaxTriggersAndHoneyBottleSticky);
            helper.register(STICKY_COPPER_TOGGLE, CopperButtonLifecycleGameTests::stickyCopperButtonToggleAndAxeUnstickResetsPressed);

            helper.register(EMERGENCY_BUTTON, EmergencyAndSecretButtonGameTests::emergencyButtonSignalTriggerAndVillagerPanic);
            helper.register(SAFE_EMERGENCY_BUTTON, EmergencyAndSecretButtonGameTests::safeEmergencyButtonStateMachineAndVillagerPanic);
            helper.register(SECRET_BUTTON, EmergencyAndSecretButtonGameTests::secretButtonFacingGuardAndBookshelfEnchantPower);

            helper.register(TORCH_BUTTON, TorchAndLanternChainGameTests::torchButtonAndWallTorchButtonSignalsAndTiming);
            helper.register(TORCH_LEVER, TorchAndLanternChainGameTests::torchLeverAndWallTorchLeverPersistentToggle);
            helper.register(REDSTONE_TORCH, TorchAndLanternChainGameTests::redstoneTorchButtonAndLeverVariants);
            helper.register(LANTERN_BUTTON, TorchAndLanternChainGameTests::lanternButtonAndLeverPlacementAndTiming);
            helper.register(LANTERN_CHAIN, TorchAndLanternChainGameTests::lanternChainVerticalConductionAndRemoval);
        });
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "block_redstone")
        );
        register(event, environment, WOODEN_BUTTON);
        register(event, environment, STONE_AND_DIAMOND);
        register(event, environment, ARROW_BUTTON);
        register(event, environment, EMERALD_BUTTON);
        register(event, environment, PRISMARINE_BUTTON);
        register(event, environment, FALLING_BUTTON);
        register(event, environment, CONSOLE_BUTTON);
        register(event, environment, DOORBELL);
        register(event, environment, LAMP_BUTTON);
        register(event, environment, LETTER_BUTTON);

        register(event, environment, COPPER_OXIDATION);
        register(event, environment, COPPER_WAX_SCRAPE);
        register(event, environment, WAXED_COPPER_DEWAX_STICKY);
        register(event, environment, STICKY_COPPER_TOGGLE);

        register(event, environment, EMERGENCY_BUTTON);
        register(event, environment, SAFE_EMERGENCY_BUTTON);
        register(event, environment, SECRET_BUTTON);

        register(event, environment, TORCH_BUTTON);
        register(event, environment, TORCH_LEVER);
        register(event, environment, REDSTONE_TORCH);
        register(event, environment, LANTERN_BUTTON);
        register(event, environment, LANTERN_CHAIN);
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
                new TestData<>(environment, EMPTY_STRUCTURE, MAX_TICKS, 0, true);
        event.registerTest(functionKey.location(), new FunctionGameTestInstance(functionKey, testData));
    }
}
*///?} else {
public final class BlockRedstoneGameTestsRegistrar {
    private BlockRedstoneGameTestsRegistrar() {
    }
}
//?}
