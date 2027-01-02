package net.larsmans.infinitybuttons.compat.pfm;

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
import net.minecraft.resources.ResourceLocation;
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
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class PfmSecretButton extends AbstractSecretButton {
    public static final ResourceLocation SOUND_MICROWAVE_BEEP = CompatSoundHelper.soundId(
            PfmCompat.PFM_MOD_ID,
            "microwave_beep"
    );

    private static final VoxelShape FULL_BLOCK = Shapes.block();

    private static final VoxelShape MICROWAVE_NORTH = Block.box(1.0, 0.0, 3.0, 15.0, 10.0, 15.0);
    private static final VoxelShape MICROWAVE_EAST = Block.box(1.0, 0.0, 1.0, 13.0, 10.0, 15.0);
    private static final VoxelShape MICROWAVE_SOUTH = Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 13.0);
    private static final VoxelShape MICROWAVE_WEST = Block.box(3.0, 0.0, 1.0, 15.0, 10.0, 15.0);

    private static final VoxelShape TOASTER_NORTH_SOUTH = Block.box(4.0, 0.0, 5.0, 12.0, 6.0, 11.0);
    private static final VoxelShape TOASTER_EAST_WEST = Block.box(5.0, 0.0, 4.0, 11.0, 6.0, 12.0);

    private static final VoxelShape LIGHT_SWITCH_NORTH = Block.box(5.0, 5.0, 14.0, 11.0, 11.0, 16.0);
    private static final VoxelShape LIGHT_SWITCH_EAST = Block.box(0.0, 5.0, 5.0, 2.0, 11.0, 11.0);
    private static final VoxelShape LIGHT_SWITCH_SOUTH = Block.box(5.0, 5.0, 0.0, 11.0, 11.0, 2.0);
    private static final VoxelShape LIGHT_SWITCH_WEST = Block.box(14.0, 5.0, 5.0, 16.0, 11.0, 11.0);

    private static final VoxelShape TRASHCAN_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 13.0, 13.0);

    private static final VoxelShape SHOWER_HANDLE_NORTH = Block.box(5.0, 5.0, 12.0, 11.0, 11.0, 16.0);
    private static final VoxelShape SHOWER_HANDLE_EAST = Block.box(0.0, 5.0, 5.0, 4.0, 11.0, 11.0);
    private static final VoxelShape SHOWER_HANDLE_SOUTH = Block.box(5.0, 5.0, 0.0, 11.0, 11.0, 4.0);
    private static final VoxelShape SHOWER_HANDLE_WEST = Block.box(12.0, 5.0, 5.0, 16.0, 11.0, 11.0);

    public enum Variant {
        IRON_MICROWAVE(
                "pfm_iron_microwave_secret_button",
                "iron_microwave",
                MICROWAVE_NORTH,
                MICROWAVE_EAST,
                MICROWAVE_SOUTH,
                MICROWAVE_WEST,
                30,
                true,
                false,
                SOUND_MICROWAVE_BEEP,
                null,
                SoundEvents.NOTE_BLOCK_BELL.value(),
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        IRON_TOASTER(
                "pfm_iron_toaster_secret_button",
                "iron_toaster",
                TOASTER_NORTH_SOUTH,
                TOASTER_EAST_WEST,
                TOASTER_NORTH_SOUTH,
                TOASTER_EAST_WEST,
                25,
                true,
                true,
                null,
                null,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        LIGHT_SWITCH(
                "pfm_light_switch_secret_button",
                "light_switch",
                LIGHT_SWITCH_NORTH,
                LIGHT_SWITCH_EAST,
                LIGHT_SWITCH_SOUTH,
                LIGHT_SWITCH_WEST,
                20,
                true,
                false,
                null,
                null,
                SoundEvents.LEVER_CLICK,
                SoundEvents.LEVER_CLICK,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.QUARTZ_BLOCK
        ),
        TRASHCAN(
                "pfm_trashcan_secret_button",
                "trashcan",
                TRASHCAN_SHAPE,
                TRASHCAN_SHAPE,
                TRASHCAN_SHAPE,
                TRASHCAN_SHAPE,
                25,
                true,
                true,
                null,
                null,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        SHOWER_HANDLE(
                "pfm_shower_handle_secret_button",
                "basic_shower_handle",
                SHOWER_HANDLE_NORTH,
                SHOWER_HANDLE_EAST,
                SHOWER_HANDLE_SOUTH,
                SHOWER_HANDLE_WEST,
                25,
                true,
                false,
                null,
                null,
                SoundEvents.WATER_AMBIENT,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        IRON_STOVE(
                "pfm_iron_stove_secret_button",
                "iron_stove",
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                30,
                true,
                false,
                null,
                null,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape northShape;
        private final VoxelShape eastShape;
        private final VoxelShape southShape;
        private final VoxelShape westShape;
        private final int pressTicks;
        private final boolean cutout;
        private final boolean anyFaceClickable;
        @Nullable
        private final ResourceLocation pressSoundId;
        @Nullable
        private final ResourceLocation releaseSoundId;
        private final SoundEvent fallbackPressSound;
        private final SoundEvent fallbackReleaseSound;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String disguiseTargetPath,
                VoxelShape northShape,
                VoxelShape eastShape,
                VoxelShape southShape,
                VoxelShape westShape,
                int pressTicks,
                boolean cutout,
                boolean anyFaceClickable,
                @Nullable ResourceLocation pressSoundId,
                @Nullable ResourceLocation releaseSoundId,
                SoundEvent fallbackPressSound,
                SoundEvent fallbackReleaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.northShape = northShape;
            this.eastShape = eastShape;
            this.southShape = southShape;
            this.westShape = westShape;
            this.pressTicks = pressTicks;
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

        public VoxelShape shapeFor(Direction facing) {
            return switch (facing) {
                case EAST -> this.eastShape;
                case SOUTH -> this.southShape;
                case WEST -> this.westShape;
                default -> this.northShape;
            };
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public boolean isCutout() {
            return this.cutout;
        }

        public boolean isAnyFaceClickable() {
            return this.anyFaceClickable;
        }

        @Nullable
        public ResourceLocation pressSoundId() {
            return this.pressSoundId;
        }

        @Nullable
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

    public PfmSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
        return simpleCodec(props -> new PfmSecretButton(
                props,
                this.variant,
                PfmCompatBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
        return soundId != null ? CompatSoundHelper.resolve(soundId, fallback) : fallback;
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        SoundEvent accent = switch (this.variant) {
            case IRON_MICROWAVE ->
                    pressed ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case IRON_TOASTER ->
                    pressed ? SoundEvents.LEVER_CLICK : SoundEvents.NOTE_BLOCK_BELL.value();
            case LIGHT_SWITCH ->
                    pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case TRASHCAN ->
                    pressed ? SoundEvents.CHAIN_HIT : SoundEvents.CHAIN_STEP;
            case SHOWER_HANDLE ->
                    pressed ? SoundEvents.BUBBLE_COLUMN_BUBBLE_POP : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case IRON_STOVE ->
                    pressed ? SoundEvents.FIRE_AMBIENT : SoundEvents.CHAIN_STEP;
        };
        float basePitch = pressed ? 1.15f : 0.92f;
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
            case IRON_MICROWAVE -> {
                ParticleOptions particle = pressed ? DustParticleOptions.REDSTONE : ParticleTypes.SMOKE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5 + facing.getStepX() * 0.25,
                        pos.getY() + 0.35,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.25,
                        pressed ? 4 : 2,
                        0.16,
                        0.1,
                        0.16,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
                );
            }
            case IRON_TOASTER -> {
                ParticleOptions particle = pressed ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.42,
                        pos.getZ() + 0.5,
                        pressed ? 4 : 2,
                        0.12,
                        0.06,
                        0.12,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case LIGHT_SWITCH -> {
                ParticleOptions particle = pressed ? ParticleTypes.ELECTRIC_SPARK : DustParticleOptions.REDSTONE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5 - facing.getStepX() * 0.3,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5 - facing.getStepZ() * 0.3,
                        pressed ? 3 : 2,
                        0.08,
                        0.08,
                        0.08,
                        0.015,
                        ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
                );
            }
            case TRASHCAN -> {
                ParticleOptions particle = pressed ? ParticleTypes.SMOKE : ParticleTypes.CRIT;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.85,
                        pos.getZ() + 0.5,
                        pressed ? 4 : 2,
                        0.14,
                        0.08,
                        0.14,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case SHOWER_HANDLE -> {
                ParticleOptions particle = pressed ? ParticleTypes.SPLASH : ParticleTypes.DRIPPING_WATER;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5 - facing.getStepX() * 0.2,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5 - facing.getStepZ() * 0.2,
                        pressed ? 5 : 2,
                        0.14,
                        0.12,
                        0.14,
                        0.025,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case IRON_STOVE -> {
                ParticleOptions particle = pressed ? ParticleTypes.FLAME : ParticleTypes.SMOKE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5 + facing.getStepX() * 0.35,
                        pos.getY() + 0.45,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.35,
                        pressed ? 5 : 3,
                        0.18,
                        0.12,
                        0.18,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
        }
    }
}
