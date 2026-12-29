package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.InfinityButtonsUtil;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientTooltipHelperTest {

    @BeforeEach
    void setUp() {
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testTooltipDoesNotAppendWhenDisabledInConfig(@TempDir Path tempDir) throws IOException {
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, false, true, true, true, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        List<Component> singleCollapsed = new ArrayList<>();
        ClientTooltipHelper.tooltip(singleCollapsed, "letter_button", false);
        assertTrue(singleCollapsed.isEmpty());

        List<Component> singleExpanded = new ArrayList<>();
        ClientTooltipHelper.tooltip(singleExpanded, "letter_button", true);
        assertTrue(singleExpanded.isEmpty());

        List<Component> dualCollapsed = new ArrayList<>();
        ClientTooltipHelper.tooltip(dualCollapsed, "safe_emergency_button", "emergency_button", false);
        assertTrue(dualCollapsed.isEmpty());

        List<Component> dualExpanded = new ArrayList<>();
        ClientTooltipHelper.tooltip(dualExpanded, "safe_emergency_button", "emergency_button", true);
        assertTrue(dualExpanded.isEmpty());
    }

    @Test
    void testTooltipAppendsHoldShiftPromptWhenShiftNotHeld() {
        List<Component> single = new ArrayList<>();
        ClientTooltipHelper.tooltip(single, "letter_button", false);
        assertEquals(List.of(InfinityButtonsUtil.HOLD_SHIFT_TEXT), single);

        List<Component> dual = new ArrayList<>();
        ClientTooltipHelper.tooltip(dual, "safe_emergency_button", "emergency_button", false);
        assertEquals(List.of(InfinityButtonsUtil.HOLD_SHIFT_TEXT), dual);
    }

    @Test
    void testTooltipAppendsGrayTranslatableComponentsWhenShiftHeld() {
        List<Component> single = new ArrayList<>();
        ClientTooltipHelper.tooltip(single, "letter_button", true);
        assertEquals(
                List.of(Component.translatable("infinitybuttons.tooltip.letter_button").withStyle(ChatFormatting.GRAY)),
                single
        );

        List<Component> dual = new ArrayList<>();
        ClientTooltipHelper.tooltip(dual, "safe_emergency_button", "emergency_button", true);
        assertEquals(
                List.of(
                        Component.translatable("infinitybuttons.tooltip.safe_emergency_button").withStyle(ChatFormatting.GRAY),
                        Component.translatable("infinitybuttons.tooltip.emergency_button").withStyle(ChatFormatting.GRAY)
                ),
                dual
        );
    }
}
