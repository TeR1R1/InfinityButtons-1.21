package net.larsmans.infinitybuttons;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

public final class BytecodeConstantPoolScanner {

    public static final String MOD_ROOT_PREFIX = "net/larsmans/infinitybuttons/";

    private BytecodeConstantPoolScanner() {
    }

    public static List<CompiledClass> scanMainModClasses() throws IOException {
        URL location = InfinityButtons.class.getProtectionDomain().getCodeSource().getLocation();
        if (location == null) {
            throw new IllegalStateException("Could not determine compiled class output location for InfinityButtons");
        }
        Path codeSourcePath;
        try {
            codeSourcePath = Path.of(location.toURI());
        } catch (URISyntaxException e) {
            throw new IOException("Invalid code source URI: " + location, e);
        }

        List<CompiledClass> classes = new ArrayList<>();
        if (Files.isDirectory(codeSourcePath)) {
            Path modRoot = codeSourcePath.resolve(MOD_ROOT_PREFIX);
            if (!Files.isDirectory(modRoot)) {
                throw new IllegalStateException("Compiled mod classes directory not found: " + modRoot);
            }
            try (Stream<Path> walk = Files.walk(modRoot)) {
                List<Path> classFiles = walk.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".class"))
                        .sorted()
                        .toList();
                for (Path classFile : classFiles) {
                    String internalName = stripClassExtension(
                            codeSourcePath.relativize(classFile).toString().replace('\\', '/')
                    );
                    if (isExcludedTestClass(internalName)) {
                        continue;
                    }
                    try (InputStream stream = Files.newInputStream(classFile)) {
                        classes.add(new CompiledClass(internalName, readConstantPool(internalName, stream)));
                    }
                }
            }
        } else if (Files.isRegularFile(codeSourcePath)) {
            try (JarFile jarFile = new JarFile(codeSourcePath.toFile())) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (!entry.isDirectory() && name.startsWith(MOD_ROOT_PREFIX) && name.endsWith(".class")) {
                        String internalName = stripClassExtension(name);
                        if (isExcludedTestClass(internalName)) {
                            continue;
                        }
                        try (InputStream stream = jarFile.getInputStream(entry)) {
                            classes.add(new CompiledClass(internalName, readConstantPool(internalName, stream)));
                        }
                    }
                }
            }
            classes.sort(Comparator.comparing(CompiledClass::internalName));
        } else {
            throw new IllegalStateException("Unsupported code source location: " + codeSourcePath);
        }
        return classes;
    }

    public static ConstantPoolSnapshot readConstantPoolForClass(String className) throws IOException {
        String resourcePath = className.replace('.', '/') + ".class";
        try (InputStream stream = BytecodeConstantPoolScanner.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IOException("Could not locate classfile resource: " + resourcePath);
            }
            return readConstantPool(className, stream);
        }
    }

    public static ConstantPoolSnapshot readConstantPool(String className, byte[] classBytes) throws IOException {
        return readConstantPool(className, new ByteArrayInputStream(classBytes));
    }

    public static ConstantPoolSnapshot readConstantPool(String className, InputStream stream) throws IOException {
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

    private static boolean isExcludedTestClass(String internalName) {
        return internalName.startsWith(MOD_ROOT_PREFIX + "gametest/")
                || internalName.endsWith("Test")
                || internalName.contains("Test$");
    }

    private static String stripClassExtension(String path) {
        return path.endsWith(".class") ? path.substring(0, path.length() - 6) : path;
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

    public record CompiledClass(String internalName, ConstantPoolSnapshot constantPool) {
        public String binaryName() {
            return internalName.replace('/', '.');
        }

        public String outerInternalName() {
            int dollarIndex = internalName.indexOf('$');
            return dollarIndex >= 0 ? internalName.substring(0, dollarIndex) : internalName;
        }
    }

    public record ConstantPoolSnapshot(List<String> classNames, List<String> utf8Entries) {
        public List<String> findReferencesContaining(String needle) {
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

        public List<String> findPackageReferences(String internalPackagePrefix) {
            String descriptorToken = "L" + internalPackagePrefix;
            List<String> matches = new ArrayList<>();
            for (String className : classNames) {
                if (matchesPackageReference(className, internalPackagePrefix, descriptorToken)
                        && !matches.contains(className)) {
                    matches.add(className);
                }
            }
            for (String utf8 : utf8Entries) {
                if (matchesPackageReference(utf8, internalPackagePrefix, descriptorToken)
                        && !matches.contains(utf8)) {
                    matches.add(utf8);
                }
            }
            return matches;
        }

        public Set<String> findModOuterClassReferences() {
            return findOuterClassReferences(MOD_ROOT_PREFIX);
        }

        public Set<String> findOuterClassReferences(String internalPackagePrefix) {
            String descriptorToken = "L" + internalPackagePrefix;
            Set<String> matches = new TreeSet<>();
            for (String className : classNames) {
                collectOuterClassReferences(className, internalPackagePrefix, descriptorToken, matches);
            }
            for (String utf8 : utf8Entries) {
                collectOuterClassReferences(utf8, internalPackagePrefix, descriptorToken, matches);
            }
            return Collections.unmodifiableSet(matches);
        }

        private static void collectOuterClassReferences(
                String entry,
                String internalPackagePrefix,
                String descriptorToken,
                Set<String> matches
        ) {
            if (entry.startsWith(internalPackagePrefix) && isBareInternalClassName(entry)) {
                addNormalizedOuterClass(entry, matches);
            }

            int searchFrom = 0;
            while (true) {
                int tokenIndex = entry.indexOf(descriptorToken, searchFrom);
                if (tokenIndex < 0) {
                    break;
                }
                int start = tokenIndex + 1;
                int end = start;
                while (end < entry.length() && isInternalClassNameChar(entry.charAt(end))) {
                    end++;
                }
                if (end > start) {
                    addNormalizedOuterClass(entry.substring(start, end), matches);
                }
                searchFrom = Math.max(end, start + 1);
            }
        }

        private static boolean isBareInternalClassName(String value) {
            if (value.isEmpty() || value.endsWith("/")) {
                return false;
            }
            for (int i = 0; i < value.length(); i++) {
                if (!isInternalClassNameChar(value.charAt(i))) {
                    return false;
                }
            }
            return true;
        }

        private static boolean isInternalClassNameChar(char ch) {
            return ch != ';'
                    && ch != '<'
                    && ch != '>'
                    && ch != '('
                    && ch != ')'
                    && ch != '['
                    && !Character.isWhitespace(ch);
        }

        private static void addNormalizedOuterClass(String internalName, Set<String> matches) {
            int dollarIndex = internalName.indexOf('$');
            String outerName = dollarIndex >= 0 ? internalName.substring(0, dollarIndex) : internalName;
            if (!outerName.isEmpty() && !outerName.endsWith("/")) {
                matches.add(outerName);
            }
        }

        private static boolean matchesPackageReference(
                String entry,
                String internalPackagePrefix,
                String descriptorToken
        ) {
            return entry.startsWith(internalPackagePrefix) || entry.contains(descriptorToken);
        }
    }
}
