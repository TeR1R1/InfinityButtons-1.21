package net.larsmans.infinitybuttons.compat.toughasnails;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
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

public class ToughAsNailsSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape TEMPERATURE_GAUGE_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);

    public enum Variant {
        TEMPERATURE_GAUGE(
                "tan_temperature_gauge_secret_button",
                "temperature_gauge",
                TEMPERATURE_GAUGE_SHAPE,
                20,
                true,
                false,
                true,
                0,
                0,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.DAYLIGHT_DETECTOR
        ),
        THERMOREGULATOR(
                "tan_thermoregulator_secret_button",
                "thermoregulator",
                FULL_BLOCK,
                30,
                false,
                false,
                false,
                0,
                7,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.FURNACE
        ),
        WATER_PURIFIER(
                "tan_water_purifier_secret_button",
                "water_purifier",
                FULL_BLOCK,
                30,
                true,
                false,
                false,
                0,
                0,
                SoundEvents.WATER_AMBIENT,
                SoundEvents.BUCKET_FILL,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        RAIN_COLLECTOR(
                "tan_rain_collector_secret_button",
                "rain_collector",
                FULL_BLOCK,
                25,
                false,
                true,
                false,
                0,
                0,
                SoundEvents.BUCKET_FILL,
                SoundEvents.BUCKET_EMPTY,
                ButtonFeedbackProfiles.SECRET_STONE,
                Blocks.CAULDRON
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape shape;
        private final int pressTicks;
        private final boolean cutout;
        private final boolean translucent;
        private final boolean anyFaceClickable;
        private final int unpressedLightLevel;
        private final int pressedLightLevel;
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
                boolean cutout,
                boolean translucent,
                boolean anyFaceClickable,
                int unpressedLightLevel,
                int pressedLightLevel,
                SoundEvent pressSound,
                SoundEvent releaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.shape = shape;
            this.pressTicks = pressTicks;
            this.cutout = cutout;
            this.translucent = translucent;
            this.anyFaceClickable = anyFaceClickable;
            this.unpressedLightLevel = unpressedLightLevel;
            this.pressedLightLevel = pressedLightLevel;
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

        public VoxelShape shapeFor(Direction facing) {
            return this.shape;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public boolean isCutout() {
            return this.cutout;
        }

        public boolean isTranslucent() {
            return this.translucent;
        }

        public boolean isAnyFaceClickable() {
            return this.anyFaceClickable;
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

    public ToughAsNailsSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(
                properties,
                variant.shapeFor(Direction.NORTH),
                variant.shapeFor(Direction.EAST),
                variant.shapeFor(Direction.SOUTH),
                variant.shapeFor(Direction.WEST),
                variant.shapeFor(Direction.NORTH),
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

    public boolean isTranslucent() {
        return this.variant.isTranslucent();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.variant.shapeFor(state.getValue(FACING));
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
        return simpleCodec(props -> new ToughAsNailsSecretButton(
                props,
                this.variant,
                ToughAsNailsCompatBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
            case TEMPERATURE_GAUGE ->
                    pressed ? SoundEvents.LEVER_CLICK : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case THERMOREGULATOR ->
                    pressed ? SoundEvents.FURNACE_FIRE_CRACKLE : SoundEvents.CHAIN_STEP;
            case WATER_PURIFIER ->
                    pressed ? SoundEvents.BUBBLE_COLUMN_BUBBLE_POP : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case RAIN_COLLECTOR ->
                    pressed ? SoundEvents.WATER_AMBIENT : SoundEvents.STONE_BUTTON_CLICK_OFF;
        };
        float basePitch = pressed ? 1.12f : 0.92f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.2f, pitch);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        switch (this.variant) {
            case TEMPERATURE_GAUGE -> {
                ParticleOptions particle = pressed ? DustParticleOptions.REDSTONE : ParticleTypes.SMOKE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.42,
                        pos.getZ() + 0.5,
                        pressed ? 4 : 2,
                        0.16,
                        0.06,
                        0.16,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case THERMOREGULATOR -> {
                ParticleOptions particle = pressed ? ParticleTypes.FLAME : ParticleTypes.SMOKE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5 + facing.getStepX() * 0.35,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.35,
                        pressed ? 5 : 3,
                        0.18,
                        0.12,
                        0.18,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case WATER_PURIFIER -> {
                ParticleOptions particle = pressed ? ParticleTypes.SPLASH : ParticleTypes.BUBBLE_POP;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5 + facing.getStepX() * 0.3,
                        pos.getY() + 0.6,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.3,
                        pressed ? 5 : 3,
                        0.16,
                        0.12,
                        0.16,
                        0.025,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case RAIN_COLLECTOR -> {
                ParticleOptions particle = pressed ? ParticleTypes.SPLASH : ParticleTypes.DRIPPING_WATER;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.92,
                        pos.getZ() + 0.5,
                        pressed ? 6 : 3,
                        0.18,
                        0.08,
                        0.18,
                        0.025,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
        }
    }
}
