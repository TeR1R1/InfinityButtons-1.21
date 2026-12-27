package net.larsmans.infinitybuttons.block.custom;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pure-vanilla contract for attached buttons declaring the supporting direction
 * toward the host block for a given {@link BlockState}.
 */
public interface AttachedButtonBlock {

    Direction getAttachmentDirection(BlockState state);
}
