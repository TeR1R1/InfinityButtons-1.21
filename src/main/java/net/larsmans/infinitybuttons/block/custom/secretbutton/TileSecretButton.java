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

public class TileSecretButton extends AbstractSecretButton {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new TileSecretButton(p, Blocks.STONE_BRICKS));
    }

    public TileSecretButton(BlockBehaviour.Properties properties, Block jadeBlock) {
        this(properties, () -> jadeBlock, null);
    }

    public TileSecretButton(BlockBehaviour.Properties properties, Supplier<Block> jadeBlockSupplier) {
        this(properties, jadeBlockSupplier, null);
    }

    public TileSecretButton(
            BlockBehaviour.Properties properties,
            Supplier<Block> jadeBlockSupplier,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        super(
                properties,
                Shapes.or(BASE,
                        Block.box(0, 8, 0, 8, 16, 16),
                        Block.box(8, 8, 3, 16, 16, 19)
                ),
                Shapes.or(BASE,
                        Block.box(0, 8, 0, 16, 16, 8),
                        Block.box(-3, 8, 8, 13, 16, 16)
                ),
                Shapes.or(BASE,
                        Block.box(8, 8, 0, 16, 16, 16),
                        Block.box(0, 8, -3, 8, 16, 13)
                ),
                Shapes.or(BASE,
                        Block.box(0, 8, 8, 16, 16, 16),
                        Block.box(3, 8, 0, 19, 16, 8)
                ),
                Block.box(0, 0, 0, 16, 16, 16),
                jadeBlockSupplier,
                feedbackProfile
        );
    }

    private static final VoxelShape BASE = Block.box(0, 0, 0, 16, 8, 16);

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return this.resolveSecretClickSound(pressed, InfinityButtonsSounds.STONE_SCRAPE.get());
    }

    @Override
    protected ButtonFeedbackProfile getDefaultSecretFeedbackProfile() {
        return ButtonFeedbackProfiles.SECRET_STONE;
    }
}
