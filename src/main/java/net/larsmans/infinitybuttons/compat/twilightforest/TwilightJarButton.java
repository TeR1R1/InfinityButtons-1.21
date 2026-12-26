package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
//? if >=1.21.4 {
/*import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Interactive Twilight Forest critter jar button (Firefly Jar / Cicada Jar).
 * Pressing depresses the wooden cork lid into the mason jar, flares light emission,
 * plays Twilight Forest jar/cicada audio (with vanilla fallback), emits glowing/musical
 * particles, and powers adjacent blocks and the supporting block below for 25 ticks.
 */
public class TwilightJarButton extends AbstractHorizontalButton implements SimpleWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public enum JarType {
        FIREFLY(
                "firefly_jar",
                TwilightSoundHelper.tfSoundId("block.twilightforest.jar.wiggle"),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                TwilightSoundHelper.tfSoundId("block.twilightforest.jar.lid_swap"),
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ParticleTypes.END_ROD,
                ParticleTypes.GLOW,
                10,
                15,
                1.15f
        ),
        CICADA(
                "cicada_jar",
                TwilightSoundHelper.tfSoundId("block.twilightforest.cicada"),
                SoundEvents.NOTE_BLOCK_CHIME.value(),
                TwilightSoundHelper.tfSoundId("block.twilightforest.jar.lid_swap"),
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ParticleTypes.NOTE,
                ParticleTypes.HAPPY_VILLAGER,
                0,
                6,
                1.0f
        );

        private final String upstreamItemPath;
        private final ResourceLocation pressSoundId;
        private final SoundEvent pressFallbackSound;
        private final ResourceLocation releaseSoundId;
        private final SoundEvent releaseFallbackSound;
        private final ParticleOptions burstParticle;
        private final ParticleOptions ambientParticle;
        private final int idleLight;
        private final int pressedLight;
        private final float pressPitch;

        JarType(
                String upstreamItemPath,
                ResourceLocation pressSoundId,
                SoundEvent pressFallbackSound,
                ResourceLocation releaseSoundId,
                SoundEvent releaseFallbackSound,
                ParticleOptions burstParticle,
                ParticleOptions ambientParticle,
                int idleLight,
                int pressedLight,
                float pressPitch
        ) {
            this.upstreamItemPath = upstreamItemPath;
            this.pressSoundId = pressSoundId;
            this.pressFallbackSound = pressFallbackSound;
            this.releaseSoundId = releaseSoundId;
            this.releaseFallbackSound = releaseFallbackSound;
            this.burstParticle = burstParticle;
            this.ambientParticle = ambientParticle;
            this.idleLight = idleLight;
            this.pressedLight = pressedLight;
            this.pressPitch = pressPitch;
        }

        public String upstreamItemPath() {
            return this.upstreamItemPath;
        }

        public ResourceLocation pressSoundId() {
            return this.pressSoundId;
        }

        public ResourceLocation releaseSoundId() {
            return this.releaseSoundId;
        }

        public int idleLight() {
            return this.idleLight;
        }

        public int pressedLight() {
            return this.pressedLight;
        }

        public int lightForState(BlockState state) {
            return state.getValue(PRESSED) ? this.pressedLight : this.idleLight;
        }

        public SoundEvent resolvePressSound() {
            return TwilightSoundHelper.resolve(this.pressSoundId, this.pressFallbackSound);
        }

        public SoundEvent resolveReleaseSound() {
            return TwilightSoundHelper.resolve(this.releaseSoundId, this.releaseFallbackSound);
        }

        public ParticleOptions burstParticle() {
            return this.burstParticle;
        }

        public ParticleOptions ambientParticle() {
            return this.ambientParticle;
        }

        public float pressPitch() {
            return this.pressPitch;
        }
    }

    private static final VoxelShape IDLE_SHAPE = Shapes.or(
            Block.box(3, 0, 3, 13, 14, 13),
            Block.box(4, 12, 4, 12, 16, 12)
    );
    private static final VoxelShape PRESSED_SHAPE = Shapes.or(
            Block.box(3, 0, 3, 13, 14, 13),
            Block.box(4, 11, 4, 12, 14, 12)
    );
    private static final int JAR_PRESS_TICKS = 25;

    private final JarType jarType;

    public TwilightJarButton(Properties properties, JarType jarType) {
        super(properties, IDLE_SHAPE, IDLE_SHAPE, IDLE_SHAPE, IDLE_SHAPE,
                PRESSED_SHAPE, PRESSED_SHAPE, PRESSED_SHAPE, PRESSED_SHAPE);
        this.jarType = Objects.requireNonNull(jarType, "jarType");
        this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, false));
    }

    public JarType getJarType() {
        return this.jarType;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new TwilightJarButton(props, this.jarType));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return super.getStateForPlacement(context)
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
    //?}

    @Override
    public int getPressTicks() {
        return JAR_PRESS_TICKS;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) && direction == Direction.UP ? 15 : 0;
    }

    @Override
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.65;
            double z = pos.getZ() + 0.5;
            serverLevel.sendParticles(this.jarType.burstParticle(), x, y, z, 8, 0.2, 0.25, 0.2, 0.03);
            serverLevel.sendParticles(this.jarType.ambientParticle(), x, y, z, 6, 0.18, 0.2, 0.18, 0.02);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? this.jarType.resolvePressSound() : this.jarType.resolveReleaseSound();
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        level.playSound(
                player,
                pos,
                this.getClickSound(pressed),
                SoundSource.BLOCKS,
                pressed ? 0.75f : 0.4f,
                pressed ? this.jarType.pressPitch() : 0.85f
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean pressed = state.getValue(PRESSED);
        if (this.jarType == JarType.FIREFLY) {
            if (pressed || random.nextInt(3) == 0) {
                double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.45;
                double y = pos.getY() + 0.35 + random.nextDouble() * 0.45;
                double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.45;
                level.addParticle(pressed ? ParticleTypes.END_ROD : ParticleTypes.GLOW, x, y, z, 0.0, 0.015, 0.0);
            }
        } else if (pressed && random.nextInt(2) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            double y = pos.getY() + 0.9;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            level.addParticle(ParticleTypes.NOTE, x, y, z, random.nextDouble(), 0.0, 0.0);
        }
    }
}
//?}
