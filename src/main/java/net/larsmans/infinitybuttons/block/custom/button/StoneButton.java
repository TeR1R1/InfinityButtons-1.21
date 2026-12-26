package net.larsmans.infinitybuttons.block.custom.button;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class StoneButton extends AbstractSmallButton {
    @Nullable
    private final ButtonFeedbackProfile feedbackProfileOverride;

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new StoneButton(p, false));
    }

    public StoneButton(Properties properties, boolean large) {
        this(properties, large, null);
    }

    public StoneButton(Properties properties, boolean large, @Nullable ButtonFeedbackProfile feedbackProfileOverride) {
        super(false, large, properties);
        this.feedbackProfileOverride = feedbackProfileOverride;
    }

    @Override
    public int getPressTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getClickSound(boolean powered) {
        if (this.feedbackProfileOverride != null) {
            return this.feedbackProfileOverride.resolvePrimarySound(powered);
        }
        return powered ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.STONE;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.feedbackProfileOverride != null ? this.feedbackProfileOverride : super.getFeedbackProfile(state);
    }
}
