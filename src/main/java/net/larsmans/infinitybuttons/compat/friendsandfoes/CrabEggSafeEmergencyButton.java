package net.larsmans.infinitybuttons.compat.friendsandfoes;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import org.jetbrains.annotations.Nullable;

/**
 * Friends&amp;Foes crab egg themed {@link SafeEmergencyButton}.
 * Resolves {@code friendsandfoes:entity.crab.egg_crack} lazily with a vanilla
 * {@link net.minecraft.sounds.SoundEvents#TURTLE_EGG_CRACK} fallback when pressed.
 */
public class CrabEggSafeEmergencyButton extends SafeEmergencyButton {

    public CrabEggSafeEmergencyButton(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(CrabEggSafeEmergencyButton::new);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                this.getMaterialFeedbackType(),
                FriendsAndFoesSoundHelper.crabEggCrackSound(),
                pressed ? 1.08f : 0.92f,
                pressed
        );
    }
}
