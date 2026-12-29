package net.larsmans.infinitybuttons.compat.bwg;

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
 * Animated arcane imbued wood and frosted amber crystal buttons for Oh The Biomes We've Gone
 * compatibility. Supports all 24 {@code (AttachFace, Direction)} orientations, native BWG sound
 * resolution with vanilla fallbacks, BER animations, and Sable-projected particles.
 */
public class BwgArcaneButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        BLUE_ENCHANTED_IMBUED(
                "blue_enchanted_imbued_button",
                "blue_enchanted/imbued_wood",
                MapColor.COLOR_BLUE,
                SoundType.WOOD,
                25,
                7,
                13,
                false,
                false,
                0x55AAFF
        ),
        GREEN_ENCHANTED_IMBUED(
                "green_enchanted_imbued_button",
                "green_enchanted/imbued_wood",
                MapColor.COLOR_GREEN,
                SoundType.WOOD,
                25,
                7,
                13,
                false,
                false,
                0x4CE88A
        ),
        FROSTED_AMBER(
                "frosted_amber_button",
                "frosted_amber_block",
                MapColor.ICE,
                SoundType.AMETHYST,
                25,
                5,
                11,
                true,
                true,
                0x9EE8FF
        );

        private final String blockId;
        private final String texturePath;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean requiresCorrectTool;
        private final boolean translucent;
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
                boolean requiresCorrectTool,
                boolean translucent,
                int accentRgb
        ) {
            this.blockId = blockId;
            this.texturePath = texturePath;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.requiresCorrectTool = requiresCorrectTool;
            this.translucent = translucent;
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

        public boolean requiresCorrectTool() {
            return this.requiresCorrectTool;
        }

        public boolean isTranslucent() {
            return this.translucent;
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

    static final DustParticleOptions BLUE_ARCANE_DUST = createDustParticle(0x55AAFF, 0.80f);
    static final DustParticleOptions GREEN_ARCANE_DUST = createDustParticle(0x4CE88A, 0.80f);
    static final DustParticleOptions FROSTED_AMBER_DUST = createDustParticle(0x9EE8FF, 0.82f);

    private final Variant variant;

    public BwgArcaneButton(Properties properties, Variant variant) {
        super(false, true, properties);
        this.variant = Objects.requireNonNull(variant, "variant");
    }

    public static BlockBehaviour.Properties createProperties(Variant variant) {
        Objects.requireNonNull(variant, "variant");
        return createAnimatedProperties(
                variant.blockId(),
                variant.mapColor(),
                variant.soundType(),
                variant.requiresCorrectTool(),
                state -> variant.lightLevel(state.getValue(PRESSED))
        );
    }

    public Variant getVariant() {
        return this.variant;
    }

    public boolean isTranslucent() {
        return this.variant.isTranslucent();
    }

    static DustParticleOptions accentDustFor(Variant variant) {
        return switch (variant) {
            case BLUE_ENCHANTED_IMBUED -> BLUE_ARCANE_DUST;
            case GREEN_ENCHANTED_IMBUED -> GREEN_ARCANE_DUST;
            case FROSTED_AMBER -> FROSTED_AMBER_DUST;
        };
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return BwgBlockEntities.BWG_ARCANE_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BwgArcaneBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new BwgArcaneButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED ->
                    pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case FROSTED_AMBER -> BwgSoundHelper.resolveBlizzardStartSound();
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return this.variant == Variant.FROSTED_AMBER
                ? MaterialFeedbackType.CRYSTAL
                : MaterialFeedbackType.WOOD;
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float volume = switch (this.variant) {
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> pressed ? 0.56f : 0.44f;
            case FROSTED_AMBER -> pressed ? 0.62f : 0.46f;
        };
        float pitch = switch (this.variant) {
            case BLUE_ENCHANTED_IMBUED -> pressed ? 1.18f : 0.94f;
            case GREEN_ENCHANTED_IMBUED -> pressed ? 1.08f : 0.88f;
            case FROSTED_AMBER -> pressed ? 1.22f : 0.96f;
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
    protected void playAdditionalClientEnhancedSounds(
            LevelAccessor level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        float pitchJitter = this.getFeedbackProfile(state).pitchJitter();
        SoundEvent secondary = switch (this.variant) {
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED ->
                    pressed ? SoundEvents.ENCHANTMENT_TABLE_USE : SoundEvents.AMETHYST_BLOCK_CHIME;
            case FROSTED_AMBER -> SoundEvents.AMETHYST_BLOCK_CHIME;
        };
        ButtonFeedbackHelper.playLocalEnhancedSound(
                level, pos, secondary, pressed ? 0.28f : 0.22f, pressed ? 1.24f : 0.92f, pitchJitter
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
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.ENCHANT : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.018 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.018 + 0.014,
                    nz * 0.018 + (random.nextDouble() - 0.5) * 0.014
            );
            case FROSTED_AMBER -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.SNOWFLAKE : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.016 + (random.nextDouble() - 0.5) * 0.012,
                    ny * 0.016 + 0.010,
                    nz * 0.016 + (random.nextDouble() - 0.5) * 0.012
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
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> {
                spawnBurst(level, ParticleTypes.ENCHANT, x, y, z, 10, 0.20, 0.18, 0.20, 0.042);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.14, 0.16, 0.024);
            }
            case FROSTED_AMBER -> {
                spawnBurst(level, ParticleTypes.SNOWFLAKE, x, y, z, 10, 0.20, 0.18, 0.20, 0.038);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.14, 0.16, 0.024);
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
