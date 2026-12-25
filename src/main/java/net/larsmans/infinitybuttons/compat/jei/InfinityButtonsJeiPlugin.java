package net.larsmans.infinitybuttons.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class InfinityButtonsJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID = ResourceLocation.fromNamespaceAndPath(
            InfinityButtons.MOD_ID, "jei_plugin"
    );

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (RecipeViewerInfoHelper.InfoEntry entry : RecipeViewerInfoHelper.getInfoEntries()) {
            registration.addIngredientInfo(
                    entry.stacks(),
                    VanillaTypes.ITEM_STACK,
                    Component.translatable(entry.translationKey())
            );
        }
    }
}
