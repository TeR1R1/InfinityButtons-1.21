package net.larsmans.infinitybuttons.compat.supplementaries;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight client-animated {@link BlockEntity} for Supplementaries decorative mechanism buttons.
 * Runs exclusively via a client-side ticker (zero server tick overhead) to track smooth
 * {@code partialTick}-interpolated press/sustain/release animation clocks and trigger staged
 * client-side particle choreography and subtle secondary sound layers.
 */
public class SupplementariesMechanismBlockEntity extends BlockEntity {

    private static final float SETTLED_RELEASE_TICKS = 20.0f;

    private boolean initialized;
    private boolean lastPressed;
    private float activeTicks;
    private float prevActiveTicks;
    private float releaseTicks = SETTLED_RELEASE_TICKS;
    private float prevReleaseTicks = SETTLED_RELEASE_TICKS;

    public SupplementariesMechanismBlockEntity(BlockPos pos, BlockState state) {
        this(SupplementariesBlockEntities.MECHANISM_BUTTON.get(), pos, state);
    }

    SupplementariesMechanismBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            SupplementariesMechanismBlockEntity blockEntity
    ) {
        if (!(state.getBlock() instanceof SupplementariesMechanismButton button)) {
            return;
        }
        boolean pressed = state.getValue(SupplementariesMechanismButton.PRESSED);

        if (!blockEntity.initialized) {
            blockEntity.initialized = true;
            blockEntity.lastPressed = pressed;
            if (pressed) {
                blockEntity.activeTicks = MechanismAnimationCurves.HOURGLASS_FLIP_DURATION;
                blockEntity.prevActiveTicks = blockEntity.activeTicks;
                blockEntity.releaseTicks = SETTLED_RELEASE_TICKS;
                blockEntity.prevReleaseTicks = SETTLED_RELEASE_TICKS;
            } else {
                blockEntity.activeTicks = 0.0f;
                blockEntity.prevActiveTicks = 0.0f;
                blockEntity.releaseTicks = SETTLED_RELEASE_TICKS;
                blockEntity.prevReleaseTicks = SETTLED_RELEASE_TICKS;
            }
            return;
        }

        if (pressed && !blockEntity.lastPressed) {
            // Rising edge: button was just pressed
            blockEntity.activeTicks = 0.0f;
            blockEntity.prevActiveTicks = 0.0f;
            button.onClientPressStart(level, pos, state);
        } else if (!pressed && blockEntity.lastPressed) {
            // Falling edge: button just released
            blockEntity.releaseTicks = 0.0f;
            blockEntity.prevReleaseTicks = 0.0f;
            button.onClientReleaseStart(level, pos, state);
        }

        blockEntity.lastPressed = pressed;

        if (pressed) {
            blockEntity.prevActiveTicks = blockEntity.activeTicks;
            blockEntity.activeTicks += 1.0f;
            int tickIndex = (int) blockEntity.activeTicks;
            button.onClientActiveTick(level, pos, state, tickIndex);
        } else {
            blockEntity.prevReleaseTicks = blockEntity.releaseTicks;
            if (blockEntity.releaseTicks < SETTLED_RELEASE_TICKS) {
                blockEntity.releaseTicks += 1.0f;
            }
        }
    }

    public float getInterpolatedActiveTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevActiveTicks, this.activeTicks);
    }

    public float getInterpolatedReleaseTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevReleaseTicks, this.releaseTicks);
    }

    public boolean isAnimationInitialized() {
        return this.initialized;
    }
}
