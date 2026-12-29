package net.larsmans.infinitybuttons.compat.mynethersdelight;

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

public class NetherStoveSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public NetherStoveSecretButton(Properties properties, Supplier<Block> jadeBlockSupplier) {
        super(properties, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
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
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        if (pressed) {
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.56;
            double cy = pos.getY() + 0.5;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.56;
            spawnStoveBurst(level, ParticleTypes.FLAME, cx, cy, cz, 8, 0.18, 0.16, 0.18, 0.025);
            spawnStoveBurst(level, ParticleTypes.LAVA, cx, cy - 0.05, cz, 2, 0.12, 0.08, 0.12, 0.015);
            spawnStoveBurst(level, ParticleTypes.SMOKE, cx, cy + 0.14, cz, 6, 0.16, 0.14, 0.16, 0.018);
        } else {
            double cx = pos.getX() + 0.5 + facing.getStepX() * 0.54;
            double cy = pos.getY() + 0.55;
            double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.54;
            spawnStoveBurst(level, ParticleTypes.SMOKE, cx, cy, cz, 5, 0.14, 0.12, 0.14, 0.014);
        }
    }

    private static void spawnStoveBurst(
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
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, 0.6f, cracklePitch);
        } else {
            float hissPitch = ButtonFeedbackHelper.computeRandomizedPitch(1.3f, 0.08f, level.getRandom());
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.FIRE_EXTINGUISH, 0.25f, hissPitch);
        }
    }
}
