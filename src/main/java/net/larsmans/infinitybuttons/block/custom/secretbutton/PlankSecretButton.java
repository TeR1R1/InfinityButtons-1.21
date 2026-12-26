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

public class PlankSecretButton extends AbstractSecretButton {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new PlankSecretButton(p, Blocks.OAK_PLANKS));
    }

    public PlankSecretButton(BlockBehaviour.Properties properties, Block jadeBlock) {
        this(properties, () -> jadeBlock);
    }

    public PlankSecretButton(BlockBehaviour.Properties properties, Supplier<Block> jadeBlockSupplier) {
        super(
                properties,
                Shapes.or(BOTTOM, TOP,
                        Block.box(0, 4, 3, 16, 9, 16)),
                Shapes.or(BOTTOM, TOP,
                        Block.box(0, 4, 0, 13, 9, 16)),
                Shapes.or(BOTTOM, TOP,
                        Block.box(0, 4, 0, 16, 9, 13)),
                Shapes.or(BOTTOM, TOP,
                        Block.box(3, 4, 0, 16, 9, 16)),

                Block.box(0, 0, 0, 16, 16, 16),
                jadeBlockSupplier
        );
    }

    // The bottom part that never moves
    private static final VoxelShape BOTTOM = Block.box(0, 0, 0, 16, 4, 16);
    // The top part that never moves
    private static final VoxelShape TOP = Block.box(0, 9, 0, 16, 16, 16);

    @Override
    protected SoundEvent getClickSound(boolean var1) {
        return InfinityButtonsSounds.WOOD_SCRAPE.get();
    }
}
