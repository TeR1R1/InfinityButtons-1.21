package net.larsmans.infinitybuttons.compat;

import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Shared pure-Java disguise resolution helper used by Jade, WTHIT, and The One Probe
 * integrations so all block-info HUD mods behave identically for hidden buttons.
 */
public final class DisguiseHelper {

    public enum Category {
        SECRET_BUTTON,
        TORCH_BUTTON,
        LANTERN_BUTTON
    }

    private DisguiseHelper() {
    }

    public static boolean shouldHide(boolean serverForceHide, boolean clientOption) {
        return serverForceHide || clientOption;
    }

    public static boolean isServerForceHidden(Category category) {
        InfinityButtonsConfig.ServerConfig serverConfig = InfinityButtonsConfig.syncedServer();
        if (serverConfig == null) {
            if (IBServices.PLATFORM.isClient() || !InfinityButtonsConfig.isServerLoaded()) {
                return false;
            }
            serverConfig = InfinityButtonsConfig.server();
        }
        return switch (category) {
            case SECRET_BUTTON -> serverConfig.forceHideSecretButtons();
            case TORCH_BUTTON -> serverConfig.forceHideTorchButtons();
            case LANTERN_BUTTON -> serverConfig.forceHideLanternButtons();
        };
    }

    @Nullable
    public static Category getCategory(@Nullable Block block) {
        if (block instanceof AbstractSecretButton
                || block instanceof SupplementariesMechanismButton
                || block instanceof FarmersDelightKitchenButton) {
            return Category.SECRET_BUTTON;
        }
        if (block instanceof TorchButton || block instanceof RedstoneTorchButton) {
            return Category.TORCH_BUTTON;
        }
        if (block instanceof LanternButton) {
            return Category.LANTERN_BUTTON;
        }
        return null;
    }

    private static boolean isValidDisguiseBlock(@Nullable Block block) {
        return block != null && block != Blocks.AIR;
    }

    @Nullable
    public static BlockState resolveDisguiseState(@Nullable BlockState originalState) {
        if (originalState == null) {
            return null;
        }
        Block block = originalState.getBlock();
        if (block instanceof AbstractSecretButton secretButton) {
            Block disguise = secretButton.getJadeBlock();
            return isValidDisguiseBlock(disguise) ? disguise.defaultBlockState() : null;
        }
        if (block instanceof SupplementariesMechanismButton mechanismButton) {
            Block disguise = mechanismButton.getJadeBlock();
            if (!isValidDisguiseBlock(disguise)) {
                return null;
            }
            BlockState target = disguise.defaultBlockState();
            if (target.hasProperty(HorizontalDirectionalBlock.FACING)
                    && originalState.hasProperty(HorizontalDirectionalBlock.FACING)) {
                target = target.setValue(
                        HorizontalDirectionalBlock.FACING,
                        originalState.getValue(HorizontalDirectionalBlock.FACING)
                );
            }
            return target;
        }
        if (block instanceof FarmersDelightKitchenButton kitchenButton) {
            Block disguise = kitchenButton.getJadeBlock();
            if (!isValidDisguiseBlock(disguise)) {
                return null;
            }
            BlockState target = disguise.defaultBlockState();
            if (target.hasProperty(HorizontalDirectionalBlock.FACING)
                    && originalState.hasProperty(HorizontalDirectionalBlock.FACING)) {
                target = target.setValue(
                        HorizontalDirectionalBlock.FACING,
                        originalState.getValue(HorizontalDirectionalBlock.FACING)
                );
            }
            return target;
        }
        if (block instanceof TorchButton torchButton) {
            Block disguise = torchButton.getJadeBlock();
            return isValidDisguiseBlock(disguise) ? disguise.defaultBlockState() : null;
        }
        if (block instanceof RedstoneTorchButton redstoneTorchButton) {
            Block disguise = redstoneTorchButton.jadeBlock;
            return isValidDisguiseBlock(disguise) ? disguise.defaultBlockState() : null;
        }
        if (block instanceof LanternButton lanternButton) {
            Block disguise = lanternButton.jadeBlock;
            if (!isValidDisguiseBlock(disguise)) {
                return null;
            }
            BlockState target = disguise.defaultBlockState();
            if (target.hasProperty(LanternBlock.HANGING)) {
                target = target.setValue(LanternBlock.HANGING, true);
            }
            if (target.hasProperty(LanternBlock.WATERLOGGED) && originalState.hasProperty(LanternBlock.WATERLOGGED)) {
                target = target.setValue(LanternBlock.WATERLOGGED, originalState.getValue(LanternBlock.WATERLOGGED));
            }
            return target;
        }
        return null;
    }

    @Nullable
    public static BlockState getDisguisedState(@Nullable BlockState originalState, boolean serverForceHide, boolean clientOption) {
        if (!shouldHide(serverForceHide, clientOption)) {
            return null;
        }
        return resolveDisguiseState(originalState);
    }
}
