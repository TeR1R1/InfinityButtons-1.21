package net.larsmans.infinitybuttons.block.custom.button;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FallingButton extends AbstractSmallButton implements HoverTextBlock {
    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new FallingButton(false, p, false));
    }
    public boolean gravel;

    public FallingButton(boolean gravel, Properties properties, boolean large) {
        super(false, large, properties);
        this.gravel = gravel;
    }

    @Override
    public int getPressTicks() {
        return 10;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return gravel ? SoundEvents.GRAVEL_BREAK : SoundEvents.SAND_BREAK;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.STONE;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.gravel ? ButtonFeedbackProfiles.FALLING_GRAVEL : ButtonFeedbackProfiles.FALLING_SAND;
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        ButtonFeedbackHelper.spawnFallingDebrisParticles(
                level,
                pos,
                state,
                this.getFeedbackProfile(state).resolveParticle(pressed),
                pressed ? 6 : 8
        );
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(PRESSED) && ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            ButtonFeedbackHelper.spawnFallingDebrisParticles(
                    level,
                    pos,
                    state,
                    this.getFeedbackProfile(state).resolveParticle(true),
                    2
            );
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRESSED)) {
            level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
            this.updateNeighbors(state, level, pos);
            this.playClickSound(null, level, pos, false);
            ButtonFeedbackProfile profile = this.getFeedbackProfile(state);
            ButtonFeedbackHelper.sendServerInteractionParticles(level, pos, state, profile, false);
            ButtonFeedbackHelper.sendServerFallingDebrisParticles(
                    level,
                    pos,
                    state,
                    ButtonFeedbackHelper.resolveEffectiveParticle(state, profile, false),
                    8
            );
            level.destroyBlock(pos, false);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, "falling_button");
        }
    }
}
