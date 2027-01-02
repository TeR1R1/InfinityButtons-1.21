package net.larsmans.infinitybuttons.compat.torchmaster;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class TorchMasterSecretButton extends AbstractSecretButton {
    static final VoxelShape MEGA_TORCH_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
    static final VoxelShape DREAD_LAMP_SHAPE = Shapes.block();
    static final VoxelShape FERAL_FLARE_LANTERN_SHAPE = Block.box(4.0, 2.0, 4.0, 12.0, 14.0, 12.0);

    static final DustParticleOptions MEGA_TORCH_DUST =
            AbstractAnimatedCompatButton.createDustParticle(0xF5B841, 0.85f);
    static final DustParticleOptions DREAD_LAMP_DUST =
            AbstractAnimatedCompatButton.createDustParticle(0x7A3EE8, 0.85f);
    static final DustParticleOptions FERAL_FLARE_DUST =
            AbstractAnimatedCompatButton.createDustParticle(0xFFD966, 0.85f);

    public enum Variant {
        MEGA_TORCH(
                "torchmaster_megatorch_secret_button",
                "megatorch",
                MEGA_TORCH_SHAPE,
                30,
                14,
                15,
                MEGA_TORCH_DUST,
                ParticleTypes.FLAME,
                ParticleTypes.LAVA,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        DREAD_LAMP(
                "torchmaster_dreadlamp_secret_button",
                "dreadlamp",
                DREAD_LAMP_SHAPE,
                20,
                12,
                15,
                DREAD_LAMP_DUST,
                ParticleTypes.SOUL_FIRE_FLAME,
                ParticleTypes.WITCH,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_STONE,
                Blocks.OBSIDIAN
        ),
        FERAL_FLARE_LANTERN(
                "torchmaster_feral_flare_lantern_secret_button",
                "feral_flare_lantern",
                FERAL_FLARE_LANTERN_SHAPE,
                25,
                13,
                15,
                FERAL_FLARE_DUST,
                ParticleTypes.END_ROD,
                ParticleTypes.GLOW,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.LANTERN_PLACE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.LANTERN
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape shape;
        private final int pressTicks;
        private final int unpressedLightLevel;
        private final int pressedLightLevel;
        private final DustParticleOptions accentDust;
        private final ParticleOptions primaryPressParticle;
        private final ParticleOptions secondaryPressParticle;
        private final SoundEvent pressSound;
        private final SoundEvent releaseSound;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String disguiseTargetPath,
                VoxelShape shape,
                int pressTicks,
                int unpressedLightLevel,
                int pressedLightLevel,
                DustParticleOptions accentDust,
                ParticleOptions primaryPressParticle,
                ParticleOptions secondaryPressParticle,
                SoundEvent pressSound,
                SoundEvent releaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.shape = shape;
            this.pressTicks = pressTicks;
            this.unpressedLightLevel = unpressedLightLevel;
            this.pressedLightLevel = pressedLightLevel;
            this.accentDust = accentDust;
            this.primaryPressParticle = primaryPressParticle;
            this.secondaryPressParticle = secondaryPressParticle;
            this.pressSound = pressSound;
            this.releaseSound = releaseSound;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
        }

        public String blockId() {
            return this.blockId;
        }

        public String disguiseTargetPath() {
            return this.disguiseTargetPath;
        }

        public VoxelShape shape() {
            return this.shape;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public int unpressedLightLevel() {
            return this.unpressedLightLevel;
        }

        public int pressedLightLevel() {
            return this.pressedLightLevel;
        }

        public int lightLevel(boolean pressed) {
            return pressed ? this.pressedLightLevel : this.unpressedLightLevel;
        }

        public DustParticleOptions accentDust() {
            return this.accentDust;
        }

        public ParticleOptions primaryPressParticle() {
            return this.primaryPressParticle;
        }

        public ParticleOptions secondaryPressParticle() {
            return this.secondaryPressParticle;
        }

        public SoundEvent pressSound() {
            return this.pressSound;
        }

        public SoundEvent releaseSound() {
            return this.releaseSound;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }
    }

    private final Variant variant;

    public TorchMasterSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(
                properties,
                variant.shape(),
                variant.shape(),
                variant.shape(),
                variant.shape(),
                variant.shape(),
                jadeBlockSupplier,
                variant.feedbackProfile()
        );
        this.variant = variant;
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.variant.shape();
    }

    @Override
    protected boolean isClickableFace(BlockState state, Direction hitFace) {
        return true;
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new TorchMasterSecretButton(
                props,
                this.variant,
                TorchMasterBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
        ));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    public Block resolveDustBlock() {
        Block jade = this.getJadeBlock();
        if (jade != null && jade != Blocks.AIR) {
            return jade;
        }
        return this.variant.fallbackDustBlock();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? this.variant.pressSound() : this.variant.releaseSound();
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        SoundEvent accent = switch (this.variant) {
            case MEGA_TORCH -> pressed ? SoundEvents.CAMPFIRE_CRACKLE : SoundEvents.WOOD_STEP;
            case DREAD_LAMP -> pressed ? SoundEvents.DEEPSLATE_PLACE : SoundEvents.STONE_STEP;
            case FERAL_FLARE_LANTERN -> pressed ? SoundEvents.LANTERN_PLACE : SoundEvents.LANTERN_STEP;
        };
        float basePitch = switch (this.variant) {
            case MEGA_TORCH -> pressed ? 1.15f : 0.92f;
            case DREAD_LAMP -> pressed ? 0.78f : 0.68f;
            case FERAL_FLARE_LANTERN -> pressed ? 1.22f : 0.98f;
        };
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.24f, pitch);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        boolean pressed = state.getValue(PRESSED);
        switch (this.variant) {
            case MEGA_TORCH -> {
                double cy = pos.getY() + 1.05;
                SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, cy, cz, 0.0, 0.0, 0.0);
                SableCompat.addParticle(level, ParticleTypes.FLAME, cx, cy, cz, 0.0, 0.0, 0.0);
                if (pressed) {
                    double ox = (random.nextDouble() - 0.5) * 0.24;
                    double oz = (random.nextDouble() - 0.5) * 0.24;
                    SableCompat.addParticle(
                            level, this.variant.accentDust(), cx + ox, pos.getY() + 0.96, cz + oz, 0.0, 0.02, 0.0
                    );
                }
            }
            case DREAD_LAMP -> {
                if (pressed || random.nextInt(3) == 0) {
                    double ox = (random.nextDouble() - 0.5) * 0.45;
                    double oz = (random.nextDouble() - 0.5) * 0.45;
                    SableCompat.addParticle(
                            level,
                            pressed ? this.variant.accentDust() : ParticleTypes.SOUL_FIRE_FLAME,
                            cx + ox,
                            pos.getY() + 0.85,
                            cz + oz,
                            0.0,
                            0.015,
                            0.0
                    );
                }
            }
            case FERAL_FLARE_LANTERN -> {
                if (pressed || random.nextInt(3) == 0) {
                    double ox = (random.nextDouble() - 0.5) * 0.36;
                    double oy = 0.35 + random.nextDouble() * 0.45;
                    double oz = (random.nextDouble() - 0.5) * 0.36;
                    SableCompat.addParticle(
                            level,
                            pressed ? this.variant.accentDust() : ParticleTypes.GLOW,
                            cx + ox,
                            pos.getY() + oy,
                            cz + oz,
                            0.0,
                            0.015,
                            0.0
                    );
                }
            }
        }
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        double cx = pos.getX() + 0.5;
        double cy = switch (this.variant) {
            case MEGA_TORCH -> pos.getY() + 0.98;
            case DREAD_LAMP -> pos.getY() + 0.85;
            case FERAL_FLARE_LANTERN -> pos.getY() + 0.65;
        };
        double cz = pos.getZ() + 0.5;
        ButtonFeedbackHelper.spawnParticleBurst(
                level,
                this.variant.accentDust(),
                cx,
                cy,
                cz,
                pressed ? 5 : 2,
                0.18,
                0.10,
                0.18,
                0.02,
                ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
        );
        if (pressed) {
            ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    this.variant.primaryPressParticle(),
                    cx,
                    cy + 0.06,
                    cz,
                    4,
                    0.16,
                    0.08,
                    0.16,
                    0.02,
                    ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
            );
            ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    this.variant.secondaryPressParticle(),
                    cx,
                    cy + 0.04,
                    cz,
                    4,
                    0.18,
                    0.10,
                    0.18,
                    0.025,
                    ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
            );
        } else {
            ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    ParticleTypes.SMOKE,
                    cx,
                    cy + 0.04,
                    cz,
                    3,
                    0.14,
                    0.08,
                    0.14,
                    0.015,
                    ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
            );
        }
    }
}
