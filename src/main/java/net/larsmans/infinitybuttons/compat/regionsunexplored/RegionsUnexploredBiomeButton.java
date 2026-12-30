package net.larsmans.infinitybuttons.compat.regionsunexplored;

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
 * Animated biome feature buttons for Regions Unexplored compatibility:
 * volcanic ash vent (short pulse + smoke/ash plume), brimwood magma (toggleable thermal pulse +
 * flame/lava embers), and 4 glowing bioshroom buttons (ambient/pressed bioluminescence + spores).
 * Supports all 24 {@code (AttachFace, Direction)} orientations, BER animations, and Sable-projected particles.
 */
public class RegionsUnexploredBiomeButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        ASH_VENT(
                "ash_vent_button",
                "ash_vent_top",
                "ash_vent_side",
                MapColor.COLOR_GRAY,
                SoundType.BASALT,
                true,
                12,
                0,
                3,
                false,
                0xA3A3A3
        ),
        BRIMWOOD_MAGMA(
                "brimwood_magma_button",
                "brimwood_log_magma",
                "brimwood_log_magma",
                MapColor.NETHER,
                SoundType.NETHER_WOOD,
                false,
                30,
                6,
                14,
                true,
                0xFF6B2B
        ),
        GLOWING_BLUE_BIOSHROOM(
                "glowing_blue_bioshroom_button",
                "glowing_blue_bioshroom_block",
                "glowing_blue_bioshroom_block",
                MapColor.COLOR_LIGHT_BLUE,
                SoundType.FUNGUS,
                false,
                25,
                7,
                13,
                false,
                0x4FC3FF
        ),
        GLOWING_GREEN_BIOSHROOM(
                "glowing_green_bioshroom_button",
                "glowing_green_bioshroom_block",
                "glowing_green_bioshroom_block",
                MapColor.COLOR_LIGHT_GREEN,
                SoundType.FUNGUS,
                false,
                25,
                7,
                13,
                false,
                0x52E67C
        ),
        GLOWING_PINK_BIOSHROOM(
                "glowing_pink_bioshroom_button",
                "glowing_pink_bioshroom_block",
                "glowing_pink_bioshroom_block",
                MapColor.COLOR_PINK,
                SoundType.FUNGUS,
                false,
                25,
                7,
                13,
                false,
                0xFF77C8
        ),
        GLOWING_YELLOW_BIOSHROOM(
                "glowing_yellow_bioshroom_button",
                "glowing_yellow_bioshroom_block",
                "glowing_yellow_bioshroom_block",
                MapColor.COLOR_YELLOW,
                SoundType.FUNGUS,
                false,
                25,
                7,
                13,
                false,
                0xFFE35C
        );

        private final String blockId;
        private final String topTexturePath;
        private final String sideTexturePath;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean toggleable;
        private final int accentRgb;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String topTexturePath,
                String sideTexturePath,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                int pressTicks,
                int restingLight,
                int pressedLight,
                boolean toggleable,
                int accentRgb
        ) {
            this.blockId = blockId;
            this.topTexturePath = topTexturePath;
            this.sideTexturePath = sideTexturePath;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.requiresTool = requiresTool;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.toggleable = toggleable;
            this.accentRgb = accentRgb;
        }

        public String blockId() {
            return this.blockId;
        }

        public String topTexturePath() {
            return this.topTexturePath;
        }

        public String sideTexturePath() {
            return this.sideTexturePath;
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

        public boolean isBioshroom() {
            return this == GLOWING_BLUE_BIOSHROOM
                    || this == GLOWING_GREEN_BIOSHROOM
                    || this == GLOWING_PINK_BIOSHROOM
                    || this == GLOWING_YELLOW_BIOSHROOM;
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

    static final DustParticleOptions ASH_VENT_DUST = createDustParticle(0xA3A3A3, 0.85f);
    static final DustParticleOptions BRIMWOOD_MAGMA_DUST = createDustParticle(0xFF6B2B, 0.85f);
    static final DustParticleOptions BLUE_BIOSHROOM_DUST = createDustParticle(0x4FC3FF, 0.78f);
    static final DustParticleOptions GREEN_BIOSHROOM_DUST = createDustParticle(0x52E67C, 0.78f);
    static final DustParticleOptions PINK_BIOSHROOM_DUST = createDustParticle(0xFF77C8, 0.78f);
    static final DustParticleOptions YELLOW_BIOSHROOM_DUST = createDustParticle(0xFFE35C, 0.78f);

    private final Variant variant;

    public RegionsUnexploredBiomeButton(Properties properties, Variant variant) {
        super(false, true, properties);
        this.variant = Objects.requireNonNull(variant, "variant");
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

    static DustParticleOptions accentDustFor(Variant variant) {
        return switch (variant) {
            case ASH_VENT -> ASH_VENT_DUST;
            case BRIMWOOD_MAGMA -> BRIMWOOD_MAGMA_DUST;
            case GLOWING_BLUE_BIOSHROOM -> BLUE_BIOSHROOM_DUST;
            case GLOWING_GREEN_BIOSHROOM -> GREEN_BIOSHROOM_DUST;
            case GLOWING_PINK_BIOSHROOM -> PINK_BIOSHROOM_DUST;
            case GLOWING_YELLOW_BIOSHROOM -> YELLOW_BIOSHROOM_DUST;
        };
    }

    @Override
    public boolean isToggleable() {
        return this.variant.isToggleable();
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return RegionsUnexploredBlockEntities.REGIONS_UNEXPLORED_BIOME_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RegionsUnexploredBiomeBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new RegionsUnexploredBiomeButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case ASH_VENT -> pressed ? SoundEvents.BASALT_BREAK : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case BRIMWOOD_MAGMA -> pressed ? SoundEvents.FIRECHARGE_USE : SoundEvents.FIRE_EXTINGUISH;
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                    pressed ? SoundEvents.FUNGUS_PLACE : SoundEvents.SHROOMLIGHT_STEP;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case ASH_VENT -> MaterialFeedbackType.STONE;
            case BRIMWOOD_MAGMA -> MaterialFeedbackType.WOOD;
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                    MaterialFeedbackType.CRYSTAL;
        };
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float volume = switch (this.variant) {
            case ASH_VENT -> pressed ? 0.58f : 0.44f;
            case BRIMWOOD_MAGMA -> pressed ? 0.60f : 0.48f;
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                    pressed ? 0.54f : 0.42f;
        };
        float pitch = switch (this.variant) {
            case ASH_VENT -> pressed ? 1.12f : 0.86f;
            case BRIMWOOD_MAGMA -> pressed ? 1.05f : 0.82f;
            case GLOWING_BLUE_BIOSHROOM -> pressed ? 1.24f : 0.96f;
            case GLOWING_GREEN_BIOSHROOM -> pressed ? 1.18f : 0.92f;
            case GLOWING_PINK_BIOSHROOM -> pressed ? 1.28f : 1.00f;
            case GLOWING_YELLOW_BIOSHROOM -> pressed ? 1.20f : 0.94f;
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
            case ASH_VENT -> SoundEvents.LAVA_EXTINGUISH;
            case BRIMWOOD_MAGMA -> pressed ? SoundEvents.LAVA_POP : SoundEvents.BASALT_STEP;
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                    SoundEvents.AMETHYST_BLOCK_CHIME;
        };
        ButtonFeedbackHelper.playLocalEnhancedSound(
                level, pos, secondary, pressed ? 0.28f : 0.20f, pressed ? 1.18f : 0.90f, pitchJitter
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
            case ASH_VENT -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMOKE,
                    x, y, z,
                    nx * 0.026 + (random.nextDouble() - 0.5) * 0.012,
                    ny * 0.026 + 0.018,
                    nz * 0.026 + (random.nextDouble() - 0.5) * 0.012
            );
            case BRIMWOOD_MAGMA -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.FLAME : accentDustFor(this.variant),
                    x, y, z,
                    nx * 0.020 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.020 + 0.016,
                    nz * 0.020 + (random.nextDouble() - 0.5) * 0.014
            );
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                    SableCompat.addParticle(
                            level,
                            pressed ? ParticleTypes.GLOW : accentDustFor(this.variant),
                            x, y, z,
                            nx * 0.014,
                            ny * 0.014 + 0.010,
                            nz * 0.014
                    );
        }
    }

    @Override
    protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos, SURFACE_OFFSET, SURFACE_OFFSET);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.06;
        double y = coords[1] + normal[1] * 0.06;
        double z = coords[2] + normal[2] * 0.06;

        DustParticleOptions accentDust = accentDustFor(this.variant);
        switch (this.variant) {
            case ASH_VENT -> {
                spawnBurst(level, ParticleTypes.SMOKE, x, y, z, 10, 0.18, 0.16, 0.18, 0.040);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.14, 0.16, 0.026);
                if (ButtonFeedbackHelper.areInteractionParticlesEnabled()
                        && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0) {
                    SableCompat.addParticle(
                            level, ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            x, y, z,
                            normal[0] * 0.04, normal[1] * 0.04 + 0.02, normal[2] * 0.04
                    );
                }
            }
            case BRIMWOOD_MAGMA -> {
                spawnBurst(level, ParticleTypes.FLAME, x, y, z, 10, 0.20, 0.18, 0.20, 0.042);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.16, 0.16, 0.026);
                if (ButtonFeedbackHelper.areInteractionParticlesEnabled()
                        && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0) {
                    SableCompat.addParticle(
                            level, ParticleTypes.LAVA,
                            x, y, z,
                            normal[0] * 0.03, normal[1] * 0.03 + 0.02, normal[2] * 0.03
                    );
                }
            }
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM -> {
                spawnBurst(level, ParticleTypes.GLOW, x, y, z, 8, 0.18, 0.16, 0.18, 0.032);
                spawnBurst(level, accentDust, x, y, z, 8, 0.16, 0.14, 0.16, 0.022);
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
