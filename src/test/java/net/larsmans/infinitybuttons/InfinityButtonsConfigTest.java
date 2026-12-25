package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InfinityButtonsConfigTest {

    @Test
    void testClientAndServerSpecsAreCleanlySplit() {
        assertTrue(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("muteAlarmSound"));
        assertTrue(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("tooltips"));
        assertTrue(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("diamondParticles"));

        assertFalse(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("alarmSoundType"));
        assertFalse(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("alarmSoundRange"));
        assertFalse(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("alarmVillagerPanic"));
        assertFalse(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("forceHideSecretButtons"));
        assertFalse(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("forceHideTorchButtons"));
        assertFalse(InfinityButtonsConfig.CLIENT_SPEC.getSpec().contains("forceHideLanternButtons"));

        assertTrue(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("alarmSoundType"));
        assertTrue(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("alarmSoundRange"));
        assertTrue(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("alarmVillagerPanic"));
        assertTrue(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("forceHideSecretButtons"));
        assertTrue(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("forceHideTorchButtons"));
        assertTrue(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("forceHideLanternButtons"));

        assertFalse(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("muteAlarmSound"));
        assertFalse(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("tooltips"));
        assertFalse(InfinityButtonsConfig.SERVER_SPEC.getSpec().contains("diamondParticles"));
    }

    @Test
    void testClientConfigDefaults() {
        assertFalse(InfinityButtonsConfig.CLIENT.muteAlarmSound.getDefault());
        assertTrue(InfinityButtonsConfig.CLIENT.tooltips.getDefault());
        assertTrue(InfinityButtonsConfig.CLIENT.diamondParticles.getDefault());
    }

    @Test
    void testServerConfigDefaultsAndAlarmSoundRangeBounds() {
        assertEquals(AlarmEnum.RANGE, InfinityButtonsConfig.SERVER.alarmSoundType.getDefault());
        assertEquals(6, InfinityButtonsConfig.SERVER.alarmSoundRange.getDefault());
        assertTrue(InfinityButtonsConfig.SERVER.alarmVillagerPanic.getDefault());
        assertFalse(InfinityButtonsConfig.SERVER.forceHideSecretButtons.getDefault());
        assertFalse(InfinityButtonsConfig.SERVER.forceHideTorchButtons.getDefault());
        assertFalse(InfinityButtonsConfig.SERVER.forceHideLanternButtons.getDefault());

        ModConfigSpec.ValueSpec rangeSpec = assertInstanceOf(
                ModConfigSpec.ValueSpec.class,
                InfinityButtonsConfig.SERVER_SPEC.getSpec().get(List.of("alarmSoundRange"))
        );

        assertTrue(rangeSpec.test(1));
        assertTrue(rangeSpec.test(6));
        assertTrue(rangeSpec.test(32));
        assertFalse(rangeSpec.test(0));
        assertFalse(rangeSpec.test(-1));
        assertFalse(rangeSpec.test(33));
    }
}
