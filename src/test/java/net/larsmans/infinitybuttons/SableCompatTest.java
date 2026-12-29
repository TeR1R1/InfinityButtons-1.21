package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SableCompatTest {

    private static final float EPSILON = 1.0e-4f;

    private static final Pattern UNPROJECTED_CALL_PATTERN = Pattern.compile(
            "(?<![A-Za-z0-9_$])([A-Za-z_$][A-Za-z0-9_$]*)\\s*\\.\\s*(addParticle|sendParticles|playLocalSound)\\s*\\("
    );

    private static final List<String> GUARDED_CORE_FILES = List.of(
            "src/main/java/net/larsmans/infinitybuttons/network/ClientPayloadHandler.java"
    );

    private static final List<String> GUARDED_CORE_DIRECTORIES = List.of(
            "src/main/java/net/larsmans/infinitybuttons/block",
            "src/main/java/net/larsmans/infinitybuttons/client"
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
    void testResolveSubLevelBlockTransformDegradesToPureTranslationWithoutSable() {
        BlockPos pos = new BlockPos(14, 65, -22);
        SableCompat.SubLevelBlockTransform transform =
                SableCompat.resolveSubLevelBlockTransform(null, pos, 0.5f);

        assertNotNull(transform);
        assertEquals(Vec3.atLowerCornerOf(pos), transform.worldOrigin());
        assertFalse(transform.hasLinearTransform(), "Expected zero-allocation translation-only fast path without Sable");
        assertNull(transform.localLinearTransform());
    }

    @Test
    void testBuildAffineMatrixFromProjectedBasisReconstructsTranslationRotationAndScale() {
        // 1. Pure translation
        Matrix4f expectedTranslation = new Matrix4f().translation(12.5f, -3.25f, 44.0f);
        assertAffineReconstructionMatches(expectedTranslation);

        // 2. 90-degree rotations around X, Y, Z with translation
        Matrix4f expectedRotX90 = new Matrix4f()
                .translation(4.0f, 64.0f, -8.0f)
                .rotateX((float) (Math.PI * 0.5d));
        assertAffineReconstructionMatches(expectedRotX90);

        Matrix4f expectedRotY90 = new Matrix4f()
                .translation(-10.0f, 70.0f, 5.5f)
                .rotateY((float) (Math.PI * 0.5d));
        assertAffineReconstructionMatches(expectedRotY90);

        Matrix4f expectedRotZ90 = new Matrix4f()
                .translation(2.0f, 80.0f, 16.0f)
                .rotateZ((float) (-Math.PI * 0.5d));
        assertAffineReconstructionMatches(expectedRotZ90);

        // 3. Arbitrary 3D quaternion rotation + non-uniform scaling + translation
        Quaternionf arbitraryRotation = new Quaternionf().rotateYXZ(0.73f, -0.41f, 1.19f);
        Matrix4f expectedComposite = new Matrix4f()
                .translation(102.5f, 48.75f, -311.25f)
                .rotate(arbitraryRotation)
                .scale(1.5f, 0.75f, 2.25f);
        assertAffineReconstructionMatches(expectedComposite);
    }

    private static void assertAffineReconstructionMatches(Matrix4f expected) {
        Vec3 projectedOrigin = applyMatrix(expected, 0.0f, 0.0f, 0.0f);
        Vec3 projectedX = applyMatrix(expected, 1.0f, 0.0f, 0.0f);
        Vec3 projectedY = applyMatrix(expected, 0.0f, 1.0f, 0.0f);
        Vec3 projectedZ = applyMatrix(expected, 0.0f, 0.0f, 1.0f);

        Matrix4f reconstructed = SableCompat.buildAffineMatrixFromProjectedBasis(
                projectedOrigin, projectedX, projectedY, projectedZ
        );

        Vector3f[] samplePoints = {
            new Vector3f(0.0f, 0.0f, 0.0f),
            new Vector3f(0.5f, 0.5f, 0.5f),
            new Vector3f(0.25f, 0.75f, 0.125f),
            new Vector3f(1.0f, 1.0f, 1.0f)
        };
        for (Vector3f sample : samplePoints) {
            Vector3f expectedPoint = expected.transformPosition(new Vector3f(sample));
            Vector3f actualPoint = reconstructed.transformPosition(new Vector3f(sample));
            assertEquals(expectedPoint.x, actualPoint.x, EPSILON);
            assertEquals(expectedPoint.y, actualPoint.y, EPSILON);
            assertEquals(expectedPoint.z, actualPoint.z, EPSILON);
        }
    }

    private static Vec3 applyMatrix(Matrix4f matrix, float x, float y, float z) {
        Vector3f v = matrix.transformPosition(new Vector3f(x, y, z));
        return new Vec3(v.x, v.y, v.z);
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
        for (String relativeDir : GUARDED_CORE_DIRECTORIES) {
            Path dir = repoRoot.resolve(relativeDir).normalize();
            assertTrue(Files.isDirectory(dir), "Expected guarded source directory to exist: " + dir);
            try (Stream<Path> stream = Files.walk(dir)) {
                stream.filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".java"))
                        .map(Path::normalize)
                        .forEach(filesToScan::add);
            }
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

    static String stripJavaComments(String source) {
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
