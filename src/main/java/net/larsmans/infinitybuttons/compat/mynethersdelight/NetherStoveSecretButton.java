package net.larsmans.infinitybuttons.compat.mynethersdelight;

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

public class NetherStoveSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public NetherStoveSecretButton(Properties properties, Supplier<Block> jadeBlockSupplier) {
        super(properties, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new NetherStoveSecretButton(props, () -> Blocks.NETHER_BRICKS));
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
            SableCompat.sendParticles(serverLevel, ParticleTypes.FLAME, cx, cy, cz, 8, 0.18, 0.16, 0.18, 0.025);
            SableCompat.sendParticles(serverLevel, ParticleTypes.LAVA, cx, cy - 0.05, cz, 2, 0.12, 0.08, 0.12, 0.015);
            SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, cy + 0.14, cz, 6, 0.16, 0.14, 0.16, 0.018);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean wasPressed = state.getValue(PRESSED);
        super.tick(state, level, pos, random);
        if (wasPressed) {
            Direction facing = state.getValue(FACING);
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.54;
            double cy = pos.getY() + 0.55;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.54;
            SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy, cz, 5, 0.14, 0.12, 0.14, 0.014);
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
            level.playSound(player, pos, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.6f, cracklePitch);
        } else {
            float hissPitch = ButtonFeedbackHelper.computeRandomizedPitch(1.3f, 0.08f, level.getRandom());
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25f, hissPitch);
        }
    }
}
