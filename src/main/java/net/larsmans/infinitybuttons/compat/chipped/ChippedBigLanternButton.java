package net.larsmans.infinitybuttons.compat.chipped;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.4 {
/*import net.minecraft.util.RandomSource;
*///?}
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
//? if <1.21.4 {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.LevelReader;
//? if >=1.21.4 {
/*import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import static net.minecraft.world.level.block.LanternBlock.WATERLOGGED;

/**
 * Interactive Chipped big lantern button supporting both hanging ({@code hanging=true})
 * and standing ({@code hanging=false}) orientations while reusing {@link LanternButton}'s
 * pull-down redstone, sound, particle, and articulated rendering systems.
 */
public class ChippedBigLanternButton extends LanternButton {

    public static final BooleanProperty HANGING = LanternBlock.HANGING;

    private static final VoxelShape STANDING_SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
            Block.box(5.0, 10.0, 5.0, 11.0, 12.0, 11.0)
    );
    private static final VoxelShape STANDING_PRESSED_SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 9.0, 12.0),
            Block.box(5.0, 9.0, 5.0, 11.0, 11.0, 11.0)
    );
    private static final VoxelShape HANGING_SHAPE = Shapes.or(
            Block.box(4.0, 2.0, 4.0, 12.0, 12.0, 12.0),
            Block.box(5.0, 12.0, 5.0, 11.0, 14.0, 11.0)
    );
    private static final VoxelShape HANGING_PRESSED_SHAPE = HANGING_SHAPE.move(0.0, -1.0 / 16.0, 0.0);

    private final boolean soul;

    public ChippedBigLanternButton(
            Properties properties,
            boolean isLever,
            boolean soul,
            Supplier<Block> jadeBlockSupplier
    ) {
        super(properties, isLever, null, jadeBlockSupplier);
        this.soul = soul;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HANGING, false)
                .setValue(WATERLOGGED, false)
                .setValue(PRESSED, false));
    }

    @Override
    public MapCodec<? extends Block> codec() {
        return simpleCodec(props -> new ChippedBigLanternButton(props, false, this.soul, this::getJadeBlock));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HANGING, WATERLOGGED, PRESSED);
    }

    @Override
    public boolean isSoulLantern() {
        return this.soul;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean pressed = state.getValue(PRESSED);
        if (state.getValue(HANGING)) {
            return pressed ? HANGING_PRESSED_SHAPE : HANGING_SHAPE;
        }
        return pressed ? STANDING_PRESSED_SHAPE : STANDING_SHAPE;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis() == Direction.Axis.Y) {
                BlockState state = this.defaultBlockState()
                        .setValue(HANGING, direction == Direction.UP)
                        .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
                if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return state.getValue(HANGING) ? Direction.UP : Direction.DOWN;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction supportDir = getAttachmentDirection(state);
        return Block.canSupportCenter(level, pos.relative(supportDir), supportDir.getOpposite());
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return getAttachmentDirection(state) == direction && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return getAttachmentDirection(state) == direction && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : state;
    }
    //?}

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (!state.getValue(PRESSED)) {
            return 0;
        }
        return state.getValue(HANGING)
                ? (direction == Direction.DOWN ? 15 : 0)
                : (direction == Direction.UP ? 15 : 0);
    }

    @Override
    public void updateNeighbors(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.hasProperty(HANGING) && !state.getValue(HANGING)) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
            return;
        }
        super.updateNeighbors(level, pos);
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        boolean hanging = state.hasProperty(HANGING) && state.getValue(HANGING);
        boolean pressed = state.getValue(PRESSED);
        double yOffset = hanging
                ? (pressed ? 0.34d : 0.42d)
                : (pressed ? 0.30d : 0.36d);
        return new Vec3(pos.getX() + 0.5d, pos.getY() + yOffset, pos.getZ() + 0.5d);
    }
}
