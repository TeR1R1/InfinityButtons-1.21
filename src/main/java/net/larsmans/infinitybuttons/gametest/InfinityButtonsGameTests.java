package net.larsmans.infinitybuttons.gametest;

//? if >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

public final class InfinityButtonsGameTests {
    private static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");

    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, InfinityButtons.MOD_ID);

    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CONCURRENT_CACHE =
            TEST_FUNCTIONS.register("concurrent_cache_lookups_are_thread_safe_and_immutable",
                    () -> CacheAndConfigGameTests::concurrentCacheLookupsAreThreadSafeAndImmutable);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CONFIG_SPECS =
            TEST_FUNCTIONS.register("config_specs_are_split_into_client_and_server",
                    () -> CacheAndConfigGameTests::configSpecsAreSplitIntoClientAndServer);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> EQUIP_SLOT =
            TEST_FUNCTIONS.register("safe_emergency_button_equip_slot_and_inventory",
                    () -> SafeEmergencyButtonGameTests::safeEmergencyButtonEquipSlotAndInventory);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DISPENSE_EQUIP =
            TEST_FUNCTIONS.register("safe_emergency_button_dispense_equip",
                    () -> SafeEmergencyButtonGameTests::safeEmergencyButtonDispenseEquip);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ADVANCEMENT_UNLOCK =
            TEST_FUNCTIONS.register("safe_emergency_button_advancement_unlock",
                    () -> SafeEmergencyButtonGameTests::safeEmergencyButtonAdvancementUnlock);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> REDSTONE_TORCH_LIGHT =
            TEST_FUNCTIONS.register("redstone_torch_light_levels_depend_on_lit",
                    () -> ButtonRegressionGameTests::redstoneTorchLightLevelsDependOnLit);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LETTER_NO_OCCLUDE =
            TEST_FUNCTIONS.register("letter_buttons_do_not_occlude",
                    () -> ButtonRegressionGameTests::letterButtonsDoNotOcclude);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> WATERLOGGED_PRISMARINE =
            TEST_FUNCTIONS.register("waterlogged_prismarine_button_leaves_water_when_support_broken",
                    () -> ButtonRegressionGameTests::waterloggedPrismarineButtonLeavesWaterWhenSupportBroken);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> TORCH_LEVERS =
            TEST_FUNCTIONS.register("torch_levers_toggle_without_auto_reset_and_wall_shape_matches_vanilla",
                    () -> ButtonRegressionGameTests::torchLeversToggleWithoutAutoResetAndWallShapeMatchesVanilla);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> COPPER_ABILITIES =
            TEST_FUNCTIONS.register("copper_button_item_abilities_and_fallbacks",
                    () -> ButtonRegressionGameTests::copperButtonItemAbilitiesAndFallbacks);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> ADVENTURE_AND_SNEAK =
            TEST_FUNCTIONS.register("adventure_mode_sync_and_sneak_event_guard",
                    () -> ButtonRegressionGameTests::adventureModeSyncAndSneakEventGuard);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> DECORATIVE_CHAIN =
            TEST_FUNCTIONS.register("decorative_chain_does_not_connect_or_emit_redstone",
                    () -> MixinAndEventCompatibilityGameTests::decorativeChainDoesNotConnectOrEmitRedstone);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> LANTERN_BUTTON_CHAIN =
            TEST_FUNCTIONS.register("lantern_button_chain_conditionally_connects_and_transmits_redstone",
                    () -> MixinAndEventCompatibilityGameTests::lanternButtonChainConditionallyConnectsAndTransmitsRedstone);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MOB_MIXIN_EQUIPMENT =
            TEST_FUNCTIONS.register("mob_mixin_preserves_default_equipment_on_easter_egg",
                    () -> MixinAndEventCompatibilityGameTests::mobMixinPreservesDefaultEquipmentOnEasterEgg);
    private static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> CROUCH_TOOL_BYPASS =
            TEST_FUNCTIONS.register("crouch_click_override_bypasses_mod_tools_and_debug_stick",
                    () -> MixinAndEventCompatibilityGameTests::crouchClickOverrideBypassesModToolsAndDebugStick);

    private InfinityButtonsGameTests() {
    }

    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "default")
        );
        register(event, environment, CONCURRENT_CACHE.getKey());
        register(event, environment, CONFIG_SPECS.getKey());
        register(event, environment, EQUIP_SLOT.getKey());
        register(event, environment, DISPENSE_EQUIP.getKey());
        register(event, environment, ADVANCEMENT_UNLOCK.getKey());
        register(event, environment, REDSTONE_TORCH_LIGHT.getKey());
        register(event, environment, LETTER_NO_OCCLUDE.getKey());
        register(event, environment, WATERLOGGED_PRISMARINE.getKey());
        register(event, environment, TORCH_LEVERS.getKey());
        register(event, environment, COPPER_ABILITIES.getKey());
        register(event, environment, ADVENTURE_AND_SNEAK.getKey());
        register(event, environment, DECORATIVE_CHAIN.getKey());
        register(event, environment, LANTERN_BUTTON_CHAIN.getKey());
        register(event, environment, MOB_MIXIN_EQUIPMENT.getKey());
        register(event, environment, CROUCH_TOOL_BYPASS.getKey());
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
public final class InfinityButtonsGameTests {
    private InfinityButtonsGameTests() {
    }
}
//?}
