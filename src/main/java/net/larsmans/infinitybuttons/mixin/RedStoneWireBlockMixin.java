package net.larsmans.infinitybuttons.mixin;

//? if fabric {
/*import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedStoneWireBlock.class)
public abstract class RedStoneWireBlockMixin {

    @Inject(
            method = "getConnectingSide(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Lnet/minecraft/world/level/block/state/properties/RedstoneSide;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void infinitybuttons$getConnectingSide(
            BlockGetter level,
            BlockPos pos,
            Direction direction,
            boolean nonNormalCubeAbove,
            CallbackInfoReturnable<RedstoneSide> cir
    ) {
        if (cir.getReturnValue() == RedstoneSide.NONE && direction != null) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (InfinityButtonsUtil.isTopLanternButtonChain(neighborState, level, neighborPos)) {
                cir.setReturnValue(RedstoneSide.SIDE);
            }
        }
    }
}
*///?}
