package net.larsmans.infinitybuttons.compat.supplementaries;

import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
 * Shared base class for interactive Supplementaries decorative mechanism buttons.
 * Resolves Supplementaries sound events and disguise blocks lazily at runtime without
 * hard-depending on any Supplementaries classes, and attaches a lightweight client-ticked
 * {@link SupplementariesMechanismBlockEntity} for nonlinear BER animations and staged audio/particles.
 */
public abstract class SupplementariesMechanismButton extends AbstractHorizontalButton
        implements HoverTextBlock, EntityBlock {

    private final Supplier<Block> disguiseBlock;
    private final String tooltipKey;

    protected SupplementariesMechanismButton(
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

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SupplementariesMechanismBlockEntity(pos, state);
    }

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
        return blockEntityType == SupplementariesBlockEntities.MECHANISM_BUTTON.get()
                ? (lvl, pos, blockState, be) -> SupplementariesMechanismBlockEntity.clientTick(
                        lvl, pos, blockState, (SupplementariesMechanismBlockEntity) be
                )
                : null;
    }

    public Block getJadeBlock() {
        return this.disguiseBlock.get();
    }

    public String getTooltipKey() {
        return this.tooltipKey;
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            this.spawnActivationParticles(serverLevel, pos, state.setValue(PRESSED, true));
        }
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
        return pressed ? 1.0f : 0.85f;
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
            Level level,
            BlockPos pos,
            SoundEvent sound,
            float volume,
            float pitch
    ) {
        if (!ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled()) {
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

    protected abstract void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state);

    protected abstract void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random);

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRESSED)) {
            this.spawnActiveAmbientParticles(level, pos, state, random);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, this.tooltipKey);
        }
    }

    public static SoundEvent resolveSupplementariesSound(String soundPath, SoundEvent fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, soundPath);
        //? if >=1.21.4 {
        /*SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(id);
        *///?} else {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(id);
        //?}
        return sound != null ? sound : fallback;
    }
}
