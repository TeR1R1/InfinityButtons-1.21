package net.larsmans.infinitybuttons.compat.twilightforest.client;

//? if neoforge {
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;

/**
 * Client-only registration helper for Twilight Forest zero-{@code BlockEntity}
 * {@link net.larsmans.infinitybuttons.client.animation.ArticulatedButtonRenderer} hooks.
 * Strictly isolated under {@code .../client/...} to preserve dedicated-server safety.
 */
public final class TwilightForestClientCompat {

    private TwilightForestClientCompat() {
    }

    public static void registerArticulatedRenderers() {
        ClientButtonAnimationRenderer.registerPriorityArticulatedRenderer(new TwilightMechanismArticulatedRenderer());
    }
}
//?}
