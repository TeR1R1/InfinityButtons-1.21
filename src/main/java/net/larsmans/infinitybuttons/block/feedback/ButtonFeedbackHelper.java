package net.larsmans.infinitybuttons.block.feedback;

import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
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
    public static final float DEFAULT_MAINTENANCE_VOLUME = 1.0f;
    public static final float DEFAULT_MAINTENANCE_BASE_PITCH = 1.0f;
    public static final float DEFAULT_MAINTENANCE_PITCH_JITTER = 0.06f;
    public static final float MIN_PITCH = 0.1f;

    public static final int BLOCK_EVENT_PRESS = 100;
    public static final int BLOCK_EVENT_RELEASE = 101;
    public static final int BLOCK_EVENT_COVER_OPEN = 102;
    public static final int BLOCK_EVENT_COVER_CLOSE = 103;

    /**
     * Velocity distribution mode for {@link #spawnParticleBurst}.
     */
    public enum BurstVelocityMode {
        /** Uniform velocity across {@code [-speed, +speed]} on all three axes. */
        ISOTROPIC,
        /** Full horizontal velocity {@code [-speed, +speed]} with upward vertical velocity {@code [0, +speed]}. */
        UPWARD,
        /** Narrow horizontal velocity {@code [-0.5*speed, +0.5*speed]} with upward vertical velocity {@code [0, +speed]}. */
        UPWARD_NARROW
    }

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

    /**
     * Linearly maps {@code value} in {@code [minValue, maxValue]} to {@code [startPitch, endPitch]},
     * clamped to at least {@link #MIN_PITCH}.
     */
    public static float computeLinearMappedPitch(int value, int minValue, int maxValue, float startPitch, float endPitch) {
        if (maxValue <= minValue) {
            return Math.max(MIN_PITCH, startPitch);
        }
        float clamped = Math.max(minValue, Math.min(maxValue, value));
        float t = (clamped - minValue) / (float) (maxValue - minValue);
        return Math.max(MIN_PITCH, startPitch + (endPitch - startPitch) * t);
    }

    /**
     * Resolves copper button click base pitch by {@link WeatheringCopper.WeatherState}:
     * unaffected copper sounds bright and crisp, while oxidized copper sounds deeper and duller.
     */
    public static float copperOxidationBasePitch(WeatheringCopper.WeatherState state, boolean pressed) {
        Objects.requireNonNull(state, "state");
        return switch (state) {
            case UNAFFECTED -> pressed ? 1.08f : 0.94f;
            case EXPOSED -> pressed ? 0.92f : 0.80f;
            case WEATHERED -> pressed ? 0.78f : 0.68f;
            case OXIDIZED -> pressed ? 0.64f : 0.54f;
        };
    }

    public static boolean areInteractionParticlesEnabled() {
        return InfinityButtonsConfig.client().interactionParticles();
    }

    public static boolean areEnhancedButtonSoundsEnabled() {
        return InfinityButtonsConfig.client().enhancedButtonSounds();
    }

    public static boolean shouldPlayEnhancedSounds(@Nullable LevelAccessor level) {
        return level != null && level.isClientSide() && areEnhancedButtonSoundsEnabled();
    }

    /**
     * Plays a client-only enhanced/secondary sound layer via {@link SableCompat#playLocalSound}
     * when {@link #shouldPlayEnhancedSounds(LevelAccessor)} is enabled. Never broadcasts from the server.
     */
    public static void playLocalEnhancedSound(
            @Nullable LevelAccessor level,
            @Nullable BlockPos pos,
            @Nullable SoundEvent sound,
            float volume,
            float pitch
    ) {
        if (level == null || pos == null || sound == null || !shouldPlayEnhancedSounds(level)) {
            return;
        }
        float clampedPitch = Math.max(MIN_PITCH, pitch);
        if (level instanceof Level world) {
            SableCompat.playLocalSound(
                    world,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    sound,
                    SoundSource.BLOCKS,
                    volume,
                    clampedPitch,
                    false
            );
        } else {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, clampedPitch);
        }
    }

    public static void playLocalEnhancedSound(
            @Nullable LevelAccessor level,
            @Nullable BlockPos pos,
            @Nullable SoundEvent sound,
            float volume,
            float basePitch,
            float pitchJitter
    ) {
        if (level == null || pos == null || sound == null || !shouldPlayEnhancedSounds(level)) {
            return;
        }
        float pitch = pitchJitter > 0.0f
                ? computeRandomizedPitch(basePitch, pitchJitter, level.getRandom())
                : basePitch;
        playLocalEnhancedSound(level, pos, sound, volume, pitch);
    }

    public static void playSecondaryClickSound(
            @Nullable LevelAccessor level,
            @Nullable BlockPos pos,
            @Nullable ButtonFeedbackProfile profile,
            float referencePrimaryPitch
    ) {
        if (profile == null || !shouldPlayEnhancedSounds(level)) {
            return;
        }
        SoundEvent secondarySound = profile.resolveSecondarySound();
        float secondaryPitch = Math.max(MIN_PITCH, referencePrimaryPitch + profile.secondaryPitchOffset());
        playLocalEnhancedSound(level, pos, secondarySound, profile.secondaryVolume(), secondaryPitch);
    }

    public static void playSecondaryClickSound(
            @Nullable LevelAccessor level,
            @Nullable BlockPos pos,
            @Nullable ButtonFeedbackProfile profile,
            boolean pressed
    ) {
        playSecondaryClickSound(level, pos, profile, pressed ? PRESS_BASE_PITCH : RELEASE_BASE_PITCH, pressed);
    }

    public static void playSecondaryClickSound(
            @Nullable LevelAccessor level,
            @Nullable BlockPos pos,
            @Nullable ButtonFeedbackProfile profile,
            float basePitch,
            boolean pressed
    ) {
        if (profile == null || (!pressed && !profile.playSecondaryOnRelease()) || !shouldPlayEnhancedSounds(level)) {
            return;
        }
        float referencePitch = computeRandomizedPitch(basePitch, profile.pitchJitter(), level.getRandom());
        playSecondaryClickSound(level, pos, profile, referencePitch);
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
                materialType.profile(),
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
                materialType.profile(),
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
        playClickSound(player, level, pos, materialType.profile(), primarySound, primaryVolume, basePitch, pressed);
    }

    public static float playPrimaryClickSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            ButtonFeedbackProfile profile,
            @Nullable SoundEvent primarySound,
            float primaryVolume,
            float basePitch,
            boolean pressed
    ) {
        Objects.requireNonNull(profile, "profile");
        RandomSource random = level.getRandom();
        SoundEvent resolvedPrimary = primarySound != null ? primarySound : profile.resolvePrimarySound(pressed);
        boolean randomizePitch = !level.isClientSide() || areEnhancedButtonSoundsEnabled();
        float primaryPitch = randomizePitch
                ? computeRandomizedPitch(basePitch, profile.pitchJitter(), random)
                : Math.max(MIN_PITCH, basePitch);
        level.playSound(player, pos, resolvedPrimary, SoundSource.BLOCKS, primaryVolume, primaryPitch);
        return primaryPitch;
    }

    public static void playClickSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            ButtonFeedbackProfile profile,
            @Nullable SoundEvent primarySound,
            float primaryVolume,
            float basePitch,
            boolean pressed
    ) {
        float primaryPitch = playPrimaryClickSound(
                player,
                level,
                pos,
                profile,
                primarySound,
                primaryVolume,
                basePitch,
                pressed
        );

        if ((pressed || profile.playSecondaryOnRelease()) && shouldPlayEnhancedSounds(level)) {
            playSecondaryClickSound(level, pos, profile, primaryPitch);
        }
    }

    /**
     * Plays a block maintenance sound (such as waxing, scraping oxidation/wax, or applying/removing honey)
     * with subtle {@link RandomSource}-based pitch jitter when client enhanced sounds are enabled.
     *
     * @return the resolved pitch passed to {@link LevelAccessor#playSound}
     */
    public static float playMaintenanceSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            SoundEvent sound
    ) {
        return playMaintenanceSound(
                player,
                level,
                pos,
                sound,
                DEFAULT_MAINTENANCE_VOLUME,
                DEFAULT_MAINTENANCE_BASE_PITCH,
                DEFAULT_MAINTENANCE_PITCH_JITTER
        );
    }

    public static float playMaintenanceSound(
            @Nullable Player player,
            LevelAccessor level,
            BlockPos pos,
            SoundEvent sound,
            float volume,
            float basePitch,
            float pitchJitter
    ) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(pos, "pos");
        Objects.requireNonNull(sound, "sound");
        float pitch = shouldPlayEnhancedSounds(level) && pitchJitter > 0.0f
                ? computeRandomizedPitch(basePitch, pitchJitter, level.getRandom())
                : Math.max(MIN_PITCH, basePitch);
        level.playSound(player, pos, sound, SoundSource.BLOCKS, volume, pitch);
        return pitch;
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
        dispatchInteractionParticles(level, pos, state, block, materialType.profile(), pressed, fromManualUse);
    }

    public static void dispatchInteractionParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            Block block,
            ButtonFeedbackProfile profile,
            boolean pressed,
            boolean fromManualUse
    ) {
        if (!level.isClientSide) {
            level.blockEvent(pos, block, pressed ? BLOCK_EVENT_PRESS : BLOCK_EVENT_RELEASE, 0);
        }
    }

    /**
     * Immediately broadcasts interaction particles from the server via {@link SableCompat#sendParticles}
     * without queuing a delayed {@link Level#blockEvent}. Intended for blocks destroyed in the same tick
     * (such as {@code FallingButton}) where a queued block event would be silently dropped.
     *
     * @return the number of clients notified, or {@code 0} if any required argument is null or count is non-positive
     */
    public static int sendServerInteractionParticles(
            @Nullable ServerLevel level,
            @Nullable BlockPos pos,
            @Nullable BlockState state,
            @Nullable MaterialFeedbackType materialType,
            boolean pressed
    ) {
        if (materialType == null) {
            return 0;
        }
        return sendServerInteractionParticles(level, pos, state, materialType.profile(), pressed);
    }

    public static int sendServerInteractionParticles(
            @Nullable ServerLevel level,
            @Nullable BlockPos pos,
            @Nullable BlockState state,
            @Nullable ButtonFeedbackProfile profile,
            boolean pressed
    ) {
        if (level == null || pos == null || state == null || profile == null) {
            return 0;
        }
        int count = profile.particleCount(pressed);
        if (count <= 0) {
            return 0;
        }
        ParticleOptions particle = resolveEffectiveParticle(state, profile, pressed);
        double speed = profile.particleSpeed(pressed);
        Vec3 anchor = resolveParticleAnchor(level, pos, state);
        double spread = pressed ? 0.18 : 0.12;
        return SableCompat.sendParticles(level, particle, anchor, count, spread, spread * 0.5, spread, speed);
    }

    /**
     * Immediately broadcasts falling debris particles from the server via {@link SableCompat#sendParticles}.
     *
     * @return the number of clients notified, or {@code 0} if any required argument is null or count is non-positive
     */
    public static int sendServerFallingDebrisParticles(
            @Nullable ServerLevel level,
            @Nullable BlockPos pos,
            @Nullable BlockState state,
            @Nullable ParticleOptions particle,
            int count
    ) {
        if (level == null || pos == null || state == null || particle == null || count <= 0) {
            return 0;
        }
        Vec3 anchor = resolveParticleAnchor(level, pos, state);
        return SableCompat.sendParticles(level, particle, anchor.x, anchor.y - 0.04, anchor.z, count, 0.16, 0.04, 0.16, 0.03);
    }

    /**
     * Handles vanilla {@link Block#triggerEvent} callbacks on the client side to spawn material
     * particles and play client-local enhanced secondary sounds while respecting the client's
     * {@code interactionParticles} and {@code enhancedButtonSounds} configuration toggles.
     */
    public static boolean handleBlockEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            MaterialFeedbackType materialType,
            int eventId
    ) {
        return handleBlockEvent(state, level, pos, materialType.profile(), eventId, true);
    }

    public static boolean handleBlockEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            ButtonFeedbackProfile profile,
            int eventId
    ) {
        return handleBlockEvent(state, level, pos, profile, eventId, true);
    }

    public static boolean handleBlockEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            ButtonFeedbackProfile profile,
            int eventId,
            boolean playSecondarySound
    ) {
        float basePitch = eventId == BLOCK_EVENT_PRESS ? PRESS_BASE_PITCH : RELEASE_BASE_PITCH;
        return handleBlockEvent(state, level, pos, profile, eventId, playSecondarySound, basePitch);
    }

    public static boolean handleBlockEvent(
            BlockState state,
            Level level,
            BlockPos pos,
            ButtonFeedbackProfile profile,
            int eventId,
            boolean playSecondarySound,
            float basePitch
    ) {
        if (eventId != BLOCK_EVENT_PRESS && eventId != BLOCK_EVENT_RELEASE) {
            return false;
        }
        if (level.isClientSide) {
            boolean pressed = eventId == BLOCK_EVENT_PRESS;
            spawnClientParticles(level, pos, state, profile, pressed);
            if (playSecondarySound && (pressed || profile.playSecondaryOnRelease())) {
                playSecondaryClickSound(level, pos, profile, basePitch, pressed);
            }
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
        return spawnClientParticles(level, pos, state, materialType.profile(), pressed);
    }

    public static int spawnClientParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            ButtonFeedbackProfile profile,
            boolean pressed
    ) {
        if (!areInteractionParticlesEnabled()) {
            return 0;
        }
        Objects.requireNonNull(profile, "profile");
        int count = resolveScaledParticleCount(profile.particleCount(pressed));
        if (count <= 0) {
            return 0;
        }
        ParticleOptions particle = resolveEffectiveParticle(state, profile, pressed);
        double speed = profile.particleSpeed(pressed);
        RandomSource random = level.getRandom();

        Vec3 anchor = resolveParticleAnchor(level, pos, state);
        double spread = pressed ? 0.18 : 0.12;
        for (int i = 0; i < count; i++) {
            double x = anchor.x + (random.nextDouble() - 0.5) * spread * 2.0;
            double y = anchor.y + (random.nextDouble() - 0.5) * spread;
            double z = anchor.z + (random.nextDouble() - 0.5) * spread * 2.0;
            double vx = (random.nextDouble() - 0.5) * speed;
            double vy = random.nextDouble() * speed;
            double vz = (random.nextDouble() - 0.5) * speed;
            SableCompat.addParticle(level, particle, x, y, z, vx, vy, vz);
        }
        return count;
    }

    public static ParticleOptions resolveEffectiveParticle(
            @Nullable BlockState state,
            MaterialFeedbackType materialType,
            boolean pressed
    ) {
        return resolveEffectiveParticle(state, materialType.profile(), pressed);
    }

    public static ParticleOptions resolveEffectiveParticle(
            @Nullable BlockState state,
            ButtonFeedbackProfile profile,
            boolean pressed
    ) {
        if (state != null && state.getBlock() instanceof MaterialFeedbackProvider provider) {
            ParticleOptions override = provider.resolveInteractionParticle(state, pressed);
            if (override != null) {
                return override;
            }
        }
        return Objects.requireNonNull(profile, "profile").resolveParticle(pressed);
    }

    /**
     * Spawns sparkle particles distributed across the face of a small or large button,
     * following {@code DiamondButton}'s face-aligned bounding coordinates.
     *
     * @return the number of particles spawned (0 when disabled)
     */
    public static int spawnFaceSparkleParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean large,
            ParticleOptions particle,
            int count
    ) {
        if (!areInteractionParticlesEnabled()) {
            return 0;
        }
        int scaledCount = resolveScaledParticleCount(count);
        if (scaledCount <= 0) {
            return 0;
        }
        RandomSource random = level.getRandom();
        AttachFace face = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
                : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACING)
                ? state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING)
                : Direction.NORTH;

        int x1;
        int x2;
        int y1;
        int y2;
        int z1;
        int z2;
        if (large) {
            switch (face) {
                case FLOOR -> {
                    x1 = 3; x2 = 10; y1 = 2; y2 = 1; z1 = 3; z2 = 10;
                }
                case WALL -> {
                    switch (facing) {
                        case NORTH -> {
                            x1 = 3; x2 = 10; y1 = 3; y2 = 10; z1 = 13; z2 = 1;
                        }
                        case EAST -> {
                            x1 = 2; x2 = 1; y1 = 3; y2 = 10; z1 = 3; z2 = 10;
                        }
                        case SOUTH -> {
                            x1 = 3; x2 = 10; y1 = 3; y2 = 10; z1 = 2; z2 = 1;
                        }
                        default -> {
                            x1 = 13; x2 = 1; y1 = 3; y2 = 10; z1 = 3; z2 = 10;
                        }
                    }
                }
                default -> {
                    x1 = 3; x2 = 10; y1 = 13; y2 = 1; z1 = 3; z2 = 10;
                }
            }
        } else {
            switch (face) {
                case FLOOR -> {
                    if (facing == Direction.NORTH || facing == Direction.SOUTH) {
                        x1 = 4; x2 = 8; y1 = 2; y2 = 1; z1 = 5; z2 = 6;
                    } else {
                        x1 = 5; x2 = 6; y1 = 2; y2 = 1; z1 = 4; z2 = 8;
                    }
                }
                case WALL -> {
                    switch (facing) {
                        case NORTH -> {
                            x1 = 4; x2 = 8; y1 = 5; y2 = 6; z1 = 13; z2 = 1;
                        }
                        case EAST -> {
                            x1 = 2; x2 = 1; y1 = 5; y2 = 6; z1 = 4; z2 = 8;
                        }
                        case SOUTH -> {
                            x1 = 4; x2 = 8; y1 = 5; y2 = 6; z1 = 2; z2 = 1;
                        }
                        default -> {
                            x1 = 13; x2 = 1; y1 = 5; y2 = 6; z1 = 4; z2 = 8;
                        }
                    }
                }
                default -> {
                    if (facing == Direction.NORTH || facing == Direction.SOUTH) {
                        x1 = 4; x2 = 8; y1 = 13; y2 = 1; z1 = 5; z2 = 6;
                    } else {
                        x1 = 5; x2 = 6; y1 = 13; y2 = 1; z1 = 4; z2 = 8;
                    }
                }
            }
        }

        for (int i = 0; i < scaledCount; i++) {
            double x = pos.getX() + (double) x1 / 16.0 + random.nextFloat() * (double) x2 / 16.0;
            double y = pos.getY() + (double) y1 / 16.0 + random.nextFloat() * (double) y2 / 16.0;
            double z = pos.getZ() + (double) z1 / 16.0 + random.nextFloat() * (double) z2 / 16.0;
            SableCompat.addParticle(level, particle, x, y, z, 0.0, 0.015, 0.0);
        }
        return scaledCount;
    }

    /**
     * Spawns downward-drifting debris particles (e.g., sand/gravel crumble during countdown).
     *
     * @return the number of particles spawned (0 when disabled or culled by {@code ParticleStatus})
     */
    public static int spawnFallingDebrisParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            ParticleOptions particle,
            int count
    ) {
        if (!areInteractionParticlesEnabled()) {
            return 0;
        }
        int scaledCount = resolveScaledParticleCount(count);
        if (scaledCount <= 0) {
            return 0;
        }
        RandomSource random = level.getRandom();
        Vec3 anchor = resolveParticleAnchor(level, pos, state);
        for (int i = 0; i < scaledCount; i++) {
            double x = anchor.x + (random.nextDouble() - 0.5) * 0.32;
            double y = anchor.y - random.nextDouble() * 0.08;
            double z = anchor.z + (random.nextDouble() - 0.5) * 0.32;
            double vx = (random.nextDouble() - 0.5) * 0.02;
            double vy = -0.02 - random.nextDouble() * 0.03;
            double vz = (random.nextDouble() - 0.5) * 0.02;
            SableCompat.addParticle(level, particle, x, y, z, vx, vy, vz);
        }
        return scaledCount;
    }

    /**
     * Spawns a scaled burst of particles sampled uniformly within {@code [-dx, +dx]},
     * {@code [-dy, +dy]}, {@code [-dz, +dz]} around {@code (cx, cy, cz)} using the requested
     * {@link BurstVelocityMode} velocity distribution.
     *
     * @return the number of particles spawned (0 when disabled, invalid, or culled by {@code ParticleStatus})
     */
    public static int spawnParticleBurst(
            @Nullable Level level,
            @Nullable ParticleOptions particle,
            double cx,
            double cy,
            double cz,
            int baseCount,
            double dx,
            double dy,
            double dz,
            double speed,
            @Nullable BurstVelocityMode velocityMode
    ) {
        if (level == null || particle == null || velocityMode == null || !areInteractionParticlesEnabled()) {
            return 0;
        }
        int count = resolveScaledParticleCount(baseCount);
        if (count <= 0) {
            return 0;
        }
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double px = cx + (random.nextDouble() - 0.5) * 2.0 * dx;
            double py = cy + (random.nextDouble() - 0.5) * 2.0 * dy;
            double pz = cz + (random.nextDouble() - 0.5) * 2.0 * dz;
            double vx;
            double vy;
            double vz;
            switch (velocityMode) {
                case ISOTROPIC -> {
                    vx = (random.nextDouble() - 0.5) * 2.0 * speed;
                    vy = (random.nextDouble() - 0.5) * 2.0 * speed;
                    vz = (random.nextDouble() - 0.5) * 2.0 * speed;
                }
                case UPWARD -> {
                    vx = (random.nextDouble() - 0.5) * 2.0 * speed;
                    vy = random.nextDouble() * speed;
                    vz = (random.nextDouble() - 0.5) * 2.0 * speed;
                }
                case UPWARD_NARROW -> {
                    vx = (random.nextDouble() - 0.5) * speed;
                    vy = random.nextDouble() * speed;
                    vz = (random.nextDouble() - 0.5) * speed;
                }
                default -> throw new IllegalStateException("Unexpected BurstVelocityMode: " + velocityMode);
            }
            SableCompat.addParticle(level, particle, px, py, pz, vx, vy, vz);
        }
        return count;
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
