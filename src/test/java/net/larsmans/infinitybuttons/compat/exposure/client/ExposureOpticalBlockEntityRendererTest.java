package net.larsmans.infinitybuttons.compat.exposure.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExposureOpticalBlockEntityRendererTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testApplyFaceAndFacingTransformProjectsOutwardForAllFacesAndFacings() {
        Direction[] horizontals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

        for (Direction facing : horizontals) {
            Vector3f floorOutward = transformOutwardNormal(AttachFace.FLOOR, facing);
            assertEquals(0.0f, floorOutward.x, EPSILON);
            assertEquals(1.0f, floorOutward.y, EPSILON);
            assertEquals(0.0f, floorOutward.z, EPSILON);

            Vector3f ceilingOutward = transformOutwardNormal(AttachFace.CEILING, facing);
            assertEquals(0.0f, ceilingOutward.x, EPSILON);
            assertEquals(-1.0f, ceilingOutward.y, EPSILON);
            assertEquals(0.0f, ceilingOutward.z, EPSILON);

            Vector3f wallOutward = transformOutwardNormal(AttachFace.WALL, facing);
            assertEquals(facing.getStepX(), wallOutward.x, EPSILON,
                    "WALL facing " + facing + " must project outward along +facing");
            assertEquals(0.0f, wallOutward.y, EPSILON);
            assertEquals(facing.getStepZ(), wallOutward.z, EPSILON,
                    "WALL facing " + facing + " must project outward along +facing");
        }
    }

    private static Vector3f transformOutwardNormal(AttachFace face, Direction facing) {
        PoseStack poseStack = new PoseStack();
        ExposureOpticalBlockEntityRenderer.applyFaceAndFacingTransform(poseStack, face, facing);
        return poseStack.last().normal().transform(new Vector3f(0.0f, 1.0f, 0.0f));
    }
}
