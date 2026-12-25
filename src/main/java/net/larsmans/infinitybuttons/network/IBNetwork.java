package net.larsmans.infinitybuttons.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.larsmans.infinitybuttons.InfinityButtons;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = InfinityButtons.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class IBNetwork {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                LetterButtonSelectPayload.TYPE,
                LetterButtonSelectPayload.STREAM_CODEC,
                LetterButtonSelectPayload::handle
        );
        registrar.playToClient(
                OpenLetterScreenPayload.TYPE,
                OpenLetterScreenPayload.STREAM_CODEC,
                FMLEnvironment.dist == Dist.CLIENT
                        ? (payload, context) -> ClientPayloadHandler.handleOpenLetterScreen(payload, context)
                        : (payload, context) -> {}
        );
        registrar.playToClient(
                AlarmPayload.TYPE,
                AlarmPayload.STREAM_CODEC,
                FMLEnvironment.dist == Dist.CLIENT
                        ? (payload, context) -> ClientPayloadHandler.handleAlarm(payload, context)
                        : (payload, context) -> {}
        );
    }

    public static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodec(Class<E> enumClass) {
        E[] values = enumClass.getEnumConstants();
        return StreamCodec.of(
                (buf, value) -> ByteBufCodecs.VAR_INT.encode(buf, value.ordinal()),
                buf -> {
                    int ordinal = ByteBufCodecs.VAR_INT.decode(buf);
                    if (ordinal < 0 || ordinal >= values.length) {
                        throw new DecoderException("Invalid " + enumClass.getSimpleName() + " ordinal: " + ordinal);
                    }
                    return values[ordinal];
                }
        );
    }
}
