package net.larsmans.infinitybuttons.gametest;

//? if neoforge && >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
public final class BlockRedstoneGameTestsRegistrar {
    private static final int MAX_TICKS = 200;

    private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
            GameTestRegistrarSupport.test(
                    "wooden_button_press_duration_signals_and_arrow_trigger",
                    CoreButtonRedstoneGameTests::woodenButtonPressDurationSignalsAndArrowTrigger
            ),
            GameTestRegistrarSupport.test(
                    "stone_and_diamond_buttons_press_duration_and_ignore_arrows",
                    CoreButtonRedstoneGameTests::stoneAndDiamondButtonsPressDurationAndIgnoreArrows
            ),
            GameTestRegistrarSupport.test(
                    "arrow_button_rejects_manual_click_and_triggers_on_arrow",
                    CoreButtonRedstoneGameTests::arrowButtonRejectsManualClickAndTriggersOnArrow
            ),
            GameTestRegistrarSupport.test(
                    "emerald_button_releases_within_valid_window",
                    CoreButtonRedstoneGameTests::emeraldButtonReleasesWithinValidWindow
            ),
            GameTestRegistrarSupport.test(
                    "prismarine_button_waterlogged_placement_arrow_and_duration",
                    CoreButtonRedstoneGameTests::prismarineButtonWaterloggedPlacementArrowAndDuration
            ),
            GameTestRegistrarSupport.test(
                    "falling_button_signal_then_self_destruct",
                    CoreButtonRedstoneGameTests::fallingButtonSignalThenSelfDestruct
            ),
            GameTestRegistrarSupport.test(
                    "console_button_and_lever_modes",
                    CoreButtonRedstoneGameTests::consoleButtonAndLeverModes
            ),
            GameTestRegistrarSupport.test(
                    "doorbell_zero_signal_and_doorbell_button_signal",
                    CoreButtonRedstoneGameTests::doorbellZeroSignalAndDoorbellButtonSignal
            ),
            GameTestRegistrarSupport.test(
                    "lamp_button_and_lamp_lever_dynamic_light",
                    CoreButtonRedstoneGameTests::lampButtonAndLampLeverDynamicLight
            ),
            GameTestRegistrarSupport.test(
                    "letter_button_and_lever_edit_guards_and_events",
                    CoreButtonRedstoneGameTests::letterButtonAndLeverEditGuardsAndEvents
            ),
            GameTestRegistrarSupport.test(
                    "abstract_button_pressed_removal_clears_redstone",
                    CoreButtonRedstoneGameTests::abstractButtonPressedRemovalClearsRedstone
            ),
            GameTestRegistrarSupport.test(
                    "piston_push_destroys_pressed_attached_buttons_and_clears_redstone",
                    CoreButtonRedstoneGameTests::pistonPushDestroysPressedAttachedButtonsAndClearsRedstone
            ),
            GameTestRegistrarSupport.test(
                    "arrow_in_hitbox_extends_wooden_button_pulse_until_removed",
                    CoreButtonRedstoneGameTests::arrowInHitboxExtendsWoodenButtonPulseUntilRemoved
            ),
            GameTestRegistrarSupport.test(
                    "copper_button_random_tick_oxidation_and_pressed_pause",
                    CopperButtonLifecycleGameTests::copperButtonRandomTickOxidationAndPressedPause
            ),
            GameTestRegistrarSupport.test(
                    "copper_button_wax_on_and_scrape_oxidation",
                    CopperButtonLifecycleGameTests::copperButtonWaxOnAndScrapeOxidation
            ),
            GameTestRegistrarSupport.test(
                    "waxed_copper_button_dewax_triggers_and_honey_bottle_sticky",
                    CopperButtonLifecycleGameTests::waxedCopperButtonDewaxTriggersAndHoneyBottleSticky
            ),
            GameTestRegistrarSupport.test(
                    "sticky_copper_button_toggle_and_axe_unstick_resets_pressed",
                    CopperButtonLifecycleGameTests::stickyCopperButtonToggleAndAxeUnstickResetsPressed
            ),
            GameTestRegistrarSupport.test(
                    "copper_button_full_oxidation_pressed_guard_and_sticky_manual_power_off",
                    CopperButtonLifecycleGameTests::copperButtonFullOxidationPressedGuardAndStickyManualPowerOff
            ),
            GameTestRegistrarSupport.test(
                    "emergency_button_signal_trigger_and_villager_panic",
                    EmergencyAndSecretButtonGameTests::emergencyButtonSignalTriggerAndVillagerPanic
            ),
            GameTestRegistrarSupport.test(
                    "safe_emergency_button_state_machine_and_villager_panic",
                    EmergencyAndSecretButtonGameTests::safeEmergencyButtonStateMachineAndVillagerPanic
            ),
            GameTestRegistrarSupport.test(
                    "secret_button_facing_guard_and_bookshelf_enchant_power",
                    EmergencyAndSecretButtonGameTests::secretButtonFacingGuardAndBookshelfEnchantPower
            ),
            GameTestRegistrarSupport.test(
                    "emergency_button_range_mode_villager_panic_uses_block_multiplier",
                    EmergencyAndSecretButtonGameTests::emergencyButtonRangeModeVillagerPanicUsesBlockMultiplier
            ),
            GameTestRegistrarSupport.test(
                    "horizontal_secret_button_pressed_removal_clears_redstone",
                    EmergencyAndSecretButtonGameTests::horizontalSecretButtonPressedRemovalClearsRedstone
            ),
            GameTestRegistrarSupport.test(
                    "safe_emergency_button_pressed_removal_clears_redstone",
                    EmergencyAndSecretButtonGameTests::safeEmergencyButtonPressedRemovalClearsRedstone
            ),
            GameTestRegistrarSupport.test(
                    "emergency_button_global_mode_villager_panic_beyond_range",
                    EmergencyAndSecretButtonGameTests::emergencyButtonGlobalModeVillagerPanicBeyondRange
            ),
            GameTestRegistrarSupport.test(
                    "emergency_button_villager_panic_disabled_suppresses_bell_memory",
                    EmergencyAndSecretButtonGameTests::emergencyButtonVillagerPanicDisabledSuppressesBellMemory
            ),
            GameTestRegistrarSupport.test(
                    "piston_push_moves_pressed_secret_button_clears_old_redstone_and_releases",
                    EmergencyAndSecretButtonGameTests::pistonPushMovesPressedSecretButtonClearsOldRedstoneAndReleases
            ),
            GameTestRegistrarSupport.test(
                    "torch_button_and_wall_torch_button_signals_and_timing",
                    TorchAndLanternChainGameTests::torchButtonAndWallTorchButtonSignalsAndTiming
            ),
            GameTestRegistrarSupport.test(
                    "torch_lever_and_wall_torch_lever_persistent_toggle",
                    TorchAndLanternChainGameTests::torchLeverAndWallTorchLeverPersistentToggle
            ),
            GameTestRegistrarSupport.test(
                    "redstone_torch_button_and_lever_variants",
                    TorchAndLanternChainGameTests::redstoneTorchButtonAndLeverVariants
            ),
            GameTestRegistrarSupport.test(
                    "lantern_button_and_lever_placement_and_timing",
                    TorchAndLanternChainGameTests::lanternButtonAndLeverPlacementAndTiming
            ),
            GameTestRegistrarSupport.test(
                    "lantern_chain_vertical_conduction_and_removal",
                    TorchAndLanternChainGameTests::lanternChainVerticalConductionAndRemoval
            ),
            GameTestRegistrarSupport.test(
                    "lantern_chain_with_horizontal_chain_above_conducts_and_clears",
                    TorchAndLanternChainGameTests::lanternChainWithHorizontalChainAboveConductsAndClears
            ),
            GameTestRegistrarSupport.test(
                    "redstone_torch_button_and_lever_strong_power_above",
                    TorchAndLanternChainGameTests::redstoneTorchButtonAndLeverStrongPowerAbove
            ),
            GameTestRegistrarSupport.test(
                    "lantern_button_pressed_removal_clears_chain_redstone",
                    TorchAndLanternChainGameTests::lanternButtonPressedRemovalClearsChainRedstone
            ),
            GameTestRegistrarSupport.test(
                    "redstone_torch_button_pressed_removal_clears_redstone",
                    TorchAndLanternChainGameTests::redstoneTorchButtonPressedRemovalClearsRedstone
            ),
            GameTestRegistrarSupport.test(
                    "lantern_chain_axis_rotation_clears_redstone",
                    TorchAndLanternChainGameTests::lanternChainAxisRotationClearsRedstone
            )
    );

    private BlockRedstoneGameTestsRegistrar() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        GameTestRegistrarSupport.registerGameTests(event, "block_redstone", MAX_TICKS, TESTS);
    }
}
*///?} else {
public final class BlockRedstoneGameTestsRegistrar {
    private BlockRedstoneGameTestsRegistrar() {
    }
}
//?}
