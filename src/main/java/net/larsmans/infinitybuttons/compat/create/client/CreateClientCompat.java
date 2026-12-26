package net.larsmans.infinitybuttons.compat.create.client;

import net.larsmans.infinitybuttons.compat.create.CreateBlockEntities;
//? if fabric {
/*import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
*///?}
//? if neoforge {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

/**
 * Client-only registration helper for Create mechanical {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer}s.
 * Strictly isolated under {@code .../client/...} to preserve dedicated-server safety.
 */
public final class CreateClientCompat {

    private CreateClientCompat() {
    }

    //? if neoforge {
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                CreateBlockEntities.MECHANICAL_BUTTON.get(),
                CreateMechanicalBlockEntityRenderer::new
        );
    }
    //?}

    //? if fabric {
    /*public static void registerBlockEntityRenderers() {
        BlockEntityRenderers.register(
                CreateBlockEntities.MECHANICAL_BUTTON.get(),
                CreateMechanicalBlockEntityRenderer::new
        );
    }
    *///?}
}
