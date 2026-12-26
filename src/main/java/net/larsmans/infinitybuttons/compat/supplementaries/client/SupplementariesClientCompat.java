package net.larsmans.infinitybuttons.compat.supplementaries.client;

import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlockEntities;
//? if fabric {
/*import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
*///?}
//? if neoforge {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

/**
 * Client-only registration helper for Supplementaries mechanism {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer}s.
 * Strictly isolated under {@code .../client/...} to preserve dedicated-server safety.
 */
public final class SupplementariesClientCompat {

    private SupplementariesClientCompat() {
    }

    //? if neoforge {
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                SupplementariesBlockEntities.MECHANISM_BUTTON.get(),
                SupplementariesMechanismBlockEntityRenderer::new
        );
    }
    //?}

    //? if fabric {
    /*public static void registerBlockEntityRenderers() {
        BlockEntityRenderers.register(
                SupplementariesBlockEntities.MECHANISM_BUTTON.get(),
                SupplementariesMechanismBlockEntityRenderer::new
        );
    }
    *///?}
}
