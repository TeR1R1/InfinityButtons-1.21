package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.CompiledClass;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.minecraft.world.level.block.Block;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Shared dynamic discovery utilities for compat block entity renderers, compat animation classes,
 * and non-recessed secret buttons so regression contract suites automatically pick up new compat
 * integrations without manual hardcoded inventories.
 */
public final class CompatDiscoveryHelper {

    public static final int MIN_COMPAT_BER_COUNT = 14;
    public static final int MIN_COMPAT_ANIMATION_CLASS_COUNT = 14;
    public static final int MIN_NON_RECESSED_SECRET_BUTTON_COUNT = 67;

    private static final String COMPAT_PACKAGE_PREFIX = "net.larsmans.infinitybuttons.compat.";

    private CompatDiscoveryHelper() {
    }

    public static List<Class<?>> discoverCompatBlockEntityRenderers() throws IOException, ClassNotFoundException {
        Set<String> classNames = new TreeSet<>();
        for (CompiledClass compiledClass : BytecodeConstantPoolScanner.scanMainModClasses()) {
            String binaryName = compiledClass.binaryName();
            if (binaryName.startsWith(COMPAT_PACKAGE_PREFIX)
                    && binaryName.endsWith("BlockEntityRenderer")
                    && !binaryName.contains("$")) {
                classNames.add(binaryName);
            }
        }
        return loadClasses(classNames);
    }

    public static List<Class<?>> discoverCompatAnimationClasses() throws IOException, ClassNotFoundException {
        Set<String> classNames = new TreeSet<>();
        for (CompiledClass compiledClass : BytecodeConstantPoolScanner.scanMainModClasses()) {
            String binaryName = compiledClass.binaryName();
            if (binaryName.startsWith(COMPAT_PACKAGE_PREFIX)
                    && !binaryName.contains("$")
                    && (binaryName.endsWith("Animation") || binaryName.endsWith("AnimationCurves"))) {
                classNames.add(binaryName);
            }
        }
        return loadClasses(classNames);
    }

    public static Map<String, AbstractSecretButton> discoverNonRecessedSecretButtons() {
        Map<String, Block> allBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        Map<String, AbstractSecretButton> nonRecessed = new LinkedHashMap<>();
        for (Map.Entry<String, Block> entry : allBlocks.entrySet()) {
            if (entry.getValue() instanceof AbstractSecretButton secretButton
                    && !secretButton.hasRecessedPressedModel()) {
                nonRecessed.put(entry.getKey(), secretButton);
            }
        }
        return Collections.unmodifiableMap(nonRecessed);
    }

    private static List<Class<?>> loadClasses(Set<String> sortedBinaryNames) throws ClassNotFoundException {
        ClassLoader loader = CompatDiscoveryHelper.class.getClassLoader();
        List<Class<?>> classes = new ArrayList<>(sortedBinaryNames.size());
        for (String binaryName : sortedBinaryNames) {
            classes.add(Class.forName(binaryName, false, loader));
        }
        return Collections.unmodifiableList(classes);
    }
}
