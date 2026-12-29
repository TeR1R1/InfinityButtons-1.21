package net.larsmans.infinitybuttons.block.custom.button;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.4 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class StickyCopperButton extends AbstractSmallButton implements HoverTextBlock {
    private final WeatheringCopper.WeatherState weatherState;

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new StickyCopperButton(p, false));
    }

    public StickyCopperButton(Properties properties, boolean large) {
        this(properties, large, WeatheringCopper.WeatherState.UNAFFECTED);
    }

    public StickyCopperButton(Properties properties, boolean large, WeatheringCopper.WeatherState weatherState) {
        super(false, large, properties);
        this.weatherState = Objects.requireNonNull(weatherState, "weatherState");
    }

    public WeatheringCopper.WeatherState getWeatherState() {
        return this.weatherState;
    }

    @Override
    public int getPressTicks() {
        return 0;
    }

    @Override
    //? if >=1.21.4 {
    /*protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    *///?} else {
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    //?}
        if (IBServices.PLATFORM.canAxeWaxOff(stack)) {
            return WeatheringButton.getUnsticky(state).map(unsticky -> {
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                }
                if (!player.getAbilities().instabuild) {
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                }
                level.setBlock(pos, unsticky.setValue(PRESSED, false), Block.UPDATE_ALL_IMMEDIATE);
                level.levelEvent(player, 3004, pos, 0);
                ButtonFeedbackHelper.playMaintenanceSound(player, level, pos, SoundEvents.AXE_WAX_OFF);
                //? if >=1.21.4 {
                /*return (InteractionResult) InteractionResult.SUCCESS;
            }).orElse(InteractionResult.TRY_WITH_EMPTY_HAND);
                *///?} else {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }).orElse(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
                //?}
        }
        //? if >=1.21.4 {
        /*return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(PRESSED)) {
            this.powerOff(state, level, pos);
            this.playPrimaryClickSound(player, level, pos, false);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state.setValue(PRESSED, false), this, this.getFeedbackProfile(state), false, true);
            level.gameEvent(player, GameEvent.BLOCK_DEACTIVATE, pos);
        } else {
            this.powerOn(state, level, pos);
            this.playPrimaryClickSound(player, level, pos, true);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state.setValue(PRESSED, true), this, this.getFeedbackProfile(state), true, true);
            level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        }
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    public void powerOff(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    @Override
    protected float getClickVolume(@Nullable BlockState state, boolean powered) {
        return 1.0f;
    }

    @Override
    protected float getClickBasePitch(@Nullable BlockState state, boolean powered) {
        return ButtonFeedbackHelper.copperOxidationBasePitch(this.weatherState, powered);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean powered) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(powered),
                this.getClickVolume(state, powered),
                this.getClickBasePitch(state, powered),
                powered
        );
    }

    @Override
    protected SoundEvent getClickSound(boolean powered) {
        return SoundEvents.COPPER_BREAK;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return ButtonFeedbackProfiles.STICKY_COPPER;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, "sticky_copper_button");
        }
    }
}
