package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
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
        super(properties);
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
        return pressed ? SoundEvents.HOGLIN_AMBIENT : null;
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return 0.22f;
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return 1.15f;
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.2;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.2;
        level.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 5, 0.16, 0.14, 0.16, 0.02);
        level.sendParticles(ParticleTypes.SMOKE, cx, cy + 0.08, cz, 4, 0.14, 0.12, 0.14, 0.01);
    }
}
