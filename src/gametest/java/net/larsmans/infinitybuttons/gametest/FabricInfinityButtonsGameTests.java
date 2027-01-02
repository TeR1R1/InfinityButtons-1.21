package net.larsmans.infinitybuttons.gametest;

//? if fabric {
/*//? if >=1.21.5 {
/^import net.fabricmc.fabric.api.gametest.v1.GameTest;
^///?} else {
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//?}
import net.minecraft.gametest.framework.GameTestHelper;

public final class FabricInfinityButtonsGameTests {

    public FabricInfinityButtonsGameTests() {
    }

    // Cache & Config
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void concurrentCacheLookupsAreThreadSafeAndImmutable(GameTestHelper helper) {
        CacheAndConfigGameTests.concurrentCacheLookupsAreThreadSafeAndImmutable(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void configSpecsAreSplitIntoClientAndServer(GameTestHelper helper) {
        CacheAndConfigGameTests.configSpecsAreSplitIntoClientAndServer(helper);
    }

    // Safe Emergency Button
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void safeEmergencyButtonEquipSlotAndInventory(GameTestHelper helper) {
        SafeEmergencyButtonGameTests.safeEmergencyButtonEquipSlotAndInventory(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void safeEmergencyButtonDispenseEquip(GameTestHelper helper) {
        SafeEmergencyButtonGameTests.safeEmergencyButtonDispenseEquip(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void safeEmergencyButtonDispenseDoesNotOverwriteOccupiedHeadSlot(GameTestHelper helper) {
        SafeEmergencyButtonGameTests.safeEmergencyButtonDispenseDoesNotOverwriteOccupiedHeadSlot(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void safeEmergencyButtonAdvancementUnlock(GameTestHelper helper) {
        SafeEmergencyButtonGameTests.safeEmergencyButtonAdvancementUnlock(helper);
    }

    // Button Regressions
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void redstoneTorchLightLevelsDependOnLit(GameTestHelper helper) {
        ButtonRegressionGameTests.redstoneTorchLightLevelsDependOnLit(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonsDoNotOcclude(GameTestHelper helper) {
        ButtonRegressionGameTests.letterButtonsDoNotOcclude(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void waterloggedPrismarineButtonLeavesWaterWhenSupportBroken(GameTestHelper helper) {
        ButtonRegressionGameTests.waterloggedPrismarineButtonLeavesWaterWhenSupportBroken(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void torchLeversToggleWithoutAutoResetAndWallShapeMatchesVanilla(GameTestHelper helper) {
        ButtonRegressionGameTests.torchLeversToggleWithoutAutoResetAndWallShapeMatchesVanilla(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void copperButtonItemAbilitiesAndFallbacks(GameTestHelper helper) {
        ButtonRegressionGameTests.copperButtonItemAbilitiesAndFallbacks(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void adventureModeSyncAndSneakEventGuard(GameTestHelper helper) {
        ButtonRegressionGameTests.adventureModeSyncAndSneakEventGuard(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void supportBlockBreakCascadesAndClearsPressedRedstone(GameTestHelper helper) {
        ButtonRegressionGameTests.supportBlockBreakCascadesAndClearsPressedRedstone(helper);
    }

    // Mixin & Event Compatibility
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void decorativeChainDoesNotConnectOrEmitRedstone(GameTestHelper helper) {
        MixinAndEventCompatibilityGameTests.decorativeChainDoesNotConnectOrEmitRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void lanternButtonChainConditionallyConnectsAndTransmitsRedstone(GameTestHelper helper) {
        MixinAndEventCompatibilityGameTests.lanternButtonChainConditionallyConnectsAndTransmitsRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void mobMixinPreservesDefaultEquipmentOnEasterEgg(GameTestHelper helper) {
        MixinAndEventCompatibilityGameTests.mobMixinPreservesDefaultEquipmentOnEasterEgg(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void mobMixinDoesNotEquipButtonWhenRandomAtOrAboveThreshold(GameTestHelper helper) {
        MixinAndEventCompatibilityGameTests.mobMixinDoesNotEquipButtonWhenRandomAtOrAboveThreshold(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void crouchClickOverrideBypassesModToolsAndDebugStick(GameTestHelper helper) {
        MixinAndEventCompatibilityGameTests.crouchClickOverrideBypassesModToolsAndDebugStick(helper);
    }

    // Core Button Redstone
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void woodenButtonPressDurationSignalsAndArrowTrigger(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.woodenButtonPressDurationSignalsAndArrowTrigger(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void stoneAndDiamondButtonsPressDurationAndIgnoreArrows(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.stoneAndDiamondButtonsPressDurationAndIgnoreArrows(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void arrowButtonRejectsManualClickAndTriggersOnArrow(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.arrowButtonRejectsManualClickAndTriggersOnArrow(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void emeraldButtonReleasesWithinValidWindow(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.emeraldButtonReleasesWithinValidWindow(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void prismarineButtonWaterloggedPlacementArrowAndDuration(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.prismarineButtonWaterloggedPlacementArrowAndDuration(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void fallingButtonSignalThenSelfDestruct(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.fallingButtonSignalThenSelfDestruct(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void consoleButtonAndLeverModes(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.consoleButtonAndLeverModes(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void doorbellZeroSignalAndDoorbellButtonSignal(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.doorbellZeroSignalAndDoorbellButtonSignal(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void lampButtonAndLampLeverDynamicLight(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.lampButtonAndLampLeverDynamicLight(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void letterButtonAndLeverEditGuardsAndEvents(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.letterButtonAndLeverEditGuardsAndEvents(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void abstractButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.abstractButtonPressedRemovalClearsRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void pistonPushDestroysPressedAttachedButtonsAndClearsRedstone(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.pistonPushDestroysPressedAttachedButtonsAndClearsRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void arrowInHitboxExtendsWoodenButtonPulseUntilRemoved(GameTestHelper helper) {
        CoreButtonRedstoneGameTests.arrowInHitboxExtendsWoodenButtonPulseUntilRemoved(helper);
    }

    // Copper Button Lifecycle
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void copperButtonRandomTickOxidationAndPressedPause(GameTestHelper helper) {
        CopperButtonLifecycleGameTests.copperButtonRandomTickOxidationAndPressedPause(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void copperButtonWaxOnAndScrapeOxidation(GameTestHelper helper) {
        CopperButtonLifecycleGameTests.copperButtonWaxOnAndScrapeOxidation(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void waxedCopperButtonDewaxTriggersAndHoneyBottleSticky(GameTestHelper helper) {
        CopperButtonLifecycleGameTests.waxedCopperButtonDewaxTriggersAndHoneyBottleSticky(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void stickyCopperButtonToggleAndAxeUnstickResetsPressed(GameTestHelper helper) {
        CopperButtonLifecycleGameTests.stickyCopperButtonToggleAndAxeUnstickResetsPressed(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void copperButtonFullOxidationPressedGuardAndStickyManualPowerOff(GameTestHelper helper) {
        CopperButtonLifecycleGameTests.copperButtonFullOxidationPressedGuardAndStickyManualPowerOff(helper);
    }

    // Emergency & Secret Buttons
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void emergencyButtonSignalTriggerAndVillagerPanic(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.emergencyButtonSignalTriggerAndVillagerPanic(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void safeEmergencyButtonStateMachineAndVillagerPanic(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.safeEmergencyButtonStateMachineAndVillagerPanic(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void secretButtonFacingGuardAndBookshelfEnchantPower(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.secretButtonFacingGuardAndBookshelfEnchantPower(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void emergencyButtonRangeModeVillagerPanicUsesBlockMultiplier(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.emergencyButtonRangeModeVillagerPanicUsesBlockMultiplier(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void horizontalSecretButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.horizontalSecretButtonPressedRemovalClearsRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void safeEmergencyButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.safeEmergencyButtonPressedRemovalClearsRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void emergencyButtonGlobalModeVillagerPanicBeyondRange(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.emergencyButtonGlobalModeVillagerPanicBeyondRange(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void emergencyButtonVillagerPanicDisabledSuppressesBellMemory(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.emergencyButtonVillagerPanicDisabledSuppressesBellMemory(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void pistonPushMovesPressedSecretButtonClearsOldRedstoneAndReleases(GameTestHelper helper) {
        EmergencyAndSecretButtonGameTests.pistonPushMovesPressedSecretButtonClearsOldRedstoneAndReleases(helper);
    }

    // Torch & Lantern Chain
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void torchButtonAndWallTorchButtonSignalsAndTiming(GameTestHelper helper) {
        TorchAndLanternChainGameTests.torchButtonAndWallTorchButtonSignalsAndTiming(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void torchLeverAndWallTorchLeverPersistentToggle(GameTestHelper helper) {
        TorchAndLanternChainGameTests.torchLeverAndWallTorchLeverPersistentToggle(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void redstoneTorchButtonAndLeverVariants(GameTestHelper helper) {
        TorchAndLanternChainGameTests.redstoneTorchButtonAndLeverVariants(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void lanternButtonAndLeverPlacementAndTiming(GameTestHelper helper) {
        TorchAndLanternChainGameTests.lanternButtonAndLeverPlacementAndTiming(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void lanternChainVerticalConductionAndRemoval(GameTestHelper helper) {
        TorchAndLanternChainGameTests.lanternChainVerticalConductionAndRemoval(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void lanternChainWithHorizontalChainAboveConductsAndClears(GameTestHelper helper) {
        TorchAndLanternChainGameTests.lanternChainWithHorizontalChainAboveConductsAndClears(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void redstoneTorchButtonAndLeverStrongPowerAbove(GameTestHelper helper) {
        TorchAndLanternChainGameTests.redstoneTorchButtonAndLeverStrongPowerAbove(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void lanternButtonPressedRemovalClearsChainRedstone(GameTestHelper helper) {
        TorchAndLanternChainGameTests.lanternButtonPressedRemovalClearsChainRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void redstoneTorchButtonPressedRemovalClearsRedstone(GameTestHelper helper) {
        TorchAndLanternChainGameTests.redstoneTorchButtonPressedRemovalClearsRedstone(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 200)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
    //?}
    public void lanternChainAxisRotationClearsRedstone(GameTestHelper helper) {
        TorchAndLanternChainGameTests.lanternChainAxisRotationClearsRedstone(helper);
    }

    // Datapack Runtime
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void serverLootTablesResolveForAllBlocksAndDropExpectedItems(GameTestHelper helper) {
        DatapackRuntimeGameTests.serverLootTablesResolveForAllBlocksAndDropExpectedItems(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void serverRecipesLoadModAndVanillaOverrideButtons(GameTestHelper helper) {
        DatapackRuntimeGameTests.serverRecipesLoadModAndVanillaOverrideButtons(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void emergencyButtonPressTriggersEmergencyAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.emergencyButtonPressTriggersEmergencyAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void waxedCopperButtonAxeScrapeTriggersWaxOffAndVanillaAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.waxedCopperButtonAxeScrapeTriggersWaxOffAndVanillaAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void copperButtonHoneycombWaxingAwardsVanillaWaxOnAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.copperButtonHoneycombWaxingAwardsVanillaWaxOnAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void doorbellAndDoorbellButtonPressGrantDingDongAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.doorbellAndDoorbellButtonPressGrantDingDongAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void buttonInventoryPickupGrantsFirstButtonAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.buttonInventoryPickupGrantsFirstButtonAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonAndLeverPlacementGrantLetterButtonAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.letterButtonAndLeverPlacementGrantLetterButtonAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void secretButtonPlacementGrantsSecretButtonAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.secretButtonPlacementGrantsSecretButtonAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void honeyBottleOnWaxedCopperButtonGrantsStickyAdvancement(GameTestHelper helper) {
        DatapackRuntimeGameTests.honeyBottleOnWaxedCopperButtonGrantsStickyAdvancement(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void serverStonecuttingRecipesLoadAndAssembleExpectedButtons(GameTestHelper helper) {
        DatapackRuntimeGameTests.serverStonecuttingRecipesLoadAndAssembleExpectedButtons(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void toolRestrictedButtonsRequireCorrectToolForDrops(GameTestHelper helper) {
        DatapackRuntimeGameTests.toolRestrictedButtonsRequireCorrectToolForDrops(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void rootAdvancementLoadsWithoutParentAndTriggersOnInventoryChange(GameTestHelper helper) {
        DatapackRuntimeGameTests.rootAdvancementLoadsWithoutParentAndTriggersOnInventoryChange(helper);
    }

    // Network Payloads
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectRejectsUnloadedChunk(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectRejectsUnloadedChunk(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectRejectsOutOfReach(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectRejectsOutOfReach(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectRejectsSpectatorAndAdventure(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectRejectsSpectatorAndAdventure(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectIgnoresNonLetterButtonBlock(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectIgnoresNonLetterButtonBlock(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectIgnoresNonServerPlayer(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectIgnoresNonServerPlayer(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectAllowsSurvivalAndCreativeAndNotifiesNeighbors(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectAllowsSurvivalAndCreativeAndNotifiesNeighbors(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void letterButtonSelectRejectsDisallowedInteraction(GameTestHelper helper) {
        NetworkPayloadGameTests.letterButtonSelectRejectsDisallowedInteraction(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void serverPacketDispatchSmokeTest(GameTestHelper helper) {
        NetworkPayloadGameTests.serverPacketDispatchSmokeTest(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void buttonFeedbackBlockEventPacketDispatch(GameTestHelper helper) {
        NetworkPayloadGameTests.buttonFeedbackBlockEventPacketDispatch(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void emergencyButtonGlobalModeBroadcastsAlarmPayloadBeyondRange(GameTestHelper helper) {
        NetworkPayloadGameTests.emergencyButtonGlobalModeBroadcastsAlarmPayloadBeyondRange(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void playerLoginSendsConfigSyncPayload(GameTestHelper helper) {
        NetworkPayloadGameTests.playerLoginSendsConfigSyncPayload(helper);
    }

    // Cross-Mod Compatibility
    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void softDependencyHelpersWorkWithoutOptionalMods(GameTestHelper helper) {
        CrossModCompatibilityGameTests.softDependencyHelpersWorkWithoutOptionalMods(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void conditionalCompatBlocksAndRecipesMatchLoadedMods(GameTestHelper helper) {
        CrossModCompatibilityGameTests.conditionalCompatBlocksAndRecipesMatchLoadedMods(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void coreButtonsWorkAlongsideOptionalCompatMods(GameTestHelper helper) {
        CrossModCompatibilityGameTests.coreButtonsWorkAlongsideOptionalCompatMods(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void immersiveCompatButtonsShapesSignalsAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.immersiveCompatButtonsShapesSignalsAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void bopFantasyBiomeButtonsBehaviorAndLighting(GameTestHelper helper) {
        CrossModCompatibilityGameTests.bopFantasyBiomeButtonsBehaviorAndLighting(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void farmersDelightKitchenButtonsInteractSignalAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.farmersDelightKitchenButtonsInteractSignalAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void supplementariesMechanismButtonsInteractSignalAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.supplementariesMechanismButtonsInteractSignalAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void aetherCelestialButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.aetherCelestialButtonsBehaviorLightingAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void anotherFurnitureServiceBellButtonInteractSignalAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.anotherFurnitureServiceBellButtonInteractSignalAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void deeperDarkerButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.deeperDarkerButtonsBehaviorLightingAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void exposureLightroomButtonInteractLightingAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.exposureLightroomButtonInteractLightingAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void waystonesRunicButtonsBehaviorLightingAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.waystonesRunicButtonsBehaviorLightingAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void tomsStorageSecretButtonsBehaviorAndDisguise(GameTestHelper helper) {
        CrossModCompatibilityGameTests.tomsStorageSecretButtonsBehaviorAndDisguise(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void lootrSecretButtonsBehaviorAndDisguise(GameTestHelper helper) {
        CrossModCompatibilityGameTests.lootrSecretButtonsBehaviorAndDisguise(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void animatedCompatButtonsBehaviorBlockEntityAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.animatedCompatButtonsBehaviorBlockEntityAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void furnitureKitchenSecretButtonsInteractSignalAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.furnitureKitchenSecretButtonsInteractSignalAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void storageUtilityCompatButtonsInteractSignalAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.storageUtilityCompatButtonsInteractSignalAndReset(helper);
    }

    //? if >=1.21.5 {
    /^@GameTest(maxTicks = 100)
    ^///?} else {
    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
    //?}
    public void themedDecorSecretButtonsInteractSignalAndReset(GameTestHelper helper) {
        CrossModCompatibilityGameTests.themedDecorSecretButtonsInteractSignalAndReset(helper);
    }
}
*///?} else {
public final class FabricInfinityButtonsGameTests {
    private FabricInfinityButtonsGameTests() {
    }
}
//?}
