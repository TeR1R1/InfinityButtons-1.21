package net.larsmans.infinitybuttons.compat.cobblemon;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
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

public class CobblemonSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape DISPLAY_CASE_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
    private static final VoxelShape GILDED_CHEST_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);

    public enum Variant {
        HEALING_MACHINE(
                "cobblemon_healing_machine_secret_button",
                "healing_machine",
                FULL_BLOCK,
                30,
                true,
                CobblemonSoundHelper.SOUND_HEALING_MACHINE_ACTIVE,
                CobblemonSoundHelper.SOUND_PC_OFF,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        FOSSIL_ANALYZER(
                "cobblemon_fossil_analyzer_secret_button",
                "fossil_analyzer",
                FULL_BLOCK,
                30,
                true,
                CobblemonSoundHelper.SOUND_FOSSIL_MACHINE_ACTIVATE,
                CobblemonSoundHelper.SOUND_PC_OFF,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        MONITOR(
                "cobblemon_monitor_secret_button",
                "monitor",
                FULL_BLOCK,
                20,
                true,
                CobblemonSoundHelper.SOUND_PC_ON,
                CobblemonSoundHelper.SOUND_PC_OFF,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.IRON_BLOCK
        ),
        DISPLAY_CASE(
                "cobblemon_display_case_secret_button",
                "display_case",
                DISPLAY_CASE_SHAPE,
                20,
                true,
                CobblemonSoundHelper.SOUND_DISPLAY_CASE_ADD_ITEM,
                CobblemonSoundHelper.SOUND_DISPLAY_CASE_REMOVE_ITEM,
                SoundEvents.ITEM_FRAME_ADD_ITEM,
                SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                ButtonFeedbackProfiles.SECRET_STONE,
                Blocks.SMOOTH_STONE
        ),
        GILDED_CHEST(
                "cobblemon_gilded_chest_secret_button",
                "gilded_chest",
                GILDED_CHEST_SHAPE,
                25,
                true,
                CobblemonSoundHelper.SOUND_GILDED_CHEST_OPEN,
                CobblemonSoundHelper.SOUND_GILDED_CHEST_CLOSE,
                SoundEvents.CHEST_OPEN,
                SoundEvents.CHEST_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.GOLD_BLOCK
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape shape;
        private final int pressTicks;
        private final boolean cutout;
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

    public CobblemonSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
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
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new CobblemonSecretButton(
                props,
                this.variant,
                CobblemonBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
            case HEALING_MACHINE -> pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case FOSSIL_ANALYZER, MONITOR -> pressed ? SoundEvents.LEVER_CLICK : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case DISPLAY_CASE -> pressed ? SoundEvents.ITEM_FRAME_ROTATE_ITEM : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case GILDED_CHEST -> pressed ? SoundEvents.CHAIN_PLACE : SoundEvents.IRON_TRAPDOOR_CLOSE;
        };
        float basePitch = pressed ? 1.15f : 0.95f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.25f, pitch);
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
            case HEALING_MACHINE -> pressed ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ELECTRIC_SPARK;
            case FOSSIL_ANALYZER, MONITOR -> pressed ? ParticleTypes.ELECTRIC_SPARK : DustParticleOptions.REDSTONE;
            case DISPLAY_CASE -> pressed ? ParticleTypes.GLOW : ParticleTypes.END_ROD;
            case GILDED_CHEST -> pressed ? ParticleTypes.WAX_ON : ParticleTypes.SMOKE;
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
