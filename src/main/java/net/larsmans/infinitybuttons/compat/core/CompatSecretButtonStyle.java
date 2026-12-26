package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.FullBlockBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.TileSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public enum CompatSecretButtonStyle {
    PLANK("_plank_secret_button", ButtonFeedbackProfiles.SECRET_WOOD),
    BIG_BRICK("_brick_secret_button", ButtonFeedbackProfiles.SECRET_STONE),
    FULL_BLOCK_BRICK("_brick_secret_button", ButtonFeedbackProfiles.SECRET_STONE),
    TILE("_tile_secret_button", ButtonFeedbackProfiles.SECRET_STONE),
    BOOKSHELF("_bookshelf_secret_button", ButtonFeedbackProfiles.SECRET_BOOKSHELF);

    private final String defaultSuffix;
    private final ButtonFeedbackProfile defaultFeedbackProfile;

    CompatSecretButtonStyle(String defaultSuffix, ButtonFeedbackProfile defaultFeedbackProfile) {
        this.defaultSuffix = defaultSuffix;
        this.defaultFeedbackProfile = defaultFeedbackProfile;
    }

    public String defaultSuffix() {
        return this.defaultSuffix;
    }

    public ButtonFeedbackProfile defaultFeedbackProfile() {
        return this.defaultFeedbackProfile;
    }

    public Block create(BlockBehaviour.Properties properties, Block disguiseBlock) {
        return create(properties, () -> disguiseBlock, null);
    }

    public Block create(
            BlockBehaviour.Properties properties,
            Block disguiseBlock,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        return create(properties, () -> disguiseBlock, feedbackProfile);
    }

    public Block create(BlockBehaviour.Properties properties, Supplier<Block> disguiseBlockSupplier) {
        return create(properties, disguiseBlockSupplier, null);
    }

    public Block create(
            BlockBehaviour.Properties properties,
            Supplier<Block> disguiseBlockSupplier,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        return switch (this) {
            case PLANK -> new PlankSecretButton(properties, disguiseBlockSupplier, feedbackProfile);
            case BIG_BRICK -> new BigBrickSecretButton(properties, disguiseBlockSupplier, feedbackProfile);
            case FULL_BLOCK_BRICK -> new FullBlockBrickSecretButton(properties, disguiseBlockSupplier, feedbackProfile);
            case TILE -> new TileSecretButton(properties, disguiseBlockSupplier, feedbackProfile);
            case BOOKSHELF -> new BookshelfSecretButton(properties, disguiseBlockSupplier, feedbackProfile);
        };
    }
}
