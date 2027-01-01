package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.CompiledClass;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DualSidedIsolationTest {

    private static final String CLIENT_PACKAGE_PREFIX = "net/minecraft/client/";
    private static final String COMPAT_PACKAGE_PREFIX = "net/larsmans/infinitybuttons/compat/";
    private static final String CLIENT_PAYLOAD_HANDLER_INTERNAL =
            "net/larsmans/infinitybuttons/network/ClientPayloadHandler";
    private static final String LETTER_BUTTON_GUI_INTERNAL =
            "net/larsmans/infinitybuttons/block/custom/letterbutton/gui/LetterButtonGui";

    private static final Set<String> EXPLICIT_CLIENT_ONLY_OUTER_CLASSES = Set.of(
            "net/larsmans/infinitybuttons/InfinityButtonsClient",
            "net/larsmans/infinitybuttons/InfinityButtonsFabricClient",
            "net/larsmans/infinitybuttons/network/ClientPayloadHandler",
            "net/larsmans/infinitybuttons/particle/DiamondSparkleParticle",
            "net/larsmans/infinitybuttons/platform/FabricClientNetworking"
    );

    // New client-only animation, particle, and rendering classes must be placed under
    // client/* subpackages (e.g., client/animation/, client/particle/, client/render/)
    // rather than expanding EXPLICIT_CLIENT_ONLY_OUTER_CLASSES.
    private static final List<String> CLIENT_ONLY_PACKAGE_SEGMENTS = List.of(
            "/client/",
            "/gui/"
    );

    private static final String[] PAYLOAD_AND_UTIL_CLASSES = new String[]{
        "net.larsmans.infinitybuttons.network.LetterButtonSelectPayload",
        "net.larsmans.infinitybuttons.network.AlarmPayload",
        "net.larsmans.infinitybuttons.network.OpenLetterScreenPayload",
        "net.larsmans.infinitybuttons.network.ConfigSyncPayload",
        "net.larsmans.infinitybuttons.platform.IBPlatform",
        "net.larsmans.infinitybuttons.platform.IBServices",
        //? if fabric {
        /*"net.larsmans.infinitybuttons.platform.FabricPlatform",
        *///?} else {
        "net.larsmans.infinitybuttons.platform.NeoForgePlatform",
        //?}
        "net.larsmans.infinitybuttons.InfinityButtonsUtil",
        "net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton",
        "net.larsmans.infinitybuttons.config.InfinityButtonsConfig"
    };

    private static final String[] CLIENT_ONLY_CLASSES = new String[]{
        "net.larsmans.infinitybuttons.network.ClientPayloadHandler",
        "net.larsmans.infinitybuttons.client.ClientTooltipHelper",
        "net.larsmans.infinitybuttons.client.render.AbstractCompatBlockEntityRenderer",
        "net.larsmans.infinitybuttons.client.render.PixelBoxRenderer",
        "net.larsmans.infinitybuttons.block.custom.letterbutton.gui.LetterButtonGui",
        //? if neoforge {
        "net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightMechanismArticulatedRenderer",
        //?}
        "net.larsmans.infinitybuttons.compat.ad_astra.client.AdAstraButtonBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureClientCompat",
        "net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureMechanismBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.eternalstarlight.client.EternalStarlightBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.regionsunexplored.client.RegionsUnexploredBiomeBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.bwg.client.BwgArcaneBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.bumblezone.client.BumblezoneBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.exposure.client.ExposureClientCompat",
        "net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesClientCompat",
        "net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer",
        "net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer"
    };

    @Test
    void testAllCommonAndCompatClassesContainNoDirectMinecraftClientReferences() throws IOException {
        List<CompiledClass> allClasses = BytecodeConstantPoolScanner.scanMainModClasses();
        assertTrue(allClasses.size() > 50,
                "Expected full-package scan to discover compiled mod classes, found only: " + allClasses.size());

        int commonClassesScanned = 0;
        Set<String> scannedCompatSubpackages = new TreeSet<>();
        List<String> violations = new ArrayList<>();

        for (CompiledClass compiledClass : allClasses) {
            String internalName = compiledClass.internalName();
            if (isClientOnlyClass(internalName)) {
                continue;
            }
            commonClassesScanned++;
            if (internalName.startsWith(COMPAT_PACKAGE_PREFIX)) {
                String remainder = internalName.substring(COMPAT_PACKAGE_PREFIX.length());
                int slashIndex = remainder.indexOf('/');
                if (slashIndex > 0) {
                    scannedCompatSubpackages.add(remainder.substring(0, slashIndex));
                }
            }
            List<String> clientRefs = compiledClass.constantPool().findReferencesContaining(CLIENT_PACKAGE_PREFIX);
            if (!clientRefs.isEmpty()) {
                violations.add(compiledClass.binaryName() + " -> " + clientRefs);
            }
        }

        assertTrue(commonClassesScanned > 50,
                "Expected full-package scan to check > 50 common classes, checked: " + commonClassesScanned);
        Set<String> expectedCompatSubpackages = new TreeSet<>(Set.of(
                "core",
                "jade",
                "jei",
                "rei",
                "wthit",
                "top",
                "create",
                "mynethersdelight",
                "sable",
                "bop",
                "supplementaries",
                "farmersdelight",
                "handcrafted",
                "waystones",
                "anotherfurniture",
                "deeperdarker",
                "exposure",
                "aether",
                "friendsandfoes",
                "mcwlights",
                "galosphere",
                "cobblemon",
                "tomsstorage",
                "lootr",
                "vinery",
                "ad_astra",
                "eternalstarlight",
                "regionsunexplored",
                "bwg",
                "bumblezone",
                "cookingforblockheads",
                "mcwfurnitures",
                "storagedrawers",
                "fishofthieves",
                "pfm",
                "toughasnails"
        ));
        //? if neoforge {
        expectedCompatSubpackages.add("twilightforest");
        //?}
        //? if <1.21.4 {
        expectedCompatSubpackages.add("emi");
        //?}
        assertTrue(scannedCompatSubpackages.containsAll(expectedCompatSubpackages),
                "Expected dynamic scan to cover compat subpackages " + expectedCompatSubpackages
                        + ", found: " + scannedCompatSubpackages);

        assertTrue(
                violations.isEmpty(),
                () -> "Common/compat classes must not reference " + CLIENT_PACKAGE_PREFIX + ":\n - "
                        + String.join("\n - ", violations)
        );
    }

    @Test
    void testClientHandlersRemainIsolatedFromCommonPayloadAndUtilityClasses() throws IOException {
        for (String className : PAYLOAD_AND_UTIL_CLASSES) {
            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(className);
            List<String> handlerRefs = pool.findReferencesContaining(CLIENT_PAYLOAD_HANDLER_INTERNAL);
            List<String> guiRefs = pool.findReferencesContaining(LETTER_BUTTON_GUI_INTERNAL);
            assertTrue(
                    handlerRefs.isEmpty(),
                    "Common class " + className + " must not reference ClientPayloadHandler, found: " + handlerRefs
            );
            assertTrue(
                    guiRefs.isEmpty(),
                    "Common class " + className + " must not reference LetterButtonGui, found: " + guiRefs
            );
        }
    }

    @Test
    void testClientOnlyClassesContainExpectedMinecraftClientReferences() throws IOException {
        for (String className : CLIENT_ONLY_CLASSES) {
            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(className);
            List<String> clientRefs = pool.findReferencesContaining(CLIENT_PACKAGE_PREFIX);
            assertFalse(
                    clientRefs.isEmpty(),
                    "Expected client-only class " + className + " to contain " + CLIENT_PACKAGE_PREFIX + " references"
            );
        }
    }

    @Test
    void testClientSubpackagesAndInnerClassesAreClassifiedAsClientOnly() {
        List<String> expectedClientOnly = List.of(
                "net/larsmans/infinitybuttons/client/animation/ClientButtonAnimationManager",
                "net/larsmans/infinitybuttons/client/animation/ClientButtonAnimationManager$Track",
                "net/larsmans/infinitybuttons/client/animation/ClientButtonAnimationRenderer$1",
                "net/larsmans/infinitybuttons/client/particle/ButtonPressParticle",
                "net/larsmans/infinitybuttons/client/particle/ButtonPressParticle$Provider",
                "net/larsmans/infinitybuttons/client/render/AbstractCompatBlockEntityRenderer",
                "net/larsmans/infinitybuttons/client/render/PixelBoxRenderer",
                "net/larsmans/infinitybuttons/client/render/ButtonOverlayRenderer",
                "net/larsmans/infinitybuttons/client/render/ButtonOverlayRenderer$RenderState",
                "net/larsmans/infinitybuttons/compat/ad_astra/client/AdAstraButtonBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/aether/client/AetherCelestialBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/anotherfurniture/client/AnotherFurnitureClientCompat",
                "net/larsmans/infinitybuttons/compat/anotherfurniture/client/AnotherFurnitureMechanismBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/deeperdarker/client/DeeperDarkerBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/eternalstarlight/client/EternalStarlightBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/regionsunexplored/client/RegionsUnexploredBiomeBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/bwg/client/BwgArcaneBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/bumblezone/client/BumblezoneBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/exposure/client/ExposureClientCompat",
                "net/larsmans/infinitybuttons/compat/exposure/client/ExposureOpticalBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/friendsandfoes/client/CopperRodBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/supplementaries/client/SupplementariesClientCompat",
                "net/larsmans/infinitybuttons/compat/supplementaries/client/SupplementariesMechanismBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/twilightforest/client/TwilightForestClientCompat",
                "net/larsmans/infinitybuttons/compat/twilightforest/client/TwilightMechanismArticulatedRenderer",
                "net/larsmans/infinitybuttons/compat/waystones/client/WaystonesRunicBlockEntityRenderer",
                "net/larsmans/infinitybuttons/compat/waystones/client/WaystonesRunicBlockEntityRenderer$1"
        );
        for (String internalName : expectedClientOnly) {
            assertTrue(
                    isClientOnlyClass(internalName),
                    () -> "Expected client/* subpackage class to be classified as client-only: " + internalName
            );
        }

        List<String> expectedCommon = List.of(
                "net/larsmans/infinitybuttons/animation/ClientButtonAnimationManager",
                "net/larsmans/infinitybuttons/animation/ClientButtonAnimationManager$Track",
                "net/larsmans/infinitybuttons/particle/ButtonPressParticle",
                "net/larsmans/infinitybuttons/particle/ButtonPressParticle$Provider",
                "net/larsmans/infinitybuttons/render/ButtonOverlayRenderer",
                "net/larsmans/infinitybuttons/render/ButtonOverlayRenderer$RenderState",
                "net/larsmans/infinitybuttons/block/feedback/ButtonFeedbackHelper",
                "net/larsmans/infinitybuttons/compat/twilightforest/TwilightForestCompat",
                "net/larsmans/infinitybuttons/compat/waystones/WaystonesCompat",
                "net/larsmans/infinitybuttons/compat/anotherfurniture/AnotherFurnitureCompat",
                "net/larsmans/infinitybuttons/compat/deeperdarker/DeeperDarkerCompat",
                "net/larsmans/infinitybuttons/compat/aether/AetherCompat",
                "net/larsmans/infinitybuttons/compat/tomsstorage/TomsStorageCompat",
                "net/larsmans/infinitybuttons/compat/lootr/LootrCompat",
                "net/larsmans/infinitybuttons/compat/friendsandfoes/FriendsAndFoesCompat",
                "net/larsmans/infinitybuttons/compat/mcwlights/McwLightsCompat",
                "net/larsmans/infinitybuttons/compat/galosphere/GalosphereCompat",
                "net/larsmans/infinitybuttons/compat/cobblemon/CobblemonCompat",
                "net/larsmans/infinitybuttons/compat/vinery/VineryCompat",
                "net/larsmans/infinitybuttons/compat/ad_astra/AdAstraCompat",
                "net/larsmans/infinitybuttons/compat/eternalstarlight/EternalStarlightCompat",
                "net/larsmans/infinitybuttons/compat/regionsunexplored/RegionsUnexploredCompat",
                "net/larsmans/infinitybuttons/compat/bwg/BwgCompat",
                "net/larsmans/infinitybuttons/compat/bumblezone/BumblezoneCompat",
                "net/larsmans/infinitybuttons/compat/cookingforblockheads/CookingForBlockheadsCompat",
                "net/larsmans/infinitybuttons/compat/mcwfurnitures/McwFurnituresCompat",
                "net/larsmans/infinitybuttons/compat/storagedrawers/StorageDrawersCompat",
                "net/larsmans/infinitybuttons/compat/fishofthieves/FishOfThievesCompat",
                "net/larsmans/infinitybuttons/compat/pfm/PfmCompat",
                "net/larsmans/infinitybuttons/compat/toughasnails/ToughAsNailsCompat"
        );
        for (String internalName : expectedCommon) {
            assertFalse(
                    isClientOnlyClass(internalName),
                    () -> "Expected common-package class to remain protected by dual-sided isolation: " + internalName
            );
        }
    }

    static boolean isClientOnlyClass(String internalName) {
        int dollarIndex = internalName.indexOf('$');
        String outerName = dollarIndex >= 0 ? internalName.substring(0, dollarIndex) : internalName;
        if (EXPLICIT_CLIENT_ONLY_OUTER_CLASSES.contains(outerName)) {
            return true;
        }
        for (String segment : CLIENT_ONLY_PACKAGE_SEGMENTS) {
            if (outerName.contains(segment)) {
                return true;
            }
        }
        return false;
    }
}
