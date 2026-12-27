package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class HoglinTrophyButton extends TrophyButton {
    public HoglinTrophyButton(Properties properties) {
        super(properties, MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_HOGLIN);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HoglinTrophyButton::new);
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON : SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF;
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return pressed ? SoundEvents.HOGLIN_AMBIENT : SoundEvents.WOOD_STEP;
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return pressed ? 0.22f : 0.18f;
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return pressed ? 1.12f : 0.85f;
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.22;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.22;
        spawnTrophyHalo(level, ParticleTypes.FLAME, pos, facing, 0.24, 6, 0.015);
        SableCompat.sendParticles(level, ParticleTypes.FLAME, cx, cy, cz, 5, 0.14, 0.12, 0.14, 0.025);
        SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy + 0.1, cz, 4, 0.14, 0.12, 0.14, 0.015);
    }

    @Override
    protected void spawnReleaseParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.18;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.18;
        SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.01);
        SableCompat.sendParticles(level, ParticleTypes.SMALL_FLAME, cx, cy + 0.04, cz, 2, 0.08, 0.06, 0.08, 0.01);
    }
}
