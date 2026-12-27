package net.larsmans.infinitybuttons.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client-only mixin on {@link SectionCompiler} that skips static chunk-mesh baking for tracked
 * Infinity Buttons coordinates while a dynamic {@link ClientButtonAnimationRenderer} animation is active,
 * preventing dual-model ghosting and Z-fighting across NeoForge and Fabric (1.21.1 / 1.21.4 / 1.21.5).
 */
@Mixin(SectionCompiler.class)
public abstract class SectionCompilerAnimationMixin {

    @WrapOperation(
            //? if neoforge {
            method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
            //?} else {
            /*method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
            *///?}
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"
            )
    )
    private RenderShape infinitybuttons$skipStaticModelForAnimatingButton(
            BlockState state,
            Operation<RenderShape> original,
            @Local(argsOnly = true) RenderChunkRegion region,
            @Local(ordinal = 2) BlockPos pos
    ) {
        RenderShape shape = original.call(state);
        if (shape == RenderShape.MODEL
                && ClientButtonAnimationRenderer.shouldHideStaticBlockModel(region, pos, state)) {
            return RenderShape.INVISIBLE;
        }
        return shape;
    }
}
