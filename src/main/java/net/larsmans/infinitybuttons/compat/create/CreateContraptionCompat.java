package net.larsmans.infinitybuttons.compat.create;

//? if neoforge && <1.21.4 {
import com.simibubi.create.api.contraption.BlockMovementChecks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractWallButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
//?}

public final class CreateContraptionCompat {

    private CreateContraptionCompat() {
    }

    //? if neoforge && <1.21.4 {
    public static void registerMovementChecks() {
        BlockMovementChecks.registerBrittleCheck(state -> {
            Block block = state.getBlock();
            if (block instanceof AbstractSecretButton) {
                return BlockMovementChecks.CheckResult.FAIL;
            }
            if (isAttachedInfinityButton(block)) {
                return BlockMovementChecks.CheckResult.SUCCESS;
            }
            return BlockMovementChecks.CheckResult.PASS;
        });

        BlockMovementChecks.registerMovementAllowedCheck((state, world, pos) -> {
            Block block = state.getBlock();
            if (block instanceof AbstractSecretButton || isAttachedInfinityButton(block)) {
                return BlockMovementChecks.CheckResult.SUCCESS;
            }
            return BlockMovementChecks.CheckResult.PASS;
        });

        BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
            Block block = state.getBlock();
            if (block instanceof AbstractSecretButton) {
                return BlockMovementChecks.CheckResult.FAIL;
            }
            if (block instanceof SafeEmergencyButton || block instanceof EmergencyButton || block instanceof CreateMechanicalButton) {
                return BlockMovementChecks.CheckResult.of(isFaceAttachedTowards(state, direction));
            }
            if (block instanceof LanternButton) {
                return BlockMovementChecks.CheckResult.of(direction == Direction.UP);
            }
            if (block instanceof WallTorchButton) {
                return BlockMovementChecks.CheckResult.of(state.getValue(WallTorchButton.FACING) == direction.getOpposite());
            }
            if (block instanceof TorchButton) {
                return BlockMovementChecks.CheckResult.of(direction == Direction.DOWN);
            }
            if (block instanceof RedstoneWallTorchButton) {
                return BlockMovementChecks.CheckResult.of(state.getValue(RedstoneWallTorchButton.FACING) == direction.getOpposite());
            }
            if (block instanceof RedstoneTorchButton) {
                return BlockMovementChecks.CheckResult.of(direction == Direction.DOWN);
            }
            if (block instanceof AbstractWallButton) {
                return BlockMovementChecks.CheckResult.of(state.getValue(AbstractWallButton.FACING) == direction.getOpposite());
            }
            return BlockMovementChecks.CheckResult.PASS;
        });
    }

    private static boolean isAttachedInfinityButton(Block block) {
        return block instanceof SafeEmergencyButton
                || block instanceof EmergencyButton
                || block instanceof CreateMechanicalButton
                || block instanceof LanternButton
                || block instanceof TorchButton
                || block instanceof RedstoneTorchButton
                || block instanceof AbstractWallButton;
    }

    private static boolean isFaceAttachedTowards(BlockState state, Direction direction) {
        AttachFace attachFace = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE);
        return switch (attachFace) {
            case CEILING -> direction == Direction.UP;
            case FLOOR -> direction == Direction.DOWN;
            case WALL -> state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING) == direction.getOpposite();
        };
    }
    //?}
}
