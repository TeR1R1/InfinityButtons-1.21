package net.larsmans.infinitybuttons;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.network.AlarmPayload;
import net.larsmans.infinitybuttons.network.IBNetwork;
import net.larsmans.infinitybuttons.network.LetterButtonSelectPayload;
import net.larsmans.infinitybuttons.network.OpenLetterScreenPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NetworkCodecTest {

    @Test
    void testEnumCodecRoundTripsAllLetterButtonValues() {
        StreamCodec<ByteBuf, LetterButtonEnum> codec = IBNetwork.enumCodec(LetterButtonEnum.class);
        for (LetterButtonEnum expected : LetterButtonEnum.values()) {
            ByteBuf buf = Unpooled.buffer();
            try {
                codec.encode(buf, expected);
                assertEquals(expected, codec.decode(buf));
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testEnumCodecRoundTripsAllAlarmValues() {
        StreamCodec<ByteBuf, AlarmEnum> codec = IBNetwork.enumCodec(AlarmEnum.class);
        for (AlarmEnum expected : AlarmEnum.values()) {
            ByteBuf buf = Unpooled.buffer();
            try {
                codec.encode(buf, expected);
                assertEquals(expected, codec.decode(buf));
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testEnumCodecRejectsOutOfRangeOrdinals() {
        StreamCodec<ByteBuf, AlarmEnum> codec = IBNetwork.enumCodec(AlarmEnum.class);
        int[] invalidOrdinals = new int[]{-1, AlarmEnum.values().length, 999};

        for (int ordinal : invalidOrdinals) {
            ByteBuf buf = Unpooled.buffer();
            try {
                ByteBufCodecs.VAR_INT.encode(buf, ordinal);
                assertThrows(DecoderException.class, () -> codec.decode(buf));
            } finally {
                buf.release();
            }
        }
    }

    @Test
    void testAlarmPayloadCodecRoundTripsAndRejectsOutOfRangeOrdinal() {
        BlockPos pos = new BlockPos(12, -34, 56);
        for (AlarmEnum alarm : AlarmEnum.values()) {
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                    Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE
            );
            try {
                AlarmPayload expected = new AlarmPayload(pos, alarm);
                AlarmPayload.STREAM_CODEC.encode(buf, expected);
                assertEquals(expected, AlarmPayload.STREAM_CODEC.decode(buf));
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }

        RegistryFriendlyByteBuf invalidBuf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE
        );
        try {
            BlockPos.STREAM_CODEC.encode(invalidBuf, pos);
            ByteBufCodecs.VAR_INT.encode(invalidBuf, AlarmEnum.values().length + 5);
            assertThrows(DecoderException.class, () -> AlarmPayload.STREAM_CODEC.decode(invalidBuf));
        } finally {
            invalidBuf.release();
        }
    }

    @Test
    void testLetterButtonSelectPayloadCodecRoundTripsAndRejectsOutOfRangeOrdinal() {
        BlockPos pos = new BlockPos(-100, 64, 200);
        LetterButtonSelectPayload expected = new LetterButtonSelectPayload(pos, LetterButtonEnum.SLASH);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE
        );
        try {
            LetterButtonSelectPayload.STREAM_CODEC.encode(buf, expected);
            assertEquals(expected, LetterButtonSelectPayload.STREAM_CODEC.decode(buf));
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }

        RegistryFriendlyByteBuf invalidBuf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE
        );
        try {
            BlockPos.STREAM_CODEC.encode(invalidBuf, pos);
            ByteBufCodecs.VAR_INT.encode(invalidBuf, -1);
            assertThrows(DecoderException.class, () -> LetterButtonSelectPayload.STREAM_CODEC.decode(invalidBuf));
        } finally {
            invalidBuf.release();
        }
    }

    @Test
    void testOpenLetterScreenPayloadCodecRoundTrips() {
        BlockPos pos = new BlockPos(5, 70, -9);
        OpenLetterScreenPayload expected = new OpenLetterScreenPayload(pos);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE
        );
        try {
            OpenLetterScreenPayload.STREAM_CODEC.encode(buf, expected);
            assertEquals(expected, OpenLetterScreenPayload.STREAM_CODEC.decode(buf));
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }
    }
}
