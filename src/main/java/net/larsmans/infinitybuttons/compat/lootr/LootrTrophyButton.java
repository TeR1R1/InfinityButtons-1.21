package net.larsmans.infinitybuttons.compat.lootr;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
//? if >=1.21.4 {
/*import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Tabletop decorative prop button disguised as Lootr's 3D golden trophy.
 * Supports omni-directional clicking, {@code PROP_BOUNCE} desktop animation,
 * metallic 3-layer audio, and bounded interior particles without a {@code BlockEntity}.
 */
public class LootrTrophyButton extends DecorativePropButton {
    public static final String BLOCK_ID = "lootr_trophy_button";
    public static final String DISGUISE_TARGET_PATH = "trophy";
    public static final int PRESS_TICKS = 20;
    public static final VoxelShape TROPHY_SHAPE = Block.box(2.0d, 0.0d, 2.0d, 14.0d, 15.0d, 14.0d);

    @Nullable
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private volatile Block resolvedJadeBlock;

    public LootrTrophyButton(Properties properties) {
        this(properties, LootrBlocks.FACTORY.lazyModBlock(DISGUISE_TARGET_PATH));
    }

    public LootrTrophyButton(Properties properties, @Nullable Supplier<Block> jadeBlockSupplier) {
        super(properties, TROPHY_SHAPE, TROPHY_SHAPE, PRESS_TICKS, PropRenderLayer.CUTOUT);
        this.jadeBlockSupplier = jadeBlockSupplier;
    }

    @Nullable
    public Block getJadeBlock() {
        Block cached = this.resolvedJadeBlock;
        if (cached != null) {
            return cached;
        }
        if (this.jadeBlockSupplier == null) {
            return null;
        }
        Block resolved = this.jadeBlockSupplier.get();
        if (resolved != null && resolved != Blocks.AIR) {
            this.resolvedJadeBlock = resolved;
            return resolved;
        }
        return null;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(LootrTrophyButton::new);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        // Preserve world-save compatibility for legacy non-floor-supported lootr_trophy_button placements.
        return true;
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state;
    }
    //?}

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE;
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return 0.4f;
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return pressed ? 1.45f : 1.15f;
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        return new Vec3(pos.getX() + 0.5d, pos.getY() + 0.6d, pos.getZ() + 0.5d);
    }

    @Override
    protected void spawnPressParticles(Level level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5d;
        double cz = pos.getZ() + 0.5d;
        spawnPropBurst(level, ParticleTypes.WAX_ON, cx, pos.getY() + 0.6d, cz, 5, 0.18d, 0.16d, 0.18d, 0.02d);
        spawnPropBurst(level, DustParticleOptions.REDSTONE, cx, pos.getY() + 0.45d, cz, 3, 0.14d, 0.12d, 0.14d, 0.01d);
    }

    @Override
    protected void spawnReleaseParticles(Level level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5d;
        double cz = pos.getZ() + 0.5d;
        spawnPropBurst(level, ParticleTypes.WAX_ON, cx, pos.getY() + 0.6d, cz, 2, 0.16d, 0.14d, 0.16d, 0.015d);
    }
}
