package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.FullBlockBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.TileSecretButton;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public enum CompatSecretButtonStyle {
    PLANK("_plank_secret_button"),
    BIG_BRICK("_brick_secret_button"),
    FULL_BLOCK_BRICK("_brick_secret_button"),
    TILE("_tile_secret_button"),
    BOOKSHELF("_bookshelf_secret_button");

    private final String defaultSuffix;

    CompatSecretButtonStyle(String defaultSuffix) {
        this.defaultSuffix = defaultSuffix;
    }

    public String defaultSuffix() {
        return this.defaultSuffix;
    }

    public Block create(BlockBehaviour.Properties properties, Block disguiseBlock) {
        return create(properties, () -> disguiseBlock);
    }

    public Block create(BlockBehaviour.Properties properties, Supplier<Block> disguiseBlockSupplier) {
        return switch (this) {
            case PLANK -> new PlankSecretButton(properties, disguiseBlockSupplier);
            case BIG_BRICK -> new BigBrickSecretButton(properties, disguiseBlockSupplier);
            case FULL_BLOCK_BRICK -> new FullBlockBrickSecretButton(properties, disguiseBlockSupplier);
            case TILE -> new TileSecretButton(properties, disguiseBlockSupplier);
            case BOOKSHELF -> new BookshelfSecretButton(properties, disguiseBlockSupplier);
        };
    }
}
