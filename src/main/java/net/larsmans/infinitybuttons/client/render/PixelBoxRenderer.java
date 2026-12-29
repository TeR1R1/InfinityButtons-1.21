package net.larsmans.infinitybuttons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;

/**
 * Pure-vanilla stateless utility for emitting pixel-coordinate voxel boxes and horizontal planes
 * into a Blaze3D {@link VertexConsumer}. Directional face shading uses uniform
 * {@code Math.round(channel * shade)} rounding across all callers.
 */
public final class PixelBoxRenderer {

    private static final float PX = 1.0f / 16.0f;

    public static final float SHADE_UP = 1.0f;
    public static final float SHADE_DOWN = 0.5f;
    public static final float SHADE_NORTH_SOUTH = 0.8f;
    public static final float SHADE_EAST_WEST = 0.6f;

    /**
     * Pixel-space UV rectangle {@code [u1Px, v1Px] -> [u2Px, v2Px]} within a 16x16 texture sprite.
     */
    public record FaceUv(float u1Px, float v1Px, float u2Px, float v2Px) {

        private static final FaceUv FULL = new FaceUv(0.0f, 0.0f, 16.0f, 16.0f);

        public static FaceUv full() {
            return FULL;
        }
    }

    /**
     * Per-face UV configuration for a 6-sided voxel box. Any {@code null} face is omitted from emission.
     */
    public record BoxFaceUvs(
            @Nullable FaceUv up,
            @Nullable FaceUv down,
            @Nullable FaceUv north,
            @Nullable FaceUv south,
            @Nullable FaceUv west,
            @Nullable FaceUv east
    ) {

        public static BoxFaceUvs all(FaceUv uv) {
            return new BoxFaceUvs(uv, uv, uv, uv, uv, uv);
        }

        public static BoxFaceUvs sidesAndCaps(
                FaceUv sideUv,
                @Nullable FaceUv upUv,
                @Nullable FaceUv downUv
        ) {
            return new BoxFaceUvs(upUv, downUv, sideUv, sideUv, sideUv, sideUv);
        }

        public static BoxFaceUvs sidesOnly(FaceUv sideUv) {
            return new BoxFaceUvs(null, null, sideUv, sideUv, sideUv, sideUv);
        }

        public static BoxFaceUvs of(
                @Nullable FaceUv up,
                @Nullable FaceUv down,
                @Nullable FaceUv north,
                @Nullable FaceUv south,
                @Nullable FaceUv west,
                @Nullable FaceUv east
        ) {
            return new BoxFaceUvs(up, down, north, south, west, east);
        }
    }

    /**
     * Maps pixel-space UV coordinates {@code [0..16]} to normalized atlas coordinates.
     */
    public interface UvMapper {
        float getU(float uPx);

        float getV(float vPx);

        static UvMapper forSprite(TextureAtlasSprite sprite) {
            return new UvMapper() {
                @Override
                public float getU(float uPx) {
                    return sprite.getU(uPx * PX);
                }

                @Override
                public float getV(float vPx) {
                    return sprite.getV(vPx * PX);
                }
            };
        }
    }

    private PixelBoxRenderer() {
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            BoxFaceUvs faceUvs,
            int packedLight,
            int packedOverlay
    ) {
        renderBox(poseStack.last(), consumer, sprite,
                x1Px, y1Px, z1Px, x2Px, y2Px, z2Px,
                faceUvs, 255, 255, 255, 255,
                packedLight, packedOverlay, true);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            BoxFaceUvs faceUvs,
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay,
            boolean shadeFaces
    ) {
        renderBox(pose, consumer, UvMapper.forSprite(sprite),
                x1Px, y1Px, z1Px, x2Px, y2Px, z2Px,
                faceUvs, r, g, b, a,
                packedLight, packedOverlay, shadeFaces);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            UvMapper uvMapper,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            BoxFaceUvs faceUvs,
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay,
            boolean shadeFaces
    ) {
        float x1 = x1Px * PX;
        float y1 = y1Px * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float y2 = y2Px * PX;
        float z2 = z2Px * PX;

        if (faceUvs.up() != null) {
            FaceUv uv = faceUvs.up();
            float shade = shadeFaces ? computeDirectionalShade(pose, 0.0f, 1.0f, 0.0f) : 1.0f;
            emitQuad(pose, consumer, uvMapper, uv.u1Px(), uv.v1Px(), uv.u2Px(), uv.v2Px(),
                    x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                    0.0f, 1.0f, 0.0f, r, g, b, a, shade, packedLight, packedOverlay);
        }
        if (faceUvs.down() != null) {
            FaceUv uv = faceUvs.down();
            float shade = shadeFaces ? computeDirectionalShade(pose, 0.0f, -1.0f, 0.0f) : 1.0f;
            emitQuad(pose, consumer, uvMapper, uv.u1Px(), uv.v1Px(), uv.u2Px(), uv.v2Px(),
                    x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                    0.0f, -1.0f, 0.0f, r, g, b, a, shade, packedLight, packedOverlay);
        }
        if (faceUvs.north() != null) {
            FaceUv uv = faceUvs.north();
            float shade = shadeFaces ? computeDirectionalShade(pose, 0.0f, 0.0f, -1.0f) : 1.0f;
            emitQuad(pose, consumer, uvMapper, uv.u1Px(), uv.v1Px(), uv.u2Px(), uv.v2Px(),
                    x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                    0.0f, 0.0f, -1.0f, r, g, b, a, shade, packedLight, packedOverlay);
        }
        if (faceUvs.south() != null) {
            FaceUv uv = faceUvs.south();
            float shade = shadeFaces ? computeDirectionalShade(pose, 0.0f, 0.0f, 1.0f) : 1.0f;
            emitQuad(pose, consumer, uvMapper, uv.u1Px(), uv.v1Px(), uv.u2Px(), uv.v2Px(),
                    x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                    0.0f, 0.0f, 1.0f, r, g, b, a, shade, packedLight, packedOverlay);
        }
        if (faceUvs.west() != null) {
            FaceUv uv = faceUvs.west();
            float shade = shadeFaces ? computeDirectionalShade(pose, -1.0f, 0.0f, 0.0f) : 1.0f;
            emitQuad(pose, consumer, uvMapper, uv.u1Px(), uv.v1Px(), uv.u2Px(), uv.v2Px(),
                    x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                    -1.0f, 0.0f, 0.0f, r, g, b, a, shade, packedLight, packedOverlay);
        }
        if (faceUvs.east() != null) {
            FaceUv uv = faceUvs.east();
            float shade = shadeFaces ? computeDirectionalShade(pose, 1.0f, 0.0f, 0.0f) : 1.0f;
            emitQuad(pose, consumer, uvMapper, uv.u1Px(), uv.v1Px(), uv.u2Px(), uv.v2Px(),
                    x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1,
                    1.0f, 0.0f, 0.0f, r, g, b, a, shade, packedLight, packedOverlay);
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            TextureAtlasSprite upSprite, float upU1, float upV1, float upU2, float upV2,
            TextureAtlasSprite downSprite, float dnU1, float dnV1, float dnU2, float dnV2,
            TextureAtlasSprite northSprite, float nU1, float nV1, float nU2, float nV2,
            TextureAtlasSprite southSprite, float sU1, float sV1, float sU2, float sV2,
            TextureAtlasSprite westSprite, float wU1, float wV1, float wU2, float wV2,
            TextureAtlasSprite eastSprite, float eU1, float eV1, float eU2, float eV2,
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay,
            boolean shadeFaces
    ) {
        float x1 = x1Px * PX;
        float y1 = y1Px * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float y2 = y2Px * PX;
        float z2 = z2Px * PX;
        PoseStack.Pose pose = poseStack.last();

        // Up (+Y)
        emitQuad(pose, consumer, upSprite, upU1, upV1, upU2, upV2,
                x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                0, 1, 0, r, g, b, a, shadeFaces ? computeDirectionalShade(pose, 0, 1, 0) : 1.0f,
                packedLight, packedOverlay);
        // Down (-Y)
        emitQuad(pose, consumer, downSprite, dnU1, dnV1, dnU2, dnV2,
                x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                0, -1, 0, r, g, b, a, shadeFaces ? computeDirectionalShade(pose, 0, -1, 0) : 1.0f,
                packedLight, packedOverlay);
        // North (-Z)
        emitQuad(pose, consumer, northSprite, nU1, nV1, nU2, nV2,
                x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                0, 0, -1, r, g, b, a, shadeFaces ? computeDirectionalShade(pose, 0, 0, -1) : 1.0f,
                packedLight, packedOverlay);
        // South (+Z)
        emitQuad(pose, consumer, southSprite, sU1, sV1, sU2, sV2,
                x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                0, 0, 1, r, g, b, a, shadeFaces ? computeDirectionalShade(pose, 0, 0, 1) : 1.0f,
                packedLight, packedOverlay);
        // West (-X)
        emitQuad(pose, consumer, westSprite, wU1, wV1, wU2, wV2,
                x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                -1, 0, 0, r, g, b, a, shadeFaces ? computeDirectionalShade(pose, -1, 0, 0) : 1.0f,
                packedLight, packedOverlay);
        // East (+X)
        emitQuad(pose, consumer, eastSprite, eU1, eV1, eU2, eV2,
                x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1,
                1, 0, 0, r, g, b, a, shadeFaces ? computeDirectionalShade(pose, 1, 0, 0) : 1.0f,
                packedLight, packedOverlay);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderBox(
            PoseStack poseStack,
            VertexConsumer consumer,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            TextureAtlasSprite upSprite, float upU1, float upV1, float upU2, float upV2,
            TextureAtlasSprite downSprite, float dnU1, float dnV1, float dnU2, float dnV2,
            TextureAtlasSprite northSprite, float nU1, float nV1, float nU2, float nV2,
            TextureAtlasSprite southSprite, float sU1, float sV1, float sU2, float sV2,
            TextureAtlasSprite westSprite, float wU1, float wV1, float wU2, float wV2,
            TextureAtlasSprite eastSprite, float eU1, float eV1, float eU2, float eV2,
            int packedLight,
            int packedOverlay
    ) {
        renderBox(poseStack, consumer,
                x1Px, y1Px, z1Px, x2Px, y2Px, z2Px,
                upSprite, upU1, upV1, upU2, upV2,
                downSprite, dnU1, dnV1, dnU2, dnV2,
                northSprite, nU1, nV1, nU2, nV2,
                southSprite, sU1, sV1, sU2, sV2,
                westSprite, wU1, wV1, wU2, wV2,
                eastSprite, eU1, eV1, eU2, eV2,
                255, 255, 255, 255,
                packedLight, packedOverlay, true);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderBox(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px, float y1Px, float z1Px,
            float x2Px, float y2Px, float z2Px,
            float u1Px, float v1Px, float u2Px, float v2Px,
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay,
            boolean renderTop,
            boolean renderBottom
    ) {
        float x1 = x1Px * PX;
        float y1 = y1Px * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float y2 = y2Px * PX;
        float z2 = z2Px * PX;

        // North (-Z)
        emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1,
                0.0f, 0.0f, -1.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);
        // South (+Z)
        emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2,
                0.0f, 0.0f, 1.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);
        // West (-X)
        emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2,
                -1.0f, 0.0f, 0.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);
        // East (+X)
        emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1,
                1.0f, 0.0f, 0.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);

        if (renderTop) {
            // Up (+Y)
            emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                    x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1,
                    0.0f, 1.0f, 0.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);
        }

        if (renderBottom) {
            // Down (-Y)
            emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                    x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2,
                    0.0f, -1.0f, 0.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);
        }
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    public static void renderHorizontalPlane(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float x1Px, float yPx, float z1Px,
            float x2Px, float z2Px,
            float u1Px, float v1Px, float u2Px, float v2Px,
            int r, int g, int b, int a,
            int packedLight,
            int packedOverlay
    ) {
        float x1 = x1Px * PX;
        float y = yPx * PX;
        float z1 = z1Px * PX;
        float x2 = x2Px * PX;
        float z2 = z2Px * PX;

        emitQuad(pose, consumer, sprite, u1Px, v1Px, u2Px, v2Px,
                x1, y, z1, x1, y, z2, x2, y, z2, x2, y, z1,
                0.0f, 1.0f, 0.0f, r, g, b, a, 1.0f, packedLight, packedOverlay);
    }

    /**
     * Transforms a local face normal into world space via {@link PoseStack.Pose#normal()} and computes
     * smooth vanilla directional shading ({@code +Y = 1.0}, {@code -Y = 0.5}, {@code ±Z = 0.8}, {@code ±X = 0.6})
     * with zero heap allocations.
     */
    public static float computeDirectionalShade(PoseStack.Pose pose, float nx, float ny, float nz) {
        Matrix3f normalMatrix = pose.normal();
        float wx = normalMatrix.m00() * nx + normalMatrix.m10() * ny + normalMatrix.m20() * nz;
        float wy = normalMatrix.m01() * nx + normalMatrix.m11() * ny + normalMatrix.m21() * nz;
        float wz = normalMatrix.m02() * nx + normalMatrix.m12() * ny + normalMatrix.m22() * nz;
        float lenSq = wx * wx + wy * wy + wz * wz;
        if (lenSq <= 1.0e-12f) {
            return SHADE_UP;
        }
        float invLen = (float) (1.0d / Math.sqrt(lenSq));
        wx *= invLen;
        wy *= invLen;
        wz *= invLen;
        float yShade = wy >= 0.0f ? SHADE_UP : SHADE_DOWN;
        return (wx * wx) * SHADE_EAST_WEST
                + (wy * wy) * yShade
                + (wz * wz) * SHADE_NORTH_SOUTH;
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            TextureAtlasSprite sprite,
            float u1Px, float v1Px, float u2Px, float v2Px,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float nx, float ny, float nz,
            int r, int g, int b, int a,
            float shade,
            int packedLight,
            int packedOverlay
    ) {
        emitQuad(pose, consumer, UvMapper.forSprite(sprite), u1Px, v1Px, u2Px, v2Px,
                x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4,
                nx, ny, nz, r, g, b, a, shade, packedLight, packedOverlay);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static void emitQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            UvMapper uvMapper,
            float u1Px, float v1Px, float u2Px, float v2Px,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float nx, float ny, float nz,
            int r, int g, int b, int a,
            float shade,
            int packedLight,
            int packedOverlay
    ) {
        float u1 = uvMapper.getU(u1Px);
        float v1 = uvMapper.getV(v1Px);
        float u2 = uvMapper.getU(u2Px);
        float v2 = uvMapper.getV(v2Px);
        int cr = Math.round(r * shade);
        int cg = Math.round(g * shade);
        int cb = Math.round(b * shade);

        consumer.addVertex(pose, x1, y1, z1).setColor(cr, cg, cb, a).setUv(u1, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(cr, cg, cb, a).setUv(u1, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x3, y3, z3).setColor(cr, cg, cb, a).setUv(u2, v2)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x4, y4, z4).setColor(cr, cg, cb, a).setUv(u2, v1)
                .setOverlay(packedOverlay).setLight(packedLight).setNormal(pose, nx, ny, nz);
    }
}
