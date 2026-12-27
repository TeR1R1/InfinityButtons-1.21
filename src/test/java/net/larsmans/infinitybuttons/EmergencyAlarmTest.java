package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class EmergencyAlarmTest {

    @AfterEach
    void tearDown() {
        ClientAlarmPulseManager.INSTANCE.clearAll();
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testShouldReceiveAlarmGlobalModeAlwaysReceivesRegardlessOfDistance() {
        BlockPos alarmPos = new BlockPos(10, 64, -20);
        InfinityButtonsConfig.ServerConfig globalConfig = new InfinityButtonsConfig.ServerConfig(
                AlarmEnum.GLOBAL,
                InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE,
                true,
                false,
                false,
                false
        );

        assertTrue(EmergencyButton.shouldReceiveAlarm(null, Vec3.atCenterOf(alarmPos), alarmPos, globalConfig));
        assertTrue(EmergencyButton.shouldReceiveAlarm(null, new Vec3(10_000.0, 64.0, 10_000.0), alarmPos, globalConfig));
    }

    @Test
    void testShouldReceiveAlarmRangeModeFiltersByBlockRadius() {
        BlockPos alarmPos = new BlockPos(10, 64, -20);
        Vec3 alarmCenter = Vec3.atCenterOf(alarmPos);
        int rangeSetting = 2; // 2 * 16 = 32 blocks
        double expectedRadius = InfinityButtonsConfig.alarmSoundRangeBlocks(rangeSetting);
        assertEquals(32.0, expectedRadius);

        InfinityButtonsConfig.ServerConfig rangeConfig = new InfinityButtonsConfig.ServerConfig(
                AlarmEnum.RANGE,
                rangeSetting,
                true,
                false,
                false,
                false
        );

        // Well inside range
        assertTrue(EmergencyButton.shouldReceiveAlarm(null, alarmCenter.add(10.0, 0.0, 0.0), alarmPos, rangeConfig));
        // Exactly on boundary
        assertTrue(EmergencyButton.shouldReceiveAlarm(null, alarmCenter.add(expectedRadius, 0.0, 0.0), alarmPos, rangeConfig));
        // Just outside boundary
        assertFalse(EmergencyButton.shouldReceiveAlarm(null, alarmCenter.add(expectedRadius + 0.01, 0.0, 0.0), alarmPos, rangeConfig));
        // Far away
        assertFalse(EmergencyButton.shouldReceiveAlarm(null, alarmCenter.add(500.0, 0.0, -500.0), alarmPos, rangeConfig));
    }

    @Test
    void testShouldReceiveAlarmHandlesNullArgumentsSafely() {
        BlockPos alarmPos = new BlockPos(0, 64, 0);
        Vec3 playerPos = Vec3.atCenterOf(alarmPos);
        InfinityButtonsConfig.ServerConfig config = InfinityButtonsConfig.ServerConfig.DEFAULT;

        assertFalse(EmergencyButton.shouldReceiveAlarm(null, null, alarmPos, config));
        assertFalse(EmergencyButton.shouldReceiveAlarm(null, playerPos, null, config));
        assertFalse(EmergencyButton.shouldReceiveAlarm(null, playerPos, alarmPos, null));
    }

    @Test
    void testTriggerAlarmVisualFeedbackSkipsUnloadedChunkAndTriggersWhenLoaded() {
        BlockPos alarmPos = new BlockPos(128, 70, -256);
        Vec3 center = Vec3.atCenterOf(alarmPos);
        ClientAlarmPulseManager pulseManager = new ClientAlarmPulseManager();
        List<ParticleOptions> spawnedParticles = new ArrayList<>();

        // Unloaded chunk must neither record a pulse nor emit particles
        ClientParticleHelper.triggerAlarmVisualFeedback(
                false,
                Level.OVERWORLD,
                alarmPos,
                100L,
                center,
                RandomSource.create(42L),
                pulseManager,
                (particle, x, y, z, xd, yd, zd) -> spawnedParticles.add(particle)
        );
        assertEquals(0, pulseManager.activeCount());
        assertNull(pulseManager.get(Level.OVERWORLD, alarmPos));
        assertTrue(spawnedParticles.isEmpty());

        // Loaded chunk records pulse and emits redstone + spark particles
        ClientParticleHelper.triggerAlarmVisualFeedback(
                true,
                Level.OVERWORLD,
                alarmPos,
                100L,
                center,
                RandomSource.create(42L),
                pulseManager,
                (particle, x, y, z, xd, yd, zd) -> spawnedParticles.add(particle)
        );
        assertEquals(1, pulseManager.activeCount());
        assertNotNull(pulseManager.get(Level.OVERWORLD, alarmPos));
        assertEquals(
                ClientParticleHelper.ALARM_REDSTONE_PARTICLE_COUNT + ClientParticleHelper.ALARM_SPARK_PARTICLE_COUNT,
                spawnedParticles.size()
        );

        // Null ClientLevel guard leaves global pulse manager untouched
        ClientParticleHelper.triggerAlarmVisualFeedback(null, alarmPos);
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
    }
}
