package net.larsmans.infinitybuttons.block.custom.button;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class LargeButtonShapeTest {

    private static final double PX = 1.0d / 16.0d;
    private static final double EPSILON = 1.0e-9;

    @Test
    void testOutlineShapeCoversAll24StatesWithOnePixelPressIndentation() {
        WoodenButton largeButton = TestBlockFactory.constructTestBlock(
                () -> new WoodenButton(TestBlockFactory.testBlockProperties("test_large_button_shape"), true)
        );

        int testedStates = 0;
        for (AttachFace face : AttachFace.values()) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressedState = largeButton.defaultBlockState()
                        .setValue(AbstractButton.FACE, face)
                        .setValue(AbstractButton.FACING, facing)
                        .setValue(AbstractButton.PRESSED, false);
                BlockState pressedState = unpressedState.setValue(AbstractButton.PRESSED, true);

                VoxelShape unpressedShape = LargeButtonShape.outlineShape(unpressedState);
                VoxelShape pressedShape = LargeButtonShape.outlineShape(pressedState);

                assertFalse(unpressedShape.isEmpty(),
                        () -> "Unpressed shape must not be empty for face=" + face + ", facing=" + facing);
                assertFalse(pressedShape.isEmpty(),
                        () -> "Pressed shape must not be empty for face=" + face + ", facing=" + facing);

                AABB unpressedBounds = unpressedShape.bounds();
                AABB pressedBounds = pressedShape.bounds();

                assertExpectedBounds(face, facing, false, unpressedBounds);
                assertExpectedBounds(face, facing, true, pressedBounds);
                assertOnePixelIndentation(face, facing, unpressedBounds, pressedBounds);
                testedStates += 2;
            }
        }

        assertEquals(24, testedStates, "Must verify all 3 AttachFace x 4 horizontal Direction x 2 PRESSED states");
    }

    private static void assertExpectedBounds(AttachFace face, Direction facing, boolean pressed, AABB bounds) {
        String ctx = "face=" + face + ", facing=" + facing + ", pressed=" + pressed;
        switch (face) {
            case FLOOR -> assertBounds(bounds, 4, 0, 4, 12, pressed ? 1 : 2, 12, ctx);
            case CEILING -> assertBounds(bounds, 4, pressed ? 15 : 14, 4, 12, 16, 12, ctx);
            case WALL -> {
                switch (facing) {
                    case NORTH -> assertBounds(bounds, 4, 4, pressed ? 15 : 14, 12, 12, 16, ctx);
                    case SOUTH -> assertBounds(bounds, 4, 4, 0, 12, 12, pressed ? 1 : 2, ctx);
                    case EAST -> assertBounds(bounds, 0, 4, 4, pressed ? 1 : 2, 12, 12, ctx);
                    case WEST -> assertBounds(bounds, pressed ? 15 : 14, 4, 4, 16, 12, 12, ctx);
                    default -> throw new AssertionError("Unexpected horizontal direction: " + facing);
                }
            }
        }
    }

    private static void assertOnePixelIndentation(AttachFace face, Direction facing, AABB unpressed, AABB pressed) {
        String ctx = "face=" + face + ", facing=" + facing;
        switch (face) {
            case FLOOR -> {
                assertEquals(unpressed.minY, pressed.minY, EPSILON, ctx + " floor base must stay anchored");
                assertEquals(PX, unpressed.maxY - pressed.maxY, EPSILON, ctx + " floor button must indent by 1px");
            }
            case CEILING -> {
                assertEquals(unpressed.maxY, pressed.maxY, EPSILON, ctx + " ceiling base must stay anchored");
                assertEquals(PX, pressed.minY - unpressed.minY, EPSILON, ctx + " ceiling button must indent by 1px");
            }
            case WALL -> {
                switch (facing) {
                    case NORTH -> {
                        assertEquals(unpressed.maxZ, pressed.maxZ, EPSILON, ctx + " north wall base must stay anchored");
                        assertEquals(PX, pressed.minZ - unpressed.minZ, EPSILON, ctx + " north wall button must indent by 1px");
                    }
                    case SOUTH -> {
                        assertEquals(unpressed.minZ, pressed.minZ, EPSILON, ctx + " south wall base must stay anchored");
                        assertEquals(PX, unpressed.maxZ - pressed.maxZ, EPSILON, ctx + " south wall button must indent by 1px");
                    }
                    case EAST -> {
                        assertEquals(unpressed.minX, pressed.minX, EPSILON, ctx + " east wall base must stay anchored");
                        assertEquals(PX, unpressed.maxX - pressed.maxX, EPSILON, ctx + " east wall button must indent by 1px");
                    }
                    case WEST -> {
                        assertEquals(unpressed.maxX, pressed.maxX, EPSILON, ctx + " west wall base must stay anchored");
                        assertEquals(PX, pressed.minX - unpressed.minX, EPSILON, ctx + " west wall button must indent by 1px");
                    }
                    default -> throw new AssertionError("Unexpected horizontal direction: " + facing);
                }
            }
        }
    }

    private static void assertBounds(
            AABB actual,
            int minX,
            int minY,
            int minZ,
            int maxX,
            int maxY,
            int maxZ,
            String context
    ) {
        assertEquals(minX * PX, actual.minX, EPSILON, context + " minX");
        assertEquals(minY * PX, actual.minY, EPSILON, context + " minY");
        assertEquals(minZ * PX, actual.minZ, EPSILON, context + " minZ");
        assertEquals(maxX * PX, actual.maxX, EPSILON, context + " maxX");
        assertEquals(maxY * PX, actual.maxY, EPSILON, context + " maxY");
        assertEquals(maxZ * PX, actual.maxZ, EPSILON, context + " maxZ");
    }
}
