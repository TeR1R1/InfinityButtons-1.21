package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SableCompatTest {

    private static final Pattern UNPROJECTED_CALL_PATTERN = Pattern.compile(
            "(?<![A-Za-z0-9_$])([A-Za-z_$][A-Za-z0-9_$]*)\\s*\\.\\s*(addParticle|sendParticles|playLocalSound)\\s*\\("
    );

    private static final List<String> GUARDED_CORE_FILES = List.of(
            "src/main/java/net/larsmans/infinitybuttons/block/feedback/ButtonFeedbackHelper.java",
            "src/main/java/net/larsmans/infinitybuttons/block/custom/button/DecorativePropButton.java",
            "src/main/java/net/larsmans/infinitybuttons/block/custom/button/TrophyButton.java",
            "src/main/java/net/larsmans/infinitybuttons/network/ClientPayloadHandler.java"
    );

    @Test
    void testProjectOutOfSubLevelReturnsInputWhenSableAbsent() {
        Vec3 pos = new Vec3(12.25, 64.5, -38.75);
        Vec3 projected = SableCompat.projectOutOfSubLevel(null, pos);
        assertSame(pos, projected);
        assertNull(SableCompat.projectOutOfSubLevel(null, null));
    }

    @Test
    void testProjectOutOfSubLevelCoordinatesReturnsVecWhenSableAbsent() {
        Vec3 projected = SableCompat.projectOutOfSubLevel(null, 3.5, 72.25, -14.75);
        assertEquals(new Vec3(3.5, 72.25, -14.75), projected);
    }

    @Test
    void testProjectBlockPosReturnsBlockCenterWhenSableAbsent() {
        BlockPos pos = new BlockPos(10, 70, -5);
        Vec3 projected = SableCompat.projectBlockPos(null, pos);
        assertEquals(Vec3.atCenterOf(pos), projected);
    }

    @Test
    void testDistanceWithSubLevelsMatchesEuclideanDistanceWhenSableAbsent() {
        Vec3 a = new Vec3(1.0, 2.0, 3.0);
        Vec3 b = new Vec3(4.0, 6.0, 3.0);
        assertEquals(5.0, SableCompat.distanceWithSubLevels(null, a, b), 1.0e-9);
        assertEquals(0.0, SableCompat.distanceWithSubLevels(null, a, a), 1.0e-9);
    }

    @Test
    void testProjectedParticleAndSoundHelpersHandleNullLevelAndNullArgumentsSafely() {
        Vec3 pos = new Vec3(1.5, 64.5, -2.5);
        BlockPos blockPos = new BlockPos(1, 64, -3);

        assertDoesNotThrow(() -> SableCompat.addParticle(null, null, pos, 0.0, 0.01, 0.0));
        assertDoesNotThrow(() -> SableCompat.addParticle(null, null, (Vec3) null, 0.0, 0.01, 0.0));
        assertDoesNotThrow(() -> SableCompat.addParticle(null, null, 1.5, 64.5, -2.5, 0.0, 0.01, 0.0));

        assertEquals(0, SableCompat.sendParticles(null, null, pos, 4, 0.1, 0.1, 0.1, 0.02));
        assertEquals(0, SableCompat.sendParticles(null, null, (Vec3) null, 4, 0.1, 0.1, 0.1, 0.02));
        assertEquals(0, SableCompat.sendParticles(null, null, 1.5, 64.5, -2.5, 4, 0.1, 0.1, 0.1, 0.02));

        assertDoesNotThrow(() -> SableCompat.playLocalSound(null, pos, null, SoundSource.BLOCKS, 0.5f, 1.0f, false));
        assertDoesNotThrow(() -> SableCompat.playLocalSound(null, (Vec3) null, null, null, 0.5f, 1.0f, false));
        assertDoesNotThrow(() -> SableCompat.playLocalSound(null, 1.5, 64.5, -2.5, null, SoundSource.BLOCKS, 0.5f, 1.0f, false));
        assertDoesNotThrow(() -> SableCompat.playLocalSound(null, blockPos, null, SoundSource.BLOCKS, 0.5f, 1.0f, false));
        assertDoesNotThrow(() -> SableCompat.playLocalSound(null, (BlockPos) null, null, SoundSource.BLOCKS, 0.5f, 1.0f, false));
    }

    @Test
    void testClassloadingIsolationWithoutSableOnRuntimeClasspath() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("dev.ryanhcode.sable.companion.SableCompanion"));

        for (Field field : SableCompat.class.getDeclaredFields()) {
            assertFalse(field.getType().getName().startsWith("dev.ryanhcode.sable"),
                    "SableCompat field must not reference Sable types: " + field);
        }
        for (Method method : SableCompat.class.getDeclaredMethods()) {
            assertFalse(method.getReturnType().getName().startsWith("dev.ryanhcode.sable"),
                    "SableCompat return type must not reference Sable types: " + method);
            for (Class<?> paramType : method.getParameterTypes()) {
                assertFalse(paramType.getName().startsWith("dev.ryanhcode.sable"),
                        "SableCompat parameter type must not reference Sable types: " + method);
            }
        }
    }

    @Test
    void testCompatAndFeedbackSourcesUseSableCompatProjection() throws IOException {
        Path repoRoot = locateRepoRoot();
        Path compatRoot = repoRoot.resolve("src/main/java/net/larsmans/infinitybuttons/compat");
        Path sableCompatFile = compatRoot.resolve("sable/SableCompat.java").normalize();

        List<Path> filesToScan = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(compatRoot)) {
            stream.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .map(Path::normalize)
                    .filter(path -> !path.equals(sableCompatFile))
                    .forEach(filesToScan::add);
        }
        for (String relativePath : GUARDED_CORE_FILES) {
            Path path = repoRoot.resolve(relativePath).normalize();
            assertTrue(Files.isRegularFile(path), "Expected guarded source file to exist: " + path);
            filesToScan.add(path);
        }

        assertFalse(filesToScan.isEmpty(), "Expected guarded compat and feedback source files");

        List<String> violations = new ArrayList<>();
        for (Path file : filesToScan) {
            String source = stripJavaComments(Files.readString(file, StandardCharsets.UTF_8));
            String[] lines = source.split("\\R", -1);
            for (int i = 0; i < lines.length; i++) {
                Matcher matcher = UNPROJECTED_CALL_PATTERN.matcher(lines[i]);
                while (matcher.find()) {
                    String receiver = matcher.group(1);
                    String methodName = matcher.group(2);
                    if (!"SableCompat".equals(receiver)) {
                        Path relative = repoRoot.relativize(file);
                        violations.add(relative + ":" + (i + 1) + " calls " + receiver + "." + methodName + "(...) directly");
                    }
                }
            }
        }

        assertTrue(
                violations.isEmpty(),
                "Found unprojected particle/local-sound calls that must route through SableCompat:\n"
                        + String.join("\n", violations)
        );
    }

    private static Path locateRepoRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            if (Files.isDirectory(current.resolve("src/main/java/net/larsmans/infinitybuttons/compat"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }

    private static String stripJavaComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int len = source.length();
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < len; i++) {
            char c = source.charAt(i);
            char next = i + 1 < len ? source.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    out.append(c);
                }
                continue;
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                } else if (c == '\n') {
                    out.append(c);
                }
                continue;
            }
            if (inString) {
                out.append(c);
                if (c == '\\' && i + 1 < len) {
                    out.append(next);
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (inChar) {
                out.append(c);
                if (c == '\\' && i + 1 < len) {
                    out.append(next);
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
                continue;
            }
            if (c == '/' && next == '/') {
                inLineComment = true;
                i++;
                continue;
            }
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }
            if (c == '"') {
                inString = true;
            } else if (c == '\'') {
                inChar = true;
            }
            out.append(c);
        }
        return out.toString();
    }
}
