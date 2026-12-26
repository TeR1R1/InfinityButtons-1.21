package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

import java.util.Objects;

public class HandcraftedTrophyButton extends TrophyButton {
    public enum TrophyTheme {
        BEAR(MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_BEAR),
        BLAZE(MaterialFeedbackType.FLAME, ButtonFeedbackProfiles.TROPHY_BLAZE),
        FOX(MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_FOX),
        GOAT(MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_GOAT),
        WOLF(MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_WOLF),
        WITHER_SKELETON(MaterialFeedbackType.STONE, ButtonFeedbackProfiles.TROPHY_WITHER_SKELETON);

        private final MaterialFeedbackType materialFeedbackType;
        private final ButtonFeedbackProfile feedbackProfile;

        TrophyTheme(MaterialFeedbackType materialFeedbackType, ButtonFeedbackProfile feedbackProfile) {
            this.materialFeedbackType = materialFeedbackType;
            this.feedbackProfile = feedbackProfile;
        }

        public MaterialFeedbackType materialFeedbackType() {
            return this.materialFeedbackType;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }
    }

    private final TrophyTheme theme;

    public HandcraftedTrophyButton(Properties properties) {
        this(properties, TrophyTheme.BEAR);
    }

    public HandcraftedTrophyButton(Properties properties, TrophyTheme theme) {
        super(
                properties,
                Objects.requireNonNull(theme, "theme").materialFeedbackType(),
                theme.feedbackProfile()
        );
        this.theme = theme;
    }

    public TrophyTheme getTheme() {
        return this.theme;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HandcraftedTrophyButton::new);
    }
}
