package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Disguised Carminite Reactor mechanism button.
 * Appears as an inactive Carminite Reactor block (with full Jade/WTHIT/TOP disguise support)
 * and erupts with glowing carminite veins, crimson redstone/portal pulses, reactor audio,
 * dynamic light (4 -> 13), and a 30-tick redstone signal when activated.
 */
public class CarminiteReactorButton extends AbstractSecretButton {

    public static final ResourceLocation PRESS_SOUND_ID =
            TwilightSoundHelper.tfSoundId("block.twilightforest.reactor.ambient");
    public static final ResourceLocation RELEASE_SOUND_ID =
            TwilightSoundHelper.tfSoundId("block.twilightforest.door.reappear");

    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape PRESSED_NORTH = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(4, 4, -1, 12, 12, 0)
    );
    private static final VoxelShape PRESSED_EAST = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(16, 4, 4, 17, 12, 12)
    );
    private static final VoxelShape PRESSED_SOUTH = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(4, 4, 16, 12, 12, 17)
    );
    private static final VoxelShape PRESSED_WEST = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(-1, 4, 4, 0, 12, 12)
    );

    private static final int REACTOR_PRESS_TICKS = 30;

    public CarminiteReactorButton(Properties properties, @Nullable Supplier<Block> jadeBlockSupplier) {
        super(properties, PRESSED_NORTH, PRESSED_EAST, PRESSED_SOUTH, PRESSED_WEST, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new CarminiteReactorButton(props, null));
    }

    @Override
    public int getPressTicks() {
        return REACTOR_PRESS_TICKS;
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5 + facing.getStepX() * 0.55;
            double y = pos.getY() + 0.5;
            double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.55;
            serverLevel.sendParticles(DustParticleOptions.REDSTONE, x, y, z, 14, 0.3, 0.3, 0.3, 0.02);
            serverLevel.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, y, pos.getZ() + 0.5, 10, 0.35, 0.35, 0.35, 0.15);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed
                ? TwilightSoundHelper.resolve(PRESS_SOUND_ID, SoundEvents.BEACON_ACTIVATE)
                : TwilightSoundHelper.resolve(RELEASE_SOUND_ID, SoundEvents.BEACON_DEACTIVATE);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        level.playSound(
                pressed ? player : null,
                pos,
                this.getClickSound(pressed),
                SoundSource.BLOCKS,
                pressed ? 0.85f : 0.6f,
                pressed ? 1.15f : 0.9f
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean pressed = state.getValue(PRESSED);
        if (!pressed && random.nextInt(4) != 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.56 + (random.nextDouble() - 0.5) * 0.5;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.56 + (random.nextDouble() - 0.5) * 0.5;
        level.addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0, 0.01, 0.0);
        if (pressed) {
            level.addParticle(ParticleTypes.PORTAL, x, y, z, 0.0, 0.04, 0.0);
        }
    }
}
//?}
