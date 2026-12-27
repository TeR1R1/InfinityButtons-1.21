package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.4 {
/*import net.minecraft.server.level.ParticleStatus;
*///?} else {
import net.minecraft.client.ParticleStatus;
//?}
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.IntUnaryOperator;

/**
 * Client-only helper for {@link ParticleStatus} degradation scaling and emergency alarm
 * visual feedback (red-light glow pulse + redstone/spark burst particles).
 */
public final class ClientParticleHelper {

    public static final int ALARM_REDSTONE_PARTICLE_COUNT = 8;
    public static final int ALARM_SPARK_PARTICLE_COUNT = 5;

    private ClientParticleHelper() {
    }

    /**
     * Registers the {@link ParticleStatus}-aware particle count scaler into {@link ButtonFeedbackHelper}.
     */
    public static void registerParticleScaler() {
        ButtonFeedbackHelper.setClientParticleCountScaler(ClientParticleHelper::scaleParticleCount);
    }

    public static int scaleParticleCount(int baseCount) {
        if (baseCount <= 0) {
            return 0;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return baseCount;
        }
        return scaleParticleCount(baseCount, mc.options.particles().get());
    }

    public static int scaleParticleCount(int baseCount, ParticleStatus status) {
        if (baseCount <= 0 || status == null) {
            return 0;
        }
        return switch (status) {
            case ALL -> baseCount;
            case DECREASED -> Math.max(1, baseCount / 2);
            case MINIMAL -> 0;
        };
    }

    @FunctionalInterface
    public interface ParticleSpawner {
        void spawn(ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd);
    }

    /**
     * Triggers client-side emergency alarm visual feedback at {@code pos}:
     * a red-light glow pulse (gated by {@code buttonAnimations}) and a burst of redstone/spark
     * particles (gated by {@code interactionParticles} and scaled by {@link ParticleStatus}).
     */
    public static void triggerAlarmVisualFeedback(ClientLevel level, BlockPos pos) {
        triggerAlarmVisualFeedback(level, pos, ClientParticleHelper::scaleParticleCount);
    }

    static void triggerAlarmVisualFeedback(ClientLevel level, BlockPos pos, ParticleStatus particleStatus) {
        triggerAlarmVisualFeedback(level, pos, count -> scaleParticleCount(count, particleStatus));
    }

    private static void triggerAlarmVisualFeedback(
            ClientLevel level,
            BlockPos pos,
            IntUnaryOperator particleCountScaler
    ) {
        if (level == null || pos == null || !level.isLoaded(pos)) {
            return;
        }
        triggerAlarmVisualFeedback(
                true,
                level.dimension(),
                pos,
                level.getGameTime(),
                SableCompat.projectBlockPos(level, pos),
                level.getRandom(),
                ClientAlarmPulseManager.INSTANCE,
                level::addParticle,
                particleCountScaler
        );
    }

    public static void triggerAlarmVisualFeedback(
            boolean chunkLoaded,
            ResourceKey<Level> dimension,
            BlockPos pos,
            long gameTime,
            Vec3 projectedCenter,
            RandomSource random,
            ClientAlarmPulseManager pulseManager,
            ParticleSpawner particleSpawner
    ) {
        triggerAlarmVisualFeedback(
                chunkLoaded,
                dimension,
                pos,
                gameTime,
                projectedCenter,
                random,
                pulseManager,
                particleSpawner,
                ClientParticleHelper::scaleParticleCount
        );
    }

    private static void triggerAlarmVisualFeedback(
            boolean chunkLoaded,
            ResourceKey<Level> dimension,
            BlockPos pos,
            long gameTime,
            Vec3 projectedCenter,
            RandomSource random,
            ClientAlarmPulseManager pulseManager,
            ParticleSpawner particleSpawner,
            IntUnaryOperator particleCountScaler
    ) {
        if (!chunkLoaded || dimension == null || pos == null || pulseManager == null || particleCountScaler == null) {
            return;
        }
        if (InfinityButtonsConfig.client().buttonAnimations()) {
            pulseManager.triggerPulse(dimension, pos, gameTime);
        }
        if (!InfinityButtonsConfig.client().interactionParticles()
                || projectedCenter == null
                || random == null
                || particleSpawner == null) {
            return;
        }
        int redstoneCount = particleCountScaler.applyAsInt(ALARM_REDSTONE_PARTICLE_COUNT);
        int sparkCount = particleCountScaler.applyAsInt(ALARM_SPARK_PARTICLE_COUNT);
        if (redstoneCount <= 0 && sparkCount <= 0) {
            return;
        }

        for (int i = 0; i < redstoneCount; i++) {
            double angle = (Math.PI * 2.0d * i) / Math.max(1, redstoneCount) + random.nextDouble() * 0.4d;
            double radius = 0.22d + random.nextDouble() * 0.18d;
            double x = projectedCenter.x + Math.cos(angle) * radius;
            double y = projectedCenter.y + (random.nextDouble() - 0.3d) * 0.3d;
            double z = projectedCenter.z + Math.sin(angle) * radius;
            particleSpawner.spawn(
                    DustParticleOptions.REDSTONE,
                    x,
                    y,
                    z,
                    Math.cos(angle) * 0.04d,
                    0.03d + random.nextDouble() * 0.04d,
                    Math.sin(angle) * 0.04d
            );
        }
        for (int i = 0; i < sparkCount; i++) {
            double x = projectedCenter.x + (random.nextDouble() - 0.5d) * 0.4d;
            double y = projectedCenter.y + random.nextDouble() * 0.25d;
            double z = projectedCenter.z + (random.nextDouble() - 0.5d) * 0.4d;
            particleSpawner.spawn(
                    ParticleTypes.ELECTRIC_SPARK,
                    x,
                    y,
                    z,
                    (random.nextDouble() - 0.5d) * 0.08d,
                    0.05d + random.nextDouble() * 0.06d,
                    (random.nextDouble() - 0.5d) * 0.08d
            );
        }
    }
}
