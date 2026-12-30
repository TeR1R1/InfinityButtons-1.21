package net.larsmans.infinitybuttons.compat.mcwfurnitures;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

public class McwFurnituresSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    private static final VoxelShape WALL_CABINET_NORTH = Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0);
    private static final VoxelShape WALL_CABINET_EAST = Block.box(0.0, 0.0, 0.0, 8.0, 16.0, 16.0);
    private static final VoxelShape WALL_CABINET_SOUTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 8.0);
    private static final VoxelShape WALL_CABINET_WEST = Block.box(8.0, 0.0, 0.0, 16.0, 16.0, 16.0);

    public enum Variant {
        OAK_KITCHEN_SINK(
                "mcwfurnitures_oak_kitchen_sink_secret_button",
                "oak_kitchen_sink",
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                30,
                false,
                true,
                null,
                null,
                SoundEvents.BUCKET_EMPTY,
                SoundEvents.BUCKET_FILL,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_KITCHEN_CABINET(
                "mcwfurnitures_oak_kitchen_cabinet_secret_button",
                "oak_kitchen_cabinet",
                WALL_CABINET_NORTH,
                WALL_CABINET_EAST,
                WALL_CABINET_SOUTH,
                WALL_CABINET_WEST,
                25,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_CABINET_OPEN,
                McwFurnituresSoundHelper.SOUND_CABINET_CLOSE,
                SoundEvents.WOODEN_TRAPDOOR_OPEN,
                SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_GLASS_KITCHEN_CABINET(
                "mcwfurnitures_oak_glass_kitchen_cabinet_secret_button",
                "oak_glass_kitchen_cabinet",
                WALL_CABINET_NORTH,
                WALL_CABINET_EAST,
                WALL_CABINET_SOUTH,
                WALL_CABINET_WEST,
                25,
                true,
                false,
                McwFurnituresSoundHelper.SOUND_CABINET_OPEN,
                McwFurnituresSoundHelper.SOUND_CABINET_CLOSE,
                SoundEvents.WOODEN_TRAPDOOR_OPEN,
                SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_DRAWER_COUNTER(
                "mcwfurnitures_oak_drawer_counter_secret_button",
                "oak_drawer_counter",
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                25,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_BOOKSHELF_DRAWER(
                "mcwfurnitures_oak_bookshelf_drawer_secret_button",
                "oak_bookshelf_drawer",
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                30,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_TRIPLE_DRAWER(
                "mcwfurnitures_oak_triple_drawer_secret_button",
                "oak_triple_drawer",
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                25,
                false,
                false,
                McwFurnituresSoundHelper.SOUND_DRAWER_OPEN,
                McwFurnituresSoundHelper.SOUND_DRAWER_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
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
        private final boolean cutout;
        private final boolean translucent;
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
                boolean translucent,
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
            this.translucent = translucent;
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

        public boolean isTranslucent() {
            return this.translucent;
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

    public McwFurnituresSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new McwFurnituresSecretButton(
                props,
                this.variant,
                McwFurnituresBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
            case OAK_KITCHEN_SINK -> pressed ? SoundEvents.WATER_AMBIENT : SoundEvents.BUCKET_FILL;
            case OAK_KITCHEN_CABINET, OAK_GLASS_KITCHEN_CABINET ->
                    pressed ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE;
            case OAK_DRAWER_COUNTER, OAK_BOOKSHELF_DRAWER, OAK_TRIPLE_DRAWER ->
                    pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        };
        float basePitch = pressed ? 1.08f : 0.94f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.2f, pitch);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        if (this.variant == Variant.OAK_KITCHEN_SINK && pressed) {
            ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    ParticleTypes.SPLASH,
                    pos.getX() + 0.5,
                    pos.getY() + 0.92,
                    pos.getZ() + 0.5,
                    5,
                    0.18,
                    0.06,
                    0.18,
                    0.03,
                    ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
            );
        }
    }
}
