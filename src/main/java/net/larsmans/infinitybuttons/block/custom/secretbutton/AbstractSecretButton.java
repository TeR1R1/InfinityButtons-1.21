package net.larsmans.infinitybuttons.block.custom.secretbutton;

import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public abstract class AbstractSecretButton extends AbstractHorizontalButton {
    @Nullable
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private final ButtonFeedbackProfile feedbackProfileOverride;
    @Nullable
    private volatile Block resolvedJadeBlock;

    protected AbstractSecretButton(Properties properties, VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west, VoxelShape off, @Nullable Block jadeBlock) {
        this(properties, north, east, south, west, off, () -> jadeBlock, null);
    }

    protected AbstractSecretButton(Properties properties, VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west, VoxelShape off, @Nullable Supplier<Block> jadeBlockSupplier) {
        this(properties, north, east, south, west, off, jadeBlockSupplier, null);
    }

    protected AbstractSecretButton(
            Properties properties,
            VoxelShape north,
            VoxelShape east,
            VoxelShape south,
            VoxelShape west,
            VoxelShape off,
            @Nullable Supplier<Block> jadeBlockSupplier,
            @Nullable ButtonFeedbackProfile feedbackProfileOverride
    ) {
        super(properties, off, off, off, off, north, east, south, west);
        this.jadeBlockSupplier = jadeBlockSupplier;
        this.feedbackProfileOverride = feedbackProfileOverride;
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

    protected boolean isClickableFace(BlockState state, Direction hitFace) {
        return hitFace == state.getValue(FACING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(PRESSED) && this.isClickableFace(state, hit.getDirection())) {
            this.powerOn(state, level, pos);
            this.playPrimaryClickSound(player, level, pos, true);
            BlockState updatedState = state.setValue(PRESSED, true);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getFeedbackProfile(updatedState), true, true);
            level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
            //? if >=1.21.4 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide);
            //?}
        }
        return InteractionResult.FAIL;
    }

    @Override
    protected float getClickVolume(BlockState state, boolean pressed) {
        return 1.0f;
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackHelper.playPrimaryClickSound(
                pressed ? player : null,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(pressed),
                this.getClickVolume(state, pressed),
                this.getClickBasePitch(state, pressed),
                pressed
        );
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackProfile profile = this.getFeedbackProfile(state);
        ButtonFeedbackHelper.playClickSound(
                pressed ? player : null,
                level,
                pos,
                profile,
                this.getClickSound(pressed),
                1.0f,
                this.getClickBasePitch(state, pressed),
                pressed
        );
        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, state, pressed);
        }
    }

    protected final SoundEvent resolveSecretClickSound(boolean pressed, SoundEvent defaultSound) {
        return this.feedbackProfileOverride != null
                ? this.feedbackProfileOverride.resolvePrimarySound(pressed)
                : defaultSound;
    }

    protected ButtonFeedbackProfile getDefaultSecretFeedbackProfile() {
        return this.getMaterialFeedbackType().profile();
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.feedbackProfileOverride != null
                ? this.feedbackProfileOverride
                : this.getDefaultSecretFeedbackProfile();
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.SECRET;
    }

    /**
     * Resolves the disguised material block used to generate restrained block-dust particles
     * on press and 50-tick release edges.
     */
    public Block resolveDustBlock() {
        Block jade = this.getJadeBlock();
        if (jade != null && jade != Blocks.AIR) {
            return jade;
        }
        if (this instanceof PlankSecretButton) {
            return Blocks.OAK_PLANKS;
        }
        if (this instanceof BookshelfSecretButton) {
            return Blocks.BOOKSHELF;
        }
        if (this instanceof MudBrickSecretButton) {
            return Blocks.MUD_BRICKS;
        }
        if (this instanceof DeepslateTileSecretButton) {
            return Blocks.DEEPSLATE_TILES;
        }
        if (this instanceof ChiseledNetherBrickSecretButton) {
            return Blocks.NETHER_BRICKS;
        }
        return Blocks.STONE_BRICKS;
    }

    @Override
    @Nullable
    public ParticleOptions resolveInteractionParticle(BlockState state, boolean pressed) {
        ButtonFeedbackProfile profile = this.getFeedbackProfile(state);
        if (profile.resolveParticle(pressed) != ParticleTypes.CRIT) {
            return null;
        }
        return new BlockParticleOption(ParticleTypes.BLOCK, this.resolveDustBlock().defaultBlockState());
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        VoxelShape shape = state.getShape(level != null ? level : EmptyBlockGetter.INSTANCE, pos);
        if (shape.isEmpty()) {
            return fullBlockParticleAnchor(pos, facing);
        }
        AABB bounds = shape.bounds();
        if (bounds.minX <= 0.0d && bounds.minY <= 0.0d && bounds.minZ <= 0.0d
                && bounds.maxX >= 1.0d && bounds.maxY >= 1.0d && bounds.maxZ >= 1.0d) {
            return fullBlockParticleAnchor(pos, facing);
        }
        double centerX = (bounds.minX + bounds.maxX) * 0.5d;
        double centerY = (bounds.minY + bounds.maxY) * 0.5d;
        double centerZ = (bounds.minZ + bounds.maxZ) * 0.5d;
        double anchorX = switch (facing) {
            case WEST -> bounds.minX - 0.02d;
            case EAST -> bounds.maxX + 0.02d;
            default -> centerX;
        };
        double anchorZ = switch (facing) {
            case NORTH -> bounds.minZ - 0.02d;
            case SOUTH -> bounds.maxZ + 0.02d;
            default -> centerZ;
        };
        return new Vec3(pos.getX() + anchorX, pos.getY() + centerY, pos.getZ() + anchorZ);
    }

    private static Vec3 fullBlockParticleAnchor(BlockPos pos, Direction facing) {
        return new Vec3(
                pos.getX() + 0.5d + 0.52d * facing.getStepX(),
                pos.getY() + 0.5d,
                pos.getZ() + 0.5d + 0.52d * facing.getStepZ()
        );
    }

    @Override
    public int getPressTicks() {
        return 50;
    }

    /**
     * Returns whether this secret button's {@code pressed=true} model is physically recessed
     * inward relative to {@code pressed=false}. Non-recessed full-block compat secret buttons
     * override this to {@code false} so the articulated slide renderer uses a zero-endpoint
     * inward pulse curve instead of offsetting from a recessed pose.
     */
    public boolean hasRecessedPressedModel() {
        return true;
    }

    //? if neoforge {
    @Override
    public float getEnchantPowerBonus(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return this.getJadeBlock() == Blocks.BOOKSHELF ? 1.0f : 0.0f;
    }
    //?}
}
