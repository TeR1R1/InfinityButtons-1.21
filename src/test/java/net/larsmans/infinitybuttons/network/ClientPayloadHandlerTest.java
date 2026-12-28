package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientPayloadHandlerTest {

    private static final float EPSILON = 1.0e-4f;
    private static final SoundEvent TEST_ALARM_SOUND = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "alarm")
    );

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
    void testComputeGlobalAlarmVolumeFormula() {
        assertEquals(20.0f, ClientPayloadHandler.computeGlobalAlarmVolume(0.0), EPSILON);
        assertEquals(21.3f, ClientPayloadHandler.computeGlobalAlarmVolume(16.0), EPSILON);
        assertEquals(22.6f, ClientPayloadHandler.computeGlobalAlarmVolume(32.0), EPSILON);
        assertEquals(26.5f, ClientPayloadHandler.computeGlobalAlarmVolume(80.0), EPSILON);
    }

    @Test
    void testHandleAlarmIgnoresNullLevelOrMissingPlayer() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        BlockPos pos = new BlockPos(4, 64, 8);
        AlarmPayload payload = new AlarmPayload(pos, AlarmEnum.RANGE);

        ClientPayloadHandler.handleAlarm(payload, null, true, true, Vec3.ZERO, () -> TEST_ALARM_SOUND);
        ClientPayloadHandler.handleAlarm(payload, level, false, true, Vec3.ZERO, () -> TEST_ALARM_SOUND);

        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
        assertTrue(level.particles().isEmpty());
        assertTrue(level.localSounds().isEmpty());
    }

    @Test
    void testHandleAlarmMutedTriggersVisualFeedbackWithoutPlayingSound(@TempDir Path tempDir) throws IOException {
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(true, true, true, true, true, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 150L, 42L);
        BlockPos pos = new BlockPos(3, 70, -5);

        ClientPayloadHandler.handleAlarm(
                new AlarmPayload(pos, AlarmEnum.GLOBAL),
                level,
                true,
                true,
                Vec3.atCenterOf(pos),
                () -> TEST_ALARM_SOUND
        );
        ClientPayloadHandler.handleAlarm(
                new AlarmPayload(pos, AlarmEnum.RANGE),
                level,
                true,
                true,
                Vec3.atCenterOf(pos),
                () -> TEST_ALARM_SOUND
        );

        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos),
                "Muted alarm must still trigger visual glow pulse");
        assertFalse(level.particles().isEmpty(), "Muted alarm must still emit visual particles");
        assertTrue(level.localSounds().isEmpty(), "Muted alarm must suppress all local sounds");
    }

    @Test
    void testHandleAlarmGlobalUsesChunkDistanceVolumeFormulaAndRequiresInitializedCamera() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 200L, 42L);
        BlockPos pos = new BlockPos(0, 64, 0);
        Vec3 alarmCenter = Vec3.atCenterOf(pos);
        // 48 blocks away = 3.0 chunks -> volume = 3.0 * 1.3 + 20.0 = 23.9f
        Vec3 cameraPos = alarmCenter.add(48.0, 0.0, 0.0);

        ClientPayloadHandler.handleAlarm(
                new AlarmPayload(pos, AlarmEnum.GLOBAL),
                level,
                true,
                true,
                cameraPos,
                () -> TEST_ALARM_SOUND
        );

        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertEquals(
                ClientParticleHelper.ALARM_REDSTONE_PARTICLE_COUNT + ClientParticleHelper.ALARM_SPARK_PARTICLE_COUNT,
                level.particles().size()
        );
        assertEquals(1, level.localSounds().size());
        RecordingClientLevel.RecordedLocalSound sound = level.localSounds().get(0);
        assertSame(TEST_ALARM_SOUND, sound.sound());
        assertEquals(SoundSource.BLOCKS, sound.source());
        assertEquals(alarmCenter.x, sound.x(), EPSILON);
        assertEquals(alarmCenter.y, sound.y(), EPSILON);
        assertEquals(alarmCenter.z, sound.z(), EPSILON);
        assertEquals(23.9f, sound.volume(), EPSILON);
        assertEquals(1.0f, sound.pitch(), EPSILON);
        assertFalse(sound.distanceDelay());

        // Uninitialized camera still triggers visual feedback but plays no sound
        level.clearRecorded();
        ClientAlarmPulseManager.INSTANCE.clearAll();
        ClientPayloadHandler.handleAlarm(
                new AlarmPayload(pos, AlarmEnum.GLOBAL),
                level,
                true,
                false,
                cameraPos,
                () -> TEST_ALARM_SOUND
        );
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertFalse(level.particles().isEmpty());
        assertTrue(level.localSounds().isEmpty(), "Uninitialized camera must not play GLOBAL alarm sound");
    }

    @Test
    void testHandleAlarmRangeUsesEffectiveServerAlarmSoundRange() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 220L, 42L);
        BlockPos pos = new BlockPos(10, 65, -4);

        // Synced server config with alarmSoundRange = 14
        ClientPayloadHandler.handleConfigSync(new ConfigSyncPayload(AlarmEnum.RANGE, 14, true, false, false, false));

        ClientPayloadHandler.handleAlarm(
                new AlarmPayload(pos, AlarmEnum.RANGE),
                level,
                true,
                false,
                null,
                () -> TEST_ALARM_SOUND
        );

        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, pos));
        assertFalse(level.particles().isEmpty());
        assertEquals(1, level.localSounds().size());
        RecordingClientLevel.RecordedLocalSound sound = level.localSounds().get(0);
        assertSame(TEST_ALARM_SOUND, sound.sound());
        assertEquals(SoundSource.BLOCKS, sound.source());
        assertEquals(14.0f, sound.volume(), EPSILON);
        assertEquals(1.0f, sound.pitch(), EPSILON);
        assertFalse(sound.distanceDelay());
    }

    @Test
    void testHandleOpenLetterScreenOpensOnlyForLetterButtonBlocks() {
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("test_letter_button_payload"), false)
        );
        BlockPos letterPos = new BlockPos(5, 64, 5);
        BlockPos stonePos = new BlockPos(6, 64, 5);
        BlockState letterState = letterButton.defaultBlockState();
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        level.setBlockState(letterPos, letterState);
        level.setBlockState(stonePos, Blocks.STONE.defaultBlockState());

        List<OpenedLetterScreen> opened = new ArrayList<>();
        ClientPayloadHandler.LetterScreenOpener opener =
                (button, state, lvl, pos) -> opened.add(new OpenedLetterScreen(button, state, lvl, pos));

        // Null level -> no-op
        ClientPayloadHandler.handleOpenLetterScreen(new OpenLetterScreenPayload(letterPos), null, opener);
        assertTrue(opened.isEmpty());

        // Non-letter block -> no-op
        ClientPayloadHandler.handleOpenLetterScreen(new OpenLetterScreenPayload(stonePos), level, opener);
        assertTrue(opened.isEmpty());

        // Air block -> no-op
        ClientPayloadHandler.handleOpenLetterScreen(
                new OpenLetterScreenPayload(new BlockPos(99, 64, 99)), level, opener
        );
        assertTrue(opened.isEmpty());

        // LetterButton block -> invokes opener with exact arguments
        ClientPayloadHandler.handleOpenLetterScreen(new OpenLetterScreenPayload(letterPos), level, opener);
        assertEquals(1, opened.size());
        OpenedLetterScreen recorded = opened.get(0);
        assertSame(letterButton, recorded.button());
        assertSame(letterState, recorded.state());
        assertSame(level, recorded.level());
        assertEquals(letterPos, recorded.pos());
    }

    private record OpenedLetterScreen(LetterButton button, BlockState state, Level level, BlockPos pos) {
    }
}
