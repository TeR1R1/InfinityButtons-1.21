package net.larsmans.infinitybuttons.block.custom;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.custom.button.AbstractLeverableButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LampButton extends AbstractLeverableButton {
    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new LampButton(p, false));
    }
    private static final VoxelShape FLOOR_SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 1, 13), Block.box(4, 1, 4, 12, 8, 12));
    private static final VoxelShape CEILING_SHAPE = Shapes.or(Block.box(3, 15, 3, 13, 16, 13), Block.box(4, 8, 4, 12, 15, 12));
    private static final VoxelShape NORTH_SHAPE = Shapes.or(Block.box(3, 3, 15, 13, 13, 16), Block.box(4, 4, 8, 12, 12, 15));
    private static final VoxelShape EAST_SHAPE = Shapes.or(Block.box(0, 3, 3, 1, 13, 13), Block.box(1, 4, 4, 8, 12, 12));
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(Block.box(3, 3, 0, 13, 13, 1), Block.box(4, 4, 1, 12, 12, 8));
    private static final VoxelShape WEST_SHAPE = Shapes.or(Block.box(15, 3, 3, 16, 13, 13), Block.box(8, 4, 4, 15, 12, 12));

    public LampButton(Properties properties, boolean lever) {
        super(lever, properties);
    }

    @Override
    public int getPressTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF;
    }

    @Override
    protected float getClickBasePitch(BlockState state, boolean pressed) {
        return pressed ? 1.05f : 0.85f;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.REDSTONE;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return ButtonFeedbackProfiles.LAMP;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        return switch (state.getValue(FACE)) {
            case FLOOR -> FLOOR_SHAPE;
            case WALL -> switch (direction) {
                case NORTH -> NORTH_SHAPE;
                case EAST -> EAST_SHAPE;
                case SOUTH -> SOUTH_SHAPE;
                default -> WEST_SHAPE;
            };
            case CEILING -> CEILING_SHAPE;
        };
    }
}
