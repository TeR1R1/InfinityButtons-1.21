package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {

/**
 * Pure-math nonlinear easing curves and articulated pose solvers for Twilight Forest
 * interactive Boss Trophies, Carminite Reactor, and Firefly/Cicada Jar buttons.
 * Strictly free of {@code net.minecraft.client.*} imports so it can be verified directly
 * in headless JUnit tests and remains dedicated-server safe.
 */
public final class TwilightMechanismAnimation {

    private static final float DEFAULT_BACK_OVERSHOOT = 1.70158f;

    private TwilightMechanismAnimation() {
    }

    /**
     * Clamps {@code t} into {@code [0.0f, 1.0f]}. {@code NaN} is treated as {@code 0.0f}.
     */
    public static float clamp01(float t) {
        if (Float.isNaN(t) || t <= 0.0f) {
            return 0.0f;
        }
        return Math.min(t, 1.0f);
    }

    /**
     * Smoothly decelerating cubic ease-out curve for damped mechanical returns.
     */
    public static float easeOutCubic(float t) {
        float x = clamp01(t);
        float inv = 1.0f - x;
        return 1.0f - inv * inv * inv;
    }

    /**
     * Tactile ease-out-back curve with overshoot past 1.0 before settling cleanly at 1.0.
     */
    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        if (x == 0.0f) {
            return 0.0f;
        }
        if (x == 1.0f) {
            return 1.0f;
        }
        float c1 = Math.max(0.0f, Float.isNaN(overshoot) ? DEFAULT_BACK_OVERSHOOT : overshoot);
        float c3 = c1 + 1.0f;
        float shifted = x - 1.0f;
        return 1.0f + c3 * shifted * shifted * shifted + c1 * shifted * shifted;
    }

    public static float easeOutBack(float t) {
        return easeOutBack(t, DEFAULT_BACK_OVERSHOOT);
    }

    /**
     * Smooth S-curve cubic ease-in-out for organic settle transitions.
     */
    public static float easeInOutCubic(float t) {
        float x = clamp01(t);
        if (x < 0.5f) {
            return 4.0f * x * x * x;
        }
        float inv = -2.0f * x + 2.0f;
        return 1.0f - (inv * inv * inv) * 0.5f;
    }

    /**
     * Damped harmonic spring impulse {@code exp(-damping * t) * sin(frequency * t)}.
     * Produces tactile press-impact micro-tremor and settle bounce.
     */
    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        if (elapsedTicks <= 0.0f || Float.isNaN(elapsedTicks)) {
            return 0.0f;
        }
        double decay = Math.exp(-damping * elapsedTicks);
        return (float) (decay * Math.sin(frequency * elapsedTicks));
    }

    /**
     * Smooth harmonic breathing pulse in {@code [0.0f, 1.0f]} for active energy cores and firefly luminescence.
     */
    public static float breathingPulse(float ageTicks, float frequency) {
        if (Float.isNaN(ageTicks)) {
            return 0.0f;
        }
        return 0.5f + 0.5f * (float) Math.sin(ageTicks * frequency);
    }

    /**
     * Solves the articulated pose for a Twilight Forest Boss Trophy button.
     *
     * @param progress   smoothly interpolated progress in {@code [0, 1]} (0 = idle, 1 = pressed)
     * @param phaseTicks ticks elapsed since the most recent press/release edge (with partialTick)
     * @param ageTicks   continuous client age ticks (with partialTick) for living roar/breathing micro-motion
     * @param pressed    current logical pressed state
     * @return immutable articulated trophy pose
     */
    public static BossTrophyPose solveBossTrophyPose(
            float progress,
            float phaseTicks,
            float ageTicks,
            boolean pressed
    ) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float age = Math.max(0.0f, ageTicks);

        float eased = pressed ? easeOutBack(p, 1.85f) : easeOutCubic(p);
        float impactSpring = dampedSpringImpulse(t, 1.45f, 0.34f);

        // Plaque has a crisp subtle recoil into the wall on press impact
        float plaqueRecoilPx = (pressed ? 0.28f : -0.16f) * impactSpring;

        // Head pushes inward (+Z toward wall) by ~1.5px, tilts upward ~17 deg, and shudders during its roar
        float roarTremor = p > 0.02f
                ? p * (float) (Math.sin(age * 1.85) * 1.45 + Math.sin(age * 3.6) * 0.55)
                : 0.0f;
        float headRecessPx = 1.45f * eased + (pressed ? 0.35f * impactSpring : -0.18f * impactSpring);
        float headPitchDeg = 17.5f * eased + (pressed ? 4.2f * impactSpring : -2.6f * impactSpring) + roarTremor;
        float headRollDeg = (pressed ? 2.4f : -1.5f) * dampedSpringImpulse(t, 1.65f, 0.30f)
                + p * (float) Math.sin(age * 0.95) * 1.1f;

        // Subtle squash-and-stretch impulse on press
        float squash = (pressed ? 0.048f : -0.032f) * dampedSpringImpulse(t, 1.25f, 0.42f);
        float headScaleY = 1.0f + squash;
        float headScaleXZ = 1.0f - squash * 0.45f;

        // Articulated lower jaw snaps open with overshoot and chatters gently during roar
        float jawEase = pressed ? easeOutBack(p, 2.10f) : easeInOutCubic(p);
        float jawChatter = p > 0.05f
                ? p * (float) (Math.sin(age * 2.4) * 3.1 + Math.sin(age * 4.9) * 1.2)
                : 0.0f;
        float jawOpenDeg = Math.max(0.0f, 26.0f * jawEase + (pressed ? 5.0f * impactSpring : 0.0f) + jawChatter);

        float glowIntensity = clamp01(p * (0.78f + 0.22f * breathingPulse(age, 0.45f)));

        return new BossTrophyPose(
                plaqueRecoilPx,
                headRecessPx,
                headPitchDeg,
                headRollDeg,
                headScaleXZ,
                headScaleY,
                jawOpenDeg,
                glowIntensity
        );
    }

    /**
     * Solves the animated energy core pose for the Carminite Reactor secret button.
     */
    public static CarminiteReactorPose solveCarminiteReactorPose(
            float progress,
            float phaseTicks,
            float ageTicks,
            boolean pressed
    ) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float age = Math.max(0.0f, ageTicks);

        float eased = pressed ? easeOutBack(p, 2.15f) : easeOutCubic(p);
        float spring = dampedSpringImpulse(t, 1.60f, 0.28f);
        float pulseWave = breathingPulse(age, 0.55f);

        // Protruding core pops out ~1.15 px with overshoot and pulses rhythmically
        float coreExtensionPx = Math.max(0.0f, 1.15f * eased + (pressed ? 0.28f * spring : 0.0f));
        float coreScale = 0.86f + 0.14f * eased + p * (0.075f * (pulseWave - 0.5f) * 2.0f)
                + (pressed ? 0.045f * spring : 0.0f);
        float coreTwistDeg = p * (float) Math.sin(age * 0.35) * 4.5f
                + (pressed ? 3.5f * dampedSpringImpulse(t, 1.9f, 0.35f) : 0.0f);
        float glowIntensity = clamp01(p * (0.72f + 0.28f * pulseWave));

        return new CarminiteReactorPose(coreExtensionPx, coreScale, coreTwistDeg, glowIntensity);
    }

    /**
     * Solves the articulated pose for Firefly Jar and Cicada Jar buttons.
     */
    public static JarPose solveJarPose(
            TwilightJarButton.JarType jarType,
            float progress,
            float phaseTicks,
            float ageTicks,
            boolean pressed
    ) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float age = Math.max(0.0f, ageTicks);

        float corkEase = pressed ? easeOutBack(p, 1.90f) : easeOutCubic(p);
        float impactSpring = dampedSpringImpulse(t, 1.50f, 0.34f);

        // Cork lid depresses smoothly downward by 1.5 px with tactile overshoot & tiny tilt
        float corkDepressPx = 1.50f * corkEase + (pressed ? 0.24f * impactSpring : -0.14f * impactSpring);
        float corkTiltDeg = (pressed ? 4.5f : -2.5f) * dampedSpringImpulse(t, 1.75f, 0.32f);

        // Jar body experiences subtle glass recoil squash on click
        float jarSquash = (pressed ? -0.042f : 0.026f) * dampedSpringImpulse(t, 1.35f, 0.44f);
        float jarScaleY = 1.0f + jarSquash;
        float jarScaleXZ = 1.0f - jarSquash * 0.45f;

        if (jarType == TwilightJarButton.JarType.FIREFLY) {
            // Firefly floats continuously in a serene figure-8 orbit, leaping excitedly when pressed
            float idleBob = (float) Math.sin(age * 0.14) * 0.75f;
            float excitedLeap = p * (1.35f + (float) Math.sin(age * 0.65) * 0.85f)
                    + (pressed ? 0.55f * impactSpring : 0.0f);
            float critterOffsetY = idleBob + excitedLeap;
            float orbitAmp = 0.55f + p * 0.65f;
            float critterOffsetX = (float) Math.sin(age * 0.11) * orbitAmp;
            float critterOffsetZ = (float) Math.sin(age * 0.22) * orbitAmp * 0.65f;
            float critterYawDeg = (float) Math.sin(age * 0.09) * 28.0f + p * (float) Math.sin(age * 0.45) * 42.0f;
            float critterScale = 1.0f + 0.08f * breathingPulse(age, 0.22f) + p * 0.18f;
            float glowIntensity = clamp01(0.62f + 0.18f * breathingPulse(age, 0.20f) + p * 0.20f);
            return new JarPose(
                    jarScaleXZ,
                    jarScaleY,
                    corkDepressPx,
                    corkTiltDeg,
                    critterOffsetX,
                    critterOffsetY,
                    critterOffsetZ,
                    critterYawDeg,
                    critterScale,
                    glowIntensity
            );
        }

        // Cicada rests quietly with subtle breathing, then buzzes & hops rapidly when pressed
        float buzzFreq = 2.85f;
        float chirpBuzzX = p * (float) Math.sin(age * buzzFreq) * 0.48f;
        float chirpBuzzZ = p * (float) Math.cos(age * buzzFreq * 1.15f) * 0.36f;
        float chirpHopY = (float) Math.sin(age * 0.10) * 0.18f
                + p * (0.85f + Math.abs((float) Math.sin(age * 0.85)) * 0.55f)
                + (pressed ? 0.35f * impactSpring : 0.0f);
        float critterYawDeg = p * (float) Math.sin(age * 1.95) * 16.0f;
        float critterScale = 1.0f + p * (0.10f + 0.05f * breathingPulse(age, 1.4f));
        float glowIntensity = clamp01(p * (0.55f + 0.30f * breathingPulse(age, 0.9f)));

        return new JarPose(
                jarScaleXZ,
                jarScaleY,
                corkDepressPx,
                corkTiltDeg,
                chirpBuzzX,
                chirpHopY,
                chirpBuzzZ,
                critterYawDeg,
                critterScale,
                glowIntensity
        );
    }

    /**
     * Immutable articulated pose for a Twilight Forest Boss Trophy button.
     */
    public record BossTrophyPose(
            float plaqueRecoilPx,
            float headRecessPx,
            float headPitchDeg,
            float headRollDeg,
            float headScaleXZ,
            float headScaleY,
            float jawOpenDeg,
            float glowIntensity
    ) {
        public static final BossTrophyPose REST = new BossTrophyPose(
                0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f
        );
    }

    /**
     * Immutable pulsing core pose for the Carminite Reactor secret button.
     */
    public record CarminiteReactorPose(
            float coreExtensionPx,
            float coreScale,
            float coreTwistDeg,
            float glowIntensity
    ) {
        public static final CarminiteReactorPose REST = new CarminiteReactorPose(
                0.0f, 0.86f, 0.0f, 0.0f
        );
    }

    /**
     * Immutable articulated pose for Firefly Jar and Cicada Jar buttons.
     */
    public record JarPose(
            float jarScaleXZ,
            float jarScaleY,
            float corkDepressPx,
            float corkTiltDeg,
            float critterOffsetX,
            float critterOffsetY,
            float critterOffsetZ,
            float critterYawDeg,
            float critterScale,
            float glowIntensity
    ) {
        public static final JarPose REST = new JarPose(
                1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f
        );
    }
}
//?}
