package net.larsmans.infinitybuttons.block.custom.secretbutton;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class FullBlockBrickSecretButton extends AbstractSecretButton {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new FullBlockBrickSecretButton(p, Blocks.STONE_BRICKS));
    }

    public FullBlockBrickSecretButton(BlockBehaviour.Properties properties, Block jadeBlock) {
        this(properties, () -> jadeBlock, null);
    }

    public FullBlockBrickSecretButton(BlockBehaviour.Properties properties, Supplier<Block> jadeBlockSupplier) {
        this(properties, jadeBlockSupplier, null);
    }

    public FullBlockBrickSecretButton(
            BlockBehaviour.Properties properties,
            Supplier<Block> jadeBlockSupplier,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        super(
                properties,
                FULL,
                FULL,
                FULL,
                FULL,
                FULL,
                jadeBlockSupplier,
                feedbackProfile
        );
    }

    // Full block because I am too lazy to do the whole voxelshape thing
    private static final VoxelShape FULL = Block.box(0, 0, 0, 16, 16, 16);

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return this.resolveSecretClickSound(pressed, InfinityButtonsSounds.STONE_SCRAPE.get());
    }

    @Override
    protected ButtonFeedbackProfile getDefaultSecretFeedbackProfile() {
        return ButtonFeedbackProfiles.SECRET_STONE;
    }
}
