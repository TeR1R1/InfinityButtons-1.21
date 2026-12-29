package net.larsmans.infinitybuttons.compat.eternalstarlight;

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
 * Animated starlight crystal and core buttons for Eternal Starlight compatibility.
 * Supports all 24 {@code (AttachFace, Direction)} orientations, native Eternal Starlight
 * sound resolution with vanilla fallbacks, BER animations, and Sable-projected particles.
 */
public class EternalStarlightButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        BLUE_STARLIGHT_CRYSTAL(
                "blue_starlight_crystal_button",
                "blue_starlight_crystal_block",
                MapColor.COLOR_LIGHT_BLUE,
                SoundType.AMETHYST,
                25,
                6,
                12,
                false,
                0x55C8FF
        ),
        RED_STARLIGHT_CRYSTAL(
                "red_starlight_crystal_button",
                "red_starlight_crystal_block",
                MapColor.COLOR_RED,
                SoundType.AMETHYST,
                25,
                6,
                12,
                false,
                0xFF5566
        ),
        ECLIPSE_CORE(
                "eclipse_core_button",
                "eclipse_core",
                MapColor.COLOR_PURPLE,
                SoundType.AMETHYST,
                20,
                8,
                15,
                true,
                0xB86BFF
        ),
        BLAZING_STARCORE(
                "blazing_starcore_button",
                "blazing_starcore_block",
                MapColor.COLOR_ORANGE,
                SoundType.AMETHYST,
                30,
                9,
                15,
                false,
                0xFF9E3D
        );

        private final String blockId;
        private final String texturePath;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean toggleable;
        private final int accentRgb;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String texturePath,
                MapColor mapColor,
                SoundType soundType,
                int pressTicks,
                int restingLight,
                int pressedLight,
                boolean toggleable,
                int accentRgb
        ) {
            this.blockId = blockId;
            this.texturePath = texturePath;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.toggleable = toggleable;
            this.accentRgb = accentRgb;
        }

        public String blockId() {
            return this.blockId;
        }

        public String texturePath() {
            return this.texturePath;
        }

        public MapColor mapColor() {
            return this.mapColor;
        }

        public SoundType soundType() {
            return this.soundType;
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

        public boolean isToggleable() {
            return this.toggleable;
        }

        public int accentRgb() {
            return this.accentRgb;
        }

        public int accentRed() {
            return (this.accentRgb >> 16) & 0xFF;
        }

        public int accentGreen() {
            return (this.accentRgb >> 8) & 0xFF;
        }

        public int accentBlue() {
            return this.accentRgb & 0xFF;
        }
    }

    static final double SURFACE_OFFSET = 0.20;
    static final double SURFACE_JITTER = 0.42;

    static final DustParticleOptions BLUE_CRYSTAL_DUST = createDustParticle(0x55C8FF, 0.80f);
    static final DustParticleOptions RED_CRYSTAL_DUST = createDustParticle(0xFF5566, 0.80f);
    static final DustParticleOptions ECLIPSE_CORE_DUST = createDustParticle(0xB86BFF, 0.82f);
    static final DustParticleOptions BLAZING_STARCORE_DUST = createDustParticle(0xFF9E3D, 0.82f);

    private final Variant variant;

    public EternalStarlightButton(Properties properties, Variant variant) {
        super(false, true, properties);
        this.variant = Objects.requireNonNull(variant, "variant");
    }

    public static BlockBehaviour.Properties createProperties(Variant variant) {
        Objects.requireNonNull(variant, "variant");
        return createAnimatedProperties(
                variant.blockId(),
                variant.mapColor(),
                variant.soundType(),
                true,
                state -> variant.lightLevel(state.getValue(PRESSED))
        );
    }

    public Variant getVariant() {
        return this.variant;
    }

    static DustParticleOptions accentDustFor(Variant variant) {
        return switch (variant) {
            case BLUE_STARLIGHT_CRYSTAL -> BLUE_CRYSTAL_DUST;
            case RED_STARLIGHT_CRYSTAL -> RED_CRYSTAL_DUST;
            case ECLIPSE_CORE -> ECLIPSE_CORE_DUST;
            case BLAZING_STARCORE -> BLAZING_STARCORE_DUST;
        };
    }

    @Override
    public boolean isToggleable() {
        return this.variant.isToggleable();
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return EternalStarlightBlockEntities.ETERNAL_STARLIGHT_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EternalStarlightBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new EternalStarlightButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> EternalStarlightSoundHelper.resolveEtherTransformSound();
            case ECLIPSE_CORE -> pressed
                    ? EternalStarlightSoundHelper.resolveGolemPrepareChargeSound()
                    : EternalStarlightSoundHelper.resolveGolemPrepareBeamSound();
            case BLAZING_STARCORE -> pressed
                    ? EternalStarlightSoundHelper.resolveStarfireWhooshSound()
                    : EternalStarlightSoundHelper.resolveEtherTransformSound();
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.CRYSTAL;
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float volume = switch (this.variant) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> pressed ? 0.62f : 0.46f;
            case ECLIPSE_CORE -> pressed ? 0.66f : 0.54f;
            case BLAZING_STARCORE -> pressed ? 0.64f : 0.48f;
        };
        float pitch = switch (this.variant) {
            case BLUE_STARLIGHT_CRYSTAL -> pressed ? 1.24f : 0.96f;
            case RED_STARLIGHT_CRYSTAL -> pressed ? 1.08f : 0.86f;
            case ECLIPSE_CORE -> pressed ? 1.15f : 0.88f;
            case BLAZING_STARCORE -> pressed ? 1.18f : 0.92f;
        };
        ButtonFeedbackHelper.playPrimaryClickSound(
                player,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(pressed),
                volume,
                pitch,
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
        SoundEvent secondary = switch (this.variant) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL ->
                    pressed
                            ? EternalStarlightSoundHelper.resolveGolemPrepareChargeSound()
                            : EternalStarlightSoundHelper.resolveGolemPrepareBeamSound();
            case ECLIPSE_CORE -> EternalStarlightSoundHelper.resolveEtherTransformSound();
            case BLAZING_STARCORE ->
                    pressed
                            ? EternalStarlightSoundHelper.resolveGolemPrepareChargeSound()
                            : EternalStarlightSoundHelper.resolveStarfireWhooshSound();
        };
        ButtonFeedbackHelper.playLocalEnhancedSound(
                level, pos, secondary, pressed ? 0.30f : 0.24f, pressed ? 1.26f : 0.94f, pitchJitter
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        int chance = pressed ? 2 : 6;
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
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.END_ROD : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.016,
                    ny * 0.016 + 0.010,
                    nz * 0.016
            );
            case ECLIPSE_CORE -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.PORTAL : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.020 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.020 + 0.012,
                    nz * 0.020 + (random.nextDouble() - 0.5) * 0.014
            );
            case BLAZING_STARCORE -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.FLAME : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.022 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.022 + 0.016,
                    nz * 0.022 + (random.nextDouble() - 0.5) * 0.014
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

        DustParticleOptions accentDust = accentDustFor(this.variant);
        switch (this.variant) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> {
                spawnBurst(level, ParticleTypes.END_ROD, x, y, z, 8, 0.18, 0.16, 0.18, 0.036);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.14, 0.16, 0.024);
            }
            case ECLIPSE_CORE -> {
                spawnBurst(level, ParticleTypes.PORTAL, x, y, z, 10, 0.20, 0.18, 0.20, 0.044);
                spawnBurst(level, accentDust, x, y, z, 10, 0.18, 0.16, 0.18, 0.028);
            }
            case BLAZING_STARCORE -> {
                spawnBurst(level, ParticleTypes.FLAME, x, y, z, 10, 0.20, 0.18, 0.20, 0.042);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.16, 0.16, 0.026);
            }
        }
    }

    @Override
    protected void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos, SURFACE_OFFSET, SURFACE_OFFSET);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.04;
        double y = coords[1] + normal[1] * 0.04;
        double z = coords[2] + normal[2] * 0.04;
        spawnBurst(level, accentDustFor(this.variant), x, y, z, 6, 0.14, 0.12, 0.14, 0.020);
    }
}
