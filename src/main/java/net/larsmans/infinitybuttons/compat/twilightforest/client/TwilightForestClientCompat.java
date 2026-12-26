package net.larsmans.infinitybuttons.compat.twilightforest.client;

//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlockEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-only registration helper for Twilight Forest mechanism
 * {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer}s.
 * Strictly isolated under {@code .../client/...} to preserve dedicated-server safety.
 */
public final class TwilightForestClientCompat {

    private TwilightForestClientCompat() {
    }

    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                TwilightForestBlockEntities.MECHANISM_BUTTON.get(),
                TwilightMechanismBlockEntityRenderer::new
        );
    }
}
//?}
