package net.larsmans.infinitybuttons.compat.fishofthieves;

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
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class FishOfThievesSecretButton extends AbstractSecretButton {
    public static final ResourceLocation SOUND_FISH_PLAQUE_ROTATE = CompatSoundHelper.soundId(
            FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
            "block.fish_plaque.rotate"
    );
    public static final ResourceLocation SOUND_PINEAPPLE_SHEAR = CompatSoundHelper.soundId(
            FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
            "block.pineapple.shear"
    );
    public static final ResourceLocation SOUND_FISH_JUMP = CompatSoundHelper.soundId(
            FishOfThievesCompat.FISH_OF_THIEVES_MOD_ID,
            "entity.fish.jump"
    );

    private static final VoxelShape FISH_PLAQUE_NORTH = Block.box(1.0, 3.0, 13.0, 15.0, 13.0, 16.0);
    private static final VoxelShape FISH_PLAQUE_EAST = Block.box(0.0, 3.0, 1.0, 3.0, 13.0, 15.0);
    private static final VoxelShape FISH_PLAQUE_SOUTH = Block.box(1.0, 3.0, 0.0, 15.0, 13.0, 3.0);
    private static final VoxelShape FISH_PLAQUE_WEST = Block.box(13.0, 3.0, 1.0, 16.0, 13.0, 15.0);

    private static final VoxelShape RIPE_PINEAPPLE_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0);

    private static final VoxelShape FISH_BONE_NORTH_SOUTH = Block.box(3.0, 0.0, 1.0, 13.0, 3.0, 15.0);
    private static final VoxelShape FISH_BONE_EAST_WEST = Block.box(1.0, 0.0, 3.0, 15.0, 3.0, 13.0);

    public enum Variant {
        OAK_FISH_PLAQUE(
                "fishofthieves_oak_fish_plaque_secret_button",
                "oak_fish_plaque",
                FISH_PLAQUE_NORTH,
                FISH_PLAQUE_EAST,
                FISH_PLAQUE_SOUTH,
                FISH_PLAQUE_WEST,
                25,
                true,
                false,
                SOUND_FISH_PLAQUE_ROTATE,
                SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        IRON_FRAME_OAK_FISH_PLAQUE(
                "fishofthieves_iron_frame_oak_fish_plaque_secret_button",
                "iron_frame_oak_fish_plaque",
                FISH_PLAQUE_NORTH,
                FISH_PLAQUE_EAST,
                FISH_PLAQUE_SOUTH,
                FISH_PLAQUE_WEST,
                25,
                true,
                false,
                SOUND_FISH_PLAQUE_ROTATE,
                SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        GOLDEN_FRAME_OAK_FISH_PLAQUE(
                "fishofthieves_golden_frame_oak_fish_plaque_secret_button",
                "golden_frame_oak_fish_plaque",
                FISH_PLAQUE_NORTH,
                FISH_PLAQUE_EAST,
                FISH_PLAQUE_SOUTH,
                FISH_PLAQUE_WEST,
                25,
                true,
                false,
                SOUND_FISH_PLAQUE_ROTATE,
                SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        GILDED_OAK_FISH_PLAQUE(
                "fishofthieves_gilded_oak_fish_plaque_secret_button",
                "gilded_oak_fish_plaque",
                FISH_PLAQUE_NORTH,
                FISH_PLAQUE_EAST,
                FISH_PLAQUE_SOUTH,
                FISH_PLAQUE_WEST,
                25,
                true,
                false,
                SOUND_FISH_PLAQUE_ROTATE,
                SOUND_FISH_PLAQUE_ROTATE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        RIPE_PINEAPPLE(
                "fishofthieves_ripe_pineapple_secret_button",
                "ripe_pineapple_block",
                RIPE_PINEAPPLE_SHAPE,
                RIPE_PINEAPPLE_SHAPE,
                RIPE_PINEAPPLE_SHAPE,
                RIPE_PINEAPPLE_SHAPE,
                25,
                true,
                true,
                SOUND_PINEAPPLE_SHEAR,
                SOUND_PINEAPPLE_SHEAR,
                SoundEvents.SHEEP_SHEAR,
                SoundEvents.GRASS_HIT,
                ButtonFeedbackProfiles.SECRET_HAY,
                Blocks.MELON
        ),
        FISH_BONE(
                "fishofthieves_fish_bone_secret_button",
                "fish_bone",
                FISH_BONE_NORTH_SOUTH,
                FISH_BONE_EAST_WEST,
                FISH_BONE_NORTH_SOUTH,
                FISH_BONE_EAST_WEST,
                20,
                true,
                true,
                SOUND_FISH_JUMP,
                SOUND_FISH_JUMP,
                SoundEvents.BONE_BLOCK_HIT,
                SoundEvents.BONE_BLOCK_PLACE,
                ButtonFeedbackProfiles.SECRET_STONE,
                Blocks.BONE_BLOCK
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
                VoxelShape northShape,
                VoxelShape eastShape,
                VoxelShape southShape,
                VoxelShape westShape,
                int pressTicks,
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

    public FishOfThievesSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
        return simpleCodec(props -> new FishOfThievesSecretButton(
                props,
                this.variant,
                FishOfThievesBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
        return CompatSoundHelper.resolve(soundId, fallback);
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        SoundEvent accent = switch (this.variant) {
            case OAK_FISH_PLAQUE, IRON_FRAME_OAK_FISH_PLAQUE ->
                    pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case GOLDEN_FRAME_OAK_FISH_PLAQUE, GILDED_OAK_FISH_PLAQUE ->
                    pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case RIPE_PINEAPPLE ->
                    pressed ? SoundEvents.GRASS_HIT : SoundEvents.GRASS_STEP;
            case FISH_BONE ->
                    pressed ? SoundEvents.BONE_BLOCK_HIT : SoundEvents.BONE_BLOCK_STEP;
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
            case OAK_FISH_PLAQUE, IRON_FRAME_OAK_FISH_PLAQUE -> {
                double x = pos.getX() + 0.5 - facing.getStepX() * 0.22;
                double y = pos.getY() + 0.5;
                double z = pos.getZ() + 0.5 - facing.getStepZ() * 0.22;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        ParticleTypes.SPLASH,
                        x,
                        y,
                        z,
                        pressed ? 4 : 2,
                        0.16,
                        0.14,
                        0.16,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case GOLDEN_FRAME_OAK_FISH_PLAQUE, GILDED_OAK_FISH_PLAQUE -> {
                double x = pos.getX() + 0.5 - facing.getStepX() * 0.22;
                double y = pos.getY() + 0.5;
                double z = pos.getZ() + 0.5 - facing.getStepZ() * 0.22;
                ParticleOptions particle = pressed ? ParticleTypes.GLOW : ParticleTypes.SPLASH;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        x,
                        y,
                        z,
                        pressed ? 4 : 2,
                        0.16,
                        0.14,
                        0.16,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
                );
            }
            case RIPE_PINEAPPLE -> {
                ParticleOptions particle = pressed ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.COMPOSTER;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.68,
                        pos.getZ() + 0.5,
                        pressed ? 4 : 2,
                        0.18,
                        0.12,
                        0.18,
                        0.02,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
            case FISH_BONE -> {
                ParticleOptions particle = pressed ? ParticleTypes.WHITE_ASH : ParticleTypes.SPLASH;
                ButtonFeedbackHelper.spawnParticleBurst(
                        level,
                        particle,
                        pos.getX() + 0.5,
                        pos.getY() + 0.22,
                        pos.getZ() + 0.5,
                        pressed ? 4 : 2,
                        0.18,
                        0.06,
                        0.18,
                        0.018,
                        ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
                );
            }
        }
    }
}
