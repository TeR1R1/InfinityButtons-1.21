package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class HandcraftedOvenSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public HandcraftedOvenSecretButton(Properties properties, Supplier<Block> jadeBlockSupplier) {
        super(properties, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new HandcraftedOvenSecretButton(props, () -> Blocks.FURNACE));
    }

    @Override
    public int getPressTicks() {
        return 20;
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            Direction facing = state.getValue(FACING);
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.55;
            double cy = pos.getY() + 0.5;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.55;
            serverLevel.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.02);
            serverLevel.sendParticles(ParticleTypes.SMOKE, cx, cy + 0.1, cz, 5, 0.14, 0.12, 0.14, 0.015);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        super.playClickSound(player, level, pos, pressed);
        if (pressed) {
            level.playSound(player, pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.55f, 1.0f);
        } else {
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.35f, 1.2f);
        }
    }
}
