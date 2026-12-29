package net.larsmans.infinitybuttons.compat.ad_astra;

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
 * Sci-fi airlock console and glowing energy pillar buttons for Ad Astra compatibility.
 * Supports all 24 {@code (AttachFace, Direction)} orientations, native Ad Astra pneumatic and
 * oxygen sound resolution with vanilla metal fallbacks, BER animations, and Sable-projected particles.
 */
public class AdAstraButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        DESH_AIRLOCK_CONSOLE(
                "desh_airlock_console_button",
                "desh_panel",
                MapColor.GOLD,
                30,
                2,
                10,
                true,
                0xF5B942
        ),
        OSTRUM_AIRLOCK_CONSOLE(
                "ostrum_airlock_console_button",
                "ostrum_panel",
                MapColor.TERRACOTTA_PURPLE,
                30,
                2,
                10,
                true,
                0xC691B4
        ),
        CALORITE_AIRLOCK_CONSOLE(
                "calorite_airlock_console_button",
                "calorite_panel",
                MapColor.CRIMSON_STEM,
                30,
                2,
                10,
                true,
                0xF24B59
        ),
        IRON_AIRLOCK_CONSOLE(
                "iron_airlock_console_button",
                "iron_panel",
                MapColor.METAL,
                30,
                2,
                10,
                true,
                0x6CE5FF
        ),
        GLOWING_DESH_PILLAR(
                "glowing_desh_pillar_button",
                "glowing_desh_pillar",
                MapColor.GOLD,
                25,
                7,
                15,
                false,
                0xFFD166
        ),
        GLOWING_OSTRUM_PILLAR(
                "glowing_ostrum_pillar_button",
                "glowing_ostrum_pillar",
                MapColor.TERRACOTTA_PURPLE,
                25,
                7,
                15,
                false,
                0xDDA8D0
        ),
        GLOWING_CALORITE_PILLAR(
                "glowing_calorite_pillar_button",
                "glowing_calorite_pillar",
                MapColor.CRIMSON_STEM,
                25,
                7,
                15,
                false,
                0xFF5E6C
        );

        private final String blockId;
        private final String texturePath;
        private final MapColor mapColor;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean airlockConsole;
        private final int accentRgb;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String texturePath,
                MapColor mapColor,
                int pressTicks,
                int restingLight,
                int pressedLight,
                boolean airlockConsole,
                int accentRgb
        ) {
            this.blockId = blockId;
            this.texturePath = texturePath;
            this.mapColor = mapColor;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.airlockConsole = airlockConsole;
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

        public boolean isAirlockConsole() {
            return this.airlockConsole;
        }

        public boolean isGlowingPillar() {
            return !this.airlockConsole;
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

    static final DustParticleOptions DESH_SPARK_DUST = createDustParticle(0xF5B942, 0.78f);
    static final DustParticleOptions OSTRUM_SPARK_DUST = createDustParticle(0xC691B4, 0.78f);
    static final DustParticleOptions CALORITE_SPARK_DUST = createDustParticle(0xF24B59, 0.78f);
    static final DustParticleOptions IRON_VENT_DUST = createDustParticle(0x6CE5FF, 0.78f);

    private final Variant variant;

    public AdAstraButton(Properties properties, Variant variant) {
        super(false, true, properties);
        this.variant = Objects.requireNonNull(variant, "variant");
    }

    public static BlockBehaviour.Properties createProperties(Variant variant) {
        Objects.requireNonNull(variant, "variant");
        return createAnimatedProperties(
                variant.blockId(),
                variant.mapColor(),
                SoundType.METAL,
                true,
                state -> variant.lightLevel(state.getValue(PRESSED))
        );
    }

    public Variant getVariant() {
        return this.variant;
    }

    static DustParticleOptions accentDustFor(Variant variant) {
        return switch (variant) {
            case DESH_AIRLOCK_CONSOLE, GLOWING_DESH_PILLAR -> DESH_SPARK_DUST;
            case OSTRUM_AIRLOCK_CONSOLE, GLOWING_OSTRUM_PILLAR -> OSTRUM_SPARK_DUST;
            case CALORITE_AIRLOCK_CONSOLE, GLOWING_CALORITE_PILLAR -> CALORITE_SPARK_DUST;
            case IRON_AIRLOCK_CONSOLE -> IRON_VENT_DUST;
        };
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return AdAstraBlockEntities.AD_ASTRA_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AdAstraButtonBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new AdAstraButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (this.variant.isAirlockConsole()) {
            return AdAstraSoundHelper.resolveSlidingDoorSound(pressed);
        }
        return AdAstraSoundHelper.resolveOxygenSound(pressed);
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float volume = this.variant.isAirlockConsole()
                ? (pressed ? 0.64f : 0.48f)
                : (pressed ? 0.60f : 0.45f);
        float pitch = this.variant.isAirlockConsole()
                ? (pressed ? 1.12f : 0.90f)
                : (pressed ? 1.18f : 0.94f);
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
        if (this.variant.isAirlockConsole()) {
            SoundEvent pneumatic = AdAstraSoundHelper.resolveOxygenSound(pressed);
            ButtonFeedbackHelper.playLocalEnhancedSound(
                    level, pos, pneumatic, pressed ? 0.34f : 0.28f, pressed ? 1.24f : 0.92f, pitchJitter
            );
        } else {
            SoundEvent doorChime = AdAstraSoundHelper.resolveSlidingDoorSound(pressed);
            ButtonFeedbackHelper.playLocalEnhancedSound(
                    level, pos, doorChime, pressed ? 0.30f : 0.24f, pressed ? 1.32f : 1.05f, pitchJitter
            );
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        int chance = this.variant.isGlowingPillar() ? (pressed ? 2 : 5) : (pressed ? 3 : 8);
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

        if (this.variant.isAirlockConsole()) {
            if (pressed) {
                SableCompat.addParticle(
                        level,
                        ParticleTypes.CLOUD,
                        x, y, z,
                        nx * 0.022 + (random.nextDouble() - 0.5) * 0.012,
                        ny * 0.022 + 0.010,
                        nz * 0.022 + (random.nextDouble() - 0.5) * 0.012
                );
            } else {
                SableCompat.addParticle(
                        level,
                        accentDustFor(this.variant),
                        x, y, z,
                        nx * 0.010,
                        ny * 0.010 + 0.008,
                        nz * 0.010
                );
            }
        } else {
            SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.ELECTRIC_SPARK : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.020 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.020 + 0.014,
                    nz * 0.020 + (random.nextDouble() - 0.5) * 0.014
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
        if (this.variant.isAirlockConsole()) {
            spawnBurst(level, ParticleTypes.CLOUD, x, y, z, 6, 0.18, 0.14, 0.18, 0.032);
            spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.14, 0.16, 0.024);
        } else {
            spawnBurst(level, ParticleTypes.ELECTRIC_SPARK, x, y, z, 10, 0.20, 0.18, 0.20, 0.048);
            spawnBurst(level, accentDust, x, y, z, 10, 0.18, 0.16, 0.18, 0.028);
        }
    }
}
