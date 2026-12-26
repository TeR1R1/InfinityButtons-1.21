package net.larsmans.infinitybuttons.block.custom.button;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class WoodenButton extends AbstractSmallButton {
    @Nullable
    private final ButtonFeedbackProfile feedbackProfileOverride;

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new WoodenButton(p, false));
    }

    public WoodenButton(Properties properties, boolean large) {
        this(properties, large, null);
    }

    public WoodenButton(Properties properties, boolean large, @Nullable ButtonFeedbackProfile feedbackProfileOverride) {
        super(true, large, properties);
        this.feedbackProfileOverride = feedbackProfileOverride;
    }

    @Override
    public int getPressTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getClickSound(boolean powered) {
        if (this.feedbackProfileOverride != null) {
            return this.feedbackProfileOverride.resolvePrimarySound(powered);
        }
        return powered ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.WOOD;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.feedbackProfileOverride != null ? this.feedbackProfileOverride : super.getFeedbackProfile(state);
    }
}
