package net.larsmans.infinitybuttons.client.animation;

import java.util.Objects;

/**
 * Immutable physical animation profile defining timing, press/release easing curves,
 * and surface-anchored deformation parameters for a {@link ButtonAnimationCategory}.
 * Pure Java with zero Minecraft client dependencies for deterministic JUnit verification.
 */
public record ButtonAnimationProfile(
        ButtonAnimationCategory category,
        int pressDurationTicks,
        int releaseDurationTicks,
        EasingCurves.EasingType pressEasing,
        EasingCurves.EasingType releaseEasing,
        float pressStartStretch,
        float releaseStartCompression,
        float lateralSquash,
        boolean allowReleaseOvershoot
) {
    public ButtonAnimationProfile {
        category = Objects.requireNonNull(category, "category");
        pressDurationTicks = Math.max(1, pressDurationTicks);
        releaseDurationTicks = Math.max(1, releaseDurationTicks);
        pressEasing = Objects.requireNonNull(pressEasing, "pressEasing");
        releaseEasing = Objects.requireNonNull(releaseEasing, "releaseEasing");
        pressStartStretch = Math.max(0.0f, pressStartStretch);
        releaseStartCompression = Math.max(0.0f, releaseStartCompression);
        lateralSquash = Math.max(0.0f, lateralSquash);
    }

    /**
     * Evaluates the press curve at normalized progress {@code rawProgress in [0, 1]}.
     */
    public float evaluatePress(float rawProgress) {
        return this.pressEasing.evaluate(rawProgress);
    }

    /**
     * Evaluates the release curve at normalized progress {@code rawProgress in [0, 1]}.
     */
    public float evaluateRelease(float rawProgress) {
        return this.releaseEasing.evaluate(rawProgress);
    }

    /**
     * Converts this category profile into a {@link ClientButtonAnimationRenderer.PressAnimationProfile}
     * for surface-anchored simple-button rendering.
     */
    public ClientButtonAnimationRenderer.PressAnimationProfile toPressAnimationProfile() {
        return new ClientButtonAnimationRenderer.PressAnimationProfile(
                this.pressStartStretch,
                this.releaseStartCompression,
                this.lateralSquash
        );
    }
}
