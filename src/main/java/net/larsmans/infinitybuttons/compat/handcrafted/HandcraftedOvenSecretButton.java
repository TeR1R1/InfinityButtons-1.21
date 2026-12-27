package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.56;
            double cy = pos.getY() + 0.5;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.56;
            SableCompat.sendParticles(serverLevel, ParticleTypes.FLAME, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.022);
            SableCompat.sendParticles(serverLevel, ParticleTypes.SMALL_FLAME, cx, cy + 0.04, cz, 4, 0.14, 0.1, 0.14, 0.015);
            SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, cy + 0.12, cz, 5, 0.14, 0.12, 0.14, 0.015);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean wasPressed = state.getValue(PRESSED);
        super.tick(state, level, pos, random);
        if (wasPressed) {
            Direction facing = state.getValue(FACING);
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.54;
            double cy = pos.getY() + 0.54;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.54;
            SableCompat.sendParticles(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.012);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        super.playClickSound(player, level, pos, pressed);
        if (!ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            return;
        }
        if (pressed) {
            float cracklePitch = ButtonFeedbackHelper.computeRandomizedPitch(1.0f, 0.08f, level.getRandom());
            level.playSound(player, pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.55f, cracklePitch);
        } else {
            float latchPitch = ButtonFeedbackHelper.computeRandomizedPitch(1.2f, 0.06f, level.getRandom());
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.35f, latchPitch);
        }
    }
}
