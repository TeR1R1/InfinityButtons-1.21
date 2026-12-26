package net.larsmans.infinitybuttons.compat.wthit;

import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.minecraft.resources.ResourceLocation;

public class InfinityButtonsWthitCommonPlugin implements IWailaCommonPlugin {
    public static final ResourceLocation HIDE_SECRET_BUTTONS = ResourceLocation.fromNamespaceAndPath(
            InfinityButtons.MOD_ID, "hide_secret_buttons"
    );
    public static final ResourceLocation HIDE_TORCH_BUTTONS = ResourceLocation.fromNamespaceAndPath(
            InfinityButtons.MOD_ID, "hide_torch_buttons"
    );
    public static final ResourceLocation HIDE_LANTERN_BUTTONS = ResourceLocation.fromNamespaceAndPath(
            InfinityButtons.MOD_ID, "hide_lantern_buttons"
    );

    @Override
    public void register(ICommonRegistrar registrar) {
        registrar.localConfig(HIDE_SECRET_BUTTONS, true);
        registrar.localConfig(HIDE_TORCH_BUTTONS, true);
        registrar.localConfig(HIDE_LANTERN_BUTTONS, true);
    }
}
