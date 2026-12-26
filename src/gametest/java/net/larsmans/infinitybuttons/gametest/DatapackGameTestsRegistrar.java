package net.larsmans.infinitybuttons.gametest;

//? if neoforge && >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
public final class DatapackGameTestsRegistrar {
    private static final List<GameTestRegistrarSupport.TestEntry> TESTS = List.of(
            GameTestRegistrarSupport.test(
                    "server_loot_tables_resolve_for_all_blocks_and_drop_expected_items",
                    DatapackRuntimeGameTests::serverLootTablesResolveForAllBlocksAndDropExpectedItems
            ),
            GameTestRegistrarSupport.test(
                    "server_recipes_load_mod_and_vanilla_override_buttons",
                    DatapackRuntimeGameTests::serverRecipesLoadModAndVanillaOverrideButtons
            ),
            GameTestRegistrarSupport.test(
                    "emergency_button_press_triggers_emergency_advancement",
                    DatapackRuntimeGameTests::emergencyButtonPressTriggersEmergencyAdvancement
            ),
            GameTestRegistrarSupport.test(
                    "waxed_copper_button_axe_scrape_triggers_wax_off_and_vanilla_advancement",
                    DatapackRuntimeGameTests::waxedCopperButtonAxeScrapeTriggersWaxOffAndVanillaAdvancement
            ),
            GameTestRegistrarSupport.test(
                    "copper_button_honeycomb_waxing_awards_vanilla_wax_on_advancement",
                    DatapackRuntimeGameTests::copperButtonHoneycombWaxingAwardsVanillaWaxOnAdvancement
            ),
            GameTestRegistrarSupport.test(
                    "doorbell_and_doorbell_button_press_grant_ding_dong_advancement",
                    DatapackRuntimeGameTests::doorbellAndDoorbellButtonPressGrantDingDongAdvancement
            )
    );

    private DatapackGameTestsRegistrar() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        GameTestRegistrarSupport.registerTestFunctions(event, TESTS);
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        GameTestRegistrarSupport.registerGameTests(
                event,
                "datapack_runtime",
                GameTestRegistrarSupport.DEFAULT_MAX_TICKS,
                TESTS
        );
    }
}
*///?} else {
public final class DatapackGameTestsRegistrar {
    private DatapackGameTestsRegistrar() {
    }
}
//?}
