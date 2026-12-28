package net.larsmans.infinitybuttons.compat.sable;

//? if <1.21.4 {
import dev.ryanhcode.sable.companion.ClientSubLevelAccess;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import org.joml.Matrix4f;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Vector3dc;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class SableCompatImpl {
    private SableCompatImpl() {
    }

    static Vec3 projectOutOfSubLevel(Level level, Vec3 pos) {
        //? if <1.21.4 {
        return SableCompanion.INSTANCE.projectOutOfSubLevel(level, (Position) pos);
        //?} else {
        /*return pos;
        *///?}
    }

    static double distanceWithSubLevels(Level level, Vec3 a, Vec3 b) {
        //? if <1.21.4 {
        return Math.sqrt(SableCompanion.INSTANCE.distanceSquaredWithSubLevels(level, a, b));
        //?} else {
        /*return a.distanceTo(b);
        *///?}
    }

    static SableCompat.SubLevelBlockTransform resolveSubLevelBlockTransform(
            Level level,
            BlockPos pos,
            Vec3 blockOrigin,
            float partialTick
    ) {
        //? if <1.21.4 {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, (Vec3i) pos);
        if (subLevel == null) {
            return SableCompat.SubLevelBlockTransform.translationOnly(blockOrigin);
        }
        Pose3dc pose = subLevel instanceof ClientSubLevelAccess clientSubLevel
                ? clientSubLevel.renderPose(partialTick)
                : subLevel.logicalPose();
        if (pose != null) {
            Vec3 worldOrigin = pose.transformPosition(blockOrigin);
            Matrix4f linearTransform = buildLinearTransformFromPose(pose);
            return new SableCompat.SubLevelBlockTransform(worldOrigin, linearTransform);
        }
        Vec3 projectedOrigin = SableCompanion.INSTANCE.projectOutOfSubLevel(level, (Position) blockOrigin);
        Vec3 projectedX = SableCompanion.INSTANCE.projectOutOfSubLevel(
                level, (Position) blockOrigin.add(1.0d, 0.0d, 0.0d)
        );
        Vec3 projectedY = SableCompanion.INSTANCE.projectOutOfSubLevel(
                level, (Position) blockOrigin.add(0.0d, 1.0d, 0.0d)
        );
        Vec3 projectedZ = SableCompanion.INSTANCE.projectOutOfSubLevel(
                level, (Position) blockOrigin.add(0.0d, 0.0d, 1.0d)
        );
        Matrix4f linearTransform = SableCompat.buildAffineMatrixFromProjectedBasis(
                Vec3.ZERO,
                projectedX.subtract(projectedOrigin),
                projectedY.subtract(projectedOrigin),
                projectedZ.subtract(projectedOrigin)
        );
        return new SableCompat.SubLevelBlockTransform(projectedOrigin, linearTransform);
        //?} else {
        /*return SableCompat.SubLevelBlockTransform.translationOnly(blockOrigin);
        *///?}
    }

    //? if <1.21.4 {
    private static Matrix4f buildLinearTransformFromPose(Pose3dc pose) {
        Matrix4f matrix = new Matrix4f();
        Quaterniondc orientation = pose.orientation();
        if (orientation != null) {
            matrix.rotate(new Quaternionf(
                    (float) orientation.x(),
                    (float) orientation.y(),
                    (float) orientation.z(),
                    (float) orientation.w()
            ));
        }
        Vector3dc scale = pose.scale();
        if (scale != null && (scale.x() != 1.0d || scale.y() != 1.0d || scale.z() != 1.0d)) {
            matrix.scale((float) scale.x(), (float) scale.y(), (float) scale.z());
        }
        return matrix;
    }
    //?}
}
