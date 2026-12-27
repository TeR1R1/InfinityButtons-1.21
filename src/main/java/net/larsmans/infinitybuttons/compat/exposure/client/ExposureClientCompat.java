package net.larsmans.infinitybuttons.compat.exposure.client;

import net.larsmans.infinitybuttons.compat.exposure.ExposureBlockEntities;
//? if fabric {
/*import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
*///?}
//? if neoforge {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

/**
 * Client-only registration helper for Exposure optical {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer}s.
 * Strictly isolated under {@code .../client/...} to preserve dedicated-server safety.
 */
public final class ExposureClientCompat {

    private ExposureClientCompat() {
    }

    //? if neoforge {
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ExposureBlockEntities.OPTICAL_BUTTON.get(),
                ExposureOpticalBlockEntityRenderer::new
        );
    }
    //?}

    //? if fabric {
    /*public static void registerBlockEntityRenderers() {
        BlockEntityRenderers.register(
                ExposureBlockEntities.OPTICAL_BUTTON.get(),
                ExposureOpticalBlockEntityRenderer::new
        );
    }
    *///?}
}
