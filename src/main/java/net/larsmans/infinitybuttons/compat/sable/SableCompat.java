package net.larsmans.infinitybuttons.compat.sable;

import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public final class SableCompat {
    private static final String SABLE_MOD_ID = "sable";

    /**
     * Decoupled block-local-to-world transform for a block that may reside inside a Sable sub-level.
     * {@code worldOrigin} is kept in double precision for camera-relative translation, while
     * {@code localLinearTransform} is {@code null} for main-world blocks (zero-allocation fast path)
     * or holds the sub-level rotation and scale matrix when present.
     */
    public record SubLevelBlockTransform(Vec3 worldOrigin, @Nullable Matrix4f localLinearTransform) {
        public static SubLevelBlockTransform translationOnly(Vec3 worldOrigin) {
            return new SubLevelBlockTransform(worldOrigin, null);
        }

        public boolean hasLinearTransform() {
            return this.localLinearTransform != null;
        }
    }

    private SableCompat() {
    }

    private static boolean isSableLoaded() {
        return IBServices.PLATFORM.isModLoaded(SABLE_MOD_ID);
    }

    public static Vec3 projectOutOfSubLevel(Level level, Vec3 pos) {
        if (level != null && pos != null && isSableLoaded()) {
            return SableCompatImpl.projectOutOfSubLevel(level, pos);
        }
        return pos;
    }

    public static Vec3 projectOutOfSubLevel(Level level, double x, double y, double z) {
        return projectOutOfSubLevel(level, new Vec3(x, y, z));
    }

    public static Vec3 projectBlockPos(Level level, BlockPos pos) {
        return projectOutOfSubLevel(level, Vec3.atCenterOf(pos));
    }

    /**
     * Resolves the full sub-level transform (world-space block origin + optional rotation/scale matrix)
     * for rendering a block at {@code pos}. Falls back to pure translation with zero matrix allocation
     * when Sable is absent, {@code level} is {@code null}, or {@code pos} is not inside a sub-level.
     */
    public static SubLevelBlockTransform resolveSubLevelBlockTransform(
            @Nullable Level level,
            BlockPos pos,
            float partialTick
    ) {
        Vec3 blockOrigin = Vec3.atLowerCornerOf(pos);
        if (level == null || !isSableLoaded()) {
            return SubLevelBlockTransform.translationOnly(blockOrigin);
        }
        return SableCompatImpl.resolveSubLevelBlockTransform(level, pos, blockOrigin, partialTick);
    }

    /**
     * Constructs an affine {@link Matrix4f} from the projected origin and three projected unit-axis
     * points ({@code origin + X}, {@code origin + Y}, {@code origin + Z}).
     */
    public static Matrix4f buildAffineMatrixFromProjectedBasis(
            Vec3 projectedOrigin,
            Vec3 projectedX,
            Vec3 projectedY,
            Vec3 projectedZ
    ) {
        Vec3 basisX = projectedX.subtract(projectedOrigin);
        Vec3 basisY = projectedY.subtract(projectedOrigin);
        Vec3 basisZ = projectedZ.subtract(projectedOrigin);
        return new Matrix4f(
                (float) basisX.x, (float) basisX.y, (float) basisX.z, 0.0f,
                (float) basisY.x, (float) basisY.y, (float) basisY.z, 0.0f,
                (float) basisZ.x, (float) basisZ.y, (float) basisZ.z, 0.0f,
                (float) projectedOrigin.x, (float) projectedOrigin.y, (float) projectedOrigin.z, 1.0f
        );
    }

    public static double distanceWithSubLevels(Level level, Vec3 a, Vec3 b) {
        if (level != null && isSableLoaded()) {
            return SableCompatImpl.distanceWithSubLevels(level, a, b);
        }
        return a.distanceTo(b);
    }

    public static void addParticle(
            Level level,
            ParticleOptions particle,
            Vec3 pos,
            double xSpeed,
            double ySpeed,
            double zSpeed
    ) {
        if (level == null || particle == null || pos == null) {
            return;
        }
        Vec3 projected = projectOutOfSubLevel(level, pos);
        level.addParticle(particle, projected.x, projected.y, projected.z, xSpeed, ySpeed, zSpeed);
    }

    public static void addParticle(
            Level level,
            ParticleOptions particle,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed
    ) {
        if (level == null || particle == null) {
            return;
        }
        addParticle(level, particle, new Vec3(x, y, z), xSpeed, ySpeed, zSpeed);
    }

    public static <T extends ParticleOptions> int sendParticles(
            ServerLevel level,
            T particle,
            Vec3 pos,
            int count,
            double xDist,
            double yDist,
            double zDist,
            double maxSpeed
    ) {
        if (level == null || particle == null || pos == null) {
            return 0;
        }
        Vec3 projected = projectOutOfSubLevel(level, pos);
        return level.sendParticles(particle, projected.x, projected.y, projected.z, count, xDist, yDist, zDist, maxSpeed);
    }

    public static <T extends ParticleOptions> int sendParticles(
            ServerLevel level,
            T particle,
            double x,
            double y,
            double z,
            int count,
            double xDist,
            double yDist,
            double zDist,
            double maxSpeed
    ) {
        if (level == null || particle == null) {
            return 0;
        }
        return sendParticles(level, particle, new Vec3(x, y, z), count, xDist, yDist, zDist, maxSpeed);
    }

    public static void playLocalSound(
            Level level,
            Vec3 pos,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay
    ) {
        if (level == null || pos == null || sound == null || source == null) {
            return;
        }
        Vec3 projected = projectOutOfSubLevel(level, pos);
        level.playLocalSound(projected.x, projected.y, projected.z, sound, source, volume, pitch, distanceDelay);
    }

    public static void playLocalSound(
            Level level,
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay
    ) {
        if (level == null || sound == null || source == null) {
            return;
        }
        playLocalSound(level, new Vec3(x, y, z), sound, source, volume, pitch, distanceDelay);
    }

    public static void playLocalSound(
            Level level,
            BlockPos pos,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay
    ) {
        if (level == null || pos == null || sound == null || source == null) {
            return;
        }
        playLocalSound(level, Vec3.atCenterOf(pos), sound, source, volume, pitch, distanceDelay);
    }
}
