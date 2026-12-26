package net.larsmans.infinitybuttons.network;

import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DualSidedIsolationTest {

    private static final String CLIENT_PACKAGE_PREFIX = "net/minecraft/client/";
    private static final String CLIENT_PAYLOAD_HANDLER_INTERNAL =
            "net/larsmans/infinitybuttons/network/ClientPayloadHandler";
    private static final String LETTER_BUTTON_GUI_INTERNAL =
            "net/larsmans/infinitybuttons/block/custom/letterbutton/gui/LetterButtonGui";

    private static final String[] COMMON_CLASSES = new String[]{
        "net.larsmans.infinitybuttons.network.IBNetwork",
        "net.larsmans.infinitybuttons.network.LetterButtonSelectPayload",
        "net.larsmans.infinitybuttons.network.AlarmPayload",
        "net.larsmans.infinitybuttons.network.OpenLetterScreenPayload",
        "net.larsmans.infinitybuttons.network.ConfigSyncPayload",
        "net.larsmans.infinitybuttons.platform.IBPlatform",
        "net.larsmans.infinitybuttons.platform.IBServices",
        //? if fabric {
        /*"net.larsmans.infinitybuttons.platform.FabricPlatform",
        "net.larsmans.infinitybuttons.InfinityButtonsFabric",
        *///?} else {
        "net.larsmans.infinitybuttons.platform.NeoForgePlatform",
        //?}
        "net.larsmans.infinitybuttons.InfinityButtonsUtil",
        "net.larsmans.infinitybuttons.InfinityButtons",
        "net.larsmans.infinitybuttons.IBEvents",
        "net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton",
        "net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton",
        "net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton",
        "net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem",
        "net.larsmans.infinitybuttons.config.InfinityButtonsConfig"
    };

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
        "net.larsmans.infinitybuttons.block.custom.letterbutton.gui.LetterButtonGui"
    };

    @Test
    void testCommonClassesContainNoDirectMinecraftClientReferences() throws IOException {
        for (String className : COMMON_CLASSES) {
            ConstantPoolSnapshot pool = readConstantPool(className);
            List<String> clientRefs = pool.findReferencesContaining(CLIENT_PACKAGE_PREFIX);
            assertTrue(
                    clientRefs.isEmpty(),
                    "Common class " + className + " must not reference " + CLIENT_PACKAGE_PREFIX
                            + ", found: " + clientRefs
            );
        }
    }

    @Test
    void testClientHandlersRemainIsolatedFromCommonPayloadAndUtilityClasses() throws IOException {
        for (String className : PAYLOAD_AND_UTIL_CLASSES) {
            ConstantPoolSnapshot pool = readConstantPool(className);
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
            ConstantPoolSnapshot pool = readConstantPool(className);
            List<String> clientRefs = pool.findReferencesContaining(CLIENT_PACKAGE_PREFIX);
            assertFalse(
                    clientRefs.isEmpty(),
                    "Expected client-only class " + className + " to contain " + CLIENT_PACKAGE_PREFIX + " references"
            );
        }
    }

    private static ConstantPoolSnapshot readConstantPool(String className) throws IOException {
        String resourcePath = className.replace('.', '/') + ".class";
        InputStream stream = DualSidedIsolationTest.class.getClassLoader().getResourceAsStream(resourcePath);
        assertNotNull(stream, "Could not locate classfile resource: " + resourcePath);

        try (DataInputStream in = new DataInputStream(stream)) {
            int magic = in.readInt();
            if (magic != 0xCAFEBABE) {
                throw new IOException("Invalid classfile magic for " + className + ": " + Integer.toHexString(magic));
            }
            in.readUnsignedShort(); // minor version
            in.readUnsignedShort(); // major version

            int constantPoolCount = in.readUnsignedShort();
            String[] utf8Entries = new String[constantPoolCount];
            int[] classNameIndices = new int[constantPoolCount];
            List<String> utf8List = new ArrayList<>();

            for (int i = 1; i < constantPoolCount; i++) {
                int tag = in.readUnsignedByte();
                switch (tag) {
                    case 1: { // CONSTANT_Utf8
                        String value = in.readUTF();
                        utf8Entries[i] = value;
                        utf8List.add(value);
                        break;
                    }
                    case 3: // CONSTANT_Integer
                    case 4: // CONSTANT_Float
                    case 9: // CONSTANT_Fieldref
                    case 10: // CONSTANT_Methodref
                    case 11: // CONSTANT_InterfaceMethodref
                    case 12: // CONSTANT_NameAndType
                    case 17: // CONSTANT_Dynamic
                    case 18: // CONSTANT_InvokeDynamic
                        skipFully(in, 4);
                        break;
                    case 5: // CONSTANT_Long
                    case 6: // CONSTANT_Double
                        skipFully(in, 8);
                        i++; // 8-byte constants occupy two constant pool slots
                        break;
                    case 7: // CONSTANT_Class
                        classNameIndices[i] = in.readUnsignedShort();
                        break;
                    case 8: // CONSTANT_String
                    case 16: // CONSTANT_MethodType
                    case 19: // CONSTANT_Module
                    case 20: // CONSTANT_Package
                        skipFully(in, 2);
                        break;
                    case 15: // CONSTANT_MethodHandle
                        skipFully(in, 3);
                        break;
                    default:
                        throw new IOException("Unsupported constant pool tag " + tag + " in " + className);
                }
            }

            List<String> classNames = new ArrayList<>();
            for (int index : classNameIndices) {
                if (index > 0 && index < constantPoolCount && utf8Entries[index] != null) {
                    classNames.add(utf8Entries[index]);
                }
            }
            return new ConstantPoolSnapshot(classNames, utf8List);
        }
    }

    private static void skipFully(DataInputStream in, int bytes) throws IOException {
        int remaining = bytes;
        while (remaining > 0) {
            int skipped = in.skipBytes(remaining);
            if (skipped <= 0) {
                in.readByte();
                remaining--;
            } else {
                remaining -= skipped;
            }
        }
    }

    private record ConstantPoolSnapshot(List<String> classNames, List<String> utf8Entries) {
        List<String> findReferencesContaining(String needle) {
            List<String> matches = new ArrayList<>();
            for (String className : classNames) {
                if (className.contains(needle) && !matches.contains(className)) {
                    matches.add(className);
                }
            }
            for (String utf8 : utf8Entries) {
                if (utf8.contains(needle) && !matches.contains(utf8)) {
                    matches.add(utf8);
                }
            }
            return matches;
        }
    }
}
