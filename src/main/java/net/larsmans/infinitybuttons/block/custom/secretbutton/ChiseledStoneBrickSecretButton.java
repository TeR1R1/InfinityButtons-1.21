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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class ChiseledStoneBrickSecretButton extends AbstractSecretButton {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new ChiseledStoneBrickSecretButton(p, Blocks.CHISELED_STONE_BRICKS));
    }

    public ChiseledStoneBrickSecretButton(BlockBehaviour.Properties properties, Block jadeBlock) {
        this(properties, () -> jadeBlock, null);
    }

    public ChiseledStoneBrickSecretButton(BlockBehaviour.Properties properties, Supplier<Block> jadeBlockSupplier) {
        this(properties, jadeBlockSupplier, null);
    }

    public ChiseledStoneBrickSecretButton(
            BlockBehaviour.Properties properties,
            Supplier<Block> jadeBlockSupplier,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        super(
                properties,
                Shapes.or(BOTTOM, TOP,
                        Block.box(14, 3, 0, 16, 14, 16),
                        Block.box(3, 3, 3, 14, 14, 16),
                        Block.box(0, 3, 0, 3, 14, 16)
                ),
                Shapes.or(BOTTOM, TOP,
                        Block.box(0, 3, 14, 16, 14, 16),
                        Block.box(0, 3, 3, 13, 14, 14),
                        Block.box(0, 3, 0, 16, 14, 3)
                ),
                Shapes.or(BOTTOM, TOP,
                        Block.box(0, 3, 0, 2, 14, 16),
                        Block.box(2, 3, 0, 13, 14, 13),
                        Block.box(13, 3, 0, 16, 14, 16)
                ),
                Shapes.or(BOTTOM, TOP,
                        Block.box(0, 3, 0, 16, 14, 2),
                        Block.box(3, 3, 2, 16, 14, 13),
                        Block.box(0, 3, 13, 16, 14, 16)
                ),
                Block.box(0, 0, 0, 16, 16, 16),
                jadeBlockSupplier,
                feedbackProfile
        );
    }

    // The bottom part that never moves
    private static final VoxelShape BOTTOM = Block.box(0, 0, 0, 16, 3, 16);
    // The top part that never moves
    private static final VoxelShape TOP = Block.box(0, 14, 0, 16, 16, 16);

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return this.resolveSecretClickSound(pressed, InfinityButtonsSounds.STONE_SCRAPE.get());
    }

    @Override
    protected ButtonFeedbackProfile getDefaultSecretFeedbackProfile() {
        return ButtonFeedbackProfiles.SECRET_STONE;
    }
}
