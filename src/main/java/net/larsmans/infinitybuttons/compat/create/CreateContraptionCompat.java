package net.larsmans.infinitybuttons.compat.create;

//? if neoforge && <1.21.4 {
import com.simibubi.create.api.contraption.BlockMovementChecks;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.minecraft.world.level.block.Block;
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
            if (block instanceof AttachedButtonBlock) {
                return BlockMovementChecks.CheckResult.SUCCESS;
            }
            return BlockMovementChecks.CheckResult.PASS;
        });

        BlockMovementChecks.registerMovementAllowedCheck((state, world, pos) -> {
            Block block = state.getBlock();
            if (block instanceof AbstractSecretButton || block instanceof AttachedButtonBlock) {
                return BlockMovementChecks.CheckResult.SUCCESS;
            }
            return BlockMovementChecks.CheckResult.PASS;
        });

        BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
            Block block = state.getBlock();
            if (block instanceof AbstractSecretButton) {
                return BlockMovementChecks.CheckResult.FAIL;
            }
            if (block instanceof AttachedButtonBlock attachedButton) {
                return BlockMovementChecks.CheckResult.of(attachedButton.getAttachmentDirection(state) == direction);
            }
            return BlockMovementChecks.CheckResult.PASS;
        });
    }
    //?}
}
