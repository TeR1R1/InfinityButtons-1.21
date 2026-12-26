package net.larsmans.infinitybuttons.compat.wthit;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class InfinityButtonsWthitClientPlugin implements IWailaClientPlugin {
    private static final IBlockComponentProvider DISGUISE_PROVIDER = new IBlockComponentProvider() {
        @Override
        @Nullable
        public BlockState getOverride(IBlockAccessor accessor, IPluginConfig config) {
            BlockState originalState = accessor.getBlockState();
            DisguiseHelper.Category category = DisguiseHelper.getCategory(originalState.getBlock());
            if (category == null) {
                return null;
            }
            boolean serverForceHide = DisguiseHelper.isServerForceHidden(category);
            boolean clientOption = config.getBoolean(configKeyFor(category));
            return DisguiseHelper.getDisguisedState(originalState, serverForceHide, clientOption);
        }
    };

    @Override
    public void register(IClientRegistrar registrar) {
        registrar.override(DISGUISE_PROVIDER, Block.class);
    }

    private static ResourceLocation configKeyFor(DisguiseHelper.Category category) {
        return switch (category) {
            case SECRET_BUTTON -> InfinityButtonsWthitCommonPlugin.HIDE_SECRET_BUTTONS;
            case TORCH_BUTTON -> InfinityButtonsWthitCommonPlugin.HIDE_TORCH_BUTTONS;
            case LANTERN_BUTTON -> InfinityButtonsWthitCommonPlugin.HIDE_LANTERN_BUTTONS;
        };
    }
}
