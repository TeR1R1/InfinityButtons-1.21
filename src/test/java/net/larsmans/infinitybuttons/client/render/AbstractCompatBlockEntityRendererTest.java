package net.larsmans.infinitybuttons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.CompatDiscoveryHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbstractCompatBlockEntityRendererTest {

    private static final float EPSILON = 1.0e-4f;

    private static final Direction[] HORIZONTALS = {
        Direction.NORTH,
        Direction.EAST,
        Direction.SOUTH,
        Direction.WEST
    };

    @Test
    void testFacingToYRotCoversAllDirections() {
        assertEquals(0.0f, AbstractCompatBlockEntityRenderer.facingToYRot(Direction.NORTH), EPSILON);
        assertEquals(-90.0f, AbstractCompatBlockEntityRenderer.facingToYRot(Direction.EAST), EPSILON);
        assertEquals(180.0f, AbstractCompatBlockEntityRenderer.facingToYRot(Direction.SOUTH), EPSILON);
        assertEquals(90.0f, AbstractCompatBlockEntityRenderer.facingToYRot(Direction.WEST), EPSILON);
        assertEquals(0.0f, AbstractCompatBlockEntityRenderer.facingToYRot(Direction.UP), EPSILON);
        assertEquals(0.0f, AbstractCompatBlockEntityRenderer.facingToYRot(Direction.DOWN), EPSILON);
    }

    @Test
    void testApplyFaceAndFacingTransformAcrossAllTwelveFaceFacingCombinations() {
        for (AttachFace face : AttachFace.values()) {
            for (Direction facing : HORIZONTALS) {
                PoseStack poseStack = new PoseStack();
                AbstractCompatBlockEntityRenderer.applyFaceAndFacingTransform(poseStack, face, facing);

                // Block center (0.5, 0.5, 0.5) must remain invariant under all rotations
                Vector4f center = transformPoint(poseStack.last().pose(), 0.5f, 0.5f, 0.5f);
                assertEquals(0.5f, center.x, EPSILON, face + "/" + facing + " center X");
                assertEquals(0.5f, center.y, EPSILON, face + "/" + facing + " center Y");
                assertEquals(0.5f, center.z, EPSILON, face + "/" + facing + " center Z");

                // Outward normal (0, 1, 0) must project along surface outward direction
                Vector3f normal = poseStack.last().normal().transform(new Vector3f(0.0f, 1.0f, 0.0f));
                Vector3f expectedNormal = expectedOutwardNormal(face, facing);
                assertEquals(expectedNormal.x, normal.x, EPSILON, face + "/" + facing + " normal X");
                assertEquals(expectedNormal.y, normal.y, EPSILON, face + "/" + facing + " normal Y");
                assertEquals(expectedNormal.z, normal.z, EPSILON, face + "/" + facing + " normal Z");

                // Local forward (0, 0, -1) must match expected forward basis vector
                Vector3f forward = poseStack.last().normal().transform(new Vector3f(0.0f, 0.0f, -1.0f));
                Vector3f expectedForward = expectedForwardVector(face, facing);
                assertEquals(expectedForward.x, forward.x, EPSILON, face + "/" + facing + " forward X");
                assertEquals(expectedForward.y, forward.y, EPSILON, face + "/" + facing + " forward Y");
                assertEquals(expectedForward.z, forward.z, EPSILON, face + "/" + facing + " forward Z");

                // Local right (1, 0, 0) must match expected right basis vector without mirroring
                Vector3f right = poseStack.last().normal().transform(new Vector3f(1.0f, 0.0f, 0.0f));
                Vector3f expectedRight = expectedRightVector(face, facing);
                assertEquals(expectedRight.x, right.x, EPSILON, face + "/" + facing + " right X");
                assertEquals(expectedRight.y, right.y, EPSILON, face + "/" + facing + " right Y");
                assertEquals(expectedRight.z, right.z, EPSILON, face + "/" + facing + " right Z");

                // Local +Z (0, 0, 1) must match the opposite of local forward (-Z)
                Vector3f plusZ = poseStack.last().normal().transform(new Vector3f(0.0f, 0.0f, 1.0f));
                assertEquals(-expectedForward.x, plusZ.x, EPSILON, face + "/" + facing + " +Z X");
                assertEquals(-expectedForward.y, plusZ.y, EPSILON, face + "/" + facing + " +Z Y");
                assertEquals(-expectedForward.z, plusZ.z, EPSILON, face + "/" + facing + " +Z Z");

                // Orthonormality and right-handedness of (+X, +Y, +Z) basis: right x normal == +Z
                assertEquals(1.0f, right.length(), EPSILON, face + "/" + facing + " +X unit length");
                assertEquals(1.0f, normal.length(), EPSILON, face + "/" + facing + " +Y unit length");
                assertEquals(1.0f, plusZ.length(), EPSILON, face + "/" + facing + " +Z unit length");
                assertEquals(0.0f, right.dot(normal), EPSILON, face + "/" + facing + " +X dot +Y");
                assertEquals(0.0f, right.dot(plusZ), EPSILON, face + "/" + facing + " +X dot +Z");
                assertEquals(0.0f, normal.dot(plusZ), EPSILON, face + "/" + facing + " +Y dot +Z");
                Vector3f crossRightNormal = new Vector3f(right).cross(normal);
                assertEquals(plusZ.x, crossRightNormal.x, EPSILON, face + "/" + facing + " (+X x +Y).x == +Z.x");
                assertEquals(plusZ.y, crossRightNormal.y, EPSILON, face + "/" + facing + " (+X x +Y).y == +Z.y");
                assertEquals(plusZ.z, crossRightNormal.z, EPSILON, face + "/" + facing + " (+X x +Y).z == +Z.z");

                // Transform must be a proper right-handed rotation (determinant = +1)
                assertEquals(1.0f, poseStack.last().normal().determinant(), EPSILON,
                        face + "/" + facing + " rotation determinant");

                // Transform matrix must match static blockstate JSON (x, y) rotation element-wise
                Matrix4f expectedMatrix = expectedBlockstateMatrix(face, facing);
                Matrix4f actualMatrix = poseStack.last().pose();
                for (int col = 0; col < 4; col++) {
                    for (int row = 0; row < 4; row++) {
                        assertEquals(
                                expectedMatrix.get(col, row),
                                actualMatrix.get(col, row),
                                EPSILON,
                                face + "/" + facing + " matrix[" + col + "," + row + "]"
                        );
                    }
                }

                // Local mounting base center (0.5, 0.0, 0.5) must land on the mounting face center
                Vector4f basePoint = transformPoint(poseStack.last().pose(), 0.5f, 0.0f, 0.5f);
                Vector3f expectedBase = expectedBaseCenter(face, facing);
                assertEquals(expectedBase.x, basePoint.x, EPSILON, face + "/" + facing + " base X");
                assertEquals(expectedBase.y, basePoint.y, EPSILON, face + "/" + facing + " base Y");
                assertEquals(expectedBase.z, basePoint.z, EPSILON, face + "/" + facing + " base Z");

                // Local raised cap point (0.5, 0.25, 0.5) must displace by +0.25 along outward normal from base
                Vector4f capPoint = transformPoint(poseStack.last().pose(), 0.5f, 0.25f, 0.5f);
                assertEquals(expectedBase.x + expectedNormal.x * 0.25f, capPoint.x, EPSILON,
                        face + "/" + facing + " cap X");
                assertEquals(expectedBase.y + expectedNormal.y * 0.25f, capPoint.y, EPSILON,
                        face + "/" + facing + " cap Y");
                assertEquals(expectedBase.z + expectedNormal.z * 0.25f, capPoint.z, EPSILON,
                        face + "/" + facing + " cap Z");
            }
        }
    }

    @Test
    void testAllCompatRenderersInheritSharedTransformContractWithoutShadowing()
            throws NoSuchMethodException, IOException, ClassNotFoundException {
        List<Class<?>> compatRenderers = CompatDiscoveryHelper.discoverCompatBlockEntityRenderers();
        assertTrue(
                compatRenderers.size() >= CompatDiscoveryHelper.MIN_COMPAT_BER_COUNT,
                "Expected at least " + CompatDiscoveryHelper.MIN_COMPAT_BER_COUNT
                        + " compat BERs, discovered " + compatRenderers.size()
        );
        for (Class<?> rendererClass : compatRenderers) {
            assertSame(
                    AbstractCompatBlockEntityRenderer.class,
                    rendererClass.getSuperclass(),
                    rendererClass.getSimpleName() + " must directly extend AbstractCompatBlockEntityRenderer"
            );

            Method transformMethod = rendererClass.getMethod(
                    "applyFaceAndFacingTransform",
                    PoseStack.class,
                    AttachFace.class,
                    Direction.class
            );
            assertSame(
                    AbstractCompatBlockEntityRenderer.class,
                    transformMethod.getDeclaringClass(),
                    rendererClass.getSimpleName() + " must inherit applyFaceAndFacingTransform without shadowing"
            );

            Method yRotMethod = rendererClass.getMethod("facingToYRot", Direction.class);
            assertSame(
                    AbstractCompatBlockEntityRenderer.class,
                    yRotMethod.getDeclaringClass(),
                    rendererClass.getSimpleName() + " must inherit facingToYRot without shadowing"
            );
        }
    }

    private static Vector4f transformPoint(Matrix4f matrix, float x, float y, float z) {
        return matrix.transform(new Vector4f(x, y, z, 1.0f));
    }

    private static Vector3f expectedOutwardNormal(AttachFace face, Direction facing) {
        return switch (face) {
            case FLOOR -> new Vector3f(0.0f, 1.0f, 0.0f);
            case CEILING -> new Vector3f(0.0f, -1.0f, 0.0f);
            case WALL -> new Vector3f(facing.getStepX(), 0.0f, facing.getStepZ());
        };
    }

    private static Vector3f expectedForwardVector(AttachFace face, Direction facing) {
        return switch (face) {
            case FLOOR, CEILING -> new Vector3f(facing.getStepX(), 0.0f, facing.getStepZ());
            case WALL -> new Vector3f(0.0f, -1.0f, 0.0f);
        };
    }

    private static Vector3f expectedRightVector(AttachFace face, Direction facing) {
        Direction horizontalRight = face == AttachFace.CEILING
                ? facing.getCounterClockWise()
                : facing.getClockWise();
        return new Vector3f(horizontalRight.getStepX(), 0.0f, horizontalRight.getStepZ());
    }

    private static Matrix4f expectedBlockstateMatrix(AttachFace face, Direction facing) {
        int xDegrees = switch (face) {
            case FLOOR -> 0;
            case CEILING -> 180;
            case WALL -> 90;
        };
        int yDegrees = switch (face) {
            case FLOOR, WALL -> switch (facing) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            case CEILING -> switch (facing) {
                case NORTH -> 180;
                case EAST -> 270;
                case WEST -> 90;
                default -> 0;
            };
        };
        PoseStack expected = new PoseStack();
        expected.translate(0.5f, 0.5f, 0.5f);
        if (yDegrees != 0) {
            expected.mulPose(Axis.YP.rotationDegrees(-yDegrees));
        }
        if (xDegrees != 0) {
            expected.mulPose(Axis.XP.rotationDegrees(-xDegrees));
        }
        expected.translate(-0.5f, -0.5f, -0.5f);
        return new Matrix4f(expected.last().pose());
    }

    private static Vector3f expectedBaseCenter(AttachFace face, Direction facing) {
        return switch (face) {
            case FLOOR -> new Vector3f(0.5f, 0.0f, 0.5f);
            case CEILING -> new Vector3f(0.5f, 1.0f, 0.5f);
            case WALL -> switch (facing) {
                case NORTH -> new Vector3f(0.5f, 0.5f, 1.0f);
                case SOUTH -> new Vector3f(0.5f, 0.5f, 0.0f);
                case WEST -> new Vector3f(1.0f, 0.5f, 0.5f);
                case EAST -> new Vector3f(0.0f, 0.5f, 0.5f);
                default -> new Vector3f(0.5f, 0.5f, 0.5f);
            };
        };
    }
}
