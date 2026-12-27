package net.larsmans.infinitybuttons.client;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
//? if >=1.21.4 {
/*import net.minecraft.server.level.ParticleStatus;
*///?} else {
import net.minecraft.client.ParticleStatus;
//?}
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientParticleHelperTest {

    @BeforeEach
    void setUp() {
        ClientAlarmPulseManager.INSTANCE.clearAll();
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        ClientAlarmPulseManager.INSTANCE.clearAll();
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testTriggerAlarmVisualFeedbackIgnoresNullArguments() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        BlockPos pos = new BlockPos(1, 64, 2);

        ClientParticleHelper.triggerAlarmVisualFeedback(null, pos);
        ClientParticleHelper.triggerAlarmVisualFeedback(level, null);
        ClientParticleHelper.triggerAlarmVisualFeedback(null, null);

        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
        assertTrue(level.particles().isEmpty());
    }

    @Test
    void testTriggerAlarmVisualFeedbackEmitsPulseAndDefaultAlarmParticles() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 250L, 42L);
        BlockPos pos = new BlockPos(5, 70, -3);

        ClientParticleHelper.triggerAlarmVisualFeedback(level, pos);

        ClientAlarmPulseManager.PulseEntry pulse = ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos);
        assertNotNull(pulse, "Expected active alarm pulse when buttonAnimations is enabled");
        assertEquals(250L, pulse.startTick());
        assertEquals(ClientAlarmPulseManager.DEFAULT_PULSE_DURATION_TICKS, pulse.durationTicks());

        assertEquals(
                ClientParticleHelper.ALARM_REDSTONE_PARTICLE_COUNT,
                level.countParticles(DustParticleOptions.REDSTONE),
                "Expected 8 DustParticleOptions.REDSTONE alarm particles"
        );
        assertEquals(
                ClientParticleHelper.ALARM_SPARK_PARTICLE_COUNT,
                level.countParticles(ParticleTypes.ELECTRIC_SPARK),
                "Expected 5 ParticleTypes.ELECTRIC_SPARK alarm particles"
        );
        assertEquals(
                ClientParticleHelper.ALARM_REDSTONE_PARTICLE_COUNT + ClientParticleHelper.ALARM_SPARK_PARTICLE_COUNT,
                level.particles().size()
        );
    }

    @Test
    void testTriggerAlarmVisualFeedbackRespectsButtonAnimationsAndInteractionParticlesToggles(@TempDir Path tempDir)
            throws IOException {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 300L, 77L);
        BlockPos pos = new BlockPos(2, 65, 9);

        // Disable buttonAnimations, keep interactionParticles=true -> particles still emit, pulse skipped
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, false, true, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        ClientParticleHelper.triggerAlarmVisualFeedback(level, pos);
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
        assertEquals(8, level.countParticles(DustParticleOptions.REDSTONE));
        assertEquals(5, level.countParticles(ParticleTypes.ELECTRIC_SPARK));

        // Enable buttonAnimations, disable interactionParticles -> pulse triggers, particles skipped
        level.clearRecorded();
        ClientAlarmPulseManager.INSTANCE.clearAll();
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        ClientParticleHelper.triggerAlarmVisualFeedback(level, pos);
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertTrue(level.particles().isEmpty());
    }

    @Test
    void testTriggerAlarmVisualFeedbackScalesParticlesByParticleStatus() {
        BlockPos pos = new BlockPos(10, 64, -8);

        // ALL: 8 redstone + 5 spark
        RecordingClientLevel allLevel = RecordingClientLevel.create(Level.OVERWORLD, 400L, 11L);
        ClientParticleHelper.triggerAlarmVisualFeedback(allLevel, pos, ParticleStatus.ALL);
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertEquals(8, allLevel.countParticles(DustParticleOptions.REDSTONE));
        assertEquals(5, allLevel.countParticles(ParticleTypes.ELECTRIC_SPARK));

        // DECREASED: max(1, 8/2) = 4 redstone + max(1, 5/2) = 2 spark
        ClientAlarmPulseManager.INSTANCE.clearAll();
        RecordingClientLevel decreasedLevel = RecordingClientLevel.create(Level.OVERWORLD, 410L, 11L);
        ClientParticleHelper.triggerAlarmVisualFeedback(decreasedLevel, pos, ParticleStatus.DECREASED);
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertEquals(4, decreasedLevel.countParticles(DustParticleOptions.REDSTONE));
        assertEquals(2, decreasedLevel.countParticles(ParticleTypes.ELECTRIC_SPARK));

        // MINIMAL: 0 particles, pulse still triggered when buttonAnimations=true
        ClientAlarmPulseManager.INSTANCE.clearAll();
        RecordingClientLevel minimalLevel = RecordingClientLevel.create(Level.OVERWORLD, 420L, 11L);
        ClientParticleHelper.triggerAlarmVisualFeedback(minimalLevel, pos, ParticleStatus.MINIMAL);
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertTrue(minimalLevel.particles().isEmpty());
    }

    @Test
    void testTriggerAlarmVisualFeedbackSkipsUnloadedChunk() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 500L, 19L);
        level.setLoaded(false);
        BlockPos pos = new BlockPos(128, 70, -256);

        ClientParticleHelper.triggerAlarmVisualFeedback(level, pos);

        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertTrue(level.particles().isEmpty());
    }
}
