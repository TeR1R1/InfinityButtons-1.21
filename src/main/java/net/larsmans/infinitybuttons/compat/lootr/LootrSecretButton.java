package net.larsmans.infinitybuttons.compat.lootr;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.AbstractCompatSecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class LootrSecretButton extends AbstractCompatSecretButton<LootrSecretButton.Variant> {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public enum Variant implements CompatSecretButtonVariant {
        BARREL("lootr_barrel_secret_button", "lootr_barrel", 30, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.BARREL),
        OPENED_BARREL("lootr_opened_barrel_secret_button", "lootr_barrel", 30, ButtonFeedbackProfiles.SECRET_WOOD, Blocks.BARREL);

        private final String blockId;
        private final String disguiseTargetPath;
        private final int pressTicks;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        Variant(
                String blockId,
                String disguiseTargetPath,
                int pressTicks,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.pressTicks = pressTicks;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
        }

        public String blockId() {
            return this.blockId;
        }

        public String disguiseTargetPath() {
            return this.disguiseTargetPath;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }
    }

    public LootrSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(properties, variant, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new LootrSecretButton(
                props,
                this.variant,
                LootrBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
        ));
    }

    @Override
    public SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        SoundEvent barrelSound = pressed ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE;
        float pitch = ButtonFeedbackHelper.computeRandomizedPitch(pressed ? 1.2f : 1.05f, 0.05f, random);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, barrelSound, 0.3f, pitch);
    }
}
