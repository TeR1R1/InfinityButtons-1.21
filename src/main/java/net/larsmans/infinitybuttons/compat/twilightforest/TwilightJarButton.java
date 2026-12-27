package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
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
 * Animated client-side with zero {@code BlockEntity} overhead via the articulated client
 * animation framework (cork depression squash + elastic jar wiggle), emits double-helix
 * starlight or colorful musical note rings, plays 3-layer randomized audio (cork click +
 * Twilight Forest jar/cicada sound + glass chime), flares light emission, and powers
 * adjacent blocks and the supporting block below for 25 ticks.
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

        @SuppressWarnings("checkstyle:ParameterNumber")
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
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.CRYSTAL;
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
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!pressed || !level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        spawnJarParticleBurst(level, pos);
    }

    private void spawnJarParticleBurst(Level level, BlockPos pos) {
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        if (this.jarType == JarType.FIREFLY) {
            // Rising double-helix starlight burst
            int steps = ButtonFeedbackHelper.resolveScaledParticleCount(10);
            for (int i = 0; i < steps; i++) {
                double progress = i / (double) steps;
                double angle = progress * Math.PI * 3.0;
                double radius = 0.22 * (1.0 - progress * 0.35);
                double y = pos.getY() + 0.38 + progress * 0.65;
                SableCompat.addParticle(level, ParticleTypes.END_ROD,
                        cx + Math.cos(angle) * radius, y, cz + Math.sin(angle) * radius,
                        0.0, 0.015, 0.0);
                SableCompat.addParticle(level, ParticleTypes.GLOW,
                        cx - Math.cos(angle) * radius, y, cz - Math.sin(angle) * radius,
                        0.0, 0.02, 0.0);
            }
            spawnJarBurst(level, ParticleTypes.WAX_ON, cx, pos.getY() + 0.72, cz, 4, 0.18, 0.16, 0.18, 0.02);
        } else {
            // Expanding colorful musical note ring + acoustic shimmer
            int ringPoints = ButtonFeedbackHelper.resolveScaledParticleCount(6);
            for (int i = 0; i < ringPoints; i++) {
                double angle = (Math.PI * 2.0 * i) / ringPoints;
                double x = cx + Math.cos(angle) * 0.26;
                double z = cz + Math.sin(angle) * 0.26;
                double noteColor = (i * 4.0) / 24.0;
                SableCompat.addParticle(level, ParticleTypes.NOTE, x, pos.getY() + 0.88, z, noteColor, 0.0, 0.0);
            }
            spawnJarBurst(level, ParticleTypes.HAPPY_VILLAGER, cx, pos.getY() + 0.65, cz, 6, 0.20, 0.18, 0.20, 0.02);
        }
    }

    private static void spawnJarBurst(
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
        return pressed ? this.jarType.resolvePressSound() : this.jarType.resolveReleaseSound();
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        RandomSource random = level.getRandom();
        boolean enhanced = ButtonFeedbackHelper.shouldPlayEnhancedSounds(level);
        if (pressed) {
            // Verified Twilight Forest jar wiggle / cicada chirp (with vanilla fallback)
            level.playSound(player, pos, this.getClickSound(true), SoundSource.BLOCKS,
                    0.74f, enhanced ? TwilightSoundHelper.randomPitch(random, this.jarType.pressPitch(), 0.14f) : this.jarType.pressPitch());
        } else {
            level.playSound(player, pos, this.getClickSound(false), SoundSource.BLOCKS,
                    0.42f, enhanced ? TwilightSoundHelper.randomPitch(random, 0.88f, 0.10f) : 0.88f);
        }
        if (enhanced) {
            this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        if (pressed) {
            // Tactile wooden cork depression pop
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON,
                    0.36f, TwilightSoundHelper.randomPitch(random, 1.28f, 0.10f));
            // Delicate glass resonance chime
            SoundEvent chime = this.jarType == JarType.FIREFLY
                    ? SoundEvents.AMETHYST_CLUSTER_STEP
                    : SoundEvents.GLASS_HIT;
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, chime,
                    0.24f, TwilightSoundHelper.randomPitch(random, 1.62f, 0.12f));
        } else {
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
                    0.22f, TwilightSoundHelper.randomPitch(random, 1.12f, 0.08f));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        if (this.jarType == JarType.FIREFLY) {
            if (pressed || random.nextInt(3) == 0) {
                double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.45;
                double y = pos.getY() + 0.35 + random.nextDouble() * 0.45;
                double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.45;
                SableCompat.addParticle(level, pressed ? ParticleTypes.END_ROD : ParticleTypes.GLOW, x, y, z, 0.0, 0.015, 0.0);
            }
        } else if (pressed && random.nextInt(2) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            double y = pos.getY() + 0.9;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
            SableCompat.addParticle(level, ParticleTypes.NOTE, x, y, z, random.nextDouble(), 0.0, 0.0);
        }
    }
}
//?}
