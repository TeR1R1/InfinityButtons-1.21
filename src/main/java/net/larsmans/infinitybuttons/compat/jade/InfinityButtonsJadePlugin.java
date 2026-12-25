package net.larsmans.infinitybuttons.compat.jade;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IWailaConfig;

@WailaPlugin
public class InfinityButtonsJadePlugin implements IWailaPlugin {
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
    public void registerClient(IWailaClientRegistration registration) {
        registration.addConfig(HIDE_SECRET_BUTTONS, true);
        registration.addConfig(HIDE_TORCH_BUTTONS, true);
        registration.addConfig(HIDE_LANTERN_BUTTONS, true);

        registration.addRayTraceCallback((hitResult, accessor, originalAccessor) -> {
            if (!(accessor instanceof BlockAccessor blockAccessor)) {
                return accessor;
            }
            BlockState originalState = blockAccessor.getBlockState();
            JadeDisguiseHelper.Category category = JadeDisguiseHelper.getCategory(originalState.getBlock());
            if (category == null) {
                return accessor;
            }
            boolean serverForceHide = JadeDisguiseHelper.isServerForceHidden(category);
            //? if >=1.21.4 {
            /*boolean clientOption = IWailaConfig.get().plugin().get(configKeyFor(category));
            *///?} else {
            boolean clientOption = IWailaConfig.get().getPlugin().get(configKeyFor(category));
            //?}
            BlockState disguisedState = JadeDisguiseHelper.getDisguisedState(originalState, serverForceHide, clientOption);
            if (disguisedState == null) {
                return accessor;
            }
            return registration.blockAccessor()
                    .from(blockAccessor)
                    .blockState(disguisedState)
                    .build();
        });
    }

    private static ResourceLocation configKeyFor(JadeDisguiseHelper.Category category) {
        return switch (category) {
            case SECRET_BUTTON -> HIDE_SECRET_BUTTONS;
            case TORCH_BUTTON -> HIDE_TORCH_BUTTONS;
            case LANTERN_BUTTON -> HIDE_LANTERN_BUTTONS;
        };
    }
}
