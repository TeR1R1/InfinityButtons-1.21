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
public final class InfinityButtonsGameTests {
    private static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");

    private static final ResourceKey<Consumer<GameTestHelper>> CONCURRENT_CACHE =
            key("concurrent_cache_lookups_are_thread_safe_and_immutable");
    private static final ResourceKey<Consumer<GameTestHelper>> CONFIG_SPECS =
            key("config_specs_are_split_into_client_and_server");
    private static final ResourceKey<Consumer<GameTestHelper>> EQUIP_SLOT =
            key("safe_emergency_button_equip_slot_and_inventory");
    private static final ResourceKey<Consumer<GameTestHelper>> DISPENSE_EQUIP =
            key("safe_emergency_button_dispense_equip");
    private static final ResourceKey<Consumer<GameTestHelper>> ADVANCEMENT_UNLOCK =
            key("safe_emergency_button_advancement_unlock");
    private static final ResourceKey<Consumer<GameTestHelper>> REDSTONE_TORCH_LIGHT =
            key("redstone_torch_light_levels_depend_on_lit");
    private static final ResourceKey<Consumer<GameTestHelper>> LETTER_NO_OCCLUDE =
            key("letter_buttons_do_not_occlude");
    private static final ResourceKey<Consumer<GameTestHelper>> WATERLOGGED_PRISMARINE =
            key("waterlogged_prismarine_button_leaves_water_when_support_broken");
    private static final ResourceKey<Consumer<GameTestHelper>> TORCH_LEVERS =
            key("torch_levers_toggle_without_auto_reset_and_wall_shape_matches_vanilla");
    private static final ResourceKey<Consumer<GameTestHelper>> COPPER_ABILITIES =
            key("copper_button_item_abilities_and_fallbacks");
    private static final ResourceKey<Consumer<GameTestHelper>> ADVENTURE_AND_SNEAK =
            key("adventure_mode_sync_and_sneak_event_guard");
    private static final ResourceKey<Consumer<GameTestHelper>> DECORATIVE_CHAIN =
            key("decorative_chain_does_not_connect_or_emit_redstone");
    private static final ResourceKey<Consumer<GameTestHelper>> LANTERN_BUTTON_CHAIN =
            key("lantern_button_chain_conditionally_connects_and_transmits_redstone");
    private static final ResourceKey<Consumer<GameTestHelper>> MOB_MIXIN_EQUIPMENT =
            key("mob_mixin_preserves_default_equipment_on_easter_egg");
    private static final ResourceKey<Consumer<GameTestHelper>> CROUCH_TOOL_BYPASS =
            key("crouch_click_override_bypasses_mod_tools_and_debug_stick");

    private InfinityButtonsGameTests() {
    }

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            helper.register(CONCURRENT_CACHE, CacheAndConfigGameTests::concurrentCacheLookupsAreThreadSafeAndImmutable);
            helper.register(CONFIG_SPECS, CacheAndConfigGameTests::configSpecsAreSplitIntoClientAndServer);
            helper.register(EQUIP_SLOT, SafeEmergencyButtonGameTests::safeEmergencyButtonEquipSlotAndInventory);
            helper.register(DISPENSE_EQUIP, SafeEmergencyButtonGameTests::safeEmergencyButtonDispenseEquip);
            helper.register(ADVANCEMENT_UNLOCK, SafeEmergencyButtonGameTests::safeEmergencyButtonAdvancementUnlock);
            helper.register(REDSTONE_TORCH_LIGHT, ButtonRegressionGameTests::redstoneTorchLightLevelsDependOnLit);
            helper.register(LETTER_NO_OCCLUDE, ButtonRegressionGameTests::letterButtonsDoNotOcclude);
            helper.register(WATERLOGGED_PRISMARINE,
                    ButtonRegressionGameTests::waterloggedPrismarineButtonLeavesWaterWhenSupportBroken);
            helper.register(TORCH_LEVERS,
                    ButtonRegressionGameTests::torchLeversToggleWithoutAutoResetAndWallShapeMatchesVanilla);
            helper.register(COPPER_ABILITIES, ButtonRegressionGameTests::copperButtonItemAbilitiesAndFallbacks);
            helper.register(ADVENTURE_AND_SNEAK, ButtonRegressionGameTests::adventureModeSyncAndSneakEventGuard);
            helper.register(DECORATIVE_CHAIN,
                    MixinAndEventCompatibilityGameTests::decorativeChainDoesNotConnectOrEmitRedstone);
            helper.register(LANTERN_BUTTON_CHAIN,
                    MixinAndEventCompatibilityGameTests::lanternButtonChainConditionallyConnectsAndTransmitsRedstone);
            helper.register(MOB_MIXIN_EQUIPMENT,
                    MixinAndEventCompatibilityGameTests::mobMixinPreservesDefaultEquipmentOnEasterEgg);
            helper.register(CROUCH_TOOL_BYPASS,
                    MixinAndEventCompatibilityGameTests::crouchClickOverrideBypassesModToolsAndDebugStick);
        });
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "default")
        );
        register(event, environment, CONCURRENT_CACHE);
        register(event, environment, CONFIG_SPECS);
        register(event, environment, EQUIP_SLOT);
        register(event, environment, DISPENSE_EQUIP);
        register(event, environment, ADVANCEMENT_UNLOCK);
        register(event, environment, REDSTONE_TORCH_LIGHT);
        register(event, environment, LETTER_NO_OCCLUDE);
        register(event, environment, WATERLOGGED_PRISMARINE);
        register(event, environment, TORCH_LEVERS);
        register(event, environment, COPPER_ABILITIES);
        register(event, environment, ADVENTURE_AND_SNEAK);
        register(event, environment, DECORATIVE_CHAIN);
        register(event, environment, LANTERN_BUTTON_CHAIN);
        register(event, environment, MOB_MIXIN_EQUIPMENT);
        register(event, environment, CROUCH_TOOL_BYPASS);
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
public final class InfinityButtonsGameTests {
    private InfinityButtonsGameTests() {
    }
}
//?}
