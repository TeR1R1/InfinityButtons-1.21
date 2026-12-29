package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Shared base class for interactive horizontal decorative mechanism compat buttons.
 * Resolves compat sound events and disguise blocks lazily at runtime without hard-depending
 * on any optional mod classes, and attaches a lightweight client-ticked
 * {@link AbstractMechanismCompatBlockEntity} for smooth BER animations and Sable-projected feedback.
 * Strictly free of client-only imports and optional mod references for dedicated-server
 * and optional-mod isolation safety.
 */
public abstract class AbstractMechanismCompatButton extends AbstractHorizontalButton
        implements HoverTextBlock, EntityBlock {

    private final Supplier<Block> disguiseBlock;
    private final String tooltipKey;

    protected AbstractMechanismCompatButton(
            Properties properties,
            Supplier<Block> disguiseBlock,
            String tooltipKey,
            VoxelShape north,
            VoxelShape east,
            VoxelShape south,
            VoxelShape west,
            VoxelShape northPressed,
            VoxelShape eastPressed,
            VoxelShape southPressed,
            VoxelShape westPressed
    ) {
        super(properties, north, east, south, west, northPressed, eastPressed, southPressed, westPressed);
        this.disguiseBlock = disguiseBlock;
        this.tooltipKey = tooltipKey;
    }

    protected abstract BlockEntityType<? extends AbstractMechanismCompatBlockEntity> getMechanismBlockEntityType();

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType
    ) {
        if (!level.isClientSide) {
            return null;
        }
        if (blockEntityType == this.getMechanismBlockEntityType()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<AbstractMechanismCompatBlockEntity>)
                            AbstractMechanismCompatBlockEntity::clientTick;
            return ticker;
        }
        return null;
    }

    public Block getJadeBlock() {
        return this.disguiseBlock.get();
    }

    public String getTooltipKey() {
        return this.tooltipKey;
    }

    @Override
    protected float getClickVolume(BlockState state, boolean pressed) {
        return this.getSoundVolume(pressed);
    }

    @Override
    protected float getClickBasePitch(BlockState state, boolean pressed) {
        return this.getSoundPitch(pressed);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                this.getMaterialFeedbackType(),
                this.getClickSound(pressed),
                this.getSoundVolume(pressed),
                this.getSoundPitch(pressed),
                pressed
        );
    }

    protected float getSoundVolume(boolean pressed) {
        return 0.65f;
    }

    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.0f : 0.88f;
    }

    /**
     * Called on the client on the rising edge ({@code pressed: false -> true}) to spawn
     * directional velocity-vector burst particles.
     */
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
    }

    /**
     * Called every client tick while {@code PRESSED == true} for smooth phase-aware particles
     * and staggered subtle secondary audio cues.
     */
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
    }

    /**
     * Called on the client on the falling edge ({@code pressed: true -> false}) for rebound
     * particles and subtle mechanical release resonance.
     */
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
    }

    protected static void playLocalLayeredSound(
            @Nullable Level level,
            BlockPos pos,
            SoundEvent sound,
            float volume,
            float pitch
    ) {
        if (!ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled()
                || level == null) {
            return;
        }
        SableCompat.playLocalSound(
                level,
                pos,
                sound,
                SoundSource.BLOCKS,
                volume,
                pitch,
                false
        );
    }

    protected abstract void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random);

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRESSED)
                && ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0) {
            this.spawnActiveAmbientParticles(level, pos, state, random);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, this.tooltipKey);
        }
    }

    public static SoundEvent resolveCompatSound(String modId, String soundPath, SoundEvent fallback) {
        ResourceLocation id = ResourceLocation.tryBuild(modId, soundPath);
        if (id == null) {
            return fallback;
        }
        //? if >=1.21.4 {
        /*SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(id);
        *///?} else {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(id);
        //?}
        return sound != null ? sound : fallback;
    }
}
