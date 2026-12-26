package net.larsmans.infinitybuttons.block.custom.button;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.4 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class WaxedCopperButton extends AbstractSmallButton {
    private final WeatheringCopper.WeatherState weatherState;

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new WaxedCopperButton(p, false));
    }

    public WaxedCopperButton(Properties properties, boolean large) {
        this(properties, large, WeatheringCopper.WeatherState.UNAFFECTED);
    }

    public WaxedCopperButton(Properties properties, boolean large, WeatheringCopper.WeatherState weatherState) {
        super(false, large, properties);
        this.weatherState = Objects.requireNonNull(weatherState, "weatherState");
    }

    public WeatheringCopper.WeatherState getWeatherState() {
        return this.weatherState;
    }

    @Override
    protected float getClickVolume(@Nullable BlockState state, boolean pressed) {
        return 1.0f;
    }

    @Override
    protected float getClickBasePitch(@Nullable BlockState state, boolean pressed) {
        return ButtonFeedbackHelper.copperOxidationBasePitch(this.weatherState, pressed);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(pressed),
                this.getClickVolume(state, pressed),
                this.getClickBasePitch(state, pressed),
                pressed
        );
    }

    @Override
    //? if >=1.21.4 {
    /*protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    *///?} else {
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    //?}
        if (IBServices.PLATFORM.canAxeWaxOff(stack)) {
            if (state.getValue(PRESSED)) {
                //? if >=1.21.4 {
                /*return InteractionResult.CONSUME;
                *///?} else {
                return ItemInteractionResult.CONSUME;
                //?}
            }
            InteractionResult result = scrapeWax(state, level, pos, player, hand, stack);
            //? if >=1.21.4 {
            /*return result.consumesAction() ? InteractionResult.SUCCESS : InteractionResult.TRY_WITH_EMPTY_HAND;
            *///?} else {
            return result.consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            //?}
        }
        if (stack.is(Items.HONEY_BOTTLE)) {
            return sticky(state, level, pos, player, hand, stack);
        }
        //? if >=1.21.4 {
        /*return InteractionResult.TRY_WITH_EMPTY_HAND;
        *///?} else {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        //?}
    }

    public InteractionResult scrapeWax(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        return WeatheringButton.getUnwaxed(state).map(unwaxed -> {
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                InfinityButtonsTriggers.WAX_OFF_TRIGGER.get().trigger(serverPlayer);
                WeatheringButton.awardVanillaAdvancement(serverPlayer, "husbandry/wax_off");
            }
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            level.setBlock(pos, unwaxed, Block.UPDATE_ALL_IMMEDIATE);
            level.levelEvent(player, 3004, pos, 0);
            level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0f, 1.0f);
            //? if >=1.21.4 {
            /*return (InteractionResult) InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide);
            //?}
        }).orElse(InteractionResult.PASS);
    }

    //? if >=1.21.4 {
    /*public InteractionResult sticky(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
    *///?} else {
    public ItemInteractionResult sticky(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
    //?}
        return WeatheringButton.getSticky(state).map(sticky -> {
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            }
            level.setBlock(pos, sticky, Block.UPDATE_ALL_IMMEDIATE);
            level.levelEvent(player, 3003, pos, 0);
            level.playSound(player, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0f, 1.0f);
            //? if >=1.21.4 {
            /*return (InteractionResult) InteractionResult.SUCCESS;
        }).orElse(InteractionResult.TRY_WITH_EMPTY_HAND);
            *///?} else {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }).orElse(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
            //?}
    }

    @Override
    public int getPressTicks() {
        return 50;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return SoundEvents.COPPER_BREAK;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }
}
