package net.larsmans.infinitybuttons.compat.waystones;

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

public class WaystonesRunicButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        WAYSTONE(
                "waystone_runic_button",
                MapColor.STONE,
                SoundType.STONE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        DEEPSLATE_WAYSTONE(
                "deepslate_waystone_runic_button",
                MapColor.DEEPSLATE,
                SoundType.DEEPSLATE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        BLACKSTONE_WAYSTONE(
                "blackstone_waystone_runic_button",
                MapColor.COLOR_BLACK,
                SoundType.STONE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        END_STONE_WAYSTONE(
                "end_stone_waystone_runic_button",
                MapColor.SAND,
                SoundType.STONE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        WARP_PLATE_LOCK(
                "warp_plate_lock_button",
                MapColor.STONE,
                SoundType.STONE,
                true,
                false,
                true,
                20,
                4,
                12
        ),
        SHARESTONE(
                "sharestone_resonance_button",
                MapColor.COLOR_PURPLE,
                SoundType.AMETHYST,
                true,
                true,
                false,
                40,
                5,
                14
        ),
        PORTSTONE(
                "portstone_resonance_button",
                MapColor.COLOR_CYAN,
                SoundType.AMETHYST,
                true,
                true,
                false,
                40,
                5,
                14
        );

        private final String blockId;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final boolean projectile;
        private final boolean toggleable;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;

        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                boolean projectile,
                boolean toggleable,
                int pressTicks,
                int restingLight,
                int pressedLight
        ) {
            this.blockId = blockId;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.requiresTool = requiresTool;
            this.projectile = projectile;
            this.toggleable = toggleable;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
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

        public boolean toggleable() {
            return this.toggleable;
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
    }

    static final DustParticleOptions ARCANE_VIOLET_DUST = createDustParticle(0xA96BFF, 0.78f);
    static final DustParticleOptions ARCANE_BRIGHT_DUST = createDustParticle(0xDFC4FF, 0.90f);
    static final DustParticleOptions WARP_CYAN_DUST = createDustParticle(0x4EE8E0, 0.78f);
    static final DustParticleOptions SHARESTONE_AMETHYST_DUST = createDustParticle(0xC66BFF, 0.85f);
    static final DustParticleOptions PORTSTONE_AQUA_DUST = createDustParticle(0x52D8FF, 0.85f);

    private final Variant variant;

    public WaystonesRunicButton(Properties properties, Variant variant) {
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
        return this.variant.toggleable();
    }

    public boolean isProjectileActivatable() {
        return this.variant.projectile();
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return WaystonesBlockEntities.RUNIC_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaystonesRunicBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new WaystonesRunicButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE ->
                    pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case WARP_PLATE_LOCK ->
                    pressed ? SoundEvents.LODESTONE_PLACE : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case SHARESTONE, PORTSTONE ->
                    pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.AMETHYST_BLOCK_STEP;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE, WARP_PLATE_LOCK ->
                    MaterialFeedbackType.STONE;
            case SHARESTONE, PORTSTONE ->
                    MaterialFeedbackType.CRYSTAL;
        };
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        float primaryVolume = switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> 0.55f;
            case WARP_PLATE_LOCK -> pressed ? 0.50f : 0.45f;
            case SHARESTONE, PORTSTONE -> 0.60f;
        };
        float primaryPitch = switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> pressed ? 0.92f : 0.72f;
            case WARP_PLATE_LOCK -> pressed ? 1.18f : 0.82f;
            case SHARESTONE -> pressed ? 1.24f : 0.88f;
            case PORTSTONE -> pressed ? 1.32f : 0.94f;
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
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.PORTAL_TRIGGER, 0.22f, 1.48f, pitchJitter);
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.32f, 1.18f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_STEP, 0.24f, 0.86f, pitchJitter);
                }
            }
            case WARP_PLATE_LOCK -> {
                ButtonFeedbackHelper.playLocalEnhancedSound(
                        level, pos, SoundEvents.ENDER_EYE_LAUNCH, 0.28f, pressed ? 1.35f : 0.85f, pitchJitter);
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.36f, 1.26f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.24f, 1.22f, pitchJitter);
                }
            }
            case SHARESTONE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.42f, 1.25f, pitchJitter);
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.PORTAL_AMBIENT, 0.28f, 1.42f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.26f, 0.82f, pitchJitter);
                }
            }
            case PORTSTONE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.42f, 1.36f, pitchJitter);
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.CHORUS_FRUIT_TELEPORT, 0.25f, 1.55f, pitchJitter);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(
                            level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.26f, 0.90f, pitchJitter);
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
        double[] coords = surfacePoint(state, pos, random);
        double[] normal = outwardNormal(state);
        double x = coords[0];
        double y = coords[1];
        double z = coords[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.PORTAL : ARCANE_VIOLET_DUST,
                        x, y, z,
                        nx * 0.02 + (random.nextDouble() - 0.5) * 0.02,
                        ny * 0.02 + 0.014,
                        nz * 0.02 + (random.nextDouble() - 0.5) * 0.02
                );
            }
            case WARP_PLATE_LOCK -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.ENCHANT : WARP_CYAN_DUST,
                        x, y + (pressed ? 0.1 : 0.0), z,
                        nx * 0.018, ny * 0.018 + 0.012, nz * 0.018
                );
            }
            case SHARESTONE -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.ENCHANT : SHARESTONE_AMETHYST_DUST,
                        x, y + (pressed ? 0.12 : 0.0), z,
                        nx * 0.02, ny * 0.02 + 0.014, nz * 0.02
                );
            }
            case PORTSTONE -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.REVERSE_PORTAL : PORTSTONE_AQUA_DUST,
                        x, y, z,
                        nx * 0.02, ny * 0.02 + 0.014, nz * 0.02
                );
            }
        }
    }

    @Override
    protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.04;
        double y = coords[1] + normal[1] * 0.04;
        double z = coords[2] + normal[2] * 0.04;

        switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                spawnBurst(level, ParticleTypes.PORTAL, x, y, z, 14, 0.22, 0.18, 0.22, 0.05);
                spawnBurst(level, ARCANE_BRIGHT_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.025);
            }
            case WARP_PLATE_LOCK -> {
                spawnBurst(level, ParticleTypes.ENCHANT, x, y + 0.12, z, 12, 0.22, 0.18, 0.22, 0.06);
                spawnBurst(level, WARP_CYAN_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.025);
            }
            case SHARESTONE -> {
                spawnBurst(level, ParticleTypes.ENCHANT, x, y + 0.14, z, 16, 0.24, 0.20, 0.24, 0.08);
                spawnBurst(level, SHARESTONE_AMETHYST_DUST, x, y, z, 12, 0.22, 0.18, 0.22, 0.03);
            }
            case PORTSTONE -> {
                spawnBurst(level, ParticleTypes.REVERSE_PORTAL, x, y, z, 14, 0.22, 0.18, 0.22, 0.045);
                spawnBurst(level, PORTSTONE_AQUA_DUST, x, y, z, 12, 0.22, 0.18, 0.22, 0.03);
            }
        }
    }

    @Override
    protected void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos);
        spawnBurst(level, WARP_CYAN_DUST, coords[0], coords[1], coords[2], 8, 0.18, 0.16, 0.18, 0.02);
        spawnBurst(level, ARCANE_VIOLET_DUST, coords[0], coords[1], coords[2], 5, 0.16, 0.14, 0.16, 0.015);
    }
}
