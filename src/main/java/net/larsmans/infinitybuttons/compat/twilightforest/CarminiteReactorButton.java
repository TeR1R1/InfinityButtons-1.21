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
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Disguised Carminite Reactor mechanism button.
 * Appears as an inactive Carminite Reactor block (with full Jade/WTHIT/TOP disguise support)
 * and erupts with an animated pulsing emissive carminite core via {@link TwilightMechanismBlockEntity},
 * crimson redstone ring &amp; portal spiral bursts, 3-layer reactor audio with pitch randomization,
 * dynamic light (4 -&gt; 13), and a 30-tick redstone signal when activated.
 */
public class CarminiteReactorButton extends AbstractSecretButton implements EntityBlock {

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
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TwilightMechanismBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType
    ) {
        if (!level.isClientSide) {
            return null;
        }
        if (blockEntityType == TwilightForestBlockEntities.MECHANISM_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<TwilightMechanismBlockEntity>) TwilightMechanismBlockEntity::clientTick;
            return ticker;
        }
        return null;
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
            spawnReactorPulseBurst(serverLevel, state, pos);
        }
    }

    private void spawnReactorPulseBurst(ServerLevel serverLevel, BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.58;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.58;

        // Crimson energy pulse ring across the activated face
        int ringPoints = 12;
        double radius = 0.28;
        for (int i = 0; i < ringPoints; i++) {
            double angle = (Math.PI * 2.0 * i) / ringPoints;
            double ox = facing.getAxis() == Direction.Axis.Z ? Math.cos(angle) * radius : 0.0;
            double oz = facing.getAxis() == Direction.Axis.X ? Math.cos(angle) * radius : 0.0;
            double oy = Math.sin(angle) * radius;
            serverLevel.sendParticles(DustParticleOptions.REDSTONE, cx + ox, cy + oy, cz + oz, 1, 0.02, 0.02, 0.02, 0.02);
        }
        // Portal vortex + bright energy core spark
        serverLevel.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, cy, pos.getZ() + 0.5, 12, 0.32, 0.32, 0.32, 0.16);
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, cx, cy, cz, 6, 0.18, 0.18, 0.18, 0.04);
        serverLevel.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 4, 0.12, 0.12, 0.12, 0.03);
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed
                ? TwilightSoundHelper.resolve(PRESS_SOUND_ID, SoundEvents.BEACON_ACTIVATE)
                : TwilightSoundHelper.resolve(RELEASE_SOUND_ID, SoundEvents.BEACON_DEACTIVATE);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        RandomSource random = level.getRandom();
        if (pressed) {
            // Layer 1: Crisp mechanical stone/redstone latch click
            level.playSound(player, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS,
                    0.42f, TwilightSoundHelper.randomPitch(random, 1.24f, 0.10f));
            // Layer 2: Verified Twilight Forest Carminite Reactor hum (with vanilla beacon fallback)
            level.playSound(player, pos, this.getClickSound(true), SoundSource.BLOCKS,
                    0.82f, TwilightSoundHelper.randomPitch(random, 1.12f, 0.12f));
            // Layer 3: Arcane energy surge resonance
            level.playSound(player, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS,
                    0.26f, TwilightSoundHelper.randomPitch(random, 1.48f, 0.10f));
        } else {
            level.playSound(null, pos, this.getClickSound(false), SoundSource.BLOCKS,
                    0.58f, TwilightSoundHelper.randomPitch(random, 0.90f, 0.10f));
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS,
                    0.30f, TwilightSoundHelper.randomPitch(random, 0.86f, 0.08f));
        }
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
