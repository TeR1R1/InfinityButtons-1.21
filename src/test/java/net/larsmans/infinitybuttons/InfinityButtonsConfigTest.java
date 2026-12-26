package net.larsmans.infinitybuttons;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InfinityButtonsConfigTest {

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testClientAndServerKeysAreCleanlySplit() {
        assertEquals(
                Set.of(
                        "muteAlarmSound",
                        "tooltips",
                        "diamondParticles",
                        "buttonAnimations",
                        "interactionParticles",
                        "enhancedButtonSounds"
                ),
                InfinityButtonsConfig.CLIENT_KEYS
        );

        assertFalse(InfinityButtonsConfig.CLIENT_KEYS.contains("alarmSoundType"));
        assertFalse(InfinityButtonsConfig.CLIENT_KEYS.contains("alarmSoundRange"));
        assertFalse(InfinityButtonsConfig.CLIENT_KEYS.contains("alarmVillagerPanic"));
        assertFalse(InfinityButtonsConfig.CLIENT_KEYS.contains("forceHideSecretButtons"));
        assertFalse(InfinityButtonsConfig.CLIENT_KEYS.contains("forceHideTorchButtons"));
        assertFalse(InfinityButtonsConfig.CLIENT_KEYS.contains("forceHideLanternButtons"));

        assertTrue(InfinityButtonsConfig.SERVER_KEYS.contains("alarmSoundType"));
        assertTrue(InfinityButtonsConfig.SERVER_KEYS.contains("alarmSoundRange"));
        assertTrue(InfinityButtonsConfig.SERVER_KEYS.contains("alarmVillagerPanic"));
        assertTrue(InfinityButtonsConfig.SERVER_KEYS.contains("forceHideSecretButtons"));
        assertTrue(InfinityButtonsConfig.SERVER_KEYS.contains("forceHideTorchButtons"));
        assertTrue(InfinityButtonsConfig.SERVER_KEYS.contains("forceHideLanternButtons"));

        assertFalse(InfinityButtonsConfig.SERVER_KEYS.contains("muteAlarmSound"));
        assertFalse(InfinityButtonsConfig.SERVER_KEYS.contains("tooltips"));
        assertFalse(InfinityButtonsConfig.SERVER_KEYS.contains("diamondParticles"));
        assertFalse(InfinityButtonsConfig.SERVER_KEYS.contains("buttonAnimations"));
        assertFalse(InfinityButtonsConfig.SERVER_KEYS.contains("interactionParticles"));
        assertFalse(InfinityButtonsConfig.SERVER_KEYS.contains("enhancedButtonSounds"));
    }

    @Test
    void testClientConfigDefaults() {
        InfinityButtonsConfig.ClientConfig defaults = InfinityButtonsConfig.ClientConfig.DEFAULT;
        assertFalse(defaults.muteAlarmSound());
        assertTrue(defaults.tooltips());
        assertTrue(defaults.diamondParticles());
        assertTrue(defaults.buttonAnimations());
        assertTrue(defaults.interactionParticles());
        assertTrue(defaults.enhancedButtonSounds());
    }

    @Test
    void testServerConfigDefaultsAndAlarmSoundRangeBounds() {
        InfinityButtonsConfig.ServerConfig defaults = InfinityButtonsConfig.ServerConfig.DEFAULT;
        assertEquals(AlarmEnum.RANGE, defaults.alarmSoundType());
        assertEquals(6, defaults.alarmSoundRange());
        assertTrue(defaults.alarmVillagerPanic());
        assertFalse(defaults.forceHideSecretButtons());
        assertFalse(defaults.forceHideTorchButtons());
        assertFalse(defaults.forceHideLanternButtons());

        assertEquals(1, InfinityButtonsConfig.clampAlarmSoundRange(1));
        assertEquals(6, InfinityButtonsConfig.clampAlarmSoundRange(6));
        assertEquals(32, InfinityButtonsConfig.clampAlarmSoundRange(32));
        assertEquals(1, InfinityButtonsConfig.clampAlarmSoundRange(0));
        assertEquals(1, InfinityButtonsConfig.clampAlarmSoundRange(-10));
        assertEquals(32, InfinityButtonsConfig.clampAlarmSoundRange(33));
        assertEquals(32, InfinityButtonsConfig.clampAlarmSoundRange(999));
    }

    @Test
    void testAlarmSoundRangeBlocksConversion() {
        assertEquals(16, InfinityButtonsConfig.ALARM_RANGE_BLOCK_MULTIPLIER);
        assertEquals(512, InfinityButtonsConfig.MAX_ALARM_RANGE_BLOCKS);

        assertEquals(16, InfinityButtonsConfig.alarmSoundRangeBlocks(InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE));
        assertEquals(96, InfinityButtonsConfig.alarmSoundRangeBlocks(InfinityButtonsConfig.DEFAULT_ALARM_SOUND_RANGE));
        assertEquals(512, InfinityButtonsConfig.alarmSoundRangeBlocks(InfinityButtonsConfig.MAX_ALARM_SOUND_RANGE));

        assertEquals(16, InfinityButtonsConfig.alarmSoundRangeBlocks(0));
        assertEquals(16, InfinityButtonsConfig.alarmSoundRangeBlocks(-10));
        assertEquals(512, InfinityButtonsConfig.alarmSoundRangeBlocks(33));
        assertEquals(512, InfinityButtonsConfig.alarmSoundRangeBlocks(999));
    }

    @Test
    void testAutoCreatesDefaultJsonFilesAndLoadsRoundTrip(@TempDir Path tempDir) throws IOException {
        InfinityButtonsConfig.ClientConfig initialClient = InfinityButtonsConfig.loadClient(tempDir);
        InfinityButtonsConfig.ServerConfig initialServer = InfinityButtonsConfig.loadServer(tempDir);

        Path clientFile = tempDir.resolve(InfinityButtonsConfig.CLIENT_FILE_NAME);
        Path serverFile = tempDir.resolve(InfinityButtonsConfig.SERVER_FILE_NAME);
        assertTrue(Files.isRegularFile(clientFile));
        assertTrue(Files.isRegularFile(serverFile));
        assertTrue(InfinityButtonsConfig.isClientLoaded());
        assertTrue(InfinityButtonsConfig.isServerLoaded());
        assertEquals(InfinityButtonsConfig.ClientConfig.DEFAULT, initialClient);
        assertEquals(InfinityButtonsConfig.ServerConfig.DEFAULT, initialServer);

        JsonObject clientJson = JsonParser.parseString(Files.readString(clientFile, StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals(InfinityButtonsConfig.CLIENT_KEYS, clientJson.keySet());
        JsonObject serverJson = JsonParser.parseString(Files.readString(serverFile, StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals(InfinityButtonsConfig.SERVER_KEYS, serverJson.keySet());

        InfinityButtonsConfig.ClientConfig customClient = new InfinityButtonsConfig.ClientConfig(
                true, false, false, false, false, false
        );
        InfinityButtonsConfig.ServerConfig customServer = new InfinityButtonsConfig.ServerConfig(
                AlarmEnum.GLOBAL, 18, false, true, true, true
        );
        InfinityButtonsConfig.saveClient(tempDir, customClient);
        InfinityButtonsConfig.saveServer(tempDir, customServer);

        assertEquals(customClient, InfinityButtonsConfig.loadClient(tempDir));
        assertEquals(customServer, InfinityButtonsConfig.loadServer(tempDir));
        assertEquals(customClient, InfinityButtonsConfig.client());
        assertEquals(customServer, InfinityButtonsConfig.server());
    }

    @Test
    void testMalformedAndOutOfRangeJsonFallsBackSafely(@TempDir Path tempDir) throws IOException {
        Path clientFile = tempDir.resolve(InfinityButtonsConfig.CLIENT_FILE_NAME);
        Path serverFile = tempDir.resolve(InfinityButtonsConfig.SERVER_FILE_NAME);

        Files.writeString(clientFile, "{ not valid json", StandardCharsets.UTF_8);
        Files.writeString(serverFile, "[]", StandardCharsets.UTF_8);

        assertEquals(InfinityButtonsConfig.ClientConfig.DEFAULT, InfinityButtonsConfig.loadClient(tempDir));
        assertEquals(InfinityButtonsConfig.ServerConfig.DEFAULT, InfinityButtonsConfig.loadServer(tempDir));

        Files.writeString(
                serverFile,
                """
                {
                  "alarmSoundType": "global",
                  "alarmSoundRange": 999,
                  "alarmVillagerPanic": false,
                  "forceHideSecretButtons": "wrong_type",
                  "forceHideTorchButtons": true
                }
                """,
                StandardCharsets.UTF_8
        );

        InfinityButtonsConfig.ServerConfig loaded = InfinityButtonsConfig.loadServer(tempDir);
        assertEquals(AlarmEnum.GLOBAL, loaded.alarmSoundType());
        assertEquals(32, loaded.alarmSoundRange());
        assertFalse(loaded.alarmVillagerPanic());
        assertFalse(loaded.forceHideSecretButtons());
        assertTrue(loaded.forceHideTorchButtons());
        assertFalse(loaded.forceHideLanternButtons());

        Files.writeString(
                serverFile,
                """
                {
                  "alarmSoundType": "INVALID_MODE",
                  "alarmSoundRange": -5
                }
                """,
                StandardCharsets.UTF_8
        );

        InfinityButtonsConfig.ServerConfig clamped = InfinityButtonsConfig.loadServer(tempDir);
        assertEquals(AlarmEnum.RANGE, clamped.alarmSoundType());
        assertEquals(1, clamped.alarmSoundRange());

        Files.writeString(
                clientFile,
                """
                {
                  "muteAlarmSound": true,
                  "tooltips": false,
                  "diamondParticles": false
                }
                """,
                StandardCharsets.UTF_8
        );
        InfinityButtonsConfig.ClientConfig legacyClient = InfinityButtonsConfig.loadClient(tempDir);
        assertTrue(legacyClient.muteAlarmSound());
        assertFalse(legacyClient.tooltips());
        assertFalse(legacyClient.diamondParticles());
        assertTrue(legacyClient.buttonAnimations());
        assertTrue(legacyClient.interactionParticles());
        assertTrue(legacyClient.enhancedButtonSounds());

        Files.writeString(
                clientFile,
                """
                {
                  "muteAlarmSound": true,
                  "tooltips": false,
                  "buttonAnimations": "not_a_boolean",
                  "interactionParticles": 123,
                  "enhancedButtonSounds": {}
                }
                """,
                StandardCharsets.UTF_8
        );
        InfinityButtonsConfig.ClientConfig fallbackClient = InfinityButtonsConfig.loadClient(tempDir);
        assertTrue(fallbackClient.muteAlarmSound());
        assertFalse(fallbackClient.tooltips());
        assertTrue(fallbackClient.diamondParticles());
        assertTrue(fallbackClient.buttonAnimations());
        assertTrue(fallbackClient.interactionParticles());
        assertTrue(fallbackClient.enhancedButtonSounds());
    }

    @Test
    void testSyncedServerConfigOverridesEffectiveServerAndClearsOnDisconnect() {
        assertFalse(InfinityButtonsConfig.isServerSynced());
        assertNull(InfinityButtonsConfig.syncedServer());
        assertEquals(InfinityButtonsConfig.ServerConfig.DEFAULT, InfinityButtonsConfig.effectiveServer());

        InfinityButtonsConfig.ServerConfig synced = new InfinityButtonsConfig.ServerConfig(
                AlarmEnum.GLOBAL, 24, false, true, false, true
        );
        InfinityButtonsConfig.applySyncedServerConfig(synced);

        assertTrue(InfinityButtonsConfig.isServerSynced());
        assertEquals(synced, InfinityButtonsConfig.syncedServer());
        assertEquals(synced, InfinityButtonsConfig.effectiveServer());

        InfinityButtonsConfig.clearSyncedServerConfig();

        assertFalse(InfinityButtonsConfig.isServerSynced());
        assertNull(InfinityButtonsConfig.syncedServer());
        assertEquals(InfinityButtonsConfig.ServerConfig.DEFAULT, InfinityButtonsConfig.effectiveServer());
    }
}
