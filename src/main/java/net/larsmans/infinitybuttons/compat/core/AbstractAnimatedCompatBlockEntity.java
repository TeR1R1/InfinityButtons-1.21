package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared base class for lightweight client-ticked compat button block entities
 * driving smooth {@code partialTick}-interpolated press/release progress, phase clocks,
 * ambient breathing cycles, and post-release afterglow timers.
 * Strictly free of client-only imports and optional mod references for dedicated-server
 * and optional-mod isolation safety.
 */
public abstract class AbstractAnimatedCompatBlockEntity extends BlockEntity {

    private static final float INITIAL_PHASE_TICKS = 40.0f;
    private static final float MAX_PHASE_TICKS = 1200.0f;
    private static final float AMBIENT_WRAP_TICKS = 72000.0f;
    private static final float SPIN_PHASE_WRAP_DEG = 36000.0f;
    private static final float WAVE_PHASE_WRAP_CYCLES = 1000.0f;

    private final BooleanProperty pressedProperty;
    private final int releaseAfterglowTicks;
    private final Set<Integer> activeToggleArrowIds = new HashSet<>();

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private float prevAmbientTicks;
    private float ambientTicks;
    private float prevSpinPhaseDeg;
    private float spinPhaseDeg;
    private float prevWavePhaseCycles;
    private float wavePhaseCycles;
    private boolean lastPressed;
    private int prevAfterglowTicks;
    private int afterglowTicks;

    protected AbstractAnimatedCompatBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            BooleanProperty pressedProperty,
            int releaseAfterglowTicks,
            float ambientSeedOffset
    ) {
        super(type, pos, state);
        this.pressedProperty = pressedProperty;
        this.releaseAfterglowTicks = releaseAfterglowTicks;
        boolean initialPressed = state.hasProperty(pressedProperty)
                && state.getValue(pressedProperty);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = INITIAL_PHASE_TICKS;
        this.prevPhaseTicks = INITIAL_PHASE_TICKS;
        this.ambientTicks = ambientSeedOffset;
        this.prevAmbientTicks = ambientSeedOffset;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            AbstractAnimatedCompatBlockEntity blockEntity
    ) {
        blockEntity.tickAnimation(level, pos, state);
    }

    protected void tickAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevAnimProgress = this.animProgress;
        this.prevPhaseTicks = this.phaseTicks;
        this.prevAmbientTicks = this.ambientTicks;
        this.prevAfterglowTicks = this.afterglowTicks;
        this.prevSpinPhaseDeg = this.spinPhaseDeg;
        this.prevWavePhaseCycles = this.wavePhaseCycles;

        boolean pressed = state.hasProperty(this.pressedProperty)
                && state.getValue(this.pressedProperty);

        boolean advanceAmbient = this.shouldAdvanceAmbientTicks(state, pressed);
        if (advanceAmbient) {
            this.ambientTicks += 1.0f;
            if (this.ambientTicks > AMBIENT_WRAP_TICKS) {
                this.ambientTicks -= AMBIENT_WRAP_TICKS;
                this.prevAmbientTicks -= AMBIENT_WRAP_TICKS;
            }
        }

        if (pressed != this.lastPressed) {
            this.lastPressed = pressed;
            this.phaseTicks = 0.0f;
            this.prevPhaseTicks = 0.0f;
            if (!pressed) {
                this.afterglowTicks = this.releaseAfterglowTicks;
            }
        } else {
            this.phaseTicks = Math.min(this.phaseTicks + 1.0f, MAX_PHASE_TICKS);
        }

        float target = pressed ? 1.0f : 0.0f;
        float step = pressed ? this.getPressSpeed(state) : this.getReleaseSpeed(state);
        if (this.animProgress < target) {
            this.animProgress = Math.min(target, this.animProgress + step);
        } else if (this.animProgress > target) {
            this.animProgress = Math.max(target, this.animProgress - step);
        }

        if (this.afterglowTicks > 0) {
            this.afterglowTicks--;
        }

        if (advanceAmbient) {
            float afterglowFactor = this.releaseAfterglowTicks > 0
                    ? Mth.clamp((float) this.afterglowTicks / (float) this.releaseAfterglowTicks, 0.0f, 1.0f)
                    : 0.0f;
            float spinVelocity = this.getSpinVelocityDegPerTick(state, pressed, this.animProgress, afterglowFactor);
            if (Float.isFinite(spinVelocity) && spinVelocity != 0.0f) {
                this.spinPhaseDeg += spinVelocity;
                if (this.spinPhaseDeg >= SPIN_PHASE_WRAP_DEG) {
                    float wraps = (float) Math.floor(this.spinPhaseDeg / SPIN_PHASE_WRAP_DEG) * SPIN_PHASE_WRAP_DEG;
                    this.spinPhaseDeg -= wraps;
                    this.prevSpinPhaseDeg -= wraps;
                } else if (this.spinPhaseDeg < 0.0f) {
                    float wraps = (float) Math.ceil(-this.spinPhaseDeg / SPIN_PHASE_WRAP_DEG) * SPIN_PHASE_WRAP_DEG;
                    this.spinPhaseDeg += wraps;
                    this.prevSpinPhaseDeg += wraps;
                }
            }

            float waveFrequency = this.getWaveFrequencyCyclesPerTick(state, pressed, this.animProgress);
            if (Float.isFinite(waveFrequency) && waveFrequency != 0.0f) {
                this.wavePhaseCycles += waveFrequency;
                if (this.wavePhaseCycles >= WAVE_PHASE_WRAP_CYCLES) {
                    float wraps = (float) Math.floor(this.wavePhaseCycles / WAVE_PHASE_WRAP_CYCLES)
                            * WAVE_PHASE_WRAP_CYCLES;
                    this.wavePhaseCycles -= wraps;
                    this.prevWavePhaseCycles -= wraps;
                } else if (this.wavePhaseCycles < 0.0f) {
                    float wraps = (float) Math.ceil(-this.wavePhaseCycles / WAVE_PHASE_WRAP_CYCLES)
                            * WAVE_PHASE_WRAP_CYCLES;
                    this.wavePhaseCycles += wraps;
                    this.prevWavePhaseCycles += wraps;
                }
            }
        }

        if (level.isClientSide && (pressed || this.afterglowTicks > 0)
                && ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0) {
            this.spawnActiveAndAfterglowParticles(level, pos, state, pressed);
        }
    }

    protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
        return true;
    }

    protected boolean isActivelyAnimating(boolean pressed) {
        return pressed || this.animProgress > 0.001f || this.afterglowTicks > 0;
    }

    protected abstract float getPressSpeed(BlockState state);

    protected abstract float getReleaseSpeed(BlockState state);

    protected float getSpinVelocityDegPerTick(
            BlockState state,
            boolean pressed,
            float progress,
            float afterglowFactor
    ) {
        return 0.0f;
    }

    protected float getWaveFrequencyCyclesPerTick(
            BlockState state,
            boolean pressed,
            float progress
    ) {
        return 0.0f;
    }

    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
    }

    public float getInterpolatedProgress(float partialTick) {
        return Mth.lerp(partialTick, this.prevAnimProgress, this.animProgress);
    }

    public float getInterpolatedPhaseTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevPhaseTicks, this.phaseTicks);
    }

    public float getInterpolatedAmbientTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevAmbientTicks, this.ambientTicks);
    }

    public float getInterpolatedSpinPhaseDeg(float partialTick) {
        return Mth.lerp(partialTick, this.prevSpinPhaseDeg, this.spinPhaseDeg);
    }

    public float getInterpolatedWavePhaseCycles(float partialTick) {
        return Mth.lerp(partialTick, this.prevWavePhaseCycles, this.wavePhaseCycles);
    }

    public float getAfterglowFactor(float partialTick) {
        if (this.releaseAfterglowTicks <= 0) {
            return 0.0f;
        }
        float lerped = Mth.lerp(partialTick, (float) this.prevAfterglowTicks, (float) this.afterglowTicks);
        return Mth.clamp(lerped / (float) this.releaseAfterglowTicks, 0.0f, 1.0f);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }

    /**
     * Tracks currently intersecting {@link AbstractArrow} entity IDs in transient server-only
     * memory so lingering arrows do not re-trigger toggleable buttons every tick.
     *
     * @param intersectingArrows arrows currently intersecting the button shape
     * @return the first newly entered arrow, or {@code null} if all intersecting arrows were already tracked
     */
    @Nullable
    AbstractArrow trackIntersectingToggleArrows(List<AbstractArrow> intersectingArrows) {
        Set<Integer> currentIds = new HashSet<>(intersectingArrows.size());
        AbstractArrow firstNewArrow = null;
        for (AbstractArrow arrow : intersectingArrows) {
            int id = arrow.getId();
            currentIds.add(id);
            if (firstNewArrow == null && !this.activeToggleArrowIds.contains(id)) {
                firstNewArrow = arrow;
            }
        }
        this.activeToggleArrowIds.retainAll(currentIds);
        this.activeToggleArrowIds.addAll(currentIds);
        return firstNewArrow;
    }
}
