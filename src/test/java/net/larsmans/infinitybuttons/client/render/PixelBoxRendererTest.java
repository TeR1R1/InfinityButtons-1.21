package net.larsmans.infinitybuttons.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PixelBoxRendererTest {

    private static final float EPSILON = 1.0e-4f;

    private static final PixelBoxRenderer.UvMapper LINEAR_UV_MAPPER = new PixelBoxRenderer.UvMapper() {
        @Override
        public float getU(float uPx) {
            return uPx / 16.0f;
        }

        @Override
        public float getV(float vPx) {
            return vPx / 16.0f;
        }
    };

    private record RecordedVertex(
            float x, float y, float z,
            int r, int g, int b, int a,
            float u, float v,
            float nx, float ny, float nz
    ) {
    }

    private static final class VertexRecorder {
        private final List<RecordedVertex> vertices = new ArrayList<>();
        private float curX;
        private float curY;
        private float curZ;
        private int curR;
        private int curG;
        private int curB;
        private int curA;
        private float curU;
        private float curV;
        private boolean active;

        VertexConsumer asProxy() {
            return (VertexConsumer) Proxy.newProxyInstance(
                    VertexConsumer.class.getClassLoader(),
                    new Class<?>[]{VertexConsumer.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("addVertex".equals(name) && args != null && args.length == 4 && args[0] instanceof PoseStack.Pose) {
                            flushPending();
                            curX = ((Number) args[1]).floatValue();
                            curY = ((Number) args[2]).floatValue();
                            curZ = ((Number) args[3]).floatValue();
                            active = true;
                            return proxy;
                        }
                        if ("setColor".equals(name) && args != null && args.length == 4 && args[0] instanceof Integer) {
                            curR = (Integer) args[0];
                            curG = (Integer) args[1];
                            curB = (Integer) args[2];
                            curA = (Integer) args[3];
                            return proxy;
                        }
                        if ("setUv".equals(name) && args != null && args.length == 2) {
                            curU = ((Number) args[0]).floatValue();
                            curV = ((Number) args[1]).floatValue();
                            return proxy;
                        }
                        if ("setNormal".equals(name) && args != null && args.length == 4 && args[0] instanceof PoseStack.Pose) {
                            float nx = ((Number) args[1]).floatValue();
                            float ny = ((Number) args[2]).floatValue();
                            float nz = ((Number) args[3]).floatValue();
                            vertices.add(new RecordedVertex(curX, curY, curZ, curR, curG, curB, curA, curU, curV, nx, ny, nz));
                            active = false;
                            return proxy;
                        }
                        return proxy;
                    }
            );
        }

        private void flushPending() {
            if (active) {
                vertices.add(new RecordedVertex(curX, curY, curZ, curR, curG, curB, curA, curU, curV, 0, 0, 0));
                active = false;
            }
        }

        List<RecordedVertex> vertices() {
            flushPending();
            return vertices;
        }
    }

    @Test
    void testPerFaceUvMappingEmitsIndependentFaceCoordinatesAndDirectionalShading() {
        PoseStack poseStack = new PoseStack();
        VertexRecorder recorder = new VertexRecorder();

        PixelBoxRenderer.renderBox(
                poseStack.last(),
                recorder.asProxy(),
                LINEAR_UV_MAPPER,
                4.0f, 0.0f, 4.0f, 12.0f, 2.0f, 12.0f,
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_BOTTOM_CAP_UVS,
                255, 255, 255, 255,
                240, 0, true
        );

        List<RecordedVertex> verts = recorder.vertices();
        assertEquals(24, verts.size(), "Expected 6 faces x 4 vertices = 24 vertices");

        // Face 0: Up (+Y), UV [8, 8] -> [16, 16], shade 1.0 (255)
        assertQuadUvAndColor(verts, 0, 8.0f / 16.0f, 8.0f / 16.0f, 16.0f / 16.0f, 16.0f / 16.0f, 255, 255, 255, 255);
        assertEquals(1.0f, verts.get(0).ny(), EPSILON);

        // Face 1: Down (-Y), UV [8, 8] -> [16, 16], shade 0.5 (128)
        assertQuadUvAndColor(verts, 4, 8.0f / 16.0f, 8.0f / 16.0f, 16.0f / 16.0f, 16.0f / 16.0f, 128, 128, 128, 255);
        assertEquals(-1.0f, verts.get(4).ny(), EPSILON);

        // Face 2: North (-Z), UV [0, 14] -> [8, 16], shade 0.8 (204)
        assertQuadUvAndColor(verts, 8, 0.0f / 16.0f, 14.0f / 16.0f, 8.0f / 16.0f, 16.0f / 16.0f, 204, 204, 204, 255);
        assertEquals(-1.0f, verts.get(8).nz(), EPSILON);

        // Face 3: South (+Z), UV [0, 14] -> [8, 16], shade 0.8 (204)
        assertQuadUvAndColor(verts, 12, 0.0f / 16.0f, 14.0f / 16.0f, 8.0f / 16.0f, 16.0f / 16.0f, 204, 204, 204, 255);
        assertEquals(1.0f, verts.get(12).nz(), EPSILON);

        // Face 4: West (-X), UV [0, 14] -> [8, 16], shade 0.6 (153)
        assertQuadUvAndColor(verts, 16, 0.0f / 16.0f, 14.0f / 16.0f, 8.0f / 16.0f, 16.0f / 16.0f, 153, 153, 153, 255);
        assertEquals(-1.0f, verts.get(16).nx(), EPSILON);

        // Face 5: East (+X), UV [0, 14] -> [8, 16], shade 0.6 (153)
        assertQuadUvAndColor(verts, 20, 0.0f / 16.0f, 14.0f / 16.0f, 8.0f / 16.0f, 16.0f / 16.0f, 153, 153, 153, 255);
        assertEquals(1.0f, verts.get(20).nx(), EPSILON);
    }

    @Test
    void testNullFacesAreOmittedFromEmission() {
        PoseStack poseStack = new PoseStack();

        VertexRecorder lowerBulb = new VertexRecorder();
        PixelBoxRenderer.renderBox(
                poseStack.last(), lowerBulb.asProxy(), LINEAR_UV_MAPPER,
                5.0f, 2.0f, 5.0f, 11.0f, 7.0f, 11.0f,
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_LOWER_BULB_UVS,
                255, 255, 255, 255, 240, 0, true
        );
        assertEquals(20, lowerBulb.vertices().size(), "Lower bulb omits bottom face (5 faces = 20 vertices)");
        assertNull(SupplementariesMechanismBlockEntityRenderer.HOURGLASS_LOWER_BULB_UVS.down());
        assertNotNull(SupplementariesMechanismBlockEntityRenderer.HOURGLASS_LOWER_BULB_UVS.up());

        VertexRecorder upperBulb = new VertexRecorder();
        PixelBoxRenderer.renderBox(
                poseStack.last(), upperBulb.asProxy(), LINEAR_UV_MAPPER,
                5.0f, 9.0f, 5.0f, 11.0f, 14.0f, 11.0f,
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_UPPER_BULB_UVS,
                255, 255, 255, 255, 240, 0, true
        );
        assertEquals(20, upperBulb.vertices().size(), "Upper bulb omits top face (5 faces = 20 vertices)");
        assertNull(SupplementariesMechanismBlockEntityRenderer.HOURGLASS_UPPER_BULB_UVS.up());
        assertNotNull(SupplementariesMechanismBlockEntityRenderer.HOURGLASS_UPPER_BULB_UVS.down());

        VertexRecorder waist = new VertexRecorder();
        PixelBoxRenderer.renderBox(
                poseStack.last(), waist.asProxy(), LINEAR_UV_MAPPER,
                7.0f, 7.0f, 7.0f, 9.0f, 9.0f, 9.0f,
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_WAIST_UVS,
                255, 255, 255, 255, 240, 0, true
        );
        assertEquals(16, waist.vertices().size(), "Waist omits top and bottom faces (4 faces = 16 vertices)");
    }

    @Test
    void testUnshadedBoxPreservesRawRgbAndAlphaAcrossAllFaces() {
        PoseStack poseStack = new PoseStack();
        VertexRecorder recorder = new VertexRecorder();

        PixelBoxRenderer.renderBox(
                poseStack.last(), recorder.asProxy(), LINEAR_UV_MAPPER,
                5.5f, 2.25f, 5.5f, 10.5f, 6.5f, 10.5f,
                PixelBoxRenderer.BoxFaceUvs.all(PixelBoxRenderer.FaceUv.full()),
                220, 72, 56, 200, 240, 0, false
        );

        List<RecordedVertex> verts = recorder.vertices();
        assertEquals(24, verts.size());
        for (RecordedVertex v : verts) {
            assertEquals(220, v.r());
            assertEquals(72, v.g());
            assertEquals(56, v.b());
            assertEquals(200, v.a());
        }
    }

    @Test
    void testWorldSpaceNormalShadingAdaptsToCeiling180AndWall270Rotations() {
        // 1. CEILING orientation: rotate 180 deg around X -> local +Y becomes world -Y (shade 0.5 -> 128),
        //    local -Y becomes world +Y (shade 1.0 -> 255), ±Z stays 0.8 (204), ±X stays 0.6 (153).
        PoseStack ceilingPose = new PoseStack();
        ceilingPose.mulPose(Axis.XP.rotationDegrees(-180.0f));
        VertexRecorder ceilingRecorder = new VertexRecorder();
        PixelBoxRenderer.renderBox(
                ceilingPose.last(), ceilingRecorder.asProxy(), LINEAR_UV_MAPPER,
                4.0f, 0.0f, 4.0f, 12.0f, 2.0f, 12.0f,
                PixelBoxRenderer.BoxFaceUvs.all(PixelBoxRenderer.FaceUv.full()),
                255, 255, 255, 255, 240, 0, true
        );
        List<RecordedVertex> ceilingVerts = ceilingRecorder.vertices();
        assertEquals(24, ceilingVerts.size());
        // Local Up (+Y) -> world -Y -> shade 0.5 (128)
        assertQuadColor(ceilingVerts, 0, 128, 128, 128, 255);
        // Local Down (-Y) -> world +Y -> shade 1.0 (255)
        assertQuadColor(ceilingVerts, 4, 255, 255, 255, 255);
        // Local North (-Z) & South (+Z) -> world ±Z -> shade 0.8 (204)
        assertQuadColor(ceilingVerts, 8, 204, 204, 204, 255);
        assertQuadColor(ceilingVerts, 12, 204, 204, 204, 255);
        // Local West (-X) & East (+X) -> world ±X -> shade 0.6 (153)
        assertQuadColor(ceilingVerts, 16, 153, 153, 153, 255);
        assertQuadColor(ceilingVerts, 20, 153, 153, 153, 255);

        // 2. WALL orientation: rotate 270 deg around X -> local +Y and -Y become world ±Z (shade 0.8 -> 204),
        //    one of local ±Z becomes world +Y (255) and the other becomes world -Y (128), ±X stays 0.6 (153).
        PoseStack wallPose = new PoseStack();
        wallPose.mulPose(Axis.XP.rotationDegrees(-270.0f));
        VertexRecorder wallRecorder = new VertexRecorder();
        PixelBoxRenderer.renderBox(
                wallPose.last(), wallRecorder.asProxy(), LINEAR_UV_MAPPER,
                4.0f, 0.0f, 4.0f, 12.0f, 2.0f, 12.0f,
                PixelBoxRenderer.BoxFaceUvs.all(PixelBoxRenderer.FaceUv.full()),
                255, 255, 255, 255, 240, 0, true
        );
        List<RecordedVertex> wallVerts = wallRecorder.vertices();
        assertEquals(24, wallVerts.size());
        // Local Up (+Y) & Down (-Y) -> world ±Z -> shade 0.8 (204)
        assertQuadColor(wallVerts, 0, 204, 204, 204, 255);
        assertQuadColor(wallVerts, 4, 204, 204, 204, 255);
        // Local North (-Z) -> world +Y (255), Local South (+Z) -> world -Y (128)
        assertQuadColor(wallVerts, 8, 255, 255, 255, 255);
        assertQuadColor(wallVerts, 12, 128, 128, 128, 255);
        // Local West (-X) & East (+X) -> world ±X -> shade 0.6 (153)
        assertQuadColor(wallVerts, 16, 153, 153, 153, 255);
        assertQuadColor(wallVerts, 20, 153, 153, 153, 255);

        // 3. Oblique 45 deg rotation around X smoothly interpolates local +Y between +Y (1.0) and ±Z (0.8) -> 0.9
        PoseStack obliquePose = new PoseStack();
        obliquePose.mulPose(Axis.XP.rotationDegrees(-45.0f));
        assertEquals(0.9f, PixelBoxRenderer.computeDirectionalShade(obliquePose.last(), 0.0f, 1.0f, 0.0f), EPSILON);
    }

    private static void assertQuadColor(
            List<RecordedVertex> verts,
            int offset,
            int r, int g, int b, int a
    ) {
        for (int i = 0; i < 4; i++) {
            RecordedVertex v = verts.get(offset + i);
            assertEquals(r, v.r());
            assertEquals(g, v.g());
            assertEquals(b, v.b());
            assertEquals(a, v.a());
        }
    }

    @Test
    void testHourglassRendererSandTextureAndPerFaceUvsMatchJsonModel() throws IOException {
        assertEquals(
                ResourceLocation.withDefaultNamespace("block/red_sand"),
                SupplementariesMechanismBlockEntityRenderer.getHourglassSandTexture(),
                "Hourglass BER must use verified opaque vanilla red_sand texture"
        );

        Path hourglassModel = resolveAssetsRoot().resolve("models/block/supplementaries/hourglass_button.json");
        assertTrue(Files.isRegularFile(hourglassModel), "Expected hourglass_button.json model");
        JsonObject model = JsonParser.parseString(Files.readString(hourglassModel, StandardCharsets.UTF_8))
                .getAsJsonObject();

        assertEquals("minecraft:block/red_sand", model.getAsJsonObject("textures").get("sand").getAsString());

        JsonArray elements = model.getAsJsonArray("elements");
        assertEquals(6, elements.size());

        // Element 0: bottom brass cap
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_BOTTOM_CAP_UVS.north(),
                elements.get(0).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("north").getAsJsonArray("uv")
        );
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_BOTTOM_CAP_UVS.up(),
                elements.get(0).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("up").getAsJsonArray("uv")
        );

        // Element 1: top brass cap
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_TOP_CAP_UVS.north(),
                elements.get(1).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("north").getAsJsonArray("uv")
        );
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_TOP_CAP_UVS.up(),
                elements.get(1).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("up").getAsJsonArray("uv")
        );

        // Element 2: lower glass bulb
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_LOWER_BULB_UVS.north(),
                elements.get(2).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("north").getAsJsonArray("uv")
        );
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_LOWER_BULB_UVS.up(),
                elements.get(2).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("up").getAsJsonArray("uv")
        );

        // Element 3: upper glass bulb
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_UPPER_BULB_UVS.north(),
                elements.get(3).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("north").getAsJsonArray("uv")
        );
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_UPPER_BULB_UVS.down(),
                elements.get(3).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("down").getAsJsonArray("uv")
        );

        // Element 4: narrow glass waist
        assertFaceUvMatchesJson(
                SupplementariesMechanismBlockEntityRenderer.HOURGLASS_WAIST_UVS.north(),
                elements.get(4).getAsJsonObject().getAsJsonObject("faces").getAsJsonObject("north").getAsJsonArray("uv")
        );
    }

    private static void assertQuadUvAndColor(
            List<RecordedVertex> verts,
            int offset,
            float u1, float v1, float u2, float v2,
            int r, int g, int b, int a
    ) {
        assertEquals(u1, verts.get(offset).u(), EPSILON);
        assertEquals(v1, verts.get(offset).v(), EPSILON);
        assertEquals(u1, verts.get(offset + 1).u(), EPSILON);
        assertEquals(v2, verts.get(offset + 1).v(), EPSILON);
        assertEquals(u2, verts.get(offset + 2).u(), EPSILON);
        assertEquals(v2, verts.get(offset + 2).v(), EPSILON);
        assertEquals(u2, verts.get(offset + 3).u(), EPSILON);
        assertEquals(v1, verts.get(offset + 3).v(), EPSILON);

        for (int i = 0; i < 4; i++) {
            RecordedVertex v = verts.get(offset + i);
            assertEquals(r, v.r());
            assertEquals(g, v.g());
            assertEquals(b, v.b());
            assertEquals(a, v.a());
        }
    }

    private static void assertFaceUvMatchesJson(PixelBoxRenderer.FaceUv uv, JsonArray jsonUv) {
        assertNotNull(uv);
        assertEquals(jsonUv.get(0).getAsFloat(), uv.u1Px(), EPSILON);
        assertEquals(jsonUv.get(1).getAsFloat(), uv.v1Px(), EPSILON);
        assertEquals(jsonUv.get(2).getAsFloat(), uv.u2Px(), EPSILON);
        assertEquals(jsonUv.get(3).getAsFloat(), uv.v2Px(), EPSILON);
    }

    private static Path resolveAssetsRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources/assets/infinitybuttons");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate assets/infinitybuttons from " + Path.of("").toAbsolutePath());
    }
}
