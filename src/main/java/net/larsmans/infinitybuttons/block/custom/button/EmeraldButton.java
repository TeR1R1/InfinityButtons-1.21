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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EmeraldButton extends AbstractSmallButton implements HoverTextBlock {
    public static final int MIN_PRESS_TICKS = 10;
    public static final int MAX_PRESS_TICKS = 90;
    public static final float SHORT_PULSE_PITCH = 1.15f;
    public static final float LONG_PULSE_PITCH = 0.45f;

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new EmeraldButton(p, false));
    }

    public EmeraldButton(Properties properties, boolean large) {
        super(false, large, properties);
    }

    @Override
    public int getPressTicks() {
        return (int) Math.floor(Math.random() * (MAX_PRESS_TICKS - MIN_PRESS_TICKS + 1) + MIN_PRESS_TICKS);
    }

    /**
     * Linearly maps the rolled 10-90 tick pulse width to click pitch so players can audibly
     * distinguish short pulses (high pitch) from long pulses (deep pitch).
     */
    public static float computePitchForPressTicks(int pressTicks) {
        return ButtonFeedbackHelper.computeLinearMappedPitch(
                pressTicks,
                MIN_PRESS_TICKS,
                MAX_PRESS_TICKS,
                SHORT_PULSE_PITCH,
                LONG_PULSE_PITCH
        );
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(PRESSED)) {
            return InteractionResult.CONSUME;
        }
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        if (!level.isClientSide) {
            int pressTicks = this.getPressTicks();
            level.scheduleTick(pos, this, pressTicks);
            float mappedPitch = computePitchForPressTicks(pressTicks);
            ButtonFeedbackHelper.playPrimaryClickSound(
                    null,
                    level,
                    pos,
                    this.getFeedbackProfile(state),
                    this.getClickSound(true),
                    this.getClickVolume(state, true),
                    mappedPitch,
                    true
            );
            level.blockEvent(pos, this, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, pressTicks);
        }
        level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (id == ButtonFeedbackHelper.BLOCK_EVENT_PRESS) {
            if (level.isClientSide) {
                ButtonFeedbackProfile profile = this.getFeedbackProfile(state);
                ButtonFeedbackHelper.spawnClientParticles(level, pos, state, profile, true);
                this.spawnAdditionalInteractionParticles(level, pos, state, true);
                if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
                    float basePitch = param > 0
                            ? computePitchForPressTicks(param)
                            : this.getClickBasePitch(state, true);
                    float referencePitch = ButtonFeedbackHelper.computeRandomizedPitch(
                            basePitch, profile.pitchJitter(), level.getRandom());
                    ButtonFeedbackHelper.playSecondaryClickSound(level, pos, profile, referencePitch);
                }
            }
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (pressed) {
            ButtonFeedbackHelper.spawnFaceSparkleParticles(
                    level,
                    pos,
                    state,
                    this.isLarge(),
                    ParticleTypes.HAPPY_VILLAGER,
                    4
            );
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean powered) {
        return powered ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.CRYSTAL;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return ButtonFeedbackProfiles.EMERALD;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, "emerald_button1", "emerald_button2");
        }
    }
}
