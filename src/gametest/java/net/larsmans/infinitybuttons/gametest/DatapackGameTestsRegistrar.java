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
public final class DatapackGameTestsRegistrar {
    private static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");

    private static final ResourceKey<Consumer<GameTestHelper>> SERVER_LOOT_TABLES =
            key("server_loot_tables_resolve_for_all_blocks_and_drop_expected_items");
    private static final ResourceKey<Consumer<GameTestHelper>> SERVER_RECIPES =
            key("server_recipes_load_mod_and_vanilla_override_buttons");
    private static final ResourceKey<Consumer<GameTestHelper>> EMERGENCY_ADVANCEMENT =
            key("emergency_button_press_triggers_emergency_advancement");
    private static final ResourceKey<Consumer<GameTestHelper>> WAX_OFF_TRIGGER =
            key("waxed_copper_button_axe_scrape_triggers_wax_off_and_vanilla_advancement");
    private static final ResourceKey<Consumer<GameTestHelper>> WAX_ON_ADVANCEMENT =
            key("copper_button_honeycomb_waxing_awards_vanilla_wax_on_advancement");

    private DatapackGameTestsRegistrar() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            helper.register(SERVER_LOOT_TABLES,
                    DatapackRuntimeGameTests::serverLootTablesResolveForAllBlocksAndDropExpectedItems);
            helper.register(SERVER_RECIPES,
                    DatapackRuntimeGameTests::serverRecipesLoadModAndVanillaOverrideButtons);
            helper.register(EMERGENCY_ADVANCEMENT,
                    DatapackRuntimeGameTests::emergencyButtonPressTriggersEmergencyAdvancement);
            helper.register(WAX_OFF_TRIGGER,
                    DatapackRuntimeGameTests::waxedCopperButtonAxeScrapeTriggersWaxOffAndVanillaAdvancement);
            helper.register(WAX_ON_ADVANCEMENT,
                    DatapackRuntimeGameTests::copperButtonHoneycombWaxingAwardsVanillaWaxOnAdvancement);
        });
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "datapack_runtime")
        );
        register(event, environment, SERVER_LOOT_TABLES);
        register(event, environment, SERVER_RECIPES);
        register(event, environment, EMERGENCY_ADVANCEMENT);
        register(event, environment, WAX_OFF_TRIGGER);
        register(event, environment, WAX_ON_ADVANCEMENT);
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
public final class DatapackGameTestsRegistrar {
    private DatapackGameTestsRegistrar() {
    }
}
//?}
