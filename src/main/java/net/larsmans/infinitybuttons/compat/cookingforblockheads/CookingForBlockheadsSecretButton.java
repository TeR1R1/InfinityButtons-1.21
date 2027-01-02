package net.larsmans.infinitybuttons.compat.cookingforblockheads;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

public class CookingForBlockheadsSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    private static final VoxelShape TOASTER_NORTH = Block.box(4.0, 0.0, 5.0, 12.0, 5.0, 11.0);
    private static final VoxelShape TOASTER_EAST = Block.box(5.0, 0.0, 4.0, 11.0, 5.0, 12.0);

    private static final VoxelShape COW_JAR_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0);

    private static final VoxelShape SPICE_RACK_NORTH = Block.box(0.0, 6.0, 11.0, 16.0, 9.0, 16.0);
    private static final VoxelShape SPICE_RACK_EAST = Block.box(0.0, 6.0, 0.0, 5.0, 9.0, 16.0);
    private static final VoxelShape SPICE_RACK_SOUTH = Block.box(0.0, 6.0, 0.0, 16.0, 9.0, 5.0);
    private static final VoxelShape SPICE_RACK_WEST = Block.box(11.0, 6.0, 0.0, 16.0, 9.0, 16.0);

    private static final VoxelShape TOOL_RACK_NORTH = Block.box(0.0, 11.0, 14.0, 16.0, 14.0, 16.0);
    private static final VoxelShape TOOL_RACK_EAST = Block.box(0.0, 11.0, 0.0, 2.0, 14.0, 16.0);
    private static final VoxelShape TOOL_RACK_SOUTH = Block.box(0.0, 11.0, 0.0, 16.0, 14.0, 2.0);
    private static final VoxelShape TOOL_RACK_WEST = Block.box(14.0, 11.0, 0.0, 16.0, 14.0, 16.0);

    private static final VoxelShape CUTTING_BOARD_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 1.0, 14.0);

    public enum Variant {
        TOASTER(
                "cfb_toaster_secret_button",
                "toaster",
                TOASTER_NORTH,
                TOASTER_EAST,
                TOASTER_NORTH,
                TOASTER_EAST,
                30,
                0,
                0,
                true,
                true,
                CookingForBlockheadsSoundHelper.SOUND_TOASTER_START,
                CookingForBlockheadsSoundHelper.SOUND_TOASTER_STOP,
                SoundEvents.LEVER_CLICK,
                SoundEvents.NOTE_BLOCK_BELL.value(),
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        WHITE_OVEN(
                "cfb_white_oven_secret_button",
                "white_oven",
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                30,
                0,
                13,
                false,
                false,
                CookingForBlockheadsSoundHelper.SOUND_OVEN_OPEN,
                CookingForBlockheadsSoundHelper.SOUND_OVEN_CLOSE,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        COW_JAR(
                "cfb_cow_jar_secret_button",
                "cow_jar",
                COW_JAR_SHAPE,
                COW_JAR_SHAPE,
                COW_JAR_SHAPE,
                COW_JAR_SHAPE,
                25,
                0,
                0,
                true,
                true,
                null,
                null,
                SoundEvents.COW_MILK,
                SoundEvents.GLASS_HIT,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.GLASS
        ),
        SPICE_RACK(
                "cfb_spice_rack_secret_button",
                "spice_rack",
                SPICE_RACK_NORTH,
                SPICE_RACK_EAST,
                SPICE_RACK_SOUTH,
                SPICE_RACK_WEST,
                25,
                0,
                0,
                true,
                false,
                CookingForBlockheadsSoundHelper.SOUND_FRIDGE_OPEN,
                CookingForBlockheadsSoundHelper.SOUND_FRIDGE_CLOSE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        TOOL_RACK(
                "cfb_tool_rack_secret_button",
                "tool_rack",
                TOOL_RACK_NORTH,
                TOOL_RACK_EAST,
                TOOL_RACK_SOUTH,
                TOOL_RACK_WEST,
                25,
                0,
                0,
                true,
                false,
                null,
                null,
                SoundEvents.CHAIN_PLACE,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        CUTTING_BOARD(
                "cfb_cutting_board_secret_button",
                "cutting_board",
                CUTTING_BOARD_SHAPE,
                CUTTING_BOARD_SHAPE,
                CUTTING_BOARD_SHAPE,
                CUTTING_BOARD_SHAPE,
                20,
                0,
                0,
                true,
                true,
                null,
                null,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape northShape;
        private final VoxelShape eastShape;
        private final VoxelShape southShape;
        private final VoxelShape westShape;
        private final int pressTicks;
        private final int unpressedLightLevel;
        private final int pressedLightLevel;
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
                int unpressedLightLevel,
                int pressedLightLevel,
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
            return this.northShape;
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

    public CookingForBlockheadsSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
        return simpleCodec(props -> new CookingForBlockheadsSecretButton(
                props,
                this.variant,
                CookingForBlockheadsBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
            case TOASTER -> pressed ? SoundEvents.LEVER_CLICK : SoundEvents.NOTE_BLOCK_BELL.value();
            case WHITE_OVEN -> pressed ? SoundEvents.FURNACE_FIRE_CRACKLE : SoundEvents.IRON_TRAPDOOR_CLOSE;
            case COW_JAR -> pressed ? SoundEvents.COW_MILK : SoundEvents.GLASS_HIT;
            case SPICE_RACK -> pressed ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE;
            case TOOL_RACK -> pressed ? SoundEvents.CHAIN_HIT : SoundEvents.IRON_TRAPDOOR_CLOSE;
            case CUTTING_BOARD -> pressed ? SoundEvents.WOOD_HIT : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        };
        float basePitch = pressed ? 1.1f : 0.94f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.22f, pitch);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        switch (this.variant) {
            case TOASTER -> ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5,
                    pos.getY() + 0.36,
                    pos.getZ() + 0.5,
                    pressed ? 3 : 2,
                    0.16,
                    0.06,
                    0.16,
                    0.018,
                    ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
            );
            case WHITE_OVEN -> {
                double cx = pos.getX() + 0.5 + facing.getStepX() * 0.54;
                double cy = pos.getY() + 0.52;
                double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.54;
                ParticleOptions primary = pressed ? ParticleTypes.FLAME : ParticleTypes.SMOKE;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        primary,
                        cx,
                        cy,
                        cz,
                        pressed ? 4 : 2,
                        0.18,
                        0.14,
                        0.18,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
                if (pressed) {
                    ButtonFeedbackHelper.spawnParticleBurst(
                            level,
                            ParticleTypes.SMOKE,
                            cx,
                            cy + 0.08,
                            cz,
                            2,
                            0.16,
                            0.1,
                            0.16,
                            0.016,
                            ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                    );
                }
            }
            case COW_JAR -> {
                ParticleOptions particle = pressed ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SPLASH;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.58,
                        pos.getZ() + 0.5,
                        pressed ? 3 : 2,
                        0.16,
                        0.12,
                        0.16,
                        0.018,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case SPICE_RACK, TOOL_RACK, CUTTING_BOARD -> {
                // Standard AbstractSecretButton dust feedback is sufficient for dry racks and cutting board.
            }
        }
    }
}
