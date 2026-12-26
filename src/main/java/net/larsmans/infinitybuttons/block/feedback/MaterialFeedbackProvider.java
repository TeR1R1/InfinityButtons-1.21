package net.larsmans.infinitybuttons.block.feedback;

import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Provides the {@link MaterialFeedbackType} and optional {@link ButtonFeedbackProfile}
 * bound to an interactive InfinityButtons block.
 */
public interface MaterialFeedbackProvider {

    MaterialFeedbackType getMaterialFeedbackType();

    default ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.getMaterialFeedbackType().profile();
    }

    default ButtonFeedbackProfile getFeedbackProfile() {
        return this.getFeedbackProfile(null);
    }
}
