package net.larsmans.infinitybuttons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.larsmans.infinitybuttons.compat.aether.client.AetherCelestialBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.anotherfurniture.client.AnotherFurnitureMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.bop.client.BopFantasyBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.deeperdarker.client.DeeperDarkerBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.exposure.client.ExposureOpticalBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.farmersdelight.client.FarmersDelightKitchenBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.supplementaries.client.SupplementariesMechanismBlockEntityRenderer;
import net.larsmans.infinitybuttons.compat.waystones.client.WaystonesRunicBlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class AbstractCompatBlockEntityRendererTest {

    private static final float EPSILON = 1.0e-4f;

    private static final Direction[] HORIZONTALS = {
        Direction.NORTH,
        Direction.EAST,
        Direction.SOUTH,
        Direction.WEST
    };

    private static final List<Class<?>> ALL_EIGHT_COMPAT_RENDERERS = List.of(
            AetherCelestialBlockEntityRenderer.class,
            AnotherFurnitureMechanismBlockEntityRenderer.class,
            BopFantasyBlockEntityRenderer.class,
            DeeperDarkerBlockEntityRenderer.class,
            ExposureOpticalBlockEntityRenderer.class,
            FarmersDelightKitchenBlockEntityRenderer.class,
            SupplementariesMechanismBlockEntityRenderer.class,
            WaystonesRunicBlockEntityRenderer.class
    );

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
    void testAllEightCompatRenderersInheritSharedTransformContractWithoutShadowing() throws NoSuchMethodException {
        assertEquals(8, ALL_EIGHT_COMPAT_RENDERERS.size());
        for (Class<?> rendererClass : ALL_EIGHT_COMPAT_RENDERERS) {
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
