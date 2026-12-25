package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SableCompatTest {

    @Test
    void testProjectOutOfSubLevelReturnsInputWhenSableAbsent() {
        Vec3 pos = new Vec3(12.25, 64.5, -38.75);
        Vec3 projected = SableCompat.projectOutOfSubLevel(null, pos);
        assertSame(pos, projected);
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
}
