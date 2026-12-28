package net.larsmans.infinitybuttons.compat.create;

//? if neoforge && <1.21.4 {
import com.simibubi.create.api.contraption.BlockMovementChecks;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
//?}

public final class CreateContraptionCompat {

    private CreateContraptionCompat() {
    }

    //? if neoforge && <1.21.4 {
    public static void registerMovementChecks() {
        BlockMovementChecks.registerBrittleCheck(state -> toCheckResult(checkBrittle(state)));
        BlockMovementChecks.registerMovementAllowedCheck((state, world, pos) -> toCheckResult(checkMovementAllowed(state)));
        BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> toCheckResult(checkAttached(state, direction)));
    }

    private static BlockMovementChecks.CheckResult toCheckResult(@Nullable Boolean decision) {
        if (decision == null) {
            return BlockMovementChecks.CheckResult.PASS;
        }
        return BlockMovementChecks.CheckResult.of(decision);
    }

    public static boolean isStandaloneMovableBlock(Block block) {
        return block instanceof AbstractSecretButton || block instanceof TwilightJarButton;
    }

    @Nullable
    public static Boolean checkBrittle(BlockState state) {
        Block block = state.getBlock();
        if (isStandaloneMovableBlock(block)) {
            return Boolean.FALSE;
        }
        if (block instanceof AttachedButtonBlock) {
            return Boolean.TRUE;
        }
        return null;
    }

    @Nullable
    public static Boolean checkMovementAllowed(BlockState state) {
        Block block = state.getBlock();
        if (isStandaloneMovableBlock(block) || block instanceof AttachedButtonBlock) {
            return Boolean.TRUE;
        }
        return null;
    }

    @Nullable
    public static Boolean checkAttached(BlockState state, Direction direction) {
        Block block = state.getBlock();
        if (isStandaloneMovableBlock(block)) {
            return Boolean.FALSE;
        }
        if (block instanceof AttachedButtonBlock attachedButton) {
            return attachedButton.getAttachmentDirection(state) == direction;
        }
        return null;
    }
    //?}
}
