package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ClientTooltipHelper {
    private ClientTooltipHelper() {
    }

    public static void tooltip(List<Component> tooltip, String name) {
        tooltip(tooltip, name, Screen.hasShiftDown());
    }

    static void tooltip(List<Component> tooltip, String name, boolean shiftDown) {
        if (InfinityButtonsConfig.client().tooltips()) {
            if (shiftDown) {
                tooltip.add(Component.translatable("infinitybuttons.tooltip." + name).withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(InfinityButtonsUtil.HOLD_SHIFT_TEXT);
            }
        }
    }

    public static void tooltip(List<Component> tooltip, String name1, String name2) {
        tooltip(tooltip, name1, name2, Screen.hasShiftDown());
    }

    static void tooltip(List<Component> tooltip, String name1, String name2, boolean shiftDown) {
        if (InfinityButtonsConfig.client().tooltips()) {
            if (shiftDown) {
                tooltip.add(Component.translatable("infinitybuttons.tooltip." + name1).withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("infinitybuttons.tooltip." + name2).withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(InfinityButtonsUtil.HOLD_SHIFT_TEXT);
            }
        }
    }
}
