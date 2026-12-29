package net.larsmans.infinitybuttons.compat.bumblezone;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Animated redstone buttons for The Bumblezone compatibility:
 * resonant Glistering Honey Crystal, viscous long-pulse Royal Jelly,
 * and toggleable dynamic-light Luminescent Wax buttons.
 */
public class BumblezoneAnimatedButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        GLISTERING_HONEY_CRYSTAL(
                "glistering_honey_crystal_button",
                MapColor.GOLD,
                SoundType.AMETHYST,
                false,
                false,
                false,
                true,
                25,
                3,
                10,
                true
        ),
        ROYAL_JELLY(
                "royal_jelly_button",
                MapColor.TERRACOTTA_YELLOW,
                SoundType.HONEY_BLOCK,
                false,
                false,
                false,
                true,
                50,
                0,
                4,
                true
        ),
        LUMINESCENT_WAX(
                "luminescent_wax_button",
                MapColor.COLOR_YELLOW,
                SoundType.HONEY_BLOCK,
                false,
                true,
                true,
                false,
                30,
                7,
                14,
                true
        );

        private final String blockId;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final boolean projectile;
        private final boolean toggle;
        private final boolean translucent;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean idleBreathing;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                boolean projectile,
                boolean toggle,
                boolean translucent,
                int pressTicks,
                int restingLight,
                int pressedLight,
                boolean idleBreathing
        ) {
            this.blockId = blockId;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.requiresTool = requiresTool;
            this.projectile = projectile;
            this.toggle = toggle;
            this.translucent = translucent;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.idleBreathing = idleBreathing;
        }

        public String blockId() {
            return this.blockId;
        }

        public MapColor mapColor() {
            return this.mapColor;
        }

        public SoundType soundType() {
            return this.soundType;
        }

        public boolean requiresTool() {
            return this.requiresTool;
        }

        public boolean projectile() {
            return this.projectile;
        }

        public boolean isToggle() {
            return this.toggle;
        }

        public boolean translucent() {
            return this.translucent;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public int restingLight() {
            return this.restingLight;
        }

        public int pressedLight() {
            return this.pressedLight;
        }

        public int lightLevel(boolean pressed) {
            return pressed ? this.pressedLight : this.restingLight;
        }

        public boolean hasIdleBreathing() {
            return this.idleBreathing;
        }
    }

    static final double SURFACE_OFFSET = 0.20;
    static final double SURFACE_JITTER = 0.42;

    static final DustParticleOptions HONEY_CRYSTAL_DUST = createDustParticle(0xFFD54F, 0.85f);
    static final DustParticleOptions ROYAL_JELLY_DUST = createDustParticle(0xF6B73C, 0.90f);
    static final DustParticleOptions LUMINESCENT_WAX_DUST = createDustParticle(0xFFF176, 0.82f);

    private final Variant variant;

    public BumblezoneAnimatedButton(Properties properties, Variant variant) {
        super(Objects.requireNonNull(variant, "variant").projectile(), true, properties);
        this.variant = variant;
    }

    public static BlockBehaviour.Properties createProperties(Variant variant) {
        Objects.requireNonNull(variant, "variant");
        return createAnimatedProperties(
                variant.blockId(),
                variant.mapColor(),
                variant.soundType(),
                variant.requiresTool(),
                state -> variant.lightLevel(state.getValue(PRESSED))
        );
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    public boolean isToggleable() {
        return this.variant.isToggle();
    }

    public boolean isTranslucent() {
        return this.variant.translucent();
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return BumblezoneBlockEntities.BUMBLEZONE_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BumblezoneAnimatedBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new BumblezoneAnimatedButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> pressed
                    ? BumblezoneSoundHelper.resolveHoneyCrystalChime()
                    : SoundEvents.AMETHYST_BLOCK_STEP;
            case ROYAL_JELLY -> pressed
                    ? BumblezoneSoundHelper.resolveRoyalJellySlide()
                    : SoundEvents.HONEY_BLOCK_PLACE;
            case LUMINESCENT_WAX -> pressed
                    ? SoundEvents.HONEYCOMB_WAX_ON
                    : SoundEvents.HONEY_BLOCK_STEP;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> MaterialFeedbackType.CRYSTAL;
            case ROYAL_JELLY -> MaterialFeedbackType.WATER;
            case LUMINESCENT_WAX -> MaterialFeedbackType.FLAME;
        };
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float primaryVolume = switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> pressed ? 0.68f : 0.44f;
            case ROYAL_JELLY -> pressed ? 0.72f : 0.48f;
            case LUMINESCENT_WAX -> pressed ? 0.66f : 0.46f;
        };
        float primaryPitch = switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> pressed ? 1.15f : 0.90f;
            case ROYAL_JELLY -> pressed ? 0.85f : 0.75f;
            case LUMINESCENT_WAX -> pressed ? 1.10f : 0.88f;
        };
        ButtonFeedbackHelper.playPrimaryClickSound(
                player,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(pressed),
                primaryVolume,
                primaryPitch,
                pressed
        );
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        this.playPrimaryClickSound(player, level, pos, pressed);
        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, state, pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        float pitchJitter = this.getFeedbackProfile(state).pitchJitter();
        switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.36f, 1.24f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.24f, 0.98f, pitchJitter);
                }
            }
            case ROYAL_JELLY -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.HONEY_BLOCK_SLIDE, 0.32f, 0.82f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.HONEY_BLOCK_BREAK, 0.22f, 0.92f, pitchJitter);
                }
            }
            case LUMINESCENT_WAX -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.28f, 1.32f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.CANDLE_EXTINGUISH, 0.26f, 1.05f, pitchJitter);
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        int chance = pressed ? 2 : 5;
        if (random.nextInt(chance) != 0) {
            return;
        }
        double[] coords = surfacePoint(state, pos, random, SURFACE_OFFSET, SURFACE_OFFSET, SURFACE_JITTER);
        double[] normal = outwardNormal(state);
        double x = coords[0];
        double y = coords[1];
        double z = coords[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.END_ROD : HONEY_CRYSTAL_DUST,
                    x, y, z,
                    nx * 0.016 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.016 + 0.018,
                    nz * 0.016 + (random.nextDouble() - 0.5) * 0.014
            );
            case ROYAL_JELLY -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.FALLING_HONEY : ROYAL_JELLY_DUST,
                    x, y, z,
                    nx * 0.010,
                    ny * 0.010 - 0.008,
                    nz * 0.010
            );
            case LUMINESCENT_WAX -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.GLOW : LUMINESCENT_WAX_DUST,
                    x, y, z,
                    nx * 0.014 + (random.nextDouble() - 0.5) * 0.012,
                    ny * 0.014 + 0.016,
                    nz * 0.014 + (random.nextDouble() - 0.5) * 0.012
            );
        }
    }

    @Override
    protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos, SURFACE_OFFSET, SURFACE_OFFSET);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.05;
        double y = coords[1] + normal[1] * 0.05;
        double z = coords[2] + normal[2] * 0.05;

        switch (this.variant) {
            case GLISTERING_HONEY_CRYSTAL -> {
                spawnBurst(level, ParticleTypes.END_ROD, x, y, z, 8, 0.22, 0.18, 0.22, 0.04);
                spawnBurst(level, HONEY_CRYSTAL_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.025);
            }
            case ROYAL_JELLY -> {
                spawnBurst(level, ParticleTypes.FALLING_HONEY, x, y, z, 8, 0.18, 0.12, 0.18, 0.02);
                spawnBurst(level, ROYAL_JELLY_DUST, x, y, z, 8, 0.16, 0.12, 0.16, 0.02);
            }
            case LUMINESCENT_WAX -> {
                spawnBurst(level, ParticleTypes.GLOW, x, y, z, 10, 0.22, 0.18, 0.22, 0.035);
                spawnBurst(level, LUMINESCENT_WAX_DUST, x, y, z, 8, 0.18, 0.16, 0.18, 0.025);
            }
        }
    }

    @Override
    protected void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
        if (this.variant == Variant.LUMINESCENT_WAX) {
            double[] coords = surfaceCenter(state, pos, SURFACE_OFFSET, SURFACE_OFFSET);
            spawnBurst(level, LUMINESCENT_WAX_DUST, coords[0], coords[1], coords[2], 6, 0.16, 0.14, 0.16, 0.02);
        }
    }
}
