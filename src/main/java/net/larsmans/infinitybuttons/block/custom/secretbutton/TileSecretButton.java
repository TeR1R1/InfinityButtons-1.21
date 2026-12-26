package net.larsmans.infinitybuttons.block.custom.secretbutton;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Blocks;

import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.function.Supplier;

public class TileSecretButton extends AbstractSecretButton {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new TileSecretButton(p, Blocks.STONE_BRICKS));
    }

    public TileSecretButton(BlockBehaviour.Properties properties, Block jadeBlock) {
        this(properties, () -> jadeBlock);
    }

    public TileSecretButton(BlockBehaviour.Properties properties, Supplier<Block> jadeBlockSupplier) {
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
                jadeBlockSupplier
        );
    }

    private static final VoxelShape BASE = Block.box(0, 0, 0, 16, 8, 16);

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return InfinityButtonsSounds.STONE_SCRAPE.get();
    }
}
