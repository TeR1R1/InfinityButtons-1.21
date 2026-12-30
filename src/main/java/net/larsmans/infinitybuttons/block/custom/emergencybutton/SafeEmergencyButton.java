package net.larsmans.infinitybuttons.block.custom.emergencybutton;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SafeEmergencyButton extends FaceAttachedHorizontalDirectionalBlock implements HoverTextBlock, MaterialFeedbackProvider, AttachedButtonBlock {
    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(SafeEmergencyButton::new);
    }
    public static final EnumProperty<SEBStateEnum> STATE = EnumProperty.create("state", SEBStateEnum.class);
    public static final float COVER_GLASS_SOUND_VOLUME = 0.28f;
    public static final float COVER_OPEN_GLASS_BASE_PITCH = 1.25f;
    public static final float COVER_CLOSE_GLASS_BASE_PITCH = 0.92f;
    public static final float COVER_GLASS_PITCH_JITTER = 0.08f;
    public static final int COVER_OPEN_PARTICLE_BASE_COUNT = 4;
    public static final int COVER_CLOSE_PARTICLE_BASE_COUNT = 3;

    private static final VoxelShape STONE_DOWN = Block.box(3, 0, 3, 13, 1, 13);
    private static final VoxelShape STONE_UP = Block.box(3, 15, 3, 13, 16, 13);
    private static final VoxelShape STONE_NORTH = Block.box(3, 3, 15, 13, 13, 16);
    private static final VoxelShape STONE_EAST = Block.box(0, 3, 3, 1, 13, 13);
    private static final VoxelShape STONE_SOUTH = Block.box(3, 3, 0, 13, 13, 1);
    private static final VoxelShape STONE_WEST = Block.box(15, 3, 3, 16, 13, 13);

    private static final VoxelShape FLOOR_CLOSED_SHAPE = Shapes.or(Block.box(4, 1, 4, 12, 8, 12), STONE_DOWN);
    private static final VoxelShape FLOOR_OPEN_SHAPE = Shapes.or(Block.box(5, 1, 5, 11, 5, 11), STONE_DOWN);
    private static final VoxelShape FLOOR_PRESSED_SHAPE = Shapes.or(Block.box(5, 1, 5, 11, 3, 11), STONE_DOWN);
    private static final VoxelShape CEILING_CLOSED_SHAPE = Shapes.or(Block.box(4, 8, 4, 12, 15, 12), STONE_UP);
    private static final VoxelShape CEILING_OPEN_SHAPE = Shapes.or(Block.box(5, 11, 5, 11, 15, 11), STONE_UP);
    private static final VoxelShape CEILING_PRESSED_SHAPE = Shapes.or(Block.box(5, 13, 5, 11, 15, 11), STONE_UP);
    private static final VoxelShape NORTH_CLOSED_SHAPE = Shapes.or(Block.box(4, 4, 8, 12, 12, 15), STONE_NORTH);
    private static final VoxelShape NORTH_OPEN_SHAPE = Shapes.or(Block.box(5, 5, 11, 11, 11, 15), STONE_NORTH);
    private static final VoxelShape NORTH_PRESSED_SHAPE = Shapes.or(Block.box(5, 5, 13, 11, 11, 15), STONE_NORTH);
    private static final VoxelShape EAST_CLOSED_SHAPE = Shapes.or(Block.box(1, 4, 4, 8, 12, 12), STONE_EAST);
    private static final VoxelShape EAST_OPEN_SHAPE = Shapes.or(Block.box(1, 5, 5, 5, 11, 11), STONE_EAST);
    private static final VoxelShape EAST_PRESSED_SHAPE = Shapes.or(Block.box(1, 5, 5, 3, 11, 11), STONE_EAST);
    private static final VoxelShape SOUTH_CLOSED_SHAPE = Shapes.or(Block.box(4, 4, 1, 12, 12, 8), STONE_SOUTH);
    private static final VoxelShape SOUTH_OPEN_SHAPE = Shapes.or(Block.box(5, 5, 1, 11, 11, 5), STONE_SOUTH);
    private static final VoxelShape SOUTH_PRESSED_SHAPE = Shapes.or(Block.box(5, 5, 1, 11, 11, 3), STONE_SOUTH);
    private static final VoxelShape WEST_CLOSED_SHAPE = Shapes.or(Block.box(8, 4, 4, 15, 12, 12), STONE_WEST);
    private static final VoxelShape WEST_OPEN_SHAPE = Shapes.or(Block.box(11, 5, 5, 15, 11, 11), STONE_WEST);
    private static final VoxelShape WEST_PRESSED_SHAPE = Shapes.or(Block.box(13, 5, 5, 15, 11, 11), STONE_WEST);

    public SafeEmergencyButton(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STATE, SEBStateEnum.CLOSED).setValue(FACE, AttachFace.FLOOR));
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return getConnectedDirection(state).getOpposite();
    }

    /**
     * Optional block-atlas texture override for the inner button surface used by
     * articulated client rendering. Returns {@code null} to derive the default
     * {@code infinitybuttons:block/emergency_buttons/<variant>} texture from the registry ID.
     */
    @Nullable
    public ResourceLocation getInnerButtonTextureId() {
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE, FACING, FACE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        SEBStateEnum seb = state.getValue(STATE);
        return switch (state.getValue(FACE)) {
            case FLOOR -> switch (seb) {
                case CLOSED -> FLOOR_CLOSED_SHAPE;
                case OPEN -> FLOOR_OPEN_SHAPE;
                case PRESSED -> FLOOR_PRESSED_SHAPE;
            };
            case CEILING -> switch (seb) {
                case CLOSED -> CEILING_CLOSED_SHAPE;
                case OPEN -> CEILING_OPEN_SHAPE;
                case PRESSED -> CEILING_PRESSED_SHAPE;
            };
            case WALL -> switch (direction) {
                case EAST -> switch (seb) {
                    case CLOSED -> EAST_CLOSED_SHAPE;
                    case OPEN -> EAST_OPEN_SHAPE;
                    case PRESSED -> EAST_PRESSED_SHAPE;
                };
                case SOUTH -> switch (seb) {
                    case CLOSED -> SOUTH_CLOSED_SHAPE;
                    case OPEN -> SOUTH_OPEN_SHAPE;
                    case PRESSED -> SOUTH_PRESSED_SHAPE;
                };
                case WEST -> switch (seb) {
                    case CLOSED -> WEST_CLOSED_SHAPE;
                    case OPEN -> WEST_OPEN_SHAPE;
                    case PRESSED -> WEST_PRESSED_SHAPE;
                };
                default -> switch (seb) {
                    case CLOSED -> NORTH_CLOSED_SHAPE;
                    case OPEN -> NORTH_OPEN_SHAPE;
                    case PRESSED -> NORTH_PRESSED_SHAPE;
                };
            };
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isSpectator()) {
            return InteractionResult.FAIL;
        }
        boolean canModify = player.getAbilities().mayBuild;
        return switch (state.getValue(STATE)) {
            case PRESSED -> InteractionResult.CONSUME;
            case OPEN -> {
                if (player.isShiftKeyDown() && canModify) {
                    this.closeCase(state, level, pos);
                    this.playPrimaryToggleSound(player, level, pos, false);
                    if (!level.isClientSide) {
                        level.blockEvent(pos, this, ButtonFeedbackHelper.BLOCK_EVENT_COVER_CLOSE, 0);
                    }
                } else {
                    this.powerOn(state, level, pos);
                    this.playPrimaryClickSound(player, level, pos, true);
                    ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state.setValue(STATE, SEBStateEnum.PRESSED), this, this.getMaterialFeedbackType(), true, true);
                    EmergencyButton.emergencySound(level, pos);
                    if (player instanceof ServerPlayer serverPlayer) {
                        InfinityButtonsTriggers.EMERGENCY_TRIGGER.get().trigger(serverPlayer);
                    }
                    EmergencyButton.panicVillagers(level, pos);
                    level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
                }
                //? if >=1.21.4 {
                /*yield InteractionResult.SUCCESS;
                *///?} else {
                yield InteractionResult.sidedSuccess(level.isClientSide);
                //?}
            }
            case CLOSED -> {
                if (player.isShiftKeyDown() && canModify) {
                    this.openCase(state, level, pos);
                    this.playPrimaryToggleSound(player, level, pos, true);
                    if (!level.isClientSide) {
                        level.blockEvent(pos, this, ButtonFeedbackHelper.BLOCK_EVENT_COVER_OPEN, 0);
                    }
                    //? if >=1.21.4 {
                    /*yield InteractionResult.SUCCESS;
                    *///?} else {
                    yield InteractionResult.sidedSuccess(level.isClientSide);
                    //?}
                }
                player.displayClientMessage(InfinityButtonsUtil.SAFE_EMERGENCY_BUTTON_ACTIONBAR_TEXT, true);
                yield InteractionResult.CONSUME;
            }
        };
    }

    public void openCase(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(STATE, SEBStateEnum.OPEN), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    public void closeCase(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(STATE, SEBStateEnum.CLOSED), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(STATE, SEBStateEnum.PRESSED), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        level.scheduleTick(pos, this, 10);
    }

    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playPrimaryClickSound(
                player,
                level,
                pos,
                this.getMaterialFeedbackType().profile(),
                SoundEvents.BONE_BLOCK_BREAK,
                1.0f,
                pressed ? ButtonFeedbackHelper.PRESS_BASE_PITCH : ButtonFeedbackHelper.RELEASE_BASE_PITCH,
                pressed
        );
    }

    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playClickSound(player, level, pos, this.getMaterialFeedbackType(), SoundEvents.BONE_BLOCK_BREAK, 1.0f, pressed);
    }

    protected void playPrimaryToggleSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean open) {
        boolean randomizePitch = !level.isClientSide() || ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled();
        float pitch = randomizePitch
                ? ButtonFeedbackHelper.computeRandomizedPitch(1.0f, this.getMaterialFeedbackType().profile().pitchJitter(), level.getRandom())
                : 1.0f;
        level.playSound(player, pos, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0f, pitch);
    }

    protected void playCoverGlassEnhancedSound(LevelAccessor level, BlockPos pos, boolean open) {
        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            float glassBasePitch = open ? COVER_OPEN_GLASS_BASE_PITCH : COVER_CLOSE_GLASS_BASE_PITCH;
            ButtonFeedbackHelper.playLocalEnhancedSound(
                    level,
                    pos,
                    SoundEvents.GLASS_HIT,
                    COVER_GLASS_SOUND_VOLUME,
                    glassBasePitch,
                    COVER_GLASS_PITCH_JITTER
            );
        }
    }

    protected void playToggleSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean open) {
        this.playPrimaryToggleSound(player, level, pos, open);
        this.playCoverGlassEnhancedSound(level, pos, open);
    }

    /**
     * Spawns restrained client-only hinge micro-dust particles when manually opening or closing
     * the glass protective cover, honoring {@code interactionParticles} and {@code ParticleStatus} scaling.
     */
    public static int spawnCoverHingeParticles(Level level, BlockPos pos, BlockState state, boolean opening) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return 0;
        }
        int baseCount = opening ? COVER_OPEN_PARTICLE_BASE_COUNT : COVER_CLOSE_PARTICLE_BASE_COUNT;
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(baseCount);
        if (count <= 0) {
            return 0;
        }
        RandomSource random = level.getRandom();
        Vec3 anchor = resolveCoverHingeParticleAnchor(pos, state);
        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GLASS.defaultBlockState());
        double speed = opening ? 0.045d : 0.03d;
        for (int i = 0; i < count; i++) {
            double x = anchor.x + (random.nextDouble() - 0.5d) * 0.24d;
            double y = anchor.y + (random.nextDouble() - 0.5d) * 0.14d;
            double z = anchor.z + (random.nextDouble() - 0.5d) * 0.24d;
            double vx = (random.nextDouble() - 0.5d) * speed;
            double vy = (opening ? 0.45d : 0.2d) * speed + random.nextDouble() * speed * 0.5d;
            double vz = (random.nextDouble() - 0.5d) * speed;
            SableCompat.addParticle(level, particle, x, y, z, vx, vy, vz);
        }
        return count;
    }

    private static Vec3 resolveCoverHingeParticleAnchor(BlockPos pos, BlockState state) {
        AttachFace face = state.hasProperty(FACE) ? state.getValue(FACE) : AttachFace.FLOOR;
        Direction facing = state.hasProperty(FACING) ? state.getValue(FACING) : Direction.NORTH;
        double cx = pos.getX() + 0.5d;
        double cy = pos.getY() + 0.5d;
        double cz = pos.getZ() + 0.5d;
        if (face == AttachFace.FLOOR) {
            return new Vec3(cx + facing.getStepX() * 0.25d, pos.getY() + 0.16d, cz + facing.getStepZ() * 0.25d);
        }
        if (face == AttachFace.CEILING) {
            return new Vec3(cx + facing.getStepX() * 0.25d, pos.getY() + 0.84d, cz + facing.getStepZ() * 0.25d);
        }
        Direction wallAnchor = facing.getOpposite();
        return new Vec3(
                cx + wallAnchor.getStepX() * 0.34d,
                pos.getY() + 0.72d,
                cz + wallAnchor.getStepZ() * 0.34d
        );
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.REDSTONE;
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (id == ButtonFeedbackHelper.BLOCK_EVENT_COVER_OPEN || id == ButtonFeedbackHelper.BLOCK_EVENT_COVER_CLOSE) {
            if (level.isClientSide) {
                boolean opening = id == ButtonFeedbackHelper.BLOCK_EVENT_COVER_OPEN;
                spawnCoverHingeParticles(level, pos, state, opening);
                this.playCoverGlassEnhancedSound(level, pos, opening);
            }
            return true;
        }
        if (ButtonFeedbackHelper.handleBlockEvent(state, level, pos, this.getMaterialFeedbackType(), id)) {
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }

    //? if >=1.21.5 {
    /*@Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (state.getValue(STATE) == SEBStateEnum.PRESSED) {
            this.updateNeighbors(state, level, pos);
        }
    }
    *///?} else {
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.is(newState.getBlock())) {
            return;
        }
        if (state.getValue(STATE) == SEBStateEnum.PRESSED) {
            this.updateNeighbors(state, level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(STATE) == SEBStateEnum.PRESSED ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(STATE) == SEBStateEnum.PRESSED && getConnectedDirection(state) == direction) {
            return 15;
        }
        return 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATE) == SEBStateEnum.PRESSED) {
            level.setBlock(pos, state.setValue(STATE, SEBStateEnum.OPEN), Block.UPDATE_ALL);
            this.updateNeighbors(state, level, pos);
            this.playClickSound(null, level, pos, false);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state, this, this.getMaterialFeedbackType(), false, false);
            level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
        }
    }

    private void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, "safe_emergency_button");
        }
    }
}
