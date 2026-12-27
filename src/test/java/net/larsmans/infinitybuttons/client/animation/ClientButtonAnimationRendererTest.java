package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientButtonAnimationRendererTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testEmitColoredBoxEmitsSixIndependentOutwardQuads() {
        RecordingVertexConsumer consumer = new RecordingVertexConsumer();
        Matrix4f identity = new Matrix4f();

        float minX = 0.1f;
        float minY = 0.2f;
        float minZ = 0.3f;
        float maxX = 0.9f;
        float maxY = 0.8f;
        float maxZ = 0.7f;

        ClientButtonAnimationRenderer.emitColoredBox(
                consumer,
                identity,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ,
                1.0f,
                0.12f,
                0.12f,
                0.36f
        );

        List<RecordedVertex> vertices = consumer.vertices();
        assertEquals(24, vertices.size(), "Expected 6 quad faces * 4 vertices = 24 vertices for a single box");

        Vector3f[] expectedNormals = new Vector3f[]{
            new Vector3f(0.0f, 0.0f, -1.0f), // North (-Z)
            new Vector3f(0.0f, 0.0f, 1.0f),  // South (+Z)
            new Vector3f(-1.0f, 0.0f, 0.0f), // West (-X)
            new Vector3f(1.0f, 0.0f, 0.0f),  // East (+X)
            new Vector3f(0.0f, -1.0f, 0.0f), // Down (-Y)
            new Vector3f(0.0f, 1.0f, 0.0f)   // Up (+Y)
        };

        int expectedR = (int) (1.0f * 255.0f);
        int expectedG = (int) (0.12f * 255.0f);
        int expectedB = (int) (0.12f * 255.0f);
        int expectedA = (int) (0.36f * 255.0f);

        for (int face = 0; face < 6; face++) {
            int base = face * 4;
            RecordedVertex v0 = vertices.get(base);
            RecordedVertex v1 = vertices.get(base + 1);
            RecordedVertex v2 = vertices.get(base + 2);
            RecordedVertex v3 = vertices.get(base + 3);

            for (int i = 0; i < 4; i++) {
                RecordedVertex v = vertices.get(base + i);
                assertWithinBox(v, minX, minY, minZ, maxX, maxY, maxZ);
                assertEquals(expectedR, v.r());
                assertEquals(expectedG, v.g());
                assertEquals(expectedB, v.b());
                assertEquals(expectedA, v.a());
            }

            Vector3f e01 = new Vector3f(v1.x() - v0.x(), v1.y() - v0.y(), v1.z() - v0.z());
            Vector3f e02 = new Vector3f(v2.x() - v0.x(), v2.y() - v0.y(), v2.z() - v0.z());
            Vector3f e03 = new Vector3f(v3.x() - v0.x(), v3.y() - v0.y(), v3.z() - v0.z());

            Vector3f tri1Normal = new Vector3f(e01).cross(e02);
            Vector3f tri2Normal = new Vector3f(e02).cross(e03);
            assertTrue(tri1Normal.length() > EPSILON, "Face " + face + " first triangle must have non-zero area");
            assertTrue(tri2Normal.length() > EPSILON, "Face " + face + " second triangle must have non-zero area");

            tri1Normal.normalize();
            tri2Normal.normalize();
            Vector3f expectedNormal = expectedNormals[face];
            assertEquals(1.0f, tri1Normal.dot(expectedNormal), EPSILON,
                    "Face " + face + " first triangle must wind outward");
            assertEquals(1.0f, tri2Normal.dot(expectedNormal), EPSILON,
                    "Face " + face + " second triangle must wind outward");
        }
    }

    @Test
    void testTwoConcurrentAlarmPulsesEmitFortyEightIndependentVerticesWithoutCrossBoxBridge() {
        RecordingVertexConsumer consumer = new RecordingVertexConsumer();

        Matrix4f firstPulseMatrix = new Matrix4f().translation(2.0f, 64.0f, -4.0f);
        Matrix4f secondPulseMatrix = new Matrix4f().translation(18.0f, 70.0f, 12.0f);

        ClientButtonAnimationRenderer.emitColoredBox(
                consumer,
                firstPulseMatrix,
                0.2f,
                0.2f,
                0.2f,
                0.8f,
                0.8f,
                0.8f,
                1.0f,
                0.12f,
                0.12f,
                0.30f
        );
        ClientButtonAnimationRenderer.emitColoredBox(
                consumer,
                secondPulseMatrix,
                0.15f,
                0.15f,
                0.15f,
                0.85f,
                0.85f,
                0.85f,
                1.0f,
                0.12f,
                0.12f,
                0.20f
        );

        List<RecordedVertex> vertices = consumer.vertices();
        assertEquals(48, vertices.size(), "Two pulses must emit 48 independent quad vertices with no degenerate bridges");

        for (int i = 0; i < 24; i++) {
            assertWithinBox(vertices.get(i), 2.2f, 64.2f, -3.8f, 2.8f, 64.8f, -3.2f);
        }
        for (int i = 24; i < 48; i++) {
            assertWithinBox(vertices.get(i), 18.15f, 70.15f, 12.15f, 18.85f, 70.85f, 12.85f);
        }

        // Verify every 4-vertex quad stays completely within a single box (no cross-box connecting quad)
        for (int quad = 0; quad < 12; quad++) {
            int base = quad * 4;
            RecordedVertex first = vertices.get(base);
            for (int corner = 1; corner < 4; corner++) {
                RecordedVertex v = vertices.get(base + corner);
                float dx = Math.abs(v.x() - first.x());
                float dy = Math.abs(v.y() - first.y());
                float dz = Math.abs(v.z() - first.z());
                assertTrue(dx <= 1.0f && dy <= 1.0f && dz <= 1.0f,
                        "Quad " + quad + " must not bridge across spatially separated pulse boxes");
            }
        }
    }

    @Test
    void testAlarmPulseRendererUsesDebugQuadsInsteadOfDebugFilledBox() throws IOException {
        ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(
                ClientButtonAnimationRenderer.class.getName()
        );
        assertFalse(
                pool.findReferencesContaining("debugQuads").isEmpty(),
                "Expected ClientButtonAnimationRenderer to request RenderType.debugQuads()"
        );
        assertTrue(
                pool.findReferencesContaining("debugFilledBox").isEmpty(),
                "ClientButtonAnimationRenderer must not reference RenderType.debugFilledBox() (TRIANGLE_STRIP)"
        );
    }

    private static void assertWithinBox(
            RecordedVertex v,
            float minX,
            float minY,
            float minZ,
            float maxX,
            float maxY,
            float maxZ
    ) {
        assertTrue(v.x() >= minX - EPSILON && v.x() <= maxX + EPSILON, "x out of bounds: " + v.x());
        assertTrue(v.y() >= minY - EPSILON && v.y() <= maxY + EPSILON, "y out of bounds: " + v.y());
        assertTrue(v.z() >= minZ - EPSILON && v.z() <= maxZ + EPSILON, "z out of bounds: " + v.z());
    }

    private record RecordedVertex(float x, float y, float z, int r, int g, int b, int a) {
    }

    private static final class RecordingVertexConsumer implements VertexConsumer {

        private final List<RecordedVertex> vertices = new ArrayList<>();
        private float pendingX;
        private float pendingY;
        private float pendingZ;
        private boolean hasPendingPosition;

        List<RecordedVertex> vertices() {
            return this.vertices;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.pendingX = x;
            this.pendingY = y;
            this.pendingZ = z;
            this.hasPendingPosition = true;
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            assertTrue(this.hasPendingPosition, "setColor must follow addVertex");
            this.vertices.add(new RecordedVertex(this.pendingX, this.pendingY, this.pendingZ, red, green, blue, alpha));
            this.hasPendingPosition = false;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }
    }
}
