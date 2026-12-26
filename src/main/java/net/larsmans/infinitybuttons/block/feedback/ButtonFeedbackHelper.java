package net.larsmans.infinitybuttons.block.feedback;

import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.IntUnaryOperator;

/**
 * Centralized dispatcher for button material feedback:
 * <ul>
 *     <li>Layered primary click + restrained secondary material texture sound playback with
 *     {@link RandomSource}-based pitch randomization.</li>
 *     <li>Dual-sided safe particle triggering without adding custom network packets: direct
 *     client-side {@link Level#addParticle} on manual use, and vanilla {@link Level#blockEvent}
 *     / {@link Block#triggerEvent} for server-initiated releases and projectile triggers.</li>
 * </ul>
 */
public final class ButtonFeedbackHelper {

    public static final float DEFAULT_CLICK_VOLUME = 0.3f;
    public static final float PRESS_BASE_PITCH = 0.6f;
    public static final float RELEASE_BASE_PITCH = 0.5f;
    public static final float MIN_PITCH = 0.1f;

    public static final int BLOCK_EVENT_PRESS = 100;
    public static final int BLOCK_EVENT_RELEASE = 101;

    private static final IntUnaryOperator IDENTITY_SCALER = count -> count;
    private static volatile IntUnaryOperator clientParticleCountScaler = IDENTITY_SCALER;

    private ButtonFeedbackHelper() {
    }

    /**
     * Registers a client-side particle count scaler (such as vanilla {@code ParticleStatus} degradation)
     * without introducing any direct {@code net.minecraft.client} reference in common classes.
     */
    public static void setClientParticleCountScaler(IntUnaryOperator scaler) {
        clientParticleCountScaler = Objects.requireNonNull(scaler, "scaler");
    }

    public static void resetClientParticleCountScaler() {
        clientParticleCountScaler = IDENTITY_SCALER;
    }

    public static int resolveScaledParticleCount(int baseCount) {
        if (baseCount <= 0) {
            return 0;
        }
        return Math.max(0, clientParticleCountScaler.applyAsInt(baseCount));
    }

    /**
     * Computes a pitch value within {@code [basePitch - pitchJitter, basePitch + pitchJitter]},
     * clamped to at least {@link #MIN_PITCH}.
     */
    public static float computeRandomizedPitch(float basePitch, float pitchJitter, RandomSource random) {
        float offset = (random.nextFloat() * 2.0f - 1.0f) * pitchJitter;
        return Math.max(MIN_PITCH, basePitch + offset);
    }

    public static boolean areInteractionParticlesEnabled() {
        return InfinityButtonsConfig.client().interactionParticles();
    }

    public static void playClickSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            MaterialFeedbackType materialType,
            @Nullable SoundEvent primarySound,
            boolean pressed
    ) {
        playClickSound(
                player,
                level,
                pos,
                materialType,
                primarySound,
                DEFAULT_CLICK_VOLUME,
                pressed ? PRESS_BASE_PITCH : RELEASE_BASE_PITCH,
                pressed
        );
    }

    public static void playClickSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            MaterialFeedbackType materialType,
            @Nullable SoundEvent primarySound,
            float primaryVolume,
            boolean pressed
    ) {
        playClickSound(
                player,
                level,
                pos,
                materialType,
                primarySound,
                primaryVolume,
                pressed ? PRESS_BASE_PITCH : RELEASE_BASE_PITCH,
                pressed
        );
    }

    public static void playClickSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            MaterialFeedbackType materialType,
            @Nullable SoundEvent primarySound,
            float primaryVolume,
            float basePitch,
            boolean pressed
    ) {
        ButtonFeedbackProfile profile = materialType.profile();
        RandomSource random = level.getRandom();
        SoundEvent resolvedPrimary = primarySound != null ? primarySound : profile.resolvePrimarySound(pressed);
        float primaryPitch = computeRandomizedPitch(basePitch, profile.pitchJitter(), random);
        level.playSound(player, pos, resolvedPrimary, SoundSource.BLOCKS, primaryVolume, primaryPitch);

        SoundEvent secondarySound = profile.resolveSecondarySound();
        float secondaryPitch = Math.max(MIN_PITCH, primaryPitch + profile.secondaryPitchOffset());
        level.playSound(player, pos, secondarySound, SoundSource.BLOCKS, profile.secondaryVolume(), secondaryPitch);
    }

    /**
     * Triggers interaction particles using zero custom network packets:
     * <ul>
     *     <li>Manual player clicks spawn directly on the client for immediate responsiveness.</li>
     *     <li>Server-initiated releases ({@code tick}) and projectile triggers emit a vanilla
     *     {@link Level#blockEvent} so each receiving client checks its own config before spawning.</li>
     * </ul>
     */
    public static void dispatchInteractionParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            Block block,
            MaterialFeedbackType materialType,
            boolean pressed,
            boolean fromManualUse
    ) {
        if (level.isClientSide) {
            if (fromManualUse) {
                spawnClientParticles(level, pos, state, materialType, pressed);
            }
        } else if (!fromManualUse) {
            level.blockEvent(pos, block, pressed ? BLOCK_EVENT_PRESS : BLOCK_EVENT_RELEASE, 0);
        }
    }

    /**
     * Handles vanilla {@link Block#triggerEvent} callbacks on the client side to spawn material
     * particles while respecting the client's {@code interactionParticles} configuration toggle.
     */
    public static boolean handleBlockEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            MaterialFeedbackType materialType,
            int eventId
    ) {
        if (eventId != BLOCK_EVENT_PRESS && eventId != BLOCK_EVENT_RELEASE) {
            return false;
        }
        if (level.isClientSide) {
            spawnClientParticles(level, pos, state, materialType, eventId == BLOCK_EVENT_PRESS);
        }
        return true;
    }

    /**
     * Spawns client-side interaction particles if {@code interactionParticles} is enabled.
     *
     * @return the number of particles spawned (0 when disabled or culled by {@code ParticleStatus})
     */
    public static int spawnClientParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            MaterialFeedbackType materialType,
            boolean pressed
    ) {
        if (!areInteractionParticlesEnabled()) {
            return 0;
        }
        ButtonFeedbackProfile profile = materialType.profile();
        int count = resolveScaledParticleCount(profile.particleCount(pressed));
        if (count <= 0) {
            return 0;
        }
        ParticleOptions particle = resolveEffectiveParticle(state, materialType, pressed);
        double speed = profile.particleSpeed(pressed);
        RandomSource random = level.getRandom();

        Vec3 anchor = SableCompat.projectOutOfSubLevel(level, resolveParticleAnchor(level, pos, state));
        double spread = pressed ? 0.18 : 0.12;
        for (int i = 0; i < count; i++) {
            double x = anchor.x + (random.nextDouble() - 0.5) * spread * 2.0;
            double y = anchor.y + (random.nextDouble() - 0.5) * spread;
            double z = anchor.z + (random.nextDouble() - 0.5) * spread * 2.0;
            double vx = (random.nextDouble() - 0.5) * speed;
            double vy = random.nextDouble() * speed;
            double vz = (random.nextDouble() - 0.5) * speed;
            level.addParticle(particle, x, y, z, vx, vy, vz);
        }
        return count;
    }

    public static ParticleOptions resolveEffectiveParticle(
            @Nullable BlockState state,
            MaterialFeedbackType materialType,
            boolean pressed
    ) {
        if (state != null && state.getBlock() instanceof MaterialFeedbackProvider provider) {
            ParticleOptions override = provider.resolveInteractionParticle(state, pressed);
            if (override != null) {
                return override;
            }
        }
        return materialType.profile().resolveParticle(pressed);
    }

    private static Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        if (state != null && state.getBlock() instanceof MaterialFeedbackProvider provider) {
            Vec3 override = provider.resolveParticleAnchor(level, pos, state);
            if (override != null) {
                return override;
            }
        }
        VoxelShape shape = state.getShape(level, pos);
        if (!shape.isEmpty()) {
            AABB bounds = shape.bounds();
            return new Vec3(
                    pos.getX() + (bounds.minX + bounds.maxX) * 0.5,
                    pos.getY() + Math.min(1.0, bounds.maxY + 0.04),
                    pos.getZ() + (bounds.minZ + bounds.maxZ) * 0.5
            );
        }
        return Vec3.atCenterOf(pos);
    }
}
