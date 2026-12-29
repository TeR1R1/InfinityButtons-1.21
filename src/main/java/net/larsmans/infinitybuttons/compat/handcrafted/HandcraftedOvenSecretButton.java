package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class HandcraftedOvenSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public HandcraftedOvenSecretButton(Properties properties, Supplier<Block> jadeBlockSupplier) {
        super(properties, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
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
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        if (pressed) {
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.56;
            double cy = pos.getY() + 0.5;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.56;
            spawnOvenBurst(level, ParticleTypes.FLAME, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.022);
            spawnOvenBurst(level, ParticleTypes.SMALL_FLAME, cx, cy + 0.04, cz, 4, 0.14, 0.1, 0.14, 0.015);
            spawnOvenBurst(level, ParticleTypes.SMOKE, cx, cy + 0.12, cz, 5, 0.14, 0.12, 0.14, 0.015);
        } else {
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.54;
            double cy = pos.getY() + 0.54;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.54;
            spawnOvenBurst(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.012);
        }
    }

    private static void spawnOvenBurst(
            Level level,
            ParticleOptions particle,
            double cx,
            double cy,
            double cz,
            int baseCount,
            double dx,
            double dy,
            double dz,
            double speed
    ) {
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(baseCount);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 2.0 * dx;
            double oy = (random.nextDouble() - 0.5) * 2.0 * dy;
            double oz = (random.nextDouble() - 0.5) * 2.0 * dz;
            double vx = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vy = random.nextDouble() * speed;
            double vz = (random.nextDouble() - 0.5) * 2.0 * speed;
            SableCompat.addParticle(level, particle, cx + ox, cy + oy, cz + oz, vx, vy, vz);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        if (pressed) {
            float cracklePitch = ButtonFeedbackHelper.computeRandomizedPitch(1.0f, 0.08f, level.getRandom());
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.FURNACE_FIRE_CRACKLE, 0.55f, cracklePitch);
        } else {
            float latchPitch = ButtonFeedbackHelper.computeRandomizedPitch(1.2f, 0.06f, level.getRandom());
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.35f, latchPitch);
        }
    }
}
