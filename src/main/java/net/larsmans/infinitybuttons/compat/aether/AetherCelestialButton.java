package net.larsmans.infinitybuttons.compat.aether;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Celestial fantasy redstone buttons for The Aether compatibility.
 * Supports elastic Blue Aercloud compression, glowing Aether Altar stardust pulses,
 * and toggleable Chest Mimic lid-snap switches with BER animations, runtime Aether sound
 * resolution, {@link ButtonFeedbackHelper#shouldPlayEnhancedSounds(LevelAccessor)} gating,
 * and Sable-projected particles.
 */
public class AetherCelestialButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        BLUE_AERCLOUD(
                "blue_aercloud_button",
                MapColor.COLOR_LIGHT_BLUE,
                SoundType.WOOL,
                false,
                false,
                false,
                true,
                25,
                0,
                4,
                true
        ),
        AETHER_ALTAR(
                "aether_altar_button",
                MapColor.QUARTZ,
                SoundType.STONE,
                true,
                false,
                false,
                false,
                30,
                5,
                15,
                true
        ),
        CHEST_MIMIC(
                "chest_mimic_button",
                MapColor.WOOD,
                SoundType.WOOD,
                false,
                true,
                true,
                false,
                40,
                0,
                2,
                false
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

    private static final VoxelShape MIMIC_FLOOR_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0);
    private static final VoxelShape MIMIC_CEILING_SHAPE = Block.box(4.0, 12.0, 4.0, 12.0, 16.0, 12.0);
    private static final VoxelShape MIMIC_NORTH_SHAPE = Block.box(4.0, 4.0, 12.0, 12.0, 12.0, 16.0);
    private static final VoxelShape MIMIC_SOUTH_SHAPE = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 4.0);
    private static final VoxelShape MIMIC_WEST_SHAPE = Block.box(12.0, 4.0, 4.0, 16.0, 12.0, 12.0);
    private static final VoxelShape MIMIC_EAST_SHAPE = Block.box(0.0, 4.0, 4.0, 4.0, 12.0, 12.0);

    static final double SURFACE_OFFSET = 0.20;
    static final double SURFACE_JITTER = 0.42;

    static final DustParticleOptions AERCLOUD_MIST_DUST = createDustParticle(0x7CCBFF, 0.85f);
    static final DustParticleOptions ALTAR_GOLD_DUST = createDustParticle(0xFFE37A, 0.88f);
    static final DustParticleOptions MIMIC_SPARK_DUST = createDustParticle(0xE8B954, 0.72f);

    private final Variant variant;

    public AetherCelestialButton(Properties properties, Variant variant) {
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
        return AetherBlockEntities.CELESTIAL_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.variant != Variant.CHEST_MIMIC) {
            return super.getShape(state, level, pos, context);
        }
        AttachFace face = state.getValue(FACE);
        Direction facing = state.getValue(FACING);
        return switch (face) {
            case FLOOR -> MIMIC_FLOOR_SHAPE;
            case CEILING -> MIMIC_CEILING_SHAPE;
            case WALL -> switch (facing) {
                case NORTH -> MIMIC_NORTH_SHAPE;
                case SOUTH -> MIMIC_SOUTH_SHAPE;
                case WEST -> MIMIC_WEST_SHAPE;
                case EAST -> MIMIC_EAST_SHAPE;
                default -> MIMIC_FLOOR_SHAPE;
            };
        };
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AetherCelestialBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new AetherCelestialButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case BLUE_AERCLOUD -> pressed
                    ? CompatSoundHelper.resolve(
                            AetherSoundHelper.SOUND_BLUE_AERCLOUD_BOUNCE,
                            SoundEvents.SLIME_BLOCK_FALL)
                    : SoundEvents.WOOL_PLACE;
            case AETHER_ALTAR -> pressed
                    ? CompatSoundHelper.resolve(
                            AetherSoundHelper.SOUND_ALTAR_CRACKLE,
                            SoundEvents.ENCHANTMENT_TABLE_USE)
                    : SoundEvents.AMETHYST_BLOCK_CHIME;
            case CHEST_MIMIC -> pressed
                    ? CompatSoundHelper.resolve(
                            AetherSoundHelper.SOUND_CHEST_MIMIC_OPEN,
                            SoundEvents.CHEST_OPEN)
                    : SoundEvents.CHEST_CLOSE;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case BLUE_AERCLOUD -> MaterialFeedbackType.CRYSTAL;
            case AETHER_ALTAR -> MaterialFeedbackType.CRYSTAL;
            case CHEST_MIMIC -> MaterialFeedbackType.WOOD;
        };
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float primaryVolume = switch (this.variant) {
            case BLUE_AERCLOUD -> pressed ? 0.68f : 0.44f;
            case AETHER_ALTAR -> pressed ? 0.65f : 0.46f;
            case CHEST_MIMIC -> pressed ? 0.66f : 0.50f;
        };
        float primaryPitch = switch (this.variant) {
            case BLUE_AERCLOUD -> pressed ? 1.12f : 0.88f;
            case AETHER_ALTAR -> pressed ? 1.08f : 0.92f;
            case CHEST_MIMIC -> pressed ? 1.02f : 0.85f;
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
            case BLUE_AERCLOUD -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.WIND_CHARGE_BURST.value(), 0.28f, 1.38f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.WOOL_STEP, 0.28f, 1.15f, pitchJitter);
                }
            }
            case AETHER_ALTAR -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.42f, 1.28f, pitchJitter);
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.BEACON_ACTIVATE, 0.24f, 1.45f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.30f, 1.05f, pitchJitter);
                }
            }
            case CHEST_MIMIC -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.EVOKER_FANGS_ATTACK, 0.34f, 1.22f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, 0.32f, 0.90f, pitchJitter);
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
            case BLUE_AERCLOUD -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.CLOUD : AERCLOUD_MIST_DUST,
                    x, y, z,
                    nx * 0.018 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.018 + 0.016,
                    nz * 0.018 + (random.nextDouble() - 0.5) * 0.014
            );
            case AETHER_ALTAR -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.END_ROD : ALTAR_GOLD_DUST,
                    x, y, z,
                    nx * 0.02 + (random.nextDouble() - 0.5) * 0.016,
                    ny * 0.02 + 0.02,
                    nz * 0.02 + (random.nextDouble() - 0.5) * 0.016
            );
            case CHEST_MIMIC -> {
                if (pressed) {
                    SableCompat.addParticle(
                            level,
                            MIMIC_SPARK_DUST,
                            x, y, z,
                            nx * 0.014,
                            ny * 0.014 + 0.012,
                            nz * 0.014
                    );
                }
            }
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
            case BLUE_AERCLOUD -> {
                spawnBurst(level, ParticleTypes.CLOUD, x, y, z, 8, 0.22, 0.16, 0.22, 0.04);
                spawnBurst(level, AERCLOUD_MIST_DUST, x, y, z, 10, 0.20, 0.14, 0.20, 0.025);
            }
            case AETHER_ALTAR -> {
                spawnBurst(level, ParticleTypes.END_ROD, x, y, z, 10, 0.22, 0.20, 0.22, 0.045);
                spawnBurst(level, ParticleTypes.ENCHANT, x, y, z, 12, 0.26, 0.22, 0.26, 0.08);
                spawnBurst(level, ALTAR_GOLD_DUST, x, y, z, 8, 0.18, 0.16, 0.18, 0.03);
            }
            case CHEST_MIMIC -> {
                spawnBurst(level, ParticleTypes.CRIT, x, y, z, 6, 0.18, 0.14, 0.18, 0.05);
                spawnBurst(level, MIMIC_SPARK_DUST, x, y, z, 8, 0.16, 0.14, 0.16, 0.025);
            }
        }
    }
}
