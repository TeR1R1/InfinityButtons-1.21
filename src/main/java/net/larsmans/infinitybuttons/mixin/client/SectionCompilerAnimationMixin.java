package net.larsmans.infinitybuttons.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.ClientRenderPipelineCompat;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client-only mixin on {@link SectionCompiler} that skips static chunk-mesh baking for tracked
 * Infinity Buttons coordinates while a dynamic {@link ClientButtonAnimationRenderer} animation is active,
 * preventing dual-model ghosting and Z-fighting across NeoForge and Fabric (1.21.1 / 1.21.4 / 1.21.5).
 *
 * <p>Uses {@code require = 0} and captures loop coordinates from {@link RenderChunkRegion#getBlockState(BlockPos)}
 * via MixinExtras {@link Share} with {@link SectionPos} bounds validation so local variable table
 * reordering or custom chunk compilers (Sodium, Embeddium, Indigo, Continuity) never cause startup crashes
 * or misidentified coordinates.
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
                    target = "Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            ),
            require = 0
    )
    private BlockState infinitybuttons$captureCompilingBlockPos(
            RenderChunkRegion instance,
            BlockPos pos,
            Operation<BlockState> original,
            @Local(argsOnly = true) SectionPos sectionPos,
            @Share("infinitybuttons_blockPos") LocalRef<BlockPos> capturedPos,
            @Share("infinitybuttons_blockState") LocalRef<BlockState> capturedState
    ) {
        BlockState state = original.call(instance, pos);
        if (ClientButtonAnimationRenderer.isPosWithinSection(sectionPos, pos)) {
            capturedPos.set(pos);
            capturedState.set(state);
        }
        return state;
    }

    @WrapOperation(
            //? if neoforge {
            method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
            //?} else {
            /*method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
            *///?}
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"
            ),
            require = 0
    )
    private RenderShape infinitybuttons$skipStaticModelForAnimatingButton(
            BlockState state,
            Operation<RenderShape> original,
            @Local(argsOnly = true) SectionPos sectionPos,
            @Local(argsOnly = true) RenderChunkRegion region,
            @Share("infinitybuttons_blockPos") LocalRef<BlockPos> capturedPos,
            @Share("infinitybuttons_blockState") LocalRef<BlockState> capturedState
    ) {
        ClientRenderPipelineCompat.onVanillaSectionCompilerHookObserved();
        RenderShape shape = original.call(state);
        if (shape == RenderShape.MODEL && capturedState.get() == state) {
            BlockPos pos = capturedPos.get();
            if (ClientButtonAnimationRenderer.shouldHideStaticBlockModel(region, sectionPos, pos, state)) {
                return RenderShape.INVISIBLE;
            }
        }
        return shape;
    }
}
