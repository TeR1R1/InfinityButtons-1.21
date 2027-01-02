package net.larsmans.infinitybuttons.compat.magnumtorch;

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
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class MagnumTorchSecretButton extends AbstractSecretButton {
    static final VoxelShape TORCH_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);

    static final DustParticleOptions DIAMOND_DUST = AbstractAnimatedCompatButton.createDustParticle(0x4EE8E0, 0.85f);
    static final DustParticleOptions EMERALD_DUST = AbstractAnimatedCompatButton.createDustParticle(0x2EE66B, 0.85f);
    static final DustParticleOptions AMETHYST_DUST = AbstractAnimatedCompatButton.createDustParticle(0xB86BFF, 0.85f);

    public enum Variant {
        DIAMOND(
                "magnumtorch_diamond_magnum_torch_secret_button",
                "diamond_magnum_torch",
                30,
                14,
                15,
                DIAMOND_DUST,
                ParticleTypes.ENCHANT,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.DIAMOND_BLOCK
        ),
        EMERALD(
                "magnumtorch_emerald_magnum_torch_secret_button",
                "emerald_magnum_torch",
                30,
                14,
                15,
                EMERALD_DUST,
                ParticleTypes.HAPPY_VILLAGER,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.EMERALD,
                Blocks.EMERALD_BLOCK
        ),
        AMETHYST(
                "magnumtorch_amethyst_magnum_torch_secret_button",
                "amethyst_magnum_torch",
                30,
                14,
                15,
                AMETHYST_DUST,
                ParticleTypes.END_ROD,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundEvents.AMETHYST_BLOCK_STEP,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.AMETHYST_BLOCK
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final int pressTicks;
        private final int unpressedLightLevel;
        private final int pressedLightLevel;
        private final DustParticleOptions accentDust;
        private final ParticleOptions pressAccentParticle;
        private final SoundEvent pressSound;
        private final SoundEvent releaseSound;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String disguiseTargetPath,
                int pressTicks,
                int unpressedLightLevel,
                int pressedLightLevel,
                DustParticleOptions accentDust,
                ParticleOptions pressAccentParticle,
                SoundEvent pressSound,
                SoundEvent releaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.pressTicks = pressTicks;
            this.unpressedLightLevel = unpressedLightLevel;
            this.pressedLightLevel = pressedLightLevel;
            this.accentDust = accentDust;
            this.pressAccentParticle = pressAccentParticle;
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
            return TORCH_SHAPE;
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

        public ParticleOptions pressAccentParticle() {
            return this.pressAccentParticle;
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

    public MagnumTorchSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
        return simpleCodec(props -> new MagnumTorchSecretButton(
                props,
                this.variant,
                MagnumTorchBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
            case DIAMOND -> pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.WOOD_STEP;
            case EMERALD -> pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.WOOD_STEP;
            case AMETHYST -> pressed ? SoundEvents.AMETHYST_CLUSTER_HIT : SoundEvents.AMETHYST_BLOCK_STEP;
        };
        float basePitch = pressed ? 1.18f : 0.94f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.22f, pitch);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 1.05;
        double cz = pos.getZ() + 0.5;
        SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, cy, cz, 0.0, 0.0, 0.0);
        SableCompat.addParticle(level, ParticleTypes.FLAME, cx, cy, cz, 0.0, 0.0, 0.0);
        if (state.getValue(PRESSED)) {
            double ox = (random.nextDouble() - 0.5) * 0.24;
            double oz = (random.nextDouble() - 0.5) * 0.24;
            SableCompat.addParticle(level, this.variant.accentDust(), cx + ox, pos.getY() + 0.96, cz + oz, 0.0, 0.02, 0.0);
        }
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.96;
        double cz = pos.getZ() + 0.5;
        ButtonFeedbackHelper.spawnParticleBurst(
                level,
                this.variant.accentDust(),
                cx,
                cy,
                cz,
                pressed ? 5 : 2,
                0.16,
                0.10,
                0.16,
                0.02,
                ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
        );
        if (pressed) {
            if (this.variant == Variant.DIAMOND) {
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        ParticleTypes.FLAME,
                        cx,
                        pos.getY() + 1.04,
                        cz,
                        4,
                        0.12,
                        0.06,
                        0.12,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    this.variant.pressAccentParticle(),
                    cx,
                    pos.getY() + 1.02,
                    cz,
                    5,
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
                    pos.getY() + 1.02,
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
