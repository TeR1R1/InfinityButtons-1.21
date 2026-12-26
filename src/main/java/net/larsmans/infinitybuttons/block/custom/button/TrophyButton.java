package net.larsmans.infinitybuttons.block.custom.button;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
//? if >=1.21.4 {
/*import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public abstract class TrophyButton extends AbstractWallButton {
    protected static final VoxelShape NORTH_SHAPE = Block.box(0, 0, 13, 16, 16, 16);
    protected static final VoxelShape EAST_SHAPE = Block.box(0, 0, 0, 3, 16, 16);
    protected static final VoxelShape SOUTH_SHAPE = Block.box(0, 0, 0, 16, 16, 3);
    protected static final VoxelShape WEST_SHAPE = Block.box(13, 0, 0, 16, 16, 16);

    protected static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(0, 0, 14, 16, 16, 16);
    protected static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0, 0, 0, 2, 16, 16);
    protected static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(0, 0, 0, 16, 16, 2);
    protected static final VoxelShape WEST_PRESSED_SHAPE = Block.box(14, 0, 0, 16, 16, 16);

    private final MaterialFeedbackType materialFeedbackType;
    @Nullable
    private final ButtonFeedbackProfile feedbackProfile;

    protected TrophyButton(Properties properties) {
        this(properties, MaterialFeedbackType.WOOD, null);
    }

    protected TrophyButton(
            Properties properties,
            MaterialFeedbackType materialFeedbackType,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        this(
                properties,
                NORTH_SHAPE,
                EAST_SHAPE,
                SOUTH_SHAPE,
                WEST_SHAPE,
                NORTH_PRESSED_SHAPE,
                EAST_PRESSED_SHAPE,
                SOUTH_PRESSED_SHAPE,
                WEST_PRESSED_SHAPE,
                materialFeedbackType,
                feedbackProfile
        );
    }

    protected TrophyButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape
    ) {
        this(
                properties,
                northShape,
                eastShape,
                southShape,
                westShape,
                NORTH_PRESSED_SHAPE,
                EAST_PRESSED_SHAPE,
                SOUTH_PRESSED_SHAPE,
                WEST_PRESSED_SHAPE,
                MaterialFeedbackType.WOOD,
                null
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    protected TrophyButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape,
            VoxelShape northPressedShape,
            VoxelShape eastPressedShape,
            VoxelShape southPressedShape,
            VoxelShape westPressedShape,
            MaterialFeedbackType materialFeedbackType,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        super(properties, northShape, eastShape, southShape, westShape,
                northPressedShape, eastPressedShape, southPressedShape, westPressedShape);
        this.materialFeedbackType = Objects.requireNonNull(materialFeedbackType, "materialFeedbackType");
        this.feedbackProfile = feedbackProfile;
    }

    @Override
    public int getPressTicks() {
        return 15;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (this.feedbackProfile != null) {
            return this.feedbackProfile.resolvePrimarySound(pressed);
        }
        return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return this.materialFeedbackType;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.feedbackProfile != null ? this.feedbackProfile : this.materialFeedbackType.profile();
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    //?}
}
