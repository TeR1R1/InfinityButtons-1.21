package net.larsmans.infinitybuttons.compat.galosphere;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class GalosphereSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape CHANDELIER_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);
    private static final VoxelShape PINK_SALT_LAMP_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 11.0, 12.0);

    public enum Variant {
        BURROW_ANCHOR(
                "galosphere_burrow_anchor_secret_button",
                "burrow_anchor",
                FULL_BLOCK,
                30,
                0,
                0,
                false,
                false,
                GalosphereSoundHelper.SOUND_MONSTROMETER_ACTIVATE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_STONE,
                Blocks.DEEPSLATE
        ),
        COMBUSTION_TABLE(
                "galosphere_combustion_table_secret_button",
                "combustion_table",
                FULL_BLOCK,
                25,
                0,
                0,
                false,
                false,
                GalosphereSoundHelper.SOUND_COMBUSTION_TABLE_HIT,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.SMITHING_TABLE
        ),
        CHANDELIER(
                "galosphere_chandelier_button",
                "chandelier",
                CHANDELIER_SHAPE,
                30,
                15,
                10,
                true,
                true,
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE,
                GalosphereSoundHelper.SOUND_ALLURITE_PLACE,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundEvents.AMETHYST_BLOCK_BREAK,
                ButtonFeedbackProfiles.LAMP,
                Blocks.LANTERN
        ),
        PINK_SALT_LAMP(
                "galosphere_pink_salt_lamp_button",
                "pink_salt_lamp",
                PINK_SALT_LAMP_SHAPE,
                20,
                12,
                15,
                true,
                true,
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT,
                GalosphereSoundHelper.SOUND_PINK_SALT_LAMP_HIT,
                SoundEvents.AMETHYST_BLOCK_PLACE,
                SoundEvents.AMETHYST_BLOCK_HIT,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.AMETHYST_BLOCK
        ),
        LUMIERE_LAMP(
                "galosphere_lumiere_lamp_secret_button",
                "lumiere_lamp",
                FULL_BLOCK,
                20,
                15,
                15,
                false,
                false,
                GalosphereSoundHelper.SOUND_LUMIERE_PLACE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE,
                SoundEvents.AMETHYST_BLOCK_PLACE,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.GLOWSTONE
        ),
        ALLURITE_LAMP(
                "galosphere_allurite_lamp_secret_button",
                "allurite_lamp",
                FULL_BLOCK,
                20,
                12,
                15,
                false,
                false,
                GalosphereSoundHelper.SOUND_ALLURITE_PLACE,
                GalosphereSoundHelper.SOUND_MONSTROMETER_DEACTIVATE,
                SoundEvents.AMETHYST_BLOCK_PLACE,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.AMETHYST_BLOCK
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape shape;
        private final int pressTicks;
        private final int unpressedLightLevel;
        private final int pressedLightLevel;
        private final boolean cutout;
        private final boolean anyFaceClickable;
        private final ResourceLocation pressSoundId;
        private final ResourceLocation releaseSoundId;
        private final SoundEvent fallbackPressSound;
        private final SoundEvent fallbackReleaseSound;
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
                boolean cutout,
                boolean anyFaceClickable,
                ResourceLocation pressSoundId,
                ResourceLocation releaseSoundId,
                SoundEvent fallbackPressSound,
                SoundEvent fallbackReleaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.shape = shape;
            this.pressTicks = pressTicks;
            this.unpressedLightLevel = unpressedLightLevel;
            this.pressedLightLevel = pressedLightLevel;
            this.cutout = cutout;
            this.anyFaceClickable = anyFaceClickable;
            this.pressSoundId = pressSoundId;
            this.releaseSoundId = releaseSoundId;
            this.fallbackPressSound = fallbackPressSound;
            this.fallbackReleaseSound = fallbackReleaseSound;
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

        public boolean isCutout() {
            return this.cutout;
        }

        public boolean isAnyFaceClickable() {
            return this.anyFaceClickable;
        }

        public ResourceLocation pressSoundId() {
            return this.pressSoundId;
        }

        public ResourceLocation releaseSoundId() {
            return this.releaseSoundId;
        }

        public SoundEvent fallbackPressSound() {
            return this.fallbackPressSound;
        }

        public SoundEvent fallbackReleaseSound() {
            return this.fallbackReleaseSound;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }
    }

    private final Variant variant;

    public GalosphereSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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

    public boolean isCutout() {
        return this.variant.isCutout();
    }

    @Override
    protected boolean isClickableFace(BlockState state, Direction hitFace) {
        return this.variant.isAnyFaceClickable() || super.isClickableFace(state, hitFace);
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new GalosphereSecretButton(
                props,
                this.variant,
                GalosphereBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
        ResourceLocation soundId = pressed ? this.variant.pressSoundId() : this.variant.releaseSoundId();
        SoundEvent fallback = pressed ? this.variant.fallbackPressSound() : this.variant.fallbackReleaseSound();
        return GalosphereSoundHelper.resolve(soundId, fallback);
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return switch (this.variant) {
            case PINK_SALT_LAMP, LUMIERE_LAMP, ALLURITE_LAMP -> false;
            default -> true;
        };
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        SoundEvent accent = switch (this.variant) {
            case BURROW_ANCHOR -> pressed ? SoundEvents.RESPAWN_ANCHOR_CHARGE : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case COMBUSTION_TABLE -> pressed ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case CHANDELIER -> pressed ? SoundEvents.SOUL_ESCAPE.value() : SoundEvents.AMETHYST_BLOCK_CHIME;
            case PINK_SALT_LAMP, LUMIERE_LAMP, ALLURITE_LAMP -> SoundEvents.AMETHYST_BLOCK_CHIME;
        };
        float basePitch = pressed ? 1.15f : 0.95f;
        float pitch = ButtonFeedbackHelper.computeRandomizedPitch(basePitch, 0.06f, random);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.28f, pitch);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double offset = this.variant.isCutout() ? 0.32 : 0.54;
        double cx = pos.getX() + 0.5 + facing.getStepX() * offset;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * offset;
        ParticleOptions particle = switch (this.variant) {
            case BURROW_ANCHOR -> pressed ? DustParticleOptions.REDSTONE : ParticleTypes.SMOKE;
            case COMBUSTION_TABLE -> pressed ? ParticleTypes.FLAME : ParticleTypes.SMOKE;
            case CHANDELIER -> pressed ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.GLOW;
            case PINK_SALT_LAMP, LUMIERE_LAMP, ALLURITE_LAMP -> pressed ? ParticleTypes.GLOW : ParticleTypes.ELECTRIC_SPARK;
        };
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(pressed ? 5 : 2);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 0.28;
            double oy = (random.nextDouble() - 0.5) * 0.24;
            double oz = (random.nextDouble() - 0.5) * 0.28;
            SableCompat.addParticle(level, particle, cx + ox, cy + oy, cz + oz, 0.0, 0.015, 0.0);
        }
    }
}
