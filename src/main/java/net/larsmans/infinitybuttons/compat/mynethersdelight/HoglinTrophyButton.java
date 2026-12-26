package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

public class HoglinTrophyButton extends TrophyButton {
    public HoglinTrophyButton(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HoglinTrophyButton::new);
    }
}
