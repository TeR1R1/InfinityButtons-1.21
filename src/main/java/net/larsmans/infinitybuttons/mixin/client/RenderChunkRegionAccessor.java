package net.larsmans.infinitybuttons.mixin.client;

import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Client-only accessor exposing the backing {@link Level} of a {@link RenderChunkRegion}
 * so chunk section compilation can resolve the exact dimension key without accessing main-thread state.
 */
@Mixin(RenderChunkRegion.class)
public interface RenderChunkRegionAccessor {

    @Accessor("level")
    Level infinitybuttons$getLevel();
}
