package net.larsmans.infinitybuttons.compat.sable;

//? if <1.21.4 {
import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.Position;
//?}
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
}
