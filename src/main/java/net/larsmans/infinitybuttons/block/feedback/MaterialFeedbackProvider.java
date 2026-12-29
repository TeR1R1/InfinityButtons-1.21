package net.larsmans.infinitybuttons.block.feedback;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Provides the {@link MaterialFeedbackType} and optional {@link ButtonFeedbackProfile}
 * bound to an interactive InfinityButtons block, with optional per-block particle and anchor overrides.
 */
public interface MaterialFeedbackProvider {

    MaterialFeedbackType getMaterialFeedbackType();

    default ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.getMaterialFeedbackType().profile();
    }

    default ButtonFeedbackProfile getFeedbackProfile() {
        return this.getFeedbackProfile(null);
    }

    /**
     * Optional override for the interaction particle spawned on press or release.
     * Returning {@code null} falls back to the bound {@link ButtonFeedbackProfile} particle.
     */
    @Nullable
    default ParticleOptions resolveInteractionParticle(BlockState state, boolean pressed) {
        return null;
    }

    /**
     * Optional override for the world-space anchor where interaction particles originate.
     * Returning {@code null} falls back to the block's {@code VoxelShape} top center.
     */
    @Nullable
    default Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        return null;
    }
}
