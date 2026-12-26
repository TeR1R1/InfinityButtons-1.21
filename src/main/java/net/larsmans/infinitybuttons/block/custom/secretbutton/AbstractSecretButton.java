package net.larsmans.infinitybuttons.block.custom.secretbutton;

import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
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

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(PRESSED) && hit.getDirection() == state.getValue(FACING)) {
            this.powerOn(state, level, pos);
            this.playClickSound(player, level, pos, true);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state, this, this.getFeedbackProfile(state), true, true);
            if (level.isClientSide) {
                this.spawnAdditionalInteractionParticles(level, pos, state, true);
            }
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

    @Override
    public int getPressTicks() {
        return 50;
    }

    //? if neoforge {
    @Override
    public float getEnchantPowerBonus(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        return this.getJadeBlock() == Blocks.BOOKSHELF ? 1.0f : 0.0f;
    }
    //?}
}
