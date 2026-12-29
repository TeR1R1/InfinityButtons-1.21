package net.larsmans.infinitybuttons.compat;

import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
                || block instanceof LootrTrophyButton
                || block instanceof SupplementariesMechanismButton
                || block instanceof FarmersDelightKitchenButton
                || block instanceof AnotherFurnitureMechanismButton) {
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
    private static BlockState resolveHorizontalDisguiseState(BlockState originalState, @Nullable Block disguise) {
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
        } else if (target.hasProperty(BlockStateProperties.FACING)
                && originalState.hasProperty(HorizontalDirectionalBlock.FACING)) {
            target = target.setValue(
                    BlockStateProperties.FACING,
                    originalState.getValue(HorizontalDirectionalBlock.FACING)
            );
        }
        return target;
    }

    @Nullable
    public static BlockState resolveDisguiseState(@Nullable BlockState originalState) {
        if (originalState == null) {
            return null;
        }
        Block block = originalState.getBlock();
        if (block instanceof AbstractSecretButton secretButton) {
            return resolveHorizontalDisguiseState(originalState, secretButton.getJadeBlock());
        }
        if (block instanceof LootrTrophyButton trophyButton) {
            return resolveHorizontalDisguiseState(originalState, trophyButton.getJadeBlock());
        }
        if (block instanceof SupplementariesMechanismButton mechanismButton) {
            return resolveHorizontalDisguiseState(originalState, mechanismButton.getJadeBlock());
        }
        if (block instanceof FarmersDelightKitchenButton kitchenButton) {
            return resolveHorizontalDisguiseState(originalState, kitchenButton.getJadeBlock());
        }
        if (block instanceof AnotherFurnitureMechanismButton furnitureButton) {
            return resolveHorizontalDisguiseState(originalState, furnitureButton.getJadeBlock());
        }
        if (block instanceof TorchButton torchButton) {
            return resolveHorizontalDisguiseState(originalState, torchButton.getJadeBlock());
        }
        if (block instanceof RedstoneTorchButton redstoneTorchButton) {
            return resolveHorizontalDisguiseState(originalState, redstoneTorchButton.jadeBlock);
        }
        if (block instanceof LanternButton lanternButton) {
            Block disguise = lanternButton.getJadeBlock();
            if (!isValidDisguiseBlock(disguise)) {
                return null;
            }
            BlockState target = disguise.defaultBlockState();
            if (target.hasProperty(LanternBlock.HANGING)) {
                boolean hanging = !originalState.hasProperty(LanternBlock.HANGING)
                        || originalState.getValue(LanternBlock.HANGING);
                target = target.setValue(LanternBlock.HANGING, hanging);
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
