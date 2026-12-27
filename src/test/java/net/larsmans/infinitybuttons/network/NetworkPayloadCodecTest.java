package net.larsmans.infinitybuttons.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
//? if neoforge {
import net.neoforged.neoforge.network.connection.ConnectionType;
//?}
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkPayloadCodecTest {

    private static final BlockPos[] TEST_POSITIONS = new BlockPos[]{
        BlockPos.ZERO,
        new BlockPos(12, 64, 34),
        new BlockPos(-128, -64, -256),
        new BlockPos(30_000_000, 319, -30_000_000),
        new BlockPos(-30_000_000, -64, 30_000_000),
        new BlockPos(33_554_431, 2047, 33_554_431),
        new BlockPos(-33_554_432, -2048, -33_554_432)
    };

    @Test
    void testEnumCodecRoundTripsAll49LetterButtonEnumValues() {
        LetterButtonEnum[] values = LetterButtonEnum.values();
        assertEquals(49, values.length);

        StreamCodec<ByteBuf, LetterButtonEnum> codec = IBNetwork.enumCodec(LetterButtonEnum.class);
        for (LetterButtonEnum expected : values) {
            ByteBuf buf = Unpooled.buffer();
            try {
                codec.encode(buf, expected);
                LetterButtonEnum decoded = codec.decode(buf);
                assertEquals(expected, decoded);
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testEnumCodecRoundTripsAllAlarmEnumValues() {
        AlarmEnum[] values = AlarmEnum.values();
        assertEquals(2, values.length);

        StreamCodec<ByteBuf, AlarmEnum> codec = IBNetwork.enumCodec(AlarmEnum.class);
        for (AlarmEnum expected : values) {
            ByteBuf buf = Unpooled.buffer();
            try {
                codec.encode(buf, expected);
                AlarmEnum decoded = codec.decode(buf);
                assertEquals(expected, decoded);
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testEnumCodecRejectsNegativeAndOutOfRangeOrdinals() {
        StreamCodec<ByteBuf, LetterButtonEnum> letterCodec = IBNetwork.enumCodec(LetterButtonEnum.class);
        int[] invalidLetterOrdinals = new int[]{-1, Integer.MIN_VALUE, 49, 100, Integer.MAX_VALUE};
        for (int ordinal : invalidLetterOrdinals) {
            ByteBuf buf = Unpooled.buffer();
            try {
                ByteBufCodecs.VAR_INT.encode(buf, ordinal);
                assertThrows(DecoderException.class, () -> letterCodec.decode(buf));
            } finally {
                buf.release();
            }
        }

        StreamCodec<ByteBuf, AlarmEnum> alarmCodec = IBNetwork.enumCodec(AlarmEnum.class);
        int[] invalidAlarmOrdinals = new int[]{-1, Integer.MIN_VALUE, 2, 49, Integer.MAX_VALUE};
        for (int ordinal : invalidAlarmOrdinals) {
            ByteBuf buf = Unpooled.buffer();
            try {
                ByteBufCodecs.VAR_INT.encode(buf, ordinal);
                assertThrows(DecoderException.class, () -> alarmCodec.decode(buf));
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testLetterButtonSelectPayloadCodecRoundTripsCoordinatesAndCharacters() {
        LetterButtonEnum[] sampleCharacters = new LetterButtonEnum[]{
            LetterButtonEnum.NONE,
            LetterButtonEnum.A,
            LetterButtonEnum.Z,
            LetterButtonEnum._0,
            LetterButtonEnum._9,
            LetterButtonEnum.SLASH
        };

        for (BlockPos pos : TEST_POSITIONS) {
            for (LetterButtonEnum character : sampleCharacters) {
                LetterButtonSelectPayload expected = new LetterButtonSelectPayload(pos, character);
                RegistryFriendlyByteBuf buf = createFriendlyBuf();
                try {
                    LetterButtonSelectPayload.STREAM_CODEC.encode(buf, expected);
                    LetterButtonSelectPayload decoded = LetterButtonSelectPayload.STREAM_CODEC.decode(buf);
                    assertEquals(expected, decoded);
                    assertEquals(0, buf.readableBytes());
                } finally {
                    buf.release();
                }
            }
        }
    }

    @Test
    void testLetterButtonSelectPayloadCodecRejectsInvalidOrdinals() {
        int[] invalidOrdinals = new int[]{-1, 49, Integer.MAX_VALUE};
        for (int ordinal : invalidOrdinals) {
            RegistryFriendlyByteBuf buf = createFriendlyBuf();
            try {
                BlockPos.STREAM_CODEC.encode(buf, new BlockPos(1, 2, 3));
                ByteBufCodecs.VAR_INT.encode(buf, ordinal);
                assertThrows(DecoderException.class, () -> LetterButtonSelectPayload.STREAM_CODEC.decode(buf));
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testAlarmPayloadCodecRoundTripsCoordinatesAndAlarms() {
        for (BlockPos pos : TEST_POSITIONS) {
            for (AlarmEnum alarm : AlarmEnum.values()) {
                AlarmPayload expected = new AlarmPayload(pos, alarm);
                RegistryFriendlyByteBuf buf = createFriendlyBuf();
                try {
                    AlarmPayload.STREAM_CODEC.encode(buf, expected);
                    AlarmPayload decoded = AlarmPayload.STREAM_CODEC.decode(buf);
                    assertEquals(expected, decoded);
                    assertEquals(0, buf.readableBytes());
                } finally {
                    buf.release();
                }
            }
        }
    }

    @Test
    void testAlarmPayloadCodecRejectsInvalidOrdinals() {
        int[] invalidOrdinals = new int[]{-1, 2, Integer.MAX_VALUE};
        for (int ordinal : invalidOrdinals) {
            RegistryFriendlyByteBuf buf = createFriendlyBuf();
            try {
                BlockPos.STREAM_CODEC.encode(buf, new BlockPos(-5, 10, 15));
                ByteBufCodecs.VAR_INT.encode(buf, ordinal);
                assertThrows(DecoderException.class, () -> AlarmPayload.STREAM_CODEC.decode(buf));
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testOpenLetterScreenPayloadCodecRoundTripsCoordinates() {
        for (BlockPos pos : TEST_POSITIONS) {
            OpenLetterScreenPayload expected = new OpenLetterScreenPayload(pos);
            RegistryFriendlyByteBuf buf = createFriendlyBuf();
            try {
                OpenLetterScreenPayload.STREAM_CODEC.encode(buf, expected);
                OpenLetterScreenPayload decoded = OpenLetterScreenPayload.STREAM_CODEC.decode(buf);
                assertEquals(expected, decoded);
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testConfigSyncPayloadCodecRoundTripsAndClampsRange() {
        ConfigSyncPayload expected = new ConfigSyncPayload(AlarmEnum.GLOBAL, 20, false, true, false, true);
        RegistryFriendlyByteBuf buf = createFriendlyBuf();
        try {
            ConfigSyncPayload.STREAM_CODEC.encode(buf, expected);
            ConfigSyncPayload decoded = ConfigSyncPayload.STREAM_CODEC.decode(buf);
            assertEquals(expected, decoded);
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }

        ConfigSyncPayload clampedLow = new ConfigSyncPayload(AlarmEnum.RANGE, -5, true, false, false, false);
        assertEquals(1, clampedLow.alarmSoundRange());
        ConfigSyncPayload clampedHigh = new ConfigSyncPayload(AlarmEnum.RANGE, 100, true, false, false, false);
        assertEquals(32, clampedHigh.alarmSoundRange());
    }

    @Test
    void testConfigSyncPayloadDefaultsNullAlarmTypeAndClampsBoundaries() {
        ConfigSyncPayload nullAlarmLow = new ConfigSyncPayload(null, 0, true, false, true, false);
        assertEquals(AlarmEnum.RANGE, nullAlarmLow.alarmSoundType());
        assertEquals(InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE, nullAlarmLow.alarmSoundRange());

        ConfigSyncPayload minIntRange = new ConfigSyncPayload(null, Integer.MIN_VALUE, false, true, false, true);
        assertEquals(AlarmEnum.RANGE, minIntRange.alarmSoundType());
        assertEquals(InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE, minIntRange.alarmSoundRange());

        ConfigSyncPayload maxIntRange = new ConfigSyncPayload(AlarmEnum.GLOBAL, Integer.MAX_VALUE, true, true, true, true);
        assertEquals(AlarmEnum.GLOBAL, maxIntRange.alarmSoundType());
        assertEquals(InfinityButtonsConfig.MAX_ALARM_SOUND_RANGE, maxIntRange.alarmSoundRange());

        ConfigSyncPayload exactMin = new ConfigSyncPayload(
                AlarmEnum.RANGE, InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE, true, false, false, false);
        assertEquals(InfinityButtonsConfig.MIN_ALARM_SOUND_RANGE, exactMin.alarmSoundRange());

        ConfigSyncPayload exactMax = new ConfigSyncPayload(
                AlarmEnum.GLOBAL, InfinityButtonsConfig.MAX_ALARM_SOUND_RANGE, false, true, true, true);
        assertEquals(InfinityButtonsConfig.MAX_ALARM_SOUND_RANGE, exactMax.alarmSoundRange());
    }

    @Test
    void testClientPayloadHandlerHandleConfigSyncAppliesAndClearsSyncedConfig() {
        ConfigSyncPayload payload = new ConfigSyncPayload(AlarmEnum.GLOBAL, 18, false, true, true, false);
        InfinityButtonsConfig.clearSyncedServerConfig();
        assertFalse(InfinityButtonsConfig.isServerSynced());
        try {
            ClientPayloadHandler.handleConfigSync(payload);
            assertTrue(InfinityButtonsConfig.isServerSynced());
            assertEquals(payload.toServerConfig(), InfinityButtonsConfig.effectiveServer());
        } finally {
            InfinityButtonsConfig.clearSyncedServerConfig();
        }
        assertFalse(InfinityButtonsConfig.isServerSynced());
    }

    @Test
    void testConfigSyncPayloadCodecRejectsInvalidEnumOrdinals() {
        int[] invalidOrdinals = new int[]{-1, 2, Integer.MAX_VALUE};
        for (int ordinal : invalidOrdinals) {
            RegistryFriendlyByteBuf buf = createFriendlyBuf();
            try {
                ByteBufCodecs.VAR_INT.encode(buf, ordinal);
                ByteBufCodecs.VAR_INT.encode(buf, 6);
                ByteBufCodecs.BOOL.encode(buf, true);
                ByteBufCodecs.BOOL.encode(buf, false);
                ByteBufCodecs.BOOL.encode(buf, false);
                ByteBufCodecs.BOOL.encode(buf, false);
                assertThrows(DecoderException.class, () -> ConfigSyncPayload.STREAM_CODEC.decode(buf));
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testPayloadTypesMatchExpectedResourceLocations() {
        LetterButtonSelectPayload selectPayload = new LetterButtonSelectPayload(BlockPos.ZERO, LetterButtonEnum.NONE);
        AlarmPayload alarmPayload = new AlarmPayload(BlockPos.ZERO, AlarmEnum.RANGE);
        OpenLetterScreenPayload openScreenPayload = new OpenLetterScreenPayload(BlockPos.ZERO);
        ConfigSyncPayload configSyncPayload = new ConfigSyncPayload(AlarmEnum.RANGE, 6, true, false, false, false);

        assertEquals(LetterButtonSelectPayload.TYPE, selectPayload.type());
        assertEquals(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "letter_button_block"),
                selectPayload.type().id()
        );

        assertEquals(AlarmPayload.TYPE, alarmPayload.type());
        assertEquals(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "alarm"),
                alarmPayload.type().id()
        );

        assertEquals(OpenLetterScreenPayload.TYPE, openScreenPayload.type());
        assertEquals(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "letter_button_screen"),
                openScreenPayload.type().id()
        );

        assertEquals(ConfigSyncPayload.TYPE, configSyncPayload.type());
        assertEquals(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "config_sync"),
                configSyncPayload.type().id()
        );
    }

    private static RegistryFriendlyByteBuf createFriendlyBuf() {
        //? if neoforge {
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE);
        //?} else {
        /*return new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        *///?}
    }
}
