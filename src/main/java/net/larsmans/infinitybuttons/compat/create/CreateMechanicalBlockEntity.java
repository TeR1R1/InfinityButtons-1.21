package net.larsmans.infinitybuttons.compat.create;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight client-ticked BlockEntity driving smooth {@code partialTick}-interpolated
 * nonlinear kinetic animations and staged particle/sound feedback for Create mechanical buttons.
 * Strictly free of {@code net.minecraft.client.*} and {@code com.simibubi.create.*} references.
 */
public class CreateMechanicalBlockEntity extends BlockEntity {

    private static final float SETTLED_TICKS = 60.0f;
    private static final int RELEASE_AFTERGLOW_TICKS = 14;

    private float prevActiveTicks;
    private float activeTicks;
    private float prevReleaseTicks;
    private float releaseTicks;
    private boolean lastPressed;
    private int afterglowTicks;

    public CreateMechanicalBlockEntity(BlockPos pos, BlockState state) {
        this(CreateBlockEntities.MECHANICAL_BUTTON.get(), pos, state);
    }

    CreateMechanicalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        boolean initialPressed = state.hasProperty(CreateMechanicalButton.PRESSED)
                && state.getValue(CreateMechanicalButton.PRESSED);
        this.lastPressed = initialPressed;
        if (initialPressed) {
            this.activeTicks = SETTLED_TICKS;
            this.prevActiveTicks = SETTLED_TICKS;
            this.releaseTicks = 0.0f;
            this.prevReleaseTicks = 0.0f;
        } else {
            this.activeTicks = 0.0f;
            this.prevActiveTicks = 0.0f;
            this.releaseTicks = SETTLED_TICKS;
            this.prevReleaseTicks = SETTLED_TICKS;
        }
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            CreateMechanicalBlockEntity blockEntity
    ) {
        blockEntity.tickClientAnimation(level, pos, state);
    }

    private void tickClientAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevActiveTicks = this.activeTicks;
        this.prevReleaseTicks = this.releaseTicks;

        boolean pressed = state.hasProperty(CreateMechanicalButton.PRESSED)
                && state.getValue(CreateMechanicalButton.PRESSED);
        CreateMechanicalButton mechanicalButton = state.getBlock() instanceof CreateMechanicalButton button
                ? button
                : null;

        if (pressed != this.lastPressed) {
            this.lastPressed = pressed;
            if (pressed) {
                this.activeTicks = 0.0f;
                this.prevActiveTicks = 0.0f;
                this.afterglowTicks = 0;
                if (mechanicalButton != null) {
                    mechanicalButton.onClientPressStart(level, pos, state);
                }
            } else {
                this.releaseTicks = 0.0f;
                this.prevReleaseTicks = 0.0f;
                this.afterglowTicks = RELEASE_AFTERGLOW_TICKS;
                if (mechanicalButton != null) {
                    mechanicalButton.onClientReleaseStart(level, pos, state);
                }
            }
        }

        if (pressed) {
            this.activeTicks = Math.min(this.activeTicks + 1.0f, 1200.0f);
            if (mechanicalButton != null) {
                mechanicalButton.onClientActiveTick(level, pos, state, Math.round(this.activeTicks));
            }
        } else {
            this.releaseTicks = Math.min(this.releaseTicks + 1.0f, 1200.0f);
            if (this.afterglowTicks > 0) {
                if (mechanicalButton != null) {
                    mechanicalButton.onClientAfterglowTick(level, pos, state, this.afterglowTicks);
                }
                this.afterglowTicks--;
            }
        }
    }

    public float getInterpolatedActiveTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevActiveTicks, this.activeTicks);
    }

    public float getInterpolatedReleaseTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevReleaseTicks, this.releaseTicks);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
