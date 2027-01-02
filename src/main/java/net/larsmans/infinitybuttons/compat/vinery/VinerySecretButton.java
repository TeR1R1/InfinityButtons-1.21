package net.larsmans.infinitybuttons.compat.vinery;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

public class VinerySecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape GRAPEVINE_POT_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0);
    private static final VoxelShape STORAGE_POT_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

    public enum Variant {
        WINE_BOX(
                "vinery_wine_box_secret_button",
                "wine_box",
                FULL_BLOCK,
                30,
                true,
                false,
                VinerySoundHelper.SOUND_CABINET_OPEN,
                VinerySoundHelper.SOUND_CABINET_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        DARK_CHERRY_DRAWER(
                "vinery_dark_cherry_drawer_secret_button",
                "dark_cherry_drawer",
                FULL_BLOCK,
                30,
                false,
                false,
                VinerySoundHelper.SOUND_DRAWER_OPEN,
                VinerySoundHelper.SOUND_DRAWER_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.CHERRY_PLANKS
        ),
        OAK_WINE_RACK(
                "vinery_oak_wine_rack_secret_button",
                "oak_wine_rack_mid",
                FULL_BLOCK,
                30,
                true,
                false,
                VinerySoundHelper.SOUND_CABINET_OPEN,
                VinerySoundHelper.SOUND_CABINET_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        FERMENTATION_BARREL(
                "vinery_fermentation_barrel_secret_button",
                "fermentation_barrel",
                FULL_BLOCK,
                30,
                true,
                false,
                VinerySoundHelper.SOUND_CABINET_OPEN,
                VinerySoundHelper.SOUND_CABINET_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.BARREL
        ),
        GRAPEVINE_POT(
                "vinery_grapevine_pot_secret_button",
                "grapevine_pot",
                GRAPEVINE_POT_SHAPE,
                25,
                true,
                true,
                VinerySoundHelper.SOUND_GRAPEVINE_POT_SQUEEZE,
                VinerySoundHelper.SOUND_GRAPEVINE_POT_SQUEEZE,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        STORAGE_POT(
                "vinery_storage_pot_secret_button",
                "storage_pot",
                STORAGE_POT_SHAPE,
                25,
                true,
                true,
                VinerySoundHelper.SOUND_DRAWER_OPEN,
                VinerySoundHelper.SOUND_DRAWER_CLOSE,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_STONE,
                Blocks.TERRACOTTA
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape shape;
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
                VoxelShape shape,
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
            this.shape = shape;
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

        public VoxelShape shape() {
            return this.shape;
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

    public VinerySecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
        return simpleCodec(props -> new VinerySecretButton(
                props,
                this.variant,
                VineryBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
            case WINE_BOX, DARK_CHERRY_DRAWER, OAK_WINE_RACK, FERMENTATION_BARREL ->
                    pressed ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE;
            case GRAPEVINE_POT -> pressed ? SoundEvents.HONEY_BLOCK_STEP : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case STORAGE_POT -> pressed ? SoundEvents.DECORATED_POT_STEP : SoundEvents.STONE_BUTTON_CLICK_OFF;
        };
        float basePitch = pressed ? 1.1f : 0.92f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.24f, pitch);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double offset = this.variant.shape() == FULL_BLOCK ? 0.54 : 0.36;
        double cx = pos.getX() + 0.5 + facing.getStepX() * offset;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * offset;
        ParticleOptions particle = switch (this.variant) {
            case WINE_BOX, DARK_CHERRY_DRAWER, OAK_WINE_RACK, FERMENTATION_BARREL ->
                    pressed ? ParticleTypes.CRIT : ParticleTypes.SMOKE;
            case GRAPEVINE_POT -> pressed ? ParticleTypes.SPLASH : ParticleTypes.HAPPY_VILLAGER;
            case STORAGE_POT -> pressed ? ParticleTypes.ASH : ParticleTypes.SMOKE;
        };
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(pressed ? 4 : 2);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 0.28;
            double oy = (random.nextDouble() - 0.5) * 0.24;
            double oz = (random.nextDouble() - 0.5) * 0.28;
            SableCompat.addParticle(level, particle, cx + ox, cy + oy, cz + oz, 0.0, 0.015, 0.0);
        }
    }
}
