package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

public class HandcraftedTrophyButton extends TrophyButton {
    public HandcraftedTrophyButton(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HandcraftedTrophyButton::new);
    }
}
