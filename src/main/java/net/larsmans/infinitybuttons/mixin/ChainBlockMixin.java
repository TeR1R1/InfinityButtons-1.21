package net.larsmans.infinitybuttons.mixin;

import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.5 {
/*import net.minecraft.server.level.ServerLevel;
*///?}
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.4 {
/*import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.Nullable;
*///?}
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.5 {
/*import org.spongepowered.asm.mixin.Unique;
*///?}
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.larsmans.infinitybuttons.InfinityButtonsUtil.checkChains;

@Mixin(BlockBehaviour.class)
public abstract class ChainBlockMixin {

    @Inject(method = "getSignal", at = @At("RETURN"), cancellable = true)
    private void infinitybuttons$getSignal(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction,
            CallbackInfoReturnable<Integer> cir
    ) {
        if ((Object) this instanceof ChainBlock
                && direction == Direction.DOWN
                && InfinityButtonsUtil.isPoweredTopLanternButtonChain(state, level, pos)) {
            cir.setReturnValue(Math.max(cir.getReturnValueI(), 15));
        }
    }

    @Inject(method = "getDirectSignal", at = @At("RETURN"), cancellable = true)
    private void infinitybuttons$getDirectSignal(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction,
            CallbackInfoReturnable<Integer> cir
    ) {
        if ((Object) this instanceof ChainBlock
                && direction == Direction.DOWN
                && InfinityButtonsUtil.isPoweredTopLanternButtonChain(state, level, pos)) {
            cir.setReturnValue(Math.max(cir.getReturnValueI(), 15));
        }
    }

    // Update the top chain too if this chain is updated. If this is the top chain, update the redstone power positions.
    //? if >=1.21.4 {
    /*@Inject(method = "neighborChanged", at = @At("TAIL"))
    private void infinitybuttons$neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block sourceBlock,
            @Nullable Orientation orientation,
            boolean movedByPiston,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof ChainBlock self)
                || state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
            return;
        }
        if (!(sourceBlock instanceof LanternButton) && InfinityButtonsUtil.findHangingLanternButton(level, pos) == null) {
            return;
        }
        int distance = checkChains(level, pos);
        if (distance > 0) {
            level.neighborChanged(pos.above(distance), self, orientation);
        } else {
            level.neighborChanged(pos.above(), self, orientation);
            level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN, orientation);
        }
    }
    *///?} else {
    @Inject(method = "neighborChanged", at = @At("TAIL"))
    private void infinitybuttons$neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block sourceBlock,
            BlockPos sourcePos,
            boolean movedByPiston,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof ChainBlock self)
                || state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
            return;
        }
        if (!(sourceBlock instanceof LanternButton) && InfinityButtonsUtil.findHangingLanternButton(level, pos) == null) {
            return;
        }
        int distance = checkChains(level, pos);
        if (distance > 0) {
            level.neighborChanged(pos.above(distance), self, pos);
        } else {
            level.neighborChanged(pos.above(), self, pos);
            level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN);
        }
    }
    //?}

    // Update the redstone power positions if a chain in a LanternButton column is removed or rotated off the Y axis.
    //? if >=1.21.5 {
    /*@Inject(method = "affectNeighborsAfterRemoval", at = @At("TAIL"))
    private void infinitybuttons$affectNeighborsAfterRemoval(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            boolean movedByPiston,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof ChainBlock self)
                || state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
            return;
        }
        this.infinitybuttons$updateTopChainNeighbors(level, pos, self);
    }

    @Inject(method = "onPlace", at = @At("TAIL"))
    private void infinitybuttons$onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean movedByPiston,
            CallbackInfo ci
    ) {
        if (level.isClientSide
                || !((Object) this instanceof ChainBlock self)
                || !oldState.is(self)
                || oldState.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y
                || state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) {
            return;
        }
        this.infinitybuttons$updateTopChainNeighbors(level, pos, self);
    }

    @Unique
    private void infinitybuttons$updateTopChainNeighbors(Level level, BlockPos pos, ChainBlock self) {
        if (InfinityButtonsUtil.findHangingLanternButton(level, pos) == null) {
            return;
        }
        int distance = checkChains(level, pos);
        if (distance == 0) {
            level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN, null);
        } else {
            BlockPos topChainPos = pos.above(distance);
            level.updateNeighborsAt(topChainPos, self);
            level.updateNeighborsAtExceptFromFacing(topChainPos.above(), self, Direction.DOWN, null);
        }
    }
    *///?} else {
    @Inject(method = "onRemove", at = @At("TAIL"))
    private void infinitybuttons$onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof ChainBlock self)
                || state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
            return;
        }
        if (state.is(newState.getBlock()) && newState.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) {
            return;
        }
        if (InfinityButtonsUtil.findHangingLanternButton(level, pos) == null) {
            return;
        }
        int distance = checkChains(level, pos);
        if (distance == 0) {
            //? if >=1.21.4 {
            /*level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN, null);
            *///?} else {
            level.updateNeighborsAtExceptFromFacing(pos.above(), self, Direction.DOWN);
            //?}
        } else {
            BlockPos topChainPos = pos.above(distance);
            level.updateNeighborsAt(topChainPos, self);
            //? if >=1.21.4 {
            /*level.updateNeighborsAtExceptFromFacing(topChainPos.above(), self, Direction.DOWN, null);
            *///?} else {
            level.updateNeighborsAtExceptFromFacing(topChainPos.above(), self, Direction.DOWN);
            //?}
        }
    }
    //?}
}
