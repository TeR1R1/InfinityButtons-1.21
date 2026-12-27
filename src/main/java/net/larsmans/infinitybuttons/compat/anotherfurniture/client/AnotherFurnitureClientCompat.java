package net.larsmans.infinitybuttons.compat.anotherfurniture.client;

import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlockEntities;
//? if fabric {
/*import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
*///?}
//? if neoforge {
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//?}

/**
 * Client-only registration helper for Another Furniture mechanism
 * {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer}s.
 * Strictly isolated under {@code .../client/...} to preserve dedicated-server safety.
 */
public final class AnotherFurnitureClientCompat {

    private AnotherFurnitureClientCompat() {
    }

    //? if neoforge {
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                AnotherFurnitureBlockEntities.MECHANISM_BUTTON.get(),
                AnotherFurnitureMechanismBlockEntityRenderer::new
        );
    }
    //?}

    //? if fabric {
    /*public static void registerBlockEntityRenderers() {
        BlockEntityRenderers.register(
                AnotherFurnitureBlockEntities.MECHANISM_BUTTON.get(),
                AnotherFurnitureMechanismBlockEntityRenderer::new
        );
    }
    *///?}
}
