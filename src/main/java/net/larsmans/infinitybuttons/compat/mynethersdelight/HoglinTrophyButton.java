package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

public class HoglinTrophyButton extends TrophyButton {
    public HoglinTrophyButton(Properties properties) {
        super(properties, MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_HOGLIN);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HoglinTrophyButton::new);
    }
}
