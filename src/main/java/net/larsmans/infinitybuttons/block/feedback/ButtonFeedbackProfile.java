package net.larsmans.infinitybuttons.block.feedback;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Immutable audio-visual feedback profile for a button material category.
 * Defines primary press/release sounds, a restrained secondary material texture sound,
 * pitch randomization jitter, and press/release particle parameters.
 */
public record ButtonFeedbackProfile(
        Supplier<SoundEvent> pressSound,
        Supplier<SoundEvent> releaseSound,
        Supplier<SoundEvent> secondarySound,
        float secondaryVolume,
        float secondaryPitchOffset,
        float pitchJitter,
        Supplier<ParticleOptions> pressParticle,
        int pressParticleCount,
        double pressParticleSpeed,
        Supplier<ParticleOptions> releaseParticle,
        int releaseParticleCount,
        double releaseParticleSpeed,
        boolean playSecondaryOnRelease
) {
    public ButtonFeedbackProfile {
        Objects.requireNonNull(pressSound, "pressSound");
        Objects.requireNonNull(releaseSound, "releaseSound");
        Objects.requireNonNull(secondarySound, "secondarySound");
        Objects.requireNonNull(pressParticle, "pressParticle");
        Objects.requireNonNull(releaseParticle, "releaseParticle");
        if (secondaryVolume <= 0.0f) {
            throw new IllegalArgumentException("secondaryVolume must be positive: " + secondaryVolume);
        }
        if (pitchJitter <= 0.0f) {
            throw new IllegalArgumentException("pitchJitter must be positive: " + pitchJitter);
        }
        if (pressParticleCount <= 0) {
            throw new IllegalArgumentException("pressParticleCount must be positive: " + pressParticleCount);
        }
        if (releaseParticleCount <= 0) {
            throw new IllegalArgumentException("releaseParticleCount must be positive: " + releaseParticleCount);
        }
    }

    public ButtonFeedbackProfile(
            Supplier<SoundEvent> pressSound,
            Supplier<SoundEvent> releaseSound,
            Supplier<SoundEvent> secondarySound,
            float secondaryVolume,
            float secondaryPitchOffset,
            float pitchJitter,
            Supplier<ParticleOptions> pressParticle,
            int pressParticleCount,
            double pressParticleSpeed,
            Supplier<ParticleOptions> releaseParticle,
            int releaseParticleCount,
            double releaseParticleSpeed
    ) {
        this(
                pressSound,
                releaseSound,
                secondarySound,
                secondaryVolume,
                secondaryPitchOffset,
                pitchJitter,
                pressParticle,
                pressParticleCount,
                pressParticleSpeed,
                releaseParticle,
                releaseParticleCount,
                releaseParticleSpeed,
                true
        );
    }

    public SoundEvent resolvePrimarySound(boolean pressed) {
        SoundEvent sound = pressed ? this.pressSound.get() : this.releaseSound.get();
        return Objects.requireNonNull(sound, pressed ? "Resolved pressSound is null" : "Resolved releaseSound is null");
    }

    public SoundEvent resolveSecondarySound() {
        return Objects.requireNonNull(this.secondarySound.get(), "Resolved secondarySound is null");
    }

    public ParticleOptions resolveParticle(boolean pressed) {
        ParticleOptions particle = pressed ? this.pressParticle.get() : this.releaseParticle.get();
        return Objects.requireNonNull(particle, pressed ? "Resolved pressParticle is null" : "Resolved releaseParticle is null");
    }

    public int particleCount(boolean pressed) {
        return pressed ? this.pressParticleCount : this.releaseParticleCount;
    }

    public double particleSpeed(boolean pressed) {
        return pressed ? this.pressParticleSpeed : this.releaseParticleSpeed;
    }
}
