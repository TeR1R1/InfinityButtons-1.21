package net.larsmans.infinitybuttons.gametest;

//? if neoforge && >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
public final class InfinityButtonsGameTests {
    private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
            GameTestRegistrarSupport.test(
                    "concurrent_cache_lookups_are_thread_safe_and_immutable",
                    CacheAndConfigGameTests::concurrentCacheLookupsAreThreadSafeAndImmutable
            ),
            GameTestRegistrarSupport.test(
                    "config_specs_are_split_into_client_and_server",
                    CacheAndConfigGameTests::configSpecsAreSplitIntoClientAndServer
            ),
            GameTestRegistrarSupport.test(
                    "safe_emergency_button_equip_slot_and_inventory",
                    SafeEmergencyButtonGameTests::safeEmergencyButtonEquipSlotAndInventory
            ),
            GameTestRegistrarSupport.test(
                    "safe_emergency_button_dispense_equip",
                    SafeEmergencyButtonGameTests::safeEmergencyButtonDispenseEquip
            ),
            GameTestRegistrarSupport.test(
                    "safe_emergency_button_dispense_does_not_overwrite_occupied_head_slot",
                    SafeEmergencyButtonGameTests::safeEmergencyButtonDispenseDoesNotOverwriteOccupiedHeadSlot
            ),
            GameTestRegistrarSupport.test(
                    "safe_emergency_button_advancement_unlock",
                    SafeEmergencyButtonGameTests::safeEmergencyButtonAdvancementUnlock
            ),
            GameTestRegistrarSupport.test(
                    "redstone_torch_light_levels_depend_on_lit",
                    ButtonRegressionGameTests::redstoneTorchLightLevelsDependOnLit
            ),
            GameTestRegistrarSupport.test(
                    "letter_buttons_do_not_occlude",
                    ButtonRegressionGameTests::letterButtonsDoNotOcclude
            ),
            GameTestRegistrarSupport.test(
                    "waterlogged_prismarine_button_leaves_water_when_support_broken",
                    ButtonRegressionGameTests::waterloggedPrismarineButtonLeavesWaterWhenSupportBroken
            ),
            GameTestRegistrarSupport.test(
                    "torch_levers_toggle_without_auto_reset_and_wall_shape_matches_vanilla",
                    ButtonRegressionGameTests::torchLeversToggleWithoutAutoResetAndWallShapeMatchesVanilla
            ),
            GameTestRegistrarSupport.test(
                    "copper_button_item_abilities_and_fallbacks",
                    ButtonRegressionGameTests::copperButtonItemAbilitiesAndFallbacks
            ),
            GameTestRegistrarSupport.test(
                    "adventure_mode_sync_and_sneak_event_guard",
                    ButtonRegressionGameTests::adventureModeSyncAndSneakEventGuard
            ),
            GameTestRegistrarSupport.test(
                    "support_block_break_cascades_and_clears_pressed_redstone",
                    ButtonRegressionGameTests::supportBlockBreakCascadesAndClearsPressedRedstone
            ),
            GameTestRegistrarSupport.test(
                    "decorative_chain_does_not_connect_or_emit_redstone",
                    MixinAndEventCompatibilityGameTests::decorativeChainDoesNotConnectOrEmitRedstone
            ),
            GameTestRegistrarSupport.test(
                    "lantern_button_chain_conditionally_connects_and_transmits_redstone",
                    MixinAndEventCompatibilityGameTests::lanternButtonChainConditionallyConnectsAndTransmitsRedstone
            ),
            GameTestRegistrarSupport.test(
                    "mob_mixin_preserves_default_equipment_on_easter_egg",
                    MixinAndEventCompatibilityGameTests::mobMixinPreservesDefaultEquipmentOnEasterEgg
            ),
            GameTestRegistrarSupport.test(
                    "mob_mixin_does_not_equip_button_when_random_at_or_above_threshold",
                    MixinAndEventCompatibilityGameTests::mobMixinDoesNotEquipButtonWhenRandomAtOrAboveThreshold
            ),
            GameTestRegistrarSupport.test(
                    "crouch_click_override_bypasses_mod_tools_and_debug_stick",
                    MixinAndEventCompatibilityGameTests::crouchClickOverrideBypassesModToolsAndDebugStick
            )
    );

    private InfinityButtonsGameTests() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        GameTestRegistrarSupport.registerGameTests(
                event,
                "default",
                GameTestRegistrarSupport.DEFAULT_MAX_TICKS,
                TESTS
        );
    }
}
*///?} else {
public final class InfinityButtonsGameTests {
    private InfinityButtonsGameTests() {
    }
}
//?}
