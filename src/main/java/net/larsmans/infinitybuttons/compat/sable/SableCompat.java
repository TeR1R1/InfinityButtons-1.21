package net.larsmans.infinitybuttons.compat.sable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

public final class SableCompat {
    private static final String SABLE_MOD_ID = "sable";

    private SableCompat() {
    }

    private static boolean isSableLoaded() {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(SABLE_MOD_ID);
    }

    public static Vec3 projectOutOfSubLevel(Level level, Vec3 pos) {
        if (level != null && isSableLoaded()) {
            return SableCompatImpl.projectOutOfSubLevel(level, pos);
        }
        return pos;
    }

    public static Vec3 projectBlockPos(Level level, BlockPos pos) {
        return projectOutOfSubLevel(level, Vec3.atCenterOf(pos));
    }

    public static double distanceWithSubLevels(Level level, Vec3 a, Vec3 b) {
        if (level != null && isSableLoaded()) {
            return SableCompatImpl.distanceWithSubLevels(level, a, b);
        }
        return a.distanceTo(b);
    }
}
